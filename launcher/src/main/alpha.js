import { dirname, join } from 'node:path'

export const isAlpha = server => server.branch === 'alpha-1.1.0' &&
  server.repository.toLowerCase() === 'https://github.com/drusgalkin/oldmine'

export const alphaRequired = [
  'src/RealmiteAgent.java', 'src/RealmiteArt.java',
  ...(process.platform === 'win32'
    ? ['client.ps1', 'prepare.ps1', 'build.ps1', 'test-client.ps1']
    : ['client.sh', 'prepare.py'])
]

export function alphaCommand(java, username) {
  const windows = process.platform === 'win32'
  const env = { ...process.env }
  if (dirname(java) !== '.') env.OLDMINE_JAVA_HOME = dirname(dirname(java))
  if (windows) {
    return {
      executable: join(process.env.SystemRoot, 'System32', 'WindowsPowerShell', 'v1.0', 'powershell.exe'),
      args: ['-NoProfile', '-ExecutionPolicy', 'Bypass', '-File', './client.ps1', '-Username', username],
      env
    }
  }
  return { executable: '/bin/bash', args: ['./client.sh', '--username', username], env }
}
