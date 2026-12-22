import { useCallback, useEffect, useRef, useState } from 'react'
import { logout, profile } from './api/auth'
import Login from './components/login'
import Profile from './components/profile'
import Settings from './components/settings'

export default function App() {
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
  const clientRequest = useRef(0)
  const [game, setGame] = useState(null)
  const [clientStatus, setClientStatus] = useState('checking')
  const [repairRequested, setRepairRequested] = useState(false)
  const [launching, setLaunching] = useState(false)
  const [gameError, setGameError] = useState('')
  const [javaRequired, setJavaRequired] = useState(null)
  const [addressNotice, setAddressNotice] = useState('')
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

  const checkGame = useCallback(async (repair = false) => {
    const request = ++clientRequest.current
    setGameError('')
    setJavaRequired(null)
    setAddressNotice('')
    setGame(null)
    setClientStatus('checking')
    setRepairRequested(repair)
    if (!server) return
    try {
      let client = await window.electronAPI.getMinecraftPath(server.id)
      if (request !== clientRequest.current) return
      if (repair || !client.exists || !client.files.allRequiredExist) {
        setClientStatus('installing')
        client = await window.electronAPI.installMinecraftClient(server.id, client.exists)
      }
      if (request !== clientRequest.current) return
      if (client.error) throw new Error(client.error)
      setGame(client)
      setClientStatus('ready')
    } catch (error) {
      if (request !== clientRequest.current) return
      setGameError(error.message.replace(/^.*?Error: /, ''))
      setClientStatus('failed')
    }
  }, [server])

  useEffect(() => { void restoreSession() }, [restoreSession])
  useEffect(() => { void refreshServers() }, [refreshServers])
  useEffect(() => { void checkGame() }, [checkGame])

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

  async function play() {
    setLaunching(true)
    setGameError('')
    try {
      const result = await window.electronAPI.launchMinecraft(server.id, { ...memory, username: user?.name || 'Player' })
      setJavaRequired(result.javaRequired ?? null)
    } catch (error) {
      setGameError(error.message.replace(/^.*?Error: /, ''))
    } finally {
      setLaunching(false)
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

  const clientReady = clientStatus === 'ready' && game?.serverId === server?.id

  return (
    <div className="launcher">
      <header className="topbar">
        <div className="layout topbar-inner">
          <div className="brand"><span className="brand-mark" aria-hidden="true" />Old<b>mine</b></div>
          <button className="text-button" onClick={() => setSettings(!settings)}>
            {settings ? 'Закрыть настройки' : 'Настройки'}
          </button>
        </div>
      </header>

      <main className="layout dashboard">
        <div className="stack">
          <section className="hero" aria-labelledby="game-title">
            <button className="button secondary server-picker-button" type="button"
              ref={serverPickerButton} popoverTarget="server-picker" aria-label="Выбрать сервер">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none"
                stroke="currentColor" strokeWidth="2" aria-hidden="true">
                <path d="M8 6h13M8 12h13M8 18h13M3 6h2M3 12h2M3 18h2" />
              </svg>
              Серверы
            </button>
            <div id="server-picker" ref={serverPicker} popover="auto" className="server-picker-panel"
              role="region" aria-labelledby="server-list-title">
              <div className="profile-heading">
                <h2 id="server-list-title">Серверы</h2>
                <button className="text-button" disabled={catalogLoading || launching} onClick={refreshServers}>
                  Обновить
                </button>
              </div>
              {catalogLoading && <p role="status">Загружаем список серверов…</p>}
              {catalogError && <p className="error" role="alert">{catalogError}</p>}
              {!catalogLoading && !catalogError && servers.length === 0 && <p>Пока нет доступных серверов.</p>}
              {servers.length > 0 && (
                <ul className="server-list">
                  {servers.map(item => (
                    <li key={item.id}>
                      <button className="server-choice" aria-pressed={item.id === server.id}
                        disabled={launching || catalogLoading} onClick={() => {
                          serverPicker.current.hidePopover()
                          serverPickerButton.current.focus()
                          if (item.id === server.id) return
                          ++clientRequest.current
                          setGame(null)
                          setClientStatus('checking')
                          setSelectedId(item.id)
                          localStorage.setItem('oldmine-server-id', String(item.id))
                        }}>
                        <strong>{item.name}</strong>
                        <span>Клиент {item.version} · Java {item.javaMajor}</span>
                        <span>{item.branch}</span>
                        {item.description && <span>{item.description}</span>}
                      </button>
                    </li>
                  ))}
                </ul>
              )}
            </div>
            <div className="hero-content stack">
              <h1 id="game-title">{server?.name ?? 'Minecraft'}</h1>
              {!server && <p className="game-status" role="status">
                {catalogLoading ? 'Загружаем список серверов…' : catalogError || 'Пока нет доступных серверов.'}
              </p>}
              {server && <>
                {server.address && (
                  <div className="game-status">
                    <p>{server.address}</p>
                    <button className="text-button" onClick={async () => {
                      try {
                        await navigator.clipboard.writeText(server.address)
                        setAddressNotice('Адрес скопирован.')
                      } catch {
                        setAddressNotice('Не удалось скопировать адрес.')
                      }
                    }}>Скопировать адрес</button>
                    {addressNotice && <p role="status">{addressNotice}</p>}
                  </div>
                )}
                <div className="actions">
                  <button className="button primary" disabled={!clientReady || catalogLoading || checking || launching || signingOut} onClick={play}>
                    {launching ? 'Запускаем…' : user ? 'Играть' : 'Играть как гость'}
                  </button>
                  <button className="button secondary" onClick={openFolder} disabled={!clientReady || catalogLoading}>
                    Папка игры
                  </button>
                </div>
                {clientStatus === 'checking' && <p className="game-status" role="status">Проверяем файлы Minecraft…</p>}
                {clientStatus === 'installing' && <p className="game-status" role="status">Скачиваем и устанавливаем клиент Oldmine…</p>}
                {clientReady && <button className="text-button" disabled={launching || catalogLoading} onClick={() => checkGame(true)}>Восстановить файлы клиента</button>}
                {clientStatus === 'failed' && (
                  <div className="game-status">
                    <button className="text-button" onClick={() => checkGame(repairRequested)}>Повторить установку</button>
                  </div>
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
