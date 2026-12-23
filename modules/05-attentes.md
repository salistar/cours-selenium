# 5. Attendre au bon moment, sans pause fixe
> Remplacer chaque pause fixe par une attente sur un état, choisir la bonne condition et éviter les délais cachés.

=== titre | Attendre au bon moment
Module 5 : la fin des pauses fixes
@@ Ici Idriss Kriouile, Tech Lead Automation et QA. Si tu ne devais retenir qu'un module de ce cours, ce serait celui-ci. La plupart des tests qui réussissent un jour et échouent le lendemain ont un problème d'attente. Et la solution tient en une phrase : on attend un état, jamais une durée.

=== schema | Deux rythmes différents
```mermaid
sequenceDiagram
  participant T as Test
  participant P as Page
  participant S as Serveur
  T->>P: ouvrir les produits
  P-->>T: page chargée
  P->>S: demander la liste
  T->>P: lire les produits
  P-->>T: Chargement…
  S-->>P: quatre produits
```
@@ Voyons le problème sur notre boutique. Le test ouvre la page des produits. Le navigateur répond : c'est bon, la page est chargée.
@@ Mais la page, elle, commence seulement à demander la liste au serveur. La réponse arrive environ quatre cents millisecondes plus tard. Le test ne le sait pas, et il lit tout de suite.
@@ Résultat, il trouve le mot Chargement, et aucun produit. Le site marche, le sélecteur est juste, et pourtant le test est rouge. Le test et la page avancent chacun à leur rythme. On appelle cela une situation de compétition, race condition en anglais.

=== code | La mauvaise solution
```java
driver.get(site + "/produits");

Thread.sleep(3000);   // à ne pas faire

int nombre = driver.findElements(CARTES).size();
assertEquals(4, nombre);
```
@@ La première idée de tout le monde, c'est la pause. On dort trois secondes, et on lit ensuite.
@@[3] Ça a l'air de marcher. Mais réfléchis à deux situations. Un jour, le serveur est lent et met quatre secondes : le test échoue, alors que rien n'est cassé.
@@ Tous les autres jours, la liste arrive en moins d'une demi-seconde, et tu perds le reste du temps. Multiplie par deux cents tests, et tu attends dix minutes pour rien. Une pause fixe est donc toujours fausse : trop courte, ou trop longue.

=== terminal | La preuve par dix
```console
PS> mvn -ntp clean test "-Dgroupes.exclus=" "-Dtest=InstableTest"
[INFO] |  +-- [OK] MAUVAIS : pause fixe repetition 7 of 10 - 1.287 s
[INFO] |  +-- [OK] MAUVAIS : pause fixe repetition 8 of 10 - 1.273 s
[INFO] |  +-- [XX] MAUVAIS : pause fixe repetition 9 of 10 - 1.547 s
[INFO] |  '-- [XX] MAUVAIS : pause fixe repetition 10 of 10 - 1.344 s
[INFO] '--.--attenteExplicite(WebDriver) - 16.40 s
[INFO]    +-- [OK] BON : attente explicite repetition 1 of 10 - 1.439 s
[INFO]    +-- [OK] BON : attente explicite repetition 2 of 10 - 1.529 s
[ERROR]   InstableTest.pauseFixe:24 expected: <4> but was: <0>
[ERROR] Tests run: 20, Failures: 5, Errors: 0, Skipped: 0
```
@@ Ce n'est pas une théorie. Dans le projet, une classe fait dix fois le même contrôle avec une pause fixe, puis dix fois avec une vraie attente. Voici un extrait de la sortie réelle.
@@[2-5] La pause a été réglée exprès à la limite, à trois cent soixante-dix millisecondes. Sur dix essais, cinq passent et cinq échouent. Le même code, la même page, la même machine. C'est la définition d'un test instable, et tu peux imaginer ce que cela donne dans une série de deux cents tests lancée chaque nuit.
@@[6-8] Avec l'attente explicite, dix réussites sur dix.
@@[9] Et regarde le message : quatre attendus, zéro obtenu. Quand un test lit zéro là où il devrait y avoir plusieurs éléments, pense tout de suite à une attente manquante.

=== definition | L'attente explicite
Attente explicite
Boucle qui vérifie une condition à intervalles réguliers, continue dès qu'elle est vraie, et échoue après un délai maximal.
En Java : WebDriverWait. Contrôle toutes les 500 millisecondes par défaut.
@@ L'attente explicite fait ce que tu ferais à la main : tu regardes la page, elle n'est pas prête, tu regardes encore. Dès qu'elle est prête, tu continues.
@@ Le délai que tu donnes est donc un maximum, pas une durée. Avec dix secondes de délai et une page prête en une demi-seconde, tu perds presque rien. Tu peux donc être généreux sur le maximum sans ralentir les tests qui passent. Seuls les tests qui échouent attendent jusqu'au bout, et c'est acceptable, puisqu'ils ont quelque chose à te dire.

=== code | WebDriverWait en pratique
```java
WebDriverWait attente =
    new WebDriverWait(driver, Duration.ofSeconds(5));

// attendre, puis lire
String message = attente.until(ExpectedConditions
    .visibilityOfElementLocated(By.cssSelector("[role='alert']")))
    .getText();

// attendre, puis cliquer
attente.until(ExpectedConditions
    .elementToBeClickable(By.id("vider"))).click();

// attendre que la liste se remplisse
attente.until(ExpectedConditions
    .numberOfElementsToBeMoreThan(CARTES, 0));
```
@@[1,2] En code, on crée d'abord l'attente, avec le navigateur et le délai maximal. On la garde, et on la réutilise.
@@[4-7] Ensuite, on appelle until avec une condition. Ici, le message d'erreur doit être visible. Et comme la condition rend l'élément trouvé, on peut lire son texte dans la foulée.
@@[9-11] Même chose avant un clic : on attend que le bouton soit visible et actif, puis on clique.
@@[13-15] Et pour notre liste de produits, on attend qu'il y ait plus de zéro carte. C'est exactement cette ligne qui a donné dix réussites sur dix dans la démonstration.

=== schema | Ce que fait until
```mermaid
flowchart LR
  A{"Condition<br/>vraie ?"} -->|oui| B["Le test<br/>continue"]
  A -->|non| C["Pause<br/>500 ms"]
  C --> D{"Délai<br/>dépassé ?"}
  D -->|non| A
  D -->|oui| E["TimeoutException"]
```
@@ Voici ce qui se passe à l'intérieur. Selenium pose la question : est-ce que la condition est vraie ?
@@[B] Si oui, le test continue immédiatement.
@@[C,D] Si non, il attend une demi-seconde, vérifie que le délai n'est pas dépassé, et repose la question.
@@[E] Et si le délai est dépassé, il lève une Timeout Exception. Ce n'est pas une mauvaise nouvelle : c'est une information claire. Quelque chose que tu attendais n'est jamais arrivé. À toi de savoir si c'est le site qui est en faute, ou ton attente. La capture d'écran, prise à cet instant, te donnera presque toujours la réponse.

=== tableau | Choisir la bonne condition
| Je veux | Condition |
|---|---|
| lire un texte | visibilityOfElementLocated |
| cliquer | elementToBeClickable |
| attendre la fin du chargement | invisibilityOfElementLocated |
| attendre une liste | numberOfElementsToBeMoreThan |
| attendre un texte précis | textToBe |
| changer de page | urlContains ou titleContains |
| un ancien contenu disparaît | stalenessOf |
@@ Selenium fournit beaucoup de conditions toutes prêtes. Le bon choix dépend de ce que tu veux faire juste après.
@@[1,2] Pour lire, l'élément doit être visible. Pour cliquer, il doit être visible et actif.
@@[3] Pour un voile de chargement, on attend qu'il disparaisse.
@@[4,5] Pour une liste, on compte. Et pour un message, on attend le texte exact, ce qui est encore plus sûr.
@@[6,7] Après un clic qui change de page, on attend l'adresse ou le titre. La dernière sert quand la page remplace un bloc entier : on attend que l'ancien soit périmé. Le piège à éviter, c'est la condition de présence. Un élément peut être présent dans la page, et rester invisible.

=== code | Écrire sa propre condition
```java
WebElement souris = attente.until(d ->
    d.findElements(By.cssSelector("[data-testid='produit']"))
        .stream()
        .filter(e -> e.getText().contains("Souris"))
        .findFirst()
        .orElse(null));

assertTrue(souris.getText().contains("19,90 €"));
```
@@ Et si aucune condition ne convient ? Tu écris la tienne. C'est une petite fonction qui reçoit le navigateur, et qui répond.
@@[1-6] Celle-ci cherche, parmi toutes les cartes, la première qui contient le mot Souris. Tant qu'elle ne la trouve pas, elle rend null, et until recommence. Dès qu'elle rend un élément, l'attente est finie.
@@[8] On récupère donc directement la bonne carte. Retiens la règle : null ou faux veut dire pas encore. Tout le reste veut dire c'est bon. Une seule précaution, ta fonction peut être appelée dix fois, donc elle doit regarder, jamais cliquer sur Payer.

=== code | Vérifier une absence
```java
// dangereux : vrai trop tôt, avant même la réponse du serveur
assertTrue(driver.findElements(ALERTE).isEmpty());

// solide : on attend d'abord un état final
attente.until(ExpectedConditions.urlContains("/produits"));
assertTrue(driver.findElements(ALERTE).isEmpty());
```
@@ Un cas délicat : prouver qu'une chose n'est pas là. Par exemple, qu'aucun message d'erreur ne s'affiche après la connexion.
@@[1,2] Si tu vérifies tout de suite, la liste est vide, donc le test est vert. Mais c'est normal, le serveur n'a pas encore répondu. L'erreur arrivera peut-être une seconde plus tard, et personne ne la verra.
@@[4-6] La bonne méthode : attends d'abord quelque chose qui prouve que l'action est finie, ici le changement de page. Ensuite seulement, vérifie l'absence. Une absence ne se prouve qu'à la fin.

=== comparaison | Deux attentes à ne pas mélanger
## Implicite
- Un réglage global
- S'applique à chaque recherche
- Vérifie seulement la présence
- À laisser à zéro
## Explicite
- Écrite là où il faut
- Vise un état précis
- Visible, cliquable, disparu
- La règle dans ce cours
@@ Tu croiseras aussi l'attente implicite, surtout dans les vieux projets.
@@[g] C'est un réglage unique : à partir de là, chaque recherche patiente jusqu'à dix secondes, par exemple. C'est tentant, une ligne et tout semble marcher. Mais elle vérifie seulement que l'élément existe, pas qu'il est visible ou actif.
@@[d] L'explicite dit précisément ce qu'on attend, à l'endroit où on en a besoin. Dans ce cours, on laisse l'implicite à zéro et on n'utilise que l'explicite. Et surtout, on ne mélange jamais les deux. Voici pourquoi.

=== terminal | Le mélange, mesuré
```console
PS> mvn -ntp test "-Dgroupes.exclus=demo" "-Dtest=AttentesTest"
explicite 5 s seule, élément absent                   5,2 s
implicite 4 s + explicite 5 s, élément absent         8,6 s
implicite 4 s, attendre une disparition déjà faite    4,1 s
```
@@ J'ai mesuré les durées sur la boutique, avec un élément qui n'existe pas.
@@[2] Avec cinq secondes d'explicite seule, l'échec arrive après un peu plus de cinq secondes. C'est ce qu'on a demandé.
@@[3] En ajoutant quatre secondes d'implicite, l'échec arrive après huit secondes six. Ni quatre, ni cinq, ni neuf. La première recherche bloque quatre secondes, on patiente une demi-seconde, puis une deuxième recherche bloque encore quatre secondes.
@@[4] Le pire est ici. On attend la disparition d'un élément qui est déjà absent. Cela devrait être instantané. On perd quatre secondes, à chaque fois, sans aucun message.

=== terminal | Un message d'échec qui aide
```console
# new FluentWait<>(driver)
#     .withTimeout(Duration.ofSeconds(2))
#     .pollingEvery(Duration.ofMillis(200))
#     .ignoring(NoSuchElementException.class)
#     .withMessage("Le rapport PDF n'a pas été généré");

Expected condition failed: Le rapport PDF n'a pas été généré
(tried for 2 seconds with 200 milliseconds interval)
```
@@ Pour les cas spéciaux, il existe une version réglable, Fluent Wait.
@@[1-5] On choisit le délai, la fréquence des contrôles, les erreurs à ignorer pendant l'attente, et surtout un message. C'est pratique pour une opération longue, comme la création d'un document, où contrôler deux fois par seconde serait inutile.
@@[7,8] Regarde le résultat quand ça échoue : le rapport PDF n'a pas été généré. La personne qui lit ce message à neuf heures du matin comprend tout de suite, sans ouvrir le code. Un bon test ne fait pas que détecter, il explique.

=== quiz | Quelle attente ?
Après un clic sur Payer, un voile gris couvre la page pendant le calcul. Le clic suivant échoue. Que faire ?
A. Ajouter une pause de cinq secondes
B. Attendre que le voile soit invisible
C. Attendre que le bouton soit présent
Réponse : B
@@ Une situation classique. Après un clic sur Payer, un voile gris couvre la page pendant le calcul. Le clic suivant échoue, parce que le voile le reçoit à la place du bouton. Que fais-tu ? A, une pause de cinq secondes. B, attendre que le voile soit invisible. C, attendre que le bouton soit présent.
@@ Demande-toi quel état de la page prouve que l'utilisateur peut continuer.
@@ Réponse B. Le voile qui disparaît, c'est exactement ce que l'utilisateur attend aussi. La pause ralentit tout et échouera un jour. Quant à la réponse C, le bouton est présent depuis le début, sous le voile. La condition serait vraie tout de suite, et le clic échouerait encore.

=== exercice | Supprime les pauses
- Clic sur Valider, pause de 4 s, le message doit être « Commande créée »
- Clic sur Fermer, pause de 2 s, le message doit avoir disparu
- Remplace les deux pauses par des attentes
- Ne change pas ce qui est vérifié
@@ À toi de réparer un test. Il clique sur Valider, dort quatre secondes, puis vérifie le message Commande créée. Ensuite, il clique sur Fermer, dort deux secondes, et vérifie que le message a disparu. Remplace les deux pauses, sans changer ce qui est vérifié.
@@ Mets la vidéo en pause. Tu trouveras les deux conditions dans le tableau vu tout à l'heure.

=== code | La correction
```java
driver.findElement(By.id("valider")).click();
attente.until(ExpectedConditions
    .textToBe(By.id("message"), "Commande créée"));

driver.findElement(By.id("fermer")).click();
attente.until(ExpectedConditions
    .invisibilityOfElementLocated(By.id("message")));
```
@@[1-3] Pour le message, on attend le texte exact. Cette attente sert aussi de vérification : si le texte est différent, le test échoue, et le message d'erreur montre ce qui était attendu.
@@[5-7] Pour la fermeture, on attend l'invisibilité. Six secondes de pauses ont disparu, et le test est devenu plus sûr. L'erreur fréquente serait de remplacer quatre secondes par huit. Le test échouerait moins souvent, mais il resterait faux, et il serait deux fois plus lent.

=== points | Résumé du module 5
- On attend un état, jamais une durée
- Le délai est un maximum, pas une pause
- Implicite à zéro, explicite partout où il faut
- Un message clair vaut un bon test
@@ En résumé. On attend un état visible par l'utilisateur, jamais un nombre de secondes.
@@ Le délai est un maximum. Une attente bien écrite ne ralentit pas un test qui passe.
@@ L'implicite reste à zéro, et on place des attentes explicites après chaque action qui prend du temps.
@@ Et on soigne le message, pour la personne qui lira l'échec. Dans le module six, on quitte les écrans simples. Listes déroulantes, fenêtres surgissantes, cadres, onglets, fichiers : je te montre comment traiter chaque cas particulier, avec les vraies erreurs qu'ils provoquent.
