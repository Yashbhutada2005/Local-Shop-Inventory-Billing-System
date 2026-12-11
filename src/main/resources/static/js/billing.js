const form = document.querySelector('#bill-form');
if (form) {
 const template = form.querySelector('.bill-row').cloneNode(true);
 const search = document.querySelector('#product-search');
 const rows = () => [...form.querySelectorAll('.bill-row')];
 let nextId = 2;
 function total() {
  const subtotal = rows().reduce((sum,row) => sum + Number(row.querySelector('select').selectedOptions[0]?.dataset.price || 0) * Number(row.querySelector('input').value || 0), 0);
  const discount = Math.round(subtotal * Number(document.querySelector('#discount').value || 0)) / 100;
  const taxable = subtotal - discount;
  const tax = Math.round(taxable * Number(document.querySelector('#tax').value || 0)) / 100;
  document.querySelector('#live-total').textContent = new Intl.NumberFormat('en-IN',{style:'currency',currency:'INR'}).format(taxable+tax);
 }
 function addRow() {
  const row=template.cloneNode(true); row.querySelector('select').value=''; row.querySelector('input').value='';
  row.querySelector('label').textContent='Product';
  row.querySelectorAll('[id]').forEach(el => { const old=el.id;el.id=old+'-'+nextId;row.querySelector(`label[for="${old}"]`)?.setAttribute('for',el.id); });nextId++;
  const remove=document.createElement('button');remove.type='button';remove.textContent='Remove';remove.className='remove-row';remove.onclick=()=>{row.remove();total();};row.append(remove);
  document.querySelector('#add-row').before(row);return row;
 }
 document.querySelector('#add-row').addEventListener('click',addRow);form.addEventListener('input',total);form.addEventListener('change',total);
 search.addEventListener('input',()=>{ const q=search.value.toLowerCase();rows().forEach(row=>[...row.querySelector('select').options].forEach(option=>{option.hidden=!!option.value&&!option.textContent.toLowerCase().includes(q);})); });
 search.addEventListener('keydown',event=>{if(event.key!=='Enter')return;event.preventDefault();
  const option=[...template.querySelector('select').options].find(o=>o.dataset.sku?.toLowerCase()===search.value.trim().toLowerCase());
  if(!option){document.querySelector('#scan-status').textContent='No exact SKU found. Select a matching product below.';return;}
  let row=rows().find(r=>!r.querySelector('select').value)||addRow();row.querySelector('select').value=option.value;row.querySelector('input').value=1;
  search.value='';search.dispatchEvent(new Event('input'));document.querySelector('#scan-status').textContent='Product added.';total();
 });
 form.addEventListener('submit',()=>{ rows().forEach(row=>{if(!row.querySelector('select').value&&!row.querySelector('input').value&&rows().length>1)row.remove();}); });
}
