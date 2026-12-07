import { useCallback, useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { Link, useParams } from 'react-router-dom'
import {
  buscarPaciente,
  darAlta,
  ErroApi,
  listarSinaisVitais,
  registrarSinalVital,
} from '../api'
import {
  dataHoraAgora,
  formatarCep,
  formatarCpf,
  formatarData,
  formatarDataHora,
  formatarTemperatura,
} from '../format'
import type { Paciente, SinalVital } from '../types'

export default function DetalhePaciente() {
  const { id } = useParams()
  const pacienteId = Number(id)

  const [paciente, setPaciente] = useState<Paciente | null>(null)
  const [sinais, setSinais] = useState<SinalVital[]>([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState<string | null>(null)

  const [dandoAlta, setDandoAlta] = useState(false)
  const [erroAlta, setErroAlta] = useState<string | null>(null)

  const [temperatura, setTemperatura] = useState('')
  const [frequenciaCardiaca, setFrequenciaCardiaca] = useState('')
  const [pressaoSistolica, setPressaoSistolica] = useState('')
  const [pressaoDiastolica, setPressaoDiastolica] = useState('')
  const [dataHora, setDataHora] = useState(dataHoraAgora())
  const [registrando, setRegistrando] = useState(false)
  const [erroRegistro, setErroRegistro] = useState<string | null>(null)
  const [errosCampos, setErrosCampos] = useState<Record<string, string>>({})

  const carregar = useCallback(async () => {
    try {
      const [dadosPaciente, dadosSinais] = await Promise.all([
        buscarPaciente(pacienteId),
        listarSinaisVitais(pacienteId),
      ])
      setPaciente(dadosPaciente)
      setSinais(dadosSinais)
      setErro(null)
    } catch (e) {
      setErro(e instanceof Error ? e.message : 'Erro inesperado.')
    } finally {
      setCarregando(false)
    }
  }, [pacienteId])

  useEffect(() => {
    void carregar()
  }, [carregar])

  async function aoDarAlta() {
    if (!paciente) return
    const confirmado = window.confirm(
      `Confirmar a alta de ${paciente.nome}? Depois da alta não será possível registrar sinais vitais.`,
    )
    if (!confirmado) return

    setDandoAlta(true)
    setErroAlta(null)
    try {
      await darAlta(pacienteId)
      await carregar()
    } catch (e) {
      setErroAlta(e instanceof Error ? e.message : 'Erro ao dar alta.')
    } finally {
      setDandoAlta(false)
    }
  }

  async function aoRegistrar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    setErroRegistro(null)
    setErrosCampos({})

    const valorTemperatura = Number(temperatura.replace(',', '.'))
    const valorFrequencia = Number(frequenciaCardiaca)
    const valorSistolica = Number(pressaoSistolica)
    const valorDiastolica = Number(pressaoDiastolica)

    const camposInvalidos =
      temperatura.trim() === '' ||
      frequenciaCardiaca.trim() === '' ||
      pressaoSistolica.trim() === '' ||
      pressaoDiastolica.trim() === '' ||
      [valorTemperatura, valorFrequencia, valorSistolica, valorDiastolica].some(Number.isNaN)

    if (camposInvalidos || !dataHora) {
      setErroRegistro('Preencha todos os campos com valores numéricos válidos.')
      return
    }

    setRegistrando(true)
    try {
      await registrarSinalVital(pacienteId, {
        temperatura: valorTemperatura,
        frequenciaCardiaca: valorFrequencia,
        pressaoSistolica: valorSistolica,
        pressaoDiastolica: valorDiastolica,
        dataHora,
      })
      setTemperatura('')
      setFrequenciaCardiaca('')
      setPressaoSistolica('')
      setPressaoDiastolica('')
      setDataHora(dataHoraAgora())
      await carregar()
    } catch (e) {
      if (e instanceof ErroApi && e.campos) {
        setErrosCampos(e.campos)
      } else {
        setErroRegistro(e instanceof Error ? e.message : 'Erro ao registrar sinais vitais.')
      }
    } finally {
      setRegistrando(false)
    }
  }

  if (carregando) return <p>Carregando...</p>

  if (erro || !paciente) {
    return (
      <section>
        <p className="alerta alerta-erro">{erro ?? 'Paciente não encontrado.'}</p>
        <Link to="/" className="botao botao-secundario">
          Voltar para a lista
        </Link>
      </section>
    )
  }

  const endereco = [paciente.logradouro, paciente.bairro, paciente.cidade && `${paciente.cidade}/${paciente.uf}`]
    .filter(Boolean)
    .join(', ')

  return (
    <section>
      <div className="titulo-pagina">
        <div>
          <h1>{paciente.nome}</h1>
          <p className="resumo">
            {paciente.internado ? (
              paciente.febre ? (
                <span className="selo selo-febre">Febre</span>
              ) : (
                <span className="selo selo-normal">Internado</span>
              )
            ) : (
              <span className="selo selo-alta">
                Alta em {paciente.dataAlta ? formatarDataHora(paciente.dataAlta) : ''}
              </span>
            )}
          </p>
        </div>
        <div className="acoes-topo">
          <Link to="/" className="botao botao-secundario">
            Voltar
          </Link>
          {paciente.internado && (
            <button type="button" className="botao botao-perigo" onClick={aoDarAlta} disabled={dandoAlta}>
              {dandoAlta ? 'Processando...' : 'Dar alta'}
            </button>
          )}
        </div>
      </div>

      {erroAlta && <p className="alerta alerta-erro">{erroAlta}</p>}

      <div className="cartao">
        <dl className="dados">
          <div>
            <dt>Idade</dt>
            <dd>{paciente.idade} anos</dd>
          </div>
          <div>
            <dt>Nascimento</dt>
            <dd>{formatarData(paciente.dataNascimento)}</dd>
          </div>
          <div>
            <dt>CPF</dt>
            <dd>{formatarCpf(paciente.cpf)}</dd>
          </div>
          <div>
            <dt>Leito</dt>
            <dd>{paciente.leito}</dd>
          </div>
          <div>
            <dt>Internação</dt>
            <dd>{formatarData(paciente.dataInternacao)}</dd>
          </div>
          <div className="dados-largo">
            <dt>Endereço</dt>
            <dd>
              {endereco || '—'} (CEP {formatarCep(paciente.cep)})
            </dd>
          </div>
        </dl>
      </div>

      <h2>Registrar sinais vitais</h2>
      {paciente.internado ? (
        <form className="cartao formulario" onSubmit={aoRegistrar} noValidate>
          {erroRegistro && <p className="alerta alerta-erro">{erroRegistro}</p>}
          <div className="grade grade-sinais">
            <label className="campo">
              <span>Temperatura (°C)</span>
              <input
                inputMode="decimal"
                placeholder="36,5"
                value={temperatura}
                onChange={(e) => setTemperatura(e.target.value)}
              />
              {errosCampos.temperatura && <small className="erro-campo">{errosCampos.temperatura}</small>}
            </label>
            <label className="campo">
              <span>Freq. cardíaca (bpm)</span>
              <input
                inputMode="numeric"
                placeholder="80"
                value={frequenciaCardiaca}
                onChange={(e) => setFrequenciaCardiaca(e.target.value)}
              />
              {errosCampos.frequenciaCardiaca && (
                <small className="erro-campo">{errosCampos.frequenciaCardiaca}</small>
              )}
            </label>
            <label className="campo">
              <span>Pressão sistólica</span>
              <input
                inputMode="numeric"
                placeholder="120"
                value={pressaoSistolica}
                onChange={(e) => setPressaoSistolica(e.target.value)}
              />
              {errosCampos.pressaoSistolica && (
                <small className="erro-campo">{errosCampos.pressaoSistolica}</small>
              )}
            </label>
            <label className="campo">
              <span>Pressão diastólica</span>
              <input
                inputMode="numeric"
                placeholder="80"
                value={pressaoDiastolica}
                onChange={(e) => setPressaoDiastolica(e.target.value)}
              />
              {errosCampos.pressaoDiastolica && (
                <small className="erro-campo">{errosCampos.pressaoDiastolica}</small>
              )}
            </label>
            <label className="campo">
              <span>Data e hora</span>
              <input type="datetime-local" value={dataHora} onChange={(e) => setDataHora(e.target.value)} />
              {errosCampos.dataHora && <small className="erro-campo">{errosCampos.dataHora}</small>}
            </label>
          </div>
          <div className="acoes">
            <button type="submit" className="botao" disabled={registrando}>
              {registrando ? 'Salvando...' : 'Registrar'}
            </button>
          </div>
        </form>
      ) : (
        <p className="alerta alerta-aviso">
          Este paciente recebeu alta. Não é possível registrar novos sinais vitais.
        </p>
      )}

      <h2>Histórico de sinais vitais</h2>
      {sinais.length === 0 ? (
        <p className="vazio">Nenhum sinal vital registrado ainda.</p>
      ) : (
        <div className="tabela-rolagem">
          <table>
            <thead>
              <tr>
                <th>Data e hora</th>
                <th>Temperatura</th>
                <th>Freq. cardíaca</th>
                <th>Pressão arterial</th>
                <th>Situação</th>
              </tr>
            </thead>
            <tbody>
              {sinais.map((sinal) => (
                <tr key={sinal.id} className={sinal.febre ? 'linha-febre' : undefined}>
                  <td>{formatarDataHora(sinal.dataHora)}</td>
                  <td>{formatarTemperatura(sinal.temperatura)} °C</td>
                  <td>{sinal.frequenciaCardiaca} bpm</td>
                  <td>
                    {sinal.pressaoSistolica}/{sinal.pressaoDiastolica} mmHg
                  </td>
                  <td>
                    {sinal.febre ? (
                      <span className="selo selo-febre">Febre</span>
                    ) : (
                      <span className="selo selo-normal">Normal</span>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}