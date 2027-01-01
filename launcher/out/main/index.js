"use strict";
const node_path = require("node:path");
const electron = require("electron");
const path = require("path");
const utils = require("@electron-toolkit/utils");
const fs = require("fs");
const child_process = require("child_process");
const node_util = require("node:util");
const os = require("os");
const node_fs = require("node:fs");
const promises = require("node:fs/promises");
const node_stream = require("node:stream");
const promises$1 = require("node:stream/promises");
const yauzl = require("yauzl");
const node_crypto = require("node:crypto");
const isAlpha = (server) => server.branch === "alpha-1.1.0" && server.repository.toLowerCase() === "https://github.com/drusgalkin/oldmine";
const alphaRequired = [
  "src/RealmiteAgent.java",
  "src/RealmiteArt.java",
  ...process.platform === "win32" ? ["client.ps1", "prepare.ps1", "build.ps1", "test-client.ps1"] : ["client.sh", "prepare.py"]
];
function alphaCommand(java, username) {
  const windows = process.platform === "win32";
  const env = { ...process.env };
  if (node_path.dirname(java) !== ".") env.OLDMINE_JAVA_HOME = node_path.dirname(node_path.dirname(java));
  if (windows) {
    return {
      executable: node_path.join(process.env.SystemRoot, "System32", "WindowsPowerShell", "v1.0", "powershell.exe"),
      args: ["-NoProfile", "-ExecutionPolicy", "Bypass", "-File", "./client.ps1", "-Username", username],
      env
    };
  }
  return { executable: "/bin/bash", args: ["./client.sh", "--username", username], env };
}
const icon = path.join(__dirname, "../../resources/icon.png");
const apiUrl = "http://localhost:4000/api";
const accountRoutes = {
  "POST auth/login": true,
  "POST auth/register": true,
  "GET auth/media/art": true,
  "GET auth/profile": true,
  "GET auth/logout": true
};
function registerBackend() {
  electron.ipcMain.handle("oldmine-api", async ({ sender }, { method, route, data }) => {
    const accountRoute = Object.hasOwn(accountRoutes, `${method} ${route}`);
    const upload = method === "POST" && /^(skins|cloaks)\/$/.test(route);
    const cosmetic = (method === "GET" || method === "DELETE") && /^(skins|cloaks)\/\d+$/.test(route);
    const image = method === "GET" && /^(skins|cloaks)\/uploads\/[A-Za-z0-9_]{3,16}\.png$/.test(route);
    const artwork = method === "GET" && /^auth\/media\/files\/[1-9]\d*$/.test(route);
    if (!artwork && !accountRoute && !upload && !cosmetic && !image) {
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
      if ((image || artwork) && response.ok) {
        const mime = artwork ? "image/jpeg" : "image/png";
        const contentType = response.headers.get("content-type");
        if (contentType !== mime) return { status: 502 };
        const bytes = Buffer.from(await response.arrayBuffer());
        return { status: response.status, data: `data:${mime};base64,${bytes.toString("base64")}` };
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
const isScp = (server) => server.branch === "beta-1.8.1-scp";
const extras = /* @__PURE__ */ new Map([
  ["keyboard/linux/lwjgl.jar", "bin/lwjgl.jar"],
  ["keyboard/linux/lwjgl_util.jar", "bin/lwjgl_util.jar"],
  ["keyboard/linux/liblwjgl64.so", "bin/linux/liblwjgl64.so"],
  ["keyboard/linux/liblwjgl.so", "bin/linux/liblwjgl.so"],
  ["ru/Russian.jar", "bin/Russian.jar"],
  ["scp-beta/EffectsBeta.jar", "bin/EffectsBeta.jar"]
]);
function scpPath(path2) {
  const root = "1.8.1/data/.minecraft/";
  return path2.startsWith(root) ? path2.slice(root.length) : extras.get(path2);
}
const scpRequired = [
  "bin/linux/liblwjgl64.so",
  "bin/Russian.jar",
  "bin/EffectsBeta.jar",
  "mods/SCPBeta.jar",
  "mods/SCPNet.jar"
];
function scpArgs(root, username) {
  const bin = node_path.join(root, "bin");
  const jars = ["lwjgl", "Russian", "EffectsBeta", "minecraft", "lwjgl_util", "jinput"];
  return [
    "-Djava.library.path=" + [node_path.join(bin, "linux"), node_path.join(bin, "natives")].join(node_path.delimiter),
    "-cp",
    jars.map((name) => node_path.join(bin, name + ".jar")).join(node_path.delimiter),
    "net.minecraft.client.Minecraft",
    username
  ];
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
async function downloadArchive(repository, commit, path2, report) {
  report({ stage: "downloading", current: 0 });
  const project = new URL(repository).pathname;
  const url = `https://codeload.github.com${project}/zip/${commit}`;
  const response = await fetch(url, { redirect: "error", signal: AbortSignal.timeout(6e5) });
  if (!response.ok || !response.body) throw new Error(`GitHub вернул HTTP ${response.status}.`);
  const total = response.headers.get("content-encoding") ? 0 : Number(response.headers.get("content-length"));
  let downloaded = 0;
  const started = Date.now();
  let last = started;
  function notify() {
    const now = Date.now();
    const speed = now - started >= 500 ? downloaded * 1e3 / (now - started) : 0;
    report({ stage: "downloading", current: downloaded, total, speed });
    last = now;
  }
  const limit = new node_stream.Transform({
    transform(chunk, _, callback) {
      downloaded += chunk.length;
      if (downloaded > maxArchiveBytes) callback(new Error("Архив клиента слишком большой."));
      else {
        if (Date.now() - last >= 200) notify();
        callback(null, chunk);
      }
    }
  });
  await promises$1.pipeline(response.body, limit, node_fs.createWriteStream(path2, { flags: "wx" }));
  notify();
}
async function extractClient(archive, target, scp, report) {
  const zip = await yauzl.openPromise(archive, { strictFileNames: true });
  const files = [];
  let extracted = 0;
  let current = 0;
  let last = 0;
  try {
    for await (const entry of zip.eachEntry()) {
      if (Date.now() - last >= 150) {
        report({ stage: "extracting", current, total: zip.entryCount });
        last = Date.now();
      }
      current++;
      const source = entry.fileName.split("/").slice(1).join("/");
      const path2 = scp ? scpPath(source) : source;
      if (!path2 || path2.endsWith("/")) continue;
      const parts = path2.split("/");
      const relativePath = parts.join("/").toLowerCase();
      if (privateFiles.has(relativePath) || parts[0].toLowerCase() === "crash-reports" || archivedLogs.test(relativePath)) continue;
      if (/^(saves|screenshots|stats|nodus|\.oldmine)(\/|$)/.test(relativePath)) continue;
      if (relativePath === ".oldmine-managed" || relativePath === ".oldmine-revision" || relativePath.endsWith(".lck")) continue;
      const fileType = entry.externalFileAttributes >>> 16 & 61440;
      if (fileType && fileType !== 32768) throw new Error("Архив содержит специальный файл.");
      if (parts.some((part) => !part || /[:*?"<>|\x00-\x1f]|[. ]$|^(?:con|prn|aux|nul|com[1-9¹²³]|lpt[1-9¹²³])(?:\.|$)/i.test(part))) {
        throw new Error("Архив содержит недопустимое имя файла.");
      }
      extracted += entry.uncompressedSize;
      if (extracted > maxExtractedBytes) throw new Error("Распакованный клиент слишком большой.");
      if (managed.test(parts.join("/"))) files.push(parts.join("/"));
      const output = node_path.join(target, ...parts);
      await promises.mkdir(node_path.dirname(output), { recursive: true });
      await promises$1.pipeline(await zip.openReadStreamPromise(entry), node_fs.createWriteStream(output, { flags: "wx" }));
    }
  } finally {
    zip.close();
  }
  return files;
}
const revisionFile = ".oldmine-revision";
const managed = /^(bin|lib|icons|licenses|client-src|mods|coremods|resources)\/|^client\.(sh|bat)$/i;
async function preserveProfile(source, destination, previous, prefix = "") {
  for (const entry of await promises.readdir(source, { withFileTypes: true })) {
    const relative = prefix + entry.name;
    if (relative === revisionFile || relative === ".oldmine-managed") continue;
    const from = node_path.join(source, entry.name);
    const to = node_path.join(destination, entry.name);
    if (entry.isDirectory()) {
      await promises.mkdir(to, { recursive: true });
      await preserveProfile(from, to, previous, relative + "/");
    } else if (entry.isFile()) {
      if (managed.test(relative)) {
        if (previous.has(relative)) continue;
        try {
          await promises.lstat(to);
          continue;
        } catch (error) {
          if (error.code !== "ENOENT") throw error;
        }
      }
      await promises.copyFile(from, to);
    } else {
      throw new Error("В папке игры есть ссылка или специальный файл.");
    }
  }
}
async function latestCommit(repository, branch) {
  const url = repository.replace(/\.git$/, "") + ".git/info/refs?service=git-upload-pack";
  const response = await fetch(url, {
    redirect: "error",
    cache: "no-store",
    signal: AbortSignal.timeout(1e4)
  });
  if (!response.ok) throw new Error(`Не удалось получить список веток (HTTP ${response.status}).`);
  const data = Buffer.from(await response.arrayBuffer());
  for (let offset = 0; offset < data.length; ) {
    const prefix = data.toString("ascii", offset, offset + 4);
    if (!/^[0-9a-f]{4}$/i.test(prefix)) break;
    const length = parseInt(prefix, 16);
    offset += 4;
    if (length === 0) continue;
    if (length < 4 || offset + length - 4 > data.length) break;
    const line = data.toString("utf8", offset, offset + length - 4).split("\0")[0].trimEnd();
    offset += length - 4;
    if (line.slice(40) === ` refs/heads/${branch}` && /^[0-9a-f]{40}$/.test(line.slice(0, 40))) {
      return line.slice(0, 40);
    }
  }
  throw new Error("Ветка клиента не найдена в ответе Git.");
}
async function installClient(server, target, checkFiles, report = () => {
}, action = "play") {
  const { repository, branch } = server;
  if (isScp(server) && process.platform !== "linux") throw new Error("Для этой сборки требуется Linux.");
  if (!["win32", "linux"].includes(process.platform)) throw new Error("Система не поддерживается.");
  const parent = node_path.dirname(target);
  const backup = node_path.join(parent, ".oldmine-previous");
  await promises.mkdir(parent, { recursive: true });
  if (!await folderExists(target) && await folderExists(backup)) await promises.rename(backup, target);
  const exists = await folderExists(target);
  const ready = exists && checkFiles(target).allRequiredExist;
  if (ready && action === "play") return "ready";
  report({ stage: "checking" });
  const commit = await latestCommit(repository, branch);
  const revision = await promises.readFile(node_path.join(target, revisionFile), "utf8").catch(() => "");
  if (ready && revision === commit) return "current";
  if (action === "check") return "available";
  let staging;
  try {
    staging = await promises.mkdtemp(node_path.join(parent, ".oldmine-install-"));
    const archive = node_path.join(staging, "client.zip");
    const client = node_path.join(staging, "client");
    await downloadArchive(repository, commit, archive, report);
    const files = await extractClient(archive, client, isScp(server), report);
    if (!checkFiles(client).allRequiredExist) throw new Error("Неполный комплект файлов клиента.");
    report({ stage: "installing" });
    if (exists) {
      const manifest = await promises.readFile(node_path.join(target, ".oldmine-managed"), "utf8").catch(() => "[]");
      if (isAlpha(server)) {
        const local = node_path.join(target, "local");
        if (await folderExists(local)) {
          await promises.mkdir(node_path.join(client, "local"), { recursive: true });
          await preserveProfile(local, node_path.join(client, "local"), /* @__PURE__ */ new Set(), "local/");
        }
      } else {
        await preserveProfile(target, client, new Set(JSON.parse(manifest)));
      }
    }
    await promises.writeFile(node_path.join(client, ".oldmine-managed"), JSON.stringify(files));
    await promises.writeFile(node_path.join(client, revisionFile), commit);
    if (exists) {
      if (await folderExists(backup)) await promises.rm(backup, { recursive: true });
      await promises.rename(target, backup);
    }
    try {
      await promises.rename(client, target);
    } catch (error) {
      if (exists) await promises.rename(backup, target);
      throw error;
    }
    return "installed";
  } finally {
    if (staging) await promises.rm(staging, { recursive: true, force: true, maxRetries: 3 }).catch(console.warn);
  }
}
const clientConfig = {
  repository: "https://github.com/DrusGalkin/oldmine",
  branch: "client-1.4.7",
  version: "1.4.7",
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
    for (const server of catalog) {
      if (server.repository.toLowerCase() === clientConfig.repository.toLowerCase() && server.branch === "vanila-1.4.7") {
        server.branch = clientConfig.branch;
      }
    }
    servers = new Map(catalog.map((server) => [server.id, server]));
    return { servers: catalog };
  } catch (error) {
    console.error("Ошибка загрузки клиентов:", error);
    return { error: "Не удалось загрузить список клиентов. Попробуйте обновить его." };
  }
}
function getServer(id) {
  const server = servers.get(id);
  if (!server) throw new Error("Клиент недоступен. Обновите список.");
  return server;
}
function instancePath(root, server) {
  if (!server || server.id === 1 && server.repository.toLowerCase() === clientConfig.repository.toLowerCase() && server.branch === clientConfig.branch) {
    return node_path.join(root, "instances", "vanila-1.4.7");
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
    icon,
    webPreferences: {
      preload: path.join(__dirname, "../preload/index.js"),
      sandbox: false,
      contextIsolation: true,
      nodeIntegration: false
    }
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
const checkJavaInstallation = async (javaMajor = clientConfig.javaMajor, requireJdk = false) => {
  const javaName = process.platform === "win32" ? "java.exe" : "java";
  const homes = [
    process.env.OLDMINE_JAVA_HOME,
    path.join(getAppDataPath(), "runtime", `java${javaMajor}`),
    process.env.JAVA_HOME,
    process.platform === "linux" && path.join(os.homedir(), ".local", "opt", "oldmine-java8")
  ];
  const candidates = [...homes.filter(Boolean).map((home) => path.join(home, "bin", javaName)), javaName];
  for (const executable of candidates) {
    try {
      const { stdout, stderr } = await runExecutable(executable, ["-version"], { windowsHide: true, timeout: 5e3 });
      const version = `${stdout}
${stderr}`.match(/version "([^"]+)"/)?.[1];
      const major = version?.split(".")[version.startsWith("1.") ? 1 : 0];
      if (Number(major) !== javaMajor) continue;
      if (requireJdk) {
        const compiler = path.join(path.dirname(executable), process.platform === "win32" ? "javac.exe" : "javac");
        const result = await runExecutable(compiler, ["-version"], { windowsHide: true, timeout: 5e3 });
        if (!/javac 1\.8\./.test(result.stdout + result.stderr)) continue;
      }
      return { installed: true, version, executable };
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
const checkMinecraftFiles = (minecraftPath, server) => {
  const natives = process.platform === "linux" ? ["liblwjgl64.so", "libopenal64.so", "libjinput-linux64.so"] : ["lwjgl64.dll", "OpenAL64.dll", "jinput-dx8_64.dll", "jinput-raw_64.dll"];
  const requiredFiles = isAlpha(server) ? alphaRequired.map((name) => ({ path: path.join(minecraftPath, name) })) : [
    ...isScp(server) ? scpRequired.map((name) => ({ path: path.join(minecraftPath, name) })) : [],
    ...natives.map((name) => ({ path: path.join(minecraftPath, "bin", "natives", name) })),
    { path: path.join(minecraftPath, "bin", "minecraft.jar"), optional: false },
    { path: path.join(minecraftPath, "bin", "lwjgl.jar"), optional: false },
    { path: path.join(minecraftPath, "bin", "lwjgl_util.jar"), optional: false },
    { path: path.join(minecraftPath, "bin", "jinput.jar"), optional: false },
    { path: path.join(minecraftPath, "bin", "natives"), optional: false, isDir: true },
    { path: path.join(minecraftPath, "resources"), optional: true, isDir: true }
  ];
  const results = requiredFiles.map((file) => {
    const exists = file.isDir ? fs.existsSync(file.path) && fs.statSync(file.path).isDirectory() : fs.existsSync(file.path) && fs.statSync(file.path).isFile() && fs.statSync(file.path).size > 0;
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
  const javaInfo = await checkJavaInstallation(server.javaMajor, isAlpha(server));
  if (!javaInfo.installed) {
    return { success: false, javaRequired: javaInfo.requiredVersion };
  }
  const minecraftFiles = checkMinecraftFiles(minecraftPath, server);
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
  const windowJar = path.join(minecraftPath, "bin", "oldmine-window.jar");
  const customWindow = fs.existsSync(windowJar);
  const linux = process.platform === "linux" && server.version === "1.4.7";
  const resources = electron.app.isPackaged ? path.join(process.resourcesPath, "app.asar.unpacked", "resources") : path.join(electron.app.getAppPath(), "resources");
  const libraries = linux ? path.join(resources, "linux") : path.join(minecraftPath, "bin");
  const natives = path.join(minecraftPath, "bin", "natives");
  const libraryPath = linux ? [libraries, natives].join(path.delimiter) : natives;
  const alpha = isAlpha(server) ? alphaCommand(javaInfo.executable, username) : null;
  const javaArgs = alpha?.args ?? [
    `-Dminecraft.applet.TargetDirectory=${minecraftPath}`,
    `-Xmx${maxMemory}`,
    `-Xms${minMemory}`,
    `-Duser.home=${instance}`
  ];
  if (isScp(server)) {
    javaArgs.push(...scpArgs(minecraftPath, username));
  } else if (!alpha) {
    javaArgs.push(
      `-Djava.library.path=${libraryPath}`,
      "-cp",
      [
        ...customWindow ? [windowJar] : [],
        path.join(minecraftPath, "bin", "minecraft.jar"),
        path.join(libraries, "lwjgl.jar"),
        path.join(libraries, "lwjgl_util.jar"),
        path.join(minecraftPath, "bin", "jinput.jar")
      ].join(process.platform === "win32" ? ";" : ":"),
      customWindow ? "oldmine.ClientWindow" : "net.minecraft.client.Minecraft",
      username,
      "0",
      "--width",
      windowWidth.toString(),
      "--height",
      windowHeight.toString()
    );
  }
  console.log("Запуск Minecraft с аргументами:", javaArgs);
  return new Promise((resolve, reject) => {
    const log = fs.openSync(path.join(minecraftPath, "oldmine-launch.log"), "a");
    let javaProcess;
    try {
      const env = process.platform !== "win32" ? process.env : { ...process.env, APPDATA: instance };
      javaProcess = child_process.spawn(alpha?.executable ?? javaInfo.executable, javaArgs, {
        cwd: isScp(server) ? instance : minecraftPath,
        stdio: ["ignore", log, log],
        detached: true,
        windowsHide: true,
        env: alpha?.env ?? (isScp(server) ? { ...env, XMODIFIERS: "@im=none" } : env)
      });
    } finally {
      fs.closeSync(log);
    }
    running.add(minecraftPath);
    javaProcess.on("close", (code) => {
      running.delete(minecraftPath);
      if (alpha && code > 0) {
        electron.dialog.showErrorBox("Alpha 1.1.0", "Ошибка запуска. Проверьте подключение к интернету и JDK 8 x64. Подробности в oldmine-launch.log в папке игры.");
      }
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
    files: checkMinecraftFiles(minecraftPath, server)
  };
}
electron.ipcMain.handle("get-launcher-servers", loadServers);
electron.ipcMain.handle("get-minecraft-path", (_, id) => getMinecraftStatus(getServer(id)));
const busyClients = /* @__PURE__ */ new Set();
const running = /* @__PURE__ */ new Set();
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
electron.ipcMain.handle("launch-minecraft", async ({ sender }, id, options, action = "play") => {
  if (!["play", "check", "update"].includes(action)) throw new Error("Неизвестное действие.");
  const server = getServer(id);
  const target = getMinecraftPath(server);
  if (action !== "check" && running.has(target)) throw new Error("Сначала закройте игру.");
  if (busyClients.has(target)) throw new Error("Дождитесь окончания операции.");
  busyClients.add(target);
  try {
    const report = (progress) => {
      if (!sender.isDestroyed()) sender.send("client-progress", id, progress);
    };
    const status = await installClient(server, target, (root) => checkMinecraftFiles(root, server), report, action);
    if (action !== "play") return { status };
    report({ stage: "launching" });
    return { ...await launchMinecraft(server, options), installed: true };
  } finally {
    busyClients.delete(target);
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
electron.ipcMain.handle("download-file", async () => {
  return { success: false, message: "Not implemented" };
});
