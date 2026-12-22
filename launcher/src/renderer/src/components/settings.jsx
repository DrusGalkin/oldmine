import { useState } from 'react'

export default function Settings({ options, onSave }) {
  const [error, setError] = useState('')

  function submit(event) {
    event.preventDefault()
    const { minimum, maximum } = Object.fromEntries(new FormData(event.currentTarget))
    if (Number(minimum) > Number(maximum)) {
      setError('Минимум должен быть меньше максимума или равен ему.')
      return
    }
    const memory = { minMemory: minimum + 'M', maxMemory: maximum + 'M' }
    Object.entries(memory).forEach(([key, value]) => localStorage.setItem(key, value))
    onSave(memory)
  }

  return (
    <section className="panel stack" aria-labelledby="settings-title">
      <h2 id="settings-title">Память Java</h2>
      <form className="stack" onSubmit={submit}>
        <div className="memory-fields">
          <label>Минимум, МБ
            <input type="number" name="minimum" min="1" required defaultValue={parseInt(options.minMemory, 10)} />
          </label>
          <label>Максимум, МБ
            <input type="number" name="maximum" min="1" required defaultValue={parseInt(options.maxMemory, 10)} />
          </label>
        </div>
        {error && <p className="error" role="alert">{error}</p>}
        <button className="button primary">Сохранить</button>
      </form>
    </section>
  )
}
