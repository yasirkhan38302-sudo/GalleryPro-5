const $ = id => document.getElementById(id);
const DB_NAME = "GalleryProMediaDB", STORE = "media";
let db, mediaItems = [], activeFilter = "all", activeAlbum = null, sortMode = "newest", selected = null, toastTimer;

function showToast(message){
  const el=$("toast"); el.textContent=message; el.classList.add("show");
  clearTimeout(toastTimer); toastTimer=setTimeout(()=>el.classList.remove("show"),2300);
}
function openDB(){
  return new Promise((resolve,reject)=>{
    const req=indexedDB.open(DB_NAME,1);
    req.onupgradeneeded=()=>{const d=req.result;if(!d.objectStoreNames.contains(STORE))d.createObjectStore(STORE,{keyPath:"id",autoIncrement:true});};
    req.onsuccess=()=>resolve(req.result); req.onerror=()=>reject(req.error);
  });
}
function storeRequest(mode, action, value){
  return new Promise((resolve,reject)=>{
    const tx=db.transaction(STORE,mode), store=tx.objectStore(STORE);
    let req=action==="getAll"?store.getAll():action==="put"?store.put(value):store.delete(value);
    req.onsuccess=()=>resolve(req.result);req.onerror=()=>reject(req.error);
  });
}
function bytes(n){if(!n)return "0 B";const u=["B","KB","MB","GB"];let i=0;while(n>=1024&&i<u.length-1){n/=1024;i++;}return `${n.toFixed(i?1:0)} ${u[i]}`;}
function dateLabel(value){const d=new Date(value);return d.toLocaleDateString(undefined,{month:"short",year:"numeric"});}
function dateGroup(value){const d=new Date(value);return d.toLocaleDateString(undefined,{month:"long",year:"numeric"});}
function safeText(s){return String(s||"").replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));}
async function loadItems(){
  const rows=await storeRequest("readonly","getAll");
  mediaItems=rows.map(x=>({...x,url:URL.createObjectURL(x.blob)}));
  renderAll();
}
async function addFiles(files){
  let added=0;
  for(const file of files){
    if(!file.type.startsWith("image/")&&!file.type.startsWith("video/"))continue;
    const row={name:file.name,type:file.type.startsWith("video/")?"video":"image",mime:file.type,size:file.size,addedAt:Date.now(),takenAt:file.lastModified||Date.now(),album:activeAlbum||"Camera Roll",favorite:false,blob:file};
    try{const id=await storeRequest("readwrite","put",row);row.id=id;row.url=URL.createObjectURL(file);mediaItems.push(row);added++;}
    catch(e){showToast("Storage is full or unavailable. Try fewer files.");break;}
  }
  $("mediaPicker").value="";renderAll();showToast(added?`${added} item(s) added to Gallery Pro`:"No supported media selected.");
}
function filteredItems(){
  const q=$("searchInput").value.trim().toLowerCase();
  let list=mediaItems.filter(x=>{
    const typeOk=activeFilter==="all"||(activeFilter==="favorite"?x.favorite:x.type===activeFilter);
    const albumOk=!activeAlbum||x.album===activeAlbum;
    const searchOk=!q||x.name.toLowerCase().includes(q)||x.album.toLowerCase().includes(q);
    return typeOk&&albumOk&&searchOk;
  });
  list.sort((a,b)=>sortMode==="oldest"?a.takenAt-b.takenAt:sortMode==="name"?a.name.localeCompare(b.name):sortMode==="largest"?b.size-a.size:b.takenAt-a.takenAt);
  return list;
}
function renderPhotos(){
  const list=filteredItems(), groups=new Map();
  list.forEach(item=>{const key=dateGroup(item.takenAt);if(!groups.has(key))groups.set(key,[]);groups.get(key).push(item);});
  $("photoGroups").innerHTML="";
  for(const [label,items] of groups){
    const section=document.createElement("section");
    const heading=document.createElement("div");heading.className="group-heading";heading.innerHTML=`${safeText(label)}<span>${items.length} items</span>`;
    const grid=document.createElement("div");grid.className="media-grid";
    items.forEach(item=>{
      const tile=document.createElement("button");tile.className="media-tile";tile.setAttribute("aria-label",item.name);
      const media=document.createElement(item.type==="video"?"video":"img");media.src=item.url;
      if(item.type==="video"){media.muted=true;media.preload="metadata";}
      tile.appendChild(media);
      if(item.type==="video"){const play=document.createElement("span");play.className="tile-play";play.textContent="▶";tile.appendChild(play);}
      if(item.favorite){const heart=document.createElement("span");heart.className="tile-heart";heart.textContent="♥";tile.appendChild(heart);}
      tile.addEventListener("click",()=>openViewer(item));grid.appendChild(tile);
    });
    section.append(heading,grid);$("photoGroups").appendChild(section);
  }
  $("photoSummary").textContent=`${list.length} ${list.length===1?"memory":"memories"}`;
  $("photosEmpty").style.display=list.length?"none":"block";
  $("photoGroups").style.display=list.length?"block":"none";
}
function albumNames(){return [...new Set(["Camera Roll",...mediaItems.map(x=>x.album).filter(Boolean)])];}
function renderAlbums(){
  const names=albumNames();$("albumGrid").innerHTML="";
  names.forEach(name=>{
    const items=mediaItems.filter(x=>x.album===name);
    const card=document.createElement("button");card.className="album-card";
    const cover=document.createElement("div");cover.className="album-cover";
    items.slice(0,4).forEach(item=>{const m=document.createElement(item.type==="video"?"video":"img");m.src=item.url;if(item.type==="video"){m.muted=true;m.preload="metadata";}cover.appendChild(m);});
    if(!items.length){const ph=document.createElement("div");ph.className="album-placeholder";ph.textContent="✦";cover.appendChild(ph);}
    const title=document.createElement("span");title.className="album-name";title.textContent=name;
    const count=document.createElement("span");count.className="album-count";count.textContent=`${items.length} ${items.length===1?"item":"items"}`;
    card.append(cover,title,count);card.addEventListener("click",()=>{activeAlbum=name;activeFilter="all";$("searchInput").value="";document.querySelectorAll(".chip").forEach(c=>c.classList.toggle("active",c.dataset.filter==="all"));switchScreen("photosScreen");renderPhotos();});
    $("albumGrid").appendChild(card);
  });
  $("albumsEmpty").style.display=mediaItems.length?"none":"block";
  $("albumGrid").style.display=mediaItems.length?"grid":"none";
}
function renderTools(){
  const fav=mediaItems.filter(x=>x.favorite).length,total=mediaItems.reduce((n,x)=>n+x.size,0);
  $("favoriteToolCount").textContent=`${fav} saved favourite${fav===1?"":"s"}`;
  $("recentToolCount").textContent=mediaItems.length?`${mediaItems.length} items in your collection`:"No media added yet";
  $("storageOverview").textContent=`${bytes(total)} used by ${mediaItems.length} selected item(s)`;
}
function renderAll(){renderPhotos();renderAlbums();renderTools();}
function switchScreen(id){
  document.querySelectorAll(".screen").forEach(s=>s.classList.toggle("active",s.id===id));
  document.querySelectorAll(".nav-item").forEach(b=>b.classList.toggle("active",b.dataset.screen===id));
}
function detail(label,value){return `<div class="detail-cell"><small>${label}</small><strong>${safeText(value)}</strong></div>`;}
async function analyze(item){
  let dimensions="Not available",duration="—";
  try{
    if(item.type==="image"){
      const img=new Image();img.src=item.url;await img.decode();dimensions=`${img.naturalWidth} × ${img.naturalHeight} px`;
    }else{
      const v=document.createElement("video");v.preload="metadata";v.src=item.url;
      await new Promise(resolve=>{v.onloadedmetadata=resolve;v.onerror=resolve;});
      if(v.videoWidth)dimensions=`${v.videoWidth} × ${v.videoHeight} px`;
      if(Number.isFinite(v.duration))duration=`${Math.floor(v.duration/60)}:${String(Math.floor(v.duration%60)).padStart(2,"0")}`;
    }
  }catch(e){}
  return {dimensions,duration};
}
async function openViewer(item){
  selected=item;$("viewer").classList.add("open");$("viewerTitle").textContent=item.name;$("viewerSub").textContent=item.album;
  $("viewerFav").textContent=item.favorite?"♥":"♡";$("mediaKind").textContent=item.type.toUpperCase();
  const area=$("viewerMedia");area.innerHTML="";
  const media=document.createElement(item.type==="video"?"video":"img");media.src=item.url;
  if(item.type==="video"){media.controls=true;media.autoplay=true;media.playsInline=true;}else{media.alt=item.name;}
  area.appendChild(media);$("mediaDetails").innerHTML=detail("FILE NAME",item.name)+detail("FILE SIZE",bytes(item.size))+detail("FORMAT",item.mime||"Unknown")+detail("ALBUM",item.album)+detail("DATE ADDED",new Date(item.addedAt).toLocaleString())+detail("DATE MODIFIED",new Date(item.takenAt).toLocaleDateString())+detail("DIMENSIONS","Analysing…");
  if(item.type==="video")$("mediaDetails").innerHTML+=detail("DURATION","Analysing…");
  const info=await analyze(item);
  if(selected&&selected.id===item.id){
    $("mediaDetails").lastElementChild.querySelector("strong").textContent=info.dimensions;
    if(item.type==="video")$("mediaDetails").lastElementChild.previousElementSibling.querySelector("strong").textContent=info.dimensions;
    if(item.type==="video")$("mediaDetails").lastElementChild.querySelector("strong").textContent=info.duration;
  }
}
async function removeSelected(){
  if(!selected)return;
  if(!confirm("Remove this selected copy from Gallery Pro? The original phone file will not be deleted."))return;
  await storeRequest("readwrite","delete",selected.id);URL.revokeObjectURL(selected.url);
  mediaItems=mediaItems.filter(x=>x.id!==selected.id);selected=null;$("viewer").classList.remove("open");renderAll();showToast("Removed from Gallery Pro.");
}
$("mediaPicker").addEventListener("change",e=>addFiles([...e.target.files]));
$("addPhotosBtn").onclick=$("emptyAddBtn").onclick=()=>$("mediaPicker").click();
$("newAlbumBtn").onclick=$("emptyAlbumBtn").onclick=()=>{
  const name=prompt("Name your new album:");
  if(!name||!name.trim())return;
  const clean=name.trim();
  if(albumNames().includes(clean)){showToast("That album already exists.");return;}
  activeAlbum=clean;showToast(`Album “${clean}” is ready. Add media to it.`);
  switchScreen("photosScreen");$("searchInput").value="";renderAll();
};
document.querySelectorAll(".nav-item").forEach(b=>b.onclick=()=>switchScreen(b.dataset.screen));
document.querySelectorAll(".chip").forEach(b=>b.onclick=()=>{activeFilter=b.dataset.filter;activeAlbum=null;document.querySelectorAll(".chip").forEach(x=>x.classList.toggle("active",x===b));renderPhotos();});
$("searchInput").addEventListener("input",renderPhotos);$("clearSearch").onclick=()=>{$("searchInput").value="";renderPhotos();};
$("sortBtn").onclick=()=>{const modes=["newest","oldest","name","largest"],labels=["Newest","Oldest","Name","Largest"];let i=modes.indexOf(sortMode);sortMode=modes[(i+1)%modes.length];$("sortBtn").textContent=`Sort: ${labels[(i+1)%modes.length]}⌄`;renderPhotos();};
$("themeBtn").onclick=()=>{document.body.classList.toggle("dark");localStorage.setItem("galleryTheme",document.body.classList.contains("dark")?"dark":"light");};
$("closeViewer").onclick=()=>{$("viewer").classList.remove("open");$("viewerMedia").innerHTML="";selected=null;};
$("viewerFav").onclick=async()=>{if(!selected)return;selected.favorite=!selected.favorite;await storeRequest("readwrite","put",{...selected,blob:selected.blob,url:undefined});$("viewerFav").textContent=selected.favorite?"♥":"♡";renderAll();showToast(selected.favorite?"Added to favourites":"Removed from favourites");};
$("deleteMediaBtn").onclick=removeSelected;
$("shareInfoBtn").onclick=()=>{if(!selected)return;const text=`${selected.name}\n${selected.mime}\n${bytes(selected.size)}\nAlbum: ${selected.album}`;if(navigator.clipboard?.writeText)navigator.clipboard.writeText(text).then(()=>showToast("Media details copied")).catch(()=>showToast(text));else showToast(text);};
$("toolSearchBtn").onclick=()=>{switchScreen("photosScreen");$("searchInput").focus();};
$("toolFavBtn").onclick=()=>{activeAlbum=null;activeFilter="favorite";document.querySelectorAll(".chip").forEach(c=>c.classList.toggle("active",c.dataset.filter==="favorite"));switchScreen("photosScreen");renderPhotos();};
$("toolRecentBtn").onclick=()=>{activeAlbum=null;activeFilter="all";sortMode="newest";$("sortBtn").textContent="Sort: Newest⌄";document.querySelectorAll(".chip").forEach(c=>c.classList.toggle("active",c.dataset.filter==="all"));switchScreen("photosScreen");renderPhotos();};
if(localStorage.getItem("galleryTheme")==="dark")document.body.classList.add("dark");
(async()=>{try{db=await openDB();await loadItems();}catch(e){showToast("Local media storage is not available in this preview. Try Chrome or Acode preview.");renderAll();}})();
