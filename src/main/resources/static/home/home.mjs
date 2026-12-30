export function bindDestinations(root, show) {
  const cities = [...root.querySelectorAll('button[data-city]')];
  const arrows = [...root.querySelectorAll('button[data-step]')];
  const controller = new AbortController();
  const opts = {signal:controller.signal};
  let index = -1;
  function select(i) {
    const n = cities.length;
    if (!n) return;
    const next = (i + n) % n;
    if (next === index) return;
    index = next;
    cities.forEach((el,j)=>el.setAttribute('aria-pressed',String(j===index)));
    show(cities[index].dataset.city,index+1,n);
  }
  cities.forEach((el,i)=>{
    el.type='button';
    el.hidden=cities.length<2;
    el.addEventListener('pointerenter',e=>{if(e.pointerType==='mouse')select(i)},opts);
    for (const event of ['focus','click']) el.addEventListener(event,()=>select(i),opts);
  });
  arrows.forEach(el=>{
    el.type='button';
    el.hidden=cities.length<2;
    el.addEventListener('click',()=>select(index+Number(el.dataset.step)),opts);
  });
  select(Math.max(0,cities.findIndex(el=>el.dataset.city==='saigon')));
  return ()=>controller.abort();
}
