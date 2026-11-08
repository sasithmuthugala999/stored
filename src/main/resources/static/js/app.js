let token = localStorage.getItem('storedToken');
let currentUser = localStorage.getItem('storedUser') || 'Store User';
let products = [], suppliers = [], orders = [], staff = [];
const money = v => 'Rs. ' + Number(v || 0).toLocaleString('en-LK', {minimumFractionDigits:2, maximumFractionDigits:2});
const qs = id => document.getElementById(id);
const authHeaders = () => ({'Content-Type':'application/json', 'Authorization':'Bearer ' + token});

window.onload = () => { if(token){ enterApp(); } };
function scrollToLogin(){ document.getElementById('loginBox').scrollIntoView({behavior:'smooth', block:'center'}); }
async function demoApiStatus(){ const el = document.getElementById('serviceMsg'); try{ const r = await fetch('/api/auth/login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({email:'admin@stored.lk',password:'admin123'})}); el.textContent = r.ok ? 'Service online - API is responding' : 'Service reached - login required'; }catch(e){ el.textContent = 'Service check failed'; } }
async function runApiCheck(){ const box = qs('apiResult'); box.innerHTML='<div class="stream-row"><b>Loading live store feed...</b><span class="stream-tag">Syncing</span></div>'; try{ const [a,b,c,d] = await Promise.all([api('/api/products'),api('/api/suppliers'),api('/api/orders'),api('/api/analytics')]); if(qs('feedProducts')) qs('feedProducts').textContent=a.length; if(qs('feedSuppliers')) qs('feedSuppliers').textContent=b.length; if(qs('feedOrders')) qs('feedOrders').textContent=c.length; if(qs('feedStatus')) qs('feedStatus').textContent='Online'; const topProducts=a.slice(0,3).map(p=>`<div class="stream-row"><div><b>${p.name}</b><span> ${p.category||'Store item'} • Stock ${p.stock}</span></div><span class="stream-tag">Catalogue</span></div>`).join(''); const latestOrders=c.slice(-3).reverse().map(o=>`<div class="stream-row"><div><b>${o.customerName}</b><span> ${o.items.length} item(s) • ${money(o.total)}</span></div><span class="stream-tag">Order</span></div>`).join(''); box.innerHTML = `<div class="stream-row"><div><b>Connection healthy</b><span> Inventory ${money(d.inventoryValue)} • Sales ${money(d.salesValue)}</span></div><span class="stream-tag">Online</span></div>${topProducts}${latestOrders || '<div class="stream-row"><b>No recent orders yet</b><span class="stream-tag">Ready</span></div>'}`; }catch(e){ if(qs('feedStatus')) qs('feedStatus').textContent='Check'; box.innerHTML = `<div class="stream-row"><b>${e.message}</b><span class="stream-tag">Attention</span></div>`; } }
function toast(msg){ qs('toast').textContent = msg; qs('toast').classList.remove('hidden'); setTimeout(()=>qs('toast').classList.add('hidden'),2600); }
function authMsg(msg){ qs('authMsg').textContent = msg; qs('authMsg').classList.remove('hidden'); }
async function api(path, options={}){
  const res = await fetch(path, {...options, headers:{...(options.headers||{}), ...(path.startsWith('/api/auth')?{'Content-Type':'application/json'}:authHeaders())}});
  if(res.status === 204) return null;
  const data = await res.json().catch(()=>({}));
  if(!res.ok) throw new Error(data.message || 'Request failed');
  return data;
}
async function login(){
  try{
    const data = await api('/api/auth/login',{method:'POST', body:JSON.stringify({email:qs('email').value, password:qs('password').value})});
    token=data.token; currentUser=data.fullName; localStorage.setItem('storedToken', token); localStorage.setItem('storedUser', currentUser); enterApp();
  }catch(e){ authMsg(e.message); }
}
async function quickRegister(){
  const stamp = Date.now().toString().slice(-5);
  try{
    const data = await api('/api/auth/register',{method:'POST', body:JSON.stringify({fullName:'New Staff', email:`staff${stamp}@stored.lk`, password:'staff123'})});
    token=data.token; currentUser=data.fullName; localStorage.setItem('storedToken', token); localStorage.setItem('storedUser', currentUser); enterApp();
  }catch(e){ authMsg(e.message); }
}
function enterApp(){ qs('loginScreen').classList.add('hidden'); qs('appScreen').classList.remove('hidden'); qs('greeting').textContent = `Welcome, ${currentUser}`; refreshAll(); }
function logout(){ localStorage.clear(); token=null; location.reload(); }
function showPage(id, btn){ document.querySelectorAll('.page').forEach(p=>p.classList.add('hidden')); qs(id).classList.remove('hidden'); document.querySelectorAll('.nav').forEach(n=>n.classList.remove('active')); if(btn)btn.classList.add('active'); qs('pageTitle').textContent = btn ? btn.textContent : 'Dashboard'; if(id==='api') runApiCheck(); if(id==='staff') loadCashierFocus(); }
async function refreshAll(){
  try{ [products, suppliers, orders, staff] = await Promise.all([api('/api/products'), api('/api/suppliers'), api('/api/orders'), api('/api/staff')]); const stats = await api('/api/analytics'); renderStats(stats); renderProducts(); renderSuppliers(); renderOrders(); renderStaff(); }
  catch(e){ toast(e.message); if(e.message.toLowerCase().includes('token')) logout(); }
}
function renderStats(s){ qs('statProducts').textContent=s.products; qs('statSuppliers').textContent=s.suppliers; qs('statOrders').textContent=s.orders; qs('statLow').textContent=s.lowStock; if(qs('statStaff')) qs('statStaff').textContent=s.staff || staff.length; qs('statInventory').textContent=money(s.inventoryValue); if(qs('statSalesHero')) qs('statSalesHero').textContent=money(s.salesValue); if(qs('snapshot')) qs('snapshot').innerHTML=`<div><span>Inventory value</span><b>${money(s.inventoryValue)}</b></div><div><span>Sales value</span><b>${money(s.salesValue)}</b></div><div><span>Low stock items</span><b>${s.lowStock}</b></div><div><span>Staff accounts</span><b>${s.staff || staff.length}</b></div>`; }
function supplierName(id){ return (suppliers.find(s=>s.id===id)||{}).name || 'Not assigned'; }
function renderProducts(){ const term=(qs('productSearch')?.value||'').toLowerCase(); const list=products.filter(p=>[p.name,p.sku,p.category,supplierName(p.supplierId)].join(' ').toLowerCase().includes(term)); qs('productRows').innerHTML = list.map(p=>`<tr><td>${p.sku||'-'}</td><td><b>${p.name}</b></td><td><span class="pill">${p.category}</span></td><td>${money(p.price)}</td><td class="${p.lowStock?'low':''}">${p.stock}</td><td class="muted">${supplierName(p.supplierId)}</td><td><div class="action"><button onclick='openProductForm(${JSON.stringify(p)})'>Edit</button><button class="danger" onclick="deleteProduct(${p.id})">Delete</button></div></td></tr>`).join('') || '<tr><td colspan="7" class="muted">No products found</td></tr>'; }
function renderSuppliers(){ qs('supplierRows').innerHTML = suppliers.map(s=>`<tr><td><b>${s.name}</b></td><td>${s.contactPerson}</td><td class="muted">${s.email||'-'}</td><td>${s.phone||'-'}</td><td><span class="status">${s.status||'ACTIVE'}</span></td><td><div class="action"><button onclick='openSupplierForm(${JSON.stringify(s)})'>Edit</button><button class="danger" onclick="deleteSupplier(${s.id})">Delete</button></div></td></tr>`).join('') || '<tr><td colspan="6" class="muted">No suppliers found</td></tr>'; }
function renderOrders(){ qs('orderRows').innerHTML = orders.map(o=>`<tr><td>#${o.id}</td><td><b>${o.customerName}</b><div class="muted">${o.customerPhone||''}</div></td><td>${o.items.length} item(s)</td><td><span class="pill">${o.status}</span></td><td>${money(o.total)}</td><td><div class="action"><button onclick="setOrderStatus(${o.id})">Status</button><button class="danger" onclick="deleteOrder(${o.id})">Delete</button></div></td></tr>`).join('') || '<tr><td colspan="6" class="muted">No orders found</td></tr>'; }

function renderStaff(){
  const rows = qs('staffRows');
  if(!rows) return;
  rows.innerHTML = staff.map(s=>`<tr><td><b>${s.employeeCode}</b></td><td>${s.name}</td><td><span class="pill">${s.role}</span></td><td class="muted">${s.phone||'-'}</td><td>${s.shift||'-'}</td><td><span class="status">${s.status||'ACTIVE'}</span></td><td><div class="action"><button onclick='openStaffForm(${JSON.stringify(s)})'>Edit</button><button class="danger" onclick="deleteStaff(${s.id})">Delete</button></div></td></tr>`).join('') || '<tr><td colspan="7" class="muted">No staff accounts found</td></tr>';
}
function openStaffForm(s={}){
  openModal(`<h2>${s.id?'Edit':'Create'} Staff Account</h2><div class="form-grid"><input id="stName" placeholder="Staff name" value="${s.name||''}"><input id="stCode" placeholder="Staff ID / Employee code" value="${s.employeeCode||''}"><select id="stRole"><option ${s.role==='Cashier'?'selected':''}>Cashier</option><option ${s.role==='Shelf Assistant'?'selected':''}>Shelf Assistant</option><option ${s.role==='Store Manager'?'selected':''}>Store Manager</option><option ${s.role==='Stock Keeper'?'selected':''}>Stock Keeper</option></select><input id="stPhone" placeholder="Phone" value="${s.phone||''}"><select id="stShift"><option ${s.shift==='Morning'?'selected':''}>Morning</option><option ${s.shift==='Evening'?'selected':''}>Evening</option><option ${s.shift==='Night'?'selected':''}>Night</option><option ${s.shift==='General'?'selected':''}>General</option></select><select id="stStatus"><option ${s.status==='ACTIVE'?'selected':''}>ACTIVE</option><option ${s.status==='OFF_DUTY'?'selected':''}>OFF_DUTY</option></select></div><button onclick="saveStaff(${s.id||0})">Save Staff</button>`);
}
async function saveStaff(id){
  const body={name:qs('stName').value, employeeCode:qs('stCode').value, role:qs('stRole').value, phone:qs('stPhone').value, shift:qs('stShift').value, status:qs('stStatus').value};
  try{ await api('/api/staff'+(id?`/${id}`:''),{method:id?'PUT':'POST', body:JSON.stringify(body)}); closeModal(); await refreshAll(); toast('Staff account saved'); }catch(e){toast(e.message)}
}
async function deleteStaff(id){ if(confirm('Delete this staff account?')){ try{ await api(`/api/staff/${id}`,{method:'DELETE'}); await refreshAll(); toast('Staff account deleted'); }catch(e){toast(e.message)} } }
async function loadCashierFocus(){
  const box = qs('cashierFocus') || qs('apiResult');
  if(!box) return;
  box.innerHTML = '<div class="focus-card"><b>Preparing counter focus...</b><span>Checking stock, orders and staff activity.</span></div>';
  try{
    const list = await api('/api/analytics/cashier-focus');
    box.innerHTML = list.map(x=>`<div class="focus-card"><b>${x.title}</b><strong>${x.value}</strong><span>${x.note}</span></div>`).join('');
    toast('Cashier focus generated');
  }catch(e){ box.innerHTML = `<div class="focus-card"><b>${e.message}</b><span>Please sign in and try again.</span></div>`; }
}

function closeModal(){ qs('modal').classList.add('hidden'); qs('modalContent').innerHTML=''; }
function openModal(html){ qs('modalContent').innerHTML=html; qs('modal').classList.remove('hidden'); }
function supplierOptions(selected){ return suppliers.map(s=>`<option value="${s.id}" ${s.id===selected?'selected':''}>${s.name}</option>`).join(''); }
function productOptions(){ return products.map(p=>`<option value="${p.id}">${p.name} - ${money(p.price)}</option>`).join(''); }
function openProductForm(p={}){ openModal(`<h2>${p.id?'Edit':'Add'} Product</h2><div class="form-grid"><input id="pName" placeholder="Product name" value="${p.name||''}"><input id="pSku" placeholder="SKU code" value="${p.sku||''}"><input id="pCategory" placeholder="Category" value="${p.category||''}"><input id="pPrice" type="number" placeholder="Price" value="${p.price||''}"><input id="pStock" type="number" placeholder="Stock" value="${p.stock||''}"><input id="pLevel" type="number" placeholder="Reorder level" value="${p.reorderLevel||5}"><select id="pSupplier" class="full"><option value="">Select supplier</option>${supplierOptions(p.supplierId)}</select></div><button onclick="saveProduct(${p.id||0})">Save Product</button>`); }
async function saveProduct(id){ const body={name:qs('pName').value, sku:qs('pSku').value, category:qs('pCategory').value, price:+qs('pPrice').value, stock:+qs('pStock').value, reorderLevel:+qs('pLevel').value, supplierId: qs('pSupplier').value?+qs('pSupplier').value:null}; try{ await api('/api/products'+(id?`/${id}`:''),{method:id?'PUT':'POST', body:JSON.stringify(body)}); closeModal(); await refreshAll(); toast('Product saved'); }catch(e){toast(e.message)} }
async function deleteProduct(id){ if(confirm('Delete this product?')){ try{ await api(`/api/products/${id}`,{method:'DELETE'}); await refreshAll(); toast('Product deleted'); }catch(e){toast(e.message)} } }
function openSupplierForm(s={}){ openModal(`<h2>${s.id?'Edit':'Add'} Supplier</h2><div class="form-grid"><input id="sName" placeholder="Supplier name" value="${s.name||''}"><input id="sPerson" placeholder="Contact person" value="${s.contactPerson||''}"><input id="sEmail" placeholder="Email" value="${s.email||''}"><input id="sPhone" placeholder="Phone" value="${s.phone||''}"><input id="sAddress" class="full" placeholder="Address" value="${s.address||''}"><select id="sStatus" class="full"><option ${s.status==='ACTIVE'?'selected':''}>ACTIVE</option><option ${s.status==='PAUSED'?'selected':''}>PAUSED</option></select></div><button onclick="saveSupplier(${s.id||0})">Save Supplier</button>`); }
async function saveSupplier(id){ const body={name:qs('sName').value, contactPerson:qs('sPerson').value, email:qs('sEmail').value, phone:qs('sPhone').value, address:qs('sAddress').value, status:qs('sStatus').value}; try{ await api('/api/suppliers'+(id?`/${id}`:''),{method:id?'PUT':'POST', body:JSON.stringify(body)}); closeModal(); await refreshAll(); toast('Supplier saved'); }catch(e){toast(e.message)} }
async function deleteSupplier(id){ if(confirm('Delete this supplier?')){ try{ await api(`/api/suppliers/${id}`,{method:'DELETE'}); await refreshAll(); toast('Supplier deleted'); }catch(e){toast(e.message)} } }
function openOrderForm(){ openModal(`<h2>New Order</h2><div class="form-grid"><input id="oCustomer" placeholder="Customer name"><input id="oPhone" placeholder="Customer phone"><select id="oProduct" class="full">${productOptions()}</select><input id="oQty" class="full" type="number" placeholder="Quantity" value="1"></div><button onclick="saveOrder()">Create Order</button>`); }
async function saveOrder(){ const body={customerName:qs('oCustomer').value, customerPhone:qs('oPhone').value, status:'PROCESSING', items:[{productId:+qs('oProduct').value, quantity:+qs('oQty').value}]}; try{ await api('/api/orders',{method:'POST', body:JSON.stringify(body)}); closeModal(); await refreshAll(); toast('Order created'); }catch(e){toast(e.message)} }
async function setOrderStatus(id){ const status = prompt('Status', 'COMPLETED'); if(status){ try{ await api(`/api/orders/${id}/status`,{method:'PATCH', body:JSON.stringify({status})}); await refreshAll(); toast('Order updated'); }catch(e){toast(e.message)} } }
async function deleteOrder(id){ if(confirm('Delete this order?')){ try{ await api(`/api/orders/${id}`,{method:'DELETE'}); await refreshAll(); toast('Order deleted'); }catch(e){toast(e.message)} } }


// Food-store style smooth cursor
(function(){
  const c = document.getElementById('foodCursor');
  const d = document.getElementById('cursorDot');
  if(!c || !d) return;
  let x=0,y=0,tx=0,ty=0;
  window.addEventListener('mousemove', e=>{ tx=e.clientX; ty=e.clientY; d.style.left=tx+'px'; d.style.top=ty+'px'; });
  function loop(){ x += (tx-x)*0.18; y += (ty-y)*0.18; c.style.left=x+'px'; c.style.top=y+'px'; requestAnimationFrame(loop); }
  loop();
  document.querySelectorAll('button,a,input,select').forEach(el=>{
    el.addEventListener('mouseenter',()=>{ c.style.transform='translate(-50%,-50%) scale(1.35) rotate(-10deg)'; c.textContent='🥗'; });
    el.addEventListener('mouseleave',()=>{ c.style.transform='translate(-50%,-50%) scale(1)'; c.textContent='🛒'; });
  });
})();

// Professional scroll interactions: popup navigation + reveal animations
(function(){
  const pubNav = document.querySelector('.public-nav');
  const revealItems = () => document.querySelectorAll('.reveal');
  function updateNav(){ if(pubNav) pubNav.classList.toggle('nav-pop', window.scrollY > 60); }
  const observer = new IntersectionObserver(entries => {
    entries.forEach(entry => { if(entry.isIntersecting) entry.target.classList.add('in-view'); });
  }, {threshold:.14});
  window.addEventListener('scroll', updateNav, {passive:true});
  window.addEventListener('load', () => { updateNav(); revealItems().forEach(el => observer.observe(el)); });
  setTimeout(() => revealItems().forEach(el => observer.observe(el)), 500);
})();

async function loadSmartReorder(){
  const box = qs('reorderList') || qs('apiResult');
  if(!box){ return; }
  box.innerHTML = '<div class="reorder-item"><b>Checking shelf levels...</b><span>Generating smart retail suggestions</span></div>';
  try{
    const list = await api('/api/analytics/reorder-suggestions');
    if(!list.length){
      box.innerHTML = '<div class="reorder-item"><b>Stock looks healthy</b><span>No urgent reorder suggestions right now.</span></div>';
      toast('Smart reorder checked');
      return;
    }
    box.innerHTML = list.map(x => `<div class="reorder-item"><b>${x.productName}</b><span>${x.priority} priority • ${x.currentStock} left • Order ${x.suggestedQuantity} from ${x.supplier}</span></div>`).join('');
    toast('Smart reorder suggestions generated');
  }catch(e){
    box.innerHTML = `<div class="reorder-item"><b>${e.message}</b><span>Please sign in and try again.</span></div>`;
  }
}

// Dark / light mode with professional store theme
function applyTheme(theme){
  document.body.setAttribute('data-theme', theme);
  localStorage.setItem('storedTheme', theme);
  document.querySelectorAll('.themeSymbol').forEach(b=>b.textContent = theme === 'dark' ? '☀️' : '🌙');
}
function toggleTheme(){ applyTheme((document.body.getAttribute('data-theme') || 'light') === 'dark' ? 'light' : 'dark'); }
applyTheme(localStorage.getItem('storedTheme') || 'light');

// Zoho-style navbar: hidden while moving then drops as a compact popup on scroll down
(function(){
  const nav = document.querySelector('.public-nav');
  const topbar = document.querySelector('.topbar');
  const content = document.querySelector('.content');
  let lastY = 0;
  function publicNavMotion(){
    if(!nav) return;
    const y = window.scrollY || 0;
    nav.classList.toggle('nav-drop', y > 90);
    nav.classList.toggle('nav-hidden', y > lastY && y > 180);
    clearTimeout(publicNavMotion.timer);
    publicNavMotion.timer = setTimeout(()=>{ if(y > 90){ nav.classList.remove('nav-hidden'); nav.classList.add('nav-drop'); } }, 240);
    lastY = y;
  }
  function dashboardNavMotion(){
    if(!topbar || !content) return;
    topbar.classList.toggle('topbar-pop', content.scrollTop > 24);
  }
  window.addEventListener('scroll', publicNavMotion, {passive:true});
  content?.addEventListener('scroll', dashboardNavMotion, {passive:true});
  publicNavMotion(); dashboardNavMotion();
})();

async function loadFreshnessPlan(){
  const box = qs('freshnessList') || qs('apiResult');
  if(!box) return;
  box.innerHTML = '<div class="freshness-item"><b>Preparing shelf plan...</b><small>Checking product categories and stock levels.</small></div>';
  try{
    const list = await api('/api/analytics/freshness-plan');
    box.innerHTML = list.map(x => `<div class="freshness-item"><b>${x.productName}</b><span>${x.badge}</span><small>${x.category} • Stock ${x.stock}<br>${x.action}</small></div>`).join('');
    toast('Freshness plan generated');
  }catch(e){
    box.innerHTML = `<div class="freshness-item"><b>${e.message}</b><small>Please sign in and try again.</small></div>`;
  }
}


// Collapsible lockable sidebar
(function(){
  const locked = localStorage.getItem('sidebarLocked') !== 'false';
  document.body.classList.toggle('sidebar-locked', locked);
  document.body.classList.toggle('sidebar-unlocked', !locked);
  const btn = document.getElementById('lockBtn');
  if(btn) btn.textContent = locked ? '🔒' : '🔓';
})();
function toggleSidebarLock(){
  const locked = !document.body.classList.contains('sidebar-locked');
  document.body.classList.toggle('sidebar-locked', locked);
  document.body.classList.toggle('sidebar-unlocked', !locked);
  localStorage.setItem('sidebarLocked', locked ? 'true' : 'false');
  const btn = document.getElementById('lockBtn');
  if(btn) btn.textContent = locked ? '🔒' : '🔓';
}
