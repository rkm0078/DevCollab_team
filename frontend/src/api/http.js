
const API_BASE_URL = '/api'

function getCookie(name) {
  const cookie = document.cookie
    .split('; ')
    .find((item) => item.startsWith(`${name}=`))

  return cookie
    ? decodeURIComponent(cookie.substring(name.length + 1))
    : null
}

export async function apiRequest(endpoint, options = {}) {
  const { token, headers = {}, ...requestOptions } = options

  const method = (requestOptions.method || 'GET').toUpperCase()
  const csrfToken = getCookie('XSRF-TOKEN')

  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...requestOptions,
    headers: {
      ...(requestOptions.body
        ? { 'Content-Type': 'application/json' }
        : {}),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(csrfToken && !['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(method)
        ? { 'X-XSRF-TOKEN': csrfToken }
        : {}),
      ...headers,
    },
  })

  const contentType = response.headers.get('content-type')
  const data = contentType?.includes('application/json')
    ? await response.json()
    : null

  if (!response.ok) {
    const error = new Error(
      data?.message || data?.error || `Request failed (${response.status})`,
    )
    error.status = response.status
    error.data = data
    throw error
  }

  return data
}
