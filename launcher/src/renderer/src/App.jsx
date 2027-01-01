import { request } from './api/backend'
import { useCallback, useEffect, useRef, useState } from 'react'
import { logout, profile } from './api/auth'
import Login from './components/login'
import Profile from './components/profile'
import Settings from './components/settings'

const updateMessages = {
  current: 'Установлена последняя версия.',
  available: 'Доступна новая версия. Нажмите на шестерёнку, чтобы обновить клиент.',
  installed: 'Клиент обновлён.'
}

const stages = {
  preparing: 'Проверяем файлы…',
  checking: 'Проверяем обновления…',
  downloading: 'Скачиваем клиент…',
  extracting: 'Распаковываем архив…',
  installing: 'Устанавливаем клиент…',
  launching: 'Запускаем игру…'
}

const megabytes = bytes => (bytes / 1048576).toFixed(1).replace('.', ',')

function renderProgress(progress) {
  const { stage, current, total, speed } = progress
  const percent = total > 0 ? Math.min(100, Math.floor(current * 100 / total)) : undefined
  return (
    <div className="client-progress">
      <div className="progress-info">
        <span role="status">{stages[stage]}</span>
        <span className="progress-numbers">
          {stage === 'downloading' && <>
            {megabytes(current)}{total > 0 && ` из ${megabytes(total)}`} МБ
            {speed > 0 && ` · ${megabytes(speed)} МБ/с`}
          </>}
          {percent !== undefined && <strong>{percent}%</strong>}
        </span>
      </div>
      <progress aria-label={stages[stage]} max="100" value={percent} />
    </div>
  )
}

function useArtwork() {
  const [style, setStyle] = useState({})
  useEffect(() => {
    let stopped = false
    let timer
    let previous = ''
    async function refresh() {
      try {
        const art = await request('auth/media/art')
        const slots = ['launcher-bg', 'launcher-cover']
        const version = slots.map(slot => art[slot]).join(':')
        if (version === previous || stopped) return
        const next = {}
        await Promise.all(slots.map(async slot => {
          if (!art[slot]) return
          const src = await request(`auth/media/files/${art[slot]}`)
          next[`--${slot}`] = `url("${src}")`
        }))
        if (!stopped) {
          previous = version
          setStyle(next)
        }
      } catch {
        // Keep the last working images when offline.
      } finally {
        if (!stopped) timer = setTimeout(refresh, 60000)
      }
    }
    refresh()
    return () => {
      stopped = true
      clearTimeout(timer)
    }
  }, [])
  return style
}

export default function App() {
  const artwork = useArtwork()
  const [user, setUser] = useState(null)
  const [checking, setChecking] = useState(true)
  const [sessionError, setSessionError] = useState('')
  const [signingOut, setSigningOut] = useState(false)
  const [servers, setServers] = useState([])
  const [catalogLoading, setCatalogLoading] = useState(true)
  const [catalogError, setCatalogError] = useState('')
  const [selectedId, setSelectedId] = useState(() => Number(localStorage.getItem('oldmine-server-id')))
  const server = servers.find(item => item.id === selectedId) ?? servers[0]
  const serverPicker = useRef(null)
  const serverPickerButton = useRef(null)
  const [game, setGame] = useState(null)
  const [progress, setProgress] = useState(null)
  const busy = progress !== null
  const [updateStatus, setUpdateStatus] = useState(null)
  const [gameError, setGameError] = useState('')
  const [javaRequired, setJavaRequired] = useState(null)
  const [settings, setSettings] = useState(false)
  const [memory, setMemory] = useState(() => ({
    minMemory: localStorage.getItem('minMemory') || '512M',
    maxMemory: localStorage.getItem('maxMemory') || '1024M'
  }))

  const restoreSession = useCallback(async () => {
    setChecking(true)
    setSessionError('')
    try {
      setUser(await profile())
    } catch (error) {
      if (error.status !== 401) setSessionError(error.message)
    } finally {
      setChecking(false)
    }
  }, [])

  const refreshServers = useCallback(async () => {
    setCatalogLoading(true)
    setCatalogError('')
    try {
      const result = await window.electronAPI.getServers()
      if (result.error) throw new Error(result.error)
      setServers(result.servers)
    } catch (error) {
      setCatalogError(error.message)
    } finally {
      setCatalogLoading(false)
    }
  }, [])

  useEffect(() => {
    let active = true
    setGame(null)
    setUpdateStatus(null)
    setGameError('')
    setJavaRequired(null)
    if (server) {
      window.electronAPI.getMinecraftPath(server.id).then(status => {
        if (active) setGame(status)
      }).catch(() => {
        if (active) setGameError('Не удалось проверить папку игры.')
      })
    }
    return () => { active = false }
  }, [server])

  useEffect(() => { void restoreSession() }, [restoreSession])
  useEffect(() => { void refreshServers() }, [refreshServers])

  async function signOut() {
    setSigningOut(true)
    setSessionError('')
    try {
      await logout()
      setUser(null)
    } catch (error) {
      setSessionError(error.message)
    } finally {
      setSigningOut(false)
    }
  }

  async function runClient(action) {
    setProgress({ stage: action === 'play' ? 'preparing' : 'checking' })
    setJavaRequired(null)
    setGameError('')
    try {
      const result = await window.electronAPI.launchMinecraft(
        server.id, { ...memory, username: user?.name || 'Player' }, setProgress, action
      )
      if (result.status) setUpdateStatus(result.status)
      if (result.installed || result.status === 'installed') setGame({ serverId: server.id, exists: true })
      setJavaRequired(result.javaRequired ?? null)
    } catch (error) {
      const message = error.message.replace(/^.*?Error: /, '')
      setGameError(/fetch failed|timed out|timeout/i.test(message)
        ? 'Нет связи с GitHub. Проверьте подключение и повторите попытку.'
        : message)
    } finally {
      setProgress(null)
    }
  }

  async function openFolder() {
    setGameError('')
    try {
      const result = await window.electronAPI.openFolder(server.id)
      if (!result.success) setGameError(result.error)
    } catch {
      setGameError('Не удалось открыть папку Minecraft.')
    }
  }

  const updateAvailable = updateStatus === 'available'
  const updateLabel = updateAvailable ? 'Обновить клиент' : 'Проверить обновления'
  const hasFolder = game?.serverId === server?.id && game?.exists

  return (
    <div className="launcher" style={artwork}>
      <header className="topbar">
        <div className="layout topbar-inner">
          <div className="brand">OldMine</div>
          <button className="button secondary" onClick={() => setSettings(!settings)}>
            {settings ? 'Закрыть настройки' : 'Настройки'}
          </button>
        </div>
      </header>

      <main className="layout dashboard">
        <div className="stack">
          <section className="hero" aria-labelledby="game-title">
            {hasFolder && (
              <button type="button" className="button secondary update-button"
                title={updateLabel} aria-label={updateLabel} data-available={updateAvailable}
                disabled={catalogLoading || busy} onClick={() => runClient(updateAvailable ? 'update' : 'check')}>
                <svg width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                  strokeWidth="2" strokeLinejoin="round" aria-hidden="true">
                  <path d="M22.47,10.34 22.47,13.66 19.79,13.80 18.78,16.24 20.58,18.23 18.23,20.58 16.24,18.78 13.80,19.79 13.66,22.47 10.34,22.47 10.20,19.79 7.76,18.78 5.77,20.58 3.42,18.23 5.22,16.24 4.21,13.80 1.53,13.66 1.53,10.34 4.21,10.20 5.22,7.76 3.42,5.77 5.77,3.42 7.76,5.22 10.20,4.21 10.34,1.53 13.66,1.53 13.80,4.21 16.24,5.22 18.23,3.42 20.58,5.77 18.78,7.76 19.79,10.20Z" />
                  <circle cx="12" cy="12" r="3.5" />
                </svg>
              </button>
            )}
            <button className="button secondary server-picker-button" type="button"
              ref={serverPickerButton} popoverTarget="server-picker" aria-label="Выбрать клиент">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none"
                stroke="currentColor" strokeWidth="2" aria-hidden="true">
                <path d="M8 6h13M8 12h13M8 18h13M3 6h2M3 12h2M3 18h2" />
              </svg>
              Клиенты
            </button>
            <div id="server-picker" ref={serverPicker} popover="auto" className="server-picker-panel"
              role="region" aria-labelledby="server-list-title">
              <div className="profile-heading">
                <h2 id="server-list-title">Клиенты</h2>
                <button className="text-button" disabled={catalogLoading || busy} onClick={refreshServers}>
                  Обновить
                </button>
              </div>
              {catalogLoading && <p role="status">Загружаем список клиентов…</p>}
              {catalogError && <p className="error" role="alert">{catalogError}</p>}
              {!catalogLoading && !catalogError && servers.length === 0 && <p>Пока нет доступных клиентов.</p>}
              {servers.length > 0 && (
                <ul className="server-list">
                  {servers.map(item => (
                    <li key={item.id}>
                      <button className="server-choice" aria-pressed={item.id === server.id}
                        disabled={busy || catalogLoading} onClick={() => {
                          serverPicker.current.hidePopover()
                          serverPickerButton.current.focus()
                          if (item.id === server.id) return
                          setSelectedId(item.id)
                          localStorage.setItem('oldmine-server-id', String(item.id))
                        }}>
                        <strong>{item.name}</strong>
                        {item.description && <span>{item.description}</span>}
                      </button>
                    </li>
                  ))}
                </ul>
              )}
            </div>
            <h1 id="game-title">{server?.name ?? 'Minecraft'}</h1>
            <div className="hero-content stack">
              {server?.description && <p>{server.description}</p>}
              {!server && <p className="game-status" role="status">
                {catalogLoading ? 'Загружаем список клиентов…' : catalogError || 'Пока нет доступных клиентов.'}
              </p>}
              {server && <>
                <div className="actions">
                  <button className="button primary" disabled={catalogLoading || checking || busy || signingOut} onClick={() => runClient('play')}>
                    {busy ? 'Подождите…' : user ? 'Играть' : 'Играть как гость'}
                  </button>
                  <button className="button secondary" onClick={openFolder} disabled={!hasFolder || catalogLoading || busy}>
                    Папка игры
                  </button>
                </div>
                {progress && renderProgress(progress)}
                {!busy && !gameError && updateStatus && (
                  <p className="game-status" role="status">{updateMessages[updateStatus]}</p>
                )}
                {gameError && <p className="error" role="alert">{gameError}</p>}
                {javaRequired && (
                  <div className="game-status" role="status">
                    <p>Для этой версии Minecraft нужна Java {javaRequired}.</p>
                    <a className="text-button" href={`https://adoptium.net/temurin/releases/?version=${javaRequired}`}
                      target="_blank" rel="noreferrer">Скачать Java {javaRequired}</a>
                    <p>После установки нажмите «Играть» ещё раз.</p>
                  </div>
                )}
              </>}
            </div>
          </section>
          {settings && <Settings options={memory} onSave={(options) => {
            setMemory(options)
            setSettings(false)
          }} />}
        </div>

        <div className="stack">
          {checking ? <section className="panel" role="status">Проверяем сессию…</section> : user ? (
            <Profile key={user.id} user={user} onLogout={signOut} signingOut={signingOut}
              onExpired={() => {
                setUser(null)
                setSessionError('Сессия завершилась. Войдите снова.')
              }} />
          ) : <Login onLogin={(account) => {
            setSessionError('')
            setUser(account)
          }} />}
          {sessionError && (
            <div className="panel stack">
              <p className="error" role="alert">{sessionError}</p>
              {!user && !checking && <button className="text-button" onClick={restoreSession}>Проверить сессию снова</button>}
            </div>
          )}
        </div>
      </main>
    </div>
  )
}
