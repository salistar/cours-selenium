# TP 2. Tester la boutique avec des Page Objects

Auteur : Idriss Kriouile, Tech Lead Automation et QA. À faire après les modules 4 à 8. Durée : deux heures environ.

**But** : comprendre le projet fourni, lancer chaque famille de tests, puis écrire les tiens. Le site doit tourner et la fenêtre doit être préparée (TP 1, chapitres 4 et 5).

> Sorties réelles. Certaines lignes longues ou inutiles à la lecture sont retirées.

## 1. Faire le tour du projet

Affiche les fichiers Java du projet.

```powershell
Get-ChildItem src\test\java -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
```

**Lire le résultat.** Les dossiers racontent l'organisation :

| Dossier | Contenu |
|---|---|
| `support` | réglages, création du navigateur, ouverture et fermeture, faux serveur |
| `pages` | un Page Object par page, plus `PageBase` et le composant `LignePanier` |
| `tests` | connexion, recherche, panier, API, panne du serveur, captures |
| `exercices` | corrigés des exercices de ce TP |
| `atelier` | les cas particuliers du TP 4 |
| `demo` | les mauvais exemples du TP 3, exclus par défaut |

Ouvre d'abord `support/Config.java`. Chaque réglage vient d'une variable d'environnement, avec une valeur par défaut :

```java
public static final String SITE = lire("URL_SITE", "http://localhost:4300");
public static final String NAVIGATEUR = lire("NAVIGATEUR", "chrome");
public static final boolean VISIBLE = lire("VISIBLE", "non").equals("oui");
```

Puis `support/AvecNavigateur.java`. Cette extension JUnit donne un navigateur neuf à chaque test qui demande un `WebDriver` en paramètre, prend une capture en cas d'échec, puis appelle `quit()` dans un `finally`.

## 2. La connexion : un test, plusieurs données

Lis `pages/ConnexionPage.java`. Deux méthodes, deux intentions : `envoyer` reste neutre, `connecter` attend la page des produits.

Lance seulement les tests de connexion.

```powershell
mvn -ntp test "-Dtest=ConnexionTest"
```

```console
[INFO] ---Connexion - 6.244 s
[INFO]    +-- [OK] champs vides : le navigateur bloque l'envoi - 1.634 s
[INFO]    |  +-- [OK] refus : mot de passe faux - 1.135 s
[INFO]    |  +-- [OK] refus : compte inconnu - 1.085 s
[INFO]    |  '-- [OK] refus : mauvaise casse - 1.079 s
[INFO]    '-- [OK] un compte valide arrive sur les produits - 1.077 s
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
```

**Lire le résultat.** Les trois refus viennent d'une seule méthode et du fichier `connexions-refusees.csv`. Chaque ligne du fichier est un test, avec son nom.

Ajoute maintenant cette ligne à la fin du fichier `src\test\resources\connexions-refusees.csv` :

```text
TESTEUR@example.com,MauvaisCode,e-mail en majuscules et mot de passe faux
```

Relance la même classe pour prendre en compte la nouvelle donnée.

```powershell
mvn -ntp test "-Dtest=ConnexionTest"
```

**Lire le résultat.** `Tests run: 6`. Tu as ajouté un cas sans écrire de Java.

## 3. La recherche : attendre avant de compter

`ProduitsPage.ouvrir()` attend au moins une carte. Sans cette attente, la liste serait lue avant l'arrivée des données, 400 ms plus tard.

Lance les tests de recherche.

```powershell
mvn -ntp test "-Dtest=RechercheTest"
```

```console
[INFO]    |  +-- [OK] « clavier » trouve Clavier - 1.544 s
[INFO]    |  +-- [OK] « SOUR » trouve Souris - 1.539 s
[INFO]    |  '-- [OK] « asq » trouve Casque - 1.537 s
[INFO]    +-- [OK] une recherche sans résultat affiche un message - 1.547 s
[INFO]    '-- [OK] sans recherche, les 4 produits sont affichés - 1.516 s
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
```

**Lire le résultat.** Chaque donnée vérifie une règle différente : cas normal, casse, milieu du mot, aucun résultat, aucune recherche.

## 4. Le panier : l'histoire dans le test

Lance les tests du panier.

```powershell
mvn -ntp test "-Dtest=PanierTest"
```

```console
[INFO] ---Panier - 6.503 s
[INFO]    +-- [OK] un produit épuisé ne peut pas être ajouté - 1.458 s
[INFO]    +-- [OK] ajouter un produit met à jour le message et le compteur - 1.631 s
[INFO]    +-- [OK] le total additionne les lignes et les quantités - 1.704 s
[INFO]    '-- [OK] vider le panier remet tout à zéro - 1.693 s
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
```

**Lire le résultat.** Les noms décrivent des règles du métier. Ouvre `PanierTest.java` : tu n'y trouveras aucun sélecteur.

## 5. L'API et la panne simulée

Lance les tests de l'API, puis celui de la panne. La virgule sépare les classes, sans espace.

```powershell
mvn -ntp test "-Dtest=ApiTest,PanneServeurTest"
```

```console
[INFO]    +-- [OK] POST /api/connexion accepte le bon compte - 0.093 s
[INFO]    +-- [OK] GET /api/produits renvoie 200 et du JSON - 0.410 s
[INFO]    '-- [OK] POST /api/connexion refuse un mauvais mot de passe - 0.007 s
[INFO]    '-- [OK] une erreur 500 affiche « Produits indisponibles. » - 1.796 s
```

**Lire le résultat.** Les tests d'API durent quelques millisecondes, sans navigateur. Le dernier fabrique une erreur 500 dans Chrome avec BiDi : le vrai serveur n'a jamais été en panne.

## 6. Exercices

1. **Le menu.** Vérifie que le menu contient Connexion, Produits et Panier (0), dans cet ordre.
2. **La touche Entrée.** Connecte-toi sans cliquer sur le bouton.
3. **Effacer la recherche.** Cherche « clavier », vide le champ, et vérifie que les quatre produits reviennent.
4. **Trois souris.** Vérifie que trois souris coûtent 59,70 €.
5. **Sans l'écran.** Prépare un panier de deux écrans sans passer par la page des produits.
6. **La somme.** Vérifie que le total est la somme des lignes affichées, sans écrire le total attendu.

## 7. Solutions

Les corrigés complets, avec d'autres exercices, sont dans `src\test\java\boutique\exercices\ExercicesTest.java`. Lance-les tous.

```powershell
mvn -ntp test "-Dtest=ExercicesTest"
```

**Lire le résultat.** `Tests run: 16, Failures: 0, Errors: 0`. Essaie d'abord seul, puis compare.

**1.** Une liste comparée en entier vérifie à la fois les textes, l'ordre et le nombre.

```java
new ProduitsPage(driver).ouvrir();
List<String> liens = driver.findElements(By.cssSelector("nav > a"))
    .stream().map(WebElement::getText).toList();
assertEquals(List.of("Connexion", "Produits", "Panier (0)"), liens);
```

**2.** `Keys.ENTER` part du champ du mot de passe. Il faut ensuite attendre la nouvelle adresse.

```java
new ConnexionPage(driver).ouvrir();
driver.findElement(By.id("email")).sendKeys("testeur@example.com");
driver.findElement(By.id("mdp")).sendKeys("Secret123", Keys.ENTER);
new WebDriverWait(driver, Duration.ofSeconds(5))
    .until(ExpectedConditions.urlContains("/produits"));
```

**3.** La page réagit à chaque frappe. On efface donc une lettre à la fois, comme une personne.

```java
ProduitsPage produits = new ProduitsPage(driver).ouvrir().chercher("clavier");
assertEquals(1, produits.noms().size());
WebElement champ = driver.findElement(By.id("q"));
for (int i = 0; i < "clavier".length(); i++) champ.sendKeys(Keys.BACK_SPACE);
assertEquals(4, produits.noms().size());
```

**4.** Le calcul est fait à la main : 3 × 19,90 = 59,70.

```java
new ProduitsPage(driver).ouvrir().ajouter("Souris").ajouter("Souris").ajouter("Souris");
assertEquals("59,70 €", new PanierPage(driver).ouvrir().total());
```

Attention : après le premier ajout, le message affiché est déjà « Souris ajouté au panier. ». L'attente de `ajouter` ne prouve donc rien pour les ajouts suivants. Ici, l'ajout est immédiat et le test est sûr. Sur un vrai serveur, il faudrait attendre le compteur du menu.

**5.** Il faut d'abord ouvrir le site : la mémoire `localStorage` appartient à une adresse.

```java
driver.get(Config.SITE);
((JavascriptExecutor) driver).executeScript(
    "localStorage.setItem('panier', JSON.stringify([{id:3, nom:'Écran', prix:189, q:2}]))");
assertEquals("378,00 €", new PanierPage(driver).ouvrir().total());
```

**6.** On travaille en centimes, avec des entiers, pour éviter les erreurs d'arrondi.

```java
new ProduitsPage(driver).ouvrir().ajouter("Clavier").ajouter("Écran");
PanierPage panier = new PanierPage(driver).ouvrir();
int somme = panier.details().stream()
    .mapToInt(l -> Integer.parseInt(l.montant().replaceAll("[^0-9]", ""))).sum();
assertEquals(Integer.parseInt(panier.total().replaceAll("[^0-9]", "")), somme);
```

Ce test ne remplace pas celui qui compare à une valeur calculée à la main : si toutes les lignes étaient fausses de la même façon, la somme resterait juste.

## 8. Bilan

Tu dois pouvoir répondre sans regarder :

- Pourquoi un localisateur `By` plutôt qu'un `WebElement` gardé dans la page ? *Un `By` est une description, il n'est jamais périmé.*
- Pourquoi `connecter` et `envoyer` ? *Deux intentions, deux résultats à attendre.*
- Où mettre une assertion sur le total ? *Dans le test, seul à connaître les achats.*
