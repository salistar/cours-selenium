// Page d'atelier : les cas particuliers du module 6 (liste, alerte, cadre, onglet, Shadow DOM, fichiers, survol, voile).
const css = `body{font:17px/1.5 system-ui;margin:0;background:#f5f7fa;color:#1c2430}main{max-width:900px;margin:20px auto;padding:0 20px;display:grid;grid-template-columns:1fr 1fr;gap:14px}h1{grid-column:1/3;margin:0}section{background:#fff;border:1px solid #cfd8e3;border-radius:8px;padding:12px 18px}h2{font-size:18px;margin:0 0 8px}button,select,input{font:inherit;padding:7px 12px}iframe{border:1px solid #cfd8e3;width:100%;height:90px}table{border-collapse:collapse;width:100%}td,th{border:1px solid #cfd8e3;padding:4px 8px;text-align:left}.menu ul{display:none;margin:0;padding:6px 18px}.menu:hover ul{display:block}#voile{position:fixed;inset:0;background:#12344dbb;color:#fff;display:none;place-items:center;font-size:28px}`;
const doc = (titre, corps) => `<!doctype html><html lang="fr"><meta charset="utf-8"><title>${titre} | Boutique TP</title><style>${css}</style>${corps}</html>`;

const atelier = doc("Atelier", `<main><h1>Atelier</h1>
<section><h2>Liste déroulante</h2><label for="ville">Ville</label> <select id="ville"><option value="RAB">Rabat</option><option value="FES">Fès</option><option value="MEK">Meknès</option></select></section>
<section><h2>Boîte de dialogue</h2><button id="supprimer">Supprimer</button> <span id="etat">Article présent</span></section>
<section><h2>Cadre</h2><iframe id="paiement" title="Paiement" src="/atelier/paiement"></iframe></section>
<section><h2>Shadow DOM</h2><app-recherche></app-recherche></section>
<section><h2>Nouvel onglet</h2><a href="/atelier/conditions" target="_blank">Conditions de vente</a></section>
<section><h2>Fichiers</h2><input type="file" id="piece"> <span id="nom-piece"></span><p><a href="/atelier/facture.csv" id="facture">Télécharger la facture</a></p></section>
<section class="menu" id="menu"><h2>Menu au survol</h2><p>Mon compte</p><ul><li><a href="#commandes" id="commandes">Mes commandes</a></li></ul></section>
<section><h2>Voile de chargement</h2><button id="calculer">Calculer</button> <button id="commander">Commander</button> <span id="commande"></span></section>
<section style="grid-column:1/3"><h2>Stock</h2><button id="trier">Trier par nom</button><table><thead><tr><th>Produit</th><th>Prix</th><th>Stock</th><th>Action</th></tr></thead><tbody id="lignes"></tbody></table></section>
<div id="voile">Calcul en cours…</div></main>
<script>
const $=id=>document.getElementById(id);
$("supprimer").onclick=()=>{ if(confirm("Supprimer cet article ?")) $("etat").textContent="Article supprimé"; };
$("piece").onchange=e=>$("nom-piece").textContent=e.target.files[0].name;
$("calculer").onclick=()=>{ $("voile").style.display="grid"; setTimeout(()=>$("voile").style.display="none",1200); };
$("commander").onclick=()=>$("commande").textContent="Commande envoyée";
let P=[["Souris","19,90 €",12],["Clavier","49,90 €",5],["Casque","79,50 €",0]];
const voir=()=>$("lignes").innerHTML=P.map(l=>"<tr>"+l.map(c=>"<td>"+c+"</td>").join("")+"<td><button>Modifier</button></td></tr>").join("");
voir(); $("trier").onclick=()=>{ P.sort((a,b)=>a[0].localeCompare(b[0])); voir(); };
customElements.define("app-recherche",class extends HTMLElement{connectedCallback(){const r=this.attachShadow({mode:"open"});r.innerHTML='<input placeholder="Chercher"> <span class="echo"></span>';r.querySelector("input").oninput=e=>r.querySelector(".echo").textContent="Recherche : "+e.target.value;}});
</script>`);
const paiement = doc("Paiement", `<label for="carte">Numéro de carte</label> <input id="carte"><p id="fin"></p><script>document.getElementById("carte").oninput=e=>document.getElementById("fin").textContent=e.target.value.length+" chiffres"</script>`);
const conditions = doc("Conditions", `<main><h1>Conditions de vente</h1><p>Page d'exemple.</p></main>`);

/** Répond et renvoie true si l'adresse appartient à l'atelier. */
export function repondre(chemin, r) {
  const pages = { "/atelier": atelier, "/atelier/paiement": paiement, "/atelier/conditions": conditions };
  if (chemin === "/atelier/facture.csv") {
    r.writeHead(200, { "content-type": "text/csv; charset=utf-8", "content-disposition": 'attachment; filename="facture.csv"' });
    r.end("produit;quantite;total\nClavier;2;99,80\nSouris;1;19,90\n");
    return true;
  }
  if (!pages[chemin]) return false;
  r.writeHead(200, { "content-type": "text/html; charset=utf-8" });
  r.end(pages[chemin]);
  return true;
}
