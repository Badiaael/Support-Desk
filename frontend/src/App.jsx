import { Link, Route, Routes } from 'react-router-dom'
import { useAuth } from './AuthContext'
import ProtectedRoute from './components/ProtectedRoute'
import AdminPage from './pages/AdminPage'
import LoginPage from './pages/LoginPage'
import ReportPage from './pages/ReportPage'
import TicketCreatePage from './pages/TicketCreatePage'
import TicketDetailPage from './pages/TicketDetailPage'
import TicketListPage from './pages/TicketListPage'

const ROLE_LABELS = { TECHNICIAN: 'technicien', CLIENT: 'client', ADMIN: 'administrateur' }
const STAFF = ['TECHNICIAN', 'ADMIN']

function App() {
  const { user, isStaff, isAdmin, isClient, signOut } = useAuth()

  return (
    <main>
      <header className="app-header">
        <h1>Support Desk</h1>
        {user && (
          <nav>
            <Link to="/">{isClient ? 'Mes tickets' : 'Tickets'}</Link>
            {isStaff && <Link to="/tickets/new">Nouveau ticket</Link>}
            {isStaff && <Link to="/reports">Rapport</Link>}
            {isAdmin && <Link to="/admin">Administration</Link>}
            <span className="user-info">{user.username} ({ROLE_LABELS[user.role]})</span>
            <button onClick={signOut}>Déconnexion</button>
          </nav>
        )}
      </header>

      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/" element={<ProtectedRoute><TicketListPage /></ProtectedRoute>} />
        <Route path="/tickets/new" element={
          <ProtectedRoute allow={STAFF}><TicketCreatePage /></ProtectedRoute>} />
        <Route path="/tickets/:id" element={<ProtectedRoute><TicketDetailPage /></ProtectedRoute>} />
        <Route path="/reports" element={
          <ProtectedRoute allow={STAFF}><ReportPage /></ProtectedRoute>} />
        <Route path="/admin" element={
          <ProtectedRoute allow={['ADMIN']}><AdminPage /></ProtectedRoute>} />
      </Routes>
    </main>
  )
}

export default App