const $=id=>document.getElementById(id);
const esc=s=>String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
async function api(path,opts){const r=await fetch(path,opts);if(!r.ok)throw new Error((await r.json().catch(()=>({}))).error||r.status);return r.status===204?null:r.json();}
async function load(){
  const d=await api('/api/dashboard');
  $('unread').textContent=d.unreadAlerts?d.unreadAlerts+' sin leer':'';
  $('alerts').innerHTML=d.alerts.map(a=>`<li>${a.read?'':'● '}<strong>${esc(a.type)}</strong> · ${esc(a.watchTerm)} — ${esc(a.entryTitle)}
    <button class="secondary" onclick="markRead(${a.id})">Marcar leída</button></li>`).join('')||'<li>Sin alertas todavía.</li>';
  $('watches').innerHTML=d.watches.map(w=>`<li><strong>${esc(w.term)}</strong> ${w.active?'':'<span class="tag">pausada</span>'}
    <button class="secondary" onclick="toggleWatch(${w.id},${!w.active})">${w.active?'Pausar':'Activar'}</button>
    <button class="secondary" onclick="deleteWatch(${w.id})">Borrar</button></li>`).join('')||'<li>Sin vigilancias.</li>';
  renderEntries(d.latestEntries);
  $('runs').innerHTML=d.runs.map(r=>`<li>${esc(r.source)} · ${esc(r.summaryDate)} · ${esc(r.status)} — ${r.fetched} leídas, ${r.created} nuevas, ${r.updated} cambiadas, ${r.alertsCreated} alertas</li>`).join('');
}
function renderEntries(entries){
  $('entries').innerHTML=entries.map(e=>`<li><a href="#" onclick="showEntry(${e.id});return false">${esc(e.title)}</a>
   ${e.demo?'<span class="tag">demo ficticia</span>':''}<br><span class="muted">${esc(e.boeId)} · ${esc(e.department||'')} · v${e.currentVersion}</span></li>`).join('')||'<li>Sin disposiciones.</li>';
}
async function showEntry(id){
  const d=await api('/api/entries/'+id);
  $('detailCard').hidden=false;$('detailTitle').textContent=d.entry.title;
  $('detailMeta').textContent=`${d.entry.boeId} · ${d.entry.section||''} · ${d.entry.department||''} · versión ${d.entry.currentVersion}`;
  $('versions').innerHTML=d.versions.map(v=>`<h3>Versión ${v.version} <span class="muted">${esc(v.changeSummary||'')}</span></h3>
    ${v.diffFromPrevious.length?`<div class="diff">${v.diffFromPrevious.map(l=>`<div class="${l.type}">${l.type==='added'?'+':l.type==='removed'?'−':' '} ${esc(l.text)}</div>`).join('')}</div>`:`<div class="diff">${esc(v.snapshot)}</div>`}`).join('');
  $('detailCard').scrollIntoView({behavior:'smooth'});
}
async function markRead(id){await api(`/api/alerts/${id}/read`,{method:'PATCH'});load();}
async function toggleWatch(id,active){await api(`/api/watches/${id}/active?active=${active}`,{method:'PATCH'});load();}
async function deleteWatch(id){await api(`/api/watches/${id}`,{method:'DELETE'});load();}
$('watchForm').onsubmit=async e=>{e.preventDefault();try{await api('/api/watches',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({term:$('watchTerm').value})});$('watchTerm').value='';load();}catch(err){alert(err.message);}};
$('search').oninput=async e=>renderEntries(await api('/api/entries?q='+encodeURIComponent(e.target.value)));
$('seedBtn').onclick=async()=>{await api('/api/demo/seed',{method:'POST'});load();};
$('ingestBtn').onclick=async()=>{try{const r=await api('/api/ingestion/boe',{method:'POST'});alert(`Ingesta BOE: ${r.fetched} disposiciones, ${r.created} nuevas, ${r.updated} cambiadas, ${r.alertsCreated} alertas`);load();}catch(err){alert('No se pudo ingerir el BOE de hoy: '+err.message);}};
load();
