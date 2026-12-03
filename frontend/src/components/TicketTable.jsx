import { PriorityBadge, StatusBadge } from './Badge'

const dateFormat = new Intl.DateTimeFormat('fr-FR', {
    dateStyle: 'short',
    timeStyle: 'short',
})

function formatDate(isoString) {
    return isoString ? dateFormat.format(new Date(isoString)) : '-'
}

export default function TicketTable({ tickets }) {
    return (
    <div className="table-wrapper">
      <table>
        <thead>
          <tr>
            <th>#</th>
            <th>Titre</th>
            <th>Client</th>
            <th>Application</th>
            <th>Priorité</th>
            <th>Statut</th>
            <th>Créé le</th>
            <th>Échéance</th>
          </tr>
        </thead>
        <tbody>
          {tickets.map((ticket) => (
            <tr key={ticket.id} className={ticket.overdue ? 'overdue' : ''}>
              <td>{ticket.id}</td>
              <td>{ticket.title}</td>
              <td>{ticket.clientName}</td>
              <td>{ticket.application}</td>
              <td><PriorityBadge priority={ticket.priority} /></td>
              <td><StatusBadge status={ticket.status} /></td>
              <td>{formatDate(ticket.createdAt)}</td>
              <td>{formatDate(ticket.dueAt)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}