import { contextBridge, ipcRenderer } from 'electron'
import { electronAPI } from '@electron-toolkit/preload'

const api = {}

if (process.contextIsolated) {
  try {
    contextBridge.exposeInMainWorld('electron', electronAPI)
    contextBridge.exposeInMainWorld('api', api)
    contextBridge.exposeInMainWorld('electronAPI', {
      getAppPaths: () => ipcRenderer.invoke('get-app-paths'),
      request: (request) => ipcRenderer.invoke('oldmine-api', request),
      getPath: (pathName) => ipcRenderer.invoke('get-path', pathName),
      getServers: () => ipcRenderer.invoke('get-launcher-servers'),
      getMinecraftPath: (id) => ipcRenderer.invoke('get-minecraft-path', id),
      openFolder: (id) => ipcRenderer.invoke('open-folder', id),

      launchMinecraft: async (id, options, onProgress, action = 'play') => {
        const listener = (_, serverId, progress) => {
          if (serverId === id) onProgress?.(progress)
        }
        ipcRenderer.on('client-progress', listener)
        try {
          return await ipcRenderer.invoke('launch-minecraft', id, options, action)
        } finally {
          ipcRenderer.removeListener('client-progress', listener)
        }
      },
      launchMinecraftDirect: (username) => ipcRenderer.invoke('launch-minecraft-direct', username),

      ping: () => ipcRenderer.send('ping')
    })
  } catch (error) {
    console.error(error)
  }
} else {
  window.electron = electronAPI
  window.api = api
  window.electronAPI = {
    getAppPaths: () => ipcRenderer.invoke('get-app-paths'),
    getPath: (pathName) => ipcRenderer.invoke('get-path', pathName),
    getMinecraftPath: () => ipcRenderer.invoke('get-minecraft-path'),
    launchMinecraft: (username) => ipcRenderer.invoke('launch-minecraft', username),
    launchMinecraftDirect: (username) => ipcRenderer.invoke('launch-minecraft-direct', username),
    openPath: (path) => ipcRenderer.invoke('open-path', path),
    ping: () => ipcRenderer.send('ping')
  }
}
