export function somenteDigitos(valor: string): string {
  return valor.replace(/\D/g, '')
}

export function formatarCpf(valor: string): string {
  const d = somenteDigitos(valor).slice(0, 11)
  if (d.length <= 3) return d
  if (d.length <= 6) return `${d.slice(0, 3)}.${d.slice(3)}`
  if (d.length <= 9) return `${d.slice(0, 3)}.${d.slice(3, 6)}.${d.slice(6)}`
  return `${d.slice(0, 3)}.${d.slice(3, 6)}.${d.slice(6, 9)}-${d.slice(9)}`
}

export function formatarCep(valor: string): string {
  const d = somenteDigitos(valor).slice(0, 8)
  return d.length <= 5 ? d : `${d.slice(0, 5)}-${d.slice(5)}`
}

// Recebe "2026-12-05" e devolve "05/12/2026" sem passar por Date (evita erro de fuso horário).
export function formatarData(iso: string): string {
  const [ano, mes, dia] = iso.slice(0, 10).split('-')
  return `${dia}/${mes}/${ano}`
}

// Recebe "2026-12-05T14:30:00" e devolve "05/12/2026 14:30".
export function formatarDataHora(iso: string): string {
  return `${formatarData(iso)} ${iso.slice(11, 16)}`
}

export function formatarTemperatura(valor: number): string {
  return valor.toFixed(1).replace('.', ',')
}

export function dataDeHoje(): string {
  const agora = new Date()
  const mes = String(agora.getMonth() + 1).padStart(2, '0')
  const dia = String(agora.getDate()).padStart(2, '0')
  return `${agora.getFullYear()}-${mes}-${dia}`
}

// Formato do input datetime-local: "2026-12-05T14:30".
export function dataHoraAgora(): string {
  const agora = new Date()
  const hora = String(agora.getHours()).padStart(2, '0')
  const minuto = String(agora.getMinutes()).padStart(2, '0')
  return `${dataDeHoje()}T${hora}:${minuto}`
}