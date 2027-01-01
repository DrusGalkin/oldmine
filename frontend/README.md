# React + Vite

This template provides a minimal setup to get React working in Vite with HMR and some ESLint rules.

Currently, two official plugins are available:

- [@vitejs/plugin-react](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react) uses [Babel](https://babeljs.io/) (or [oxc](https://oxc.rs) when used in [rolldown-vite](https://vite.dev/guide/rolldown)) for Fast Refresh
- [@vitejs/plugin-react-swc](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react-swc) uses [SWC](https://swc.rs/) for Fast Refresh

## React Compiler

The React Compiler is not enabled on this template because of its impact on dev & build performances. To add it, see [this documentation](https://react.dev/learn/react-compiler/installation).

## Expanding the ESLint configuration

If you are developing a production application, we recommend using TypeScript with type-aware lint rules enabled. Check out the [TS template](https://github.com/vitejs/vite/tree/main/packages/create-vite/template-react-ts) for information on how to integrate TypeScript and [`typescript-eslint`](https://typescript-eslint.io) in your project.

## Скачивание лаунчера

Перед запуском Vite или сборкой сайта положите сборки в
`public/downloads/Oldmine-Windows.zip` и `public/downloads/Oldmine.AppImage`.
Файлы из этой папки не попадают в Git. Для размещения на другом сервере
задайте `VITE_LAUNCHER_WINDOWS_URL` и `VITE_LAUNCHER_LINUX_URL` в `.env.local`
или в окружении сборки. Ссылки имеют приоритет над локальными файлами.
Если для системы нет ни файла, ни ссылки, кнопка будет отключена.
После изменения файлов перезапустите Vite или пересоберите сайт.

## Карта мира

Список серверов берётся из `/api/auth/launcher/servers`. Для каждого сервера
запустите отдельный процесс из каталога frontend. Первое число — ID из каталога,
путь ведёт к папке с level.dat и region/*.mca. Поддерживается формат Anvil
Minecraft 1.4.7. Для работы достаточно доступа на чтение к сохранению.

```sh
python3 -m venv .venv
.venv/bin/python -m pip install -r scripts/requirements.txt
.venv/bin/python scripts/render_map.py 1 ../backend/minecraft-server/world --watch
```

Без `--watch` создаётся один снимок. В режиме наблюдения процесс проверяет
файлы каждые три секунды и перерисовывает мир целиком при изменении.
Браузер опрашивает метаданные раз в три секунды и загружает PNG при смене версии.
Время появления изменений зависит от автосохранения Minecraft и размера мира.
Для больших миров стоит перейти на рендер отдельных тайлов.

Vite раздаёт `public/maps/<ID>/`. После сборки для постоянного обновления
укажите `--output dist/maps` или каталог, доступный на сайте по пути /maps/.
Отключите кеширование map.json на веб-сервере. Исходные сохранения держите вне
публичной директории. При перезапуске сайта также запустите процессы рендера.
