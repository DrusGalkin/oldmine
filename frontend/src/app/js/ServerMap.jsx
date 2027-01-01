import { useEffect, useRef, useState } from "react";

function WorldMap({ id }) {
  const [map, setMap] = useState(null);
  const [error, setError] = useState(false);
  const [center, setCenter] = useState(null);
  const [zoom, setZoom] = useState(2);
  const drag = useRef(null);

  useEffect(() => {
    const controller = new AbortController();
    let timer;
    let version;
    async function refresh() {
      try {
        const path = `/maps/${id}`;
        const response = await fetch(path + "/map.json", {
          signal: controller.signal,
          cache: "no-store",
        });
        if (!response.ok) throw Error();
        const data = await response.json();
        if (!data.version || !Array.isArray(data.spawn)) throw Error();
        if (version !== data.version) {
          const image = new Image();
          image.src =
            path + "/surface.png?v=" + encodeURIComponent(data.version);
          await image.decode();
          if (controller.signal.aborted) return;
          setMap({ ...data, src: image.src });
          version = data.version;
        }
        setError(false);
      } catch {
        if (!controller.signal.aborted) setError(true);
      } finally {
        if (!controller.signal.aborted) timer = setTimeout(refresh, 3000);
      }
    }
    refresh();
    return () => {
      controller.abort();
      clearTimeout(timer);
    };
  }, [id]);

  if (!map)
    return (
      <p>
        {error ? "Карта этого сервера пока недоступна." : "Загрузка карты…"}
      </p>
    );
  const [x, z] = center || map.spawn;
  const [sx, sz] = map.spawn;
  return (
    <>
      <div
        className="world-viewport"
        onPointerDown={(e) => {
          if (!e.isPrimary || e.button !== 0) return;
          e.currentTarget.setPointerCapture(e.pointerId);
          drag.current = [e.clientX, e.clientY, x, z];
        }}
        onLostPointerCapture={() => {
          drag.current = null;
        }}
        onPointerMove={(e) => {
          if (!drag.current || !e.currentTarget.hasPointerCapture(e.pointerId))
            return;
          const [px, py, startX, startZ] = drag.current;
          setCenter([
            Math.min(
              map.left + map.width - 1,
              Math.max(map.left, startX + (px - e.clientX) / zoom),
            ),
            Math.min(
              map.top + map.height - 1,
              Math.max(map.top, startZ + (py - e.clientY) / zoom),
            ),
          ]);
        }}
      >
        <img
          src={map.src}
          alt="Карта поверхности мира"
          draggable={false}
          style={{
            width: map.width * zoom,
            left: `calc(50% + ${(map.left - x) * zoom}px)`,
            top: `calc(50% + ${(map.top - z) * zoom}px)`,
          }}
        />
        <span
          className="world-spawn"
          style={{
            left: `calc(50% + ${(sx - x) * zoom}px)`,
            top: `calc(50% + ${(sz - z) * zoom}px)`,
          }}
        >
          Спавн
        </span>
      </div>
      <div className="world-tools">
        <button
          className="button secondary small"
          disabled={zoom <= 0.25}
          onClick={() => setZoom(zoom / 2)}
          aria-label="Уменьшить карту"
        >
          −
        </button>
        <button
          className="button secondary small"
          disabled={zoom >= 8}
          onClick={() => setZoom(zoom * 2)}
          aria-label="Увеличить карту"
        >
          +
        </button>
        <button
          className="button secondary small"
          onClick={() => {
            setCenter(null);
            setZoom(2);
          }}
        >
          К спавну
        </button>
        <code>
          X {Math.round(x)} · Z {Math.round(z)}
        </code>
        <span>
          {error
            ? "Не удалось обновить карту"
            : "Снимок от " + new Date(map.version).toLocaleString("ru-RU")}
        </span>
      </div>
    </>
  );
}

export default function ServerMap({ api }) {
  const [servers, setServers] = useState(null);
  const [selected, setSelected] = useState("");
  useEffect(() => {
    let active = true;
    api("auth/launcher/servers")
      .then((list) => {
        if (!Array.isArray(list)) throw Error();
        if (active) setServers(list);
      })
      .catch(() => {
        if (active) setServers([{ id: 1, name: "Oldmine" }]);
      });
    return () => {
      active = false;
    };
  }, [api]);
  const id = selected || servers?.[0]?.id;
  return (
    <section id="map" className="container section">
      <div className="section-head">
        <h2>Карта мира</h2>
        {!!servers?.length && (
          <select
            aria-label="Сервер"
            value={id}
            onChange={(e) => setSelected(e.target.value)}
          >
            {servers.map((server) => (
              <option key={server.id} value={server.id}>
                {server.name}
              </option>
            ))}
          </select>
        )}
      </div>
      {id ? (
        <WorldMap key={id} id={id} />
      ) : (
        <p>{servers ? "Нет доступных серверов" : "Загрузка серверов…"}</p>
      )}
    </section>
  );
}
