import type {
  CadastroPaciente,
  Endereco,
  NovoSinalVital,
  Paciente,
  SinalVital,
} from './types'

export class ErroApi extends Error {
  status: number
  campos?: Record<string, string>

  constructor(mensagem: string, status: number, campos?: Record<string, string>) {
    super(mensagem)
    this.status = status
    this.campos = campos
  }
}

interface CorpoErro {
  mensagem?: string
  campos?: Record<string, string>
}

async function requisitar<T>(caminho: string, opcoes?: RequestInit): Promise<T> {
  let resposta: Response
  try {
    resposta = await fetch(caminho, {
      headers: { 'Content-Type': 'application/json' },
      ...opcoes,
    })
  } catch {
    throw new ErroApi(
      'Não foi possível conectar ao servidor. Verifique se o back-end está rodando.',
      0,
    )
  }

  if (!resposta.ok) {
    let corpo: CorpoErro = {}
    try {
      corpo = (await resposta.json()) as CorpoErro
    } catch {
      // resposta sem corpo JSON: usa a mensagem padrão abaixo
    }
    throw new ErroApi(corpo.mensagem ?? 'Erro inesperado.', resposta.status, corpo.campos)
  }

  return (await resposta.json()) as T
}

export function listarInternados(): Promise<Paciente[]> {
  return requisitar<Paciente[]>('/api/pacientes?internados=true')
}

export function buscarPaciente(id: number): Promise<Paciente> {
  return requisitar<Paciente>(`/api/pacientes/${id}`)
}

export function cadastrarPaciente(dados: CadastroPaciente): Promise<Paciente> {
  return requisitar<Paciente>('/api/pacientes', {
    method: 'POST',
    body: JSON.stringify(dados),
  })
}

export function darAlta(id: number): Promise<Paciente> {
  return requisitar<Paciente>(`/api/pacientes/${id}/alta`, { method: 'POST' })
}

export function listarSinaisVitais(id: number): Promise<SinalVital[]> {
  return requisitar<SinalVital[]>(`/api/pacientes/${id}/sinais-vitais`)
}

export function registrarSinalVital(id: number, dados: NovoSinalVital): Promise<SinalVital> {
  return requisitar<SinalVital>(`/api/pacientes/${id}/sinais-vitais`, {
    method: 'POST',
    body: JSON.stringify(dados),
  })
}

export function consultarCep(cep: string): Promise<Endereco> {
  return requisitar<Endereco>(`/api/cep/${cep}`)
}