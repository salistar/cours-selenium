# TP 3. Enquêter, faire un rapport, accélérer, automatiser

Auteur : Idriss Kriouile, Tech Lead Automation et QA. À faire après les modules 9 à 12. Durée : deux heures environ.

**But** : provoquer de vrais échecs, les comprendre avec des preuves, fabriquer les rapports, mesurer un test instable et préparer l'intégration continue. Le site tourne et la fenêtre est préparée (TP 1).

> Sorties réelles, raccourcies. Le fichier GitHub Actions du chapitre 6 n'a pas été exécuté.

## 1. Choisir quoi lancer

Lance toute la série. `clean` efface les anciens résultats.

```powershell
mvn -ntp clean test
```

```console
[INFO] Tests run: 37, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
[INFO] Total time:  51.269 s
```

**Lire le résultat.** Regarde toujours le nombre de tests avant la couleur. Zéro test exécuté peut aussi donner du vert.

Lance seulement les tests marqués `@Tag("fumee")`, les parcours vitaux.

```powershell
mvn -ntp test "-Dgroups=fumee"
```

```console
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
```

**Lire le résultat.** Deux tests seulement. C'est le contrôle rapide, à lancer avant tout le reste.

Lance ces mêmes tests dans Edge, puis revient à Chrome.

```powershell
$env:NAVIGATEUR = "edge"
mvn -ntp test "-Dgroups=fumee"
Remove-Item Env:NAVIGATEUR
```

```console
[INFO]    '-- [OK] un compte valide arrive sur les produits - 6.325 s
[INFO]    '-- [OK] ajouter un produit met à jour le message et le compteur - 1.711 s
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
```

**Lire le résultat.** Aucun test n'a changé. Le premier est plus long, car Selenium Manager prépare le pilote d'Edge.

Allume le parallélisme : trois tests à la fois, d'après `junit-platform.properties`.

```powershell
mvn -ntp test "-Djunit.jupiter.execution.parallel.enabled=true"
```

```console
[INFO] Tests run: 37, Failures: 0, Errors: 0, Skipped: 0
[INFO] Total time:  19.229 s
```

**Lire le résultat.** Toujours 37 tests, en 19 secondes au lieu de 51. La durée de chaque test augmente, la durée totale diminue.

## 2. Mener une enquête

Dans `PanierTest.java`, remplace `"119,70 €"` par `"120,70 €"`, puis enregistre. Relance la classe.

```powershell
mvn -ntp clean test "-Dtest=PanierTest"
```

```console
Preuves enregistrées : target/preuves/PanierTest-total.png et .html
[ERROR]   PanierTest.total:48 expected: <120,70 €> but was: <119,70 €>
```

**Lire le résultat.** Classe, méthode, ligne 48, attendu, obtenu. Notre extension a gardé des preuves.

Liste les preuves enregistrées.

```powershell
Get-ChildItem target\preuves | Select-Object Name, Length
```

```console
PanierTest-total.html   2276
PanierTest-total.png   15630
```

**Lire le résultat.** Une image et le HTML de la page, pris au moment de l'échec.

Ouvre l'image.

```powershell
Invoke-Item target\preuves\PanierTest-total.png
```

![Le panier au moment de l'échec](../captures/web-preuve.png)

**Lire le résultat.** 2 × 49,90 + 19,90 = 119,70. Le site a raison, l'attendu est faux. Remets `"119,70 €"`, et relance pour prouver la correction.

## 3. Fabriquer les rapports

Transforme les derniers résultats en page HTML, sans relancer les tests.

```powershell
mvn -ntp surefire-report:report-only
```

**Lire le résultat.** `BUILD SUCCESS` parle de la fabrication du rapport, pas des tests.

Ouvre le rapport dans le navigateur.

```powershell
Invoke-Item target\reports\surefire.html
```

![Le rapport de Maven](../captures/web-rapport.png)

**Lire le résultat.** Le résumé en haut, une ligne par classe en bas. L'image montre une série de 14 tests avec un échec.

Fabrique le rapport Allure et l'ouvre dans un petit serveur local. La première fois, l'outil Allure est téléchargé.

```powershell
mvn -ntp allure:serve
```

![Le rapport Allure](../captures/web-allure-1.png)

**Lire le résultat.** Clique sur un test rouge : le message et la capture sont réunis. Ctrl+C arrête le serveur. Un double-clic sur le fichier resterait bloqué sur « Loading », car le navigateur interdit à une page locale de lire d'autres fichiers.

## 4. Mesurer un test instable

`InstableTest` compare une pause fixe de 370 ms et une attente explicite. L'étiquette `demo` l'exclut des séries normales ; la valeur vide lève cette exclusion.

```powershell
mvn -ntp clean test "-Dgroupes.exclus=" "-Dtest=InstableTest"
```

```console
[INFO]    |  +-- [XX] MAUVAIS : pause fixe repetition 1 of 10 - 1.883 s
[INFO]    |  +-- [XX] MAUVAIS : pause fixe repetition 2 of 10 - 1.389 s
[INFO]    |  +-- [OK] MAUVAIS : pause fixe repetition 3 of 10 - 1.267 s
[INFO]       +-- [OK] BON : attente explicite repetition 1 of 10 - 1.439 s
```

**Lire le résultat.** Le même code donne du rouge et du vert : c'est la définition d'un test instable. Dans notre essai, la pause a échoué cinq fois sur dix et l'attente explicite jamais. Tes chiffres seront différents.

Relance jusqu'à trois fois chaque test échoué, pour repérer les instables.

```powershell
mvn -ntp clean test "-Dgroupes.exclus=" "-Dtest=InstableTest#pauseFixe" "-Dsurefire.rerunFailingTestsCount=3"
```

```console
[WARNING] Flakes:
[ERROR]   Run 1: InstableTest.pauseFixe:24 expected: <4> but was: <0>
[INFO]   Run 2: PASS
[ERROR] Tests run: 10, Failures: 2, Errors: 0, Skipped: 0, Flakes: 4
```

**Lire le résultat.** `Flakes` compte les tests échoués puis réussis. Cette option détecte, elle ne répare pas.

## 5. Déboguer

Dans VS Code (extension « Extension Pack for Java ») : clique à gauche d'un numéro de ligne pour poser un point d'arrêt, puis clic droit sur le triangle vert et « Debug Test ». F10 avance d'une ligne, F11 entre dans la méthode, F5 continue.

> Le projet arrête un test après 60 secondes, même pendant une pause. Le temps du débogage, ajoute dans `junit-platform.properties` :
> `junit.jupiter.execution.timeout.mode = disabled_on_debug`

Pour déboguer un test lancé par Maven, demande-lui d'attendre un débogueur.

```powershell
mvn -ntp test "-Dtest=PanierTest#total" "-Dmaven.surefire.debug"
```

```console
[INFO] Listening for transport dt_socket at address: 5005
```

**Lire le résultat.** Le test attend. Branche l'éditeur sur `localhost`, port 5005 (« Attach »). Ctrl+C abandonne.

## 6. Préparer l'intégration continue

Le fichier `.github/workflows/tests.yml` du projet démarre le site, lance les tests et garde les rapports. Il suppose que le contenu de `projet` est à la racine de ton dépôt. Lis-le et retrouve :

| Question | Ligne à trouver |
|---|---|
| Quand démarre-t-il ? | `on: push, pull_request` |
| Comment attend-il le site ? | `curl --retry 10 --retry-connrefused` |
| Pourquoi le rapport existe-t-il même en rouge ? | `if: ${{ !cancelled() }}` |
| Où sont les captures ? | `upload-artifact`, dossier `target/preuves/` |

## 7. Exercices

1. **La bonne commande.** Écris la commande pour lancer : a) seulement le test « vider le panier » ; b) la connexion et la recherche ; c) tout, sauf l'API.
2. **Provoquer et reconnaître.** Arrête le site et lance un test d'API et un test de panier. Que lis-tu ? Que fais-tu en premier ?
3. **Réparer.** Corrige `pauseFixe` sans utiliser `ouvrir()`.
4. **Le navigateur partagé.** Lance `DriverStatiqueTest` normalement, puis en parallèle. Explique les 258,80 €.

## 8. Solutions

**1.**

```powershell
# a) une seule méthode
mvn -ntp test "-Dtest=PanierTest#panierVide"
# b) deux classes
mvn -ntp test "-Dtest=ConnexionTest,RechercheTest"
# c) on garde les exclusions du projet et on ajoute api
mvn -ntp test "-Dgroupes.exclus=demo,atelier,api"
```

Résultat : `Tests run: 1`, puis `10` (`11` si tu as gardé la ligne ajoutée au TP 2), puis la série sans les tests d'API. Si a) répond `No tests matching pattern`, ouvre la classe : il faut le nom de la méthode Java, `panierVide`, et non la phrase de `@DisplayName`.

**2.** `Errors: 2`, avec `Connect` pour l'API et `ERR_CONNECTION_REFUSED` pour le navigateur. Deux tests sans rapport échouent ensemble : on vérifie d'abord le site, pas le code.

**3.** On remplace la pause par une condition précise.

```java
ProduitsPage produits = new ProduitsPage(driver).ouvrirSansAttendre();
new WebDriverWait(driver, Duration.ofSeconds(5)).until(d -> produits.noms().size() == 4);
assertEquals(4, produits.noms().size());
```

**4.** Les deux lancements :

```powershell
mvn -ntp test "-Dgroupes.exclus=" "-Dtest=DriverStatiqueTest"
mvn -ntp test "-Dgroupes.exclus=" "-Dtest=DriverStatiqueTest" "-Djunit.jupiter.execution.parallel.enabled=true"
```

Le premier est vert. Dans notre essai, le second a donné trois échecs, dont `expected: <189,00 €> but was: <258,80 €>`. La variable `static` est unique : les trois tests ont fini dans le même navigateur, donc dans le même panier (189 + 49,90 + 19,90). Des navigateurs peuvent rester ouverts après cet essai, car plus aucune variable ne les connaît. Ferme-les dans le Gestionnaire des tâches (processus `chromedriver` et les `chrome` sans fenêtre). Le remède : un navigateur donné en paramètre à chaque test, ou `ThreadLocal` comme dans `support/Drivers.java`.
