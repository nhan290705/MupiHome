import {switchAuth} from './auth.mjs?v=7';
const shell=document.querySelector('main'), panel=document.querySelector('#panel');
let lang=localStorage.getItem('mupi-lang')==='en'?'en':'vi', mode, profile, google=false, address='', busy=false;
const t=(v,e)=>lang==='vi'?v:e;
const route=()=>['register','forgot','reset'].includes(location.hash.slice(1))?location.hash.slice(1):'login';
const paths={email:'M2 5h20v14H2z M2 5l10 8 10-8',fullName:'M5 21v-2a7 6 0 0 1 14 0v2z M12 3a4 4 0 1 1 0 8 4 4 0 1 1 0-8',password:'M4 10h16v11H4z M7 10V7a5 5 0 0 1 10 0v3 M12 14v3',eye:'M1 12Q12 -4 23 12Q12 28 1 12Z M12 9a3 3 0 1 1 0 6 3 3 0 1 1 0-6'};
function icon(k){return `<svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round"><path d="${paths[k]||paths.password}"/></svg>`}
async function api(action,data){
 const options={};
 if(data){
  const {csrf}=await api('session');
  Object.assign(options,{method:'POST',headers:{'Content-Type':'application/json','X-CSRF-TOKEN':csrf},body:JSON.stringify(data)});
 }
 const res=await fetch('/api/auth/'+action,options);
 if(!res.ok)throw res.status;
 return res.status===204||res.status===202?null:res.json();
}
function field(k,label,hint,auto){
 const pass=auto.includes('password');
 return `<label for="${k}">${label}</label><div class="field">${icon(k)}
 <input required aria-describedby="notice" id="${k}" name="${k}" type="${pass?'password':k==='email'?'email':'text'}" placeholder="${hint}" autocomplete="${auto}"
 ${k==='otp'?'inputmode="numeric" pattern="[0-9]{6}" maxlength="6"':pass&&mode!=='login'?'minlength="8" maxlength="72"':k==='fullName'?'maxlength="100"':''}>
 ${pass?'<button type="button" aria-label="'+t('Hiện mật khẩu','Show password')+'" aria-pressed="false">'+icon('eye')+'</button>':''}</div>`
}
function render(next){
 mode=next;document.documentElement.lang=lang;
 shell.classList.toggle('register',mode==='register');
 document.querySelectorAll('nav button').forEach(b=>b.setAttribute('aria-pressed',b.lang===lang));
 const login=t('Đăng nhập','Sign in'),reg=t('Đăng ký','Sign up'),reset=t('Đặt lại mật khẩu','Reset password');
 const title={login,register:reg,forgot:t('Quên mật khẩu','Forgot password'),reset,account:t('Xin chào','Welcome')}[mode];
 document.title=title+' | MupiHome';
 const heading=`<h1 tabindex="-1">${title}<svg class="paw" aria-hidden="true" viewBox="0 0 48 48" fill="#ff9981"><ellipse cx="6" cy="20" rx="5" ry="7"/><ellipse cx="17" cy="10" rx="5" ry="7"/><ellipse cx="30" cy="10" rx="5" ry="7"/><ellipse cx="42" cy="20" rx="5" ry="7"/><path d="M10 34Q24 5 38 34Q44 47 27 42Q24 41 21 42Q4 47 10 34"/></svg></h1>`;
 const isLogin=mode==='login',isReg=mode==='register',forgot=mode==='forgot';
 const submit={login,register:t('Tạo tài khoản','Create account'),forgot:t('Gửi mã OTP','Send code'),reset,account:t('Đăng xuất','Sign out')}[mode];
 let fields='';
 if(profile){
   fields='<p id="identity"></p>';
 }else{
   if(isReg) fields+=field('fullName',t('Họ và tên','Full name'),t('Nhập họ và tên','Your full name'),'name');
   fields+=field('email','Email',t('Nhập email','Your email'),'email');
   if(mode==='reset') fields+='<p>'+t('Nếu tài khoản tồn tại, hãy nhập mã trong email trong vòng 5 phút.','If the account exists, enter the emailed code within 5 minutes.')+'</p>'+field('otp',t('Mã OTP','Code'),t('6 chữ số','6 digits'),'one-time-code');
   if(!forgot) fields+=field('password',t('Mật khẩu','Password'),isLogin?t('Nhập mật khẩu','Your password'):t('Tối thiểu 8 ký tự','At least 8 characters'),isLogin?'current-password':'new-password');
   if(isReg||mode==='reset') fields+=field('confirmPassword',t('Xác nhận mật khẩu','Confirm password'),t('Nhập lại mật khẩu','Repeat password'),'new-password');
   if(isLogin)fields+='<a class="forgot" href="#forgot">'+t('Quên mật khẩu?','Forgot password?')+'</a>';
 }
 panel.innerHTML=heading+'<form>'+fields+'<div id="notice" role="alert"></div><button type="submit">'+submit+'</button></form>'+
 (google&&(isLogin||isReg)?`<a class="google" href="/oauth2/authorization/google"><svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="12" fill="white"/><path fill="none" stroke="#4285f4" stroke-width="3" d="M12 12h7a7 7 0 0 1-2 5"/><path fill="none" stroke="#34a853" stroke-width="3" d="M17 17a7 7 0 0 1-11.5-2"/><path fill="none" stroke="#fbbc05" stroke-width="3" d="M5.5 15a7 7 0 0 1 0-6"/><path fill="none" stroke="#ea4335" stroke-width="3" d="M5.5 9A7 7 0 0 1 17 7"/></svg>${t('Tiếp tục với Google','Continue with Google')}</a>`:'')+
 (profile?'':'<div class="swap">'+(isLogin?t('Chưa có tài khoản? ','New here? '):isReg?t('Đã có tài khoản? ','Already a member? '):'')+
 (isLogin?'<a href="#register">'+t('Đăng ký ngay','Sign up')+'</a>':'<a href="#login">'+login+'</a>')+
 (mode==='reset'?' · <a href="#forgot">'+t('Gửi lại mã','Resend code')+'</a>':'')+'</div>')+
 '<div class="home"><a href="/">← &nbsp;'+t('Trang chủ','Home')+'</a></div>';
 if(profile)panel.querySelector('#identity').textContent=profile.fullName+' · '+profile.email;
 else panel.querySelector('#email').value=address;
 panel.querySelector('form').onsubmit=send;
 panel.querySelectorAll('.field button').forEach(b=>b.onclick=()=>{
  const f=b.previousElementSibling,show=f.type==='password';
  f.type=show?'text':'password';b.setAttribute('aria-pressed',show);
  b.setAttribute('aria-label',show?t('Ẩn mật khẩu','Hide password'):t('Hiện mật khẩu','Show password'));
 });
}
function notice(msg){panel.querySelector('#notice').textContent=msg}
function change(next){
 if(shell.inert||profile||next===mode)return;
 address=panel.querySelector('#email')?.value||'';
 if([next,mode].sort().join()==='login,register')return switchAuth(shell,next,render).then(()=>{if(route()!==mode)change(route())});
 render(next);panel.querySelector('h1').focus();
}
async function send(event){
 event.preventDefault();if(busy)return;
 const f=event.target,d=Object.fromEntries(new FormData(f)),action=mode;
 if(d.confirmPassword&&d.confirmPassword!==d.password){notice(t('Mật khẩu không khớp.','Passwords do not match.'));return}
 busy=true;f.querySelector('[type=submit]').disabled=true;notice(t('Đang xử lý…','Please wait…'));
 try{
  const result=await api(({forgot:'forgot-password',reset:'reset-password',account:'logout'})[action]||action,d);
  if(action==='forgot'){address=d.email;location.hash='reset'}
  else if(action==='reset'){history.replaceState(null,'','#login');render('login');notice(t('Đã đổi mật khẩu. Hãy đăng nhập lại.','Password changed. Please sign in.'))}
  else if(result?.role==='ADMIN'){location.replace('/admin/index.html')}
  else{profile=result;address='';history.replaceState(null,'',location.pathname);render(profile?'account':'login')}
 }catch(e){
  notice(({401:action==='reset'?t('Mã sai hoặc đã hết hạn.','Invalid or expired code.'):t('Email hoặc mật khẩu không đúng.','Invalid credentials.'),
  409:t('Email đã được sử dụng.','Email already in use.'),429:t('Vui lòng thử lại sau 60 giây.','Try again in 60 seconds.'),
  503:t('Chưa thể gửi email. Hãy kiểm tra cấu hình Gmail.','Email unavailable. Check mail configuration.'),
  400:t('Kiểm tra thông tin và mật khẩu 8–72 byte.','Check your details and password (8–72 bytes).')})[e]||t('Không thể hoàn tất. Vui lòng thử lại.','Unable to complete. Try again.'));
 }finally{busy=false;f.querySelector('[type=submit]').disabled=false}
}
window.onhashchange=()=>change(route());
document.querySelectorAll('nav button').forEach(b=>b.onclick=()=>{
 if(busy)return;
 const values=new FormData(panel.querySelector('form'));
 lang=b.lang;localStorage.setItem('mupi-lang',lang);render(mode);
 for(const [key,v] of values)document.getElementById(key).value=v;
});
try{
 const session=await api('session'); google=session.google;
 try{if(session.signedIn)profile=await api('me')}catch(e){if(e!==401)throw e}
 if(profile?.role==='ADMIN')location.replace('/admin/index.html');
 else render(profile?'account':route());
 if(location.search.includes('error='))notice(t('Không thể đăng nhập Google. Nếu email đã đăng ký, hãy đăng nhập bằng mật khẩu.','Google sign-in failed. For existing accounts use your password.'));
}catch{render(route());notice(t('Không kết nối được máy chủ. Hãy tải lại trang.','Connection failed. Reload the page.'))}


