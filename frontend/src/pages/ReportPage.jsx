import { useEffect, useState } from 'react'
import { getMonthlyReport, listClients } from '../api'
import { PRIORITY_LABELS } from '../components/Badge'

function currentMonth() {
  const now = new Date()
  const month = String(now.getUTCMonth() + 1).padStart(2, '0')
  return now.getUTCFullYear() + '-' + month
}

function formatPercent(value) {
  return value === null || value === undefined ? '-' : value.toFixed(1) + ' %'
}

function formatHours(value) {
  return value === null || value === undefined ? '-' : value.toFixed(1) + ' h'
}

export default function ReportPage() {
  const [clients, setClients] = useState([])
  const [clientId, setClientId] = useState('')
  const [month, setMonth] = useState(currentMonth())

  const [report, setReport] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)
  const [clientsError, setClientsError] = useState(null)

  useEffect(() => {
    listClients()
      .then(setClients)
      .catch(() => setClientsError('Impossible de charger la liste des clients'))
  }, [])

  useEffect(() => {
    if (!clientId || !month) {
      setReport(null)
      return
    }

    let cancelled = false
    setLoading(true)
    setError(null)

    getMonthlyReport(clientId, month)
      .then((result) => {
        if (!cancelled) setReport(result)
      })
      .catch((err) => {
        if (!cancelled) {
          setReport(null)
          setError(err.details?.month ?? err.message)
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })

    return () => {
      cancelled = true
    }
  }, [clientId, month])

  return (
    <section>
      <h2>Rapport mensuel</h2>

      <div className="filters">
        <label>
          Client
          <select value={clientId} onChange={(e) => setClientId(e.target.value)}>
            <option value="">Choisir un client</option>
            {clients.map((c) => (
              <option key={c.id} value={c.id}>{c.name}</option>
            ))}
          </select>
        </label>

        <label>
          Mois
          <input type="month" value={month} onChange={(e) => setMonth(e.target.value)} />
        </label>
      </div>

      {clientsError && <p className="message error" role="alert">{clientsError}</p>}
      {error && <p className="message error" role="alert">{error}</p>}
      {loading && <p className="message">Chargement…</p>}

      {!clientId && !loading && (
        <p className="message">Choisissez un client et un mois pour afficher le rapport.</p>
      )}

      {report && !loading && (
        <>
          <h3>{report.clientName} · {report.month}</h3>

          {report.totalTickets === 0 ? (
            <p className="message">Aucun ticket créé ce mois-ci pour ce client.</p>
          ) : (
            <div className="table-wrapper">
              <table className="report-table">
                <tbody>
                  <tr><th>Tickets créés</th><td>{report.totalTickets}</td></tr>
                  {Object.entries(PRIORITY_LABELS).map(([code, label]) => (
                    <tr key={code}>
                      <th>{label}</th>
                      <td>{report.ticketsByPriority[code] ?? 0}</td>
                    </tr>
                  ))}
                  <tr><th>Tickets résolus</th><td>{report.resolvedTickets}</td></tr>
                  <tr>
                    <th>Résolus dans l'échéance</th>
                    <td>{formatPercent(report.resolvedWithinDeadlinePercent)}</td>
                  </tr>
                  <tr>
                    <th>Délai moyen de résolution</th>
                    <td>{formatHours(report.averageResolutionHours)}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          )}
        </>
      )}
    </section>
  )
}