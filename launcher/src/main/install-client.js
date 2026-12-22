import { constants, createWriteStream } from 'node:fs'
import { copyFile, lstat, mkdir, mkdtemp, readdir, rename, rm } from 'node:fs/promises'
import { dirname, join } from 'node:path'
import { Transform } from 'node:stream'
import { pipeline } from 'node:stream/promises'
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

async function downloadArchive(repository, branch, path) {
  const project = new URL(repository).pathname
  const url = `https://codeload.github.com${project}/zip/refs/heads/${encodeURIComponent(branch)}`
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

async function extractClient(archive, target) {
  const zip = await yauzl.openPromise(archive, { strictFileNames: true })
  let extracted = 0
  try {
    for await (const entry of zip.eachEntry()) {
      const [, ...parts] = entry.fileName.split('/')
      if (!parts.length || entry.fileName.endsWith('/')) continue
      const relativePath = parts.join('/').toLowerCase()
      if (privateFiles.has(relativePath) || parts[0].toLowerCase() === 'crash-reports' || archivedLogs.test(relativePath)) continue

      const fileType = (entry.externalFileAttributes >>> 16) & 0o170000
      if (fileType && fileType !== 0o100000) throw new Error('Архив содержит специальный файл.')
      if (parts.some(part => !part || /[:*?"<>|\x00-\x1f]|[. ]$|^(?:con|prn|aux|nul|com[1-9¹²³]|lpt[1-9¹²³])(?:\.|$)/i.test(part))) {
        throw new Error('Архив содержит недопустимое имя файла.')
      }
      extracted += entry.uncompressedSize
      if (extracted > maxExtractedBytes) throw new Error('Распакованный клиент слишком большой.')

      const output = join(target, ...parts)
      await mkdir(dirname(output), { recursive: true })
      await pipeline(await zip.openReadStreamPromise(entry), createWriteStream(output, { flags: 'wx' }))
    }
  } finally {
    zip.close()
  }
}

async function restoreMissing(source, target) {
  for (const entry of await readdir(source, { withFileTypes: true })) {
    const from = join(source, entry.name)
    const to = join(target, entry.name)
    if (entry.isDirectory()) {
      if (!(await folderExists(to))) await mkdir(to)
      await restoreMissing(from, to)
    } else {
      await copyFile(from, to, constants.COPYFILE_EXCL).catch(error => {
        if (error.code !== 'EEXIST') throw error
      })
    }
  }
}

export async function installClient({ repository, branch }, target, checkFiles, repair = false) {
  if (await folderExists(target) && !repair) return
  if (process.platform !== 'win32') {
    throw new Error(`Ветка ${branch} содержит готовый клиент для Windows.`)
  }

  const parent = dirname(target)
  await mkdir(parent, { recursive: true })
  const staging = await mkdtemp(join(parent, '.oldmine-install-'))
  try {
    const archive = join(staging, 'client.zip')
    const client = join(staging, 'client')
    await downloadArchive(repository, branch, archive)
    await extractClient(archive, client)
    if (!checkFiles(client).allRequiredExist) {
      throw new Error('В архиве отсутствуют обязательные файлы клиента.')
    }
    if (!(await folderExists(target))) await rename(client, target)
    else if (repair) await restoreMissing(client, target)
  } finally {
    await rm(staging, { recursive: true, force: true, maxRetries: 3 }).catch(error => {
      console.warn('Не удалось удалить временные файлы установки:', error)
    })
  }
}
