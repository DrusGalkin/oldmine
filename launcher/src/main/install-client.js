import { isAlpha } from './alpha.js'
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

async function downloadArchive(repository, commit, path, report) {
  report({ stage: 'downloading', current: 0 })
  const project = new URL(repository).pathname
  const url = `https://codeload.github.com${project}/zip/${commit}`
  const response = await fetch(url, { redirect: 'error', signal: AbortSignal.timeout(600000) })
  if (!response.ok || !response.body) throw new Error(`GitHub вернул HTTP ${response.status}.`)

  // GitHub often streams ZIPs without a Content-Length.
  const total = response.headers.get('content-encoding') ? 0 : Number(response.headers.get('content-length'))
  let downloaded = 0
  const started = Date.now()
  let last = started
  function notify() {
    const now = Date.now()
    const speed = now - started >= 500 ? downloaded * 1000 / (now - started) : 0
    report({ stage: 'downloading', current: downloaded, total, speed })
    last = now
  }
  const limit = new Transform({
    transform(chunk, _, callback) {
      downloaded += chunk.length
      if (downloaded > maxArchiveBytes) callback(new Error('Архив клиента слишком большой.'))
      else {
        if (Date.now() - last >= 200) notify()
        callback(null, chunk)
      }
    }
  })
  await pipeline(response.body, limit, createWriteStream(path, { flags: 'wx' }))
  notify()
}

async function extractClient(archive, target, scp, report) {
  const zip = await yauzl.openPromise(archive, { strictFileNames: true })
  const files = []
  let extracted = 0
  let current = 0
  let last = 0
  try {
    for await (const entry of zip.eachEntry()) {
      if (Date.now() - last >= 150) {
        report({ stage: 'extracting', current, total: zip.entryCount })
        last = Date.now()
      }
      current++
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
  return files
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

// Git smart HTTP v0 advertises refs as length-prefixed packets.
export async function latestCommit(repository, branch) {
  const url = repository.replace(/\.git$/, '') + '.git/info/refs?service=git-upload-pack'
  const response = await fetch(url, {
    redirect: 'error',
    cache: 'no-store',
    signal: AbortSignal.timeout(10000)
  })
  if (!response.ok) throw new Error(`Не удалось получить список веток (HTTP ${response.status}).`)
  const data = Buffer.from(await response.arrayBuffer())
  for (let offset = 0; offset < data.length;) {
    const prefix = data.toString('ascii', offset, offset + 4)
    if (!/^[0-9a-f]{4}$/i.test(prefix)) break
    const length = parseInt(prefix, 16)
    offset += 4
    if (length === 0) continue
    if (length < 4 || offset + length - 4 > data.length) break
    const line = data.toString('utf8', offset, offset + length - 4).split('\0')[0].trimEnd()
    offset += length - 4
    if (line.slice(40) === ` refs/heads/${branch}` && /^[0-9a-f]{40}$/.test(line.slice(0, 40))) {
      return line.slice(0, 40)
    }
  }
  throw new Error('Ветка клиента не найдена в ответе Git.')
}

export async function installClient(server, target, checkFiles, report = () => {}, action = 'play') {
  const { repository, branch } = server
  if (isScp(server) && process.platform !== 'linux') throw new Error('Для этой сборки требуется Linux.')
  if (!['win32', 'linux'].includes(process.platform)) throw new Error('Система не поддерживается.')
  const parent = dirname(target)
  const backup = join(parent, '.oldmine-previous')
  await mkdir(parent, { recursive: true })
  if (!(await folderExists(target)) && await folderExists(backup)) await rename(backup, target)
  const exists = await folderExists(target)
  const ready = exists && checkFiles(target).allRequiredExist
  if (ready && action === 'play') return 'ready'

  report({ stage: 'checking' })
  const commit = await latestCommit(repository, branch)
  const revision = await readFile(join(target, revisionFile), 'utf8').catch(() => '')
  if (ready && revision === commit) return 'current'
  if (action === 'check') return 'available'

  let staging
  try {
    staging = await mkdtemp(join(parent, '.oldmine-install-'))
    const archive = join(staging, 'client.zip')
    const client = join(staging, 'client')
    await downloadArchive(repository, commit, archive, report)
    const files = await extractClient(archive, client, isScp(server), report)
    if (!checkFiles(client).allRequiredExist) throw new Error('Неполный комплект файлов клиента.')
    report({ stage: 'installing' })
    if (exists) {
      const manifest = await readFile(join(target, '.oldmine-managed'), 'utf8').catch(() => '[]')
      if (isAlpha(server)) {
        // Alpha keeps every profile, the optional donor JAR and its cache under local/.
        const local = join(target, 'local')
        if (await folderExists(local)) {
          await mkdir(join(client, 'local'), { recursive: true })
          await preserveProfile(local, join(client, 'local'), new Set(), 'local/')
        }
      } else {
        await preserveProfile(target, client, new Set(JSON.parse(manifest)))
      }
    }
    await writeFile(join(client, '.oldmine-managed'), JSON.stringify(files))
    await writeFile(join(client, revisionFile), commit)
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
    return 'installed'
  } finally {
    if (staging) await rm(staging, { recursive: true, force: true, maxRetries: 3 }).catch(console.warn)
  }
}
