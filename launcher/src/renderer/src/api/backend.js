export async function request(route, method = 'GET', data) {
  const response = await window.electronAPI.request({ route, method, data })
  const { status } = response
  if (status === 204) return null
  if (status >= 200 && status < 300 && response.data) return response.data

  const detail = response.data?.error ?? response.data?.message
  let message = 'Не удалось выполнить запрос. Попробуйте ещё раз.'
  if (status === 0 || status >= 500) {
    message = 'Сервер Oldmine сейчас недоступен. Попробуйте позже.'
  } else if (status === 401) {
    message = 'Сессия завершилась. Войдите снова.'
  } else if (typeof detail === 'string') {
    message = detail
  }

  throw Object.assign(new Error(message), { status })
}
