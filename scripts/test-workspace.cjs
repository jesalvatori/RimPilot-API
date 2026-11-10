/* Run with: node scripts/test-workspace.cjs
 * Exercises the standalone workspace's business logic and event handlers.
 * A lightweight DOM adapter is used; this does not replace real-browser QA.
 */
'use strict';
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const source = fs.readFileSync(path.join(__dirname, '../src/main/resources/static/index.html'), 'utf8');
const scripts = [...source.matchAll(/<script(?:\s[^>]*)?>([\s\S]*?)<\/script>/g)].map(m => m[1]).filter(s => s.trim());
scripts.forEach(s => new vm.Script(s));
const appScript = scripts.at(-1);
const storage = new Map();
const nodes = new Map(), handlers = new Map();
function element() {
  const classes = new Set();
  return {
    innerHTML:'', textContent:'', open:false, isConnected:true, hidden:false, value:'',
    classList:{add:x=>classes.add(x),remove:x=>classes.delete(x),contains:x=>classes.has(x),toggle(x,v){if(v??!classes.has(x))classes.add(x);else classes.delete(x);}},
    addEventListener(){}, setAttribute(k,v){this[k]=v;}, getAttribute(k){return this[k];},
    focus(){}, append(){}, remove(){}, replaceChildren(){this.innerHTML='';},
    showModal(){this.open=true;}, close(){this.open=false;}, getClientRects(){return [{}];}
  };
}
function node(s) { if(!nodes.has(s))nodes.set(s,element());return nodes.get(s); }
const document = {
  querySelector:node, querySelectorAll:()=>[], createElement:element,
  documentElement:element(),activeElement:element(),
  addEventListener(type,fn){handlers.set(type,fn);}
};
const context = vm.createContext({
  document,window:{addEventListener(){},print(){}},console,Intl,Date,Math,Number,String,JSON,Array,Object,Set,
  globalThis:{crypto:require('node:crypto').webcrypto},
  location:{hash:''},history:{replaceState(){}},innerWidth:1440,
  matchMedia:()=>({matches:false,addEventListener(){}}),
  localStorage:{getItem:k=>storage.get(k)||null,setItem:(k,v)=>storage.set(k,v)},
  setTimeout(){},confirm:()=>true,
  FormData:class{constructor(form){this.values=form.values;}get(k){return this.values[k]??null;}}
});
const run = code => vm.runInContext(code,context);
// The Orders module is a separate script loaded before index.html's inline workspace.
const ordersScript=fs.readFileSync(path.join(__dirname,'../src/main/resources/static/orders.js'),'utf8');
vm.runInContext(ordersScript,context);
vm.runInContext(appScript,context);
function form(id,values,recordId='') {
  const f={id,values,dataset:{id:recordId},elements:{},reportValidity:()=>true};
  Object.entries(values).forEach(([k,v])=>f.elements[k]={value:String(v),setCustomValidity(){}});
  nodes.set('#'+id,f);return f;
}
function submit(f){handlers.get('submit')({target:f,preventDefault(){}});}
function click(action,id=''){const b={dataset:{action,id}};handlers.get('click')({target:{closest:()=>b}});}
let checks=0;
function test(name,fn){fn();checks++;console.log('PASS',name);}

test('All six sections render and seed metrics match the pipeline',()=>{
  for(const name of ['overview','inquiries','quotes','orders','customers','catalog'])assert.ok(run(`${name}()`).length>200);
  assert.equal(run('db.inquiries.filter(isOpen).length'),3);
  assert.ok(run('overview()').includes('data-filter="Awaiting approval"'));
});
test('Quote starts from customer-provided inquiry details and keeps unknowns blank',()=>{
  form('quoteForm',{customerId:'c1',inquiryId:'i1',freight:0,discount:0});
  run("quoteEditor('','i1')");
  assert.equal(run('quoteDraft.customerId'),'c1');
  assert.equal(run('quoteDraft.vehicle'),'2022 Audi S5 Sportback');
  assert.equal(run('quoteDraft.items[0].name'),'Aero V10');
  assert.equal(run('quoteDraft.items[0].qty'),5);
  assert.ok(run('quoteDraft.items[0].specs').includes('ET32'));
  assert.equal(run('quoteDraft.items[0].finish'),'Satin graphite');
  assert.equal(run('quoteDraft.items[0].unit'),0);
  form('quoteForm',{customerId:'c3',inquiryId:'i3',freight:0,discount:0});
  run("quoteEditor('','i3')");
  assert.equal(run('quoteDraft.items[0].qty'),'');
  assert.equal(run('quoteDraft.items[0].unit'),0);
  assert.equal(run('quoteDraft.items[0].finish'),'Gloss black');
});
test('Selecting real Shopify wheel retains inquiry dimensions, finish and manual prices',()=>{
  const p={handle:'wheel-a',title:'Wheel A',status:'active',
    productUrl:'https://example.com/products/wheel-a',imageUrl:'https://cdn.shopify.com/s/files/1/photo.jpg',
    description:'Public wheel design description',variantsJson:'[{"option1":"20 inches","option2":"Satin black"}]'};
  form('quoteForm',{customerId:'c1',inquiryId:'i1',freight:0,discount:0});
  run("quoteEditor('','i1')");
  run("quoteDraft.items[0].unit=500;quoteDraft.items[0].set=1850;quoteDraft.items[0].cost=260");
  const retained=run('JSON.stringify(quoteDraft.items[0])');
  const merge=run(`overlayStoreWheelOnQuote(${retained},${JSON.stringify(p)})`);
  assert.equal(merge.name,'Wheel A');
  assert.equal(merge.qty,5);
  assert.ok(merge.specs.includes('ET32'));
  assert.equal(merge.finish,'Satin graphite');
  assert.equal(merge.set,1850);
  assert.equal(merge.unit,500);
  assert.equal(merge.cost,260);
  assert.ok(merge.storeImageUrl.includes('cdn.shopify.com'));
  assert.ok(merge.storeVariantOptions.includes('20 inches'));
  const quote={...JSON.parse(run('JSON.stringify(quoteDraft)')),items:[merge],
    customerSnapshot:{name:'Test Customer',email:'test@example.com'},createdAt:'2026-11-09',number:'Q-TST'};
  const html=run(`customerQuoteMarkup(${JSON.stringify(quote)})`);
  assert.ok(html.includes('photo.jpg'));
  assert.ok(html.includes('Public wheel design description'));
  // Variant options remain reference data for the seller, not unselected customer quote specifications.
  assert.ok(!/Supplier cost|Product margin|Internal cost/.test(html));
});
test('Set-of-four pricing handles 1, 4, 5, 8 and 9 wheels',()=>{
  for(const [qty,total] of [[1,420],[4,1550],[5,1970],[8,3100],[9,3520]])assert.equal(run(`lineTotal({qty:${qty},unit:420,set:1550})`),total);
  assert.equal(run('totals(db.quotes[0]).total'),2100);
  assert.equal(run('lineTotal({qty:5,unit:0.1,set:0.3})'),0.4);
});
test('Expired quotes are derived without changing final customer decisions',()=>{
  assert.equal(run('quoteStatus(db.quotes[3])'),'Expired');
  assert.equal(run("quoteStatus({validity:days(-1),status:'Approved'})"),'Approved');
});
test('Create an incomplete inquiry and reuse the same customer by email',()=>{
  submit(form('inquiryForm',{name:'Demo Tester',email:'TESTER@example.com',description:'Five wheels please',status:'auto'}));
  assert.equal(run('db.inquiries[0].status'),'Missing information');
  assert.equal(run('db.customers[0].email'),'tester@example.com');
  const count=run('db.customers.length');
  submit(form('inquiryForm',{name:'Demo Tester',email:'tester@example.com',description:'Updated request',status:'auto'}));
  assert.equal(run('db.customers.length'),count);
  assert.equal(run('db.inquiries[0].customerId===db.inquiries[1].customerId'),true);
});
test('Create a linked quote, preserving an open inquiry and correct totals',()=>{
  const cid=run('db.inquiries[0].customerId'),iid=run('db.inquiries[0].id');
  form('quoteForm',{customerId:cid,inquiryId:iid,vehicle:'2022 Audi S5',currency:'USD',validity:run('days(14)'),status:'Draft',freight:180,discount:50,notes:'Commercial terms'});
  run(`quoteEditor('',${JSON.stringify(iid)})`);
  assert.equal(run('quoteDraft.items[0].name'),'Custom wheel');
  // Original customer inquiry was incomplete, so quantity and quote prices remain unset.
  assert.equal(run('quoteDraft.items[0].qty'),'');
  // Replace the draft custom design with a known manual price catalog item for math checks.
  run('quoteDraft.items=[]');
  click('add-line');
  run('quoteDraft.items[0].qty=5; updateQuoteTotals()');
  assert.ok(node('#quoteTotals').innerHTML.includes('$2,100.00'));
  assert.ok(node('#quoteLines').innerHTML.includes('data-line-field="qty"'));
  submit(nodes.get('#quoteForm'));
  assert.equal(run('db.quotes[0].inquiryId'),iid);
  assert.equal(run('totals(db.quotes[0]).total'),2100);
  assert.equal(run('isOpen(db.inquiries[0])'),true);
});
test('Commercial snapshots resist later catalog edits and omit internal costs',()=>{
  run('db.products[0].unit=999');
  assert.equal(run('db.quotes[0].items[0].unit'),420);
  const markup=run('customerQuoteMarkup(db.quotes[0])');
  assert.ok(markup.includes('1 set of 4 + 1 individual wheel'));
  assert.ok(markup.includes('$2,100.00'));
  assert.ok(!/Supplier cost|Internal cost|Product margin|Northline Forge/.test(markup));
});
test('Manual send, approval request and approval persist without completing inquiry',()=>{
  const qid=run('db.quotes[0].id');
  click('send-quote',qid);assert.equal(run('db.quotes[0].status'),'Sent');
  click('await-quote',qid);assert.equal(run('db.quotes[0].status'),'Awaiting approval');
  click('approve-quote',qid);assert.equal(run('db.quotes[0].status'),'Approved');
  assert.equal(run('isOpen(db.inquiries[0])'),true);
  click('complete-inquiry',run('db.inquiries[0].id'));assert.equal(run('db.inquiries[0].status'),'Completed');
  click('reopen-inquiry',run('db.inquiries[0].id'));assert.equal(run('db.inquiries[0].status'),'New');
});
test('Discount validation rejects an amount above subtotal',()=>{
  run('quoteDraft=JSON.parse(JSON.stringify(db.quotes[0]))');
  const q=JSON.parse(run('JSON.stringify(quoteDraft)'));
  const f=form('quoteForm',{customerId:q.customerId,inquiryId:q.inquiryId,vehicle:q.vehicle,currency:q.currency,validity:q.validity,status:'Draft',freight:0,discount:999999,notes:''});
  f.elements.discount.setCustomValidity=function(message){this.error=message;};
  run('updateQuoteTotals()');
  assert.equal(f.elements.discount.error,'Discount cannot exceed the item subtotal.');
  const count=run('db.quotes.length');submit(f);assert.equal(run('db.quotes.length'),count);
});
test('Untrusted names, requests and quote notes remain escaped',()=>{
  run(`db.customers[0].name='<img src=x onerror=alert(1)>';db.inquiries[0].description='<script>alert(1)</script>';db.quotes[0].notes='<img src=x onerror=alert(1)>'`);
  const html=run('customers()+inquiries()+customerQuoteMarkup(db.quotes[0])');
  assert.ok(!html.includes('<img src=x'));assert.ok(!html.includes('<script>alert'));
  assert.ok(html.includes('&lt;img'));
});
test('Linked customer archive and inquiry deletion preserve quotes',()=>{
  const cid=run('db.inquiries[0].customerId'),iid=run('db.inquiries[0].id'),count=run('db.quotes.length');
  click('remove-customer',cid);assert.equal(run(`customerById(${JSON.stringify(cid)}).archived`),true);
  click('delete-inquiry',iid);assert.equal(run('db.quotes.length'),count);
  assert.equal(run('db.quotes[0].inquiryId'),'');
});
test('Browser storage contains all saved entities and counters',()=>{
  const saved=JSON.parse(storage.get('rimpilot-workspace-v1'));
  assert.equal(saved.version,1);assert.equal(saved.quotes[0].status,'Approved');assert.ok(Array.isArray(saved.orders));
  assert.ok(saved.counters.quote>=6);assert.ok(saved.customers.some(c=>c.archived));
});
console.log(`${checks} checks passed. Real-browser layout and print QA remain separate.`);
