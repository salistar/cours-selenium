# 12. Des tests en continu, et la suite de ton parcours
> Lancer les tests à chaque changement sur un serveur, choisir quoi lancer et quand, puis comparer Selenium et Playwright sans parti pris.

=== titre | En continu, et après ?
Module 12 : intégration continue, migration, bilan
@@ Ici Idriss Kriouile, Tech Lead Automation et QA. Bravo, tu es arrivé au dernier module. Tes tests sont rangés, isolés, rapides, et leurs échecs s'expliquent. Il reste à les faire travailler sans toi, à chaque changement de code. Ensuite, on regardera au-delà de Selenium, et on fera le bilan.

=== definition | L'intégration continue
Intégration continue, ou CI
Un serveur construit et teste le projet à chaque changement de code, automatiquement.
Un développeur envoie son code, il connaît le résultat quelques minutes plus tard.
@@ Un test qui dort sur ton ordinateur ne protège personne. L'intégration continue règle ce problème. On dit souvent CI, d'après les mots anglais. À chaque changement, un serveur récupère le code, le compile, et lance les tests.
@@ Dans mon parcours, j'ai intégré des tests dans Jenkins et dans GitLab CI. Les outils changent, avec GitHub Actions, GitLab ou Jenkins, mais les étapes restent les mêmes. Apprends les étapes, et tu passeras facilement d'un outil à l'autre.

=== schema | Le trajet d'un changement
```mermaid
flowchart LR
  A["Envoi<br/>du code"] --> B["Machine<br/>neuve"]
  B --> C["Démarrer<br/>le site"]
  C --> D["Lancer<br/>les tests"]
  D --> E["Garder les<br/>preuves"]
  E --> F{"Vert ?"}
  F -->|oui| G["Fusion<br/>possible"]
  F -->|non| H["Fusion<br/>bloquée"]
```
@@ Voici ce trajet, étape par étape.
@@[A,B] Un collègue envoie son code. Le serveur prépare une machine neuve, vide. C'est un bon test en soi : si ton projet dépend d'un réglage caché sur ton ordinateur, il échouera ici.
@@[C,D] Il démarre le site, puis lance les tests, avec la même commande que toi.
@@[E] Il garde les preuves, même en cas d'échec. Surtout en cas d'échec.
@@[F,G,H] Et enfin, il donne son verdict. Vert, la fusion est possible. Rouge, elle est bloquée, à condition d'avoir configuré cette règle dans le dépôt.

=== code | Le fichier GitHub Actions, première partie
```yaml
name: Tests Selenium
on:
  push:
  pull_request:
jobs:
  tests:
    runs-on: ubuntu-latest
    timeout-minutes: 15
    steps:
      - uses: actions/checkout@v7
      - uses: actions/setup-java@v6
        with:
          distribution: temurin
          java-version: "17"
          cache: maven
      - uses: actions/setup-node@v7
        with:
          node-version: "24"
```
@@ Le fichier complet est fourni avec le projet. Je précise qu'il n'a pas été lancé sur GitHub pendant la préparation du cours, donc attends-toi peut-être à un petit réglage chez toi.
@@[2-4] On dit quand il démarre : à chaque envoi, et à chaque demande de fusion.
@@[7,8] On demande une machine Linux, avec une limite de quinze minutes. Sans limite, un test bloqué peut occuper la machine pendant des heures.
@@[10-18] Puis on récupère le code, et on installe Java et Node, dans des versions fixées. La ligne cache garde les bibliothèques de Maven entre deux lancements, pour gagner du temps.

=== code | Le fichier GitHub Actions, deuxième partie
```yaml
      - name: Démarrer le site
        run: |
          node site/server.mjs &
          curl --retry 10 --retry-connrefused --retry-delay 1 \
            --silent --output /dev/null http://localhost:4300/
      - name: Lancer les tests
        run: mvn --batch-mode test
      - name: Fabriquer le rapport
        if: ${{ !cancelled() }}
        run: mvn --batch-mode surefire-report:report-only
      - uses: actions/upload-artifact@v7
        if: ${{ !cancelled() }}
        with:
          name: rapport-et-preuves
          path: |
            target/reports/
            target/preuves/
```
@@[1-5] On démarre le site en arrière-plan. Puis on l'interroge jusqu'à ce qu'il réponde. Tu reconnais l'idée : c'est une attente explicite, mais pour un serveur.
@@[6,7] On lance les tests. Chrome est déjà présent sur ces machines, et Selenium Manager trouve le pilote.
@@[8-10] On fabrique le rapport. La condition au milieu est essentielle. Sans elle, cette étape serait sautée dès qu'un test échoue, donc précisément quand tu en as besoin.
@@[11-17] Et on publie le rapport avec les captures. Tu les télécharges depuis la page du lancement, sans te connecter à la machine.

=== tableau | Quoi lancer, et quand ?
| Moment | Série | Durée visée |
|---|---|---|
| à chaque envoi | tests unitaires et API | 5 min |
| à chaque demande de fusion | fumée, sur Chrome | 10 min |
| chaque nuit | tout, sur plusieurs navigateurs | selon la taille |
| avant une livraison | parcours critiques | 30 min |
@@ Faut-il tout lancer à chaque fois ? Non. Une réponse qui arrive après une heure n'est plus lue. Les durées de ce tableau sont des repères à adapter, pas des normes.
@@[1,2] À chaque envoi, les tests rapides. À la demande de fusion, les parcours vitaux, sur un seul navigateur. C'est l'étiquette fumée, que tu as utilisée au module dix.
@@[3] La nuit, on a le temps, donc on lance tout.
@@[4] Et avant une livraison, on rejoue les parcours critiques, sur l'environnement le plus proche de la production.

=== points | Vert chez moi, rouge en CI
- L'écran : fixe la taille de la fenêtre
- La vitesse : une attente manquait
- Le système : majuscules dans les noms de fichiers
- La langue et l'heure du serveur
@@ Le grand classique de la CI : ça marche chez moi. Voici les causes à vérifier en premier.
@@ L'écran. Sans fenêtre visible, la taille peut être différente, et un menu se cacher. C'est pourquoi notre projet fixe la taille.
@@ La vitesse. Une machine plus lente révèle l'attente que tu avais oubliée. Elle ne crée pas le défaut, elle le montre.
@@ Le système. Linux fait la différence entre majuscules et minuscules dans les noms de fichiers, Windows non.
@@ Et enfin, la langue et l'heure. Le serveur est peut-être en anglais, et à l'heure de Londres. Un test qui compare une date affichée peut tomber dans ce piège.

=== terminal | Le site ne répond pas
```console
PS> mvn -ntp test "-Dtest=ApiTest#listeDesProduits,PanierTest#ajout"
[ERROR] Errors:
[ERROR]   ApiTest.listeDesProduits:28 » Connect
[ERROR]   PanierTest.ajout:25 » WebDriver unknown error:
          net::ERR_CONNECTION_REFUSED
[ERROR] Tests run: 2, Failures: 0, Errors: 2, Skipped: 0

PS> curl.exe -I http://localhost:4300/
```
@@ Un autre échec fréquent en CI, reproduit ici en arrêtant le site avant les tests. On a choisi deux tests, pour aller vite.
@@[2-6] Deux tests échouent, et ils n'ont rien en commun : l'un appelle l'API, l'autre utilise le navigateur. Regarde la dernière ligne : zéro Failures, uniquement des Errors. Aucune vérification n'a pu être faite.
@@[8] La bonne réaction n'est pas d'ouvrir le code des tests. On vérifie d'abord si le site répond, avec une simple commande. Quand tout devient rouge en même temps, c'est presque toujours l'environnement. Beaucoup d'équipes ajoutent donc un petit contrôle de santé avant la série : si le site est absent, on s'arrête tout de suite, avec un message clair.

=== points | Des secrets qui restent secrets
- Jamais de mot de passe dans le dépôt
- Les secrets dans le coffre de la CI
- Lus par le test comme variables d'environnement
- Attention aux captures d'écran et aux journaux
@@ Quand les tests quittent ton ordinateur, les mots de passe voyagent aussi. Prends de bonnes habitudes.
@@ Rien dans le dépôt, même privé, même dans un vieux commit. L'historique Git n'oublie pas.
@@ GitHub, GitLab et Jenkins proposent tous un coffre pour les secrets.
@@ Le test les lit au dernier moment, comme il lit déjà l'adresse du site.
@@ Et pense aux fuites indirectes. Une capture peut montrer un jeton, un journal peut contenir un mot de passe tapé par le robot. Ces fichiers sont ensuite partagés avec toute l'équipe. Utilise des comptes de test, avec des droits limités.

=== schema | La pyramide des tests
```mermaid
flowchart TD
  U["Interface, Selenium<br/>quelques parcours essentiels"]
  A["API et contrats<br/>règles, erreurs, droits"]
  B["Tests unitaires<br/>calculs et limites, très nombreux"]
  U --- A
  A --- B
```
@@ Avant d'ajouter toujours plus de tests Selenium, regarde l'ensemble. On le dessine souvent comme une pyramide.
@@[B] En bas, les tests unitaires. Ils vérifient un calcul en quelques millisecondes, et il y en a beaucoup.
@@[A] Au milieu, les tests d'API, pour les règles du métier. Dans notre projet, vérifier la liste des produits par l'API prend moins d'une demi-seconde, sans navigateur.
@@[U] En haut, l'interface. C'est le plus proche de l'utilisateur, et aussi le plus lent et le plus fragile. Garde Selenium pour ce que lui seul peut prouver : le parcours complet, dans un vrai navigateur.

=== tableau | Selenium et Playwright, sans parti pris
| Critère | Selenium | Playwright |
|---|---|---|
| Protocole | standard W3C | propre à l'outil |
| Attente avant action | à écrire | automatique |
| Isolation | une session par test | un contexte léger |
| Diagnostic | à construire | trace et vidéo fournies |
| Safari réel | oui, sur Mac | non, moteur WebKit |
| Langages | 5 officiels | 4 officiels |
@@ On te demandera sûrement : pourquoi Selenium, et pas Playwright ? Playwright est un outil plus récent, développé par Microsoft. Comparons honnêtement.
@@[1] Selenium suit un standard public, écrit par le W3C, l'organisme des règles du web.
@@[2-4] Playwright attend tout seul avant chaque clic, isole chaque test à faible coût, et fournit des traces et des vidéos. Tout ce que nous avons construit dans les modules cinq et neuf y est déjà présent.
@@[5] En revanche, Selenium pilote le vrai Safari. Playwright utilise une version de son moteur, WebKit.
@@[6] Les deux parlent plusieurs langages, dont Java.

=== code | Les mêmes gestes, deux outils
```java
// Selenium
driver.get(url);
attente.until(elementToBeClickable(By.id("payer"))).click();
driver.findElement(By.id("nom")).sendKeys("Sara");
assertEquals("Merci", driver.findElement(STATUT).getText());

// Playwright pour Java
page.navigate(url);
page.locator("#payer").click();
page.locator("#nom").fill("Sara");
assertThat(page.getByRole(AriaRole.STATUS)).hasText("Merci");
```
@@ Regarde les mêmes gestes, écrits avec les deux outils. Ce sont des extraits, pas un test complet.
@@[1-5] Avec Selenium, on attend, on cherche, on agit, et on lit le texte à un instant précis.
@@[7-11] Avec Playwright, l'attente a disparu du code, parce qu'elle est à l'intérieur de chaque action, et même de la vérification.
@@ Mais observe surtout ce qui ne change pas : trouver un élément avec un bon sélecteur, agir, vérifier un résultat. Ce que tu as appris ici te servira avec tous les outils. C'est d'ailleurs la meilleure raison de bien connaître Selenium.

=== comparaison | Rester ou migrer ?
## Rester sur Selenium
- La série est grande et stable
- Il faut le vrai Safari
- L'équipe et la Grid sont en place
- Un outil lié, comme Appium
## Regarder Playwright
- Un projet web tout neuf
- Un besoin de traces et de vidéos
- Une instabilité due aux attentes
- Une équipe prête à apprendre
@@ Alors, faut-il changer ? La réponse dépend de ta situation, pas de la mode.
@@[g] Une grande série stable a beaucoup de valeur. La réécrire coûte des mois, sans trouver un seul défaut de plus. Et si tu testes aussi des applications mobiles avec Appium, tu gardes les mêmes idées, car il utilise le même protocole.
@@[d] Pour un projet neuf, Playwright se met souvent en place plus vite. Mais attention : si ton instabilité vient des données partagées, changer d'outil ne la corrigera pas.

=== schema | Une migration sans tout arrêter
```mermaid
flowchart LR
  A["Mesurer<br/>l'existant"] --> B["Pilote :<br/>10 parcours"]
  B --> C{"Gain<br/>prouvé ?"}
  C -->|non| D["Améliorer<br/>Selenium"]
  C -->|oui| E["Nouveaux tests<br/>en Playwright"]
  E --> F["Porter<br/>par module"]
```
@@ Et si l'équipe décide de migrer, voici comment le faire sans tout arrêter.
@@[A] On mesure d'abord : la durée, le taux d'instabilité, et les causes des échecs.
@@[B,C] Puis on porte dix parcours représentatifs, et on compare avec un critère fixé à l'avance.
@@[D] Pas de gain ? On améliore l'existant, et on a économisé des mois.
@@[E,F] Un gain réel ? Les nouveaux tests s'écrivent avec le nouvel outil, et les anciens suivent, module par module. Tes Page Objects t'aident encore : on réécrit l'intérieur des pages, presque pas les tests.

=== quiz | La direction est pressée
On te demande de passer 600 tests à Playwright en un mois, car 9 % sont instables. Quelle est ta première action ?
A. Commencer la réécriture dès demain
B. Refuser, Selenium est meilleur
C. Classer les causes d'instabilité, puis faire un pilote
Réponse : C
@@ Mets-toi à la place d'un responsable. On te demande de passer six cents tests à Playwright en un mois, parce que neuf pour cent sont instables. Quelle est ta première action ? A, commencer la réécriture dès demain. B, refuser, car Selenium est meilleur. C, classer les causes d'instabilité, puis faire un pilote.
@@ Pense à ce qui se passera si la cause de l'instabilité se trouve dans les données.
@@ Réponse C. Tu réponds avec des faits et un chemin. Réécrire tout de suite, c'est trente tests par jour ouvré, sans savoir si le problème disparaîtra. Et refuser sans rien proposer ne règle ni la lenteur, ni l'instabilité.

=== exercice | Ton projet de fin de cours
- Choisis un site d'entraînement, ou la boutique
- Écris 5 parcours, avec des Page Objects
- Ajoute captures, rapport et CI
- Présente-le en 5 minutes, comme en entretien
@@ Dernier exercice, le plus utile de tous. Construis ton propre projet. Cinq parcours bien choisis suffisent, avec des pages rangées, des preuves, un rapport, et un lancement automatique. Utilise un site prévu pour l'entraînement, ou la boutique, jamais un vrai site sans autorisation. Puis présente-le à voix haute, en cinq minutes : le risque, tes choix, un échec et sa cause.
@@ Prends quelques jours, pas quelques minutes. Mets la vidéo en pause, et commence par écrire tes cinq parcours sur une feuille.

=== points | Ce que tu sais faire maintenant
- Expliquer comment Selenium parle au navigateur
- Écrire des tests stables, avec de bonnes attentes
- Ranger, paramétrer, isoler et paralléliser
- Enquêter sur un échec, avec des preuves
- Lancer le tout sur un serveur et choisir un outil
@@ Regarde le chemin parcouru. Il y a douze modules, tu découvrais le mot WebDriver.
@@ Tu sais maintenant ce qui se passe entre ton code et le navigateur, et pourquoi cela échoue parfois.
@@ Tu écris des sélecteurs solides, et tu attends un état, jamais une durée.
@@ Tu ranges ton code en pages, tu varies les données, et tu lances plusieurs tests à la fois sans les mélanger.
@@ Devant un test rouge, tu ne relances pas au hasard. Tu lis, tu regardes la preuve, tu conclus.
@@ Et tu sais le faire tourner sans toi, et discuter d'un choix d'outil avec des arguments. Fais les trois TP, relis le support de cours, et construis ton projet. C'était Idriss Kriouile. Merci de m'avoir suivi, et bons tests !
