import { Link, Route, Routes } from 'react-router-dom'
import TicketListPage from './pages/TicketListPage'
import TicketCreatePage from './pages/TicketCreatePage'

function App() {
  return (
    <main>
      <header className="app-header">
        <h1>Support Desk</h1>
        <nav>
          <Link to="/">Tickets</Link>
          <Link to="/tickets/new">Nouveau ticket</Link>
        </nav>
      </header>

      <Routes>
        <Route path="/" element={<TicketListPage />} />
        <Route path="/tickets/new" element={<TicketCreatePage />} />
      </Routes>
    </main>
  )
}

export default App