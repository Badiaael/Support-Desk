const dateFormat = new Intl.DateTimeFormat('fr-FR', {
  dateStyle: 'short',
  timeStyle: 'short',
})

export function formatDate(isoString) {
  return isoString ? dateFormat.format(new Date(isoString)) : '-'
}