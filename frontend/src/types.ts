export interface Paciente {
  id: number
  nome: string
  dataNascimento: string
  idade: number
  cpf: string
  cep: string
  logradouro: string | null
  bairro: string | null
  cidade: string | null
  uf: string | null
  leito: string
  dataInternacao: string
  dataAlta: string | null
  internado: boolean
  febre: boolean
}

export interface SinalVital {
  id: number
  temperatura: number
  frequenciaCardiaca: number
  pressaoSistolica: number
  pressaoDiastolica: number
  dataHora: string
  febre: boolean
}

export interface Endereco {
  cep: string
  logradouro: string | null
  bairro: string | null
  cidade: string | null
  uf: string | null
}

export interface CadastroPaciente {
  nome: string
  dataNascimento: string
  cpf: string
  cep: string
  leito: string
  dataInternacao: string
}

export interface NovoSinalVital {
  temperatura: number
  frequenciaCardiaca: number
  pressaoSistolica: number
  pressaoDiastolica: number
  dataHora: string
}