import { PRIORITY_LABELS , STATUS_LABELS} from "./Badge";

const SORT_OPTIONS = [
    { value: 'createdAt,desc', label: 'Plus récents' },
    { value: 'createdAt,asc', label: 'Plus anciens' },
    { value: 'priority,asc', label: 'Priorité (P1 d\'abord)' },
    { value: 'dueAt,asc', label: 'Échéance la plus proche' },
]

export default function TicketFilters({ filters, onFiltersChange, sort, onSortChange, clients }){
    function update(field, value) {
        onFiltersChange({ ...filters, [field]: value }) // '...' Spread Operator (Il permet de copier les propriétés d'un objet dans un nouvel objet)
    }
    return (
        <div className="filters">
        <label>
            Statut
            <select value={filters.status} onChange={(e) => update('status', e.target.value)}>
                <option value="">Tous</option>
              {Object.entries(STATUS_LABELS).map(([code, label]) => (
                <option key={code} value={code}>{label}</option>
            ))}
            </select>
        </label>

        <label>
        Priorité
            <select value={filters.priority} onChange={(e) => update('priority', e.target.value)}>
                <option value="">Toutes</option>
              {Object.entries(PRIORITY_LABELS).map(([code, label]) => (
                <option key={code} value={code}>{label}</option>
              ))}
            </select>
        </label>

        <label>
        Client
            <select value={filters.clientId} onChange={(e) => update('clientId', e.target.value)}>
              <option value="">Tous</option>
              {clients.map((client) => (
              <option key={client.id} value={client.id}>{client.name}</option>
              ))}
            </select>
        </label>

        <label>
        Tri
            <select value={sort} onChange={(e) => onSortChange(e.target.value)}>
              {SORT_OPTIONS.map((option) => (
                <option key={option.value} value={option.value}>{option.label}</option>
              ))}
            </select>
        </label>

        <label className="checkbox">
            <input
                type="checkbox"
                checked={filters.overdue}
                onChange={(e) => update('overdue', e.target.checked)}
            />
        En retard seulement
        </label>
    </div>
    )
}