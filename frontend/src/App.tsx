import { Link, Route, Routes } from 'react-router-dom'
import DetalhePaciente from './pages/DetalhePacientePage'
import CadastroPaciente from './pages/CadastroPacientePage'
import ListaPacientes from './pages/ListaPacientesPage'

export default function App() {
  return (
    <>
      <header className="topo">
        <div className="container">
          <Link to="/" className="marca">
            Acompanhamento de Pacientes
          </Link>
        </div>
      </header>
      <main className="container">
        <Routes>
          <Route path="/" element={<ListaPacientes />} />
          <Route path="/pacientes/novo" element={<CadastroPaciente />} />
          <Route path="/pacientes/:id" element={<DetalhePaciente />} />
          <Route path="*" element={<p>Página não encontrada.</p>} />
        </Routes>
      </main>
    </>
  )
}