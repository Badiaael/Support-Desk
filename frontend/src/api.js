async function request(url, options) {
  const response = await fetch(url, options)

  if (!response.ok) {
    let body = null
    try {
      body = await response.json()
    } catch {
      // réponse sans JSON : on garde le code HTTP
    }
    const error = new Error(body?.message ?? 'Erreur HTTP ' + response.status)
    error.status = response.status
    error.details = body?.details ?? {}
    throw error
  }

  return response.json()
}

export function listClients() {
  return request('/api/clients')
}

export function listTickets({ filters, page, size, sort }) {
  const params = new URLSearchParams()

  if (filters.status) params.set('status', filters.status)
  if (filters.priority) params.set('priority', filters.priority)
  if (filters.clientId) params.set('clientId', filters.clientId)
  if (filters.overdue) params.set('overdue', 'true')

  params.set('page', page)
  params.set('size', size)
  params.set('sort', sort)

  return request('/api/tickets?' + params.toString())
}

export function getTicket(id) {
  return request('/api/tickets/' + id)
}

export function createTicket(payload) {
  return request('/api/tickets', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function changeStatus(id, status) {
  return request('/api/tickets/' + id + '/status', {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ status }),
  })
}

export function addComment(id, payload) {
  return request('/api/tickets/' + id + '/comments', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function getMonthlyReport(clientId, month) {
  const params = new URLSearchParams({ clientId, month })
  return request('/api/reports/monthly?' + params.toString())
}