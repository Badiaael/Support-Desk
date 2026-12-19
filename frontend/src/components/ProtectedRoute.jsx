import { Navigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'

export default function ProtectedRoute({ allow, children }) {
  const { user, loading } = useAuth()

  if (loading) return <p className="message">Chargement…</p>
  if (!user) return <Navigate to="/login" replace />
  if (allow && !allow.includes(user.role)) {
    return <p className="message error" role="alert">Accès refusé pour votre rôle.</p>
  }
  return children
}