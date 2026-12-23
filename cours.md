## 1. Comprendre Selenium et WebDriver

Ce support accompagne le cours vidéo d'**Idriss Kriouile**, ingénieur QA senior, Tech Lead Automation et QA chez ALTEN. Il a un chapitre par module, puis les corrigés des exercices et un aide-mémoire. Tous les exemples portent sur la boutique fournie dans `tp/projet`.

Selenium pilote un **vrai navigateur** depuis un programme. Il ouvre une page, trouve un élément, clique, écrit et lit. Il ne dit pas si le résultat est bon : c'est JUnit qui compare. Maven télécharge les bibliothèques et lance le tout. Allure met les résultats en page.

```mermaid Le chemin d'une commande
flowchart LR
  A["Test<br/>Java"] --> B["Bibliothèque<br/>Selenium"]
  B --> C["Pilote<br/>chromedriver"]
  C --> D["Navigateur<br/>Chrome"]
  D --> E["Site<br/>testé"]
```

La bibliothèque transforme chaque appel en requête. Le pilote la reçoit et la traduit pour le navigateur. Le langage entre la bibliothèque et le pilote est un standard du W3C, l'organisme qui fixe les règles du web. Le même code convient donc à plusieurs navigateurs.

:::def Session
Conversation entre un test et un navigateur. Elle commence quand on crée le driver, avec un profil vide, et finit avec `quit()`. Une session oubliée laisse un navigateur en mémoire.
:::

Trouver un bouton puis cliquer font **deux allers et retours**. Entre les deux, la page peut changer. De plus, le pilote ne renvoie pas l'élément, mais une référence, comme un ticket de vestiaire. Si la page est reconstruite, le ticket ne vaut plus rien.

Dans le mode classique, le navigateur ne prévient jamais que la page est prête. **WebDriver BiDi** ajoute une liaison dans les deux sens : le test s'abonne aux erreurs JavaScript ou au réseau. Dans Selenium 4.55, ces classes peuvent encore changer, donc on les range dans un seul fichier.

| Symptôme | Maillon en cause | Premier réflexe |
|---|---|---|
| le code ne compile pas | le test | fichier et ligne du message |
| versions incompatibles | le pilote | comparer les versions majeures |
| `ERR_CONNECTION_REFUSED` | le site | est-il démarré ? |
| élément introuvable | le test ou la page | regarder la capture |

:::exo 1.1 | Expliquer Selenium en une minute | facile
En entretien, on te demande : « Que se passe-t-il quand ton test clique sur un bouton ? » Écris ta réponse en cinq phrases.
:::

## 2. Installer et laisser faire Selenium Manager

Il faut un **JDK 17** ou plus récent, Maven, Chrome, et Node.js pour la boutique. Le JRE seul ne suffit pas : il exécute Java, mais ne compile pas. Le TP 1 donne toutes les commandes.

Selenium et JUnit ne s'installent pas à la main. On les déclare dans `pom.xml`, avec une version fixe :

```xml
<dependency>
  <groupId>org.seleniumhq.selenium</groupId>
  <artifactId>selenium-java</artifactId>
  <version>4.55.0</version>
  <scope>test</scope>
</dependency>
```

:::def Selenium Manager
Petit programme livré avec Selenium. Il lit la version du navigateur, puis trouve ou télécharge le pilote compatible. Il agit seul depuis la version 4.6, quand aucun pilote n'est indiqué.
:::

```mermaid Comment le pilote est choisi
flowchart TD
  A{"Pilote indiqué<br/>dans le code ?"} -->|oui| F["Démarrer la session"]
  A -->|non| B{"Présent dans<br/>le PATH ?"}
  B -->|oui| F
  B -->|non| D{"Bonne version<br/>en cache ?"}
  D -->|oui| F
  D -->|non| E["Télécharger"]
  E --> F
```

:::piege Le vieux pilote du PATH
Un ancien `chromedriver.exe` oublié dans un dossier du `PATH` passe avant le téléchargement automatique. Après une mise à jour de Chrome, la session ne démarre plus. Supprime ce fichier, ou règle `SE_SKIP_DRIVER_IN_PATH`.
:::

Pour voir les décisions prises, mets `SE_DEBUG` à `true`. En entreprise, `SE_PROXY` indique un proxy, `SE_DRIVER_MIRROR_URL` un miroir interne et `SE_OFFLINE` interdit les téléchargements. `SE_AVOID_STATS` coupe l'envoi de statistiques d'usage.

:::exo 2.1 | Zéro test | facile
Maven affiche `No tests to run`. Cite trois causes possibles et la façon de les contrôler.
:::

## 3. Écrire et lire un premier test

Un test a quatre temps : **préparer, agir, vérifier, nettoyer**.

```java
WebDriver driver = new ChromeDriver(options);          // préparer
try {
    driver.get(site);                                  // agir
    assertEquals("Connexion",                          // vérifier
        driver.findElement(By.tagName("h1")).getText());
} finally {
    driver.quit();                                     // nettoyer
}
```

`quit()` est dans un `finally` : il s'exécute même après un échec. `close()` ferme seulement la fenêtre active. Dans `assertEquals`, la valeur attendue vient en premier ; sinon le message d'erreur dit le contraire de la réalité.

| Geste | Méthode | À savoir |
|---|---|---|
| écrire | `sendKeys` | ajoute au texte présent |
| vider | `clear` | avant d'écrire |
| cliquer | `click` | l'élément doit être visible et libre |
| lire un texte | `getText` | seulement le texte affiché |
| lire un champ | `getDomProperty("value")` | `getText` renvoie du vide |

### Lire un résultat

Maven range les tests rouges dans deux tiroirs. **Failure** : la comparaison a eu lieu, et elle est fausse. **Error** : une exception a arrêté le test avant la fin.

```mermaid Lire un échec en partant du bas
flowchart LR
  A["Combien de<br/>tests rouges ?"] --> B["Failure<br/>ou Error ?"]
  B --> C["Quelle ligne<br/>de mon code ?"]
  C --> D["Que dit<br/>le message ?"]
  D --> E["Refaire le geste<br/>à la main"]
```

:::retenir
- Pas d'assertion, pas de test : il serait vert même avec un site cassé.
- Regarde le nombre de tests avant la couleur.
- Tout est rouge en même temps : pense d'abord à l'environnement.
:::

:::exo 3.1 | Le test qui ne prouve rien | facile
Un test ouvre la page des produits, clique sur « Ajouter » et se termine. Que prouve-t-il ? Que faut-il ajouter ?
:::

## 4. Des sélecteurs qui durent

Un localisateur décrit comment retrouver un élément. Le meilleur survit à un changement de style, de texte ou de position.

| Rang | Repère | Exemple |
|---|---|---|
| 1 | identifiant ou repère de test | `#email`, `[data-testid='total']` |
| 2 | accessibilité, nom du champ | `[role='alert']`, `[name='ville']` |
| 3 | texte affiché | `//button[normalize-space()='Payer']` |
| 4 | classe de style | `.btn-primary` |
| à refuser | position | `/html/body/div[2]/a` |

**CSS d'abord.** Il est court et lisible. `^=` signifie « commence par », `$=` « finit par », `:not([disabled])` exclut, et `article:has(button[disabled])` trouve une carte selon son contenu.

**XPath si besoin.** Il cherche par le texte et remonte dans la page. Dans un tableau, on part d'une donnée connue :

```java
By.xpath("//tr[td[normalize-space()='Clavier']]//button")
```

:::piege Le point oublié
Depuis un élément, `//h2` repart du haut de la page entière. Dans la carte de la souris, il a renvoyé « Clavier ». Écris `.//h2` pour rester dans l'élément.
:::

:::astuce Essayer sans lancer Java
Dans le navigateur, F12, onglet Éléments, puis Ctrl+F. Colle le sélecteur et vise « 1 sur 1 ». Si rien de stable n'existe, demande un `data-testid` aux développeurs.
:::

:::exo 4.1 | Réparer un sélecteur | moyen
Un collègue utilise `/html/body/main/div[2]/table/tbody/tr[3]/td[4]/button` pour modifier le casque. Donne deux raisons de refuser et une version stable.
:::

## 5. Attendre un état, jamais une durée

La page des produits s'ouvre, puis demande sa liste au serveur. La réponse arrive environ 400 ms plus tard. Un test qui lit tout de suite trouve zéro produit.

```mermaid Le test lit trop tôt
sequenceDiagram
  participant T as Test
  participant P as Page
  participant S as Serveur
  T->>P: ouvrir les produits
  P-->>T: page chargée
  P->>S: demander la liste
  T->>P: compter les produits
  P-->>T: zéro
  S-->>P: quatre produits
```

Une pause fixe est toujours fausse : trop courte un jour, trop longue les autres. L'**attente explicite** vérifie une condition toutes les 500 ms et continue dès qu'elle est vraie.

```java
WebDriverWait attente = new WebDriverWait(driver, Duration.ofSeconds(5));
attente.until(ExpectedConditions.numberOfElementsToBeMoreThan(CARTES, 0));
```

```barres Réussites sur dix essais, mesurées sur la boutique
Pause fixe de 370 ms | 5 | 5 sur 10
Attente explicite | 10 | 10 sur 10
```

| Je veux | Condition |
|---|---|
| lire | `visibilityOfElementLocated` |
| cliquer | `elementToBeClickable` |
| attendre la fin d'un voile | `invisibilityOfElementLocated` |
| attendre un message exact | `textToBe` |
| changer de page | `urlContains`, `titleContains` |
| voir un ancien bloc disparaître | `stalenessOf` |

:::piege Mélanger implicite et explicite
L'attente implicite est un réglage global. Avec 4 s d'implicite et 5 s d'explicite, un échec a pris 8,6 s, et attendre une disparition déjà faite a coûté 4,1 s. Laisse l'implicite à zéro.
:::

Pour vérifier une **absence**, attends d'abord un état final, comme la nouvelle adresse. Sinon, le test est vert parce que le serveur n'a pas encore répondu.

:::exo 5.1 | Supprimer deux pauses | moyen
Un test clique sur « Valider », dort 4 s, vérifie « Commande créée », clique sur « Fermer », dort 2 s et vérifie que le message a disparu. Remplace les pauses.
:::

## 6. Listes, alertes, cadres, onglets et fichiers

À un instant donné, Selenium regarde **un seul endroit** : la page, un cadre, un onglet ou une boîte de dialogue. Un élément visible à l'écran, mais introuvable, est souvent ailleurs.

```mermaid Changer de contexte et revenir
flowchart LR
  P["Page"] -->|"frame"| C["Cadre"]
  C -->|"defaultContent"| P
  P -->|"window"| O["Autre onglet"]
  O -->|"window(origine)"| P
  P -->|"alert"| A["Boîte de<br/>dialogue"]
  A -->|"accept, dismiss"| P
```

| Cas | Outil | Piège |
|---|---|---|
| liste déroulante | `Select` | seulement une vraie balise `select` |
| boîte de dialogue | `switchTo().alert()` | attendre `alertIsPresent()` |
| cadre | `frameToBeAvailableAndSwitchToIt` | revenir avec `defaultContent()` |
| onglet | `getWindowHandles()` | `close()` ne ramène pas à l'origine |
| Shadow DOM | `getShadowRoot()` | CSS seulement à l'intérieur |
| survol | `Actions` | rien ne se passe sans `perform()` |
| envoi de fichier | `sendKeys(cheminComplet)` | ne pas cliquer sur le bouton |
| réception | dossier choisi dans les options | attendre que le fichier existe |

### Reconnaître les erreurs

| Exception | Ce qu'elle dit | Remède |
|---|---|---|
| `NoSuchElement` | rien ne correspond ici, maintenant | cadre, onglet, puis attente |
| `ElementClickIntercepted` | un autre élément reçoit le clic | attendre la fin du voile |
| `StaleElementReference` | la page a été reconstruite | chercher de nouveau |
| `ElementNotInteractable` | présent mais caché | rendre visible d'abord |
| `UnhandledAlert` | une boîte attend une réponse | `accept` ou `dismiss` |

:::piege Forcer un clic avec JavaScript
Le clic traverse le voile, le test devient vert, et il ne prouve plus rien : une personne, elle, ne pourrait pas cliquer.
:::

:::exo 6.1 | Un parcours, deux pièges | moyen
Dans un seul test, choisis Fès, écris 16 chiffres dans le cadre de paiement, trie le tableau et lis le prix du clavier. Où sont les deux pièges ?
:::

## 7. Le Page Object

Une page du site, une classe. Le test raconte l'histoire et vérifie. La page connaît les sélecteurs et les attentes.

```mermaid Les quatre étages
flowchart TD
  T["Test<br/>histoire et vérifications"] --> P["Page<br/>localisateurs et actions"]
  P --> B["PageBase<br/>attentes communes"]
  B --> S["WebDriver"]
```

```java
public ProduitsPage ajouter(String produit) {
    bouton(produit).click();
    attente.until(ExpectedConditions.textToBe(
        STATUT, produit + " ajouté au panier."));
    return this;
}
```

Le test devient une phrase :

```java
new ProduitsPage(driver).ouvrir().ajouter("Clavier").ajouter("Souris");
assertEquals("69,80 €", new PanierPage(driver).ouvrir().total());
```

:::retenir Quatre règles
- Une méthode porte une intention : `connecter`, pas `cliquerBoutonBleu`.
- Une action attend son propre effet.
- Une action qui change de page rend la nouvelle page.
- Un bloc répété devient un petit composant, comme `LignePanier`.
:::

Les localisateurs sont privés et de type `By`. Un `By` est une description, il n'est jamais périmé ; un `WebElement` gardé en mémoire peut l'être. Les assertions métier restent dans le test.

:::exo 7.1 | Deux méthodes pour se connecter | moyen
Pourquoi `ConnexionPage` a-t-elle `envoyer` et `connecter`, au lieu d'une seule méthode qui rendrait vrai ou faux ?
:::

## 8. Les données de test

Quand seule la donnée change, on écrit **un test paramétré**.

```java
@ParameterizedTest(name = "refus : {2}")
@CsvFileSource(resources = "/connexions-refusees.csv", numLinesToSkip = 1)
void connexionRefusee(String email, String motDePasse, String cas, WebDriver driver) {
    ConnexionPage page = new ConnexionPage(driver).ouvrir().envoyer(email, motDePasse);
    assertEquals("E-mail ou mot de passe incorrect.", page.messageErreur());
}
```

Chaque ligne du fichier devient un test, avec son nom. Choisis peu de valeurs, mais des valeurs utiles : chacune vérifie une règle différente.

:::def Isolation
Un test isolé ne dépend d'aucun autre et ne laisse rien derrière lui. Il peut tourner seul, en groupe et dans n'importe quel ordre.
:::

Dans le projet, l'extension `AvecNavigateur` donne un navigateur neuf à chaque test et le ferme toujours. Sur un vrai serveur, il faut aussi isoler les données : un compte par test, un nom unique, aucune donnée réelle de client.

| Préparer | Avantage | Limite | Usage |
|---|---|---|---|
| par l'écran | proche de l'utilisateur | lent, dépend des autres pages | un ou deux parcours |
| en direct (API, `localStorage`) | rapide et ciblé | dépend d'un format interne | tous les autres tests |

Pour simuler une panne, BiDi intercepte la requête dans le navigateur et le test répond 500 à la place du serveur. Le vrai serveur n'est pas touché.

:::exo 8.1 | Choisir les bonnes valeurs | moyen
Un formulaire accepte les âges de 18 à 65 ans, bornes comprises. Quelles valeurs testes-tu, et combien par le navigateur ?
:::

## 9. Captures, enquête et rapports

À chaque échec, garde une image, le HTML, l'adresse et le message. L'ordre est essentiel : **capturer, puis fermer**. Sinon, l'erreur `NoSuchSessionException` cache la première.

```java
try {
    if (contexte.getExecutionException().isPresent())
        garderLesPreuves(driver, contexte);
} finally {
    driver.quit();
}
```

```mermaid La méthode d'enquête
flowchart TD
  A["Lire le message<br/>et la ligne"] --> B["Ouvrir la capture"]
  B --> C{"Page dans<br/>le bon état ?"}
  C -->|non| D["Attente, données<br/>ou environnement"]
  C -->|oui| E{"Attendu juste<br/>selon le métier ?"}
  E -->|non| F["Corriger le test"]
  E -->|oui| G["Ouvrir un ticket"]
```

Exemple réel du projet : `expected: <120,70 €> but was: <119,70 €>`. La capture montre deux claviers et une souris. 2 × 49,90 + 19,90 = 119,70. Le site a raison, l'attendu est faux.

| Besoin | Outil |
|---|---|
| vérifier vite | la console |
| envoyer une page simple | `mvn surefire-report:report-only` |
| captures jointes, historique | `mvn allure:serve` |
| nourrir le serveur d'intégration | fichiers XML de `target/surefire-reports` |

:::piege Changer l'attendu pour être vert
Modifier la valeur attendue sans comprendre transforme un défaut en règle. Vérifie toujours avec la règle du métier.
:::

:::exo 9.1 | Test ou site ? | moyen
Le test « produit épuisé » attendait « Épuisé » et a lu « Ajouter ». La capture confirme. Que contrôles-tu avant d'ouvrir un ticket ?
:::

## 10. Navigateurs, parallélisme et Grid

Une seule classe crée les navigateurs. Elle lit le choix dans la variable `NAVIGATEUR`, et refuse un nom inconnu. Les mêmes tests tournent alors dans Chrome et dans Edge. Inutile de tout lancer partout : la série complète sur le navigateur principal, les parcours essentiels sur les autres.

```barres Durée de 37 tests sur le même ordinateur, en secondes
L'un après l'autre | 51 | 51 s
Trois à la fois | 19 | 19 s
```

Le gain n'est pas exactement de trois, car le démarrage et la compilation ne se découpent pas, et les navigateurs se partagent la machine.

:::piege Le WebDriver statique
Une variable `static` est partagée par tous les tests. En parallèle, chacun remplace le navigateur du voisin. Dans notre essai, un écran à 189,00 € a donné un total de 258,80 € : les trois tests remplissaient le même panier. Donne un navigateur à chaque test, en paramètre ou avec `ThreadLocal`.
:::

**Selenium Grid** envoie les navigateurs sur d'autres machines. Dans le code, seul le constructeur change :

```java
RemoteWebDriver driver = new RemoteWebDriver(
    URI.create("http://localhost:4444").toURL(), options);
driver.setFileDetector(new LocalFileDetector());   // pour envoyer des fichiers
```

```mermaid Le trajet dans la Grid
flowchart LR
  T["Tests"] --> R["Router"]
  R --> Q["File<br/>d'attente"]
  Q --> D["Distributor"]
  D --> N1["Nœud<br/>Chrome"]
  D --> N2["Nœud<br/>Firefox"]
```

Une session sans activité est fermée après 300 secondes par défaut. Un test qui oublie `quit()` bloque donc une place pendant cinq minutes. Les exemples de Grid suivent la documentation officielle ; ils n'ont pas été exécutés pour ce cours.

:::exo 10.1 | Combien de navigateurs ? | difficile
360 tests de 40 secondes, 3 minutes de préparation, résultat attendu en 15 minutes. Combien de navigateurs, avec 20 % de perte ?
:::

## 11. Tests instables et débogage

:::def Test instable, ou flaky
Test qui réussit ou échoue sans que le code ni les données aient changé. Son vrai coût est la confiance perdue.
:::

```mermaid Traquer la cause
flowchart TD
  A["Reproduire<br/>20 exécutions"] --> B["Comparer une capture<br/>verte et une rouge"]
  B --> C["Une seule<br/>hypothèse"]
  C --> D["Corriger"]
  D --> E{"20 fois<br/>vert ?"}
  E -->|non| C
  E -->|oui| F["Terminé"]
```

| Indice | Piste |
|---|---|
| zéro élément au lieu de plusieurs | attente |
| valeur que le test n'écrit jamais | données partagées |
| échoue seulement en parallèle | état partagé |
| échoue seulement quand il est seul | dépend d'un autre test |
| échoue la nuit | date, heure ou charge |

La relance automatique détecte, elle ne répare pas. Un test qui échoue une fois sur deux, relancé deux fois, finit vert dans 87,5 % des cas : un vrai défaut intermittent passerait presque inaperçu.

```courbe Chance d'obtenir du vert avec un échec sur deux, en %
Nombre d'essais | %
1 | 2 | 3 | 4
Vert | 50 | 75 | 87,5 | 93,75
```

Pour déboguer, pose un point d'arrêt dans VS Code, lance « Debug Test » et mets `VISIBLE` à `oui`. Si un test est vert en débogage et rouge en vitesse normale, il manque presque sûrement une attente.

:::exo 11.1 | L'adresse de Rabat | difficile
Cas d'école. Un test écrit l'adresse « Rabat » et lit parfois « Fès », seulement en parallèle. Il n'écrit jamais « Fès ». Quelle est ta première recherche, et quelle est ta correction ?
:::

## 12. Intégration continue et choix d'outil

:::def Intégration continue, ou CI
Un serveur construit et teste le projet à chaque changement de code, automatiquement.
:::

```mermaid Le trajet d'un changement
flowchart LR
  A["Envoi<br/>du code"] --> B["Machine<br/>neuve"]
  B --> C["Démarrer<br/>le site"]
  C --> D["Lancer<br/>les tests"]
  D --> E["Garder<br/>les preuves"]
  E --> F["Autoriser ou<br/>bloquer la fusion"]
```

Le fichier `.github/workflows/tests.yml` du projet suit ces étapes. Il n'a pas été exécuté sur GitHub pour ce cours. Avec GitLab CI, l'idée est la même, avec un navigateur fourni par un service :

```yaml
e2e:
  image: maven:3.9-eclipse-temurin-17
  services:
    - name: selenium/standalone-chrome:4.55.0-20261212
      alias: selenium
  script:
    - mvn -B test -Dgroups=fumee
  artifacts:
    when: always
    paths: [target/preuves]
    reports: { junit: target/surefire-reports/TEST-*.xml }
```

Pour utiliser ce service, la fabrique de navigateurs doit créer un `RemoteWebDriver` vers `http://selenium:4444`, et le site doit être joignable depuis ce conteneur. Cet exemple n'a pas été exécuté.

```pyramide Où placer les contrôles
Interface, Selenium | quelques parcours essentiels
API et contrats | règles, erreurs, droits
Unitaires | calculs et limites, très nombreux
```

### Selenium ou Playwright ?

| Critère | Selenium | Playwright |
|---|---|---|
| protocole | standard W3C | propre à l'outil |
| attente avant action | à écrire | automatique |
| isolation | une session par test | un contexte léger |
| diagnostic | à construire | trace et vidéo fournies |
| Safari réel | oui, sur Mac | non, moteur WebKit |

Reste sur Selenium avec une grande suite stable, un besoin du vrai Safari ou une Grid d'entreprise. Regarde Playwright pour un projet web neuf. Si l'instabilité vient des données, changer d'outil ne la corrigera pas.

Pour migrer : mesurer l'existant, porter dix parcours, décider avec un critère fixé avant, puis écrire les nouveaux tests avec le nouvel outil et porter les anciens module par module.

:::exo 12.1 | Tout migrer en un mois ? | difficile
Une équipe a 600 tests Selenium, dont 9 % sont instables. La direction veut tout passer à Playwright en un mois. Prépare ta réponse.
:::

## 13. Corrigés

:::sol 1.1
« Mon test demande d'abord à trouver le bouton. La bibliothèque Selenium envoie cette demande au pilote, qui interroge le navigateur et renvoie une référence. Mon test envoie ensuite un clic sur cette référence. Le pilote vérifie que l'élément est utilisable, puis le navigateur clique. La réponse revient par le même chemin, avec un succès ou une erreur. » L'erreur fréquente est d'oublier le pilote.
:::

:::sol 2.1
Le fichier est hors de `src/test/java` ; le nom de la classe ne finit pas par `Test` ; la commande est lancée dans un mauvais dossier. Une étiquette exclue peut aussi vider la sélection. Contrôle l'arborescence avec `tree /F`, puis la commande.
:::

:::sol 3.1
Il prouve seulement que le bouton existe et accepte un clic. Il faut une assertion sur l'effet : le message « Clavier ajouté au panier. », le compteur, ou le total calculé à la main.
:::

:::sol 4.1
Il casse au moindre bloc ajouté. Surtout, il désigne la troisième ligne, pas le casque : après un tri, il modifie un autre produit sans erreur. Version stable : `//tr[td[normalize-space()='Casque']]//button[normalize-space()='Modifier']`.
:::

:::sol 5.1
Après « Valider » : `textToBe(By.id("message"), "Commande créée")`. Après « Fermer » : `invisibilityOfElementLocated(By.id("message"))`. Doubler les pauses rendrait le test plus lent, mais toujours faux.
:::

:::sol 6.1
Premier piège : après le cadre, il faut `defaultContent()` avant de chercher le bouton de tri. Second piège : le tri reconstruit le tableau, donc la ligne se cherche **après** le tri. Le code complet et exécuté est dans `SolutionsCoursTest.java`.
:::

:::sol 7.1
Il y a deux intentions. `envoyer` reste neutre et sert à tester un refus. `connecter` raconte une réussite : elle attend la page des produits et la rend. Une méthode qui rend vrai ou faux ne dirait pas pourquoi la connexion a échoué.
:::

:::sol 8.1
17, 18, 65 et 66 : les erreurs se cachent aux bornes. Ces quatre valeurs se testent au niveau du code ou de l'API. Par le navigateur, un seul refus suffit pour prouver que le message s'affiche.
:::

:::sol 9.1
Je lis le stock avec l'API. S'il vaut 5, les données ont changé : le test doit préparer lui-même un produit épuisé. S'il vaut 0, la page se trompe : j'ouvre un ticket avec la capture et la réponse de l'API.
:::

:::sol 10.1
Travail total : 360 × 40 s = 14 400 s, soit 240 minutes. Temps disponible : 15 − 3 = 12 minutes. 240 / 12 = 20 navigateurs en théorie, et 20 / 0,8 = 25 avec 20 % de perte. Avant d'acheter des machines, demande-toi si tous ces tests doivent passer par un navigateur à chaque changement.
:::

:::sol 11.1
Je cherche « Fès » dans tout le projet : un autre test l'écrit sur le même compte client. Correction : chaque test crée son propre client, avec un nom unique. Une relance ou un verrou cacherait le conflit et ralentirait la série.
:::

:::sol 12.1
« Je veux aussi réduire l'instabilité. Voici comment savoir si Playwright y répond. » Semaine 1, je classe les échecs récents par cause. Semaines 2 et 3, je porte dix parcours représentatifs et je compare durée et instabilité avec un critère fixé avant. Ensuite, on décide. Un mois représente environ 30 tests par jour ouvré, sans l'apprentissage. L'erreur fréquente est de dire non sans proposer de chemin.
:::

## 14. Aide-mémoire

| Je veux | Commande PowerShell |
|---|---|
| tout lancer | `mvn -ntp clean test` |
| une classe | `mvn -ntp test "-Dtest=PanierTest"` |
| une méthode | `mvn -ntp test "-Dtest=PanierTest#total"` |
| une étiquette | `mvn -ntp test "-Dgroups=fumee"` |
| la page d'atelier | `mvn -ntp test "-Dgroupes.exclus=demo" "-Dgroups=atelier"` |
| Edge | `$env:NAVIGATEUR = "edge"` avant la commande |
| voir le navigateur | `$env:VISIBLE = "oui"` avant la commande |
| en parallèle | `"-Djunit.jupiter.execution.parallel.enabled=true"` |
| relancer les échecs | `"-Dsurefire.rerunFailingTestsCount=2"` |
| déboguer | `"-Dmaven.surefire.debug"`, port 5005 |

:::glossaire
Assertion :: comparaison entre l'attendu et l'obtenu, qui peut faire échouer le test
BiDi :: liaison dans les deux sens entre le test et le navigateur
CI :: intégration continue, tests lancés à chaque changement
Driver, pilote :: programme qui traduit les ordres pour un navigateur précis
Flaky :: test instable
Grid :: serveur qui répartit les navigateurs sur plusieurs machines
Headless :: navigateur qui travaille sans fenêtre visible
Localisateur :: description qui permet de retrouver un élément
Page Object :: classe qui représente une page du site
Session :: conversation entre un test et un navigateur
Shadow DOM :: partie isolée d'une page, propre à un composant
Test de fumée :: contrôle rapide des parcours vitaux
ThreadLocal :: variable dont chaque fil d'exécution a sa propre valeur
:::
