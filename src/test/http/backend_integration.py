import urllib.request as web,urllib.error,http.cookiejar,json,os,uuid,datetime as dt,concurrent.futures as cf
BASE='http://127.0.0.1:18089/api'
db=os.environ.get('PGDATABASE')
assert os.environ.get("MUPI_ALLOW_TEST_WRITES")=="yes" and os.environ.get("PGHOST") in ("localhost","127.0.0.1") and db=='mupi_integration' and os.environ['PGPORT']=='56439'
class Client:
 def __init__(self,user=None):
  self.h=web.build_opener(web.HTTPCookieProcessor(http.cookiejar.CookieJar()))
  self.csrf=''
  self.refresh()
  if user:self.do('POST','/auth/login',dict(username=user,password='123456'))
 def refresh(self):self.csrf=self.do('GET','/auth/session')['csrf']
 def send(self,m,url,data=None,key=None):
  headers={'Content-Type':'application/json','X-CSRF-TOKEN':self.csrf}
  if key:headers['Idempotency-Key']=key
  req=web.Request(BASE+url,json.dumps(data).encode() if data is not None else None,headers,method=m)
  try:r=self.h.open(req,timeout=30)
  except urllib.error.HTTPError as e:r=e
  raw=r.read()
  try:j=json.loads(raw)
  except ValueError:j=raw[:100]
  return r.status,j.get('data',j) if isinstance(j,dict) and j.get('success') else j
 def do(self,m,url,data=None,key=None,expect=(200,201,204)):
  code,j=self.send(m,url,data,key)
  assert code in expect,(url,code,str(j)[:300])
  if url in ('/auth/register','/auth/login'):self.refresh()
  return j
 def get(self,url):return self.do('GET',url)
def future():
 return dt.datetime.now(dt.timezone(dt.timedelta(hours=7))).replace(minute=0,second=0,microsecond=0)+dt.timedelta(days=30+uuid.uuid4().int%9000)
def stay(start,room=8,hours=3,kind='THREE_HOURS'):
 return dict(roomId=room,rentalType=kind,checkIn=start.isoformat(),checkOut=(start+dt.timedelta(hours=hours)).isoformat(),guests=2,customerName='Test',phone='0900000000',email='user@example.com')
u=Client('user')
a=Client('admin')

token=uuid.uuid4().hex[:10]
prop=dict(branchId=1,name='Test '+token,slug='prop-'+token,dailyCheckIn='14:00',dailyCheckOut='11:00')
pid=a.do('POST','/admin/properties',prop)['id']
prop['name']='Edit '+token
a.do('PUT',f'/admin/properties/{pid}',prop)
room=dict(propertyId=pid,name='Test '+token,roomCode=token,slug='unit-'+token,maxGuests=3,price3Hours=300000,priceDaily=800000,priceExtraHour=50000,allowDaily=True,allow3Hours=True)
rid=a.do('POST','/admin/rooms',room)['id']
a.do('PUT',f'/admin/rooms/{rid}',room)
assert u.get(f'/rooms/search?propertyId={pid}&guests=2')['totalElements']==1
for url in [f'/admin/rooms/{rid}',f'/admin/properties/{pid}']:
 a.do('DELETE',url)
 a.do('PATCH',url+'/restore')
assert u.send('GET','/admin/rooms')[0]==403
assert u.get('/users/me')['username']=='user'
assert u.do('POST',f'/favorites/rooms/{rid}')['favorite']
assert u.send('POST',f'/favorites/rooms/{rid}')[0]==409
d=future().replace(hour=14)
rate=dict(roomId=rid,name='rate',startDate=str(d.date()),endDate=str(d.date()),priceDaily=810000,daysOfWeek=[d.isoweekday()])
a.do('POST','/admin/room-prices',rate)
assert a.send('POST','/admin/room-prices',rate)[0]==409
a.do('POST','/admin/holiday-surcharges',dict(name='holiday',roomId=rid,startDate=str(d.date()),endDate=str(d.date()),chargeType='FIXED',chargeUnit='PER_DAY',rentalType='DAILY',amount=20000))
now=dt.datetime.now(dt.timezone.utc)
promo=dict(code=token,startsAt=(now-dt.timedelta(days=1)).isoformat(),endsAt=(now+dt.timedelta(days=1)).isoformat(),discountType='PERCENT',discountValue=10,usageLimit=1,roomId=rid)
a.do('POST','/admin/promotions',promo)
body=dict(stay(d,rid,21,'DAILY'),promotionCode=token)
quote=u.do('POST','/pricing/calculate',body)
assert quote['totalAmount']==747000,quote
print('CRUD, permission, favorites, price, voucher OK')
admin=a
key=uuid.uuid4().hex[:6]
assert Client('user@mupihome.test').get('/auth/me')['role']=='CUSTOMER'
user=u.get('/auth/me')['id']
assert a.get(f'/admin/customers/{user}')['id']==user
assert 'passwordHash' not in a.get(f'/admin/customers/{user}')
assert a.get('/admin/media')['totalElements']>=404
assert Client().send('GET','/bookings')[0]==401
assert a.send('GET','/properties/nearby?latitude=21&longitude=105&radius=30')[0]==200
check=future()
one=stay(check,rid)
block=dict(roomId=rid,startAt=one['checkIn'],endAt=one['checkOut'],kind='CLEANING',reason='test')
blockid=a.do('POST','/admin/room-blocks',block)['id']
assert a.get(f'/admin/room-blocks/{blockid}')['id']==blockid
assert u.send('POST','/bookings',one)[0]==409
assert a.send('POST','/admin/room-blocks',block)[0]==409
a.do('DELETE',f'/admin/room-blocks/{blockid}')
booking=u.do('POST','/bookings',one)
assert u.get('/bookings/code/'+booking['bookingCode'])['id']==booking['id']
assert a.send('DELETE',f'/admin/rooms/{rid}')[0]==409
u.do('POST',f"/bookings/{booking['id']}/cancel",dict(reason='test'))
assert u.send('POST','/payments/create',dict(bookingId=booking['id']),'cancelled')[0]==409
a.do('POST','/admin/translations',dict(entityType='ROOM',entityId=rid,languageCode='en',fieldName='name',translatedValue='English studio'))
assert u.get(f'/rooms/{rid}?lang=en')['room']['name']=='English studio'
assert u.get(f'/rooms/{rid}?lang=fr')['room']['name']==room['name']
amenity=a.do('POST','/admin/amenities',dict(name='Test amenity '+key))['id']
a.do('PUT',f'/admin/rooms/{rid}/amenities',dict(ids=[amenity]))
assert u.get(f'/rooms/{rid}/amenities')[0]['id']==amenity
image=a.do('POST',f'/admin/rooms/{rid}/images',dict(mediaId=1))[0]['id']
assert a.send('DELETE','/admin/media/1')[0]==409
a.do('PATCH',f'/admin/rooms/{rid}/images/{image}/cover')
a.do('PUT',f'/admin/rooms/{rid}/images/reorder',dict(ids=[image]))
a.do('DELETE',f'/admin/rooms/{rid}/images/{image}')
for exp in ('revenue','bookings','payments'):
 assert a.get('/admin/reports/'+exp+'/export').startswith(b'\xef\xbb\xbf')
assert a.get('/admin/dashboard/overview')['rooms']>=61
print('Email login, ownership, locks, cancellation, translation, album, CSV OK')
b=stay(future())
bid=u.do('POST','/bookings',b)['id']
p=u.do('POST','/payments/create',dict(bookingId=bid),'abc')
assert p==u.do('POST','/payments/create',dict(bookingId=bid),'abc')
pid=p['id']
assert u.do('POST',f'/dev/payments/{pid}/simulate-failure')['status']=='FAILED'
pid=u.do('POST',f'/payments/{pid}/retry',None,'retry')['id']
assert u.do('POST',f'/dev/payments/{pid}/simulate-success')['status']=='PAID'
assert u.send('POST',f'/dev/payments/{pid}/simulate-success')[0]==409
assert u.get(f'/bookings/{bid}')['status']=='CONFIRMED'
assert a.do('POST',f'/admin/payments/{pid}/refund',dict(amount=1,reason='Test'))['amount']==1
assert a.send('POST',f'/admin/payments/{pid}/refund',dict(amount=p['amount'],reason='Test'))[0]==409
print('Payment + retry + idempotency + refund OK')
import threading,subprocess
def query(sql):
 return subprocess.check_output([os.environ.get('PSQL','psql'),'-X','-v','ON_ERROR_STOP=1','-Atc',sql],text=True).strip()
assert query('select current_database()')=='mupi_integration'
def customer(i):
 c=Client()
 username='tester'+uuid.uuid4().hex[:14]
 c.do('POST','/auth/register',dict(username=username,fullName=username,email=username+'@example.com',password='Test1234',confirmPassword='Test1234'))
 return c
def race(func,clients):
 barrier=threading.Barrier(len(clients))
 def run(c):
  barrier.wait(timeout=15)
  return func(c)
 with cf.ThreadPoolExecutor(len(clients)) as ex:return list(ex.map(run,clients))
with cf.ThreadPoolExecutor(4) as ex:customers=list(ex.map(customer,range(10)))
start=future().replace(hour=23)
body=stay(start)
results=race(lambda c:c.send('POST','/bookings',body),customers)
codes=[r[0] for r in results]
assert codes.count(201)==1 and codes.count(409)==9,codes
win=codes.index(201)
bid=results[win][1]['id']
assert query(f"select count(*) from bookings where room_id=8 and check_in='{start.isoformat()}' and status='PENDING_PAYMENT'")=='1'
assert u.send('GET',f'/bookings/{bid}')[0]==404
print('10 customers:',sorted(codes),'one DB booking, ownership OK')
other=stay(start+dt.timedelta(days=3))
block=dict(roomId=8,startAt=other['checkIn'],endAt=other['checkOut'],kind='MAINTENANCE',reason='test')
codes=sorted(r[0] for r in race(lambda c:c.send('POST','/bookings',other) if c is u else c.send('POST','/admin/room-blocks',block),[u,a]))
assert codes==[201,409],codes
print('Admin vs customer:',codes)
assert u.do('POST','/availability/check',stay(start+dt.timedelta(hours=3)))['available']
assert not u.do('POST','/availability/check',stay(start-dt.timedelta(hours=1)))['available']
q=customers[win]
pay=q.do('POST','/payments/create',dict(bookingId=bid),'expire')['id']
assert query(f"select booking_code from bookings where id={bid}")==q.get(f'/bookings/{bid}')['bookingCode']
query(f"update bookings set hold_expires_at=now()-interval '1 minute' where id={bid}")
assert q.send('POST',f'/dev/payments/{pay}/simulate-success')[0]==409
u.do('POST','/bookings',body)
assert q.get(f'/bookings/{bid}')['status']=='EXPIRED'
print('Expiry + boundary OK')
s=future().replace(hour=16)
body=stay(s,8)
bid=u.do('POST','/bookings',body)['id']
url=f'/admin/bookings/{bid}'
a.do('POST',url+'/change-room',dict(roomId=61))
a.do('POST',url+'/reschedule',dict(checkIn=(s+dt.timedelta(days=1)).isoformat(),checkOut=(s+dt.timedelta(days=1,hours=3)).isoformat()))
assert a.do('POST',url+'/extend',dict(checkOut=(s+dt.timedelta(days=1,hours=4)).isoformat()))['extraHours']==1
pid=u.do('POST','/payments/create',dict(bookingId=bid),'life')['id']
a.do('POST',f'/admin/payments/{pid}/confirm')
assert a.send('POST',url+'/check-in')[0]==409
assert query(f"select booking_code from bookings where id={bid}")==a.get(url)['bookingCode']
query(f"update bookings set check_in=now()-interval '1 hour',check_out=now()+interval '3 hours' where id={bid}")
before=a.get('/admin/dashboard/overview')
a.do('POST',url+'/check-in')
ended=a.do('POST',url+'/check-out')
after=a.get('/admin/dashboard/overview')
assert after['revenue']-before['revenue']==ended['totalAmount'],after
a.do('POST',f'/admin/payments/{pid}/refund',dict(amount=10,reason='test'))
assert a.get('/admin/dashboard/overview')['revenue']==after['revenue']-10
review=dict(bookingId=bid,rating=5,comment='Excellent')
v=u.do('POST','/reviews',review)
assert u.send('POST','/reviews',review)[0]==409
a.do('POST',f"/admin/reviews/{v['id']}/reply",dict(reason='Thanks'))
a.do('PATCH',f"/admin/reviews/{v['id']}/visibility",dict(value=False))
print('Move + reschedule + extend + manual payment + check-in/out + review + net revenue OK')

assert u.get('/auth/me')['role']=='CUSTOMER'
assert a.get('/auth/me')['role']=='ADMIN'
key=uuid.uuid4().hex
promo.update(code=key,roomId=None,usageLimit=1)
a.do('POST','/admin/promotions',promo)
d=future()
coupons=race(lambda c:c.send('POST','/bookings',dict(stay(d,8 if c is u else 61),promotionCode=key)),[u,customers[0]])
assert sorted(x[0] for x in coupons)==[201,409],coupons
for client,(code,result) in zip([u,customers[0]],coupons):
 if code==201:
  client.do('POST',f"/bookings/{result['id']}/cancel",dict(reason='cancel to release coupon'))
  client.do('POST','/bookings',dict(stay(d,8),promotionCode=key))
print('Concurrent promotion reservation and release OK')

import base64
def upload(client,url,field,data,method='POST'):
 boundary='----'+uuid.uuid4().hex
 raw=(f'--{boundary}\r\nContent-Disposition: form-data; name="{field}"; filename="test.png"\r\nContent-Type: image/png\r\n\r\n').encode()+data+f'\r\n--{boundary}--\r\n'.encode()
 r=web.Request(BASE+url,raw,{'Content-Type':'multipart/form-data; boundary='+boundary,'X-CSRF-TOKEN':client.csrf},method=method)
 try:
  resp=client.h.open(r,timeout=10)
  return resp.status,json.load(resp)['data']
 except urllib.error.HTTPError as e:return e.code,e.read()[:120]
image=base64.b64decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=')
assert upload(a,'/admin/media/upload','file',b'invalid')[0]==400
status,entry=upload(a,'/admin/media/upload','file',image)
assert status==200,(status,entry)
assert web.urlopen(BASE[:-4]+entry['imageUrl']).status==200
a.do('DELETE',f"/admin/media/{entry['id']}")
status,profile=upload(u,'/users/me/avatar','file',image,'PATCH')
assert status==200,(status,profile)
assert profile['avatarUrl'].startswith('/uploads/media/')
u.do('DELETE','/users/me/avatar')
print('Upload, invalid image, download, unpublish and avatar OK')
d=future()
res=u.do('POST','/bookings',stay(d,8))
id0=res['id']
pid=u.do('POST','/payments/create',dict(bookingId=id0),'same')['id']
resps=race(lambda client:client.send('POST',f'/dev/payments/{pid}/simulate-success'),[u,u])
assert sorted(r[0] for r in resps)==[200,409],resps
assert query(f"select count(*) from payment_history where status='PAID' and payment_id={pid}")=='1'
print('Concurrent payment confirmation OK')

query("""
do $test$
declare r record;
begin
 select * into strict r from room_schedule where source='bookings' order by source_id desc limit 1;
 begin
  insert into room_blocks(room_id,start_at,end_at,kind,status,reason,created_at)
  values(r.room_id,lower(r.period),upper(r.period),'BLOCKED','ACTIVE','constraint check',now());
  raise exception 'Missing exclusion';
 exception when exclusion_violation then null;
 end;
end
$test$;
""")
assert query("select count(*) from room_schedule a join room_schedule b on a.room_id=b.room_id and a.period && b.period and (a.source,a.source_id)<>(b.source,b.source_id)")=='0'
print('Direct DB exclusion OK')