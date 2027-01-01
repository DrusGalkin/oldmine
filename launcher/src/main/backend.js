import { ipcMain } from 'electron'

export const apiUrl = 'http://localhost:4000/api'
const accountRoutes = {
  'POST auth/login': true,
  'POST auth/register': true,
  'GET auth/media/art': true,
  'GET auth/profile': true,
  'GET auth/logout': true
}

export function registerBackend() {
  ipcMain.handle('oldmine-api', async ({ sender }, { method, route, data }) => {
    const accountRoute = Object.hasOwn(accountRoutes, `${method} ${route}`)
    const upload = method === 'POST' && /^(skins|cloaks)\/$/.test(route)
    const cosmetic = (method === 'GET' || method === 'DELETE') && /^(skins|cloaks)\/\d+$/.test(route)
    const image = method === 'GET' && /^(skins|cloaks)\/uploads\/[A-Za-z0-9_]{3,16}\.png$/.test(route)
    const artwork = method === 'GET' && /^auth\/media\/files\/[1-9]\d*$/.test(route)
    if (!artwork && !accountRoute && !upload && !cosmetic && !image) {
      return { status: 400, data: { error: 'Недопустимый запрос' } }
    }

    const options = {
      method,
      credentials: 'include',
      cache: 'no-store',
      redirect: 'error',
      signal: AbortSignal.timeout(upload ? 60000 : 10000)
    }
    if (upload) {
      if (!(data?.bytes instanceof ArrayBuffer) || data.bytes.byteLength > 1024 * 1024) {
        return { status: 400, data: { error: 'Выберите PNG размером до 1 МБ.' } }
      }
      options.body = new FormData()
      options.body.append(route === 'skins/' ? 'skin' : 'cloak',
        new Blob([data.bytes], { type: 'image/png' }), 'image.png')
    } else if (method === 'POST') {
      options.headers = { 'Content-Type': 'application/json' }
      options.body = JSON.stringify(data)
    }

    try {
      const response = await sender.session.fetch(`${apiUrl}/${route}`, options)
      if ((image || artwork) && response.ok) {
        const mime = artwork ? 'image/jpeg' : 'image/png'
        const contentType = response.headers.get('content-type')
        if (contentType !== mime) return { status: 502 }
        const bytes = Buffer.from(await response.arrayBuffer())
        return { status: response.status, data: `data:${mime};base64,${bytes.toString('base64')}` }
      }
      const payload = await response.json().catch(() => null)
      // Electron keeps the HttpOnly cookie in its session. The UI only needs the user.
      if (route === 'auth/login' && response.ok) {
        return { status: response.status, data: payload?.user ?? null }
      }
      return { status: response.status, data: payload }
    } catch {
      if (options.signal.aborted) {
        return { status: 408, data: { error: upload
          ? 'Сервер долго обрабатывает загрузку. Проверьте скин после обновления профиля.'
          : 'Сервер не ответил вовремя. Попробуйте ещё раз.' } }
      }
      return { status: 0 }
    }
  })
}
