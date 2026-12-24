# Oldmine Client 1.4.7

Ветка `client-1.4.7` содержит клиент Minecraft 1.4.7 для Windows и Linux на x86 и x86-64. Для следующих версий используется схема `client-<версия>`.

## Запуск

Установи Java 8 той же разрядности, что и система. Скрипты ищут Java в `OLDMINE_JAVA_HOME`, затем в `JAVA_HOME` и в `PATH`.

**Windows**

```bat
client.bat ТвойНик
```

**Linux**

```bash
./client.sh ТвойНик
```

На Linux нужен графический сеанс X11 или XWayland и драйвер OpenGL. Если архив распакован без прав на запуск, используй `bash client.sh ТвойНик`.

Клиент использует папку своего комплекта для настроек, модов и сохранений. Для входа на локальный сервер выбери `localhost:25511` в списке серверов и введи `/pass ПАРОЛЬ` после подключения. Укажи тот же ник, что и на сайте Oldmine.

## Библиотеки

Обе платформы используют исходные Java-библиотеки LWJGL 2.4.2 и JInput. Нативные библиотеки Linux из официального комплекта LWJGL 2.4.2 добавлены в `bin/natives` рядом с DLL для Windows. Лицензии находятся в `licenses`.

- [Релиз LWJGL 2.4.2 и исходники](https://sourceforge.net/projects/java-game-lib/files/Official%20Releases/LWJGL%202.4.2/)
- [Исходники OpenAL Soft 1.7.411](https://openal-soft.org/openal-releases/openal-soft-1.7.411.tar.bz2)

## Иконка окна

`icons/apple.png` содержит оригинальный спрайт красного яблока из атласа предметов этого клиента 1.4.7. Скрипты запуска применяют его к игровому окну. Исходник обёртки находится в `client-src/oldmine/ClientWindow.java`.
