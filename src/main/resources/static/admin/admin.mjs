import {models} from './forms.mjs'
const $=s=>document.querySelector(s), page=$('#page'), dialog=$('dialog'),panel=$('#panel')
const esc=v=>String(v??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))
const paths={
home:'M3 10L12 3 21 10V21H15V14H9V21H3Z',calendar:'M3 5H21V21H3Z M3 10H21 M8 3V7 M16 3V7 M8 15H10 M14 15H16',
book:'M5 3H16L20 7V21H5Z M15 3V8H20 M9 12H16 M9 16H14',
bed:'M2 20V5 M2 16H22V20 M2 12H8V9H4 M10 16V9H19Q22 9 22 12V16',
building:'M3 21H21 M5 21V3H15V21 M15 9H20V21 M9 7H11 M9 11H11 M9 15H11',
user:'M16 8A4 4 0 1 1 8 8A4 4 0 1 1 16 8 M4 21V19Q4 14 12 14T20 19V21',
coin:'M3 7A9 4 0 1 0 21 7A9 4 0 1 0 3 7 M3 7V17C3 22 21 22 21 17V7 M3 12C3 17 21 17 21 12',
chart:'M3 20V12H7V20Z M10 20V4H14V20Z M17 20V8H21V20Z',tag:'M3 3H12L22 13 13 22 3 12Z M8 8H9',
star:'M12 2L15 9 22 10 17 15 18 22 12 18 6 22 7 15 2 10 9 9Z',
photo:'M3 4H21V20H3Z M3 17L9 11 13 15 16 12 21 17 M15 8H16',
grid:'M3 3H10V10H3Z M14 3H21V10H14Z M3 14H10V21H3Z M14 14H21V21H14Z',
search:'M18 10A8 8 0 1 0 2 10A8 8 0 1 0 18 10 M16 16L22 22',plus:'M5 12H19 M12 5V19',down:'M6 9L12 15 18 9',
bell:'M4 17H20L18 14V9A6 6 0 0 0 6 9V14Z M10 21H14',exit:'M11 3H4V21H11 M10 12H22 M17 7L22 12 17 17',
menu:'M3 5H21 M3 12H21 M3 19H21',bolt:'M14 2L4 14H11L10 22 20 9H13Z',clock:'M22 12A10 10 0 1 1 2 12A10 10 0 1 1 22 12 M12 6V12L16 14'}
const icon=k=>`<svg viewBox="0 0 24 24" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round" stroke-linecap="round"><path d="${paths[k]||paths.grid}"/></svg>`
const sections={
 overview:['Tổng quan','home'],bookings:['Đặt phòng','book','bookingCode customerName checkIn checkOut roomId totalAmount status','Reservation'],
 calendar:['Lịch phòng','calendar'],'room-blocks':['Khóa lịch','clock','roomId startAt endAt kind reason status','Block'],
 properties:['Cơ sở','building','id name address status','PropertyForm'],rooms:['Phòng','bed','id roomCode name maxGuests priceDaily status','RoomForm'],
 amenities:['Tiện ích','grid','id name isActive','AmenityForm'],media:['Thư viện ảnh','photo'],
 customers:['Khách hàng','user','id fullName email phone status','Profile'],reviews:['Đánh giá','star','bookingId rating comment visible createdAt'],
 payments:['Thanh toán','coin','id transactionRef bookingCode amount provider status createdAt'],refunds:['Hoàn tiền','coin','id paymentId amount reason createdAt'],
 promotions:['Khuyến mãi','tag','code discountType discountValue startsAt endsAt isActive','PromoForm'],
 'room-prices':['Giá phòng','tag','name roomId priceDaily price3Hours startDate endDate','PriceForm'],
 'holiday-surcharges':['Phụ thu ngày lễ','calendar','name amount chargeUnit startDate endDate','FeeForm'],
 'extra-hour-fees':['Giá thêm giờ','clock','name roomId priceExtraHour startDate endDate','PriceForm'],
 reports:['Báo cáo','chart'],translations:['Bản dịch','book','entityType entityId languageCode fieldName translatedValue','TranslationForm'],
 'audit-logs':['Nhật ký','clock','actor action resource resourceId createdAt']}
const names={}
for(const pair of `id:Mã|roomCode:Mã phòng|roomId:Phòng|propertyId:Cơ sở|branchId:Chi nhánh|name:Tên|slug:Đường dẫn|description:Mô tả|maxGuests:Số khách tối đa|area:Diện tích (m²)|bedCount:Số giường|bedType:Loại giường|policies:Chính sách|priceDaily:Giá ngày|price3Hours:Giá 3 giờ|priceExtraHour:Giá thêm giờ|weekendPrice:Giá cuối tuần|allowDaily:Thuê ngày|allow3Hours:Thuê 3 giờ|isFeatured:Nổi bật|cleaningMinutes:Phút dọn phòng|status:Trạng thái|address:Địa chỉ|latitude:Vĩ độ|longitude:Kinh độ|dailyCheckIn:Giờ nhận|dailyCheckOut:Giờ trả|cancelHours:Hủy trước (giờ)|isActive:Hoạt động|userId:Khách hàng|fullName:Họ tên|email:Email|phone:Điện thoại|bookingCode:Mã đơn|customerName:Tên khách|customerPhone:Điện thoại|customerEmail:Email khách|rentalType:Hình thức|checkIn:Nhận phòng|checkOut:Trả phòng|guests:Số khách|guestCount:Số khách|promotionCode:Mã giảm giá|note:Ghi chú|totalAmount:Tổng tiền|paymentId:Giao dịch|bookingId:Đơn đặt|transactionRef:Mã giao dịch|amount:Số tiền|provider:Phương thức|createdAt:Ngày tạo|updatedAt:Cập nhật|kind:Loại|reason:Lý do|startAt:Bắt đầu|endAt:Kết thúc|startsAt:Bắt đầu|endsAt:Kết thúc|startDate:Từ ngày|endDate:Đến ngày|bookingStartDate:Ngày mở bán|bookingEndDate:Ngày ngừng bán|daysOfWeek:Thứ trong tuần (1–7, cách bằng dấu phẩy)|priority:Ưu tiên|iconUrl:Đường dẫn biểu tượng|code:Mã|discountType:Kiểu giảm|discountValue:Mức giảm|minAmount:Đơn tối thiểu|maxDiscount:Giảm tối đa|usageLimit:Giới hạn lượt|userLimit:Lượt mỗi khách|chargeType:Kiểu phụ thu|chargeUnit:Đơn vị|entityType:Đối tượng|entityId:Mã đối tượng|fieldName:Trường dữ liệu|languageCode:Mã ngôn ngữ|translatedValue:Nội dung dịch|rating:Số sao|comment:Nội dung|visible:Hiển thị|reply:Phản hồi|actor:Người thực hiện|action:Thao tác|resource:Danh mục|resourceId:Mã đối tượng|details:Chi tiết|period:Kỳ|revenue:Doanh thu|collected:Đã thu|refunded:Đã hoàn|netCash:Thu ròng|bookings:Số đơn|available:Còn trống|customers:Khách hàng|occupancyRate:Công suất (%)|occupiedHours:Giờ sử dụng|availableHours:Giờ kinh doanh|blockedHours:Giờ khóa|balance:Còn phải thu|paid:Đã thanh toán|holdExpiresAt:Hết hạn giữ|priceDetails:Chi tiết giá|originalPrice:Giá gốc|discountAmount:Giảm giá|surchargeAmount:Phụ thu|actualCheckIn:Nhận thực tế|actualCheckOut:Trả thực tế|promotionId:Ưu đãi|transactions:Giao dịch|value:Giá trị|uses:Lượt dùng|discounts:Đã giảm|stays:Lượt ở|customerId:Khách hàng|start:Bắt đầu|end:Kết thúc|operation:Vận hành|deletedAt:Ngày xóa|changedAt:Thời điểm|oldStatus:Trước|newStatus:Sau`.split('|')){
 const [k,v]=pair.split(':');names[k]=v
}
const states={ACTIVE:'Hoạt động',INACTIVE:'Tạm dừng',BLOCKED:'Đã khóa',MAINTENANCE:'Bảo trì',CLEANING:'Đang dọn',AVAILABLE:'Trống',ON_HOLD:'Giữ chỗ',BOOKED:'Đã đặt',OCCUPIED:'Đang ở',CANCELLED:'Đã hủy',EXPIRED:'Hết hạn',PENDING_PAYMENT:'Chờ thanh toán',CONFIRMED:'Đã xác nhận',CHECKED_IN:'Đã nhận phòng',CHECKED_OUT:'Đã trả phòng',PAID:'Đã thu',FAILED:'Thất bại',REFUNDED:'Đã hoàn',PENDING:'Đang chờ',DAILY:'Theo ngày',THREE_HOURS:'3 giờ',PERCENT:'Phần trăm',FIXED:'Cố định',CASH:'Tiền mặt',PER_DAY:'Mỗi ngày',PER_GUEST:'Mỗi khách',PER_HOUR:'Mỗi giờ',PER_BOOKING:'Mỗi đơn',ALL:'Tất cả',NO_SHOW:'Không đến'}
const fmt=n=>Number(n).toLocaleString('vi-VN',{maximumFractionDigits:2})
const money=n=>fmt(n)+' ₫'
const time=v=>new Date(v).toLocaleString('vi-VN',{timeZone:'Asia/Ho_Chi_Minh',dateStyle:'short',timeStyle:'short'})
const vn=ms=>new Date(ms+7*3600000).toISOString().slice(0,16)
const today=vn(Date.now()).slice(0,10)
let fromDate=today.slice(0,8)+'01',toDate=today,groupBy='DAY',propertyId='',current,me,version=0,number=0,keyword='',status='',report='revenue',period='Tháng này',records=[],timer
let bookingPeriod=false,calendarRoom=''
const filters=()=>({fromDate,toDate,groupBy,propertyId})
function format(k,v){
 if(v==null||v==='')return '—'
 if(typeof v==='boolean')return v?'Có':'Không'
 if(typeof v==='object')return Array.isArray(v)?v.map(x=>format('',x)).join(' · '):details(v)
 if(/^\d{4}-\d\d-\d\dT/.test(v))return time(v)
 if((k==='status'||k==='kind')&&states[v])return `<span class="pill ${/^(ACTIVE|CONFIRMED|PAID|AVAILABLE|CHECKED_IN)$/.test(v)?'good':/CANCELLED|BLOCKED|FAILED|EXPIRED/.test(v)?'bad':''}">${states[v]}</span>`
 return esc(Object.hasOwn(states,v)?states[v]:typeof v==='number'&&!/id$/i.test(k)?fmt(v):v)
}
function details(row){
 return '<dl>'+Object.entries(row).filter(([k,v])=>v!=null&&!['requestKey','authVersion'].includes(k)).map(([k,v])=>`<div class="${typeof v==='object'?'wide':''}"><dt>${esc(names[k]||k)}</dt><dd>${format(k,v)}</dd></div>`).join('')+'</dl>'
}
function table(rows,keys,interactive=false){
 if(!rows.length)return '<div class="empty">Chưa có dữ liệu trong mục này</div>'
 const cols=keys?keys.split(' '):Object.keys(rows[0])
 return '<div class="scroll"><table><thead><tr>'+cols.map(k=>'<th>'+esc(names[k]||k)+'</th>').join('')+(interactive?'<th>Thao tác</th>':'')+'</tr></thead><tbody>'+rows.map((r,i)=>'<tr>'+cols.map(k=>'<td>'+(r.deletedAt&&k===cols[0]?'<span class="pill bad">Đã xóa</span> ':'')+format(k,r[k])+'</td>').join('')+(interactive?`<td><button class="link" data-view="${i}">Chi tiết →</button></td>`:'')+'</tr>').join('')+'</tbody></table></div>'
}
async function api(path,params={},method='GET',body){
 const headers={},query=new URLSearchParams(Object.entries(params).filter(([,v])=>v!==''&&v!=null))
 if(method!=='GET')headers['X-CSRF-TOKEN']=(await api('/api/auth/session')).csrf
 if(body&&!(body instanceof FormData)){headers['Content-Type']='application/json';body=JSON.stringify(body)}
 const res=await fetch((path.startsWith('/')?path:'/api/admin/'+path)+'?'+query,{method,headers,body,cache:'no-store'})
 if(res.status===401){location.replace('/auth/index.html');throw Error('Phiên đã hết hạn')}
 const json=res.status===204?null:await res.json()
 if(!res.ok)throw Error(json?.message||'Không thể thực hiện yêu cầu')
 return json?.success?json.data:json
}
function popup(title,html){
 dialog.querySelector('h2').textContent=title;panel.innerHTML=html;$('#error').textContent=''
 if(!dialog.open)dialog.showModal()
 dialog.scrollTop=0
}
function showError(e){if(!dialog.open)popup('Không thể thực hiện','');$('#error').textContent=e.message}
function action(label,fn,style='outline'){
 const b=document.createElement('button');b.type='button';b.className=style;b.textContent=label
 b.onclick=async()=>{b.disabled=true;try{await fn()}catch(e){showError(e)}finally{b.disabled=false}}
 return b
}
function toast(t){clearTimeout(timer);$('#toast').textContent=t;timer=setTimeout(()=>$('#toast').textContent='',3200)}
const navLink=k=>`<a href="#${k}">${icon(sections[k][1])}${sections[k][0]}</a>`
function picker(title,items){
 popup(title,'<div class="picker"></div>')
 for(const [name,fn] of items)panel.firstChild.append(action(name,fn))
}
function options(list,value){return list.map(([v,label])=>`<option value="${esc(v)}" ${String(v)===String(value)?'selected':''}>${esc(label)}</option>`).join('')}
async function datePicker(){
 const props=await api('properties',{size:100})
 popup('Khoảng thời gian và cơ sở',`<form class="fields"><label>Từ ngày<input type="date" required name="from" value="${fromDate}"></label><label>Đến ngày<input type="date" required name="to" value="${toDate}"></label><label>Cơ sở<select name="property">${options([['','Tất cả cơ sở'],...props.content.filter(r=>!r.deletedAt).map(r=>[r.id,r.name])],propertyId)}</select></label><label>Nhóm theo<select name="group">${options([['DAY','Ngày'],['WEEK','Tuần'],['MONTH','Tháng'],['YEAR','Năm']],groupBy)}</select></label><button class="primary wide">Áp dụng</button></form>`)
 panel.querySelector('form').onsubmit=e=>{
 e.preventDefault();const f=Object.fromEntries(new FormData(e.target))
 if(f.from>f.to){$('#error').textContent='Ngày kết thúc phải sau hoặc bằng ngày bắt đầu';return}
 if(current==='bookings')bookingPeriod=true
 fromDate=f.from;toDate=f.to;groupBy=f.group;propertyId=f.property;period=fromDate.split('-').reverse().join('/')+' – '+toDate.split('-').reverse().join('/')
 dialog.close();number=0;render()
 }
}
function graph(rows,key,mini=false){
 const values=rows.map(r=>Number(r[key]||0)),max=Math.max(1,...values,...(mini?[]:rows.map(r=>+r.collected||0)))
 const w=mini?100:660,h=mini?36:254,left=mini?2:94,base=mini?33:218,right=w-14
 const x=i=>left+(right-left)*i/Math.max(rows.length-1,1),y=n=>base-(base-12)*n/max
 const id='fill'+key+(mini?'small':'big')
 let out=`<svg class="${mini?'trend':'chart'}" role="img" aria-label="${esc(names[key]||key)}" viewBox="0 0 ${w} ${h}"><defs><linearGradient id="${id}" x2="0" y2="1"><stop stop-color="#e44435" stop-opacity=".26"/><stop offset="1" stop-color="#e44435" stop-opacity=".01"/></linearGradient></defs>`
 if(!mini){
 for(let i=0;i<=4;i++){
 const n=max*i/4
 out+=`<path d="M${left} ${y(n)}H${right}" stroke="#eee1db"/><text x="0" y="${y(n)+5}" fill="#796763" font-size="13">${max===1&&values.every(v=>!v)?(i?'':'0'):Intl.NumberFormat('vi',{notation:'compact'}).format(n)}</text>`
 }
 if(!rows.length)out+='<text x="355" y="112" text-anchor="middle" fill="#796763">Chưa có giao dịch trong kỳ</text>'
 }
 for(const field of mini?[key]:['collected',key]){
 const color=field===key?'#C62828':'#ef9e8b'
 const path=rows.map((r,i)=>(i?'L':'M')+x(i)+' '+y(+r[field]||0)).join(' ')
 if(rows.length&&field===key)out+=`<path d="${path} L${x(rows.length-1)} ${base} H${left}Z" fill="url(#${id})"/>`
 out+=`<path d="${path}" fill="none" stroke="${color}" stroke-linejoin="round" stroke-width="${mini?2:3}"/>`
 rows.forEach((r,i)=>{
 if(!mini||rows.length===1)out+=`<circle cx="${x(i)}" cy="${y(+r[field]||0)}" r="${rows.length>40?2:4}" fill="white" stroke="${color}" stroke-width="2"><title>${esc(r.period)} · ${names[field]} ${fmt(r[field]||0)}</title></circle>`
 if(!mini&&field===key&&i%Math.ceil(rows.length/6)===0)out+=`<text x="${x(i)}" y="248" fill="#796763" text-anchor="middle" font-size="13">${esc(String(r.period).slice(5).split('-').reverse().join('/'))}</text>`
 })
 }
 return out+'</svg>'
}
function heading(title,desc,cta='',target=''){
 return `<div class="title"><div><div class="eyebrow">${sections[current][0]}</div><h1>${title}</h1><p>${esc(desc)}</p></div>${cta?`<button class="primary" data-create="${target}">${icon('plus')}${cta}</button>`:''}</div>`
}
async function dashboard(){
 const [m,r,b,arr,dep,holds,recent]=await Promise.all(['dashboard/overview','reports/revenue','dashboard/bookings','dashboard/today-check-ins','dashboard/today-check-outs','dashboard/expiring-holds','dashboard/recent-bookings'].map(p=>api(p,filters())))
 const sum=k=>m.occupancy.reduce((s,row)=>s+Number(row[k]),0)
 const occupancy=sum('availableHours')?sum('occupiedHours')*100/sum('availableHours'):0
 const percent=m.rooms?100*m.available/m.rooms:0
 const totals={}
 b.forEach(x=>{totals[x.period]=(totals[x.period]||0)+Number(x.bookings)})
 const metrics=[['coin','Doanh thu',money(m.revenue),'Đã thu '+money(m.collected),'reports',r.series,'revenue'],['book','Đơn đặt phòng',fmt(m.bookings),fmt(m.cancelled)+' đơn hủy','bookings',Object.values(totals).map(bookings=>({bookings})),'bookings'],['chart','Công suất',fmt(occupancy)+'%',fmt(sum('occupiedHours'))+' giờ sử dụng','reports',m.occupancy,'occupancyRate'],['bed','Phòng trống',m.available+' / '+m.rooms,'Hiện tại','calendar',[]]]
 const hints=[['calendar',arr.length+' đơn nhận hôm nay','today-check-ins'],['exit',dep.length+' đơn trả hôm nay','today-check-outs'],['clock',holds.length+' đơn đang giữ chỗ','expiring-holds'],['user',m.customers+' khách đặt trong kỳ','customer-statistics']]
 return heading('Xin chào, <span class="accent">'+esc(me.fullName)+'</span>','Tình hình hoạt động của MUPI HOME'+(propertyId?' · Cơ sở #'+propertyId:''),'Tạo đơn đặt phòng','bookings')+
 '<div class="grid">'+metrics.map(([ic,label,value,sub,path,series,field])=>`<a class="card metric" href="#${path}"><div class="row"><span class="symbol">${icon(ic)}</span>${label}</div><strong>${value}</strong><small>${sub}</small>${series.length?graph(series,field,true):''}</a>`).join('')+'</div>'+
 '<div class="insights"><div class="tag">'+icon('bolt')+'CHÚ Ý</div>'+hints.map(([ic,t,url])=>`<a class="hint" href="#overview" data-insight="${url}"><span class="symbol">${icon(ic)}</span><b>${t}<span>Xem →</span></b></a>`).join('')+'</div>'+
 `<div class="charts"><section class="card"><div class="bar"><h2>Doanh thu và tiền thu</h2><a class="btn" href="#reports">Báo cáo →</a></div><p>${fromDate.split('-').reverse().join('/')} – ${toDate.split('-').reverse().join('/')}</p><div class="legend"><span>Doanh thu</span><span>Tiền đã thu</span></div>${graph(r.series,'revenue')}</section>
 <section class="card"><h2>Phòng trống</h2><p>Tình trạng hiện tại</p><svg class="dial" viewBox="0 0 240 132" role="img" aria-label="Trống ${fmt(percent)}%"><path d="M18 115A102 102 0 0 1 222 115" fill="none" stroke="#f8c3b8" stroke-width="18" stroke-linecap="round"/>${percent?`<path d="M18 115A102 102 0 0 1 222 115" fill="none" stroke="#c62828" stroke-width="18" stroke-linecap="round" pathLength="100" stroke-dasharray="${percent} 100"/>`:''}<text x="120" y="100" text-anchor="middle" font-weight="800" font-size="34" fill="#30201e">${fmt(percent)}%</text></svg>
 <div class="line">Đang ở<b>${m.occupied} phòng</b></div><div class="line">Đã đặt hoặc giữ<b>${m.booked+m.onHold} phòng</b></div><a class="line accent" href="#calendar">Xem lịch phòng <b>→</b></a></section></div>
 <div class="card"><div class="bar"><h2>Đơn đặt gần đây</h2><a class="link" href="#bookings">Tất cả →</a></div>${table(recent.slice(0,5),sections.bookings[2])}</div>`
}
const reportTypes={revenue:'Doanh thu',bookings:'Đơn đặt phòng',occupancy:'Công suất',customers:'Khách hàng',properties:'Cơ sở',rooms:'Phòng',payments:'Thanh toán',promotions:'Khuyến mãi'}
async function reports(){
 const data=await api('reports/'+report,filters())
 const url='/api/admin/reports/'+report+'/export?'+new URLSearchParams(filters())
 return heading('Báo cáo hoạt động','So sánh với kỳ trước có cùng số ngày')+
 '<div class="actions"><select aria-label="Loại báo cáo" id="report">'+options(Object.entries(reportTypes),report)+'</select>'+
 (['payments','bookings','revenue'].includes(report)?`<a class="btn" href="${url}">Xuất CSV ↓</a>`:'')+'</div>'+
 '<div class="grid">'+['revenue','collected','refunded','bookings'].map(k=>`<div class="card metric"><div>${names[k]}</div><strong>${fmt(data.summary[k])}</strong><small>${data.growthPercent[k]==null?'Kỳ trước '+fmt(data.previous[k]):fmt(data.growthPercent[k])+'% so với kỳ trước'}</small></div>`).join('')+'</div><br>'+
 (report==='revenue'?'<div class="card"><h2>Doanh thu và tiền thu (₫)</h2>'+graph(data.series,'revenue')+'</div>':'')+'<div class="sheet">'+table(data.series)+'</div><details><summary>Kỳ trước</summary>'+table(data.previousSeries)+'</details>'
}
async function calendar(){
 const end=new Date(Date.parse(toDate)+86400000).toISOString().slice(0,10)
 const url=status==='AVAILABLE'?'calendar/availability':calendarRoom?'calendar/rooms/'+calendarRoom:propertyId?'calendar/properties/'+propertyId:status?'calendar/timeline':'calendar'
 const rooms=await choices('roomId')
 const data=await api(url,{roomId:calendarRoom,from:fromDate+'T00:00:00+07:00',to:end+'T00:00:00+07:00',propertyId,status})
 return heading('Lịch phòng','Các khoảng thời gian theo từng phòng','Khóa lịch','room-blocks')+
 '<div class="actions"><select aria-label="Phòng" id="calendarRoom">'+options([['','Tất cả phòng'],...rooms],calendarRoom)+'</select><select id="state" aria-label="Lọc lịch">'+options([['','Mọi trạng thái'],...['AVAILABLE','ON_HOLD','BOOKED','OCCUPIED','CLEANING','MAINTENANCE','BLOCKED'].map(k=>[k,states[k]])],status)+'</select><a href="#room-blocks" class="btn">Quản lý khóa lịch</a></div>'+
 '<div class="sheet">'+table(data.flatMap(r=>r.intervals.map(i=>({roomId:r.roomId,...i}))),'roomId start end status bookingId')+'</div>'
}
async function listing(k){
 const [label,,cols,model]=sections[k]
 const params={page:number,size:12,keyword,status}
 if(k==='bookings'&&bookingPeriod)Object.assign(params,{propertyId,from:fromDate+'T00:00:00+07:00',to:toDate+'T23:59:59+07:00'})
 const data=await api(k,params)
 records=data.content
 const searchable=!['media','room-blocks','payments'].includes(k)
 const filter={customers:['ACTIVE','BLOCKED','INACTIVE'],payments:['PAID','PENDING','FAILED','CANCELLED','REFUNDED'],bookings:['PENDING_PAYMENT','CONFIRMED','CHECKED_IN','CHECKED_OUT','CANCELLED','EXPIRED','NO_SHOW']}[k]
 const add=k==='media'?'Tải ảnh lên':model&&k!=='customers'?'Thêm mới':''
 return heading(label,data.totalElements+' kết quả',add,k)+
 `<form class="actions" id="filter">${k==='bookings'&&bookingPeriod?'<button type="button" id="clearDates">Bỏ lọc ngày và cơ sở</button>':''}${searchable?`<input type="search" aria-label="Tìm kiếm" name="keyword" placeholder="Tìm kiếm…" value="${esc(keyword)}">`:''}${filter?`<select aria-label="Trạng thái" name="status">${options([['','Mọi trạng thái'],...filter.map(k=>[k,states[k]])],status)}</select>`:''}${searchable||filter?'<button class="outline">Tìm kiếm</button>':''}</form>`+
 '<div class="sheet">'+(k==='media'?`<div class="gallery card">${records.map((r,i)=>`<button data-view="${i}"><img src="${esc(r.imageUrl)}" alt="Ảnh ${r.id}"></button>`).join('')||'Chưa có ảnh'}</div>`:table(records,cols,true))+
 `<div class="bar"><button id="back" ${number?'':'disabled'}>← Trước</button>Trang ${number+1} / ${Math.max(1,data.totalPages)}<button id="next" ${number+1<data.totalPages?'disabled':''}>Sau →</button></div></div>`
}
async function render(){
 const run=++version
 const route=location.hash.slice(1)
 current=Object.hasOwn(sections,route)?route:'overview'
 document.body.classList.remove('open');dialog.close()
 document.title=sections[current][0]+' · MUPI HOME'
 document.querySelectorAll('nav a').forEach(a=>a.classList.toggle('active',a.hash==='#'+current))
 $('#dates').innerHTML=icon('calendar')+esc(current==='bookings'&&!bookingPeriod?'Mọi thời gian':period)+icon('down')
 $('#dates').hidden=!['overview','bookings','reports','calendar'].includes(current)
 page.innerHTML='<div class="empty">Đang tải…</div>'
 try{
 const html=await (current==='overview'?dashboard():current==='reports'?reports():current==='calendar'?calendar():listing(current))
 if(run!==version)return
 page.innerHTML=html
 if($('#clearDates'))$('#clearDates').onclick=()=>{bookingPeriod=false;number=0;render()}
 if(current==='overview'){
 const metrics={'room-status':'Tình trạng phòng','recent-payments':'Thanh toán gần đây','top-properties':'Cơ sở doanh thu cao','top-rooms':'Phòng đặt nhiều','payment-status':'Trạng thái thanh toán','rental-types':'Hình thức thuê','cancellation-rate':'Tỷ lệ hủy','revenue':'Doanh thu theo kỳ','occupancy':'Công suất theo kỳ'}
 const bar=document.createElement('div')
 bar.className='actions'
 bar.append(action('Xem thêm thống kê',()=>picker('Thống kê',Object.entries(metrics).map(([path,name])=>[name,()=>showData(name,'dashboard/'+path,filters())]))))
 page.querySelector('.title').insertBefore(bar,page.querySelector('.title .primary'))
 bar.append(page.querySelector('.title .primary'))
 }
 if($('#filter'))$('#filter').onsubmit=e=>{e.preventDefault();const form=new FormData(e.target);keyword=form.get('keyword')||'';status=form.get('status')||'';number=0;render()}
 if($('#next')){
 $('#next').onclick=()=>{number++;render()}
 $('#back').onclick=()=>{number--;render()}
 }
 if($('#report'))$('#report').onchange=e=>{report=e.target.value;render()}
 if($('#calendarRoom'))$('#calendarRoom').onchange=e=>{calendarRoom=e.target.value;render()}
 if($('#state'))$('#state').onchange=e=>{status=e.target.value;render()}
 }catch(e){
 if(run!==version)return
 page.innerHTML='<div class="empty">'+esc(e.message)+'</div>'
 page.firstChild.append(action('Thử lại',render))
 }
}
async function save(path,method,body,params={}){
 await api(path,params,method,body)
 toast('Đã cập nhật thành công')
 await render()
}
function confirmAction(label,path,method,body){
 popup(label,`<p>Xác nhận thao tác “${esc(label)}” cho bản ghi #${esc(path.split('/')[1])}?</p><div class="actions"></div>`)
 panel.lastChild.append(action('Quay lại',()=>dialog.close()),action('Xác nhận',()=>save(path,method,body),'primary'))
}
async function choices(key){
 if(key==='branchId')return (await api('/api/branches')).map(x=>[x.id,x.name])
 const resource={roomId:'rooms',propertyId:'properties',customerId:'customers',mediaId:'media'}[key]
 const list=[]
 for(let i=0;;i++){
 const {content,totalPages}=await api(resource,{page:i,size:100})
 list.push(...content.filter(r=>!r.deletedAt).map(r=>[r.id,'#'+r.id+' · '+(r.roomCode||r.name||r.email||r.imageUrl)]))
 if(i+1>=totalPages)break
 }
 return list
}
async function editor(k,row={},model=sections[k][3],suffix='',method=row.id?'PUT':'POST',title=''){
 if(k==='media')return upload()
 const path=k+(row.id?'/'+row.id:'')+suffix
 const schema=models[model]
 const props={...schema.properties}
 const bulk=!row.id&&['room-prices','room-blocks'].includes(k)
 if(model==='Reservation'&&!row.id)props.customerId={type:'integer'}
 if(k==='extra-hour-fees'){delete props.priceDaily;delete props.price3Hours}
 const values={...row,guests:row.guestCount,phone:row.customerPhone??row.phone,email:row.customerEmail??row.email}
 if(model==='Note'||model==='Refund'){values.reason=suffix==='/reply'?row.reply:'';values.amount=''}
 const fields=await Promise.all(Object.entries(props).map(async ([key,s])=>{
 const required=schema.required?.includes(key)||['branchId','customerId','maxGuests','guests','mediaId'].includes(key)||key==='roomId'&&['PriceForm','Reservation','Transfer','Block'].includes(model)||key==='propertyId'&&model==='RoomForm'||key==='priceExtraHour'&&k==='extra-hour-fees'
 let v=values[key]??''
 const name=key==='reason'&&suffix!=='/cancel'&&suffix!=='/refund'&&model==='Note'?'Nội dung':names[key]||key
 const attr=' name="'+key+'" '+(required?'required':'')
 let input
 if(['branchId','propertyId','customerId','roomId','mediaId'].includes(key)){
 const list=await choices(key)
 input=bulk&&key==='roomId'?'<select multiple size="6" '+attr+'>'+options(list,v)+'</select><small>Giữ Ctrl để chọn nhiều phòng</small>':'<select '+attr+'>'+options([['','Chọn '+name.toLowerCase()],...list],v)+'</select>'
 }else if(s.type==='boolean'){
 input='<select '+attr+'>'+options([['true','Có'],['false','Không']],values[key]??key==='isActive')+'</select>'
 }else if(s.enum||s.pattern?.includes('|')||key==='entityType'){
 const items=s.enum||s.pattern?.split('|')||['BRANCH','PROPERTY','ROOM','AMENITY','BANNER','PAGE','SURCHARGE','ROOM_PRICE']
 input='<select '+attr+'>'+options(items.map(x=>[x,states[x]||x]),v||items[0])+'</select>'
 }else if(['reason','note','description','translatedValue','policies'].includes(key))input='<textarea '+attr+'>'+esc(v)+'</textarea>'
 else{
 let type=s.format==='date-time'?'datetime-local':s.format==='date'?'date':key.startsWith('dailyCheck')?'time':['integer','number'].includes(s.type)?'number':key==='email'?'email':'text'
 if(type==='datetime-local'&&v)v=vn(Date.parse(v))
 input=`<input type="${type}" ${attr} value="${esc(v)}" ${s.type==='number'?'step="any"':''} ${s.minimum!=null||s.exclusiveMinimum!=null?'min="'+(s.minimum??(s.type==='integer'?1:0))+'"':''} ${s.maximum!=null?'max="'+s.maximum+'"':''}>`
 }
 return `<label class="${input.startsWith('<textarea')?'wide':''}">${name}${required?' *':''}${input}</label>`
 }))
 popup(title||((row.id?'Cập nhật ':'Thêm ')+sections[k][0].toLowerCase()),'<form class="fields">'+fields.join('')+'<button class="primary wide">Lưu thay đổi</button></form>')
 submit(async f=>{
 const body={},params={}
 for(let [key,v] of f){
 if(key==='customerId'){params.customerId=v;continue}
 if(v==='')continue
 const type=props[key].type
 if(type==='array'){v=v.split(',').map(Number);if(v.some(n=>!Number.isInteger(n)||n<1||n>7))throw Error('Thứ phải từ 1 đến 7')}
 if(type==='integer'||type==='number')v=Number(v)
 if(type==='boolean')v=v==='true'
 if(props[key].format==='date-time')v+=(v.length===16?':00':'')+'+07:00'
 body[key]=v
 }
 if(bulk&&f.getAll('roomId').length>1){
 const selected=f.getAll('roomId').map(id=>({...body,roomId:Number(id)}))
 if(k==='room-blocks')return save(k+'/bulk','POST',{blocks:selected})
 return save(k+'/bulk-update','POST',{prices:selected})
 }
 await save(path,method,body,params)
 })
}
function submit(fn){
 panel.querySelector('form').onsubmit=async e=>{
 e.preventDefault()
 const b=e.target.querySelector('button');if(b.disabled)return
 b.disabled=true
 try{await fn(new FormData(e.target))}catch(e){showError(e)}finally{b.disabled=false}
 }
}
function upload(){
 popup('Tải ảnh lên','<form class="fields"><label class="wide">JPEG hoặc PNG · tối đa 10 ảnh, 5 MB mỗi ảnh<input required multiple type="file" name="files" accept="image/png,image/jpeg"></label><button class="primary">Tải lên</button></form>')
 submit(f=>{
 const files=f.getAll('files')
 if(files.length>10||files.some(x=>x.size>5242880))throw Error('Chọn tối đa 10 ảnh, mỗi ảnh không quá 5 MB')
 if(files.length===1){const single=new FormData();single.set('file',files[0]);return save('media/upload','POST',single)}
 return save('media/upload-multiple','POST',f)
 })
}
async function facilities(path){
 const [all,selected]=await Promise.all([api('/api/amenities'),api(path)])
 popup('Gán tiện ích','<form class="fields">'+all.map(a=>`<label class="row"><input name="ids" value="${a.id}" type="checkbox" ${selected.some(x=>x.id===a.id)?'checked':''}>${esc(a.name)}</label>`).join('')+'<button class="primary wide">Lưu tiện ích</button></form>')
 submit(f=>save(path,'PUT',{ids:f.getAll('ids').map(Number)}))
}
async function album(k,row){
 const path=k+'/'+row.id+'/images',images=await api(path)
 popup('Album ảnh','<div class="actions"></div><div class="gallery"></div>')
 panel.firstChild.append(action('Thêm từ thư viện',()=>editor(k,row,'Image','/images','POST','Thêm ảnh')))
 images.forEach((img,i)=>{
 const item=document.createElement('div')
 item.innerHTML=`<img src="${esc(img.imageUrl)}" alt="Ảnh ${i+1}">`
 if(i)item.append(action('Làm bìa',()=>save(path+'/'+img.id+'/cover','PATCH')),action('←',()=>{
 const ids=images.map(x=>x.id);ids.splice(i-1,0,...ids.splice(i,1));return save(path+'/reorder','PUT',{ids})
 }))
 item.append(action('Gỡ',()=>confirmAction('Gỡ ảnh',path+'/'+img.id,'DELETE')))
 panel.lastChild.append(item)
 })
}
async function showData(title,path,params={}){
 const data=await api(path,params)
 const items=Array.isArray(data)?data:data.content
 popup(title,items?table(items):details(data))
}
async function view(k,r){
 const path=k+'/'+r.id
 const row=k==='extra-hour-fees'?await api('room-prices/'+r.id):await api(path)
 popup(sections[k][0]+' #'+row.id,'<div class="actions"></div>'+details(row))
 const add=(t,fn)=>panel.firstChild.append(action(t,fn))
 const run=(t,s='',m='POST',body)=>add(t,()=>confirmAction(t,path+s,m,body))
 const form=(t,s,model,m='POST')=>add(t,()=>editor(k,row,model,'/'+s,m,t))
 const info=(t,s)=>add(t,()=>showData(t,path+'/'+s))
 if(row.deletedAt){
 if(['rooms','properties'].includes(k))run('Khôi phục','/restore','PATCH')
 return
 }
 if(sections[k][3]&&!(k==='bookings'&&!['PENDING_PAYMENT','CONFIRMED'].includes(row.status)))add('Chỉnh sửa',()=>editor(k,row))
 if(['properties','rooms'].includes(k)){
 add('Album ảnh',()=>album(k,row));add('Tiện ích',()=>facilities(path+'/amenities'))
 if(k==='properties')info('Danh sách phòng','rooms')
 else{
 run('Sao chép','/duplicate');run(row.isFeatured?'Bỏ nổi bật':'Đặt nổi bật','/featured','PATCH',{value:!row.isFeatured})
 for(const [t,s] of [['Lịch','calendar'],['Lượt đặt','bookings'],['Giá','prices'],['Lịch khóa','blocks'],['Thống kê','statistics']])info(t,s)
 }
 }
 if(['properties','rooms','promotions','amenities'].includes(k)){
 const active=row.status?row.status==='ACTIVE':row.isActive
 run(active?'Tạm dừng':'Kích hoạt','/status','PATCH',{status:active?'INACTIVE':'ACTIVE'})
 }
 if(k==='customers'){
 const locked=row.status==='BLOCKED'
 run(locked?'Mở khóa':'Khóa tài khoản',locked?'/unlock':'/lock','PATCH')
 for(const s of ['bookings','payments','reviews','statistics'])info(sections[s]?.[0]||'Thống kê',s)
 }
 if(k==='bookings'){
 const s=row.status
 if(s==='PENDING_PAYMENT')run('Xác nhận trả sau','/confirm')
 if(s==='CONFIRMED')run('Nhận phòng','/check-in')
 if(s==='CHECKED_IN')run('Trả phòng','/check-out')
 if(['PENDING_PAYMENT','CONFIRMED'].includes(s)){form('Đổi lịch','reschedule','Dates');form('Hủy đơn','cancel','Note')}
 if(['CHECKED_IN','CONFIRMED','PENDING_PAYMENT'].includes(s)){form('Đổi phòng','change-room','Transfer');form('Gia hạn','extend','Extend')}
 form('Ghi chú','notes','Note');info('Lịch sử','history');info('Hóa đơn','invoice');info('Thanh toán','payments')
 }
 if(k==='payments'){
 if(row.status==='PENDING')run('Xác nhận đã thu tiền','/confirm')
 if(row.status==='PAID')form('Hoàn tiền','refund','Refund')
 info('Lịch sử','history')
 }
 if(k==='translations')add('Các bản dịch liên quan',()=>showData('Bản dịch',k+'/'+encodeURIComponent(row.entityType)+'/'+row.entityId))
 if(k==='promotions'){info('Lượt dùng','usages');info('Thống kê','statistics')}
 if(k==='reviews'){
 run(row.visible?'Ẩn đánh giá':'Hiện đánh giá','/visibility','PATCH',{value:!row.visible})
 form('Phản hồi','reply','Note',row.reply?'PUT':'POST')
 if(row.reply)run('Gỡ phản hồi','/reply','DELETE')
 }
 if(['rooms','properties','media','room-blocks','amenities','translations','room-prices','holiday-surcharges','extra-hour-fees','promotions'].includes(k))run(k==='room-blocks'?'Mở khóa lịch':'Xóa bản ghi','','DELETE')
}
function searchMenu(){
 popup('Tìm chức năng','<input style="width:100%" aria-label="Tìm chức năng" placeholder="Nhập tên mục quản lý…"><div class="picker"></div>')
 const input=panel.querySelector('input')
 const normalize=t=>t.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g,'').replaceAll('đ','d')
 input.oninput=()=>panel.lastChild.innerHTML=Object.keys(sections).filter(k=>normalize(sections[k][0]).includes(normalize(input.value))).map(navLink).join('')||'Chưa tìm thấy chức năng'
 input.oninput();input.focus()
}
async function init(){
 me=await api('/api/auth/me')
 if(me.role!=='ADMIN'){location.replace('/');return}
 $('nav').innerHTML=Object.keys(sections).map(k=>({properties:'<small>Chỗ ở</small>',customers:'<small>Khách hàng</small>',payments:'<small>Tài chính</small>',reports:'<small>Hệ thống</small>'}[k]||'')+navLink(k)).join('')
 $('footer').innerHTML=`<span class="avatar">${esc(me.fullName.slice(0,1).toUpperCase())}</span><div><strong>${esc(me.fullName)}</strong><small>Quản trị viên</small></div><button aria-label="Đăng xuất">${icon('exit')}</button>`
 $('footer button').onclick=async()=>{try{await api('/api/auth/logout',{},'POST');location.replace('/auth/index.html')}catch(e){showError(e)}}
 $('#menu').innerHTML=icon('menu')
 $('#menu').onclick=()=>document.body.classList.add('open')
 $('#shade').onclick=()=>document.body.classList.remove('open')
 $('#search').innerHTML=icon('search')+'<span>Tìm chức năng quản lý…</span><kbd>Ctrl K</kbd>'
 $('#search').onclick=searchMenu
 $('#dates').onclick=()=>datePicker().catch(showError)
 $('#alerts').innerHTML=icon('bell')
 $('#alerts').onclick=()=>showData('Thông báo','/api/notifications').catch(showError)
 $('#quick').innerHTML=icon('plus')
 $('#quick').onclick=()=>picker('Tạo mới',['bookings','rooms','properties','room-blocks','promotions','media'].map(k=>[sections[k][0],()=>editor(k)]))
 $('#close').onclick=()=>dialog.close()
 document.addEventListener('keydown',e=>{
 if(e.key==='Escape')document.body.classList.remove('open')
 if((e.ctrlKey||e.metaKey)&&e.key.toLowerCase()==='k'&&!dialog.open){e.preventDefault();searchMenu()}
 })
 document.addEventListener('click',async e=>{
 const el=e.target.closest('a,button')
 if(!el)return
 try{
 if(el.dataset.insight){
 e.preventDefault();await showData(el.innerText.split('Xem')[0],'dashboard/'+el.dataset.insight,filters())
 }else if(el.dataset.create)await editor(el.dataset.create)
 else if(el.dataset.view!=null)await view(current,records[el.dataset.view])
 else if(el.hash){dialog.close();document.body.classList.remove('open')}
 }catch(err){showError(err)}
 })
 window.onhashchange=()=>{number=0;keyword='';status='';window.scrollTo(0,0);render()}
 render()
}
init().catch(showError)
