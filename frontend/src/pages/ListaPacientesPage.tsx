import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { listarTodos } from '../api'
import { formatarData, formatarDataHora } from '../format'
import type { Paciente } from '../types'

type Aba = 'internados' | 'alta'

export default function ListaPacientes() {
  const [pacientes, setPacientes] = useState<Paciente[]>([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState<string | null>(null)

  // A aba fica na URL (?aba=alta) para o botão "Voltar" da tela de detalhe retornar à mesma aba.
  const [parametros, setParametros] = useSearchParams()
  const aba: Aba = parametros.get('aba') === 'alta' ? 'alta' : 'internados'

  useEffect(() => {
    let cancelado = false
    listarTodos()
      .then((dados) => {
        if (!cancelado) setPacientes(dados)
      })
      .catch((e: Error) => {
        if (!cancelado) setErro(e.message)
      })
      .finally(() => {
        if (!cancelado) setCarregando(false)
      })
    return () => {
      cancelado = true
    }
  }, [])

  function trocarAba(nova: Aba) {
    setParametros(nova === 'alta' ? { aba: 'alta' } : {}, { replace: true })
  }

  const internados = pacientes.filter((p) => p.internado)
  // Altas mais recentes primeiro.
  const comAlta = pacientes
    .filter((p) => !p.internado)
    .sort((a, b) => (b.dataAlta ?? '').localeCompare(a.dataAlta ?? ''))

  const totalFebre = internados.filter((p) => p.febre).length
  const lista = aba === 'internados' ? internados : comAlta

  return (
    <section>
      <div className="titulo-pagina">
        <div>
          <h1>Pacientes</h1>
          {!carregando && !erro && aba === 'internados' && (
            <p className="resumo">
              {internados.length} internado(s)
              {totalFebre > 0 && <span className="resumo-febre"> · {totalFebre} com febre</span>}
            </p>
          )}
          {!carregando && !erro && aba === 'alta' && (
            <p className="resumo">{comAlta.length} paciente(s) com alta</p>
          )}
        </div>
        <Link to="/pacientes/novo" className="botao">
          Novo paciente
        </Link>
      </div>

      <div className="abas" role="tablist" aria-label="Situação dos pacientes">
        <button
          type="button"
          role="tab"
          aria-selected={aba === 'internados'}
          className={aba === 'internados' ? 'aba aba-ativa' : 'aba'}
          onClick={() => trocarAba('internados')}
        >
          Internados{!carregando && !erro && ` (${internados.length})`}
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={aba === 'alta'}
          className={aba === 'alta' ? 'aba aba-ativa' : 'aba'}
          onClick={() => trocarAba('alta')}
        >
          Com alta{!carregando && !erro && ` (${comAlta.length})`}
        </button>
      </div>

      {carregando && <p>Carregando...</p>}
      {erro && <p className="alerta alerta-erro">{erro}</p>}

      {!carregando && !erro && lista.length === 0 && (
        <p className="vazio">
          {aba === 'internados'
            ? 'Nenhum paciente internado no momento.'
            : 'Nenhum paciente recebeu alta ainda.'}
        </p>
      )}

      {!carregando && !erro && lista.length > 0 && (
        <div className="tabela-rolagem">
          <table>
            <thead>
              <tr>
                <th>Leito</th>
                <th>Paciente</th>
                <th>Idade</th>
                <th>Internação</th>
                {aba === 'internados' ? <th>Situação</th> : <th>Alta</th>}
              </tr>
            </thead>
            <tbody>
              {lista.map((paciente) => (
                <tr
                  key={paciente.id}
                  className={aba === 'internados' && paciente.febre ? 'linha-febre' : undefined}
                >
                  <td>{paciente.leito}</td>
                  <td>
                    <Link to={`/pacientes/${paciente.id}`}>{paciente.nome}</Link>
                  </td>
                  <td>{paciente.idade} anos</td>
                  <td>{formatarData(paciente.dataInternacao)}</td>
                  <td>
                    {aba === 'alta' ? (
                      <span className="selo selo-alta">
                        {paciente.dataAlta ? formatarDataHora(paciente.dataAlta) : 'Alta'}
                      </span>
                    ) : paciente.febre ? (
                      <span className="selo selo-febre">Febre</span>
                    ) : (
                      <span className="selo selo-normal">Estável</span>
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