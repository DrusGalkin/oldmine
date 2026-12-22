import { useEffect, useState } from 'react'
import { ReactSkinview3d } from 'react-skinview3d'
import { request } from '../api/backend'
import defaultSkin from '../assets/images/default.png'

async function loadCosmetic(kind, { id, name }, saved = false) {
  try {
    if (!saved && !(await request(`${kind}/${id}`)).path) return null
    return await request(`${kind}/uploads/${encodeURIComponent(name)}.png`)
  } catch (error) {
    if (error.status === 404) return null
    throw error
  }
}

export default function Profile({ user, onLogout, signingOut, onExpired }) {
  const [assets, setAssets] = useState({})
  const [kind, setKind] = useState('skins')
  const [busy, setBusy] = useState(false)
  const [feedback, setFeedback] = useState(null)
  const cloak = kind === 'cloaks'

  useEffect(() => {
    let ignore = false
    for (const item of ['skins', 'cloaks']) {
      loadCosmetic(item, user).then(asset => {
        if (!ignore) setAssets(previous => ({ ...previous, [item]: asset }))
      }).catch(error => {
        if (!ignore) {
          setAssets(previous => ({ ...previous, [item]: null }))
          setFeedback({ error: true, text: error.message })
        }
      })
    }
    return () => { ignore = true }
  }, [user])

  async function update(file) {
    setFeedback(null)
    if (file && (!/\.png$/i.test(file.name) || file.size > 1024 * 1024)) {
      setFeedback({ error: true, text: 'Выберите PNG размером до 1 МБ.' })
      return
    }

    setBusy(true)
    try {
      if (file) {
        await request(`${kind}/`, 'POST', { bytes: await file.arrayBuffer() })
      } else {
        await request(`${kind}/${user.id}`, 'DELETE')
      }
      if (file) {
        try {
          const asset = await loadCosmetic(kind, user, true)
          if (!asset) throw new Error('Изображение пока недоступно.')
          setAssets(previous => ({ ...previous, [kind]: asset }))
          setFeedback({ text: 'Изображение сохранено.' })
        } catch {
          setFeedback({ text: 'Изображение сохранено. Предпросмотр пока недоступен. Обновите профиль.' })
        }
      } else {
        setAssets(previous => ({ ...previous, [kind]: null }))
        setFeedback({ text: 'Изображение удалено.' })
      }
    } catch (error) {
      if (error.status === 401) onExpired()
      else setFeedback({ error: true, text: error.message })
    } finally {
      setBusy(false)
    }
  }

  const controlsDisabled = busy || signingOut
  return (
    <section className="panel stack" aria-labelledby="profile-title">
      <div className="profile-heading">
        <div>
          <h2 id="profile-title">{user.name}</h2>
          <p>{user.email}</p>
        </div>
        <button className="text-button" disabled={controlsDisabled} onClick={onLogout}>Выйти</button>
      </div>
      <div className="character" aria-label="Предпросмотр персонажа">
        <ReactSkinview3d skinUrl={assets.skins || defaultSkin} capeUrl={assets.cloaks || undefined}
          width={200} height={200} />
      </div>
      {(user.payment || user.admin) && (
        <div className="actions">
          <button className="button secondary" aria-pressed={!cloak} disabled={controlsDisabled}
            onClick={() => { setKind('skins'); setFeedback(null) }}>Скин</button>
          <button className="button secondary" aria-pressed={cloak} disabled={controlsDisabled}
            onClick={() => { setKind('cloaks'); setFeedback(null) }}>Плащ</button>
        </div>
      )}
      <div className="actions">
        <label className="button primary upload-button">
          {busy ? 'Сохраняем…' : cloak ? 'Загрузить плащ' : 'Загрузить скин'}
          <input type="file" accept=".png,image/png" disabled={controlsDisabled || assets[kind] === undefined}
            onChange={event => {
              const file = event.currentTarget.files[0]
              event.currentTarget.value = ''
              if (file) void update(file)
            }} />
        </label>
        {assets[kind] && (
          <button className="button secondary" disabled={controlsDisabled} onClick={() => update()}>
            Удалить
          </button>
        )}
      </div>
      {feedback && <p role={feedback.error ? 'alert' : 'status'} className={feedback.error ? 'error' : ''}>{feedback.text}</p>}
    </section>
  )
}
