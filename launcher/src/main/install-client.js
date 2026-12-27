import { createWriteStream } from 'node:fs'
import { copyFile, readFile, writeFile, lstat, mkdir, mkdtemp, readdir, rename, rm } from 'node:fs/promises'
import { dirname, join } from 'node:path'
import { Transform } from 'node:stream'
import { pipeline } from 'node:stream/promises'
import { isScp, scpPath } from './scp.js'
import yauzl from 'yauzl'

const maxArchiveBytes = 300 * 1024 * 1024
const maxExtractedBytes = 400 * 1024 * 1024
const archivedLogs = /(?:^|\/)[^/]+\.log(?:\.\d+)?(?:\.lck)?$/i
const privateFiles = new Set(['lastlogin', 'nodus/accounts.txt'])

async function folderExists(path) {
  const entry = await lstat(path).catch(error => {
    if (error.code === 'ENOENT') return null
    throw error
  })
  if (entry && !entry.isDirectory()) throw new Error('Путь клиента занят файлом или ссылкой.')
  return Boolean(entry)
}

async function downloadArchive(repository, commit, path) {
  const project = new URL(repository).pathname
  const url = `https://codeload.github.com${project}/zip/${commit}`
  const response = await fetch(url, { redirect: 'error', signal: AbortSignal.timeout(600000) })
  if (!response.ok || !response.body) throw new Error(`GitHub вернул HTTP ${response.status}.`)

  let downloaded = 0
  const limit = new Transform({
    transform(chunk, _, callback) {
      downloaded += chunk.length
      if (downloaded > maxArchiveBytes) callback(new Error('Архив клиента слишком большой.'))
      else callback(null, chunk)
    }
  })
  await pipeline(response.body, limit, createWriteStream(path, { flags: 'wx' }))
}

async function extractClient(archive, target, scp) {
  const zip = await yauzl.openPromise(archive, { strictFileNames: true })
  const files = []
  let extracted = 0
  try {
    for await (const entry of zip.eachEntry()) {
      const source = entry.fileName.split('/').slice(1).join('/')
      const path = scp ? scpPath(source) : source
      if (!path || path.endsWith('/')) continue
      const parts = path.split('/')
      const relativePath = parts.join('/').toLowerCase()
      if (privateFiles.has(relativePath) || parts[0].toLowerCase() === 'crash-reports' || archivedLogs.test(relativePath)) continue

      if (/^(saves|screenshots|stats|nodus|\.oldmine)(\/|$)/.test(relativePath)) continue
      if (relativePath === '.oldmine-managed' || relativePath === '.oldmine-revision' || relativePath.endsWith('.lck')) continue
      const fileType = (entry.externalFileAttributes >>> 16) & 0o170000
      if (fileType && fileType !== 0o100000) throw new Error('Архив содержит специальный файл.')
      // eslint-disable-next-line no-control-regex -- reject control characters in archive paths
      if (parts.some(part => !part || /[:*?"<>|\x00-\x1f]|[. ]$|^(?:con|prn|aux|nul|com[1-9¹²³]|lpt[1-9¹²³])(?:\.|$)/i.test(part))) {
        throw new Error('Архив содержит недопустимое имя файла.')
      }
      extracted += entry.uncompressedSize
      if (extracted > maxExtractedBytes) throw new Error('Распакованный клиент слишком большой.')

      if (managed.test(parts.join('/'))) files.push(parts.join('/'))
      const output = join(target, ...parts)
      await mkdir(dirname(output), { recursive: true })
      await pipeline(await zip.openReadStreamPromise(entry), createWriteStream(output, { flags: 'wx' }))
    }
  } finally {
    zip.close()
  }
  return { files, revision: zip.comment }
}

const revisionFile = '.oldmine-revision'
const managed = /^(bin|lib|icons|licenses|client-src|mods|coremods|resources)\/|^client\.(sh|bat)$/i

async function preserveProfile(source, destination, previous, prefix = '') {
  for (const entry of await readdir(source, { withFileTypes: true })) {
    const relative = prefix + entry.name
    if (relative === revisionFile || relative === '.oldmine-managed') continue
    const from = join(source, entry.name)
    const to = join(destination, entry.name)
    if (entry.isDirectory()) {
      await mkdir(to, { recursive: true })
      await preserveProfile(from, to, previous, relative + '/')
    } else if (entry.isFile()) {
      if (managed.test(relative)) {
        if (previous.has(relative)) continue
        try {
          await lstat(to)
          continue
        } catch (error) {
          if (error.code !== 'ENOENT') throw error
        }
      }
      await copyFile(from, to)
    } else {
      throw new Error('В папке игры есть ссылка или специальный файл.')
    }
  }
}

async function latestCommit(repository, branch) {
  const project = new URL(repository).pathname
  const response = await fetch(`https://api.github.com/repos${project}/commits/${encodeURIComponent(branch)}`, {
    redirect: 'error',
    signal: AbortSignal.timeout(10000)
  })
  if (response.status === 429 || (response.status === 403 && response.headers.get('x-ratelimit-remaining') === '0')) return null
  if (!response.ok) throw new Error(`HTTP ${response.status}`)
  const { sha } = await response.json()
  if (!/^[0-9a-f]{40}$/.test(sha)) throw new Error('Некорректная версия клиента.')
  return sha
}

export async function installClient(server, target, checkFiles) {
  const { repository, branch } = server
  if (isScp(server) && process.platform !== 'linux') throw new Error('Для этой сборки требуется Linux.')
  if (!['win32', 'linux'].includes(process.platform)) throw new Error('Система не поддерживается.')
  const parent = dirname(target)
  const backup = join(parent, '.oldmine-previous')
  await mkdir(parent, { recursive: true })
  if (!(await folderExists(target)) && await folderExists(backup)) await rename(backup, target)
  const exists = await folderExists(target)
  const ready = exists && checkFiles(target).allRequiredExist
  let staging
  try {
    const commit = await latestCommit(repository, branch)
    // Avoid re-downloading a working installation on every launch during rate limiting.
    if (!commit && ready) return 'Лимит GitHub API исчерпан. Можно играть в установленную версию.'
    const revision = await readFile(join(target, revisionFile), 'utf8').catch(() => '')
    if (ready && revision === commit) return

    staging = await mkdtemp(join(parent, '.oldmine-install-'))
    const archive = join(staging, 'client.zip')
    const client = join(staging, 'client')
    await downloadArchive(repository, commit ?? `refs/heads/${branch}`, archive)
    const { files, revision: archiveRevision } = await extractClient(archive, client, isScp(server))
    if (!commit && !/^[0-9a-f]{40}$/.test(archiveRevision)) throw new Error('Неизвестная версия архива.')
    if (!checkFiles(client).allRequiredExist) throw new Error('Неполный комплект файлов клиента.')
    if (exists) {
      const manifest = await readFile(join(target, '.oldmine-managed'), 'utf8').catch(() => '[]')
      await preserveProfile(target, client, new Set(JSON.parse(manifest)))
    }
    await writeFile(join(client, '.oldmine-managed'), JSON.stringify(files))
    await writeFile(join(client, revisionFile), commit ?? archiveRevision)
    if (exists) {
      // Keep the entire old installation available until the next successful replacement.
      if (await folderExists(backup)) await rm(backup, { recursive: true })
      await rename(target, backup)
    }
    try {
      await rename(client, target)
    } catch (error) {
      if (exists) await rename(backup, target)
      throw error
    }
  } catch (error) {
    if (!ready || !(await folderExists(target))) throw error
    console.warn('Client update failed:', error)
    return 'Обновление недоступно. Можно играть в установленную версию.'
  } finally {
    if (staging) await rm(staging, { recursive: true, force: true, maxRetries: 3 }).catch(console.warn)
  }
}
