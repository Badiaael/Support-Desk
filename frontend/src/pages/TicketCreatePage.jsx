import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { createTicket, listClients } from '../api'
import { PRIORITY_LABELS } from '../components/Badge'

const EMPTY_FORM = {
  clientId: '',
  application: '',
  title: '',
  description: '',
  stepsToReproduce: '',
  impact: '',
  priority: '',
}

export default function TicketCreatePage() {
  const navigate = useNavigate()
  const [form, setForm] = useState(EMPTY_FORM)
  const [clients, setClients] = useState([])
  const [fieldErrors, setFieldErrors] = useState({})
  const [globalError, setGlobalError] = useState(null)
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    listClients()
      .then(setClients)
      .catch(() => setGlobalError('Impossible de charger la liste des clients'))
  }, [])

  function update(field, value) {
    setForm({ ...form, [field]: value })
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setSubmitting(true)
    setFieldErrors({})
    setGlobalError(null)

    const payload = {
      ...form,
      clientId: form.clientId ? Number(form.clientId) : null,
      priority: form.priority || null,
    }

    try {
      const created = await createTicket(payload)
      navigate('/tickets/' + created.id)
    } catch (err) {
      setFieldErrors(err.details ?? {})
      setGlobalError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  const impactRequired = form.priority === 'P1' || form.priority === 'P2'

  return (
    <section>
      <h2>Nouveau ticket</h2>

      <form onSubmit={handleSubmit} className="ticket-form" noValidate>
        <Field label="Client" error={fieldErrors.clientId}>
          <select value={form.clientId} onChange={(e) => update('clientId', e.target.value)}>
            <option value="">Choisir un client</option>
            {clients.map((c) => (
              <option key={c.id} value={c.id}>{c.name}</option>
            ))}
          </select>
        </Field>

        <Field label="Application" error={fieldErrors.application}>
          <input
            value={form.application}
            onChange={(e) => update('application', e.target.value)}
          />
        </Field>

        <Field label="Priorité" error={fieldErrors.priority}>
          <select value={form.priority} onChange={(e) => update('priority', e.target.value)}>
            <option value="">Choisir une priorité</option>
            {Object.entries(PRIORITY_LABELS).map(([code, label]) => (
              <option key={code} value={code}>{label}</option>
            ))}
          </select>
        </Field>

        <Field label="Titre (5 à 120 caractères)" error={fieldErrors.title}>
          <input value={form.title} onChange={(e) => update('title', e.target.value)} />
        </Field>

        <Field label="Description" error={fieldErrors.description}>
          <textarea
            rows="4"
            value={form.description}
            onChange={(e) => update('description', e.target.value)}
          />
        </Field>

        <Field label="Étapes de reproduction (facultatif)" error={fieldErrors.stepsToReproduce}>
          <textarea
            rows="3"
            value={form.stepsToReproduce}
            onChange={(e) => update('stepsToReproduce', e.target.value)}
          />
        </Field>

        <Field
          label={impactRequired ? 'Impact (obligatoire pour P1 et P2)' : 'Impact (facultatif)'}
          error={fieldErrors.impact}
        >
          <textarea
            rows="3"
            value={form.impact}
            onChange={(e) => update('impact', e.target.value)}
          />
        </Field>

        {globalError && Object.keys(fieldErrors).length === 0 && (
          <p className="message error" role="alert">{globalError}</p>
        )}

        <button type="submit" disabled={submitting}>
          {submitting ? 'Création…' : 'Créer le ticket'}
        </button>
      </form>
    </section>
  )
}

function Field({ label, error, children }) {
  return (
    <label className="field">
      <span>{label}</span>
      {children}
      {error && <span className="field-error" role="alert">{error}</span>}
    </label>
  )
}