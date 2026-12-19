import { useEffect, useState } from 'react'
import {
  createClient, createUser, deleteUser, listClients, listUsers,
  resetUserPassword, setUserEnabled,
} from '../api'
import { useAuth } from '../AuthContext'

const ROLE_LABELS = { TECHNICIAN: 'Technicien', CLIENT: 'Client', ADMIN: 'Administrateur' }
const EMPTY_USER = { username: '', password: '', role: 'TECHNICIAN', clientId: '' }
const EMPTY_CLIENT = { name: '', contactEmail: '' }

export default function AdminPage() {
  const { user: me } = useAuth()
  const [users, setUsers] = useState([])
  const [clients, setClients] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [message, setMessage] = useState(null)

  const [userForm, setUserForm] = useState(EMPTY_USER)
  const [userErrors, setUserErrors] = useState({})
  const [clientForm, setClientForm] = useState(EMPTY_CLIENT)
  const [clientErrors, setClientErrors] = useState({})

  async function reload() {
    try {
      const [u, c] = await Promise.all([listUsers(), listClients()])
      setUsers(u)
      setClients(c)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    reload()
  }, [])

  async function run(action, successText) {
    setError(null)
    setMessage(null)
    try {
      await action()
      setMessage(successText)
      await reload()
    } catch (err) {
      setError(err.message)
    }
  }

  async function handleCreateUser(event) {
    event.preventDefault()
    setUserErrors({})
    setError(null)
    setMessage(null)
    try {
      await createUser({
        ...userForm,
        clientId: userForm.role === 'CLIENT' && userForm.clientId ? Number(userForm.clientId) : null,
      })
      setUserForm(EMPTY_USER)
      setMessage('Compte créé')
      await reload()
    } catch (err) {
      setUserErrors(err.details ?? {})
      if (Object.keys(err.details ?? {}).length === 0) setError(err.message)
    }
  }

  async function handleCreateClient(event) {
    event.preventDefault()
    setClientErrors({})
    setError(null)
    setMessage(null)
    try {
      await createClient(clientForm)
      setClientForm(EMPTY_CLIENT)
      setMessage('Client créé')
      await reload()
    } catch (err) {
      setClientErrors(err.details ?? {})
      if (Object.keys(err.details ?? {}).length === 0) setError(err.message)
    }
  }

  function handlePassword(target) {
    const password = window.prompt('Nouveau mot de passe pour ' + target.username + ' (12 caractères minimum)')
    if (password) run(() => resetUserPassword(target.id, password), 'Mot de passe modifié')
  }

  function handleDelete(target) {
    if (window.confirm('Supprimer le compte ' + target.username + ' ?')) {
      run(() => deleteUser(target.id), 'Compte supprimé')
    }
  }

  if (loading) return <p className="message">Chargement…</p>

  return (
    <section>
      <h2>Administration</h2>

      {error && <p className="message error" role="alert">{error}</p>}
      {message && <p className="message success" role="status">{message}</p>}

      <h3>Comptes</h3>
      <div className="table-wrapper">
        <table>
          <thead>
            <tr><th>Identifiant</th><th>Rôle</th><th>Client</th><th>Actif</th><th>Actions</th></tr>
          </thead>
          <tbody>
            {users.map((u) => {
              const isMe = u.username === me.username
              return (
                <tr key={u.id}>
                  <td>{u.username}</td>
                  <td>{ROLE_LABELS[u.role]}</td>
                  <td>{u.clientName ?? '-'}</td>
                  <td>{u.enabled ? 'Oui' : 'Non'}</td>
                  <td className="inline-actions">
                    <button
                      disabled={isMe && u.enabled}
                      onClick={() => run(() => setUserEnabled(u.id, !u.enabled),
                        u.enabled ? 'Compte désactivé' : 'Compte activé')}
                    >
                      {u.enabled ? 'Désactiver' : 'Activer'}
                    </button>
                    <button onClick={() => handlePassword(u)}>Mot de passe</button>
                    <button disabled={isMe} onClick={() => handleDelete(u)}>Supprimer</button>
                  </td>
                </tr>
              )
            })}
          </tbody>
        </table>
      </div>

      <h3>Nouveau compte</h3>
      <form onSubmit={handleCreateUser} className="ticket-form" noValidate>
        <label className="field">
          <span>Identifiant</span>
          <input value={userForm.username}
                 onChange={(e) => setUserForm({ ...userForm, username: e.target.value })} />
          {userErrors.username && <span className="field-error">{userErrors.username}</span>}
        </label>
        <label className="field">
          <span>Mot de passe (12 caractères minimum)</span>
          <input type="password" value={userForm.password} autoComplete="new-password"
                 onChange={(e) => setUserForm({ ...userForm, password: e.target.value })} />
          {userErrors.password && <span className="field-error">{userErrors.password}</span>}
        </label>
        <label className="field">
          <span>Rôle</span>
          <select value={userForm.role}
                  onChange={(e) => setUserForm({ ...userForm, role: e.target.value })}>
            {Object.entries(ROLE_LABELS).map(([code, label]) => (
              <option key={code} value={code}>{label}</option>
            ))}
          </select>
        </label>
        {userForm.role === 'CLIENT' && (
          <label className="field">
            <span>Entreprise du client</span>
            <select value={userForm.clientId}
                    onChange={(e) => setUserForm({ ...userForm, clientId: e.target.value })}>
              <option value="">Choisir un client</option>
              {clients.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
            {userErrors.clientId && <span className="field-error">{userErrors.clientId}</span>}
          </label>
        )}
        <button type="submit">Créer le compte</button>
      </form>

      <h3>Nouveau client (entreprise)</h3>
      <form onSubmit={handleCreateClient} className="ticket-form" noValidate>
        <label className="field">
          <span>Nom</span>
          <input value={clientForm.name}
                 onChange={(e) => setClientForm({ ...clientForm, name: e.target.value })} />
          {clientErrors.name && <span className="field-error">{clientErrors.name}</span>}
        </label>
        <label className="field">
          <span>E-mail de contact</span>
          <input value={clientForm.contactEmail}
                 onChange={(e) => setClientForm({ ...clientForm, contactEmail: e.target.value })} />
          {clientErrors.contactEmail && <span className="field-error">{clientErrors.contactEmail}</span>}
        </label>
        <button type="submit">Créer le client</button>
      </form>
    </section>
  )
}