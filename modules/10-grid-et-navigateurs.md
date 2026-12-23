# 10. Plusieurs navigateurs, en parallèle, puis avec la Grid
> Lancer les mêmes tests sur un autre navigateur, les exécuter en parallèle sans mélange et comprendre Selenium Grid.

=== titre | Plus vite, et partout
Module 10 : navigateurs, parallélisme, Grid
@@ Ici Idriss Kriouile, Tech Lead Automation et QA. Notre série fonctionne sur Chrome, et elle dure presque une minute. Aujourd'hui, on la lance sur un autre navigateur sans toucher aux tests. Puis on la divise par plus de deux avec le parallélisme. Et on termine avec la Grid, pour changer d'échelle.

=== tableau | Quels navigateurs tester ?
| Navigateur | Moteur | Quand l'ajouter |
|---|---|---|
| Chrome | Blink | toujours, série complète |
| Edge | Blink | parcours essentiels |
| Firefox | Gecko | parcours essentiels |
| Safari | WebKit | si tes clients ont un Mac ou un iPhone |
@@ Faut-il tout tester partout ? Non. Le temps d'exécution serait multiplié, pour très peu de défauts en plus.
@@[1] On choisit un navigateur principal, souvent Chrome, et on y lance toute la série.
@@[2] Edge utilise le même moteur que Chrome. Quelques parcours essentiels suffisent.
@@[3,4] Firefox et Safari ont chacun leur propre moteur. Les différences d'affichage ou de comportement viennent surtout de là. Safari demande une vraie machine Apple. Et pour décider, ne te fie pas à ton goût personnel : demande les statistiques de visite du site.

=== code | Une seule fabrique de navigateurs
```java
public static WebDriver ouvrir() {
    return switch (Config.NAVIGATEUR) {
        case "chrome" -> {
            ChromeOptions options = new ChromeOptions();
            options.addArguments(arguments);
            yield new ChromeDriver(options);
        }
        case "edge" -> {
            EdgeOptions options = new EdgeOptions();
            options.addArguments(arguments);
            yield new EdgeDriver(options);
        }
        default -> throw new IllegalArgumentException(
            "Navigateur inconnu : " + Config.NAVIGATEUR);
    };
}
```
@@ Pour changer de navigateur facilement, il faut une règle : dans tout le projet, un seul endroit crée un navigateur. On appelle cela une fabrique.
@@[2] Elle lit le nom du navigateur dans la configuration, donc dans une variable d'environnement.
@@[3-12] Selon ce nom, elle prépare les bonnes options et ouvre le bon navigateur. Les deux branches se ressemblent, parce que WebDriver est un standard.
@@[13,14] Et si le nom est inconnu, elle s'arrête avec un message clair. C'est important : une faute de frappe ne doit pas lancer Chrome en silence, sinon tu croirais avoir testé Edge.

=== terminal | Les mêmes tests dans Edge
```console
PS> $env:NAVIGATEUR = "edge"
PS> mvn -ntp test "-Dgroups=fumee"
[INFO] ---Connexion - 6.476 s
[INFO]    '-- [OK] un compte valide arrive sur les produits - 6.325 s
[INFO] ---Panier - 1.719 s
[INFO]    '-- [OK] ajouter un produit met à jour le message et le compteur
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS

PS> Remove-Item Env:NAVIGATEUR
```
@@[1,2] On choisit Edge avec une variable, puis on lance seulement les tests de fumée. Ce sont les parcours vitaux, marqués avec l'annotation Tag. Le nom vient de l'électronique : on branche, et on regarde s'il y a de la fumée.
@@[3-8] Deux tests, deux réussites. Le premier est plus long, parce que Selenium Manager préparait le pilote d'Edge, tout seul, comme pour Chrome.
@@[10] On efface la variable ensuite, pour revenir à Chrome. Pas une seule ligne des tests n'a changé.

=== code | Allumer le parallélisme
```properties
# src/test/resources/junit-platform.properties
junit.jupiter.execution.parallel.enabled = false
junit.jupiter.execution.parallel.mode.default = concurrent
junit.jupiter.execution.parallel.config.strategy = fixed
junit.jupiter.execution.parallel.config.fixed.parallelism = 3

# aucun test ne bloque la série plus d'une minute
junit.jupiter.execution.timeout.testable.method.default = 60 s
```
@@ Passons à la vitesse. Un test de navigateur passe beaucoup de temps à attendre. Pendant ce temps, l'ordinateur pourrait s'occuper d'un autre test. C'est le parallélisme.
@@[2] Il est prêt, mais éteint par défaut. On l'allumera en ligne de commande.
@@[3-5] Le mode concurrent autorise tous les tests à tourner ensemble, et on limite à trois en même temps. Chaque navigateur consomme beaucoup de mémoire. Commence petit, puis mesure.
@@[7,8] Et une sécurité : un test bloqué échoue après une minute, au lieu d'arrêter toute la série.

=== terminal | Cinquante et une secondes, puis dix-neuf
```console
PS> mvn -ntp clean test
[INFO] Tests run: 37, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
[INFO] Total time:  51.269 s

PS> mvn -ntp test "-Djunit.jupiter.execution.parallel.enabled=true"
[INFO] Tests run: 37, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
[INFO] Total time:  19.229 s
```
@@ Voici les deux mesures, sur le même ordinateur.
@@[1-4] L'un après l'autre, les trente-sept tests durent cinquante et une secondes.
@@[6-9] Avec trois navigateurs à la fois, dix-neuf secondes. Toujours trente-sept tests, toujours aucun échec. Vérifie bien le nombre de tests, pas seulement le temps.
@@ Pourquoi pas exactement trois fois moins ? Parce qu'une partie ne se découpe pas : démarrer Maven, compiler, préparer. Et parce que les navigateurs se partagent la même machine. Plus tu en ajoutes, plus le gain diminue.

=== code | L'erreur qui casse tout
```java
class DriverStatiqueTest {

    static WebDriver driver;          // partagé par TOUS les tests

    @BeforeEach
    void ouvrir() { driver = Navigateurs.ouvrir(); }

    @AfterEach
    void fermer() { driver.quit(); }

    @Test
    void ecran() { verifier("Écran", "189,00 €"); }
    // même chose pour clavier() et souris()
}
```
@@ Le parallélisme ne pardonne pas une erreur très répandue : le navigateur statique.
@@[3] En Java, statique veut dire qu'il n'existe qu'une seule variable, partagée par tous les tests.
@@[5-9] Chaque test ouvre son navigateur et le range dans cette variable unique. L'un après l'autre, aucun problème : ça marche depuis des années. Mais en parallèle, le deuxième test remplace le navigateur du premier, qui continue sans le savoir dans la fenêtre d'un autre. J'ai fait l'essai, et le résultat est spectaculaire.

=== terminal | Un écran à 258 euros
```console
# l'un après l'autre
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0

# en parallèle, même code
[INFO]  +-- [XX] un écran coûte 189,00 € - 2.998 s
[INFO]  +-- [XX] une souris coûte 19,90 € - 7.922 s
[INFO]  '-- [XX] un clavier coûte 49,90 € - 7.935 s
[ERROR]   DriverStatiqueTest.ecran:38->verifier:42
          expected: <189,00 €> but was: <258,80 €>
[ERROR] Tests run: 3, Failures: 1, Errors: 2, Skipped: 0
```
@@[1,2] L'un après l'autre, trois tests verts.
@@[4-7] En parallèle, avec exactement le même code, trois tests rouges.
@@[8,9] Et regarde ce message : l'écran devait coûter cent quatre-vingt-neuf euros, la page affiche deux cent cinquante-huit euros quatre-vingts. C'est le prix de l'écran, plus le clavier, plus la souris. Les trois tests ont rempli le même panier !
@@ Il y a pire. Deux navigateurs sont restés ouverts, parce que plus personne ne savait qu'ils existaient. Le remède est déjà dans notre projet : un navigateur donné à chaque test en paramètre, sans variable partagée.

=== definition | ThreadLocal, le casier personnel
ThreadLocal
Variable Java dont chaque fil d'exécution possède sa propre valeur.
Le fil 1 y range son Chrome, le fil 2 le sien. Ils ne se voient pas.
@@ Tu rencontreras aussi une autre solution, surtout dans les projets avec TestNG ou Cucumber : ThreadLocal. Un fil d'exécution, thread en anglais, c'est un travailleur dans le programme. En parallèle, il y en a plusieurs.
@@ ThreadLocal donne à chaque travailleur son propre casier. Tout le monde ouvre la même porte, mais chacun trouve ses affaires. Il faut penser à vider le casier à la fin, sinon le test suivant récupère un navigateur fermé. Quand tu peux donner le navigateur en paramètre, comme dans notre projet, c'est plus simple et plus sûr.

=== schema | Avant de paralléliser
```mermaid
flowchart LR
  A{"Un navigateur<br/>par test ?"} -->|non| X["Corriger d'abord"]
  A -->|oui| B{"Des données<br/>séparées ?"}
  B -->|non| X
  B -->|oui| C{"L'ordre est-il<br/>sans importance ?"}
  C -->|non| X
  C -->|oui| D["Allumer, mesurer,<br/>augmenter peu à peu"]
```
@@ Avant d'allumer le parallélisme, pose-toi trois questions.
@@[A] Chaque test a-t-il son propre navigateur ? Si tu vois le mot static devant un WebDriver, la réponse est non.
@@[B] Chaque test a-t-il ses propres données ? Deux tests qui modifient le même compte client vont se gêner, même avec deux navigateurs.
@@[C] L'ordre est-il sans importance ?
@@[D] Trois oui, et tu peux y aller, en augmentant doucement. Un non, et tu corriges d'abord. Le parallélisme ne crée pas ces défauts. Il les révèle.

=== definition | Selenium Grid
Selenium Grid
Serveur qui reçoit les demandes de navigateur et les envoie vers des machines disponibles.
Ton test ne change pas : seul l'endroit où le navigateur s'ouvre change.
@@ Arrive un moment où une seule machine ne suffit plus. Tu as cinq cents tests, ou tu veux Firefox sous Linux et Edge sous Windows. C'est le rôle de Selenium Grid.
@@ Imagine un standard d'hôtel. Ton test appelle et demande une chambre avec Chrome. Le standard cherche une chambre libre, donne la clé, et transmet ensuite tous les messages. Ton test ne sait même pas dans quelle machine tourne le navigateur.

=== schema | Le trajet dans la Grid
```mermaid
flowchart LR
  T["Tes tests"] --> R["Router<br/>l'entrée"]
  R --> Q["File<br/>d'attente"]
  Q --> D["Distributor<br/>choisit"]
  D --> N1["Nœud<br/>Chrome"]
  D --> N2["Nœud<br/>Firefox"]
  R --> S["Session Map<br/>qui est où"]
```
@@ Regardons derrière le comptoir.
@@[T,R] Toutes les requêtes entrent par le Router.
@@[Q,D] Une nouvelle demande va dans une file d'attente. Le Distributor la prend, et choisit une machine libre qui possède le bon navigateur.
@@[N1,N2] Les machines s'appellent des nœuds. Ce sont elles qui ouvrent les navigateurs.
@@[S] Et la Session Map retient où vit chaque session. Les commandes suivantes vont directement au bon nœud. Pour débuter, un mode appelé standalone regroupe tout cela dans un seul programme. Tu n'as pas à installer ces pièces une par une.

=== code | Démarrer et utiliser une Grid
```java
// 1. une Grid tout-en-un, dans un terminal :
//    java -jar selenium-server-4.55.0.jar standalone
//    page d'état : http://localhost:4444

// 2. côté test, un navigateur distant
ChromeOptions options = new ChromeOptions();
options.addArguments("--headless=new");

RemoteWebDriver driver = new RemoteWebDriver(
    URI.create("http://localhost:4444").toURL(), options);

// 3. les fichiers à envoyer suivent le navigateur
driver.setFileDetector(new LocalFileDetector());
```
@@ Côté pratique, je précise que cette partie n'a pas été exécutée pendant la préparation du cours. Le code et les commandes suivent la documentation officielle.
@@[1-3] Tu démarres un seul fichier Java, en mode standalone. La Grid écoute alors sur le port quatre mille quatre cent quarante-quatre, avec une page d'état.
@@[5-10] Dans le code, ChromeDriver devient RemoteWebDriver, avec l'adresse de la Grid. Comme tout est créé dans notre fabrique, on ne change qu'un fichier.
@@[12,13] Et un détail qui surprend : le navigateur n'est plus sur ta machine. Pour envoyer un fichier, il faut donc demander à Selenium de le transférer.

=== code | La Grid avec Docker
```yaml
services:
  selenium:
    image: selenium/standalone-chrome:4.55.0-20261212
    shm_size: 2gb
    ports: ["127.0.0.1:4444:4444"]
  boutique:
    image: boutique:recette
# les tests ouvrent http://boutique:4300, jamais localhost
```
@@ Beaucoup d'équipes utilisent Docker, qui lance des programmes dans des boîtes isolées, les conteneurs. Selenium publie des images prêtes à l'emploi.
@@[3] On fixe la version complète de l'image, pour avoir le même navigateur demain qu'aujourd'hui.
@@[4] On agrandit la mémoire partagée. Sinon, Chrome peut s'arrêter en plein test, sans raison apparente.
@@[5] On limite l'accès à la machine locale. Une Grid ouverte sur Internet, c'est offrir un navigateur dans ton réseau à n'importe qui.
@@[6-8] Et le grand piège : pour le navigateur, localhost, c'est son propre conteneur. Il faut utiliser le nom du service.

=== comparaison | Une machine ou une Grid ?
## Une seule machine suffit
- Quelques dizaines de tests
- Un ou deux navigateurs
- Une équipe, un projet
## La Grid devient utile
- Des centaines de tests
- Plusieurs systèmes à couvrir
- Plusieurs équipes la partagent
@@ Est-ce que tu as besoin d'une Grid ? Sois honnête, car il faudra l'entretenir : mettre à jour les images, surveiller la mémoire, vider les files.
@@[g] Pour quelques dizaines de tests, une machine et trois navigateurs en parallèle font très bien l'affaire.
@@[d] La Grid se justifie quand la série dépasse les capacités d'une machine, ou quand il faut couvrir plusieurs systèmes. Il existe aussi des services payants, qui te louent les navigateurs. On compare alors le prix et la confidentialité des données.

=== quiz | Le test qui oublie de fermer
La Grid a 4 places. Des tests plantent sans appeler quit. Que se passe-t-il ?
A. Rien, la Grid ferme tout immédiatement
B. Les places restent occupées jusqu'au délai de session
C. La Grid ajoute des places
Réponse : B
@@ Ta Grid a quatre places. Quelques tests plantent sans appeler la méthode quit. Que se passe-t-il ? A, rien, la Grid ferme tout immédiatement. B, les places restent occupées jusqu'à un délai. C, la Grid ajoute des places.
@@ Souviens-toi de l'hôtel. Le client est parti, mais il n'a pas rendu sa clé.
@@ Réponse B. Par défaut, une session sans activité est fermée au bout de trois cents secondes, soit cinq minutes. Pendant ce temps, la place est perdue et les autres tests font la queue. Voilà pourquoi quit doit toujours être exécuté, même après un échec. La Grid ne crée pas de places toute seule dans cette configuration.

=== exercice | Combien de navigateurs ?
- 360 tests de 40 secondes chacun
- 3 minutes de préparation, impossibles à découper
- Résultat attendu en 15 minutes
- Combien de navigateurs en parallèle, en théorie ?
@@ Un calcul de responsable d'équipe. Tu as trois cent soixante tests de quarante secondes, et trois minutes de préparation. L'équipe veut le résultat en quinze minutes. Combien de navigateurs faut-il, en théorie ?
@@ Mets la vidéo en pause, et pose le calcul. Attention à la préparation.

=== tableau | La correction
| Étape | Calcul | Résultat |
|---|---|---|
| travail total | 360 × 40 s | 240 min |
| temps disponible | 15 - 3 | 12 min |
| en théorie | 240 / 12 | 20 navigateurs |
| avec 20 % de perte | 20 / 0,8 | 25 navigateurs |
@@[1] Trois cent soixante fois quarante secondes, cela fait deux cent quarante minutes de travail.
@@[2] Il reste douze minutes, une fois la préparation enlevée. L'erreur fréquente est d'oublier ces trois minutes.
@@[3,4] Il faut donc vingt navigateurs, et vingt-cinq si l'on compte vingt pour cent de perte. Mais la vraie bonne question vient après : ces trois cent soixante tests doivent-ils tous passer par un navigateur, à chaque changement ? Souvent, une petite série rapide le jour, et la série complète la nuit, suffisent largement.

=== points | Résumé du module 10
- Une fabrique unique pour créer les navigateurs
- Le parallélisme après l'isolation, jamais avant
- Pas de WebDriver statique
- La Grid quand une machine ne suffit plus
@@ En résumé. Un seul endroit crée les navigateurs, et une variable choisit lequel.
@@ On isole d'abord, on parallélise ensuite, et on mesure à chaque étape.
@@ Un WebDriver statique est une bombe à retardement. Souviens-toi de l'écran à deux cent cinquante-huit euros.
@@ Et la Grid arrive quand le besoin est réel, pas avant. Malgré tout ce soin, un jour, un test deviendra vert une fois sur deux. Dans le module onze, on apprend à traquer ces tests instables, et à déboguer pas à pas.
