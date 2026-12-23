# 6. Listes, alertes, cadres, onglets et fichiers
> Traiter les cas particuliers de l'interface et reconnaître les erreurs qu'ils provoquent.

=== titre | Les cas particuliers de l'interface
Module 6 : listes, alertes, cadres, onglets, fichiers
@@ Ici Idriss Kriouile, Tech Lead Automation et QA. Cliquer et écrire, tu sais faire. Mais une vraie application contient des listes, des boîtes de dialogue, des cadres et des fichiers. Chacun a sa petite règle. J'ai préparé une page d'atelier qui les réunit tous, et chaque code de ce module a tourné dessus.

=== image | La page d'atelier
captures/atelier.png
La page /atelier de la boutique, un bloc par cas particulier
@@ Voici cette page. Elle est livrée avec le projet, à l'adresse de la boutique suivie de la barre et du mot atelier. Chaque bloc pose un problème différent.
@@[13,11,73,15] En haut, une liste déroulante, et à droite un bouton qui ouvre une boîte de dialogue du navigateur.
@@[13,27,73,22] Au milieu, un cadre qui contient une autre page, et un composant avec un Shadow DOM.
@@[13,50,73,23] Puis un lien vers un nouvel onglet, un envoi et un téléchargement de fichier.
@@[13,74,73,16] Et en bas, un menu qui apparaît au survol, et un voile de chargement qui bloque les clics.

=== code | La liste déroulante
```java
Select ville = new Select(driver.findElement(By.id("ville")));

ville.selectByVisibleText("Meknès");
assertEquals("Meknès", ville.getFirstSelectedOption().getText());

List<String> choix = ville.getOptions().stream()
    .map(WebElement::getText).toList();
assertEquals(List.of("Rabat", "Fès", "Meknès"), choix);
```
@@ Commençons par la liste déroulante. Selenium fournit une classe faite pour elle, Select.
@@[1] On lui donne l'élément de la page.
@@[3,4] Puis on choisit par le texte visible, comme le ferait une personne. On peut aussi choisir par la valeur cachée ou par la position, mais le texte reste le plus lisible. Et on vérifie que le choix est bien pris en compte.
@@[6-8] On peut lire toutes les options, pour contrôler que la liste est complète. Attention, cette classe marche seulement avec une vraie balise select. Beaucoup de sites modernes fabriquent de fausses listes. Pour elles, on clique, on attend l'option, et on clique dessus.

=== code | La boîte de dialogue
```java
driver.findElement(By.id("supprimer")).click();

Alert boite = attente.until(ExpectedConditions.alertIsPresent());
assertEquals("Supprimer cet article ?", boite.getText());
boite.accept();        // dismiss() pour Annuler

assertEquals("Article supprimé",
    driver.findElement(By.id("etat")).getText());
```
@@ La boîte de dialogue, ensuite. Je parle de celle du navigateur, avec OK et Annuler. Elle ne fait pas partie de la page, donc aucun sélecteur ne la trouve.
@@[3] On attend qu'elle soit présente, et on obtient un objet spécial, Alert.
@@[4,5] On lit son texte, puis on l'accepte. La méthode dismiss correspond au bouton Annuler. Teste les deux chemins : beaucoup de défauts se cachent derrière Annuler.
@@[7,8] Et on vérifie l'effet dans la page. Une fenêtre dessinée par le site, elle, n'est pas une alerte : c'est du HTML normal, et tu la traites avec tes sélecteurs habituels.

=== terminal | Une vraie panne : l'alerte disparue
```console
[INFO] |  +-- [XX] boîte de dialogue acceptée - 6.380 s
[ERROR]   AtelierTest.alerte:62 » Timeout Expected condition failed:
          waiting for alert to be present
          (tried for 5 seconds with 500 milliseconds interval)

# Correction dans Navigateurs.java
# options.enableBiDi();
# options.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.IGNORE);

[INFO]    +-- [OK] boîte de dialogue acceptée - 1.963 s
```
@@ Laisse-moi te montrer une panne qui s'est vraiment produite en préparant ce module. Le code que tu viens de voir est juste, et pourtant le test échouait.
@@[1-4] Le message dit : j'ai attendu une alerte pendant cinq secondes, elle n'est jamais venue. À la main, elle apparaît bien.
@@[6-8] L'explication : notre projet active BiDi. Dans ce mode, avec ce Chrome, la boîte de dialogue était refermée automatiquement, avant que le test ne la voie. En demandant de l'ignorer, on garde la main.
@@[10] Même test, une ligne de réglage en plus : vert en deux secondes. La leçon : quand un code juste échoue, regarde aussi les options du navigateur.

=== schema | Selenium regarde un seul endroit
```mermaid
flowchart LR
  P["Page<br/>principale"] -->|"entrer"| C["Cadre"]
  C -->|"defaultContent"| P
  P -->|"window"| O["Autre onglet"]
  O -->|"window origine"| P
  P -->|"alert"| A["Boîte<br/>de dialogue"]
  A -->|"accept, dismiss"| P
```
@@ Voici l'idée la plus importante de ce module. À un instant donné, Selenium regarde un seul endroit. Ce contexte est la page principale au départ.
@@[C] Pour chercher dans un cadre, il faut y entrer. Et pour revenir, il faut en sortir.
@@[O] Pour un autre onglet, c'est pareil : on change, on travaille, puis on revient.
@@[A] Et une boîte de dialogue bloque tout le reste tant qu'on n'y a pas répondu. Si un élément est visible à l'écran, mais introuvable pour Selenium, demande-toi d'abord où il regarde.

=== code | Le cadre, ou iframe
```java
attente.until(ExpectedConditions
    .frameToBeAvailableAndSwitchToIt(By.id("paiement")));

driver.findElement(By.id("carte")).sendKeys("4242");
assertEquals("4 chiffres",
    driver.findElement(By.id("fin")).getText());

driver.switchTo().defaultContent();
```
@@ Un cadre, iframe en anglais, c'est une page affichée à l'intérieur d'une autre. On en trouve souvent pour les paiements, car le formulaire appartient à un autre site.
@@[1,2] Cette condition fait deux choses d'un coup : elle attend que le cadre soit prêt, et elle y entre.
@@[4-6] À l'intérieur, on travaille normalement.
@@[8] Et on n'oublie pas de revenir à la page principale. Si tu sautes cette ligne, toutes les recherches suivantes échouent, et l'erreur apparaît bien plus loin, là où tu ne la cherches pas.

=== code | Le nouvel onglet
```java
String origine = driver.getWindowHandle();
driver.findElement(By.linkText("Conditions de vente")).click();

attente.until(ExpectedConditions.numberOfWindowsToBe(2));
for (String id : driver.getWindowHandles()) {
    if (!id.equals(origine)) driver.switchTo().window(id);
}
attente.until(ExpectedConditions.titleContains("Conditions"));

driver.close();
driver.switchTo().window(origine);
```
@@ Un lien ouvre un nouvel onglet. Pour une personne, le regard suit. Selenium, lui, reste sur l'ancien.
@@[1,2] On garde donc l'identifiant de l'onglet de départ avant de cliquer.
@@[4-7] On attend qu'il y ait deux fenêtres, puis on passe à celle qui n'est pas la première. Ne compte pas sur l'ordre de la liste, il n'est pas garanti.
@@[8] On attend le bon titre, car l'onglet peut être vide pendant un instant.
@@[10,11] Enfin, close ferme seulement cet onglet, et on revient explicitement à l'origine. Sans ce retour, la commande suivante parle à une fenêtre qui n'existe plus.

=== code | Shadow DOM et survol
```java
// un composant web isolé
SearchContext racine = driver
    .findElement(By.cssSelector("app-recherche")).getShadowRoot();
racine.findElement(By.cssSelector("input")).sendKeys("clavier");

// un menu qui s'ouvre au survol
WebElement menu = driver.findElement(By.id("menu"));
new Actions(driver).moveToElement(menu).perform();
attente.until(ExpectedConditions
    .elementToBeClickable(By.id("commandes"))).click();
```
@@ Deux cas en une diapo. D'abord le Shadow DOM. Certains composants cachent leur contenu dans une bulle isolée du reste de la page. Un sélecteur lancé depuis la page n'y entre pas.
@@[2-4] On trouve le composant, on demande sa racine, puis on cherche à partir d'elle. À l'intérieur, utilise du CSS, pas du XPath.
@@[7,8] Ensuite, le survol. La classe Actions prépare des gestes de souris et de clavier. Attention au dernier mot, perform. Sans lui, les gestes sont préparés, mais jamais exécutés, et aucune erreur ne te prévient.
@@[9,10] On attend que l'entrée du menu soit cliquable, puis on clique.

=== code | Envoyer et recevoir un fichier
```java
// envoyer : le chemin complet va dans le champ
Path piece = Path.of("src/test/resources/connexions-refusees.csv");
driver.findElement(By.id("piece"))
    .sendKeys(piece.toAbsolutePath().toString());

// recevoir : dossier choisi avant d'ouvrir Chrome
options.setExperimentalOption("prefs", Map.of(
    "download.default_directory", dossier.toAbsolutePath().toString(),
    "download.prompt_for_download", false));
// ... puis attendre le fichier après le clic
new WebDriverWait(driver, Duration.ofSeconds(10))
    .until(d -> Files.exists(dossier.resolve("facture.csv")));
```
@@ Les fichiers. Si tu cliques sur Choisir un fichier, une fenêtre de Windows s'ouvre, et Selenium ne peut pas la piloter. Il ne faut donc jamais cliquer dessus.
@@[1-4] À la place, on écrit le chemin complet du fichier directement dans le champ. C'est la même méthode que pour taper du texte.
@@[6-9] Pour recevoir, on choisit le dossier dans les options, avant d'ouvrir le navigateur.
@@[10-12] Après le clic, on attend que le fichier existe. C'est notre propre condition, comme dans le module cinq. Ensuite seulement, on peut l'ouvrir et contrôler son contenu.

=== image | Le voile qui prend le clic
captures/atelier-voile.png
La page pendant le calcul : le voile couvre tout
@@ Dernier cas, et le plus fréquent dans la vraie vie : le voile de chargement. Ici, on a cliqué sur Calculer, et la page est couverte.
@@[58,79,11,9] Le bouton Commander est là, on le devine. Il est visible, il est actif. Pourtant, une personne ne peut pas cliquer dessus, et Selenium non plus.
@@ C'est une bonne chose. Selenium protège l'utilisateur. Certains contournent le problème avec un clic en JavaScript, qui passe à travers le voile. Le test devient vert, mais il ne prouve plus rien. Attends plutôt que le voile disparaisse.

=== terminal | Les messages d'erreur, pour de vrai
```console
ElementClickInterceptedException
   element click intercepted: Element <button id="commander">...</button>
   is not clickable at point (798, 622). Other element would receive the
   click: <div id="voile" style="display: grid;">...</div>
StaleElementReferenceException
   stale element reference: stale element not found in the current frame
ElementNotInteractableException
   element not interactable
UnhandledAlertException
   unexpected alert open: {Alert text : Supprimer cet article ?}
NoSuchWindowException
   no such window: target window already closed
```
@@ Le projet provoque exprès ces erreurs, et voici les vrais messages. Apprends à les reconnaître, tu gagneras un temps fou.
@@[1-4] Clic intercepté : un autre élément recevrait le clic. Et le message te donne même son nom, ici le voile. Tu sais exactement quoi attendre.
@@[5,6] Référence périmée : le tableau a été trié, donc reconstruit. Ton ticket ne vaut plus rien, cherche l'élément à nouveau.
@@[7,8] Élément non utilisable : il existe, mais il est caché. C'est le menu avant le survol.
@@[9-12] Alerte oubliée, et fenêtre déjà fermée : dans les deux cas, tu travailles au mauvais endroit.

=== schema | La vie d'une référence
```mermaid
stateDiagram-v2
  direction LR
  [*] --> Valide : findElement
  Valide --> Périmée : la page reconstruit
  Périmée --> Erreur : getText ou click
  Erreur --> Valide : nouvelle recherche
```
@@ Arrêtons-nous sur la référence périmée, parce qu'elle surprend tout le monde la première fois. Quand tu trouves un élément, ta référence est valide.
@@ Puis la page se reconstruit : on trie un tableau, on filtre une liste. À l'écran, tu vois la même ligne. Mais pour le navigateur, c'est un nouvel élément, et l'ancien n'existe plus. Au prochain geste, c'est l'erreur. Le remède est simple : on cherche à nouveau.

=== code | Chercher au dernier moment
```java
// fragile : la ligne est trouvée avant le tri
WebElement ligne = driver.findElement(LIGNE_CLAVIER);
driver.findElement(By.id("trier")).click();
ligne.getText();          // StaleElementReferenceException

// solide : on garde la description, pas l'élément
driver.findElement(By.id("trier")).click();
driver.findElement(LIGNE_CLAVIER).getText();
```
@@[1-4] En code, voici la version fragile. On garde un élément dans une variable, la page change, et la variable ne vaut plus rien.
@@[6-8] Et voici la version solide. On garde seulement la description, le localisateur, et on cherche juste avant d'agir. Souviens-toi de cette règle, car elle va guider toute l'organisation du code dans le prochain module.

=== tableau | Du message au remède
| Exception | Remède |
|---|---|
| NoSuchElement | bon cadre ? bon onglet ? attente ? |
| ElementClickIntercepted | attendre la fin du voile |
| StaleElementReference | chercher de nouveau |
| ElementNotInteractable | rendre l'élément visible d'abord |
| UnhandledAlert | répondre à l'alerte |
| NoSuchWindow | revenir à l'onglet d'origine |
@@ Je te résume tout cela dans un tableau à garder près de toi.
@@[1] Élément introuvable : avant d'allonger le délai, vérifie le cadre et l'onglet. Attendre plus longtemps au mauvais endroit ne sert à rien.
@@[2,3] Clic intercepté, on attend la fin du voile. Référence périmée, on cherche à nouveau, juste avant d'agir.
@@[4-6] Élément caché, on fait d'abord le geste qui le montre. Alerte, on répond. Fenêtre fermée, on revient à l'origine. Remarque que la solution n'est presque jamais une pause.

=== quiz | Le champ invisible pour Selenium
Le champ « Numéro de carte » est visible à l'écran, mais findElement ne le trouve pas, même après dix secondes. Pourquoi ?
A. Le délai est trop court
B. Le champ est dans un cadre
C. Le champ est désactivé
Réponse : B
@@ Le champ Numéro de carte est bien visible à l'écran. Pourtant, Selenium ne le trouve pas, même après dix secondes d'attente. Pourquoi ? A, le délai est trop court. B, le champ est dans un cadre. C, le champ est désactivé.
@@ Pense au schéma des contextes, et à ce que tu ferais avec la touche F douze.
@@ Réponse B. Dans les outils du navigateur, tu verrais une balise iframe autour du champ. Il faut entrer dans le cadre avant de chercher. Si le champ est visible depuis longtemps, allonger le délai ne changera rien. Et un champ désactivé se trouve très bien, on ne peut simplement pas écrire dedans.

=== exercice | Un parcours complet dans l'atelier
- Choisis Fès dans la liste
- Écris 16 chiffres dans le champ du cadre, puis reviens
- Trie le tableau, puis lis le prix du clavier
- Attention à l'ordre de tes recherches
@@ À ton tour, sur la page d'atelier. Enchaîne trois actions dans un seul test : choisis Fès, remplis le champ dans le cadre, puis trie le tableau et lis le prix du clavier. Il y a deux pièges cachés, et tu les as vus tous les deux.
@@ Mets la vidéo en pause. La solution détaillée est dans le support de cours, avec les explications.

=== points | Résumé du module 6
- Select pour les vraies listes, Alert pour les dialogues
- Entrer dans un cadre ou un onglet, puis en revenir
- Actions finit toujours par perform
- Un clic en JavaScript cache un vrai problème
@@ On résume. Select sert aux vraies listes, et Alert aux boîtes de dialogue du navigateur.
@@ Selenium regarde un seul endroit à la fois. Tu entres, tu travailles, tu reviens. C'était le premier piège de l'exercice. Le second : après le tri, il faut chercher la ligne à nouveau.
@@ Une chaîne de gestes sans perform ne fait rien.
@@ Et on ne force jamais un clic que l'utilisateur ne pourrait pas faire. Tu as maintenant beaucoup d'outils, et ton code commence sûrement à grossir. Dans le module sept, on le range, avec un modèle dont on te parlera souvent en entretien : le Page Object.
