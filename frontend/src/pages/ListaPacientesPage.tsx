import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { listarInternados } from '../api'
import { formatarData } from '../format'
import type { Paciente } from '../types'

export default function ListaPacientes() {
  const [pacientes, setPacientes] = useState<Paciente[]>([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState<string | null>(null)

  useEffect(() => {
    let cancelado = false
    listarInternados()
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

  const totalFebre = pacientes.filter((paciente) => paciente.febre).length

  return (
    <section>
      <div className="titulo-pagina">
        <div>
          <h1>Pacientes internados</h1>
          {!carregando && !erro && (
            <p className="resumo">
              {pacientes.length} internado(s)
              {totalFebre > 0 && <span className="resumo-febre"> · {totalFebre} com febre</span>}
            </p>
          )}
        </div>
        <Link to="/pacientes/novo" className="botao">
          Novo paciente
        </Link>
      </div>

      {carregando && <p>Carregando...</p>}
      {erro && <p className="alerta alerta-erro">{erro}</p>}

      {!carregando && !erro && pacientes.length === 0 && (
        <p className="vazio">Nenhum paciente internado no momento.</p>
      )}

      {!carregando && !erro && pacientes.length > 0 && (
        <div className="tabela-rolagem">
          <table>
            <thead>
              <tr>
                <th>Leito</th>
                <th>Paciente</th>
                <th>Idade</th>
                <th>Internação</th>
                <th>Situação</th>
              </tr>
            </thead>
            <tbody>
              {pacientes.map((paciente) => (
                <tr key={paciente.id} className={paciente.febre ? 'linha-febre' : undefined}>
                  <td>{paciente.leito}</td>
                  <td>
                    <Link to={`/pacientes/${paciente.id}`}>{paciente.nome}</Link>
                  </td>
                  <td>{paciente.idade} anos</td>
                  <td>{formatarData(paciente.dataInternacao)}</td>
                  <td>
                    {paciente.febre ? (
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