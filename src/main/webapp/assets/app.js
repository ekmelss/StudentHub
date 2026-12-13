/* StudentHub page script. Pages are made on the server (JSP); this file only adds behaviour:
   links on buttons, dialogs, toasts, live refresh, countdowns, the checkout total, file pickers, stars,
   and Add to Home Screen. */
(function(){
'use strict';
const $=(s,r=document)=>r.querySelector(s),$$=(s,r=document)=>[...r.querySelectorAll(s)];
const B=document.body,CTX=B.dataset.ctx||'';
const PHONE=matchMedia('(max-width:820px)');
const RM=n=>'RM '+(+n).toFixed(2);

/* ---------- toasts ---------- */
function toast(m,k){const box=$('#toasts');if(!box)return;if(PHONE.matches)box.innerHTML='';const t=document.createElement('div');t.className='toast '+(k||'');t.textContent=m;box.append(t);setTimeout(()=>t.remove(),PHONE.matches?2600:4200)}
$$('#toasts .toast').forEach((t,i,all)=>{if(PHONE.matches&&i<all.length-1)t.remove();else setTimeout(()=>t.remove(),(PHONE.matches?2600:4200)+i*400)});
window.SH={toast};

/* ---------- dialogs: the server writes each one hidden; it is moved into #mroot to open ---------- */
const root=$('#mroot');let cur=null;
function openD(name){const src=document.getElementById('dlg-'+name);if(!src||!root)return;closeD();
  const d=src.firstElementChild;if(!d)return;cur={src,d};root.innerHTML='<div class="scrim" data-close></div>';root.append(d);root.hidden=false;
  const f=d.querySelector('input:not([type=hidden]):not([type=radio]):not([type=checkbox]):not([type=file]):not([disabled]),textarea,select');if(f&&!PHONE.matches)f.focus()}
function closeD(){if(!cur)return;cur.src.append(cur.d);cur=null;root.hidden=true;root.innerHTML='';
  /* the address no longer opens the dialog (e.g. ?pay=12) once it is closed */
  const strip=(B.dataset.strip||'').split(',').filter(Boolean);if(strip.length){const u=new URL(location.href);let ch=false;strip.forEach(k=>{if(u.searchParams.has(k)){u.searchParams.delete(k);ch=true}});if(ch)history.replaceState(null,'',u)}}
window.SH.open=openD;window.SH.close=closeD;

/* ---------- clicks ---------- */
document.addEventListener('click',e=>{
  const c=e.target.closest('[data-close]');if(c){e.preventDefault();closeD();return}
  const o=e.target.closest('[data-open]');if(o){e.preventDefault();openD(o.dataset.open);return}
  const h=e.target.closest('[data-href]');if(h&&!h.disabled){e.preventDefault();location.href=CTX+h.dataset.href;return}
  const g=e.target.closest('[data-go]');if(g&&!g.disabled){e.preventDefault();location.href=g.dataset.go;return}
  const k=e.target.closest('[data-contact]');if(k){const fd=new FormData();fd.append('id',k.dataset.contact);fd.append('c',k.dataset.c);fd.append('csrf',B.dataset.csrf);try{navigator.sendBeacon(CTX+'/drivers',fd)}catch(x){}}
  const s=e.target.closest('.stars button[data-v]');if(s){e.preventDefault();const g=s.closest('.stars');const v=+s.dataset.v;$('input',g).value=v;$$('button',g).forEach(b=>b.classList.toggle('on',+b.dataset.v<=v))}
  const cf=e.target.closest('[data-confirm]');if(cf&&!confirm(cf.dataset.confirm)){e.preventDefault()}
});
document.addEventListener('keydown',e=>{if(e.key==='Escape'&&root&&!root.hidden)closeD()});
/* a button that is busy cannot be pressed twice */
document.addEventListener('submit',e=>{const f=e.target;const b=e.submitter;if(f.dataset.sent){e.preventDefault();return}
  if(b&&b.name){const h=document.createElement('input');h.type='hidden';h.name=b.name;h.value=b.value;f.append(h)}
  f.dataset.sent='1';$$('button[type=submit],button:not([type])',f).forEach(x=>{x.disabled=true;x.classList.add('busy')});
  setTimeout(()=>{delete f.dataset.sent;$$('button',f).forEach(x=>{x.disabled=false;x.classList.remove('busy')})},8000)});
/* selects and file inputs that send their form straight away */
document.addEventListener('change',e=>{const t=e.target;if(t.matches('[data-auto]')){t.form.requestSubmit?t.form.requestSubmit():t.form.submit()}});

/* ---------- open the dialog the server asked for ---------- */
if(B.dataset.dlg)openD(B.dataset.dlg);

/* ---------- food page: instant search ---------- */
const q=$('#q');if(q){const run=()=>{const v=q.value.trim().toLowerCase();let n=0;$$('#vlist .vc').forEach(c=>{const ok=!v||c.dataset.s.includes(v);c.hidden=!ok;if(ok)n++});const none=$('#vnone');if(none&&$$('#vlist .vc').length)none.hidden=n>0};q.addEventListener('input',run);run()}

/* ---------- accounts page: search as you type ---------- */
const aq=$('#aq');if(aq){let t;aq.addEventListener('input',()=>{clearTimeout(t);t=setTimeout(()=>aq.form.submit(),450)});if(aq.value){aq.focus();aq.setSelectionRange(aq.value.length,aq.value.length)}}

/* ---------- checkout: delivery or pickup, place, total ---------- */
const ck=$('#ckform');if(ck){const sub=+ck.dataset.sub,disc=+ck.dataset.disc,extra=+ck.dataset.extra;
  const draw=()=>{const mode=$('input[name=mode]:checked',ck).value;const sel=$('#cloc',ck);const opt=sel.options[sel.selectedIndex];
    $$('.ck-del',ck).forEach(x=>x.hidden=mode!=='delivery');$$('.ck-pick',ck).forEach(x=>x.hidden=mode==='delivery');
    const note=opt.dataset.note||'',need=opt.dataset.need==='1';const nl=$('#cnotel',ck);nl.hidden=mode!=='delivery'||!note;$('#cnotet',ck).textContent=need?'Address (required)':'Block, room or note for the runner';$('#cnote',ck).placeholder=note;
    const fee=mode==='delivery'?+opt.dataset.fee+extra:0;const d=Math.min(disc,sub);const tot=Math.max(.01,sub+fee-d);
    $('#ckfee',ck).textContent=RM(fee);$('#cktot',ck).textContent=RM(tot);$('#ckpay',ck).textContent='Pay '+RM(tot)};
  ck.addEventListener('change',draw);draw()}

/* ---------- document upload dialogs: each document needs a file ---------- */
$$('form[data-docs]').forEach(f=>{const btn=$('button[type=submit]',f);
  const draw=()=>{let all=true;$$('.doc[data-doc]',f).forEach(d=>{const i=$('input[type=file]',d);const x=i.files[0];const ok=x&&/(image\/(png|jpeg)|application\/pdf)/.test(x.type)&&x.size<=5e6;
    if(x&&!ok){i.value='';$('.err',f).textContent='Only JPG, PNG or PDF files up to 5 MB are allowed.'}
    d.classList.toggle('up',!!(ok));$('small',d).textContent=ok?x.name+' · Ready':'Not uploaded';$('label.btn',d).firstChild.textContent=ok?'Replace':'Choose file';$('label.btn',d).classList.toggle('g',!!ok);if(!ok)all=false});btn.disabled=!all};
  f.addEventListener('change',draw);draw()});

/* ---------- countdowns on new orders (5 minutes to answer) ---------- */
const cd=t=>{const s=Math.max(0,Math.ceil((+t+300e3-Date.now()-(+B.dataset.skew||0))/1e3));return Math.floor(s/60)+':'+String(s%60).padStart(2,'0')};
const tick=()=>$$('[data-cd]').forEach(s=>s.textContent=cd(s.dataset.cd));tick();setInterval(tick,1000);

/* ---------- live refresh: order, kitchen, job and admin pages reload by themselves,
   but never while a dialog is open or someone is typing ---------- */
const live=+B.dataset.live||0;
if(live){let last=Date.now();setInterval(()=>{if(document.hidden||Date.now()-last<live)return;
  const a=document.activeElement;const typing=a&&/INPUT|TEXTAREA|SELECT/.test(a.tagName)&&a.type!=='button';
  if((root&&!root.hidden)||typing)return;last=Date.now();
  fetch(location.href,{credentials:'same-origin',headers:{'X-Live':'1'}}).then(r=>r.ok&&!r.redirected?r.text():null).then(h=>{if(!h)return;
    const doc=new DOMParser().parseFromString(h,'text/html');const nm=$('.main .live',doc),om=$('.main .live');if(!nm||!om)return;
    if(nm.innerHTML!==om.innerHTML){const before=+(om.dataset.n||0),after=+(nm.dataset.n||0);om.replaceWith(nm);
      $$('.dlgsrc',doc).forEach(x=>{const o=document.getElementById(x.id);if(o)o.replaceWith(x);else B.append(x)});tick();
      if(nm.dataset.toast&&after>before)toast(nm.dataset.toast,'ok');
      const msg=nm.dataset.change;if(msg&&om.dataset.change!==msg)toast(msg,'')}}).catch(()=>{})},1000)}

/* ---------- Add to Home Screen ---------- */
const STANDALONE=matchMedia('(display-mode: standalone)').matches||navigator.standalone===true;
const IOS=/iphone|ipad|ipod/i.test(navigator.userAgent)||(navigator.platform==='MacIntel'&&navigator.maxTouchPoints>1);
let deferred=null;const can=()=>!STANDALONE&&(!!deferred||IOS);
const showA2=()=>{if(!can()||$('#a2hs')||!$('.shell'))return;const no=+localStorage.getItem('a2hs-no')||0;if(Date.now()-no<7*864e5)return;const t=$('#a2hs-t');if(!t)return;B.append(t.content.cloneNode(true))};
addEventListener('beforeinstallprompt',e=>{e.preventDefault();deferred=e;showA2();$$('.inst').forEach(x=>x.hidden=false)});
addEventListener('appinstalled',()=>{deferred=null;const a=$('#a2hs');if(a)a.remove();toast('StudentHub is on your home screen','ok')});
if(can())$$('.inst').forEach(x=>x.hidden=false);
setTimeout(showA2,2500);
document.addEventListener('click',async e=>{const i=e.target.closest('[data-install]');if(i){e.preventDefault();const a=$('#a2hs');if(a)a.remove();
    if(deferred){deferred.prompt();const r=await deferred.userChoice;deferred=null;if(r.outcome!=='accepted')localStorage.setItem('a2hs-no',Date.now());return}openD('a2hs')}
  if(e.target.closest('[data-a2no]')){localStorage.setItem('a2hs-no',Date.now());const a=$('#a2hs');if(a)a.remove()}});
})();
