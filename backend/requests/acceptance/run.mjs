import { readFileSync, mkdirSync, writeFileSync } from 'node:fs';
import { randomBytes } from 'node:crypto';
import { fileURLToPath } from 'node:url';
import { resolve } from 'node:path';

const spec = JSON.parse(readFileSync(new URL('./contract-paths.json', import.meta.url), 'utf8'));
const [mode = 'normal', arg] = process.argv.slice(2);
if (!['normal','fault','overdue'].includes(mode) || (mode === 'overdue' && !/^[1-9]\d{0,18}$/.test(arg ?? '')) || (mode !== 'overdue' && arg !== undefined)) {
  console.error('Usage: node run.mjs [normal | fault | overdue RECEIVE_ID]'); process.exit(2);
}
const base = 'http://127.0.0.1:8080'; // Local development only.
const runId = Date.now().toString(36) + randomBytes(4).toString('hex');
const tag = `S10-${runId.toUpperCase()}`;
const password = 'CemsDemo!2026'; // Published development fixture password only.
const started = new Date().toISOString();
const results = [], fixtures = {}, successful = new Set(), exercised = new Set();
let stopReason = null;
const enc = encodeURIComponent;
function ensure(condition, label) { if (!condition) throw new Error(label); }
function pathOf(op, params = {}, query = '') {
  ensure(spec[op], 'Unknown contract operation');
  const [method, template] = spec[op];
  return [method, template.replace(/\{(\w+)\}/g, (_, k) => { ensure(params[k] !== undefined, 'Missing path parameter'); return enc(params[k]); }) + (query ? `?${query}` : '')];
}
async function raw(op, token, {params, query, body, headers = {}} = {}) {
  const [method,path] = pathOf(op,params,query);
  const h = {Accept:'application/json',...headers};
  if (token) h.Authorization = `Bearer ${token}`;
  if (body !== undefined) h['Content-Type'] = 'application/json';
  const r = await fetch(base+path,{method,headers:h,body:body === undefined ? undefined : JSON.stringify(body),signal:AbortSignal.timeout(30000),redirect:'error'});
  let json; try { json = await r.json(); } catch { throw new Error(`Non-JSON response, HTTP ${r.status}`); }
  return {status:r.status,code:json?.code,data:json?.data,message:json?.message,headers:r.headers};
}
function record(name, op, expected, actual, ok, detail) {
  results.push({name,op,expected,actual,status:ok?'PASS':'FAIL',...(detail?{detail}:{})});
  console.log(`${ok?'PASS':'FAIL'} ${name}${actual ? ` [${actual}]` : ''}`);
}
function validate(r, expected, check) {
  ensure(r.status===expected[0] && r.code===expected[1], 'HTTP/business code mismatch');
  ensure(typeof r.message==='string', 'Missing message');
  if (r.code===200) ensure(r.message==='success', 'Unexpected success message');
  else if (![42201,42901].includes(r.code)) ensure(r.data===null,'Error data must be null');
  if (check) ensure(check(r.data,r), 'Response invariant failed');
}
async function call(name, op, token, opts={}, expected=[200,200], check) {
  let r;
  try { r=await raw(op,token,opts); exercised.add(op); validate(r,expected,check); if(r.code===200)successful.add(op); record(name,op,expected.join('/'),`${r.status}/${r.code}`,true); return r.data; }
  catch(e) { record(name,op,expected.join('/'),r?`${r.status}/${r.code}`:null,false,e.message); throw e; }
}
async function check(name, fn) {
  try { await fn(); record(name,null,'invariant',null,true); }
  catch(e) { record(name,null,'invariant',null,false,e.message); throw e; }
}
async function race(name, opA, tokenA, optsA, opB, tokenB, optsB, loserCode=40901) {
  let pair;
  await check(name,async()=>{
    // Both requests are issued before either is awaited. Server scheduling is not guaranteed.
    const rr=await Promise.allSettled([raw(opA,tokenA,optsA),raw(opB,tokenB,optsB)]);
    ensure(rr.every(r=>r.status==='fulfilled'),'Concurrent request failed at transport layer');
    const [a,b]=rr.map(r=>r.value); exercised.add(opA);exercised.add(opB);
    pair=[{op:opA,http:a.status,code:a.code},{op:opB,http:b.status,code:b.code}];
    console.log(`  parallel responses: ${a.status}/${a.code} and ${b.status}/${b.code}`);
    const win=r=>[200,201].includes(r.status)&&r.code===200;
    const lose=r=>r.status===409&&r.code===loserCode;
    ensure((win(a)&&lose(b))||(lose(a)&&win(b)),`Race expected one success and one ${loserCode}; got ${a.status}/${a.code}, ${b.status}/${b.code}`);
    successful.add(win(a)?opA:opB);
  });
  results.at(-1).parallelResponses=pair;
}
const id=x=>typeof x==='string'&&/^[1-9]\d*$/.test(x);
const byId=id=>({id});
const state=s=>d=>id(d?.id)&&d.status===s;
const page=d=>Array.isArray(d?.records)&&Number.isInteger(d.total)&&d.total>=0;
const seq=(d,states,field='status')=>Array.isArray(d)&&d.map(x=>x[field]).join(',')===states.join(',');
const audit=async(type,key,token,states)=>call(`${type} audit ${key}`,'aud_01',token,{params:{businessType:type,id:key},query:'page=1&size=100'},[200,200],d=>page(d)&&d.total===states.length&&seq(d.records,states,'toStatus'));
const login=async(username,role,pass=password)=>{
  const d=await call(`Login ${role}`,'auth_02',null,{body:{username,password:pass}},[200,200],(d,r)=>typeof d?.token==='string'&&d.tokenType==='Bearer'&&d.user?.role===role&&id(d.user.id)&&r.headers.get('cache-control')?.includes('no-store'));
  return {token:d.token,user:d.user};
};
const expect=(name,op,t,opts,code)=>call(name,op,t,opts,[Math.floor(code/100),code]);
const act=(name,op,t,key,status,body={})=>call(name,op,t,{params:byId(key),body},[200,200],state(status));
const detail=(op,t,key,test)=>call(`Detail ${op}` ,op,t,{params:byId(key)},[200,200],test);
const receiveBody=(companyId,shelfId,studentId,trackingNo)=>({companyId,shelfId,studentId,trackingNo,address:'Step10 campus test A'});
const sendBody=(companyId,suffix)=>({companyId,senderName:'Step10 sender',senderPhone:'00000000001',senderAddress:'Campus test',recipientName:'Step10 recipient',recipientPhone:'00000000002',recipientAddress:'Test destination',itemDescription:`${tag}-${suffix}`});
async function normal(){
  await call('Health','sys_01',null,{},[200,200],d=>d.status==='UP');
  await expect('Unknown health query','sys_01',null,{query:'unknown=1'},40001);
  await call('Missing token','auth_03',null,{},[401,40102],(_,r)=>r.headers.get('www-authenticate')==='Bearer');
  await expect('Wrong login','auth_02',null,{body:{username:'demo_admin',password:'invalid_test_password'}},40101);
  const A=await login('demo_admin','ADMIN');
  const F=await login('demo_staff01','STAFF');
  const G=await login('demo_staff02','STAFF');
  const O=await login('demo_student02','STUDENT');
  const seedStudent=await login('demo_student01','STUDENT');
  const a=A.token,f=F.token,g=G.token,o=O.token;
  const username=`s10_${runId}`, staffName=`s10f_${runId}`;
  // Dedicated accounts use a random password, never written into the evidence report.
  const fixturePass='S10!'+randomBytes(18).toString('hex');
  const ubody={username,password:fixturePass,displayName:`Step10 ${runId}`};
  await expect('Reject role injection','auth_01',null,{body:{...ubody,role:'ADMIN'}},40001);
  const user=await call('Register student','auth_01',null,{body:ubody},[201,200],d=>id(d.id)&&d.role==='STUDENT');fixtures.studentId=user.id;fixtures.studentUsername=username;
  await expect('Duplicate student','auth_01',null,{body:ubody},40902);
  const S=await login(username,'STUDENT',fixturePass), s=S.token;
  await call('Me','auth_03',s,{},[200,200],d=>d.id===user.id&&!('passwordHash'in d));
  await expect('Invalid token','auth_03','invalid',{},40102);
  await expect('Student user list denied','usr_01',s,{},40301);
  await call('Admin user filter','usr_01',a,{query:`username=${enc(username)}&role=STUDENT&page=1&size=10`},[200,200],d=>page(d)&&d.total===1&&d.records[0].id===user.id);
  const newStaff=await call('Create staff','usr_02',a,{body:{username:staffName,password:fixturePass,displayName:'Step10 staff'}},[201,200],d=>id(d.id)&&d.role==='STAFF');fixtures.staffId=newStaff.id;
  const H=await login(staffName,'STAFF',fixturePass);
  await call('Lookup student','usr_04',f,{query:`username=${enc(username)}`},[200,200],d=>d.id===user.id);
  await call('Disable fixture student','usr_03',a,{params:byId(user.id),body:{enabled:false}},[200,200],d=>d.enabled===false);
  await expect('Existing token disabled','auth_03',s,{},40302);
  await expect('Disabled login','auth_02',null,{body:{username,password:fixturePass}},40101);
  await call('Restore fixture student','usr_03',a,{params:byId(user.id),body:{enabled:true}},[200,200],d=>d.enabled===true);
  const s2=(await login(username,'STUDENT',fixturePass)).token;
  await expect('Protect admin account','usr_03',a,{params:byId(A.user.id),body:{enabled:false}},40901);
  const coCode=`${tag}-CO`, shCode=`${tag}-SH`;
  const co=await call('Create company','co_02',a,{body:{code:coCode,name:'Step10 company'}},[201,200],d=>id(d.id)&&d.enabled===true);fixtures.companyId=co.id;
  const sh=await call('Create shelf','sh_02',a,{body:{code:shCode,name:'Step10 shelf'}},[201,200],d=>id(d.id)&&d.enabled===true);fixtures.shelfId=sh.id;
  await expect('Duplicate company','co_02',a,{body:{code:coCode,name:'duplicate'}},40902);
  await call('Student company list','co_01',s2,{query:`code=${enc(coCode)}`},[200,200],d=>page(d)&&d.total===1);
  await call('Staff shelf list','sh_01',f,{query:`code=${enc(shCode)}`},[200,200],d=>page(d)&&d.total===1);
  await expect('Student shelf denied','sh_01',s2,{},40301);
  await expect('Staff enabled filter denied','co_01',f,{query:'enabled=false'},40301);
  await expect('Numeric ID rejected','rec_03',f,{body:{...receiveBody(co.id,sh.id,user.id,`${tag}-BAD`),companyId:1}},40001);
  const rbody=receiveBody(co.id,sh.id,user.id,`${tag}-R`);
  await call('Disable company','co_04',a,{params:byId(co.id),body:{enabled:false}},[200,200],d=>!d.enabled);
  await expect('Disabled company blocks create','rec_03',f,{body:rbody},40903);
  await call('Restore company','co_04',a,{params:byId(co.id),body:{enabled:true}},[200,200],d=>d.enabled);
  await call('Disable shelf','sh_04',a,{params:byId(sh.id),body:{enabled:false}},[200,200],d=>!d.enabled);
  await expect('Disabled shelf blocks create','rec_03',f,{body:rbody},40903);
  await call('Restore shelf','sh_04',a,{params:byId(sh.id),body:{enabled:true}},[200,200],d=>d.enabled);
  const r=(await call('Receive create','rec_03',f,{body:rbody},[201,200],state('IN_STOCK'))).id;fixtures.receiveId=r;
  await expect('Duplicate receive tracking','rec_03',g,{body:rbody},40902);
  await call('Rename company','co_03',a,{params:byId(co.id),body:{name:'Step10 renamed company'}},[200,200],d=>d.name==='Step10 renamed company');
  await call('Rename shelf','sh_03',a,{params:byId(sh.id),body:{name:'Step10 renamed shelf'}},[200,200],d=>d.name==='Step10 renamed shelf');
  await detail('rec_02',s2,r,d=>d.companyName==='Step10 company'&&d.shelfName==='Step10 shelf'&&!('pickupCode'in d));
  await expect('Receive owner isolation','rec_02',o,{params:byId(r)},40401);
  await call('Receive filter and pagination','rec_01',s2,{query:`trackingNo=${enc(rbody.trackingNo)}&status=IN_STOCK&page=1&size=1`},[200,200],d=>page(d)&&d.total===1&&d.records[0].id===r);
  await expect('Student filter forbidden','rec_01',s2,{query:`studentId=${user.id}`},40301);
  await expect('Duplicate query','rec_01',f,{query:'page=1&page=2'},40001);
  const ebody={receiveOrderId:r,type:'ADDRESS_ERROR',reason:'Step10 wrong address'};
  const e=(await call('Register address exception','exc_03',f,{body:ebody},[201,200],state('OPEN'))).id;fixtures.exceptionId=e;
  await expect('Duplicate active exception','exc_03',g,{body:ebody},40906);
  await expect('Address blocks notification','rec_04',f,{params:byId(r),body:{}},40904);
  await detail('exc_02',s2,e,d=>d.id===e&&!('reason'in d)&&!('openedBy'in d));
  await expect('Exception owner isolation','exc_02',o,{params:byId(e)},40401);
  await call('Exception list','exc_01',s2,{query:`receiveOrderId=${r}`},[200,200],d=>page(d)&&d.total===1);
  await act('Start exception','exc_04',f,e,'PROCESSING');
  await expect('Wrong type reminder','exc_05',f,{params:byId(e),body:{}},40901);
  await expect('Student exception records denied','exc_07',s2,{params:byId(e)},40301);
  await act('Resolve address','exc_06',a,e,'RESOLVED',{newAddress:'Step10 campus test B',resultSummary:'Address corrected',remark:'Step10 internal note'});
  await call('Exception records','exc_07',f,{params:byId(e)},[200,200],d=>page(d)&&d.total===3);
  await call('Exception progress','exc_08',s2,{params:byId(e)},[200,200],d=>seq(d,['OPEN','PROCESSING','RESOLVED']));
  await audit('EXCEPTION',e,a,['OPEN','PROCESSING','RESOLVED']);
  await race('Concurrent notify: one succeeds','rec_04',f,{params:byId(r),body:{}},'rec_04',g,{params:byId(r),body:{}});
  await expect('Not overdue yet','exc_03',f,{body:{receiveOrderId:r,type:'OVERDUE',reason:'Too early'}},40905);
  const notes=await call('Student notification list','msg_01',s2,{query:'size=100'},[200,200],d=>page(d)&&d.records.filter(x=>x.receiveOrderId===r&&x.kind==='FIRST').length===1);
  const note=notes.records.find(x=>x.receiveOrderId===r&&x.kind==='FIRST');
  await expect('Other student cannot read message','msg_02',o,{params:byId(note.id)},40401);
  const read=await call('Read notification','msg_02',s2,{params:byId(note.id)},[200,200],d=>d.id===note.id&&!!d.readAt);
  await call('Read idempotent','msg_02',s2,{params:byId(note.id)},[200,200],d=>d.readAt===read.readAt);
  await expect('Staff cannot see pickup code','rec_05',f,{params:byId(r)},40301);
  const pc=(await call('Pickup code','rec_05',s2,{params:byId(r)},[200,200],(d,res)=>/^\d{6}$/.test(d.pickupCode)&&res.headers.get('cache-control')?.includes('no-store'))).pickupCode;
  const wrong=pc==='000000'?'000001':'000000';
  for(let i=1;i<=4;i++)await call(`Wrong pickup ${i}`,'rec_06',f,{params:byId(r),body:{pickupCode:wrong}},[422,42201],d=>d.remainingAttempts===5-i);
  await call('Fifth wrong pickup locks','rec_06',f,{params:byId(r),body:{pickupCode:wrong}},[429,42901],(d,res)=>d.remainingSeconds>0&&d.remainingSeconds<=600&&Number(res.headers.get('retry-after'))===d.remainingSeconds);
  await call('Correct code still locked','rec_06',f,{params:byId(r),body:{pickupCode:pc}},[429,42901],d=>d.remainingSeconds>0);
  await race('Two unlocked staff compete for pickup','rec_06',g,{params:byId(r),body:{pickupCode:pc}},'rec_06',H.token,{params:byId(r),body:{pickupCode:pc}});
  await detail('rec_02',s2,r,d=>d.status==='PICKED_UP'&&!!d.pickedUpAt);
  await expect('Pickup code invalidated','rec_05',s2,{params:byId(r)},40901);
  await act('Student sign','rec_07',s2,r,'SIGNED');await act('Admin archive','rec_08',a,r,'ARCHIVED');
  const receiveStates=['IN_STOCK','NOTIFIED','PICKED_UP','SIGNED','ARCHIVED'];
  await call('Receive progress','rec_09',s2,{params:byId(r)},[200,200],d=>seq(d,receiveStates));await audit('RECEIVE',r,a,receiveStates);
  await expect('Student audit denied','aud_01',s2,{params:{businessType:'RECEIVE',id:r}},40301);
  const makeSend=async suffix=>(await call(`Send create ${suffix}`,'snd_03',s2,{body:sendBody(co.id,suffix)},[201,200],state('PENDING'))).id;
  const sMain=await makeSend('MAIN');fixtures.sendMainId=sMain;
  await expect('Send owner isolation','snd_02',o,{params:byId(sMain)},40401);
  await expect('Skip dispatch','snd_07',f,{params:byId(sMain),body:{}},40901);
  await race('Concurrent accept: one succeeds','snd_04',f,{params:byId(sMain),body:{}},'snd_04',g,{params:byId(sMain),body:{}});
  await expect('Numeric decimal rejected','snd_05',f,{params:byId(sMain),body:{weightKg:1.25,fee:'8.50'}},40001);
  await act('Verify send','snd_05',f,sMain,'VERIFIED',{weightKg:'1.250',fee:'8.50'});
  const track=`${tag}-S`;
  await act('Collect send','snd_06',f,sMain,'COLLECTED',{trackingNo:track});
  const sDup=await makeSend('DUP');fixtures.sendDuplicateId=sDup;
  await act('Accept second send','snd_04',f,sDup,'ACCEPTED');await act('Verify second send','snd_05',f,sDup,'VERIFIED',{weightKg:'2.000',fee:'0.00'});
  await expect('Duplicate tracking rollback','snd_06',f,{params:byId(sDup),body:{trackingNo:track}},40902);
  await detail('snd_02',s2,sDup,d=>d.status==='VERIFIED'&&d.trackingNo===null&&d.weightKg==='2.000');
  await call('No COLLECT record after failed duplicate','snd_11',f,{params:byId(sDup)},[200,200],d=>page(d)&&d.total===3&&!d.records.some(x=>x.action==='COLLECT'));
  await audit('SEND',sDup,a,['PENDING','ACCEPTED','VERIFIED']);
  await act('Dispatch send','snd_07',f,sMain,'DISPATCHED');
  await call('Send filter','snd_01',s2,{query:`trackingNo=${enc(track)}&status=DISPATCHED`},[200,200],d=>page(d)&&d.total===1&&d.records[0].id===sMain);
  const sendStates=['PENDING','ACCEPTED','VERIFIED','COLLECTED','DISPATCHED'];
  await call('Send progress','snd_10',s2,{params:byId(sMain)},[200,200],d=>seq(d,sendStates));await audit('SEND',sMain,a,sendStates);
  await expect('Student send records denied','snd_11',s2,{params:byId(sMain)},40301);
  const sCancel=await makeSend('CANCEL');fixtures.sendCancelId=sCancel;
  await act('Student cancel','snd_08',s2,sCancel,'CANCELLED',{reason:'Step10 cancel'});
  await expect('Reject verified without return','snd_09',f,{params:byId(sDup),body:{reason:'Step10 reject',physicalReceived:true,parcelReturned:false}},40001);
  await act('Reject verified with return','snd_09',f,sDup,'REJECTED',{reason:'Step10 reject',physicalReceived:true,parcelReturned:true});
  await detail('snd_02',s2,sDup,d=>d.status==='REJECTED'&&d.weightKg==='2.000'&&d.fee==='0.00');
  const sRace=await makeSend('RACE');fixtures.sendRaceId=sRace;
  await race('Concurrent accept vs cancel','snd_04',f,{params:byId(sRace),body:{}},'snd_08',s2,{params:byId(sRace),body:{reason:'Step10 race'}});
  const after=await detail('snd_02',s2,sRace,d=>['ACCEPTED','CANCELLED'].includes(d.status));
  await audit('SEND',sRace,a,['PENDING',after.status]);
  if(after.status==='ACCEPTED')await act('Close race fixture','snd_09',f,sRace,'REJECTED',{reason:'Step10 close',physicalReceived:false,parcelReturned:false});
  // A fresh isolated order for the optional overdue scenario; no seeded order is modified.
  const od=(await call('Prepare overdue fixture','rec_03',f,{body:receiveBody(co.id,sh.id,seedStudent.user.id,`S10-OD-${runId.toUpperCase()}`)},[201,200],state('IN_STOCK'))).id;
  fixtures.overdueReceiveId=od;await act('Notify overdue fixture','rec_04',f,od,'NOTIFIED');
  const q='from=2000-01-01&to=2099-01-01';
  const stats=await call('Statistics overview','stat_01',f,{query:q},[200,200],d=>d.receiveCount>=1&&d.sendApplicationCount>=1&&d.signedOrArchivedCount<=d.receiveCount&&/^\d{1,3}\.\d{2}$/.test(d.signatureRate));
  fixtures.statistics={receiveCount:stats.receiveCount,sendApplicationCount:stats.sendApplicationCount,dispatchedCount:stats.dispatchedCount,overdueCount:stats.overdueCount,pendingSignatureCount:stats.pendingSignatureCount,signedOrArchivedCount:stats.signedOrArchivedCount,signatureRate:stats.signatureRate};
  await call('Distribution','stat_02',a,{query:q},[200,200],d=>seq(d.receive,receiveStates)&&seq(d.send,[...sendStates,'CANCELLED','REJECTED'])&&d.receive.reduce((n,x)=>n+x.count,0)===stats.receiveCount&&d.send.reduce((n,x)=>n+x.count,0)===stats.sendApplicationCount);
  await call('Empty interval','stat_01',f,{query:'from=2099-01-01&to=2099-01-02'},[200,200],d=>d.receiveCount===0&&d.sendApplicationCount===0&&d.signatureRate==='0.00');
  await expect('Student statistics denied','stat_01',s2,{query:q},40301);
  await expect('Invalid date','stat_02',a,{query:'from=2026-02-30&to=2026-03-01'},40001);
  // Disable only temporary accounts after verification (records retained for evidence).
  await call('Disable test staff','usr_03',a,{params:byId(newStaff.id),body:{enabled:false}},[200,200],d=>!d.enabled);
  await call('Disable test student','usr_03',a,{params:byId(user.id),body:{enabled:false}},[200,200],d=>!d.enabled);
}
async function enabledMasters(t){
  const co=await call('Enabled company available','co_01',t,{query:'page=1&size=1'},[200,200],d=>page(d)&&d.records.length===1&&d.records[0].enabled);
  const sh=await call('Enabled shelf available','sh_01',t,{query:'page=1&size=1'},[200,200],d=>page(d)&&d.records.length===1&&d.records[0].enabled);
  return [co.records[0].id,sh.records[0].id];
}
async function fault(){
  const A=await login('demo_admin','ADMIN'), F=await login('demo_staff01','STAFF');
  const a=A.token,f=F.token;
  const username=`s10fault_${runId}`, pass='S10!'+randomBytes(18).toString('hex');
  const user=await call('Register fault fixture student','auth_01',null,{body:{username,password:pass,displayName:'Step10 rollback fixture'}},[201,200],d=>id(d.id));fixtures.studentId=user.id;
  const s=(await login(username,'STUDENT',pass)).token;
  const [co,sh]=await enabledMasters(f);
  const r=(await call('Create fault fixture','rec_03',f,{body:receiveBody(co,sh,user.id,`S10-FAULT-${runId.toUpperCase()}`)},[201,200],state('IN_STOCK'))).id;fixtures.receiveId=r;
  await expect('Injected late failure: notify log insert','rec_04',f,{params:byId(r),body:{}},50001);
  await detail('rec_02',f,r,d=>d.status==='IN_STOCK'&&d.firstNotifiedAt===null);
  await call('Notification insert rolled back','msg_01',s,{},[200,200],d=>page(d)&&d.total===0);
  await audit('RECEIVE',r,a,['IN_STOCK']);
  await call('Disable fault test account','usr_03',a,{params:byId(user.id),body:{enabled:false}},[200,200],d=>!d.enabled);
}
async function overdue(key){
  const A=await login('demo_admin','ADMIN'), F=await login('demo_staff01','STAFF'), S=await login('demo_student01','STUDENT');
  const a=A.token,f=F.token,s=S.token;
  fixtures.overdueReceiveId=key;
  const before=await detail('rec_02',f,key,d=>d.trackingNo.startsWith('S10-OD-')&&d.studentId===S.user.id&&d.status==='NOTIFIED'&&d.overdue===true&&d.activeExceptionTypes.length===0);
  const e=(await call('Register overdue','exc_03',f,{body:{receiveOrderId:key,type:'OVERDUE',reason:'Step10 overdue test'}},[201,200],state('OPEN'))).id;fixtures.overdueExceptionId=e;
  await act('Start overdue','exc_04',f,e,'PROCESSING');
  await act('First overdue reminder','exc_05',f,e,'PROCESSING');
  await act('Second overdue reminder','exc_05',f,e,'PROCESSING');
  await detail('rec_02',f,key,d=>d.firstNotifiedAt===before.firstNotifiedAt&&d.overdue===true);
  await call('Reminder records linked to two distinct notifications','exc_07',f,{params:byId(e)},[200,200],d=>page(d)&&d.total===4&&new Set(d.records.filter(x=>x.action==='REMIND'&&id(x.notificationId)).map(x=>x.notificationId)).size===2);
  const code=(await call('Get overdue fixture code','rec_05',s,{params:byId(key)},[200,200],d=>/^\d{6}$/.test(d.pickupCode))).pickupCode;
  await act('Pickup auto resolves overdue','rec_06',f,key,'PICKED_UP',{pickupCode:code});
  await detail('exc_02',s,e,d=>d.status==='RESOLVED');
  await call('Auto resolution records','exc_07',f,{params:byId(e)},[200,200],d=>page(d)&&d.total===5&&d.records.some(x=>x.action==='AUTO_RESOLVE'));
  await audit('EXCEPTION',e,a,['OPEN','PROCESSING','RESOLVED']);
  await act('Sign overdue fixture','rec_07',s,key,'SIGNED');await act('Archive overdue fixture','rec_08',a,key,'ARCHIVED');
}
try { if(mode==='normal')await normal();else if(mode==='fault')await fault();else await overdue(arg); }
catch(e) { stopReason=e.message; if(!results.some(r=>r.status==='FAIL'))record('Run interrupted',null,'complete',null,false,e.message); }
finally {
  const folder=fileURLToPath(new URL('../../../docs/api-test/results/',import.meta.url));
  mkdirSync(folder,{recursive:true});
  const report={mode,runId,started,finished:new Date().toISOString(),base,tag,passed:results.filter(r=>r.status==='PASS').length,failed:results.filter(r=>r.status==='FAIL').length,complete:stopReason===null,stopReason,fixtures,coverage:{totalContractOperations:Object.keys(spec).length,exercised:[...exercised].sort(),successful:[...successful].sort(),notExercised:Object.keys(spec).filter(k=>!exercised.has(k)),notSuccessful:Object.keys(spec).filter(k=>!successful.has(k))},results};
  const file=resolve(folder,`${mode}-${runId}.json`);writeFileSync(file,JSON.stringify(report,null,2)+'\n');
  console.log(`\nPASS ${report.passed} / FAIL ${report.failed}; exercised ${exercised.size}/49; success ${successful.size}/49`);
  console.log(`Evidence: ${file}`);
  if(fixtures.overdueReceiveId)console.log(`Overdue fixture ID: ${fixtures.overdueReceiveId}`);
  if(stopReason) {console.error('Stopped on first failure; later checks were not executed. No automatic retry.');process.exitCode=1;}
}
