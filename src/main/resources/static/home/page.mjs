import {bindDestinations} from './home.mjs';
const $=selector=>document.querySelector(selector);
const hero=$('.hero'), form=$('#search'), place=$('#place'), guests=$('#guests');
const start=$('#arrival'), end=$('#departure'), menu=$('#menu'), links=$('#links');
const modal=$('dialog'), results=$('#results');
let lang=localStorage.getItem('mupi-lang')==='en'?'en':'vi';
let loadFailed=false,signedIn=false,city='saigon',properties=[],request;
const t=(vi,en)=>lang==='vi'?vi:en;
function caption(){
  const north=city==='hanoi';
  hero.classList.toggle('north',north);
  $('#city').textContent=north?t('Hà Nội','Ha Noi City'):t('Hồ Chí Minh','Ho Chi Minh City');
  $('#line').textContent=north?t('Bình yên bên Hồ Gươm','Peace by Hoan Kiem Lake'):t('Rực rỡ giữa lòng thành phố','Bright city lights');
}

const compact=matchMedia('(max-width:1024px), (max-width:1366px) and (pointer:coarse)');
const scenes={saigon:$('#skyline'), hanoi:$('#lake')};
let unbind,selection=0;
async function selectScene(name){
  const token=++selection;
  const image=scenes[name];
  try{
    await image.decode();
  }catch{
    if(token!==selection || image.naturalWidth)return;
    // Keep the available room visible if the other resource failed.
    name=name==='saigon'?'hanoi':'saigon';
    hero.classList.add('single-scene');
    unbind?.();
  }
  if(token!==selection)return;
  city=name;
  caption();
}
function configureCities(){
  unbind?.();
  if(hero.classList.contains('single-scene'))return;
  if(compact.matches){
    selectScene('saigon');
    return;
  }
  unbind=bindDestinations(hero,selectScene);
  scenes.hanoi.decode().catch(()=>{});
}
compact.addEventListener('change',configureCities);
configureCities();
function translate(){
  document.documentElement.lang=lang;
  document.querySelectorAll('[data-en]').forEach(el=>{
    el.dataset.vi??=el.textContent;
    el.textContent=t(el.dataset.vi,el.dataset.en);
  });
  document.querySelectorAll('button[lang]').forEach(b=>b.setAttribute('aria-pressed',b.lang===lang));
  $('[data-city="hanoi"]').setAttribute('aria-label',t('Hà Nội','Ha Noi City'));
  $('[data-city="saigon"]').setAttribute('aria-label',t('Hồ Chí Minh','Ho Chi Minh City'));
  if(signedIn) $('.login span').textContent=t('Tài khoản','Account');
  const value=guests.value||'2';
  guests.replaceChildren(...Array.from({length:12},(_,i)=>new Option((i+1)+t(' khách',i?' guests':' guest'),i+1)));
  guests.value=value;
  updateCards();
  caption();
}
translate();
document.querySelectorAll('button[lang]').forEach(b=>b.onclick=()=>{
  lang=b.lang;localStorage.setItem('mupi-lang',lang);translate();translateDates();
});
function toggle(open){
  links.classList.toggle('open',open);
  menu.setAttribute('aria-expanded',open);
}
menu.onclick=()=>toggle(!links.classList.contains('open'));
document.addEventListener('keydown',e=>{
  if(e.key==='Escape'&&links.classList.contains('open')){toggle(false);menu.focus()}
});
document.addEventListener('click',e=>{if(!menu.contains(e.target))toggle(false)});

async function api(path,signal){
  const res=await fetch('/api/'+path,{signal});
  if(!res.ok)throw Error(res.status);
  return res.json();
}
api('auth/session').then(s=>{signedIn=s.signedIn;translate();translateDates()}).catch(()=>{});
function updateCards(){
  for(const card of document.querySelectorAll('[data-branch]')){
    const count=properties.filter(p=>p.branchSlug===card.dataset.branch).length;
    const button=card.querySelector('button');
    const name=card.querySelector('h3').textContent;
    if(loadFailed){
      button.disabled=false;
      button.querySelector('span').textContent=t('Thử lại','Retry');
      button.setAttribute('aria-label',button.textContent+' '+name);
      button.onclick=()=>location.reload();
      continue;
    }
    card.querySelector('.quantity span').textContent=!properties.length?'…':count?t(count+' cơ sở',count+(count===1?' location':' locations')):t('Chưa có cơ sở','No locations');
    button.disabled=!count;
    if(!count)button.querySelector('span').textContent=properties.length?t('Chưa mở đặt phòng','Not available'):t('Đang tải…','Loading…');
    else button.querySelector('span').textContent=t('Khám phá cơ sở','Explore locations');
    button.setAttribute('aria-label',button.textContent+' '+name);
    button.onclick=()=>show('places',name,card.dataset.branch);
  }
}
async function locations(){
  properties=await api('properties');loadFailed=false;
  updateCards();
  for(const p of properties)place.add(new Option(p.name,p.slug));
}
let loading=locations().catch(()=>{loadFailed=true;updateCards();place.options[0].textContent=t('Lỗi tải cơ sở','Load failed')});
const localNow=()=>new Date(Date.now()+7*3600000).toISOString().slice(0,16);
const isShort=()=>form.elements.mode.value==='short';
const hour=$('#hour'), finish=$('#finish');
for(let h=0;h<24;h++){
  const value=String(h).padStart(2,'0')+':00';
  hour.add(new Option(value,value));
}
function translateDates(){
  if(!isShort())return;
  $('#dayLabel').textContent=t('Ngày nhận','Date');

  const [day,time]=end.value.split('T');
  finish.value=time||'';
  $('#tomorrow').textContent=time && day!==start.value ? day.split('-').reverse().join('/') : '';
}
function update(){
  const now=localNow();
  start.min=now.slice(0,10);
  const today=start.value===start.min;
  for(const option of hour.options){
    option.disabled=!option.value || (today && option.value<=now.slice(11,16));
  }
  if(hour.selectedOptions[0]?.disabled)hour.value='';
  if(isShort()){
    // Vietnam wall time, independent of the browser's time zone.
    end.value=start.value && hour.value
      ? new Date(Date.parse(start.value+'T'+hour.value+'Z')+180*60000).toISOString().slice(0,16)
      : '';
  }else{
    end.min=start.value ? new Date(Date.parse(start.value+'T00:00Z')+86400000).toISOString().slice(0,10) : start.min;
    if(!start.value)end.value='';
    else if(end.value<end.min)end.value=end.min;
  }
  translateDates();
}
function setMode(){
  const short=isShort();
  end.value='';
  end.type=short?'datetime-local':'date';
  end.disabled=end.hidden=short;
  end.parentElement.hidden=short;
  hour.disabled=!short;
  form.classList.toggle('short',short);
  form.querySelectorAll('.time-slot').forEach(label=>label.hidden=!short);
  translate();
  update();
}
form.elements.mode.forEach(radio=>radio.onchange=setMode);
start.oninput=hour.oninput=update;
setMode();
function row(title,description,action){
  const item=document.createElement(action?'button':'div');
  item.textContent=title;
  if(description){
    const note=document.createElement('small');
    note.textContent=description;
    item.append(note);
  }
  if(action)item.onclick=action;
  results.append(item);
}
async function show(type,title,branch){
  request?.abort();
  request=new AbortController();
  const {signal}=request;
  $('#heading').textContent=title;
  if(!modal.open)modal.showModal();
  results.replaceChildren();
  if(type==='offers')return row(t('Chưa có ưu đãi được công bố.','No offers announced yet.'));
  results.textContent=t('Đang tải…','Loading…');
  try{
    await loading;
    if(signal.aborted)return;
    if(!properties.length)await (loading=locations());
    if(signal.aborted)return;
    results.replaceChildren();
    if(type==='places'||type==='contact'){
      for(const p of properties.filter(p=>!branch||p.branchSlug===branch))row(p.name,p.address,type==='places'?()=>{
        place.value=p.slug;modal.close();expandSearch(true);start.focus();
      }:null);
      return;
    }
    const filtered=type==='search', short=filtered&&isShort();
    const query=new URLSearchParams({propertySlug:filtered?place.value:''});
    const rooms=await api('rooms?'+query,signal);
    if(signal.aborted)return;
    if(filtered)row(start.value+(short?' '+hour.value:'')+' → '+end.value.replace('T',' ')+' · '+guests.selectedOptions[0].text);
    row(t('Giá tham khảo. Chưa kiểm tra lịch trống.','Reference rates. Availability has not been checked.'));
    let count=0;
    for(const r of rooms){
      if(filtered&&((short?!r.allow3Hours:!r.allowDaily)||(r.maxGuests!=null&&r.maxGuests<Number(guests.value))))continue;
      const price=short?r.price3Hours:r.priceDaily;
      const rate=price==null?t('Liên hệ','On request'):price.toLocaleString('vi-VN')+' ₫ / '+(short?t('3 giờ','3 hours'):t('ngày','day'));
      const capacity=r.maxGuests?r.maxGuests+t(' khách',' guests'):t('Chưa rõ sức chứa','Capacity unconfirmed');
      row(r.name+' · '+rate,[properties.find(p=>p.slug===r.propertySlug)?.name,capacity,r.description].filter(Boolean).join(' · '));
      count++;
    }
    if(!count)row(t('Không tìm thấy phòng phù hợp.','No matching rooms.'));
  }catch(e){
    if(signal.aborted)return;
    results.replaceChildren();
    row(t('Không tải được dữ liệu. Thử lại','Loading failed. Retry'),'',()=>show(type,title,branch));
  }
}
$('#close').onclick=()=>modal.close();
modal.onclose=()=>request?.abort();
links.querySelectorAll('button').forEach(b=>b.onclick=()=>show(b.dataset.list,b.textContent));
form.onsubmit=e=>{
  e.preventDefault();
  if(isShort())update();
  else start.min=localNow().slice(0,10);
  if(form.reportValidity())show('search',t('Kết quả tìm phòng','Search results'));
};
const slot=$('.search-slot'), expand=$('#expand');
function expandSearch(open){
  form.classList.toggle('expanded',open);
  expand.setAttribute('aria-expanded',String(open));
}
expand.onclick=()=>expandSearch(!form.classList.contains('expanded'));
function syncSearch(){
  const fixed=slot.getBoundingClientRect().top<=0;
  if(fixed!==form.classList.contains('fixed')){
    if(fixed)slot.style.height=form.offsetHeight+'px';
    else slot.style.height='';
    form.classList.toggle('fixed',fixed);
    expandSearch(false);
  }
}
window.addEventListener('scroll',syncSearch,{passive:true});
window.addEventListener('resize',syncSearch);
syncSearch();

// One underline follows the pointer or keyboard focus across the menu.
function moveUnderline(item) {
  if (!item || !links.offsetWidth) return;
  links.style.setProperty('--line-x', item.offsetLeft + 'px');
  links.style.setProperty('--line-y', (item.offsetTop + item.offsetHeight - 3) + 'px');
  links.style.setProperty('--line-width', item.offsetWidth + 'px');
}
function restoreUnderline() {
  moveUnderline(links.querySelector(':scope > :focus-visible') || links.querySelector('[aria-current]'));
}
const navResize = new ResizeObserver(() => {
  moveUnderline(links.querySelector(':scope > :hover') || links.querySelector('[aria-current]'));
});
for (const item of links.children) {
  navResize.observe(item);
  item.addEventListener('pointerenter', () => moveUnderline(item));
  item.addEventListener('focus', () => moveUnderline(item));
}
links.addEventListener('pointerleave', restoreUnderline);
links.addEventListener('focusout', () => requestAnimationFrame(restoreUnderline));
restoreUnderline();

// Petals start under the two flowering branches, never in the open sky.
const petals = $('.petal-field');
const tones = ['#d92a59', '#aa1741', '#ed456c', '#c42054', '#ef667e'];
for (let i = 0; i < 19; i++) {
  const petal = document.createElement('i');
  const right = i % 3 === 0;
  const x = Math.random();
  petal.style.cssText = [
    '--x:' + (right ? 73 + x * 10 : 41 + x * 19) + '%',
    '--wide-x:' + (right ? 64 + x * 8 : 43 + x * 12) + '%',
    '--drift:' + (right ? -1 : 1) * (2 + Math.random() * 6) + 'cqw',
    '--tone:' + tones[i % tones.length],
    '--scale:' + (.6 + Math.random() * .65),
    '--fall:' + (6 + Math.random() * 6) + 's',
    '--spin:' + (2.1 + Math.random() * 2.9) + 's',
    '--delay:' + (-i * 1.93) + 's'
  ].join(';');
  petals.append(petal);
}
new IntersectionObserver(([entry]) => {
  petals.classList.toggle('paused', !entry.isIntersecting);
}).observe(hero);
