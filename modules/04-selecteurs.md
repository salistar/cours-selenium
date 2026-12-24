# 4. Trouver les éléments : des sélecteurs qui durent
> Choisir un localisateur stable, écrire du CSS et du XPath utiles, et réparer un sélecteur fragile.

=== titre | Des sélecteurs qui durent
Module 4 : CSS, XPath et data-testid
@@ Ici Idriss Kriouile, Tech Lead Automation et QA. Quand des tests cassent à chaque livraison, les sélecteurs sont les premiers suspects. Un bon sélecteur survit à un changement de couleur, de texte ou de mise en page. Voyons comment le choisir.

=== definition | Le localisateur
Localisateur, ou sélecteur
Règle qui désigne un élément de la page. En Java, c'est un objet By.
« L'élément dont l'identifiant est email » s'écrit By.id("email").
@@ Un localisateur, c'est une description. Tu ne donnes pas l'élément à Selenium, tu lui donnes un moyen de le retrouver.
@@ C'est comme indiquer une maison. Tu peux dire : la troisième à gauche après le feu. Ou bien : le douze, rue des Lilas. La première description devient fausse dès qu'on construit une maison de plus. La seconde reste vraie. Avec les sélecteurs, c'est exactement pareil.

=== code | Le HTML de la boutique
```html
<label for="email">E-mail</label>
<input id="email" name="email" type="email" required>

<article class="carte" data-testid="produit">
  <h2>Souris</h2>
  <span>19,90 €</span>
  <button aria-label="Ajouter Souris" data-id="2">Ajouter</button>
</article>

<p>Total : <strong data-testid="total">69,80 €</strong></p>
```
@@ Pour écrire un sélecteur, il faut lire le HTML, le langage qui décrit la page. Voici de vrais morceaux de notre boutique.
@@[2] Le champ e-mail possède un identifiant unique, id. C'est le cas idéal.
@@[4-8] Une carte de produit porte l'attribut data testid. Cet attribut ne sert à rien pour l'utilisateur. L'équipe l'a posé exprès pour les tests.
@@[7] Le bouton a un aria label, un nom lu par les lecteurs d'écran. Tous les boutons affichent Ajouter, mais ce nom là dit lequel est lequel.
@@[10] Et le total a, lui aussi, son repère de test.

=== tableau | Du plus stable au plus fragile
| Repère | Exemple | Avis |
|---|---|---|
| identifiant | #email | excellent s'il est fixe |
| repère de test | [data-testid='total'] | excellent |
| accessibilité | [role='alert'] | très bon |
| nom d'un champ | [name='ville'] | bon |
| texte affiché | //button[.='Payer'] | change avec la langue |
| classe de style | .btn-primary | fragile |
| position | /html/body/div[2]/a | à refuser |
@@ Voici mon ordre de préférence, du plus stable au plus fragile. C'est une règle d'équipe que je recommande d'écrire noir sur blanc.
@@[1,2] En tête, l'identifiant et le repère de test. Ils ne dépendent ni du style, ni de la langue.
@@[3,4] Ensuite, les rôles d'accessibilité et le nom des champs. Un avantage caché : si ton test ne trouve pas le rôle, un lecteur d'écran non plus.
@@[5] Le texte affiché est lisible, mais il change avec une traduction ou une simple reformulation.
@@[6,7] Les classes de style changent à chaque nouveau design. Et la position dans la page est à refuser en revue de code. Un seul bloc ajouté, et tout casse.

=== schema | Choisir en trois questions
```mermaid
flowchart LR
  A["Un id ou un<br/>data-testid ?"] -->|oui| B["L'utiliser"]
  A -->|non| C["Un rôle, un nom,<br/>un aria-label ?"]
  C -->|oui| D["CSS sur<br/>cet attribut"]
  C -->|non| E["Un texte<br/>stable ?"]
  E -->|oui| F["XPath<br/>sur le texte"]
  E -->|non| G["Demander un repère<br/>aux développeurs"]
```
@@ En pratique, pose-toi trois questions, dans l'ordre.
@@[A,B] Y a-t-il un identifiant ou un repère de test ? Si oui, prends-le et arrête-toi là.
@@[C,D] Sinon, un rôle, un nom ou un aria label ? On l'utilise avec un sélecteur CSS.
@@[E,F] Sinon, un texte qui ne change pas ? On passe alors au XPath, qui sait chercher par le texte.
@@[G] Et si rien ne convient, ne bricole pas. Va voir les développeurs, et demande un repère. Ajouter un attribut leur prend une minute. Cela t'évitera des heures de maintenance. C'est aussi ça, le métier de QA.

=== tableau | Le CSS utile en une page
| Sélecteur | Ce qu'il trouve |
|---|---|
| [data-testid='produit'] h2 | un h2 à l'intérieur d'un produit |
| nav > a | un lien enfant direct de nav |
| button[aria-label^='Ajouter'] | commence par Ajouter |
| a[href$='panier'] | finit par panier |
| button:not([disabled]) | un bouton actif |
| article:nth-child(2) | le deuxième enfant |
| article:has(button[disabled]) | la carte au bouton grisé |
@@ Le CSS est connu pour décorer les pages, mais c'est aussi un excellent langage de recherche. Les sept formes que voici couvrent presque tous les besoins.
@@[1,2] Un espace signifie : quelque part à l'intérieur. Un chevron signifie : enfant direct.
@@[3,4] Entre crochets, on teste un attribut. L'accent circonflexe veut dire commence par, et le dollar veut dire finit par.
@@[5,6] On peut aussi exclure, avec not, ou viser un rang.
@@[7] La dernière forme est récente et très pratique. Elle trouve une carte selon ce qu'elle contient : ici, la carte dont le bouton est désactivé. Chez nous, c'est le casque épuisé.

=== terminal | Ces sélecteurs, vérifiés
```console
PS> mvn -ntp test "-Dgroupes.exclus=demo" "-Dtest=LocalisateursTest"
[INFO] ---Localisateurs - 22.55 s
[INFO] +--.--css(String, int, WebDriver) - 11.83 s
[INFO] |  +-- [OK] CSS [data-testid='produit'] : 4 résultat(s) - 1.455 s
[INFO] |  +-- [OK] CSS [data-testid='produit'] h2 : 4 résultat(s) - 1.414 s
[INFO] |  +-- [OK] CSS button[aria-label^='Ajouter'] : 4 résultat(s) - 1.429 s
[INFO] |  +-- [OK] CSS button:not([disabled]) : 3 résultat(s) - 1.462 s
[INFO] |  +-- [OK] CSS article:nth-child(2) h2 : 1 résultat(s) - 1.404 s
[INFO] |  +-- [OK] CSS article:has(button[disabled]) : 1 résultat(s) - 1.483 s
[INFO] |  +-- [OK] CSS nav > a : 3 résultat(s) - 1.693 s
[INFO] |  '-- [OK] CSS a[href$='panier'] : 1 résultat(s) - 1.487 s
```
@@ Je ne te demande pas de me croire. Le projet du cours contient une classe qui vérifie chaque sélecteur sur la vraie page des produits.
@@[4-6] Quatre produits, donc quatre cartes, quatre titres et quatre boutons.
@@[7] Mais seulement trois boutons actifs, puisque le casque est épuisé.
@@[8-11] Et les autres donnent bien le nombre prévu. C'est un bon réflexe : pour un sélecteur, demande-toi toujours combien de résultats tu attends. Pour cliquer, la réponse doit être un, exactement un.

=== terminal | Deux messages à reconnaître
```console
PS> mvn -ntp test "-Dgroupes.exclus=demo" "-Dtest=PannesTest"
NoSuchElementException
   no such element: Unable to locate element:
   {"method":"css selector","selector":"#carte"}

InvalidSelectorException
   invalid selector: An invalid or illegal selector was specified
```
@@ Et quand le sélecteur est mauvais ? Deux messages reviennent sans cesse. Le projet les provoque exprès, dans une classe nommée Pannes Test, pour que tu voies leur vrai visage.
@@[2-4] No such element : le sélecteur est bien écrit, mais il ne correspond à rien en ce moment. Le message répète le sélecteur utilisé. Copie-le dans ton navigateur, tu sauras tout de suite.
@@[6,7] Invalid selector : le sélecteur lui-même est mal écrit. Ici, un XPath a été donné à la place d'un CSS. Attendre plus longtemps ne servira à rien, il faut corriger le texte.

=== points | Essayer un sélecteur sans lancer Java
- Ouvrir la page, puis la touche F12
- Onglet Éléments, puis Ctrl et F
- Coller le sélecteur CSS ou XPath
- Viser « 1 sur 1 »
@@ Inutile de relancer un test pour essayer un sélecteur. Ton navigateur sait le faire tout de suite.
@@ Ouvre la page, puis appuie sur la touche F douze. Les outils de développement s'affichent.
@@ Va dans l'onglet Éléments, et appuie sur Contrôle F, comme pour une recherche.
@@ Colle ton sélecteur. Chrome accepte aussi bien le CSS que le XPath, et il surligne ce qu'il trouve.
@@ Regarde le compteur : tu veux lire un sur un. S'il affiche un sur douze, ton sélecteur est trop large, et Selenium prendrait le premier sans te prévenir.

=== code | XPath : quand le CSS ne suffit plus
```text
//button[normalize-space()='Ajouter']
        un bouton par son texte exact

//h2[normalize-space()='Souris']/following-sibling::button
        le bouton placé après le titre Souris

//tr[td[normalize-space()='Clavier']]//button
        le bouton de la ligne Clavier

//h2[contains(.,'cran')]/ancestor::article
        remonter du titre vers sa carte
```
@@ Le XPath est un autre langage de recherche. Il est plus bavard, mais il sait faire deux choses utiles : chercher par le texte, et remonter dans la page.
@@[1,2] Premier exemple, un bouton par son texte. La fonction normalize space nettoie les espaces en trop. Utilise-la toujours : elle évite des échecs incompréhensibles.
@@[4,5] Deuxième exemple, on part du titre Souris, puis on va vers le bouton placé juste après, au même niveau.
@@[7,8] Le troisième est le plus utile au quotidien. Dans un tableau, je veux le bouton de la ligne qui contient Clavier. Peu importe la place de la ligne.
@@[10,11] Et le dernier remonte, du titre vers la carte qui l'entoure.

=== schema | Se déplacer avec XPath
```mermaid
flowchart TD
  T["table"] --> L["tr<br/>la ligne"]
  L --> A["td Clavier<br/>point de départ"]
  L --> B["td 49,90 €<br/>frère suivant"]
  L --> C["td 5<br/>frère suivant"]
  L --> D["td"]
  D --> E["button Modifier"]
```
@@ Pour bien comprendre, dessinons un tableau. La page est un arbre : la table contient des lignes, et chaque ligne contient des cellules.
@@[A] Tu connais le texte Clavier. C'est ton point de départ, parce que c'est la donnée stable.
@@[L] De là, tu remontes à la ligne.
@@[B,C] Tu peux ensuite lire les cellules voisines : le prix, le stock.
@@[D,E] Ou redescendre jusqu'au bouton. Partir d'une donnée connue, remonter, redescendre : ce mouvement règle presque tous les cas de tableaux. Tu l'essaieras sur la page d'atelier du projet.

=== terminal | Le point qui change tout
```console
# Dans la carte Souris, on cherche un titre h2
#   souris.findElement(By.xpath("//h2"))
#   souris.findElement(By.xpath(".//h2"))

PS> mvn -ntp test "-Dgroupes.exclus=demo" "-Dtest=LocalisateursTest"
Sans point : Clavier
Avec point : Souris
```
@@ Voici un piège qui coûte des heures. J'ai déjà trouvé la carte de la souris, et je cherche un titre à l'intérieur.
@@[2,6] Avec deux barres obliques, sans point, le résultat est Clavier. Pourquoi ? Parce que deux barres repartent du haut de toute la page, même depuis un élément. On obtient donc le premier titre de la page.
@@[3,7] Avec un point devant, la recherche reste dans la carte, et on obtient bien Souris. C'est une vraie sortie du projet. Retiens la règle : dans un élément, le XPath commence par un point.

=== comparaison | CSS ou XPath ?
## CSS d'abord
- Plus court, plus lisible
- Parfait pour les attributs
- Ne cherche pas par le texte
## XPath si besoin
- Cherche par le texte affiché
- Remonte vers un parent
- Illisible quand il devient long
@@ Faut-il choisir un camp ? Non. Les deux ont leur place.
@@[g] Commence par le CSS. Il est plus court, tout le monde le lit, et il est parfait pour les attributs. Sa limite : il ne sait pas chercher par le texte.
@@[d] Prends le XPath quand tu pars d'un texte, ou quand tu dois remonter. La vitesse n'est pas un argument, la différence ne se voit pas dans un test de navigateur. Le vrai critère, c'est la stabilité. Et si ton XPath fait deux lignes, c'est le signe qu'il manque un repère dans la page.

=== code | Le relatif, en dernier recours
```java
import static org.openqa.selenium.support.locators
    .RelativeLocator.with;

// le champ placé sous l'e-mail
WebElement champ = driver.findElement(
    with(By.tagName("input")).below(By.id("email")));

assertEquals("mdp", champ.getDomAttribute("id"));
```
@@ Selenium quatre propose aussi des localisateurs relatifs, basés sur la position à l'écran.
@@[4-6] Ici, je demande le champ placé sous l'e-mail, et j'obtiens celui du mot de passe. Il existe aussi au-dessus, à gauche, à droite, et à proximité.
@@[8] Ça marche, je l'ai vérifié sur la boutique. Mais réfléchis : sur un écran de téléphone, les champs peuvent être placés autrement, et le test change de cible sans prévenir. Garde donc cette solution pour les cas où rien d'autre n'est possible.

=== quiz | Le meilleur sélecteur
Comment viser le bouton Ajouter de la souris ?
A. By.cssSelector(".carte:nth-child(2) button")
B. By.xpath("//button[text()='Ajouter']")
C. By.cssSelector("button[aria-label='Ajouter Souris']")
Réponse : C
@@ Tu veux cliquer sur le bouton Ajouter de la souris. Trois propositions. A, le bouton de la deuxième carte. B, un bouton dont le texte est Ajouter. C, le bouton dont le nom accessible est Ajouter Souris.
@@ Pour chaque réponse, imagine que l'équipe ajoute demain un produit en tête de liste.
@@ La bonne réponse est C. Elle désigne la souris, où qu'elle soit. Avec A, un produit ajouté en tête, et le test achète un clavier. C'est le pire cas : il clique au mauvais endroit sans erreur. Avec B, trois boutons correspondent, et Selenium prend le premier, donc le clavier aussi.

=== exercice | Répare ce sélecteur
- Sélecteur actuel : /html/body/main/div[2]/table/tbody/tr[3]/td[4]/button
- Il vise le bouton Modifier de la ligne Casque
- Donne deux raisons de le refuser
- Écris une version stable
@@ Exercice de revue de code. Un collègue te propose ce sélecteur. Il vise le bouton Modifier sur la ligne du casque. Donne deux raisons de le refuser, puis propose mieux.
@@ Mets la vidéo en pause. Tu peux essayer ta réponse sur la page d'atelier de la boutique, avec la touche F douze.

=== code | La correction
```java
private By boutonModifier(String produit) {
    return By.xpath("//tr[td[normalize-space()='" + produit + "']]"
        + "//button[normalize-space()='Modifier']");
}

driver.findElement(boutonModifier("Casque")).click();
```
@@ Première raison : il casse dès qu'on ajoute un bloc dans la page. Deuxième raison, plus grave : il désigne la troisième ligne, pas le casque. Si on trie le tableau, il modifie un autre produit.
@@[1-4] La version stable part du nom du produit. Et comme on la met dans une petite méthode avec un paramètre, elle sert pour toutes les lignes.
@@[6] L'appel se lit presque comme une phrase. L'erreur fréquente est d'utiliser contient au lieu de égal. Chercher une commande numéro dix trouverait aussi la commande cent trois.

=== points | Résumé du module 4
- Un repère stable avant tout : id ou data-testid
- CSS d'abord, XPath pour le texte et la remontée
- Un clic, un seul résultat attendu
- Dans un élément, le XPath commence par un point
@@ En résumé. Cherche d'abord un repère stable, et demande-le s'il n'existe pas.
@@ Écris en CSS par défaut, et garde le XPath pour chercher un texte ou remonter dans la page.
@@ Compte toujours les résultats. Pour agir, il en faut un seul.
@@ Et n'oublie pas le petit point devant un XPath relatif. Maintenant, tu sais désigner un élément. Mais que se passe-t-il s'il n'est pas encore là quand le test le cherche ? C'est tout le sujet du module cinq, le plus important du cours : les attentes.
