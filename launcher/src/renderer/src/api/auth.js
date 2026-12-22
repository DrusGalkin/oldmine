import { request } from './backend'

async function account(promise) {
  const user = await promise
  const normalized = {
    id: user.id ?? user.ID,
    name: user.name ?? user.Name,
    email: user.email ?? user.Email,
    payment: user.payment ?? user.Payment,
    admin: user.admin ?? user.Admin
  }
  if (!Number.isInteger(normalized.id) || !normalized.name || !normalized.email) {
    throw new Error('Сервер вернул неполные данные аккаунта.')
  }
  return normalized
}

export function login(email, password) {
  return account(request('auth/login', 'POST', { email: email.trim().toLowerCase(), password }))
}

export function register(name, email, password) {
  return request('auth/register', 'POST', { name: name.trim(), email, password })
}

export function profile() {
  return account(request('auth/profile'))
}

export function logout() {
  return request('auth/logout')
}
