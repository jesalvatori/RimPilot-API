'use strict';
const ORDER_PAYMENT=['Unpaid','Partially paid','Paid','Refunded'];
const ORDER_PRODUCTION=['Not requested','Requested','In production','Finished'];
const ORDER_DELIVERY=['Not shipped','Shipped','Delivered'];
const ORDER_FILTER=['Awaiting payment','Production pending','In production','Ready to ship','In transit','Delivered','Completed'];
function orderById(id){return (db.orders||[]).find(o=>o.id===id);}
function orderForQuote(id){return (db.orders||[]).find(o=>o.quoteId===id);}
function orderStatus(o){
 if(o.completedAt)return 'Completed';
 if(o.delivery==='Delivered')return 'Delivered';
 if(o.delivery==='Shipped')return 'In transit';
 if(o.production==='Finished')return 'Ready to ship';
 if(o.production==='In production')return 'In production';
 if(o.production==='Requested')return 'Production pending';
 return o.payment==='Paid'?'Production pending':'Awaiting payment';
}
function createOrderFromQuote(id){
 const q=quoteById(id);if(!q||q.status!=='Approved')return toast('Approve a quote before creating an order.');
 const prior=orderForQuote(id);if(prior)return orderView(prior.id);
 db.counters ||= {};
 let number;
 do{db.counters.order=(Number(db.counters.order)||0)+1;number='ORD-'+String(db.counters.order).padStart(3,'0');}
 while(db.orders.some(o=>o.number===number));
 const o={id:uid('order'),number,quoteId:q.id,quoteNumber:q.number,customerId:q.customerId,customerName:customerName(q.customerId),
  vehicle:q.vehicle,currency:q.currency,total:totals(q).total,items:JSON.parse(JSON.stringify(q.items)),
  payment:'Unpaid',production:'Not requested',delivery:'Not shipped',supplier:'',carrier:'',trackingNumber:'',notes:'',
  paidAt:'',productionRequestedAt:'',shippedAt:'',deliveredAt:'',completedAt:'',
  createdAt:now(),updatedAt:now(),history:[{at:now(),event:'Order created from approved '+q.number}]};
 db.orders.unshift(o);save();render();orderView(o.id);toast('Order created. No payment has been confirmed.');
}
function orders(){
 const records=db.orders.filter(o=>(filter==='all'||orderStatus(o)===filter)&&matches(o.number+' '+o.customerName+' '+o.quoteNumber+' '+o.vehicle+' '+o.trackingNumber+' '+o.supplier));
 return heading('Orders','',"<button class='btn btn-primary' data-action='new-order'>New order</button>")+
 "<section class='surface'>"+toolbar(ORDER_FILTER,'Search customer, order or tracking…')+"<div id='results'>"+
 table(['Order','Customer','Quote','Payment','Production','Delivery','Status'],records.map(o=>[
  "<strong>"+E(o.number)+"</strong><div class='muted text-xs'>"+dateText(o.createdAt)+"</div>",
  E(o.customerName)+"<div class='muted text-xs'>"+E(o.vehicle||'')+"</div>",
  E(o.quoteNumber)+"<div class='muted text-xs'>"+money(o.total,o.currency)+"</div>",
  E(o.payment),E(o.production),E(o.delivery),badge(orderStatus(o))
 ]),records.map(o=>({id:o.id,action:'view-order',label:'order '+o.number})))+"</div></section>";
}
function newOrderPicker(){
 const quotes=db.quotes.filter(q=>q.status==='Approved'&&!orderForQuote(q.id));
 let html="<p class='text-sm muted mb-4'>Choose an approved quote. A quote can generate one order.</p>";
 html+=quotes.map(q=>"<button class='surface p-4 w-full text-left mb-2 flex justify-between gap-3' data-action='create-order' data-id='"+E(q.id)+"'><span><strong>"+
 E(q.number)+"</strong><span class='block text-xs muted'>"+E(customerName(q.customerId))+"</span></span><strong>"+money(totals(q).total,q.currency)+"</strong></button>").join('');
 if(!quotes.length)html="<p class='text-sm muted'>No approved quotes without an order. Approve a quote first.</p>";
 openModal('Create order',html);
}
function orderTimeline(o){
 const stages=[['Quote approved',true],['Order created',true],['Payment confirmed',o.payment==='Paid'],
 ['Supplier requested',['Requested','In production','Finished'].includes(o.production)],
 ['In production',['In production','Finished'].includes(o.production)],
 ['Production finished',o.production==='Finished'],['Shipped',['Shipped','Delivered'].includes(o.delivery)],
 ['Delivered',o.delivery==='Delivered'],['Completed',!!o.completedAt]];
 return stages.map(x=>"<div class='flex items-center gap-3 text-sm mb-2'><span class='w-6 h-6 rounded-full grid place-items-center' style='background:"+
 (x[1]?'#dbeafe':'var(--subtle)')+";color:"+(x[1]?'#1d4ed8':'var(--muted)')+"'>"+(x[1]?'✓':'○')+"</span><span>"+
 E(x[0])+"</span></div>").join('');
}
function orderView(id){
 const o=orderById(id);if(!o)return;const closed=!!o.completedAt;
 let html="<div class='flex justify-between items-center mb-5 gap-3'>"+badge(orderStatus(o))+"<span class='text-xs muted'>Created "+dateText(o.createdAt)+"</span></div>";
 html+="<div class='surface p-4 mb-5 text-sm'><div><strong>"+E(o.customerName)+"</strong> · "+E(o.vehicle||'')+"</div><div class='mt-2'>"+
 "Source: <button class='link' data-action='view-quote' data-id='"+E(o.quoteId)+"'>"+E(o.quoteNumber)+"</button> · "+
 money(o.total,o.currency)+"</div><div class='text-xs muted mt-3'>"+E(o.items.map(i=>i.qty+' × '+i.name).join(', '))+"</div></div>";
 html+="<h3 class='section-title mb-3'>Order timeline</h3>"+orderTimeline(o);
 html+="<h3 class='section-title mt-6 mb-3'>Update order</h3><form id='orderForm' data-id='"+E(o.id)+"'><div class='form-grid'>"+
 selectField('Payment status','payment',options(ORDER_PAYMENT,o.payment),closed?'disabled':'')+
 selectField('Production status','production',options(ORDER_PRODUCTION,o.production),closed?'disabled':'')+
 selectField('Delivery status','delivery',options(ORDER_DELIVERY,o.delivery),closed?'disabled':'')+
 input('Supplier','supplier',o.supplier,'text',(closed?'disabled ':'')+'maxlength="160"')+
 input('Carrier','carrier',o.carrier,'text',(closed?'disabled ':'')+'maxlength="120"')+
 input('Tracking number','trackingNumber',o.trackingNumber,'text',(closed?'disabled ':'')+'maxlength="160"')+
 "</div><div class='mt-4'>"+textArea('Internal notes','notes',o.notes,closed?'disabled':'maxlength="1500"')+"</div>"+
 "<p class='text-xs muted mt-3'>Updates are manual. This app does not process payments, order manufacturing or contact carriers.</p>"+
 "<div class='form-actions'>"+(closed?"<span class='muted text-sm'>Completed — read only.</span>":"<button class='btn btn-primary' type='submit'>Save update</button>")+
 ((!closed&&o.payment==='Paid'&&o.delivery==='Delivered')?action('Mark completed','complete-order',id,'check'):'')+
 action('Close','close-modal')+"</div></form>";
 html+="<h3 class='section-title mt-6 mb-3'>Activity history</h3>"+
 (o.history||[]).slice().reverse().map(h=>"<div class='border-l-2 pl-3 mb-3 text-sm' style='border-color:var(--border)'><span class='text-xs muted'>"+
 dateText(h.at)+"</span><div class='whitespace-pre-wrap'>"+E(h.event)+"</div></div>").join('');
 openModal(o.number,html);
}
function updateOrder(form){
 const o=orderById(form.dataset.id);if(!o||o.completedAt)return toast('Order is read-only.');
 if(!form.reportValidity())return;const d=new FormData(form);
 const next={payment:String(d.get('payment')||''),production:String(d.get('production')||''),
 delivery:String(d.get('delivery')||''),supplier:String(d.get('supplier')||'').trim(),carrier:String(d.get('carrier')||'').trim(),
 trackingNumber:String(d.get('trackingNumber')||'').trim(),notes:String(d.get('notes')||'').trim()};
 if(!ORDER_PAYMENT.includes(next.payment)||!ORDER_PRODUCTION.includes(next.production)||!ORDER_DELIVERY.includes(next.delivery))return toast('Invalid status.');
 if(next.production!=='Not requested'&&!next.supplier)return toast('Enter a supplier before requesting production.');
 if(next.delivery!=='Not shipped'&&next.production!=='Finished')return toast('Finish production before shipping.');
 if(next.delivery==='Delivered'&&o.delivery==='Not shipped')return toast('Record shipment before delivery.');
 if(o.delivery==='Delivered'&&next.delivery==='Not shipped')return toast('Cannot reset a delivered order.');
 const labels={payment:'Payment',production:'Production',delivery:'Delivery',supplier:'Supplier',carrier:'Carrier',trackingNumber:'Tracking',notes:'Notes'};
 let changed=false;
 for(const [key,label] of Object.entries(labels)){if(String(o[key]||'')!==next[key]){
  o.history.push({at:now(),event:label+': '+(o[key]||'Not specified')+' → '+(next[key]||'Not specified')});o[key]=next[key];changed=true;
 }}
 if(!changed)return toast('No changes.');
 if(o.payment==='Paid'&&!o.paidAt)o.paidAt=now();
 if(o.production!=='Not requested'&&!o.productionRequestedAt)o.productionRequestedAt=now();
 if(o.delivery==='Shipped'&&!o.shippedAt)o.shippedAt=now();
 if(o.delivery==='Delivered'&&!o.deliveredAt)o.deliveredAt=now();
 o.updatedAt=now();save();render();orderView(o.id);toast('Order updated.');
}
function completeOrder(id){
 const o=orderById(id);if(!o||o.completedAt)return;
 if(o.delivery!=='Delivered'||o.payment!=='Paid')return toast('Confirm full payment and delivery first.');
 if(!confirm('Complete this order? It will become read-only.'))return;
 o.completedAt=now();o.updatedAt=now();o.history.push({at:now(),event:'Order completed after delivery and full payment were confirmed manually.'});
 save();render();orderView(id);toast('Order completed.');
}