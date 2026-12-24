import { createHash } from 'node:crypto'
import { join } from 'node:path'
import { apiUrl } from './backend'
import { clientConfig } from './client-config'

const repositoryURL = /^https:\/\/github\.com\/[a-zA-Z0-9][a-zA-Z0-9-]{0,38}\/[a-zA-Z0-9_.-]{1,100}$/
const branchName = /^[a-zA-Z0-9][a-zA-Z0-9._-]{0,63}$/
let servers = new Map()

function validServer(server) {
  return Number.isSafeInteger(server?.id) && server.id > 0 &&
    repositoryURL.test(server.repository) && !/\/\.+$/.test(server.repository) &&
    branchName.test(server.branch) && !server.branch.includes('..') && !/\.$/.test(server.branch) &&
    !/^(con|prn|aux|nul|com[0-9]|lpt[0-9])(\.|$)/i.test(server.branch) &&
    Number.isInteger(server.javaMajor) && server.javaMajor >= 8 && server.javaMajor <= 99
}

export async function loadServers() {
  try {
    const response = await fetch(`${apiUrl}/auth/launcher/servers`, {
      redirect: 'error',
      signal: AbortSignal.timeout(10000)
    })
    if (!response.ok) throw new Error(`HTTP ${response.status}`)
    const catalog = await response.json()
    if (!Array.isArray(catalog) || !catalog.every(validServer)) throw new Error('Некорректный каталог')
    for (const server of catalog) {
      if (server.repository.toLowerCase() === clientConfig.repository.toLowerCase() &&
          server.branch === 'vanila-1.4.7') {
        server.branch = clientConfig.branch
      }
    }
    servers = new Map(catalog.map(server => [server.id, server]))
    return { servers: catalog }
  } catch (error) {
    console.error('Ошибка загрузки серверов:', error)
    return { error: 'Не удалось загрузить список серверов. Попробуйте обновить его.' }
  }
}

export function getServer(id) {
  const server = servers.get(id)
  if (!server) throw new Error('Сервер недоступен. Обновите список.')
  return server
}

export function instancePath(root, server) {
  if (!server || (server.id === 1 && server.repository.toLowerCase() === clientConfig.repository.toLowerCase() &&
    server.branch === clientConfig.branch)) {
    // Keep existing profiles in their original directory.
    return join(root, 'instances', 'vanila-1.4.7')
  }
  const source = createHash('sha256').update(server.repository.toLowerCase()).digest('hex').slice(0, 12)
  return join(root, 'instances', `server-${server.id}-${source}`, server.branch)
}
