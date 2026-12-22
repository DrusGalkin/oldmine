"use strict";
const electron = require("electron");
const path = require("path");
const utils = require("@electron-toolkit/utils");
const fs = require("fs");
const child_process = require("child_process");
const node_util = require("node:util");
const os = require("os");
const node_fs = require("node:fs");
const promises = require("node:fs/promises");
const node_path = require("node:path");
const node_stream = require("node:stream");
const promises$1 = require("node:stream/promises");
const yauzl = require("yauzl");
const node_crypto = require("node:crypto");
const icon = path.join(__dirname, "../../resources/icon.png");
const apiUrl = "http://localhost:4000/api";
const accountRoutes = {
  "POST auth/login": true,
  "POST auth/register": true,
  "GET auth/profile": true,
  "GET auth/logout": true
};
function registerBackend() {
  electron.ipcMain.handle("oldmine-api", async ({ sender }, { method, route, data }) => {
    const accountRoute = Object.hasOwn(accountRoutes, `${method} ${route}`);
    const upload = method === "POST" && /^(skins|cloaks)\/$/.test(route);
    const cosmetic = (method === "GET" || method === "DELETE") && /^(skins|cloaks)\/\d+$/.test(route);
    const image = method === "GET" && /^(skins|cloaks)\/uploads\/[A-Za-z0-9_]{3,16}\.png$/.test(route);
    if (!accountRoute && !upload && !cosmetic && !image) {
      return { status: 400, data: { error: "Недопустимый запрос" } };
    }
    const options = {
      method,
      credentials: "include",
      cache: "no-store",
      redirect: "error",
      signal: AbortSignal.timeout(upload ? 6e4 : 1e4)
    };
    if (upload) {
      if (!(data?.bytes instanceof ArrayBuffer) || data.bytes.byteLength > 1024 * 1024) {
        return { status: 400, data: { error: "Выберите PNG размером до 1 МБ." } };
      }
      options.body = new FormData();
      options.body.append(
        route === "skins/" ? "skin" : "cloak",
        new Blob([data.bytes], { type: "image/png" }),
        "image.png"
      );
    } else if (method === "POST") {
      options.headers = { "Content-Type": "application/json" };
      options.body = JSON.stringify(data);
    }
    try {
      const response = await sender.session.fetch(`${apiUrl}/${route}`, options);
      if (image && response.ok) {
        const contentType = response.headers.get("content-type");
        if (contentType !== "image/png") return { status: 502 };
        const bytes = Buffer.from(await response.arrayBuffer());
        return { status: response.status, data: `data:image/png;base64,${bytes.toString("base64")}` };
      }
      const payload = await response.json().catch(() => null);
      if (route === "auth/login" && response.ok) {
        return { status: response.status, data: payload?.user ?? null };
      }
      return { status: response.status, data: payload };
    } catch {
      if (options.signal.aborted) {
        return { status: 408, data: { error: upload ? "Сервер долго обрабатывает загрузку. Проверьте скин после обновления профиля." : "Сервер не ответил вовремя. Попробуйте ещё раз." } };
      }
      return { status: 0 };
    }
  });
}
const maxArchiveBytes = 300 * 1024 * 1024;
const maxExtractedBytes = 400 * 1024 * 1024;
const archivedLogs = /(?:^|\/)[^/]+\.log(?:\.\d+)?(?:\.lck)?$/i;
const privateFiles = /* @__PURE__ */ new Set(["lastlogin", "nodus/accounts.txt"]);
async function folderExists(path2) {
  const entry = await promises.lstat(path2).catch((error) => {
    if (error.code === "ENOENT") return null;
    throw error;
  });
  if (entry && !entry.isDirectory()) throw new Error("Путь клиента занят файлом или ссылкой.");
  return Boolean(entry);
}
async function downloadArchive(repository, branch, path2) {
  const project = new URL(repository).pathname;
  const url = `https://codeload.github.com${project}/zip/refs/heads/${encodeURIComponent(branch)}`;
  const response = await fetch(url, { redirect: "error", signal: AbortSignal.timeout(6e5) });
  if (!response.ok || !response.body) throw new Error(`GitHub вернул HTTP ${response.status}.`);
  let downloaded = 0;
  const limit = new node_stream.Transform({
    transform(chunk, _, callback) {
      downloaded += chunk.length;
      if (downloaded > maxArchiveBytes) callback(new Error("Архив клиента слишком большой."));
      else callback(null, chunk);
    }
  });
  await promises$1.pipeline(response.body, limit, node_fs.createWriteStream(path2, { flags: "wx" }));
}
async function extractClient(archive, target) {
  const zip = await yauzl.openPromise(archive, { strictFileNames: true });
  let extracted = 0;
  try {
    for await (const entry of zip.eachEntry()) {
      const [, ...parts] = entry.fileName.split("/");
      if (!parts.length || entry.fileName.endsWith("/")) continue;
      const relativePath = parts.join("/").toLowerCase();
      if (privateFiles.has(relativePath) || parts[0].toLowerCase() === "crash-reports" || archivedLogs.test(relativePath)) continue;
      const fileType = entry.externalFileAttributes >>> 16 & 61440;
      if (fileType && fileType !== 32768) throw new Error("Архив содержит специальный файл.");
      if (parts.some((part) => !part || /[:*?"<>|\x00-\x1f]|[. ]$|^(?:con|prn|aux|nul|com[1-9¹²³]|lpt[1-9¹²³])(?:\.|$)/i.test(part))) {
        throw new Error("Архив содержит недопустимое имя файла.");
      }
      extracted += entry.uncompressedSize;
      if (extracted > maxExtractedBytes) throw new Error("Распакованный клиент слишком большой.");
      const output = node_path.join(target, ...parts);
      await promises.mkdir(node_path.dirname(output), { recursive: true });
      await promises$1.pipeline(await zip.openReadStreamPromise(entry), node_fs.createWriteStream(output, { flags: "wx" }));
    }
  } finally {
    zip.close();
  }
}
async function restoreMissing(source, target) {
  for (const entry of await promises.readdir(source, { withFileTypes: true })) {
    const from = node_path.join(source, entry.name);
    const to = node_path.join(target, entry.name);
    if (entry.isDirectory()) {
      if (!await folderExists(to)) await promises.mkdir(to);
      await restoreMissing(from, to);
    } else {
      await promises.copyFile(from, to, node_fs.constants.COPYFILE_EXCL).catch((error) => {
        if (error.code !== "EEXIST") throw error;
      });
    }
  }
}
async function installClient({ repository, branch }, target, checkFiles, repair = false) {
  if (await folderExists(target) && !repair) return;
  if (process.platform !== "win32") {
    throw new Error(`Ветка ${branch} содержит готовый клиент для Windows.`);
  }
  const parent = node_path.dirname(target);
  await promises.mkdir(parent, { recursive: true });
  const staging = await promises.mkdtemp(node_path.join(parent, ".oldmine-install-"));
  try {
    const archive = node_path.join(staging, "client.zip");
    const client = node_path.join(staging, "client");
    await downloadArchive(repository, branch, archive);
    await extractClient(archive, client);
    if (!checkFiles(client).allRequiredExist) {
      throw new Error("В архиве отсутствуют обязательные файлы клиента.");
    }
    if (!await folderExists(target)) await promises.rename(client, target);
    else if (repair) await restoreMissing(client, target);
  } finally {
    await promises.rm(staging, { recursive: true, force: true, maxRetries: 3 }).catch((error) => {
      console.warn("Не удалось удалить временные файлы установки:", error);
    });
  }
}
const clientConfig = {
  repository: "https://github.com/DrusGalkin/oldmine",
  branch: "vanila-1.4.7",
  javaMajor: 8
};
const repositoryURL = /^https:\/\/github\.com\/[a-zA-Z0-9][a-zA-Z0-9-]{0,38}\/[a-zA-Z0-9_.-]{1,100}$/;
const branchName = /^[a-zA-Z0-9][a-zA-Z0-9._-]{0,63}$/;
let servers = /* @__PURE__ */ new Map();
function validServer(server) {
  return Number.isSafeInteger(server?.id) && server.id > 0 && repositoryURL.test(server.repository) && !/\/\.+$/.test(server.repository) && branchName.test(server.branch) && !server.branch.includes("..") && !/\.$/.test(server.branch) && !/^(con|prn|aux|nul|com[0-9]|lpt[0-9])(\.|$)/i.test(server.branch) && Number.isInteger(server.javaMajor) && server.javaMajor >= 8 && server.javaMajor <= 99;
}
async function loadServers() {
  try {
    const response = await fetch(`${apiUrl}/auth/launcher/servers`, {
      redirect: "error",
      signal: AbortSignal.timeout(1e4)
    });
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    const catalog = await response.json();
    if (!Array.isArray(catalog) || !catalog.every(validServer)) throw new Error("Некорректный каталог");
    servers = new Map(catalog.map((server) => [server.id, server]));
    return { servers: catalog };
  } catch (error) {
    console.error("Ошибка загрузки серверов:", error);
    return { error: "Не удалось загрузить список серверов. Попробуйте обновить его." };
  }
}
function getServer(id) {
  const server = servers.get(id);
  if (!server) throw new Error("Сервер недоступен. Обновите список.");
  return server;
}
function instancePath(root, server) {
  if (!server || server.id === 1 && server.repository.toLowerCase() === clientConfig.repository.toLowerCase() && server.branch === clientConfig.branch) {
    return node_path.join(root, "instances", clientConfig.branch);
  }
  const source = node_crypto.createHash("sha256").update(server.repository.toLowerCase()).digest("hex").slice(0, 12);
  return node_path.join(root, "instances", `server-${server.id}-${source}`, server.branch);
}
registerBackend();
function createWindow() {
  const mainWindow = new electron.BrowserWindow({
    width: 1100,
    height: 600,
    minWidth: 800,
    minHeight: 500,
    show: false,
    autoHideMenuBar: true,
    backgroundColor: "#141713",
    ...process.platform === "linux" ? { icon } : {},
    webPreferences: {
      preload: path.join(__dirname, "../preload/index.js"),
      sandbox: false,
      contextIsolation: true,
      nodeIntegration: false
    },
    icon
  });
  mainWindow.on("ready-to-show", () => {
    mainWindow.show();
    mainWindow.focus();
  });
  mainWindow.webContents.setWindowOpenHandler((details) => {
    electron.shell.openExternal(details.url);
    return { action: "deny" };
  });
  if (utils.is.dev && process.env["ELECTRON_RENDERER_URL"]) {
    mainWindow.loadURL(process.env["ELECTRON_RENDERER_URL"]);
  } else {
    mainWindow.loadFile(path.join(__dirname, "../renderer/index.html"));
  }
  return mainWindow;
}
electron.ipcMain.handle("open-path", (_, folderPath) => {
  try {
    if (fs.existsSync(folderPath)) {
      electron.shell.openPath(folderPath);
      return { success: true, path: folderPath };
    } else {
      return { success: false, error: "Path does not exist", path: folderPath };
    }
  } catch (error) {
    return { success: false, error: error.message, path: folderPath };
  }
});
const getAppDataPath = (appName = "oldmine") => {
  return path.join(electron.app.getPath("userData"), appName);
};
const getInstancePath = (server) => instancePath(getAppDataPath(), server);
const getMinecraftPath = (server) => path.join(getInstancePath(server), ".minecraft");
const initializeAppFolders = (appName = "oldmine") => {
  const appDataPath = getAppDataPath(appName);
  const folders = {
    base: appDataPath,
    config: path.join(appDataPath, "config"),
    cache: path.join(appDataPath, "cache"),
    logs: path.join(appDataPath, "logs"),
    instances: path.join(appDataPath, "instances"),
    downloads: path.join(appDataPath, "downloads"),
    temp: path.join(appDataPath, "temp"),
    screenshots: path.join(appDataPath, "screenshots"),
    backups: path.join(appDataPath, "backups")
  };
  Object.values(folders).forEach((folderPath) => {
    if (!fs.existsSync(folderPath)) {
      fs.mkdirSync(folderPath, { recursive: true });
    }
  });
  return folders;
};
const runExecutable = node_util.promisify(child_process.execFile);
const checkJavaInstallation = async (javaMajor = clientConfig.javaMajor) => {
  const javaName = process.platform === "win32" ? "java.exe" : "java";
  const homes = [process.env.OLDMINE_JAVA_HOME, path.join(getAppDataPath(), "runtime", `java${javaMajor}`), process.env.JAVA_HOME];
  const candidates = [...homes.filter(Boolean).map((home) => path.join(home, "bin", javaName)), javaName];
  for (const executable of candidates) {
    try {
      const { stdout, stderr } = await runExecutable(executable, ["-version"], { windowsHide: true, timeout: 5e3 });
      const version = `${stdout}
${stderr}`.match(/version "([^"]+)"/)?.[1];
      const major = version?.split(".")[version.startsWith("1.") ? 1 : 0];
      if (Number(major) === javaMajor) return { installed: true, version, executable };
    } catch {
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
      model: os.cpus()[0]?.model || "Unknown",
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
  const requiredFiles = [
    { path: path.join(minecraftPath, "bin", "minecraft.jar"), optional: false },
    { path: path.join(minecraftPath, "bin", "lwjgl.jar"), optional: false },
    { path: path.join(minecraftPath, "bin", "lwjgl_util.jar"), optional: false },
    { path: path.join(minecraftPath, "bin", "jinput.jar"), optional: false },
    { path: path.join(minecraftPath, "bin", "natives"), optional: false, isDir: true },
    { path: path.join(minecraftPath, "resources"), optional: true, isDir: true }
  ];
  const results = requiredFiles.map((file) => {
    const exists = file.isDir ? fs.existsSync(file.path) && fs.statSync(file.path).isDirectory() : fs.existsSync(file.path);
    return {
      ...file,
      exists,
      status: exists ? "found" : file.optional ? "optional_missing" : "required_missing"
    };
  });
  const missingRequired = results.filter((f) => !f.optional && !f.exists);
  const allRequiredExist = missingRequired.length === 0;
  return {
    files: results,
    allRequiredExist,
    missingRequired: missingRequired.map((f) => f.path),
    minecraftPath
  };
};
const launchMinecraft = async (server, options = {}) => {
  const {
    username = "Player",
    maxMemory = "1024M",
    minMemory = "512M",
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
    console.warn("Отсутствуют некоторые обязательные файлы:", minecraftFiles.missingRequired);
    const result = await electron.dialog.showMessageBox({
      type: "warning",
      title: "Предупреждение",
      message: "Не найдены некоторые файлы Minecraft",
      detail: "Продолжить запуск? Некоторые функции могут не работать.",
      buttons: ["Продолжить", "Отмена"],
      defaultId: 0,
      cancelId: 1
    });
    if (result.response === 1) {
      throw new Error("Запуск отменен пользователем");
    }
  }
  const javaArgs = [
    `-Xmx${maxMemory}`,
    `-Xms${minMemory}`,
    `-Duser.home=${instance}`,
    `-Djava.library.path=${path.join(minecraftPath, "bin", "natives")}`,
    "-cp",
    [
      path.join(minecraftPath, "bin", "minecraft.jar"),
      path.join(minecraftPath, "bin", "lwjgl.jar"),
      path.join(minecraftPath, "bin", "lwjgl_util.jar"),
      path.join(minecraftPath, "bin", "jinput.jar")
    ].join(process.platform === "win32" ? ";" : ":"),
    "net.minecraft.client.Minecraft",
    username,
    "0"
  ];
  javaArgs.push(
    "--width",
    windowWidth.toString(),
    "--height",
    windowHeight.toString()
  );
  console.log("Запуск Minecraft с аргументами:", javaArgs);
  return new Promise((resolve, reject) => {
    const log = fs.openSync(path.join(minecraftPath, "oldmine-launch.log"), "a");
    let javaProcess;
    try {
      const env = process.platform !== "win32" ? process.env : { ...process.env, APPDATA: instance };
      javaProcess = child_process.spawn(javaInfo.executable, javaArgs, {
        cwd: minecraftPath,
        stdio: ["ignore", log, log],
        detached: true,
        windowsHide: true,
        env
      });
    } finally {
      fs.closeSync(log);
    }
    javaProcess.on("close", (code) => {
      console.log(`Minecraft завершился с кодом: ${code}`);
    });
    javaProcess.on("error", (error) => {
      console.error("Ошибка запуска Minecraft:", error);
      reject(error);
    });
    javaProcess.once("spawn", () => {
      javaProcess.unref();
      resolve({
        success: true,
        pid: javaProcess.pid,
        minecraftPath,
        username,
        version: server.version,
        javaInfo,
        launchTime: (/* @__PURE__ */ new Date()).toISOString()
      });
    });
  });
};
electron.app.whenReady().then(() => {
  utils.electronApp.setAppUserModelId("com.oldmine.launcher");
  const appFolders = initializeAppFolders("oldmine");
  console.log("Папки приложения инициализированы:", appFolders);
  electron.app.on("browser-window-created", (_, window) => {
    utils.optimizer.watchWindowShortcuts(window);
  });
  createWindow();
  electron.app.on("activate", function() {
    if (electron.BrowserWindow.getAllWindows().length === 0) {
      createWindow();
    }
  });
});
electron.app.on("window-all-closed", () => {
  if (process.platform !== "darwin") {
    electron.app.quit();
  }
});
electron.ipcMain.handle("ping", () => {
  console.log("pong");
  return "pong";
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
electron.ipcMain.handle("get-launcher-servers", loadServers);
electron.ipcMain.handle("get-minecraft-path", (_, id) => getMinecraftStatus(getServer(id)));
const installations = /* @__PURE__ */ new Map();
electron.ipcMain.handle("install-minecraft-client", async (_, id, repair) => {
  try {
    const server = getServer(id);
    const target = getMinecraftPath(server);
    if (!installations.has(target)) {
      installations.set(target, installClient(server, target, checkMinecraftFiles, repair === true).finally(() => installations.delete(target)));
    }
    await installations.get(target);
    return getMinecraftStatus(server);
  } catch (error) {
    console.error("Не удалось установить клиент Oldmine:", error);
    return { error: error.message === "fetch failed" || error.name === "TimeoutError" ? "Не удалось скачать клиент с GitHub. Проверьте подключение к интернету." : error.message };
  }
});
electron.ipcMain.handle("get-app-paths", () => {
  const appFolders = initializeAppFolders("oldmine");
  return {
    ...appFolders,
    originalMinecraft: getMinecraftPath(),
    javaHome: process.env.JAVA_HOME || "",
    temp: electron.app.getPath("temp"),
    desktop: electron.app.getPath("desktop"),
    documents: electron.app.getPath("documents"),
    downloads: electron.app.getPath("downloads")
  };
});
electron.ipcMain.handle("get-system-info", () => {
  return getSystemInfo();
});
electron.ipcMain.handle("check-java", async () => {
  return await checkJavaInstallation();
});
electron.ipcMain.handle("launch-minecraft", async (_, id, options) => {
  try {
    return await launchMinecraft(getServer(id), options);
  } catch (error) {
    console.error("Ошибка запуска Minecraft:", error);
    throw error;
  }
});
electron.ipcMain.handle("open-folder", (_, id) => {
  const minecraftPath = getMinecraftPath(getServer(id));
  if (!fs.existsSync(minecraftPath)) {
    return { success: false, error: "Папка Minecraft не найдена" };
  }
  return electron.shell.openPath(minecraftPath).then((error) => ({ success: !error, error }));
});
electron.ipcMain.handle("select-folder", async () => {
  const result = await electron.dialog.showOpenDialog({
    properties: ["openDirectory", "createDirectory"],
    title: "Выберите папку Minecraft",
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
electron.ipcMain.handle("save-config", (_, config) => {
  const configPath = path.join(getAppDataPath("oldmine"), "config", "settings.json");
  try {
    fs.writeFileSync(configPath, JSON.stringify(config, null, 2), "utf8");
    return { success: true, path: configPath };
  } catch (error) {
    return { success: false, error: error.message };
  }
});
electron.ipcMain.handle("load-config", () => {
  const configPath = path.join(getAppDataPath("oldmine"), "config", "settings.json");
  try {
    if (fs.existsSync(configPath)) {
      const data = fs.readFileSync(configPath, "utf8");
      return { success: true, config: JSON.parse(data) };
    } else {
      return {
        success: true,
        config: {
          username: "Player",
          memory: { max: "1024M", min: "512M" },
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
electron.ipcMain.handle("download-file", async (_, { url, destination, filename }) => {
  return { success: false, message: "Not implemented" };
});
