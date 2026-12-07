import { useRef, useState } from 'react'
import type { FormEvent, ReactNode } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { cadastrarPaciente, consultarCep, ErroApi } from '../api'
import { dataDeHoje, formatarCep, formatarCpf, somenteDigitos } from '../format'
import type { Endereco } from '../types'

interface FormularioPaciente {
  nome: string
  dataNascimento: string
  cpf: string
  cep: string
  leito: string
  dataInternacao: string
}

interface CampoProps {
  rotulo: string
  erro?: string
  children: ReactNode
}

function Campo({ rotulo, erro, children }: CampoProps) {
  return (
    <label className="campo">
      <span>{rotulo}</span>
      {children}
      {erro && <small className="erro-campo">{erro}</small>}
    </label>
  )
}

export default function CadastroPaciente() {
  const navegar = useNavigate()

  const [formulario, setFormulario] = useState<FormularioPaciente>({
    nome: '',
    dataNascimento: '',
    cpf: '',
    cep: '',
    leito: '',
    dataInternacao: dataDeHoje(),
  })
  const [endereco, setEndereco] = useState<Endereco | null>(null)
  const [consultandoCep, setConsultandoCep] = useState(false)
  const [erroCep, setErroCep] = useState<string | null>(null)
  const [errosCampos, setErrosCampos] = useState<Record<string, string>>({})
  const [erroGeral, setErroGeral] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  // Guarda o último CEP consultado para ignorar respostas antigas se a pessoa continuar digitando.
  const ultimoCep = useRef('')

  function alterarCampo(campo: keyof FormularioPaciente, valor: string) {
    setFormulario((anterior) => ({ ...anterior, [campo]: valor }))
    setErrosCampos((anterior) => {
      const novo = { ...anterior }
      delete novo[campo]
      return novo
    })
  }

  async function buscarEndereco(digitos: string) {
    ultimoCep.current = digitos
    setConsultandoCep(true)
    setErroCep(null)
    setEndereco(null)
    try {
      const resultado = await consultarCep(digitos)
      if (ultimoCep.current === digitos) setEndereco(resultado)
    } catch (e) {
      if (ultimoCep.current === digitos) {
        setErroCep(e instanceof Error ? e.message : 'Erro ao consultar o CEP.')
      }
    } finally {
      if (ultimoCep.current === digitos) setConsultandoCep(false)
    }
  }

  function alterarCep(valor: string) {
    const formatado = formatarCep(valor)
    alterarCampo('cep', formatado)
    const digitos = somenteDigitos(formatado)
    if (digitos.length === 8) {
      void buscarEndereco(digitos)
    } else {
      ultimoCep.current = ''
      setEndereco(null)
      setErroCep(null)
      setConsultandoCep(false)
    }
  }

  async function aoEnviar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    if (consultandoCep) return

    setErroGeral(null)
    if (!endereco) {
      setErroCep(erroCep ?? 'Informe um CEP válido para preencher o endereço.')
      return
    }

    setEnviando(true)
    try {
      const criado = await cadastrarPaciente({
        nome: formulario.nome,
        dataNascimento: formulario.dataNascimento,
        cpf: somenteDigitos(formulario.cpf),
        cep: somenteDigitos(formulario.cep),
        leito: formulario.leito,
        dataInternacao: formulario.dataInternacao,
      })
      navegar(`/pacientes/${criado.id}`)
    } catch (e) {
      if (e instanceof ErroApi) {
        if (e.campos) {
          setErrosCampos(e.campos)
        } else if (e.status === 409) {
          setErrosCampos({ cpf: e.message })
        } else if (e.status === 404 || e.status === 400) {
          setErroCep(e.message)
        } else {
          setErroGeral(e.message)
        }
      } else {
        setErroGeral('Erro inesperado ao cadastrar o paciente.')
      }
    } finally {
      setEnviando(false)
    }
  }

  return (
    <section>
      <div className="titulo-pagina">
        <h1>Novo paciente</h1>
        <Link to="/" className="botao botao-secundario">
          Voltar
        </Link>
      </div>

      <form className="cartao formulario" onSubmit={aoEnviar} noValidate>
        {erroGeral && <p className="alerta alerta-erro">{erroGeral}</p>}

        <div className="grade">
          <Campo rotulo="Nome completo" erro={errosCampos.nome}>
            <input
              value={formulario.nome}
              onChange={(e) => alterarCampo('nome', e.target.value)}
              autoComplete="off"
            />
          </Campo>

          <Campo rotulo="Data de nascimento" erro={errosCampos.dataNascimento}>
            <input
              type="date"
              max={dataDeHoje()}
              value={formulario.dataNascimento}
              onChange={(e) => alterarCampo('dataNascimento', e.target.value)}
            />
          </Campo>

          <Campo rotulo="CPF" erro={errosCampos.cpf}>
            <input
              inputMode="numeric"
              placeholder="000.000.000-00"
              value={formulario.cpf}
              onChange={(e) => alterarCampo('cpf', formatarCpf(e.target.value))}
            />
          </Campo>

          <Campo rotulo="Leito" erro={errosCampos.leito}>
            <input
              value={formulario.leito}
              onChange={(e) => alterarCampo('leito', e.target.value)}
              autoComplete="off"
            />
          </Campo>

          <Campo rotulo="Data de internação" erro={errosCampos.dataInternacao}>
            <input
              type="date"
              max={dataDeHoje()}
              value={formulario.dataInternacao}
              onChange={(e) => alterarCampo('dataInternacao', e.target.value)}
            />
          </Campo>

          <Campo rotulo="CEP" erro={erroCep ?? errosCampos.cep}>
            <input
              inputMode="numeric"
              placeholder="00000-000"
              value={formulario.cep}
              onChange={(e) => alterarCep(e.target.value)}
            />
            {consultandoCep && <small className="dica">Consultando CEP...</small>}
          </Campo>
        </div>

        <h2>Endereço</h2>
        <p className="dica">Preenchido automaticamente a partir do CEP.</p>
        <div className="grade">
          <Campo rotulo="Logradouro">
            <input readOnly value={endereco?.logradouro ?? ''} />
          </Campo>
          <Campo rotulo="Bairro">
            <input readOnly value={endereco?.bairro ?? ''} />
          </Campo>
          <Campo rotulo="Cidade">
            <input readOnly value={endereco?.cidade ?? ''} />
          </Campo>
          <Campo rotulo="UF">
            <input readOnly value={endereco?.uf ?? ''} />
          </Campo>
        </div>

        <div className="acoes">
          <button type="submit" className="botao" disabled={enviando || consultandoCep}>
            {enviando ? 'Salvando...' : 'Cadastrar paciente'}
          </button>
        </div>
      </form>
    </section>
  )
}