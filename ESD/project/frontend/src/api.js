const BASE_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api'

async function request(path, options = {}) {
  const response = await fetch(`${BASE_URL}${path}`, { credentials: 'include', ...options })
  if (!response.ok) {
    let body = {}
    try { body = await response.json() } catch { /* The status text is enough. */ }
    throw new Error(body.detail ?? response.statusText ?? 'Request failed.')
  }
  return response.status === 204 ? null : response.json()
}

export const api = {
  me: () => request('/me'),
  logout: () => request('/logout', { method: 'POST' }),
  faculty: (search = '') => request(`/faculty?search=${encodeURIComponent(search)}`),
  facultyById: (employeeId) => request(`/faculty/${encodeURIComponent(employeeId)}`),
  courses: (employeeId) => request(`/courses/available-for-assignment?facultyId=${encodeURIComponent(employeeId)}`),
  saveFaculty: (oldEmployeeId, data) => request(`/faculty/${encodeURIComponent(oldEmployeeId)}`, {
    method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data)
  }),
  uploadPhoto: (employeeId, file) => {
    const form = new FormData()
    form.append('file', file)
    return request(`/faculty/${encodeURIComponent(employeeId)}/photo`, { method: 'POST', body: form })
  },
  photoUrl: (storedName) => storedName ? `${BASE_URL}/photos/${encodeURIComponent(storedName)}` : null,
  googleLogin: () => { window.location.assign('http://localhost:8080/oauth2/authorization/google') }
}
