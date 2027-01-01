import { Gallery, MediaAdmin, useArtwork } from "./Media";
import ServerMap from "./ServerMap";
import { useEffect, useRef, useState } from "react";
import LauncherAdmin from "./LauncherAdmin";
const api = async (path, options = {}) => {
  let res;
  try {
    res = await fetch(`/api/${path}`, {
      credentials: "include",
      ...options,
      headers: {
        ...(options.body instanceof FormData
          ? {}
          : { "Content-Type": "application/json" }),
        ...options.headers,
      },
    });
  } catch {
    throw Error("Сервер недоступен. Попробуйте позже.");
  }
  const data = await res.json().catch(() => ({}));
  if (!res.ok)
    throw Error(
      res.status >= 500
        ? "Сервис временно недоступен или ещё не настроен."
        : data.error || data.message || "Не удалось выполнить запрос",
    );
  return data;
};
const normalize = (u) => ({
  id: u.id ?? u.ID,
  name: u.name ?? u.Name,
  email: u.email ?? u.Email,
  payment: u.payment ?? u.Payment,
  admin: u.admin ?? u.Admin,
});
function Icon({ name = "cube", size = 22 }) {
  const shapes = {
    pick: (
      <>
        <path d="m4 21 12-12M9 4h7l6 6-4 4-6-6H9Z" />
      </>
    ),
    user: (
      <>
        <rect x="8" y="3" width="8" height="8" />
        <path d="M4 21v-6h16v6" />
      </>
    ),
    shield: (
      <>
        <path d="m12 2 8 3v7c0 5-8 10-8 10S4 17 4 12V5Z" />
        <path d="m8 11 3 3 5-5" />
      </>
    ),
    cube: (
      <>
        <path d="m12 2 10 5v10l-10 5L2 17V7Z" />
        <path d="m2 7 10 5 10-5M12 12v10" />
      </>
    ),
    skin: <path d="m7 3-5 4 3 5 3-2v11h8V10l3 2 3-5-5-4-5 3Z" />,
    check: <path d="m5 12 4 4L19 6" />,
    copy: (
      <>
        <rect x="8" y="8" width="12" height="13" />
        <path d="M15 8V3H3v13h5" />
      </>
    ),
    upload: (
      <>
        <path d="M12 16V3m-5 5 5-5 5 5M3 15v6h18v-6" />
      </>
    ),
  };
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.6"
      aria-hidden="true"
    >
      {shapes[name] || shapes.cube}
    </svg>
  );
}
export default function App() {
  const artwork = useArtwork(api);
  const [user, setUser] = useState(null),
    [view, setView] = useState("home"),
    [tab, setTab] = useState("overview"),
    [modal, setModal] = useState(null),
    [error, setError] = useState(""),
    [busy, setBusy] = useState(false),
    [notice, setNotice] = useState(""),
    [config, setConfig] = useState(null),
    [faq, setFaq] = useState(0),
    [skin, setSkin] = useState(null),
    [skinURL, setSkinURL] = useState(""),
    [version, setVersion] = useState(0);
  const dialog = useRef(null),
    fileInput = useRef(null);
  useEffect(() => {
    if (view !== "home" || !("IntersectionObserver" in window)) return;
    if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;

    const observer = new IntersectionObserver((entries) => {
      for (const { target, isIntersecting } of entries) {
        if (!isIntersecting) continue;
        target.classList.add("arriving");
        observer.unobserve(target);
      }
    });
    document.querySelectorAll(
      ".section-head, .feature, .world-viewport, .steps > div, .pass-card, .faq-item, .closing",
    ).forEach((element) => observer.observe(element));
    return () => observer.disconnect();
  }, [view]);

  const address = import.meta.env.VITE_SERVER_ADDRESS || "";
  const cost = config?.amount
    ? new Intl.NumberFormat("ru-RU").format(Number(config.amount))
    : "—";
  useEffect(() => {
    api("auth/profile")
      .then((u) => setUser(normalize(u)))
      .catch(() => {});
    api("auth/payment/config")
      .then(setConfig)
      .catch(() => {});
  }, []);
  useEffect(() => {
    if (modal) dialog.current?.showModal();
    else dialog.current?.close();
  }, [modal]);
  useEffect(() => {
    if (!notice) return;
    const t = setTimeout(() => setNotice(""), 6000);
    return () => clearTimeout(t);
  }, [notice]);
  useEffect(() => {
    if (!skin) {
      setSkinURL("");
      return;
    }
    const url = URL.createObjectURL(skin);
    setSkinURL(url);
    return () => URL.revokeObjectURL(url);
  }, [skin]);
  useEffect(() => {
    if (!user || !new URLSearchParams(location.search).has("payment")) return;
    setView("account");
    setTab("access");
    const id = localStorage.getItem(`oldmine-payment-${user.id}`);
    if (id)
      api(`auth/payment/${encodeURIComponent(id)}`)
        .then((d) => {
          if (d.status === "succeeded") {
            setUser((u) => ({ ...u, payment: true }));
            setNotice("Оплата подтверждена. Добро пожаловать!");
          } else
            setNotice(
              d.status === "canceled"
                ? "Платёж отменён"
                : "Оплата ещё обрабатывается. Проверьте статус в кабинете.",
            );
        })
        .catch((e) => setNotice(e.message));
    history.replaceState({}, "", location.pathname);
  }, [user?.id]); // eslint-disable-line react-hooks/exhaustive-deps
  const open = (type) => {
    setError("");
    setModal(type);
  };
  const account = () => {
    if (!user) open("login");
    else {
      setView("account");
      setTab("overview");
      window.scrollTo({ top: 0, behavior: "smooth" });
    }
  };
  const buy = () => {
    if (!user) open("register");
    else if (user.payment) {
      account();
      setTab("access");
    } else open("purchase");
  };
  async function auth(e) {
    e.preventDefault();
    setBusy(true);
    setError("");
    const v = Object.fromEntries(new FormData(e.currentTarget));
    try {
      if (modal === "register") {
        if (v.password !== v.repeat) throw Error("Пароли не совпадают");
        await api("auth/register", {
          method: "POST",
          body: JSON.stringify({
            name: v.name,
            email: v.email,
            password: v.password,
          }),
        });
      }
      const d = await api("auth/login", {
        method: "POST",
        body: JSON.stringify({ email: v.email, password: v.password }),
      });
      setUser(normalize(d.user));
      setModal(null);
      setView("account");
      setNotice("Добро пожаловать в Oldmine!");
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }
  async function pay() {
    setBusy(true);
    setError("");
    try {
      const key = `oldmine-payment-${user.id}`,
        id = localStorage.getItem(key);
      if (id) {
        const d = await api(`auth/payment/${encodeURIComponent(id)}`);
        if (d.status === "succeeded") {
          setUser((u) => ({ ...u, payment: true }));
          setModal(null);
          setNotice("Доступ уже активен");
          return;
        }
        if (d.status === "pending" && d.confirmation_url) {
          location.assign(d.confirmation_url);
          return;
        }
      }
      const d = await api("auth/payment", { method: "POST", body: "{}" });
      localStorage.setItem(key, d.id);
      location.assign(d.confirmation_url);
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }
  async function check() {
    const id = localStorage.getItem(`oldmine-payment-${user.id}`);
    if (!id) {
      setNotice("У вас пока нет платежей");
      return;
    }
    setBusy(true);
    try {
      const d = await api(`auth/payment/${encodeURIComponent(id)}`);
      if (d.status === "succeeded") {
        setUser((u) => ({ ...u, payment: true }));
        setNotice("Оплата подтверждена. Доступ активен!");
      } else
        setNotice(
          d.status === "canceled"
            ? "Платёж отменён"
            : "Платёж ещё ожидает оплаты",
        );
    } catch (e) {
      setNotice(e.message);
    } finally {
      setBusy(false);
    }
  }
  async function choose(e) {
    const f = e.target.files?.[0];
    e.target.value = "";
    if (!f) return;
    try {
      if (f.type !== "image/png" || f.size > 1048576)
        throw Error("Выберите PNG размером до 1 МБ");
      const im = await createImageBitmap(f);
      const valid = im.width === 64 && [32, 64].includes(im.height);
      im.close();
      if (!valid) throw Error("Размер скина: 64 × 32 или 64 × 64 пикселя");
      setSkin(f);
      setError("");
    } catch (e) {
      setError(e.message);
    }
  }
  async function upload() {
    setBusy(true);
    setError("");
    try {
      const body = new FormData();
      body.append("skin", skin);
      await api("skins/", { method: "POST", body });
      setSkin(null);
      setVersion(Date.now());
      setNotice(
        "Скин сохранён. Перезайдите на сервер, чтобы увидеть изменения.",
      );
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }
  const home = () => setView("home");
  return (
    <>
      <header>
        <div className="container navigation">
          <a href="#" className="brand" onClick={home}>
            OldMine
          </a>
          <nav aria-label="Основная навигация">
            <a
              className={view === "home" ? "active" : ""}
              href="#"
              onClick={home}
            >
              Главная
            </a>
            <a href="#about" onClick={home}>
              О сервере
            </a>
            <a href="#map" onClick={home}>Карта</a>
            <a href="#gallery" onClick={home}>Галерея</a>
            <a href="#start" onClick={home}>
              Как начать
            </a>
            <a href="#faq" onClick={home}>
              Вопросы
            </a>
          </nav>
          <button className="button secondary small" onClick={account}>
            <Icon name="user" size={16} />
            {user ? user.name : "Личный кабинет"}
          </button>
        </div>
      </header>
      <main>
        {view === "home" ? (
          <>
            <section className="intro container">
              <div className="intro-copy">
                <div>
                  <img src="/grass.svg" alt="" />
                  <div>
                    <h1>Тот самый Minecraft</h1>
                    <p>Первый дом из земли, звук старой двери и долгие вечера у костра. Вспомни, с чего всё начиналось в Minecraft 1.4.7.</p>
                  </div>
                </div>
                <div>
                  <img src="/apple.svg" alt="" />
                  <div>
                    <h2>Что такое OldMine?</h2>
                    <p>Закрытый сервер для спокойного выживания. Здесь строят вместе, помогают соседям и играют без платных преимуществ.</p>
                  </div>
                </div>
                <div className="intro-links">
                  <button className="button primary" onClick={buy}>
                    <Icon name="pick" /> Начать играть
                  </button>
                  <a className="text-link" href="#about">О сервере ↓</a>
                </div>
              </div>
              <article className="launcher-card">
                <div className="cover">
                  <img src={artwork.cover} alt="Обложка лаунчера OldMine" />
              <div className="fireflies" aria-hidden="true">
                {Array.from({ length: 18 }, (_, i) => (
                  <i key={i} style={{
                    left: `${8 + (i * 37) % 90}%`,
                    top: `${25 + (i * 23) % 73}%`,
                    animationDelay: `-${i * 1.7}s`,
                    animationDuration: `${6 + i % 5}s`,
                  }} />
                ))}
              </div>
                </div>
                <div className="launcher-caption">
                  <h2>Лаунчер OldMine</h2>
                  <p>Для Windows и Linux</p>
                  <button className="button primary full" onClick={() => open("download")}>
                    <svg width="18" height="18" viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="2" aria-hidden="true">
                      <path d="M9 1v11m-5-5 5 5 5-5M2 12v4h14v-4"/>
                    </svg>
                    Скачать лаунчер
                  </button>
                </div>
              </article>
            </section>
            <section className="container server-strip">
              <div className="server-label">
                <span className="block-icon">
                  <Icon size={28} />
                </span>
                <div>
                  <strong>OldMine · Java Edition</strong>
                  <p>Классическое выживание</p>
                </div>
              </div>
              <div className="server-ip">
                <small>АДРЕС СЕРВЕРА</small>
                <button
                  onClick={async () => {
                    if (!address) {
                      setNotice("Адрес сервера появится перед открытием.");
                      return;
                    }
                    try {
                      await navigator.clipboard.writeText(address);
                      setNotice("Адрес сервера скопирован");
                    } catch {
                      setNotice(address);
                    }
                  }}
                >
                  {address || "Скоро открытие"}
                  <Icon name="copy" size={16} />
                </button>
              </div>
              <a className="text-link" href="#start">
                Как подключиться
              </a>
            </section>
            <section id="about" className="container section">
              <div className="section-head panorama">
                <h2>О сервере</h2>
              </div>
              <div className="features">
                {[
                  {
                    icon: "cube",
                    tag: "КЛАССИКА",
                    title: "Тот самый геймплей",
                    text: "Никаких сотен плагинов и лишних механик. Только ты, кирка и целый мир возможностей.",
                  },
                  {
                    icon: "user",
                    tag: "СООБЩЕСТВО",
                    title: "Хорошие соседи",
                    text: "Закрытый сервер для тех, кто ценит спокойную игру. Строй рядом, объединяйся и находи друзей.",
                  },
                  {
                    icon: "shield",
                    tag: "ЧЕСТНАЯ ИГРА",
                    title: "Всё решает твоя кирка",
                    text: "Не продаём ресурсы, бессмертие и преимущества. У каждого игрока одинаковые возможности.",
                  },
                ].map((f) => (
                  <article className="feature" key={f.title}>
                    <div>
                      <Icon name={f.icon} size={28} />
                      <span>{f.tag}</span>
                    </div>
                    <h3>{f.title}</h3>
                    <p>{f.text}</p>
                  </article>
                ))}
              </div>
            </section>
            <ServerMap api={api} />
            <Gallery api={api} user={user} login={() => open("login")} notify={setNotice} />
            <section id="start" className="container section start">
              <div>
                <div className="eyebrow muted">ДО ВСТРЕЧИ У КОСТРА</div>
                <h2>
                  Твоё приключение
                  <br />
                  начинается здесь.
                </h2>
                <div className="steps">
                  {[
                    [
                      "user",
                      "Создай аккаунт",
                      "Выбери ник — под ним тебя узнают в нашем мире.",
                    ],
                    [
                      "shield",
                      "Получи проход на сервер",
                      "Оплати доступ через ЮKassa в личном кабинете.",
                    ],
                    [
                      "pick",
                      "Поставь скин и заходи",
                      "Твой персонаж, твоя история. Первый блок за тобой.",
                    ],
                  ].map(([icon, title, text]) => (
                    <div key={title}>
                      <span>
                        <Icon name={icon} />
                      </span>
                      <div>
                        <h3>{title}</h3>
                        <p>{text}</p>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
              <article className="pass-card">
                <div className="eyebrow">БИЛЕТ В СТАРЫЙ МИР</div>
                <div className="ticket">
                  <Icon name="pick" size={65} />
                  <span>
                    OLDMINE<small>PLAYER PASS</small>
                  </span>
                  <b>
                    JAVA
                    <br />
                    EDITION
                  </b>
                </div>
                <h3>Один проход. Целый мир.</h3>
                <p>Доступ к серверу и своему месту в сообществе.</p>
                <div className="price">
                  <strong>
                    {cost}
                    <small> ₽</small>
                  </strong>
                  <span>один раз · навсегда</span>
                </div>
                <ul>
                  {[
                    "Бессрочный доступ к серверу",
                    "Свой ник и собственный скин",
                    "Без подписок и игровых преимуществ",
                  ].map((x) => (
                    <li key={x}>
                      <Icon name="check" size={16} />
                      {x}
                    </li>
                  ))}
                </ul>
                <button className="button primary full" onClick={buy}>
                  {user?.payment ? "В личный кабинет" : "Получить проход"}
                </button>
                <div className="payment-note">
                  <Icon name="shield" size={14} />
                  Безопасная оплата через <b>ЮKassa</b>
                </div>
              </article>
            </section>
            <section id="faq" className="container section faq">
              <div>
                <div className="eyebrow muted">ПЕРЕД ПЕРВЫМ БЛОКОМ</div>
                <h2>Есть вопросы?</h2>
                <p>Самое важное — в паре строк.</p>
              </div>
              <div>
                {[
                  [
                    "Что такое Oldmine?",
                    "Oldmine — проект о старом Minecraft и спокойном совместном выживании. Мы собираем игроков, которым близка атмосфера первых версий игры.",
                  ],
                  [
                    "Зачем нужен платный проход?",
                    "Проход даёт бессрочный доступ к закрытому серверу. Он помогает поддерживать проект и не даёт игровых преимуществ.",
                  ],
                  [
                    "Как поменять скин?",
                    "Войди в личный кабинет, открой «Мой скин» и загрузи PNG размером 64 × 32 или 64 × 64 пикселя. Для старых версий используется классическая модель Steve.",
                  ],
                  [
                    "Что делать после оплаты?",
                    "Дождись подтверждения в личном кабинете. Доступ появится автоматически после проверки платежа. Затем используй адрес сервера и свой ник для подключения.",
                  ],
                ].map(([q, a], i) => (
                  <div className="faq-item" key={q}>
                    <button
                      aria-expanded={faq === i}
                      onClick={() => setFaq(faq === i ? -1 : i)}
                    >
                      {q}
                      <span aria-hidden="true">+</span>
                    </button>
                    <div className="faq-answer" aria-hidden={faq !== i}>
                      <div><p>{a}</p></div>
                    </div>
                  </div>
                ))}
              </div>
            </section>
            <section className="container closing">
              <span>✦</span>
              <div>
                <h2>Некоторые миры не забываются.</h2>
                <p>Давай построим ещё один.</p>
              </div>
              <button className="button primary" onClick={buy}>
                Присоединиться к Oldmine
              </button>
            </section>
          </>
        ) : (
          <section className="container section account">
            <div className="eyebrow muted">ТВОЁ МЕСТО В OLDMINE</div>
            <h1>
              Личный кабинет<span>.</span>
            </h1>
            {user && (
              <div className="account-layout">
                <aside>
                  <div className="avatar">
                    <Icon name="user" size={40} />
                  </div>
                  <h3>{user.name}</h3>
                  <p>{user.email}</p>
                  {[
                    ["overview", "user", "Обзор"],
                    ["access", "shield", "Доступ к серверу"],
                    ["skin", "skin", "Мой скин"],
                    ...(user.admin ? [["media", "shield", "Оформление"], ["launcher", "cube", "Серверы лаунчера"]] : []),
                  ].map(([id, icon, label]) => (
                    <button
                      className={tab === id ? "selected" : ""}
                      key={id}
                      onClick={() => {
                        setTab(id);
                        setError("");
                      }}
                    >
                      <Icon name={icon} />
                      {label}
                    </button>
                  ))}
                  <button
                    onClick={async () => {
                      try {
                        await api("auth/logout");
                        setUser(null);
                        home();
                        setNotice("Вы вышли из аккаунта");
                      } catch (e) {
                        setNotice(e.message);
                      }
                    }}
                  >
                    Выйти из аккаунта
                  </button>
                </aside>
                <div className="account-content">
                  {tab === "media" && user.admin ? (
                    <MediaAdmin api={api} artwork={artwork} notify={setNotice} />
                  ) : tab === "launcher" && user.admin ? (
                    <LauncherAdmin api={api} />
                  ) : tab === "overview" ? (
                    <>
                      <div className="eyebrow muted">С ВОЗВРАЩЕНИЕМ</div>
                      <h2>Привет, {user.name}!</h2>
                      <p>Всё для твоего следующего приключения.</p>
                      <div className="dashboard">
                        {[
                          [
                            "shield",
                            user.payment ? "Проход активен" : "Мир ждёт тебя",
                            user.payment
                              ? "Твой доступ к Oldmine уже открыт."
                              : "Получи бессрочный доступ к серверу.",
                            "access",
                            user.payment ? "Подключиться" : "Получить проход",
                          ],
                          [
                            "skin",
                            "Твой персонаж",
                            "Добавь немного себя в этот блочный мир.",
                            "skin",
                            "Поменять скин",
                          ],
                        ].map(([icon, title, text, target, button]) => (
                          <article key={target}>
                            <Icon name={icon} size={30} />
                            <h3>{title}</h3>
                            <p>{text}</p>
                            <button
                              className="button secondary"
                              onClick={() => setTab(target)}
                            >
                              {button}
                            </button>
                          </article>
                        ))}
                      </div>
                    </>
                  ) : tab === "access" ? (
                    <>
                      <div className="eyebrow muted">БИЛЕТ В СТАРЫЙ МИР</div>
                      <h2>Доступ к серверу</h2>
                      {user.payment ? (
                        <div className="success">
                          <Icon name="check" size={36} />
                          <h3>Проход активен</h3>
                          <p>Добро пожаловать в Oldmine, {user.name}.</p>
                          <p>
                            Адрес:{" "}
                            <strong>
                              {address || "будет объявлен перед открытием"}
                            </strong>
                          </p>
                          <p>
                            Ник: <strong>{user.name}</strong>
                          </p>
                          <a
                            className="button secondary"
                            href="#start"
                            onClick={home}
                          >
                            Как начать играть
                          </a>
                          <button className="button secondary" onClick={() => open("download")}>
                            Скачать лаунчер
                          </button>
                        </div>
                      ) : (
                        <>
                          <p>
                            Одна покупка — бессрочный доступ. Без подписки и
                            автоматических списаний.
                          </p>
                          <div className="account-offer">
                            <Icon name="pick" size={40} />
                            <div>
                              <h3>Проход Oldmine</h3>
                              <p>Выживание, сообщество и собственный скин.</p>
                            </div>
                            <strong>{cost} ₽</strong>
                          </div>
                          <div className="action-row">
                            <button className="button primary" onClick={buy}>
                              Перейти к покупке
                            </button>
                            <button
                              className="button secondary"
                              disabled={busy}
                              onClick={check}
                            >
                              Проверить оплату
                            </button>
                          </div>
                        </>
                      )}
                    </>
                  ) : (
                    <>
                      <div className="eyebrow muted">БУДЬ СОБОЙ</div>
                      <h2>Мой скин</h2>
                      <p>Классический скин для твоих новых приключений.</p>
                      <div className="skin-workspace">
                        <SkinPreview
                          src={
                            skinURL ||
                            `/MinecraftSkins/${encodeURIComponent(user.name)}.png?v=${version}`
                          }
                        />
                        <div>
                          <h3>Загрузи свой скин</h3>
                          <p>PNG · 64 × 32 или 64 × 64 пикселя · до 1 МБ</p>
                          <p>
                            Для старого Minecraft скин будет приведён к формату
                            64 × 32. Используй классическую модель Steve.
                          </p>
                          <input
                            ref={fileInput}
                            type="file"
                            accept="image/png"
                            hidden
                            onChange={choose}
                          />
                          <button
                            className="button secondary"
                            onClick={() => fileInput.current?.click()}
                          >
                            <Icon name="upload" />
                            Выбрать PNG
                          </button>
                          {skin && (
                            <>
                              <p className="filename">{skin.name}</p>
                              <button
                                disabled={busy}
                                className="button primary"
                                onClick={upload}
                              >
                                {busy ? "Сохраняем…" : "Сохранить скин"}
                              </button>
                            </>
                          )}
                          {error && (
                            <p className="error" role="alert">
                              {error}
                            </p>
                          )}
                        </div>
                      </div>
                    </>
                  )}
                </div>
              </div>
            )}
          </section>
        )}
      </main>
      <footer>
        <div className="container footer-top">
          <a href="#" className="brand" onClick={home}>
            <Icon name="pick" />
            <span>
              OLD<b>MINE</b>
            </span>
          </a>
          <p>Старый Minecraft. Новые воспоминания.</p>
          <button onClick={() => open("rules")}>Правила сервера</button>
        </div>
        <div className="container footer-bottom">
          <span>© {new Date().getFullYear()} Oldmine</span>
          <span>
            Не является официальным продуктом Minecraft. Не связан с Mojang или
            Microsoft.
          </span>
        </div>
      </footer>
      <dialog
        ref={dialog}
        onCancel={(e) => {
          if (busy) e.preventDefault();
          else setModal(null);
        }}
        onClose={() => setModal(null)}
        onClick={(e) => {
          if (e.target === dialog.current && !busy) setModal(null);
        }}
      >
        <div className="dialog-content">
          <button
            className="close"
            aria-label="Закрыть"
            disabled={busy}
            onClick={() => setModal(null)}
          >
            ×
          </button>
          {modal === "download" ? (
            <>
              <h2>Скачать лаунчер</h2>
              <p>Windows — распакуй архив и запусти my-app.exe. В Linux разреши запуск файла AppImage.</p>
              <div className="launcher-downloads">
                {[
                  ["Windows", ".zip", import.meta.env.VITE_LAUNCHER_WINDOWS_URL || import.meta.env.LOCAL_WINDOWS],
                  ["Linux", ".AppImage", import.meta.env.VITE_LAUNCHER_LINUX_URL || import.meta.env.LOCAL_LINUX],
                ].map(([os, format, url]) =>
                  url ? (
                    <a key={os} className="button primary" href={url} download>
                      {os} · {format}
                    </a>
                  ) : (
                    <button key={os} className="button secondary" disabled>
                      {os} · Пока недоступно
                    </button>
                  ),
                )}
              </div>
            </>
          ) : modal === "rules" ? (
            <>
              <div className="eyebrow muted">НАШ ОБЩИЙ МИР</div>
              <h2>Правила сервера</h2>
              <p>
                Уважай игроков и их постройки. Не разрушай и не забирай чужое
                без разрешения.
              </p>
              <p>
                Играй честно: без читов, дюпов и использования ошибок. Береги
                атмосферу в чате.
              </p>
              <p>
                Перед открытием администрация опубликует полные правила, условия
                покупки и возврата.
              </p>
            </>
          ) : modal === "purchase" ? (
            <>
              <Icon name="pick" size={36} />
              <h2>Билет в Oldmine</h2>
              <p>Бессрочный доступ для аккаунта {user?.name}.</p>
              <div className="purchase-total">
                <span>Проход на сервер</span>
                <strong>{cost} ₽</strong>
              </div>
              <p>
                Оплата откроется на защищённой странице ЮKassa. Доступ
                активируется после подтверждения платежа.
              </p>
              {!config?.enabled && (
                <p className="error">
                  Покупка пока недоступна: администрация настраивает оплату.
                </p>
              )}
              {error && (
                <p className="error" role="alert">
                  {error}
                </p>
              )}
              <button
                disabled={busy || !config?.enabled}
                className="button primary full"
                onClick={pay}
              >
                {busy ? "Готовим платёж…" : "Оплатить через ЮKassa"}
              </button>
            </>
          ) : (
            <>
              <div className="eyebrow muted">ДОБРО ПОЖАЛОВАТЬ ДОМОЙ</div>
              <h2>
                {modal === "register"
                  ? "Начало твоей истории"
                  : "С возвращением!"}
              </h2>
              <p>
                {modal === "register"
                  ? "Создай аккаунт и найди своё место в Oldmine."
                  : "Твой старый мир уже заждался."}
              </p>
              <form onSubmit={auth}>
                {modal === "register" && (
                  <label>
                    Ник в Minecraft
                    <input
                      name="name"
                      autoComplete="username"
                      required
                      pattern="[A-Za-z0-9_]{3,16}"
                      minLength={3}
                      maxLength={16}
                      placeholder="Steve"
                      title="3–16 латинских букв, цифр или символов _"
                    />
                  </label>
                )}
                <label>
                  Электронная почта
                  <input
                    name="email"
                    type="email"
                    autoComplete="email"
                    required
                    placeholder="you@example.com"
                  />
                </label>
                <label>
                  Пароль
                  <input
                    name="password"
                    type="password"
                    autoComplete={
                      modal === "register" ? "new-password" : "current-password"
                    }
                    required
                    minLength={8}
                    maxLength={32}
                    placeholder="Не менее 8 символов"
                  />
                </label>
                {modal === "register" && (
                  <label>
                    Повтори пароль
                    <input
                      name="repeat"
                      type="password"
                      autoComplete="new-password"
                      required
                      minLength={8}
                      maxLength={32}
                      placeholder="Ещё раз, на всякий случай"
                    />
                  </label>
                )}
                {error && (
                  <p className="error" role="alert">
                    {error}
                  </p>
                )}
                <button className="button primary full" disabled={busy}>
                  {busy
                    ? "Подождите…"
                    : modal === "register"
                      ? "Создать аккаунт"
                      : "Войти"}
                </button>
              </form>
              <p className="auth-switch">
                {modal === "register" ? "Уже есть аккаунт?" : "Впервые здесь?"}{" "}
                <button
                  disabled={busy}
                  onClick={() =>
                    open(modal === "register" ? "login" : "register")
                  }
                >
                  {modal === "register" ? "Войти" : "Зарегистрироваться"}
                </button>
              </p>
            </>
          )}
        </div>
      </dialog>
      {notice && (
        <div className="toast" role="status">
          <Icon />
          <span>{notice}</span>
          <button
            aria-label="Закрыть уведомление"
            onClick={() => setNotice("")}
          >
            ×
          </button>
        </div>
      )}
    </>
  );
}
function SkinPreview({ src }) {
  const canvas = useRef(null);
  useEffect(() => {
    const ctx = canvas.current.getContext("2d");
    ctx.imageSmoothingEnabled = false;
    const im = new Image();
    let live = true;
    im.onload = () => {
      if (!live) return;
      ctx.clearRect(0, 0, 160, 280);
      for (const p of [
        [8, 8, 8, 8, 48, 12, 64, 64],
        [20, 20, 8, 12, 48, 76, 64, 96],
        [44, 20, 4, 12, 16, 76, 32, 96],
        [44, 20, 4, 12, 112, 76, 32, 96],
        [4, 20, 4, 12, 48, 172, 32, 96],
        [4, 20, 4, 12, 80, 172, 32, 96],
      ])
        ctx.drawImage(im, ...p);
    };
    im.onerror = () => {
      if (!live) return;
      ctx.clearRect(0, 0, 160, 280);
      ctx.fillStyle = "#a87b58";
      ctx.fillRect(48, 12, 64, 64);
      ctx.fillStyle = "#493928";
      ctx.fillRect(48, 12, 64, 20);
      ctx.fillStyle = "#e2d8c0";
      ctx.fillRect(60, 43, 12, 8);
      ctx.fillRect(90, 43, 12, 8);
      ctx.fillStyle = "#42a4a1";
      ctx.fillRect(16, 76, 128, 96);
      ctx.fillStyle = "#6463a4";
      ctx.fillRect(48, 172, 64, 96);
    };
    im.src = src;
    return () => {
      live = false;
    };
  }, [src]);
  return (
    <div className="skin-preview">
      <canvas
        ref={canvas}
        width="160"
        height="280"
        aria-label="Предпросмотр скина спереди"
      />
      <span>КЛАССИЧЕСКАЯ МОДЕЛЬ</span>
    </div>
  );
}
