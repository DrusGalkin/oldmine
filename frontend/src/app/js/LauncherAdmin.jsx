import { useEffect, useState } from "react";

const endpoint = "auth/launcher/admin/servers";
const empty = {
  name: "",
  description: "",
  address: "",
  repository: "",
  branch: "",
  version: "",
  javaMajor: 8,
  enabled: true,
};

export default function LauncherAdmin({ api }) {
  const [servers, setServers] = useState(null);
  const [draft, setDraft] = useState(empty);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [deleting, setDeleting] = useState(null);

  useEffect(() => {
    let active = true;
    api(endpoint)
      .then((rows) => { if (active) setServers(rows); })
      .catch((err) => { if (active) setError(err.message); });
    return () => { active = false; };
  }, [api]);

  function edit(server) {
    setDraft(server);
    setDeleting(null);
    setError("");
    setNotice("");
  }

  async function save(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    setNotice("");
    try {
      const saved = await api(draft.id ? `${endpoint}/${draft.id}` : endpoint, {
        method: draft.id ? "PUT" : "POST",
        body: JSON.stringify(draft),
      });
      setServers((rows) => draft.id ? rows.map((row) => row.id === saved.id ? saved : row) : [...rows, saved]);
      setDraft(empty);
      setNotice(draft.id ? "Изменения сохранены." : "Сервер добавлен.");
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  async function remove(id) {
    setBusy(true);
    setError("");
    setNotice("");
    try {
      await api(`${endpoint}/${id}`, { method: "DELETE" });
      setServers((rows) => rows.filter((row) => row.id !== id));
      if (draft.id === id) setDraft(empty);
      setDeleting(null);
      setNotice("Сервер удалён из лаунчера.");
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  const fields = [
    ["name", "Название сервера", { required: true, maxLength: 80 }],
    ["address", "Адрес Minecraft", { placeholder: "mc.example.com:25565", maxLength: 260 }],
    ["repository", "Репозиторий GitHub", { required: true, type: "url", placeholder: "https://github.com/owner/repository", maxLength: 280 }],
    ["branch", "Ветка", { placeholder: "vanila-1.4.7", maxLength: 64 }],
    ["version", "Версия Minecraft", { required: true, placeholder: "1.4.7", maxLength: 40 }],
    ["javaMajor", "Версия Java", { required: true, type: "number", min: 8, max: 99 }],
  ];

  return (
    <section className="launcher-admin">
      <h2>Серверы лаунчера</h2>
      {servers === null && !error && <p role="status">Загружаем серверы…</p>}
      {error && <p className="form-error" role="alert">{error}</p>}
      {notice && <p role="status">{notice}</p>}
      {servers && (
        <>
          {servers.length === 0 && <p>Список серверов пока пуст.</p>}
          <ul className="launcher-admin-list">
            {servers.map((server) => (
              <li key={server.id}>
                <div>
                  <strong>{server.name}</strong>
                  <p>Minecraft {server.version} · {server.enabled ? "В лаунчере" : "Скрыт"}</p>
                  {server.address && <p>{server.address}</p>}
                </div>
                <div className="launcher-admin-actions">
                  <button className="button secondary small" disabled={busy} onClick={() => edit(server)}>Изменить</button>
                  <button className="button secondary small" disabled={busy} onClick={() => setDeleting(server.id)}>Удалить</button>
                </div>
                {deleting === server.id && (
                  <div className="launcher-admin-confirm">
                    <p>Удалить «{server.name}» из каталога?</p>
                    <div className="launcher-admin-actions">
                      <button className="button primary small" disabled={busy} onClick={() => remove(server.id)}>Удалить сервер</button>
                      <button className="button secondary small" disabled={busy} onClick={() => setDeleting(null)}>Отмена</button>
                    </div>
                  </div>
                )}
              </li>
            ))}
          </ul>
          <form onSubmit={save}>
            <h3>{draft.id ? `Редактирование «${draft.name}»` : "Новый сервер"}</h3>
            <fieldset disabled={busy} className="launcher-admin-fields">
              {fields.map(([key, title, attributes]) => (
                <label key={key}>{title}
                  <input {...attributes} name={key} value={draft[key]} onChange={(event) => setDraft({
                    ...draft,
                    [key]: key === "javaMajor" ? (event.target.value === "" ? "" : Number(event.target.value)) : event.target.value,
                  })} />
                </label>
              ))}
              <p className="launcher-admin-wide">Если ссылка ведёт сразу на ветку GitHub, поле «Ветка» можно оставить пустым.</p>
              <label className="launcher-admin-wide">Описание
                <textarea name="description" rows={3} maxLength={300} value={draft.description}
                  onChange={(event) => setDraft({ ...draft, description: event.target.value })} />
              </label>
              <label className="launcher-admin-checkbox launcher-admin-wide">
                <input type="checkbox" checked={draft.enabled} onChange={(event) => setDraft({ ...draft, enabled: event.target.checked })} />
                Показывать в лаунчере
              </label>
              <div className="launcher-admin-actions launcher-admin-wide">
                <button className="button primary" type="submit">{draft.id ? "Сохранить" : "Добавить сервер"}</button>
                {draft.id && <button className="button secondary" type="button" onClick={() => edit(empty)}>Отмена</button>}
              </div>
            </fieldset>
          </form>
        </>
      )}
    </section>
  );
}
