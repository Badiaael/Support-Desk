let unauthorizedHandler = null

export function setUnauthorizedHandler(handler) {
  unauthorizedHandler = handler
}

async function request(url, options) {
  const response = await fetch(url, options)

  if (!response.ok) {
    let body = null
    try {
      body = await response.json()
    } catch {
      // réponse sans JSON : on garde le code HTTP
    }
    if (response.status === 401 && unauthorizedHandler && !url.startsWith('/api/auth/')) {
      unauthorizedHandler()
    }
    const error = new Error(body?.message ?? 'Erreur HTTP ' + response.status)
    error.status = response.status
    error.details = body?.details ?? {}
    throw error
  }

  if (response.status === 204) return null
  return response.json()
}

function jsonRequest(method, url, payload) {
  return request(url, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

// --- authentification ---
export function login(username, password) {
  return jsonRequest('POST', '/api/auth/login', { username, password })
}

export function getMe() {
  return request('/api/auth/me')
}

export function logout() {
  return fetch('/api/auth/logout', { method: 'POST' })
}

// --- clients ---
export function listClients() {
  return request('/api/clients')
}

export function createClient(payload) {
  return jsonRequest('POST', '/api/clients', payload)
}

// --- tickets ---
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
  return jsonRequest('POST', '/api/tickets', payload)
}

export function changeStatus(id, status) {
  return jsonRequest('PATCH', '/api/tickets/' + id + '/status', { status })
}

export function addComment(id, payload) {
  return jsonRequest('POST', '/api/tickets/' + id + '/comments', payload)
}

// --- rapport ---
export function getMonthlyReport(clientId, month) {
  const params = new URLSearchParams({ clientId, month })
  return request('/api/reports/monthly?' + params.toString())
}

// --- administration des comptes ---
export function listUsers() {
  return request('/api/admin/users')
}

export function createUser(payload) {
  return jsonRequest('POST', '/api/admin/users', payload)
}

export function setUserEnabled(id, enabled) {
  return jsonRequest('PATCH', '/api/admin/users/' + id + '/enabled', { enabled })
}

export function resetUserPassword(id, password) {
  return jsonRequest('PATCH', '/api/admin/users/' + id + '/password', { password })
}

export function deleteUser(id) {
  return request('/api/admin/users/' + id, { method: 'DELETE' })
}