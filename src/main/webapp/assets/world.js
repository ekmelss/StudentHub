/* StudentHub 3D campus (three.js). The server writes the page's data as JSON in <script id="world-data">:
   which stall stands in each of the 10 map places, the delivery points, live counts, and the camera for this page. */
(function(){
'use strict';
const $=s=>document.querySelector(s);
const el=$('#world-data');if(!el||!window.THREE)return;
let D;try{D=JSON.parse(el.textContent)}catch(e){return}
const host0=$('.stage');if(!host0)return;
let sd=11;const rnd=()=>(sd=sd*16807%2147483647)/2147483647;
const SLOTS=D.slots||[];const LIVE=D.live||{deliveries:0,drivers:0};
const GUEST=!!$('.login');
const T=THREE;
let R;try{R=new T.WebGLRenderer({antialias:true,alpha:true,powerPreference:'high-performance'})}catch(e){return}
R.setPixelRatio(Math.min(devicePixelRatio,1.75));R.shadowMap.enabled=true;R.shadowMap.type=T.PCFSoftShadowMap;R.outputEncoding=T.sRGBEncoding;
const cv=R.domElement,scene=new T.Scene(),cam=new T.PerspectiveCamera(30,1,.1,400);
const RMo=matchMedia('(prefers-reduced-motion: reduce)').matches;
const hemi=new T.HemisphereLight(0xfff4e0,0x335c3c,.85),sun=new T.DirectionalLight(0xfff0d0,1.15),amb=new T.AmbientLight(0xffffff,.15);
sun.position.set(-22,38,16);sun.castShadow=true;sun.shadow.mapSize.set(2048,2048);Object.assign(sun.shadow.camera,{left:-28,right:28,top:28,bottom:-28,near:1,far:100});sun.shadow.bias=-.0006;scene.add(hemi,sun,amb);
const M=(c,o={})=>new T.MeshStandardMaterial(Object.assign({color:c,flatShading:true,roughness:.85,metalness:0},o));
const W=new T.Group();scene.add(W);
const add=(g,m,x=0,y=0,z=0,p=W)=>{const o=new T.Mesh(g,m);o.position.set(x,y,z);o.castShadow=o.receiveShadow=true;p.add(o);return o};
const box=(w,h,d,m,x,y,z,p)=>add(new T.BoxGeometry(w,h,d),m,x,y+h/2,z,p);
const rr=(w,h,r)=>{const s=new T.Shape(),x=-w/2,y=-h/2;s.moveTo(x+r,y);s.lineTo(x+w-r,y);s.quadraticCurveTo(x+w,y,x+w,y+r);s.lineTo(x+w,y+h-r);s.quadraticCurveTo(x+w,y+h,x+w-r,y+h);s.lineTo(x+r,y+h);s.quadraticCurveTo(x,y+h,x,y+h-r);s.lineTo(x,y+r);s.quadraticCurveTo(x,y,x+r,y);return s};
const ext=(s,d,m,y)=>{const g=new T.ExtrudeGeometry(s,{depth:d,bevelEnabled:true,bevelThickness:.35,bevelSize:.35,bevelSegments:2,curveSegments:18});g.rotateX(-Math.PI/2);return add(g,m,0,y,0)};
const mats={lawn:M(0x5fae5a),soil:M(0x8a5a36),rock:M(0x5b4636),road:M(0x3a3f44,{roughness:.95}),line:M(0xfff3c4),plaza:M(0xe9dcc2),white:M(0xfbf8f1),cream:M(0xf1e6cf),leaf:M(0x1d5c3a),sam:M(0xd93a24),yolk:M(0xffbf2e),wood:M(0x9a6a43),trunk:M(0x7a5132),tree:M(0x3f8f45),tree2:M(0x2f7a3b),tree3:M(0x6cb35a),water:M(0x4fb6d8,{roughness:.2,metalness:.1,transparent:true,opacity:.9}),glass:M(0x2b3d48,{emissive:0xffc860,emissiveIntensity:0}),lamp:M(0xfff1c0,{emissive:0xffd27a,emissiveIntensity:0}),dark:M(0x24302a),cloud:M(0xffffff,{roughness:1})};
ext(rr(44,44,8),1,mats.lawn,-1.35);ext(rr(43,43,8),2.6,mats.soil,-4.3);
const rock=add(new T.ConeGeometry(21,15,9),mats.rock,0,-12.2,0);rock.rotation.x=Math.PI;rock.rotation.y=.3;
const rock2=add(new T.ConeGeometry(9,8,7),mats.rock,8,-20,-5);rock2.rotation.x=Math.PI;
const rg=new T.RingGeometry(13.6,15.6,96);rg.rotateX(-Math.PI/2);add(rg,mats.road,0,.03,0);
for(let i=0;i<48;i++){const a=i/48*Math.PI*2;const d=box(.08,.02,.55,mats.line,Math.cos(a)*14.6,.04,Math.sin(a)*14.6);d.rotation.y=-a;d.castShadow=false}
const lamps=[];for(let i=0;i<16;i++){const a=i/16*Math.PI*2+.1;const x=Math.cos(a)*16.3,z=Math.sin(a)*16.3;box(.12,1.6,.12,mats.dark,x,0,z);lamps.push(add(new T.SphereGeometry(.22,8,6),mats.lamp,x,1.7,z))}
const lampLights=[0,4,8,12].map(i=>{const l=new T.PointLight(0xffc870,0,9,2);l.position.copy(lamps[i].position);l.position.y+=.3;scene.add(l);return l});
box(13,.06,7.5,mats.plaza,-6.2,0,-4.2);box(1.4,.05,9,mats.plaza,-1,0,1.5).rotation.y=.2;box(16,.05,1.2,mats.plaza,1,0,-.8);
const stalls=[];const SX=i=>-10.3+i*1.66,SZ=-6.6;
const VP=[...Array(10)].map((_,i)=>i<6?{x:SX(i),z:SZ,f:1,wp:[[SX(i),-5.2]]}:{x:2.6+(i-6)*3.1,z:18.7,f:-1,wp:[[2.6+(i-6)*3.1,16.9],[12.2,1.2]]});
box(12.8,.05,1.6,mats.plaza,7.25,0,16.9);
const DEF=[[0x2c7a4f,0xffbf2e],[0xd93a24,0xfff1d6],[0xffbf2e,0x1d5c3a],[0x1f6fb2,0xfff1d6],[0x8a4b2a,0xffbf2e],[0xe85c9a,0xfff1d6],[0xd93a24,0x2c7a4f],[0x8a4b2a,0xffbf2e],[0x1f6fb2,0xfbf8f1],[0x24302a,0xffbf2e]];
const slotMats=DEF.map(c=>[M(c[0]),M(c[1])]);
const shop=i=>{const p=VP[i];const [c0,c1]=slotMats[i];const g=new T.Group();g.position.set(p.x,0,p.z);W.add(g);g.userData.vi=i;
  box(2.7,3.4,2.4,mats.cream,0,0,0,g);box(2.9,.22,2.6,c0,0,3.4,0,g);box(2.4,1.3,.06,mats.glass,0,.2,-1.21,g);box(2.2,.32,.05,mats.glass,0,2.92,-1.22,g);
  for(let k=0;k<5;k++)box(.55,.06,.95,k%2?c1:c0,-1.1+k*.55,1.8,-1.62,g).rotation.x=-.25;
  box(2.2,.42,.08,c1,0,2.3,-1.25,g);box(.06,1.75,.06,mats.wood,-1.3,0,-2.05,g);box(.06,1.75,.06,mats.wood,1.3,0,-2.05,g);
  [-.6,.6].forEach(x=>{add(new T.CylinderGeometry(.3,.3,.05,10),mats.white,x,.62,-2.75,g);add(new T.CylinderGeometry(.04,.04,.6,6),mats.dark,x,.3,-2.75,g)});stalls.push(g)};
for(let i=0;i<10;i++){if(i>=6){shop(i);continue}const [c0,c1]=slotMats[i];const g=new T.Group();g.position.set(SX(i),0,SZ);W.add(g);g.userData.vi=i;
  box(1.45,.9,1.05,mats.white,0,0,0,g);box(1.45,.08,1.15,c0,0,.9,0,g);box(1.45,1.7,.12,mats.cream,0,0,-.5,g);
  for(let k=0;k<4;k++)box(.36,.07,1.3,k%2?c1:c0,-.54+k*.36,1.75,.08,g).rotation.x=.28;
  box(1.1,.32,.06,c0,0,2.05,-.42,g);box(.06,1.8,.06,mats.wood,-.68,0,.55,g);box(.06,1.8,.06,mats.wood,.68,0,.55,g);
  stalls.push(g)}
[-9.2,-7,-4.8,-2.8].forEach((x,i)=>{add(new T.CylinderGeometry(.45,.45,.06,12),mats.white,x,.7,-3.4);add(new T.CylinderGeometry(.06,.06,.7,6),mats.dark,x,.35,-3.4);add(new T.CylinderGeometry(.04,.04,1.6,6),mats.dark,x,.8,-3.4);add(new T.ConeGeometry(1,.45,8),i%2?mats.yolk:mats.sam,x,1.75,-3.4)});
const windows=(w,h,d,x,z,rows,y0=.6)=>{for(let r=0;r<rows;r++)box(w*.86,.32,.05,mats.glass,x,y0+r*1.05,z+d/2+.01)};
box(6,5,3.6,mats.white,4.5,0,-7.4);box(6.3,.25,3.9,mats.leaf,4.5,5,-7.4);windows(6,5,3.6,4.5,-7.4,4);box(1.2,1.4,.2,mats.sam,4.5,0,-5.55);
box(3.4,7.2,4.2,mats.cream,9.6,0,-2.2);box(3.6,.25,4.4,mats.sam,9.6,7.2,-2.2);for(let r=0;r<6;r++)box(.05,.34,3.4,mats.glass,7.88,.7+r*1.05,-2.2);
add(new T.CylinderGeometry(2.4,2.5,2.6,14),mats.white,6,1.3,4.2);add(new T.SphereGeometry(2.2,14,8,0,Math.PI*2,0,Math.PI/2),mats.yolk,6,2.6,4.2);add(new T.CylinderGeometry(2.55,2.55,.2,14),mats.leaf,6,2.6,4.2);
box(6.4,3,3.2,mats.cream,.5,0,7.6);box(7,.35,3.8,mats.leaf,.5,3,7.6);for(let k=0;k<6;k++)add(new T.CylinderGeometry(.14,.14,2.6,8),mats.white,-2.2+k*1.08,1.3,5.85);box(6.8,.2,.8,mats.white,.5,0,5.75);
const hostel=(x,z,h,c)=>{box(2.4,h,3,mats.white,x,0,z);box(2.6,.22,3.2,c,x,h,z);for(let r=0;r<Math.floor(h/1.05);r++){box(.05,.3,2.4,mats.glass,x+1.21,.6+r*1.05,z);box(.3,.08,2.6,c,x+1.4,.45+r*1.05,z)}};
hostel(-9.6,1.4,6.2,mats.sam);hostel(-6.6,7.6,5.2,mats.yolk);
const lake=add(new T.CylinderGeometry(1.7,1.7,.08,24),mats.water,-2.4,.05,11.3);lake.receiveShadow=true;lake.castShadow=false;
const trees=[];const tree=(x,z,s)=>{const g=new T.Group();g.position.set(x,0,z);g.scale.setScalar(s);W.add(g);add(new T.CylinderGeometry(.12,.16,.8,6),mats.trunk,0,.4,0,g);const k=rnd();if(k<.5){add(new T.ConeGeometry(.75,1.5,7),k<.25?mats.tree:mats.tree2,0,1.5,0,g);add(new T.ConeGeometry(.55,1.1,7),k<.25?mats.tree:mats.tree2,0,2.2,0,g)}else add(new T.IcosahedronGeometry(.8,0),k<.75?mats.tree3:mats.tree,0,1.5,0,g);g.userData.ph=rnd()*6;trees.push(g)};
let n=0;while(n<78){const a=rnd()*Math.PI*2,r=16.9+rnd()*4.2,x=Math.cos(a)*r,z=Math.sin(a)*r;if(Math.abs(x)<20.4&&Math.abs(z)<20.4&&!(x>0&&x<15&&z>15.5)){tree(x,z,.8+rnd()*.6);n++}}
[[10.3,4.6],[9.2,7.4],[-11.6,-2.2],[2.6,-3.2],[3.6,10.8],[11.4,1.6],[-1.6,-3.6],[1.6,3],[-4.5,4.4]].forEach(([x,z])=>tree(x,z,.75+rnd()*.3));
const scooter=(c,big)=>{const g=new T.Group();W.add(g);box(.42,.26,.8,M(c),0,.2,0,g);box(.34,.36,.34,M(0xfbf8f1),0,.46,-.2,g);add(new T.CylinderGeometry(.13,.15,.42,8),M(0x1d5c3a),0,.78,.02,g);add(new T.SphereGeometry(.15,10,8),mats.yolk,0,1.08,.02,g);const pin=new T.Group();pin.position.y=big?2.3:1.75;g.add(pin);add(new T.SphereGeometry(big?.34:.2,12,10),big?mats.sam:M(c,{emissive:c,emissiveIntensity:.25}),0,.18,0,pin);const cn=add(new T.ConeGeometry(big?.24:.14,big?.42:.26,10),big?mats.sam:M(c),0,-.12,0,pin);cn.rotation.x=Math.PI;g.userData.pin=pin;return g};
const HUB=[-1,-1];const DEST=(D.locs||[[0,0]]);
const runners=[0,2,4,7].map((s,k)=>({g:scooter(0xd93a24),s,d:[0,2,3,1][k]%DEST.length,t:k*.33,sp:.045+k*.012}));
const tracker=scooter(0xd93a24,true);tracker.visible=false;
const car=(c)=>{const g=new T.Group();W.add(g);box(.75,.36,1.45,M(c),0,.14,0,g);box(.62,.32,.78,M(0xe8eef0),0,.5,-.08,g);box(.64,.2,.8,mats.glass,0,.52,-.08,g);[[-.36,.45],[.36,.45],[-.36,-.45],[.36,-.45]].forEach(([x,z])=>{const w=add(new T.CylinderGeometry(.14,.14,.12,10),mats.dark,x,.14,z,g);w.rotation.z=Math.PI/2});return g};
const cars=[[0xfbf8f1,15.1,.05,0],[0xffbf2e,15.1,.05,2.2],[0x2c7a4f,14.1,-.06,1],[0xd93a24,14.1,-.06,4],[0x1f6fb2,15.1,.05,4.4]].map(([c,r,sp,a])=>({g:car(c),r,sp,a}));
const SN=72,sp=new Float32Array(SN*3),sv=[];for(let i=0;i<SN;i++){sv.push({s:i%6,o:rnd()});sp[i*3]=SX(i%6)}
const sg=new T.BufferGeometry();sg.setAttribute('position',new T.BufferAttribute(sp,3));const steam=new T.Points(sg,new T.PointsMaterial({color:0xffffff,size:.28,transparent:true,opacity:.55,depthWrite:false}));W.add(steam);
const clouds=[];for(let i=0;i<6;i++){const g=new T.Group();for(let k=0;k<4;k++){const m=add(new T.IcosahedronGeometry(1+rnd()*.9,1),mats.cloud,k*1.3-2,rnd()*.6,rnd()*1.2-.6,g);m.castShadow=true;m.receiveShadow=false;m.scale.y=.6}g.position.set(-30+i*11,11+rnd()*4,-14+rnd()*28);W.add(g);clouds.push(g)}
const jpins=VP.map((p)=>{const g=new T.Group();g.position.set(p.x,3,p.z);g.scale.setScalar(1.7);g.visible=false;W.add(g);add(new T.SphereGeometry(.3,12,10),M(0xffbf2e,{emissive:0xffbf2e,emissiveIntensity:.4}),0,.2,0,g);const c=add(new T.ConeGeometry(.22,.42,10),mats.yolk,0,-.18,0,g);c.rotation.x=Math.PI;return g});
/* live data: vendor colours, steam over open stalls, one scooter per delivery */
SLOTS.forEach((v,i)=>{if(!v)return;const [a,b]=slotMats[i];try{a.color.set(v.col[0]);b.color.set(v.col[1])}catch(e){}});
const steamOn=SLOTS.slice(0,6).map((v,i)=>v&&v.open?i:-1).filter(i=>i>=0);steam.visible=steamOn.length>0;
runners.forEach((r,k)=>r.g.visible=k<Math.min(4,LIVE.deliveries||0));
(D.pins||[]).forEach(i=>{if(jpins[i])jpins[i].visible=true});
const PR={wide:{p:[48,40,52],l:[0,-2,0]},food:{p:[-2.5,7.5,9],l:[-6.2,.6,-5.4]},runner:{p:[16,22,24],l:[-2,0,0]},drive:{p:[26,10,-17],l:[3,0,3]},admin:{p:[2,40,30],l:[0,-1,1]},shops:{p:[13,9,7],l:[6.5,.8,18]}};
let mode=D.cam||'wide',arg=D.arg;if(mode==='stall'&&!(arg>=0))mode='food';arg=arg>=0?arg:0;
const trk=D.track||null;
const cp=new T.Vector3(48,40,52),cl=new T.Vector3(0,0,0),tp=cp.clone(),tl=cl.clone();
if(mode==='wide'&&GUEST)cp.set(90,75,95);
let host=host0,mx=0,my=0,dark=false;
const setTheme=()=>{const a=document.documentElement.dataset.theme;dark=a?a==='dark':matchMedia('(prefers-color-scheme: dark)').matches;
  hemi.intensity=dark?.32:.85;hemi.color.set(dark?0x8ea6ff:0xfff4e0);sun.intensity=dark?.38:1.15;sun.color.set(dark?0xa9bbff:0xfff0d0);amb.intensity=dark?.08:.15;
  mats.glass.emissiveIntensity=dark?.9:0;mats.lamp.emissiveIntensity=dark?1.4:0;lampLights.forEach(l=>l.intensity=dark?1.2:0);mats.water.color.set(dark?0x1d4f73:0x4fb6d8);mats.cloud.color.set(dark?0x56607a:0xffffff)};
setTheme();matchMedia('(prefers-color-scheme: dark)').addEventListener('change',setTheme);
const fit=()=>{const w=host.clientWidth,h=host.clientHeight;if(!w||!h)return;R.setSize(w,h,false);cam.aspect=w/h;cam.fov=w/h<1?42:30;cam.updateProjectionMatrix()};
new ResizeObserver(fit).observe(host);host.prepend(cv);fit();
const lerp2=(a,b,t)=>[a[0]+(b[0]-a[0])*t,a[1]+(b[1]-a[1])*t];
const pathPts=(s,to)=>[...(VP[s]||VP[0]).wp,HUB,to];
const along=(pts,t)=>{let L=0;const seg=[];for(let i=1;i<pts.length;i++){const l=Math.hypot(pts[i][0]-pts[i-1][0],pts[i][1]-pts[i-1][1]);seg.push(l);L+=l}let x=Math.max(0,Math.min(1,t))*L;for(let i=0;i<seg.length;i++){if(x<=seg[i]||i===seg.length-1){const a=pts[i],b=pts[i+1];return{p:lerp2(a,b,seg[i]?Math.min(1,x/seg[i]):0),dir:[b[0]-a[0],b[1]-a[1]]}}x-=seg[i]}};
const place=(g,s,d,t)=>{const r=along(pathPts(s,DEST[d]||DEST[0]),t);g.position.x=r.p[0];g.position.z=r.p[1];g.rotation.y=Math.atan2(r.dir[0],r.dir[1])};
const ray=new T.Raycaster(),ptr=new T.Vector2(),tip=$('#tip');let hov=-1;
cv.addEventListener('pointermove',e=>{const b=cv.getBoundingClientRect();mx=(e.clientX-b.left)/b.width*2-1;my=(e.clientY-b.top)/b.height*2-1;ptr.set(mx,-my);ray.setFromCamera(ptr,cam);const hit=ray.intersectObjects(stalls,true)[0];let o=hit&&hit.object;while(o&&o.userData.vi===undefined)o=o.parent;hov=o?o.userData.vi:-1;
  const v=hov>=0?SLOTS[hov]:null;if(v&&tip){tip.textContent=v.name+(v.open?' · open':' · closed');tip.style.left=e.clientX+14+'px';tip.style.top=e.clientY+14+'px';tip.classList.add('on');cv.style.cursor=D.student&&v.open?'pointer':'default'}else{if(tip)tip.classList.remove('on');cv.style.cursor='default'}});
cv.addEventListener('pointerleave',()=>{if(tip)tip.classList.remove('on');mx=my=0;hov=-1});
cv.addEventListener('click',()=>{const v=hov>=0?SLOTS[hov]:null;if(!v||!D.student)return;if(v.open)location.href=D.ctx+'/stall?id='+v.id;else if(window.SH)SH.toast(v.name+' is closed right now.')});
let last=performance.now(),tt=0;const t0=Date.now();
function frame(now2){requestAnimationFrame(frame);if(document.hidden)return;const dt=Math.min(.05,(now2-last)/1000);last=now2;const k=RMo?0:1;tt+=dt*k;
  W.position.y=Math.sin(tt*.6)*.22;
  runners.forEach(r=>{if(!r.g.visible)return;r.t+=dt*r.sp*k;const ph=r.t%2;const t=ph<1?ph:2-ph;place(r.g,r.s,r.d,t);if(ph>=1)r.g.rotation.y+=Math.PI;r.g.userData.pin.position.y=1.75+Math.sin(tt*3+r.s)*.12;r.g.userData.pin.rotation.y=tt*2;if(ph<.01){r.d=Math.floor(rnd()*Math.min(6,DEST.length))}});
  cars.forEach(c=>{c.a+=dt*c.sp*k*18/c.r*2.2;c.g.position.set(Math.cos(c.a)*c.r,0,Math.sin(c.a)*c.r);c.g.rotation.y=-c.a+(c.sp>0?Math.PI:0)});
  if(steam.visible){const pa=steam.geometry.attributes.position;sv.forEach((s,i)=>{const st=steamOn[i%steamOn.length];const y=((tt*.5+s.o)%1);pa.array[i*3]=SX(st)+Math.sin(tt*2+s.o*9)*.15*y+(s.o-.5)*.4;pa.array[i*3+1]=1.95+y*2.2;pa.array[i*3+2]=SZ+.1+(s.o-.5)*.3});pa.needsUpdate=true}
  const cv2=!['track','stall','runner'].includes(mode);clouds.forEach(c=>{c.visible=cv2;c.position.x+=dt*.6*k;if(c.position.x>34)c.position.x=-34});
  trees.forEach(t=>{t.rotation.z=Math.sin(tt*1.3+t.userData.ph)*.035});
  jpins.forEach((p,i)=>{p.position.y=3.8+Math.sin(tt*2.4+i)*.25;p.rotation.y=tt*1.5});
  if(trk&&trk.show){tracker.visible=true;
    /* the runner moves on while the page is open: the server's progress, plus the time since the page loaded */
    let target=trk.p;if(trk.p>0)target=Math.min(.95,trk.p+(Date.now()-t0)/(trk.tapah?9e5:36e4));
    const cur=tracker.userData.p??target;tracker.userData.p=cur+(target-cur)*Math.min(1,dt*2);const r=along(pathPts(trk.stall,trk.to),tracker.userData.p);tracker.position.x=r.p[0];tracker.position.z=r.p[1];tracker.rotation.y=Math.atan2(r.dir[0],r.dir[1]);tracker.userData.pin.position.y=2.3+Math.sin(tt*3)*.15}else tracker.visible=false;
  let P,L;if(mode==='stall'){const q=VP[arg]||VP[0];P=q.f>0?[q.x+4.2,5.6,q.z+7.4]:[q.x+3.6,6,q.z-7.6];L=[q.x,1,q.z]}else if(mode==='track'){if(trk&&trk.show){const x=tracker.position.x,z=tracker.position.z;P=[x+9,21,z+15];L=[x,0,z]}else{const q=VP[trk?trk.stall:arg]||VP[0];P=[q.x+4,6,q.z+7*q.f];L=[q.x,1,q.z]}}else{const pr=PR[mode]||PR.wide;P=pr.p;L=pr.l;if(mode==='wide'&&GUEST&&host.clientWidth>900){P=[P[0]-9,P[1],P[2]+9];L=[L[0]-9,L[1],L[2]+9]}}
  const orb=RMo?0:Math.sin(tt*.07)*.22+mx*.12,cs=Math.cos(orb),sn=Math.sin(orb);const dx=P[0]-L[0],dz=P[2]-L[2];
  tp.set(L[0]+dx*cs-dz*sn,P[1]-my*1.2,L[2]+dx*sn+dz*cs);tl.set(L[0],L[1],L[2]);const f=RMo?1:1-Math.exp(-dt*2.2);cp.lerp(tp,f);cl.lerp(tl,f);cam.position.copy(cp);cam.lookAt(cl);
  R.render(scene,cam)}
requestAnimationFrame(frame);
})();
