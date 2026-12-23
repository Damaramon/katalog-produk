let csrf

export async function api(url, { method = 'GET', data, signal } = {}) {
  const headers = {}
  if (method !== 'GET') headers['X-CSRF-TOKEN'] = csrf

  let body = data
  if (data && !(data instanceof URLSearchParams)) {
    headers['Content-Type'] = 'application/json'
    body = JSON.stringify(data)
  }

  const res = await fetch('/api/' + url, { method, headers, body, signal })
  const json = res.headers.get('content-type')?.includes('application/json') ? await res.json() : null

  if (!res.ok) {
    if (res.status === 403 || (res.status === 401 && url !== 'auth/login')) {
      window.dispatchEvent(new Event('session-expired'))
    }
    const [msg] = Object.values(json?.fields || {})
    throw new Error(msg || json?.message || 'Request gagal, coba lagi.')
  }
  if (url === 'auth/session') csrf = json.csrfToken
  return json
}
