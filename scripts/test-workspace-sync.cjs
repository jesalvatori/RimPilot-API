// Run with node scripts/test-workspace-sync.cjs
// Simulated API exercises initial migration, DB-backed reload and optimistic locking.
// It does NOT replace running the real Java/PostgreSQL integration.
'use strict';
const assert=require('node:assert/strict');
const fs=require('node:fs');
const path=require('node:path');
const vm=require('node:vm');
const html=fs.readFileSync(path.join(__dirname,'../src/main/resources/static/index.html'),'utf8');
const main=[...html.matchAll(/<script(?:\s[^>]*)?>([\s\S]*?)<\/script>/g)].at(-1)[1];
const orders=fs.readFileSync(path.join(__dirname,'../src/main/resources/static/orders.js'),'utf8');
let serverVersion=0,serverWorkspace=null,writes=0;
const storage=new Map;
const fetch=async (url,options={})=>{
 if(url==='/api/workspace'&&(!options.method||options.method==='GET')){
  if(!serverVersion)return{ok:true,status:204};
  return{ok:true,status:200,json:async()=>({version:serverVersion,workspace:serverWorkspace})};
 }
 if(url==='/api/workspace'&&options.method==='PUT'){
  const sent=JSON.parse(options.body);
  if(sent.expectedVersion!==serverVersion)return{ok:false,status:409};
  serverVersion++;serverWorkspace=sent.workspace;writes++;
  return{ok:true,status:200,json:async()=>({version:serverVersion})};
 }
 throw Error('Unexpected API call '+url);
};
function context(){
 const elements=new Map;
 function element(){
  const classes=new Set;
  return{
   innerHTML:'',textContent:'',open:false,isConnected:true,hidden:false,value:'',
   classList:{add:x=>classes.add(x),remove:x=>classes.delete(x),contains:x=>classes.has(x),
    toggle(x,v){if(v??!classes.has(x))classes.add(x);else classes.delete(x)}},
   addEventListener(){},setAttribute(k,v){this[k]=v},getAttribute(k){return this[k]},
   focus(){},append(){},remove(){},replaceChildren(){this.innerHTML=''},
   showModal(){this.open=true},close(){this.open=false},getClientRects(){return [{}]}
  };
 }
 const get=k=>{if(!elements.has(k))elements.set(k,element());return elements.get(k);};
 const document={querySelector:get,querySelectorAll:()=>[],createElement:element,
  documentElement:element(),activeElement:element(),addEventListener(){}};
 const localStorage={
  getItem:k=>storage.get(k)||null,setItem:(k,v)=>storage.set(k,v),removeItem:k=>storage.delete(k)
 };
 const c=vm.createContext({
  document,window:{addEventListener(){},print(){}},console,Intl,Date,Math,Number,String,JSON,Array,Object,Set,
  location:{hash:'',protocol:'http:',href:'http://localhost:8080/index.html'},
  history:{replaceState(){}},innerWidth:1440,
  matchMedia:()=>({matches:false,addEventListener(){}}),localStorage,
  setTimeout(){},confirm:()=>true,fetch,
  globalThis:{crypto:require('node:crypto').webcrypto},
  FormData:class{constructor(form){this.values=form.values;}get(k){return this.values[k]??null;}}
 });
 vm.runInContext(orders,c);vm.runInContext(main,c);
 return {c,get};
}
async function settle(){
 // Allow fetch JSON decoding and save promises to reach their finally blocks.
 for(let i=0;i<10;i++)await new Promise(resolve=>setImmediate(resolve));
}
(async()=>{
 const first=context();await settle();
 assert.equal(serverVersion,1,'first boot seeds PostgreSQL from browser workspace');
 assert.ok(Array.isArray(serverWorkspace.orders));
 assert.equal(first.get('#workspaceSyncStatus').textContent,'Saved to PostgreSQL');
 let qid=vm.runInContext("db.quotes.find(q=>q.status==='Approved').id",first.c);
 vm.runInContext("createOrderFromQuote("+JSON.stringify(qid)+")",first.c);
 await settle();
 assert.equal(serverVersion,2,'creating a new order persists to database');
 assert.equal(serverWorkspace.orders.length,1);
 assert.equal(serverWorkspace.orders[0].quoteId,qid);
 assert.equal(storage.has('rimpilot-workspace-v1-unsynced'),false,'successful writes clear unsynced marker');
 const second=context();await settle();
 assert.equal(vm.runInContext('db.orders.length',second.c),1,'reload restores order from PostgreSQL');
 // Simulate another tab writing a newer version, then a stale user editing.
 serverVersion++;
 vm.runInContext("db.customers[0].name='Stale tab edit';save()",second.c);
 await settle();
 assert.equal(serverVersion,3,'stale local write must not overwrite remote version');
 assert.equal(storage.get('rimpilot-workspace-v1-unsynced'),'true','conflicting edits remain recoverable locally');
 assert.equal(second.get('#workspaceSyncStatus').textContent,'Sync conflict');
 console.log('PASS: first import, PostgreSQL reload, persisted order and conflict handling ('+writes+' accepted writes).');
})().catch(e=>{console.error(e);process.exitCode=1;});
