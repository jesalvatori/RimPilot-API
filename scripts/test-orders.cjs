// Run with: node scripts/test-orders.cjs
const assert=require('node:assert/strict');
const fs=require('node:fs');
const vm=require('node:vm');
const path=require('node:path');
const q={id:'q-approved',number:'Q-100',status:'Approved',customerId:'c1',vehicle:'2020 Example',
 currency:'USD',items:[{name:'Wheel A',qty:4,unit:100,set:360,cost:50}]};
const db={orders:[],quotes:[q],counters:{}};
const messages=[];
let saved=0;
class MockFormData {
 constructor(form){this.values=form.values;}
 get(k){return this.values[k]??null;}
}
const ctx={
 db,FormData:MockFormData,console,
 toast:m=>messages.push(m),confirm:()=>true,save:()=>saved++,render:()=>{},
 openModal:()=>{},uid:p=>p+'-123',now:()=>new Date().toISOString(),
 quoteById:id=>db.quotes.find(q=>q.id===id),
 customerName:()=> 'Sample Customer',totals:()=>({total:360}),
 // UI helpers are intentionally stubbed; this test verifies logic, not browser layout.
 heading:()=>'',toolbar:()=>'',table:()=>'',badge:()=>'',E:s=>String(s||''),
 options:()=>'',selectField:()=>'',input:()=>'',textArea:()=>'',action:()=>'',dateText:()=>'',money:()=>'',filter:'all',matches:()=>true
};
vm.runInNewContext(fs.readFileSync(path.join(__dirname,'../src/main/resources/static/orders.js'),'utf8'),ctx);
ctx.createOrderFromQuote('q-approved');
assert.equal(db.orders.length,1,'approved quote should create one order');
const o=db.orders[0];
assert.equal(o.payment,'Unpaid');
assert.equal(o.production,'Not requested');
assert.equal(o.delivery,'Not shipped');
assert.equal(o.total,360,'approved quote total should be snapshotted');
assert.equal(o.items[0].qty,4);
assert.equal(o.quoteId,'q-approved');
ctx.createOrderFromQuote('q-approved');
assert.equal(db.orders.length,1,'cannot create duplicate orders from a quote');
assert.equal(ctx.orderStatus(o),'Awaiting payment');
function update(values){
 ctx.updateOrder({dataset:{id:o.id},reportValidity:()=>true,values:{
 payment:o.payment,production:o.production,delivery:o.delivery,
 supplier:o.supplier,carrier:o.carrier,trackingNumber:o.trackingNumber,notes:o.notes,...values
 }});
}
update({production:'Requested'});
assert.equal(o.production,'Not requested','must require supplier');
update({supplier:'Demo supplier',production:'Requested'});
assert.equal(o.production,'Requested');
update({production:'In production'});
assert.equal(o.production,'In production');
update({production:'Finished',delivery:'Delivered'});
assert.equal(o.delivery,'Not shipped','must register shipment before delivery');
update({production:'Finished',delivery:'Shipped',trackingNumber:'TEST-123'});
assert.equal(o.delivery,'Shipped');
assert.equal(ctx.orderStatus(o),'In transit');
update({delivery:'Delivered',payment:'Paid'});
assert.equal(o.delivery,'Delivered');
assert.equal(o.payment,'Paid');
assert.equal(ctx.orderStatus(o),'Delivered');
const beforeComplete=o.history.length;
ctx.completeOrder(o.id);
assert.ok(o.completedAt,'delivered and paid order should be completed');
assert.equal(ctx.orderStatus(o),'Completed');
assert.equal(o.history.length,beforeComplete+1);
update({notes:'Attempt after completion'});
assert.equal(o.notes,'','completed order must be read-only');
assert.ok(saved>=6,'order updates must save');
console.log('Orders tracking checks passed.');
