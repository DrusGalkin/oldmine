import test from 'node:test'
import assert from 'node:assert/strict'
import { delimiter, join } from 'node:path'
import { isScp, scpArgs, scpPath } from '../src/main/scp.js'

test('SCP uses a separate layout from the legacy client', () => {
  assert.equal(isScp({ branch: 'client-1.4.7' }), false)
  assert.equal(isScp({ branch: 'beta-1.8.1-scp' }), true)
  assert.equal(scpPath('1.8.1/data/.minecraft/mods/SCPBeta.jar'), 'mods/SCPBeta.jar')
  assert.equal(scpPath('keyboard/linux/liblwjgl64.so'), 'bin/linux/liblwjgl64.so')
  assert.equal(scpPath('server/worlds/arena/level.dat'), undefined)
  assert.equal(scpPath('scp-beta/SCPBeta.jar'), undefined)
})

test('SCP translation and effects precede Minecraft on the classpath', () => {
  const root = 'test profile'
  const args = scpArgs(root, 'Player')
  const sources = [
    'keyboard/linux/lwjgl.jar',
    'ru/Russian.jar',
    'scp-beta/EffectsBeta.jar',
    '1.8.1/data/.minecraft/bin/minecraft.jar',
    'keyboard/linux/lwjgl_util.jar',
    '1.8.1/data/.minecraft/bin/jinput.jar'
  ]
  assert.deepEqual(
    args[args.indexOf('-cp') + 1].split(delimiter),
    sources.map((path) => join(root, scpPath(path)))
  )
  assert.deepEqual(args.slice(-2), ['net.minecraft.client.Minecraft', 'Player'])
})
