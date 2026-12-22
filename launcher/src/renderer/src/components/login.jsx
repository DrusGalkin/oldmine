import { useState } from 'react'
import { login, register } from '../api/auth'

export default function Login({ onLogin }) {
  const [registering, setRegistering] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  async function submit(event) {
    event.preventDefault()
    const { name, email, password, repeat } = Object.fromEntries(new FormData(event.currentTarget))
    setError('')
    if (registering && password !== repeat) {
      setError('Пароли не совпадают.')
      return
    }

    setBusy(true)
    try {
      if (registering) await register(name, email, password)
      onLogin(await login(email, password))
    } catch (failure) {
      setError(failure.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <section className="panel account-panel" aria-labelledby="account-title">
      <h2 id="account-title">{registering ? 'Создать аккаунт' : 'Вход в аккаунт'}</h2>
      <form className="stack" onSubmit={submit}>
        <fieldset className="stack" disabled={busy}>
          {registering && (
            <label>Ник в Minecraft
              <input name="name" autoComplete="nickname" required minLength={3} maxLength={16}
                pattern="[A-Za-z0-9_]{3,16}" title="От 3 до 16 латинских букв, цифр или символов подчёркивания" />
            </label>
          )}
          <label>Электронная почта
            <input name="email" type="email" autoComplete="username" placeholder="player@example.com" required />
          </label>
          <label>Пароль
            <input key={String(registering)} name="password" type="password" required
              minLength={registering ? 8 : undefined} maxLength={registering ? 32 : undefined}
              autoComplete={registering ? 'new-password' : 'current-password'} />
          </label>
          {registering && (
            <label>Повторите пароль
              <input name="repeat" type="password" autoComplete="new-password" required />
            </label>
          )}
        </fieldset>
        {error && <p className="error" role="alert">{error}</p>}
        <button className="button primary" disabled={busy}>
          {busy ? 'Подождите…' : registering ? 'Зарегистрироваться' : 'Войти'}
        </button>
        <button className="text-button" type="button" disabled={busy} onClick={() => {
          setRegistering(!registering)
          setError('')
        }}>
          {registering ? 'Уже есть аккаунт? Войти' : 'Создать аккаунт'}
        </button>
      </form>
    </section>
  )
}
