import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'

export default function LoginPage() {
  const { signIn } = useAuth()
  const navigate = useNavigate()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState(null)
  const [busy, setBusy] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setBusy(true)
    setError(null)
    try {
      await signIn(username, password)
      navigate('/')
    } catch (err) {
      setError(err.details?.username ?? err.details?.password ?? err.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <section>
      <h2>Connexion</h2>
      <form onSubmit={handleSubmit} className="ticket-form" noValidate>
        <label className="field">
          <span>Identifiant</span>
          <input value={username} autoComplete="username"
                 onChange={(e) => setUsername(e.target.value)} />
        </label>
        <label className="field">
          <span>Mot de passe</span>
          <input type="password" value={password} autoComplete="current-password"
                 onChange={(e) => setPassword(e.target.value)} />
        </label>
        {error && <p className="message error" role="alert">{error}</p>}
        <button type="submit" disabled={busy}>
          {busy ? 'Connexion…' : 'Se connecter'}
        </button>
      </form>
    </section>
  )
}