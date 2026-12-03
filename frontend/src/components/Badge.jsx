const STATUS_LABELS = {
    NEW: 'Nouveau',
    IN_PROGRESS: 'En cours',
    WAITING_CLIENT: 'En attente client',
    RESOLVED: 'Résolu',
    CLOSED: 'fermé',
}

export const PRIORITY_LABELS = {
    P1: 'P1 Bloquant',
    P2: 'P2 Majeur',
    P3: 'P3 Mineur',
    P4: 'P4 Évolution',
}

export {STATUS_LABELS}

export function PriorityBadge ({priority}){
    return (
        <span className={'badge priority-' + priority.toLowerCase()}>
            {PRIORITY_LABELS[priority] ?? priority}
        </span>
    )
}

export function StatusBadge ({status}){
    return (
        <span className={'badge status-' + status.toLowerCase()}>
            {STATUS_LABELS[status] ?? status}
        </span>
    )
}