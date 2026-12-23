// Boutique TP : petit site local pour s'entraîner. Lancer : node server.mjs  puis http://localhost:4300
import { createServer } from "node:http";
import { repondre } from "./atelier.mjs"; // cas particuliers du module 6
const PORT = Number(process.env.PORT ?? 4300);
const produits = [
  { id: 1, nom: "Clavier", prix: 49.9, stock: 5 }, { id: 2, nom: "Souris", prix: 19.9, stock: 12 },
  { id: 3, nom: "Écran", prix: 189, stock: 2 }, { id: 4, nom: "Casque", prix: 79.5, stock: 0 },
];
const css = `body{font:17px/1.5 system-ui;margin:0;background:#f5f7fa;color:#1c2430}header{background:#12344d;color:#fff;padding:14px 24px;display:flex;gap:20px;align-items:center}header a{color:#fff}main{max-width:860px;margin:28px auto;padding:0 20px}.carte{background:#fff;border:1px solid #cfd8e3;border-radius:8px;padding:16px 20px;margin:12px 0;display:flex;align-items:center;gap:18px}.carte h2{font-size:19px;margin:0;flex:1}button{background:#12344d;color:#fff;border:0;border-radius:6px;padding:10px 16px;font:inherit;cursor:pointer}button:disabled{background:#6b7785;cursor:not-allowed}label{display:block;margin:14px 0 4px;font-weight:600}input{font:inherit;padding:9px;border:1px solid #6b7785;border-radius:6px;width:280px}[role=alert]{background:#fde8e6;color:#8c1c13;padding:10px 14px;border-radius:6px}[role=status]{background:#e3f5e8;color:#14532d;padding:10px 14px;border-radius:6px}`;
const page = (titre, corps, js = "") => `<!doctype html><html lang="fr"><meta charset="utf-8"><title>${titre} | Boutique TP</title><style>${css}</style><header><strong>Boutique TP</strong><nav><a href="/">Connexion</a> <a href="/produits">Produits</a> <a href="/panier">Panier (<span data-testid="compteur">0</span>)</a></nav></header><main>${corps}</main><script>const lire=()=>JSON.parse(localStorage.getItem("panier")||"[]");const maj=()=>document.querySelector("[data-testid=compteur]").textContent=lire().reduce((s,l)=>s+l.q,0);maj();${js}</script></html>`;
const connexion = page("Connexion", `<h1>Connexion</h1><div id="message"></div><form><label for="email">E-mail</label><input id="email" name="email" type="email" required><label for="mdp">Mot de passe</label><input id="mdp" name="mdp" type="password" required><p><button>Se connecter</button></p></form><p>Compte d'essai : <code>testeur@example.com</code> / <code>Secret123</code></p>`,
  `document.querySelector("form").onsubmit=async e=>{e.preventDefault();const r=await fetch("/api/connexion",{method:"POST",headers:{"content-type":"application/json"},body:JSON.stringify({email:email.value,mdp:mdp.value})});if(r.ok)location.href="/produits";else message.innerHTML='<p role="alert">E-mail ou mot de passe incorrect.</p>'};`);
const liste = page("Produits", `<h1>Produits</h1><div id="message"></div><label for="q">Rechercher</label><input id="q" type="search"><div id="liste"><p>Chargement…</p></div>`,
  `const euro=n=>n.toFixed(2).replace(".",",")+" €";let P=[];const voir=()=>{const f=P.filter(p=>p.nom.toLowerCase().includes(q.value.toLowerCase()));liste.innerHTML=f.length?f.map(p=>'<article class="carte" data-testid="produit"><h2>'+p.nom+'</h2><span>'+euro(p.prix)+'</span><button aria-label="Ajouter '+p.nom+'" data-id="'+p.id+'" '+(p.stock?'':'disabled')+'>'+(p.stock?'Ajouter':'Épuisé')+'</button></article>').join(""):'<p>Aucun produit trouvé.</p>'};q.oninput=voir;liste.onclick=e=>{const id=+e.target.dataset.id;if(!id)return;const c=lire(),l=c.find(x=>x.id===id);const p=P.find(x=>x.id===id);l?l.q++:c.push({id,nom:p.nom,prix:p.prix,q:1});localStorage.setItem("panier",JSON.stringify(c));maj();message.innerHTML='<p role="status">'+p.nom+' ajouté au panier.</p>'};fetch("/api/produits").then(r=>{if(!r.ok)throw 0;return r.json()}).then(d=>{P=d;voir()}).catch(()=>liste.innerHTML='<p role="alert">Produits indisponibles.</p>');`);
const panier = page("Panier", `<h1>Panier</h1><div id="contenu"></div>`,
  `const euro=n=>n.toFixed(2).replace(".",",")+" €";const dessine=()=>{const c=lire();contenu.innerHTML=c.length?c.map(l=>'<article class="carte" data-testid="ligne"><h2>'+l.nom+' × '+l.q+'</h2><span>'+euro(l.prix*l.q)+'</span></article>').join("")+'<p>Total : <strong data-testid="total">'+euro(c.reduce((s,l)=>s+l.prix*l.q,0))+'</strong></p><button id="vider">Vider le panier</button>':'<p>Votre panier est vide.</p>';const b=document.getElementById("vider");if(b)b.onclick=()=>{localStorage.removeItem("panier");maj();dessine()}};dessine();`);
const html = (r, c, b) => { r.writeHead(c, { "content-type": "text/html; charset=utf-8" }); r.end(b); };
const json = (r, c, b) => { r.writeHead(c, { "content-type": "application/json; charset=utf-8" }); r.end(JSON.stringify(b)); };
createServer(async (q, r) => {
  const u = new URL(q.url, "http://localhost").pathname;
  if (u === "/") return html(r, 200, connexion);
  if (u === "/produits") return html(r, 200, liste);
  if (u === "/panier") return html(r, 200, panier);
  if (u.startsWith("/atelier") && repondre(u, r)) return;
  if (u === "/api/produits" && q.method === "GET") return setTimeout(() => json(r, 200, produits), 400);
  if (u === "/api/connexion" && q.method === "POST") {
    let t = ""; for await (const m of q) t += m;
    try { const d = JSON.parse(t); return d.email === "testeur@example.com" && d.mdp === "Secret123" ? json(r, 200, { ok: true }) : json(r, 401, { erreur: "Identifiants incorrects" }); }
    catch { return json(r, 400, { erreur: "JSON invalide" }); }
  }
  html(r, 404, page("Introuvable", "<h1>Page introuvable</h1>"));
}).listen(PORT, "127.0.0.1", () => console.log(`Boutique TP : http://localhost:${PORT}`));
