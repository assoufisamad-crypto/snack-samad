const MENU=[
{name:"Calamar 100g",price:25,cat:"grill",emoji:"🦑"},
{name:"Crevette 100g",price:30,cat:"grill",emoji:"🍤"},
{name:"Viande hachée 100g",price:20,cat:"grill",emoji:"🥩"},
{name:"Dinde 100g",price:20,cat:"grill",emoji:"🍗"},
{name:"Shawarma dinde 100g",price:20,cat:"grill",emoji:"🌯"},
{name:"Sosis 100g",price:20,cat:"grill",emoji:"🌭"},
{name:"Tortilla simple",price:15,cat:"tortilla",emoji:"🌯",custom:true},
{name:"Tortilla complet",price:20,cat:"tortilla",emoji:"🌯",custom:true},
{name:"Sandwich thon complet",price:20,cat:"sandwich",emoji:"🥪",custom:true,thon:true},
{name:"Tacos normal",price:30,cat:"tacos",emoji:"🌮",custom:true},
{name:"Tacos XL",price:45,cat:"tacos",emoji:"🌮",custom:true},
{name:"Hawai 25cl",price:6,cat:"drink",emoji:"🥤"},
{name:"Sprite 25cl",price:5,cat:"drink",emoji:"🥤"}
];
const SAUCES=["Mayonnaise","Ketchup","Algérienne","Andalouse","Harissa"];
const THON_EXTRAS=["بيض","Fromage Taj","Thone","Frites","Lanchone"];
function readExpenses(){try{const v=JSON.parse(localStorage.getItem("ss_expenses")||"[]");return Array.isArray(v)?v:[]}catch(e){return []}}
function readCart(){try{const v=JSON.parse(localStorage.getItem("ss_cart")||"[]");return Array.isArray(v)?v:[]}catch(e){return []}}
let cart=readCart(),pending=null,filter="all",orders=Number(localStorage.getItem("ss_orders")||0),expenses=readExpenses();
function saveCart(){localStorage.setItem("ss_cart",JSON.stringify(cart))}
function safeText(v){return String(v).replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]))}
const $=id=>document.getElementById(id);
function renderMenu(){ $("products").innerHTML=MENU.filter(p=>filter==="all"||p.cat===filter).map(p=>`<article class="product"><div class="pemoji">${p.emoji}</div><h3>${p.name}</h3><div class="price">${p.price} DH</div><button data-name="${p.name}">زيد للسلة</button></article>`).join("");document.querySelectorAll(".product button").forEach(b=>b.onclick=()=>addProduct(MENU.find(p=>p.name===b.dataset.name)));}
function addProduct(p){if(p.custom){pending=p;showModal(p)}else{cart.push({name:p.name,price:p.price,qty:1,details:[],note:""});renderCart()}}
function showModal(p){$("modalTitle").textContent=p.name;$("itemNote").value="";let h="";if(p.thon){h+=`<div class="optiongroup"><h3>اختيارات Sandwich thon</h3><div class="checks">${THON_EXTRAS.map(x=>`<label><input type="checkbox" value="${x}">${x}</label>`).join("")}</div></div>`}h+=`<div class="optiongroup"><h3>Les sauces</h3><div class="checks">${SAUCES.map(x=>`<label><input type="checkbox" value="${x}">${x}</label>`).join("")}</div></div>`;$("customOptions").innerHTML=h;$("customModal").classList.remove("hidden")}
function closeModal(){$("customModal").classList.add("hidden");pending=null}
function confirmCustom(){if(!pending)return;const choices=[...$("customOptions").querySelectorAll('input:checked')].map(x=>x.value);const note=$("itemNote").value.trim();cart.push({name:pending.name,price:pending.price,qty:1,details:choices,note});closeModal();renderCart()}
function renderCart(){saveCart();let total=0;$("cartCount").textContent=cart.reduce((a,x)=>a+x.qty,0);$("cartItems").innerHTML=cart.length?cart.map((x,i)=>{total+=x.price*x.qty;return `<div class="cartrow"><div><b>${x.name}</b><small>${x.details.join("، ")||"بلا إضافات"} ${x.note?" · "+x.note:""}</small><strong>${x.price*x.qty} DH</strong></div><div class="qty"><button onclick="changeQty(${i},-1)">−</button>${x.qty}<button onclick="changeQty(${i},1)">+</button></div></div>`}).join(""):'<p class="empty">مازال ما زدتي حتى حاجة.</p>';$("total").textContent=total+" DH"}
function changeQty(i,n){cart[i].qty+=n;if(cart[i].qty<=0)cart.splice(i,1);renderCart()}
function sendOrder(){
 if(!cart.length)return alert("زيد شي منتوج للسلة أولا.");
 const name=$("customer").value.trim(),phone=$("phone").value.trim(),type=$("orderType").value,addr=$("address").value.trim();
 if(!name||!phone)return alert("دخل الاسم ورقم الهاتف.");
 if(type==="التوصيل"&&!addr)return alert("دخل عنوان التوصيل.");
 const total=cart.reduce((a,x)=>a+x.price*x.qty,0);
 const lines=["طلب جديد - SNACK SAMAD",`الاسم: ${name}`,`الهاتف: ${phone}`,`النوع: ${type}`];
 if(type==="التوصيل")lines.push(`العنوان: ${addr}`);
 const now=new Date();lines.push(`التاريخ والساعة: ${now.toLocaleDateString("fr-MA")} ${now.toLocaleTimeString("fr-MA",{hour:"2-digit",minute:"2-digit"})}`,`رقم الطلب: ${orders+1}`);
 lines.push("","الطلب:");
 cart.forEach(x=>{
  lines.push(`- ${x.name} × ${x.qty} = ${x.price*x.qty} DH`);
  if(x.details.length)lines.push(`  الاختيارات: ${x.details.join("، ")}`);
  if(x.note)lines.push(`  ملاحظة: ${x.note}`);
 });
 lines.push("",`المجموع: ${total} DH`);
 if($("generalNote").value.trim())lines.push(`ملاحظة عامة: ${$("generalNote").value.trim()}`);
 const url="https://wa.me/212645403945?text="+encodeURIComponent(lines.join("\n"));
 orders++;localStorage.setItem("ss_orders",String(orders));updateAdmin();
 localStorage.removeItem("ss_cart");cart=[];renderCart();window.location.href=url;
}
function updateAdmin(){$("ordersStat").textContent=orders;$("expensesStat").textContent=expenses.reduce((a,x)=>a+x.amount,0)+" DH";$("expenseList").innerHTML=expenses.length?expenses.map(x=>`<p>${safeText(x.desc)}: ${x.amount} DH</p>`).join(""):"<p class=hint>مازال ما تسجلات حتى مصاريف.</p>"}
document.querySelectorAll("#tabs button").forEach(b=>b.onclick=()=>{filter=b.dataset.cat;document.querySelectorAll("#tabs button").forEach(x=>x.classList.toggle("active",x===b));renderMenu()});
$("closeModal").onclick=closeModal;$("confirmCustom").onclick=confirmCustom;$("sendOrder").onclick=sendOrder;$("clearCart").onclick=()=>{cart=[];renderCart()};$("cartJump").onclick=()=>$("order").scrollIntoView({behavior:"smooth"});$("orderType").onchange=()=> $("addressWrap").classList.toggle("hidden",$("orderType").value!=="التوصيل");
$("login").onclick=()=>{if($("adminPass").value==="Snack samad 2026"){$("loginArea").classList.add("hidden");$("adminPanel").classList.remove("hidden");updateAdmin()}else alert("كلمة السر غير صحيحة")};
$("logout").onclick=()=>{$("adminPanel").classList.add("hidden");$("loginArea").classList.remove("hidden");$("adminPass").value=""};
$("addExpense").onclick=()=>{let amount=Number($("expenseAmount").value),desc=$("expenseDesc").value.trim();if(amount<=0||!desc)return alert("دخل المبلغ والوصف.");expenses.push({amount,desc});localStorage.setItem("ss_expenses",JSON.stringify(expenses));$("expenseAmount").value="";$("expenseDesc").value="";updateAdmin()};
function updateClock(){const el=$("clockNow");if(el)el.textContent=new Date().toLocaleString("fr-MA",{dateStyle:"short",timeStyle:"short"})}
updateClock();setInterval(updateClock,30000);
renderMenu();renderCart();