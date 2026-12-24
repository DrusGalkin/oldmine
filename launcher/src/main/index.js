import { app, shell, BrowserWindow, ipcMain, dialog } from 'electron';
import { join } from 'path';
import path from 'path';
import { electronApp, optimizer, is } from '@electron-toolkit/utils';
import icon from '../../resources/icon.png?asset';
import fs from 'fs';
import { execFile, spawn } from 'child_process';
import { promisify } from 'node:util';
import os from 'os';
import { registerBackend } from './backend';
import { installClient } from './install-client';
import { clientConfig } from './client-config';
import { getServer, instancePath, loadServers } from './server-catalog';

registerBackend();

function createWindow() {
  const mainWindow = new BrowserWindow({
    width: 1100,
    height: 600,
    minWidth: 800,
    minHeight: 500,
    show: false,
    autoHideMenuBar: true,
    backgroundColor: '#141713',
    icon,
    webPreferences: {
      preload: join(__dirname, '../preload/index.js'),
      sandbox: false,
      contextIsolation: true,
      nodeIntegration: false
    }
  });

  mainWindow.on('ready-to-show', () => {
    mainWindow.show();
    mainWindow.focus();
  });

  mainWindow.webContents.setWindowOpenHandler((details) => {
    shell.openExternal(details.url);
    return { action: 'deny' };
  });

  // if (is.dev) {
  //   mainWindow.webContents.openDevTools();
  // }

  if (is.dev && process.env['ELECTRON_RENDERER_URL']) {
    mainWindow.loadURL(process.env['ELECTRON_RENDERER_URL']);
  } else {
    mainWindow.loadFile(join(__dirname, '../renderer/index.html'));
  }

  return mainWindow;
}

ipcMain.handle('open-path', (_, folderPath) => {
  try {
    if (fs.existsSync(folderPath)) {
      shell.openPath(folderPath);
      return { success: true, path: folderPath };
    } else {
      return { success: false, error: 'Path does not exist', path: folderPath };
    }
  } catch (error) {
    return { success: false, error: error.message, path: folderPath };
  }
});

const getAppDataPath = (appName = 'oldmine') => {
  return path.join(app.getPath('userData'), appName);
};

const getInstancePath = (server) => instancePath(getAppDataPath(), server);
const getMinecraftPath = (server) => join(getInstancePath(server), '.minecraft');

const initializeAppFolders = (appName = 'oldmine') => {
  const appDataPath = getAppDataPath(appName);

  const folders = {
    base: appDataPath,
    config: path.join(appDataPath, 'config'),
    cache: path.join(appDataPath, 'cache'),
    logs: path.join(appDataPath, 'logs'),
    instances: path.join(appDataPath, 'instances'),
    downloads: path.join(appDataPath, 'downloads'),
    temp: path.join(appDataPath, 'temp'),
    screenshots: path.join(appDataPath, 'screenshots'),
    backups: path.join(appDataPath, 'backups')
  };

  Object.values(folders).forEach(folderPath => {
    if (!fs.existsSync(folderPath)) {
      fs.mkdirSync(folderPath, { recursive: true });
    }
  });

  return folders;
};

const runExecutable = promisify(execFile);

const checkJavaInstallation = async (javaMajor = clientConfig.javaMajor) => {
  const javaName = process.platform === 'win32' ? 'java.exe' : 'java';
  const homes = [process.env.OLDMINE_JAVA_HOME, join(getAppDataPath(), 'runtime', `java${javaMajor}`), process.env.JAVA_HOME,
    process.platform === 'linux' && join(os.homedir(), '.local', 'opt', 'oldmine-java8')];
  const candidates = [...homes.filter(Boolean).map(home => join(home, 'bin', javaName)), javaName];
  for (const executable of candidates) {
    try {
      const { stdout, stderr } = await runExecutable(executable, ['-version'], { windowsHide: true, timeout: 5000 });
      const version = `${stdout}\n${stderr}`.match(/version "([^"]+)"/)?.[1];
      const major = version?.split('.')[version.startsWith('1.') ? 1 : 0];
      if (Number(major) === javaMajor) return { installed: true, version, executable };
    } catch {
      // Try the next configured Java location.
    }
  }
  return { installed: false, requiredVersion: javaMajor };
};

const getSystemInfo = () => {
  return {
    platform: process.platform,
    arch: process.arch,
    os: {
      type: os.type(),
      release: os.release(),
      version: os.version()
    },
    cpu: {
      cores: os.cpus().length,
      model: os.cpus()[0]?.model || 'Unknown',
      speed: os.cpus()[0]?.speed || 0
    },
    memory: {
      total: os.totalmem(),
      free: os.freemem()
    },
    user: os.userInfo()
  };
};

const checkMinecraftFiles = (minecraftPath) => {
  const natives = process.platform === 'linux'
    ? ['liblwjgl64.so', 'libopenal64.so', 'libjinput-linux64.so']
    : ['lwjgl64.dll', 'OpenAL64.dll', 'jinput-dx8_64.dll', 'jinput-raw_64.dll'];
  const requiredFiles = [
    ...natives.map(name => ({ path: join(minecraftPath, 'bin', 'natives', name) })),
    { path: path.join(minecraftPath, 'bin', 'minecraft.jar'), optional: false },
    { path: join(minecraftPath, 'bin', 'lwjgl.jar'), optional: false },
    { path: join(minecraftPath, 'bin', 'lwjgl_util.jar'), optional: false },
    { path: path.join(minecraftPath, 'bin', 'jinput.jar'), optional: false },
    { path: path.join(minecraftPath, 'bin', 'natives'), optional: false, isDir: true },
    { path: path.join(minecraftPath, 'resources'), optional: true, isDir: true }
  ];

  const results = requiredFiles.map(file => {
    const exists = file.isDir ?
      fs.existsSync(file.path) && fs.statSync(file.path).isDirectory() :
      fs.existsSync(file.path) && fs.statSync(file.path).isFile() && fs.statSync(file.path).size > 0;

    return {
      ...file,
      exists,
      status: exists ? 'found' : (file.optional ? 'optional_missing' : 'required_missing')
    };
  });

  const missingRequired = results.filter(f => !f.optional && !f.exists);
  const allRequiredExist = missingRequired.length === 0;

  return {
    files: results,
    allRequiredExist,
    missingRequired: missingRequired.map(f => f.path),
    minecraftPath
  };
};

const launchMinecraft = async (server, options = {}) => {
  const {
    username = 'Player',
    maxMemory = '1024M',
    minMemory = '512M',
    windowWidth = 854,
    windowHeight = 480
  } = options;

  const minecraftPath = getMinecraftPath(server);
  const instance = getInstancePath(server);

  if (!fs.existsSync(minecraftPath)) {
    throw new Error(`Папка Minecraft не найдена: ${minecraftPath}`);
  }

  const javaInfo = await checkJavaInstallation(server.javaMajor);
  if (!javaInfo.installed) {
    return { success: false, javaRequired: javaInfo.requiredVersion };
  }

  const minecraftFiles = checkMinecraftFiles(minecraftPath);
  if (!minecraftFiles.allRequiredExist) {
    console.warn('Отсутствуют некоторые обязательные файлы:', minecraftFiles.missingRequired);

    const result = await dialog.showMessageBox({
      type: 'warning',
      title: 'Предупреждение',
      message: 'Не найдены некоторые файлы Minecraft',
      detail: 'Продолжить запуск? Некоторые функции могут не работать.',
      buttons: ['Продолжить', 'Отмена'],
      defaultId: 0,
      cancelId: 1
    });

    if (result.response === 1) {
      throw new Error('Запуск отменен пользователем');
    }
  }

  const windowJar = join(minecraftPath, 'bin', 'oldmine-window.jar');
  const customWindow = fs.existsSync(windowJar);
  // LWJGL 2.4 loses keyboard focus on modern XWayland desktops.
  const linux = process.platform === 'linux' && server.version === '1.4.7';
  const resources = app.isPackaged
    ? join(process.resourcesPath, 'app.asar.unpacked', 'resources')
    : join(app.getAppPath(), 'resources');
  const libraries = linux ? join(resources, 'linux') : join(minecraftPath, 'bin');
  const natives = join(minecraftPath, 'bin', 'natives');
  const libraryPath = linux ? [libraries, natives].join(path.delimiter) : natives;
  const javaArgs = [
    `-Dminecraft.applet.TargetDirectory=${minecraftPath}`,
    `-Xmx${maxMemory}`,
    `-Xms${minMemory}`,
    `-Duser.home=${instance}`,
    `-Djava.library.path=${libraryPath}`,
    '-cp',
    [
      ...(customWindow ? [windowJar] : []),
      path.join(minecraftPath, 'bin', 'minecraft.jar'),
      join(libraries, 'lwjgl.jar'),
      join(libraries, 'lwjgl_util.jar'),
      path.join(minecraftPath, 'bin', 'jinput.jar')
    ].join(process.platform === 'win32' ? ';' : ':'),
    customWindow ? 'oldmine.ClientWindow' : 'net.minecraft.client.Minecraft',
    username,
    '0'
  ];

  javaArgs.push(
    '--width', windowWidth.toString(),
    '--height', windowHeight.toString()
  );

  console.log('Запуск Minecraft с аргументами:', javaArgs);

  return new Promise((resolve, reject) => {
    const log = fs.openSync(join(minecraftPath, 'oldmine-launch.log'), 'a');
    let javaProcess;
    try {
      // The legacy Windows client appends .minecraft to APPDATA for its saves and settings.
      const env = process.platform !== 'win32'
        ? process.env
        : { ...process.env, APPDATA: instance };
      javaProcess = spawn(javaInfo.executable, javaArgs, {
        cwd: minecraftPath,
        stdio: ['ignore', log, log],
        detached: true,
        windowsHide: true,
        env
      });
    } finally {
      fs.closeSync(log);
    }

    running.add(minecraftPath);
    javaProcess.on('close', (code) => {
      running.delete(minecraftPath);
      console.log(`Minecraft завершился с кодом: ${code}`);
    });

    javaProcess.on('error', (error) => {
      console.error('Ошибка запуска Minecraft:', error);
      reject(error);
    });

    javaProcess.once('spawn', () => {
      javaProcess.unref();
      resolve({
        success: true,
        pid: javaProcess.pid,
        minecraftPath,
        username,
        version: server.version,
        javaInfo,
        launchTime: new Date().toISOString()
      });
    });
  });
};

app.whenReady().then(() => {
  electronApp.setAppUserModelId('com.oldmine.launcher');

  const appFolders = initializeAppFolders('oldmine');
  console.log('Папки приложения инициализированы:', appFolders);

  app.on('browser-window-created', (_, window) => {
    optimizer.watchWindowShortcuts(window);
  });

  const mainWindow = createWindow();

  app.on('activate', function () {
    if (BrowserWindow.getAllWindows().length === 0) {
      createWindow();
    }
  });
});

app.on('window-all-closed', () => {
  if (process.platform !== 'darwin') {
    app.quit();
  }
});

ipcMain.handle('ping', () => {
  console.log('pong');
  return 'pong';
});

function getMinecraftStatus(server) {
  const minecraftPath = getMinecraftPath(server);
  return {
    serverId: server.id,
    branch: server.branch,
    version: server.version,
    path: minecraftPath,
    exists: fs.existsSync(minecraftPath),
    platform: process.platform,
    files: checkMinecraftFiles(minecraftPath)
  };
}

ipcMain.handle('get-launcher-servers', loadServers);
ipcMain.handle('get-minecraft-path', (_, id) => getMinecraftStatus(getServer(id)));

const installations = new Map();
const running = new Set();

function updateClient(server, target, repair = false) {
  if (!installations.has(target)) {
    installations.set(target, installClient(server, target, checkMinecraftFiles, repair)
      .finally(() => installations.delete(target)));
  }
  return installations.get(target);
}

ipcMain.handle('install-minecraft-client', async (_, id, repair) => {
  try {
    const server = getServer(id);
    const target = getMinecraftPath(server);
    if (running.has(target)) return getMinecraftStatus(server);
    const warning = await updateClient(server, target, repair === true);
    return { ...getMinecraftStatus(server), warning };
  } catch (error) {
    console.error('Не удалось установить клиент Oldmine:', error);
    return { error: 'Не удалось установить клиент. Проверьте подключение и свободное место.' };
  }
});

ipcMain.handle('get-app-paths', () => {
  const appFolders = initializeAppFolders('oldmine');
  return {
    ...appFolders,
    originalMinecraft: getMinecraftPath(),
    javaHome: process.env.JAVA_HOME || '',
    temp: app.getPath('temp'),
    desktop: app.getPath('desktop'),
    documents: app.getPath('documents'),
    downloads: app.getPath('downloads')
  };
});

ipcMain.handle('get-system-info', () => {
  return getSystemInfo();
});

ipcMain.handle('check-java', async () => {
  return await checkJavaInstallation();
});

ipcMain.handle('launch-minecraft', async (_, id, options) => {
  try {
    const server = getServer(id);
    const target = getMinecraftPath(server);
    if (running.has(target)) throw new Error('Игра уже запущена.');
    await updateClient(server, target);
    return await launchMinecraft(server, options);
  } catch (error) {
    console.error('Ошибка запуска Minecraft:', error);
    throw error;
  }
});

ipcMain.handle('open-folder', (_, id) => {
  const minecraftPath = getMinecraftPath(getServer(id));
  if (!fs.existsSync(minecraftPath)) {
    return { success: false, error: 'Папка Minecraft не найдена' };
  }
  return shell.openPath(minecraftPath).then(error => ({ success: !error, error }));
});

ipcMain.handle('select-folder', async () => {
  const result = await dialog.showOpenDialog({
    properties: ['openDirectory', 'createDirectory'],
    title: 'Выберите папку Minecraft',
    defaultPath: getMinecraftPath()
  });

  if (!result.canceled && result.filePaths.length > 0) {
    return {
      success: true,
      path: result.filePaths[0],
      exists: fs.existsSync(result.filePaths[0])
    };
  }

  return { success: false, canceled: true };
});

ipcMain.handle('save-config', (_, config) => {
  const configPath = path.join(getAppDataPath('oldmine'), 'config', 'settings.json');

  try {
    fs.writeFileSync(configPath, JSON.stringify(config, null, 2), 'utf8');
    return { success: true, path: configPath };
  } catch (error) {
    return { success: false, error: error.message };
  }
});

ipcMain.handle('load-config', () => {
  const configPath = path.join(getAppDataPath('oldmine'), 'config', 'settings.json');

  try {
    if (fs.existsSync(configPath)) {
      const data = fs.readFileSync(configPath, 'utf8');
      return { success: true, config: JSON.parse(data) };
    } else {
      return {
        success: true,
        config: {
          username: 'Player',
          memory: { max: '1024M', min: '512M' },
          window: { width: 854, height: 480 },
          launchOptions: {},
          lastPath: getMinecraftPath()
        }
      };
    }
  } catch (error) {
    return { success: false, error: error.message, config: null };
  }
});

ipcMain.handle('download-file', async (_, { url, destination, filename }) => {
  return { success: false, message: 'Not implemented' };
});
