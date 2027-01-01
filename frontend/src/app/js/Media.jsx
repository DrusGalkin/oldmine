import { useEffect, useRef, useState } from "react";
import "../css/media.css";

const endpoint = "auth/media";
const locations = [
  ["site-bg", "Фон сайта", "valley"],
  ["site-cover", "Обложка лаунчера на сайте", "cottage"],
  ["site-banner", "Баннер «О сервере»", "valley"],
  ["launcher-bg", "Фон приложения", "valley"],
  ["launcher-cover", "Обложка в приложении", "cottage"],
];
const fileURL = id => `/api/${endpoint}/files/${id}`;
const limits = "PNG или JPEG до 3 МБ и 12 Мп. Длинная сторона до 6000 пикселей.";

function Upload({api, path, label, action, saved}) {
  const input = useRef(null);
  const [file,setFile] = useState(null);
  const [preview,setPreview] = useState("");
  const [busy,setBusy] = useState(false);
  const [error,setError] = useState("");
  useEffect(()=>{
    if(!file) return;
    const url = URL.createObjectURL(file);
    setPreview(url);
    return ()=> URL.revokeObjectURL(url);
  },[file]);
  function choose(e) {
    const next = e.target.files[0];
    e.target.value = "";
    if (!next) return;
    setError("");
    if(!["image/png","image/jpeg"].includes(next.type)||next.size>3*1024*1024) {
      setError(limits);
      return;
    }
    setFile(next);
  }
  async function send(){
    setBusy(true);
    setError("");
    try {
      const result = await api(endpoint+path,{method:"POST",body:file,headers:{"Content-Type":file.type}});
      setFile(null);
      saved(result.id);
    } catch(e){setError(e.message)}
    finally {setBusy(false)}
  }
  return <div className="media-upload">
    <input hidden ref={input} type="file" accept="image/png,image/jpeg" onChange={choose}/>
    {!file ? <button className="button primary small" onClick={()=>input.current.click()}>{label}</button> :
      <>
        <img className="upload-preview" src={preview || undefined} alt="Предпросмотр"/>
        <div className="media-buttons">
          <button disabled={busy} className="button primary small" onClick={send}>{busy?"Загрузка…":action}</button>
          <button disabled={busy} className="button secondary small" onClick={()=>{setFile(null);setError("")}}>Отмена</button>
        </div>
      </>}
    {error && <p role="alert" className="error">{error}</p>}
  </div>
}

export function useArtwork(api){
  const [art,setArt]=useState({});
  const [failed,setFailed]=useState(false);
  useEffect(()=>{
    let active=true;
    async function load(){
      try {
        const data=await api(endpoint+"/art");
        if(active){setArt(data);setFailed(false)}
      }catch{if(active)setFailed(true)}
    }
    load();
    const timer=setInterval(load,60000);
    return ()=>{active=false;clearInterval(timer)}
  },[api]);
  useEffect(()=>{
    const style=document.body.style;
    for(const slot of ["site-bg","site-banner"]){
      if(art[slot]) style.setProperty("--"+slot,`url("${fileURL(art[slot])}")`);
      else style.removeProperty("--"+slot);
    }
    return ()=>{style.removeProperty("--site-bg");style.removeProperty("--site-banner")}
  },[art]);
  return {art,failed,cover:art["site-cover"]?fileURL(art["site-cover"]):"/cottage.png",
    update:(slot,id)=>setArt(old=>({...old,[slot]:id}))}
}

export function MediaAdmin({api,artwork,notify}){
  const {art,update,failed}=artwork;
  async function reset(slot){
    if(!window.confirm("Вернуть исходное изображение? Загруженное фото будет удалено."))return;
    try{await api(endpoint+"/admin/art/"+slot,{method:"DELETE"});update(slot,null);notify("Исходное изображение восстановлено")}
    catch(e){notify(e.message)}
  }
  return <section>
    <h2>Оформление</h2>
    <p className="media-hint">{limits} Изображения обрезаются по центру. Лаунчер проверяет обновления каждую минуту.</p>
    {failed && <p role="alert">Не удалось загрузить текущие настройки.</p>}
    <div className="art-grid">
    {locations.map(([slot,title,original])=><article key={slot}>
      <h3>{title}</h3>
      <img className={slot} src={art[slot]?fileURL(art[slot]):"/"+original+".png"} alt={title}/>
      <Upload api={api} path={"/admin/art/"+slot} label="Выбрать фото" action="Сохранить" saved={id=>{update(slot,id);notify("Фото обновлено")}}/>
      {art[slot] && <button className="media-delete" onClick={()=>reset(slot)}>Вернуть исходное</button>}
    </article>)}
    </div>
    <p className="media-hint">Управлять публикациями игроков можно прямо в галерее на главной странице.</p>
  </section>
}

export function Gallery({api,user,login,notify}){
  const [shots,setShots]=useState([]);
  const [more,setMore]=useState(false);
  const [busy,setBusy]=useState(true);
  const [error,setError]=useState("");
  const [current,setCurrent]=useState(null);
  const dialog=useRef(null);
  const generation=useRef(0);
  async function load(before){
    const token=++generation.current;
    setBusy(true);setError("");
    try{
      const data=await api(endpoint+"/shots"+(before?"/"+before:""));
      if(token!==generation.current)return;
      setShots(old=>before?[...old,...data.items]:data.items);
      setMore(data.more);
    }catch(e){if(token===generation.current)setError(e.message)}
    finally{if(token===generation.current)setBusy(false)}
  }
  useEffect(()=>{load();return ()=>{generation.current++}},[api]);
  async function remove(shot){
    if(!window.confirm("Удалить скриншот из галереи?"))return;
    try{
      await api(endpoint+(user.admin?"/admin":"")+"/shots/"+shot.id,{method:"DELETE"});
      setShots(old=>old.filter(s=>s.id!==shot.id));
      notify("Скриншот удалён");
    }catch(e){notify(e.message)}
  }
  return <section id="gallery" className="container section">
    <div className="section-head">
      <h2>Галерея игроков</h2>
      {user ? <Upload api={api} path="/shots" label="Добавить скриншот" action="Опубликовать" saved={()=>{notify("Скриншот опубликован");load()}}/> :
      <button className="button primary small" onClick={login}>Войти и добавить скриншот</button>}
    </div>
    {user && <p className="media-hint">Скриншот и твой ник увидят все посетители. {limits}</p>}
    {error ? <p role="alert">{error} <button className="button secondary small" onClick={()=>load()}>Повторить</button></p> :
      !shots.length && !busy && <p className="gallery-empty">Здесь пока нет скриншотов. Покажи свой первый дом или любимое место на сервере!</p>}
    <div className="shots">
      {shots.map(s=><article key={s.id}>
        <button className="shot-open" onClick={()=>{setCurrent(s);dialog.current.showModal()}}>
          <img loading="lazy" src={`/api/${endpoint}/thumbs/${s.id}`} alt={"Скриншот игрока "+s.name}/>
        </button>
        <div><strong>{s.name}</strong>
          {(user?.admin || user?.id===s.author) && <button disabled={busy} className="media-delete" onClick={()=>remove(s)}>Удалить</button>}
        </div>
      </article>)}
    </div>
    {busy ? <p role="status">Загрузка…</p> : more && <button className="button secondary small" onClick={()=>load(shots.at(-1)?.id)}>Показать ещё</button>}
    <dialog className="shot-view" ref={dialog} onClose={()=>setCurrent(null)} onClick={e=>{if(e.target===dialog.current)dialog.current.close()}}>
      {current && <><div><strong>{current.name}</strong><button className="button secondary small" onClick={()=>dialog.current.close()}>Закрыть</button></div>
      <img src={fileURL(current.id)} alt={"Скриншот игрока "+current.name}/></>}
    </dialog>
  </section>
}
