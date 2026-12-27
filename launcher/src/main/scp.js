import { delimiter, join } from 'node:path'

export const isScp = server => server.branch === 'beta-1.8.1-scp'

// Only install the game and its runtime, never the bundled server or build tools.
const extras = new Map([
  ['keyboard/linux/lwjgl.jar', 'bin/lwjgl.jar'],
  ['keyboard/linux/lwjgl_util.jar', 'bin/lwjgl_util.jar'],
  ['keyboard/linux/liblwjgl64.so', 'bin/linux/liblwjgl64.so'],
  ['keyboard/linux/liblwjgl.so', 'bin/linux/liblwjgl.so'],
  ['ru/Russian.jar', 'bin/Russian.jar'],
  ['scp-beta/EffectsBeta.jar', 'bin/EffectsBeta.jar']
])

export function scpPath(path) {
  const root = '1.8.1/data/.minecraft/'
  return path.startsWith(root) ? path.slice(root.length) : extras.get(path)
}

export const scpRequired = [
  'bin/linux/liblwjgl64.so', 'bin/Russian.jar', 'bin/EffectsBeta.jar',
  'mods/SCPBeta.jar', 'mods/SCPNet.jar'
]

export function scpArgs(root, username) {
  const bin = join(root, 'bin')
  const jars = ['lwjgl', 'Russian', 'EffectsBeta', 'minecraft', 'lwjgl_util', 'jinput']
  return [
    '-Djava.library.path=' + [join(bin, 'linux'), join(bin, 'natives')].join(delimiter),
    '-cp', jars.map(name => join(bin, name + '.jar')).join(delimiter),
    'net.minecraft.client.Minecraft', username
  ]
}
