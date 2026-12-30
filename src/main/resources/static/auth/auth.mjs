export async function switchAuth(shell, mode, render) {
  if (shell.inert) return;
  const curve = shell.querySelector('.curve');
  const path = curve.querySelector('path');
  const section = shell.querySelector('section');
  const bear = shell.querySelector('.sleep');
  const art = shell.querySelector('.art');
  const mobile = matchMedia('(max-width:767px)').matches;
  const duration = mobile ? 500 : 1150;
  const left = mode === 'register';
  const animations = [];
  function play(el, frames, easing = 'ease-in-out') {
    const a = el.animate(frames, {duration, easing, fill:'both'});
    animations.push(a);
    return a;
  }
  shell.inert = true;
  try {
    if (!curve.animate || matchMedia('(prefers-reduced-motion: reduce)').matches) {
      render(mode);
      return;
    }
    const narrow = matchMedia('(max-width:1050px)').matches;
    const destination = left
      ? (narrow ? 'translateX(-54.1%) scaleX(.9)' : 'translateX(-71%)')
      : (narrow ? 'scaleX(.9)' : 'none');
    const slide = play(curve, [
      {transform:getComputedStyle(curve).transform},{transform:destination}
    ], 'cubic-bezier(.44,0,.36,1)');
    if (!mobile) {
      const still = 'path("' + path.getAttribute('d') + '")';
      const flow = left
        ? 'M41 0C44 10 62 19 48 49S44 83 51 100H121C124 84 119 76 110 49S124 7 129 0Z'
        : 'M42 0C45 10 68 19 61 49S47 83 50 100H120C127 84 130 76 123 49S127 7 130 0Z';
      play(path, [{d:still},{d:'path("' + flow + '")',offset:.42},{d:still}]);
    }
    play(art, [{opacity:1},{opacity:0,offset:.37},{opacity:0,offset:.57},{opacity:1}]);
    play(bear, [{transform:'scale(1)'},{transform:'scale(.78)',offset:.5},{transform:'scale(1)'}]);
    // The form follows the same eased timeline as the red panel. Swap at its midpoint.
    const content = mobile ? shell.querySelector('#panel') : section;
    const distance = mobile ? 38 : shell.clientWidth*(narrow ? .5392 : .56);
    let swapped = false;
    await new Promise((resolve,reject)=>{
      function frame(){
        try {
          const progress = slide.effect.getComputedTiming().progress ?? 0;
          if (!swapped && progress >= .5) {
            render(mode);
            swapped = true;
          }
          const offset = (progress - Number(swapped))*distance*(left ? -1 : 1);
          content.style.transform = 'translateX('+offset+'px)';
          content.style.opacity = Math.min(1, Math.abs(progress-.5)*5);
          if (progress >= 1 || slide.playState==='finished') resolve();
          else requestAnimationFrame(frame);
        } catch(error){reject(error)}
      }
      requestAnimationFrame(frame);
    });
  } finally {
    animations.forEach(a => a.cancel());
    const content = mobile ? shell.querySelector('#panel') : section;
    content.style.removeProperty('transform');
    content.style.removeProperty('opacity');
    shell.inert = false;
    shell.querySelector('h1')?.focus({preventScroll:true});
  }
}