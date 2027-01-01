import test from 'node:test'
import assert from 'node:assert/strict'
import { mkdtemp, readFile, rm, writeFile } from 'node:fs/promises'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { installClient, latestCommit } from '../src/main/install-client.js'

const server = { repository: 'https://github.com/DrusGalkin/oldmine', branch: 'client-1.4.7' }
const sha = 'a'.repeat(40)
function packet(line) {
  return (Buffer.byteLength(line) + 4).toString(16).padStart(4, '0') + line
}

test('Play stays offline and checking only requests Git refs', async (t) => {
  const root = await mkdtemp(join(tmpdir(), 'oldmine-check-'))
  t.after(() => rm(root, { recursive: true, force: true }))
  const revision = join(root, '.oldmine-revision')
  await writeFile(revision, 'b'.repeat(40))
  const request = t.mock.method(globalThis, 'fetch', async (url) => {
    assert.equal(url, server.repository + '.git/info/refs?service=git-upload-pack')
    return new Response(
      packet('# service=git-upload-pack\n') +
        '0000' +
        packet('b'.repeat(40) + ' refs/heads/client-1.4.7-test\n') +
        packet(sha + ' refs/heads/client-1.4.7\n') +
        '0000'
    )
  })
  const run = (action) =>
    installClient(server, root, () => ({ allRequiredExist: true }), undefined, action)
  assert.equal(await run('play'), 'ready')
  assert.equal(request.mock.callCount(), 0)
  assert.equal(await run('check'), 'available')
  assert.equal(await readFile(revision, 'utf8'), 'b'.repeat(40))
  assert.equal(await run('play'), 'ready')
  assert.equal(request.mock.callCount(), 1)
  await writeFile(revision, sha)
  assert.equal(await run('check'), 'current')
  assert.equal(await run('update'), 'current')
  assert.equal(request.mock.callCount(), 3)
})

test('Missing branch never falls back to another client', async (t) => {
  t.mock.method(globalThis, 'fetch', async () => new Response(packet(sha + ' refs/heads/main\n')))
  await assert.rejects(latestCommit(server.repository, server.branch), /Ветка клиента не найдена/)
})
