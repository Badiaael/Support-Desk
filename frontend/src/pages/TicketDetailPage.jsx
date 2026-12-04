import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { addComment, changeStatus, getTicket } from '../api'
import { PriorityBadge, STATUS_LABELS, StatusBadge } from '../components/Badge'
import { formatDate } from '../format'

const EMPTY_COMMENT = { author: '', body: '' }

export default function TicketDetailPage() {
  const { id } = useParams()
  const [ticket, setTicket] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  const [statusBusy, setStatusBusy] = useState(false)
  const [statusError, setStatusError] = useState(null)

  const [comment, setComment] = useState(EMPTY_COMMENT)
  const [commentErrors, setCommentErrors] = useState({})
  const [commentGlobalError, setCommentGlobalError] = useState(null)
  const [commentBusy, setCommentBusy] = useState(false)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError(null)

    getTicket(id)
      .then((result) => {
        if (!cancelled) setTicket(result)
      })
      .catch((err) => {
        if (!cancelled) {
          setError(err.status === 404 ? 'Ce ticket n\'existe pas.' : err.message)
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })

    return () => {
      cancelled = true
    }
  }, [id])

  async function handleStatusChange(target) {
    setStatusBusy(true)
    setStatusError(null)
    try {
      const updated = await changeStatus(id, target)
      setTicket(updated)
    } catch (err) {
      setStatusError(err.message)
    } finally {
      setStatusBusy(false)
    }
  }

  async function handleCommentSubmit(event) {
    event.preventDefault()
    setCommentBusy(true)
    setCommentErrors({})
    setCommentGlobalError(null)
    try {
      const created = await addComment(id, comment)
      setTicket((current) => ({ ...current, comments: [...current.comments, created] }))
      setComment(EMPTY_COMMENT)
    } catch (err) {
      setCommentErrors(err.details ?? {})
      setCommentGlobalError(err.message)
    } finally {
      setCommentBusy(false)
    }
  }

  if (loading) return <p className="message">Chargement…</p>

  if (error) {
    return (
      <section>
        <p className="message error" role="alert">{error}</p>
        <Link to="/">Retour à la liste</Link>
      </section>
    )
  }

  return (
    <section className="ticket-detail">
      <Link to="/">← Retour à la liste</Link>

      <h2>#{ticket.id} · {ticket.title}</h2>

      <div className="detail-badges">
        <PriorityBadge priority={ticket.priority} />
        <StatusBadge status={ticket.status} />
        {ticket.overdue && <span className="badge overdue-badge">En retard</span>}
      </div>

      <dl className="detail-grid">
        <dt>Client</dt><dd>{ticket.clientName}</dd>
        <dt>Application</dt><dd>{ticket.application}</dd>
        <dt>Créé le</dt><dd>{formatDate(ticket.createdAt)}</dd>
        <dt>Échéance</dt><dd>{formatDate(ticket.dueAt)}</dd>
        <dt>Résolu le</dt><dd>{formatDate(ticket.resolvedAt)}</dd>
      </dl>

      <h3>Description</h3>
      <p className="pre-text">{ticket.description}</p>

      {ticket.stepsToReproduce && (
        <>
          <h3>Étapes de reproduction</h3>
          <p className="pre-text">{ticket.stepsToReproduce}</p>
        </>
      )}

      {ticket.impact && (
        <>
          <h3>Impact</h3>
          <p className="pre-text">{ticket.impact}</p>
        </>
      )}

      <h3>Changer le statut</h3>
      {ticket.allowedTransitions.length === 0 ? (
        <p className="message">Ce ticket est clos : aucun changement possible.</p>
      ) : (
        <div className="status-actions">
          {ticket.allowedTransitions.map((target) => (
            <button
              key={target}
              disabled={statusBusy}
              onClick={() => handleStatusChange(target)}
            >
              Passer à : {STATUS_LABELS[target] ?? target}
            </button>
          ))}
        </div>
      )}
      {statusError && <p className="message error" role="alert">{statusError}</p>}

      <h3>Commentaires ({ticket.comments.length})</h3>
      {ticket.comments.length === 0 && <p className="message">Aucun commentaire.</p>}
      <ul className="comments">
        {ticket.comments.map((c) => (
          <li key={c.id}>
            <strong>{c.author}</strong>
            <span className="comment-date"> · {formatDate(c.createdAt)}</span>
            <p className="pre-text">{c.body}</p>
          </li>
        ))}
      </ul>

      <form onSubmit={handleCommentSubmit} className="ticket-form" noValidate>
        <label className="field">
          <span>Auteur</span>
          <input
            value={comment.author}
            onChange={(e) => setComment({ ...comment, author: e.target.value })}
          />
          {commentErrors.author && <span className="field-error" role="alert">{commentErrors.author}</span>}
        </label>

        <label className="field">
          <span>Commentaire (1 à 2 000 caractères)</span>
          <textarea
            rows="3"
            value={comment.body}
            onChange={(e) => setComment({ ...comment, body: e.target.value })}
          />
          {commentErrors.body && <span className="field-error" role="alert">{commentErrors.body}</span>}
        </label>

        {commentGlobalError && Object.keys(commentErrors).length === 0 && (
          <p className="message error" role="alert">{commentGlobalError}</p>
        )}

        <button type="submit" disabled={commentBusy}>
          {commentBusy ? 'Envoi…' : 'Ajouter le commentaire'}
        </button>
      </form>
    </section>
  )
}