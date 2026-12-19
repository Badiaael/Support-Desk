import { useEffect, useState } from 'react'
import { listClients, listTickets } from '../api'
import { useAuth } from '../AuthContext'
import TicketFilters from '../components/TicketFilters'
import TicketTable from '../components/TicketTable'

const PAGE_SIZE = 10
const EMPTY_FILTERS = { status: '', priority: '', clientId: '', overdue: false }

export default function TicketListPage() {
  const { user, isClient } = useAuth()

  const [filters, setFilters] = useState(EMPTY_FILTERS)
  const [sort, setSort] = useState('createdAt,desc')
  const [page, setPage] = useState(0)
  const [clients, setClients] = useState([])
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    if (isClient) return
    listClients()
      .then(setClients)
      .catch(() => setClients([]))
  }, [isClient])

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError(null)

    listTickets({ filters, page, size: PAGE_SIZE, sort })
      .then((result) => {
        if (!cancelled) setData(result)
      })
      .catch((err) => {
        if (!cancelled) setError(err.message)
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })

    return () => {
      cancelled = true
    }
  }, [filters, sort, page])

  function handleFiltersChange(newFilters) {
    setFilters(newFilters)
    setPage(0)
  }

  function handleSortChange(newSort) {
    setSort(newSort)
    setPage(0)
  }

  return (
    <section>
      <h2>{isClient ? 'Tickets de ' + user.clientName : 'Tickets'}</h2>

      <TicketFilters
        filters={filters}
        onFiltersChange={handleFiltersChange}
        sort={sort}
        onSortChange={handleSortChange}
        clients={clients}
      />

      {error && (
        <p className="message error" role="alert">
          Impossible de charger les tickets : {error}
        </p>
      )}

      {loading && <p className="message">Chargement…</p>}

      {!loading && !error && data && data.content.length === 0 && (
        <p className="message">Aucun ticket ne correspond à ces filtres.</p>
      )}

      {!error && data && data.content.length > 0 && (
        <>
          <p className="message">
            {data.totalElements} ticket(s) · page {data.page + 1} sur {data.totalPages}
          </p>
          <TicketTable tickets={data.content} />
          <div className="pagination">
            <button disabled={page === 0 || loading} onClick={() => setPage(page - 1)}>
              Précédent
            </button>
            <button
              disabled={page + 1 >= data.totalPages || loading}
              onClick={() => setPage(page + 1)}
            >
              Suivant
            </button>
          </div>
        </>
      )}
    </section>
  )
}