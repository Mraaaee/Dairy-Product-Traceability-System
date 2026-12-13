type ApiResponse<T> = {
  code: string
  message: string
  data: T
}

const TOKEN_KEY = 'dairy_trace_token'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function setToken(token: string) {
  if (!token) localStorage.removeItem(TOKEN_KEY)
  else localStorage.setItem(TOKEN_KEY, token)
}

export async function apiRequest<T>(path: string, init?: RequestInit): Promise<T> {
  const headers = new Headers(init?.headers || {})
  if (!headers.has('Content-Type') && init?.body) headers.set('Content-Type', 'application/json')
  const token = getToken()
  if (token) headers.set('Authorization', `Bearer ${token}`)

  const res = await fetch(path, { ...init, headers })
  const text = await res.text()
  let json: ApiResponse<T>
  try {
    json = JSON.parse(text)
  } catch {
    throw new Error(text || '请求失败')
  }

  if (!res.ok) throw new Error(json?.message || `请求失败(${res.status})`)
  if (!json || json.code !== '0') throw new Error(json?.message || '请求失败')
  return json.data
}
