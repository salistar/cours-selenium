# 7. Ranger son code avec le Page Object
> Séparer l'histoire du test et les détails de la page, pour corriger à un seul endroit quand l'écran change.

=== titre | Le Page Object
Module 7 : une page du site, une classe
@@ Ici Idriss Kriouile, Tech Lead Automation et QA. Jusqu'ici, nos tests contiennent tout : les sélecteurs, les attentes, les gestes et les vérifications. Avec trois tests, ça passe. Avec deux cents, un simple identifiant qui change te coûte une journée. On va ranger tout ça.

=== code | Le problème : tout est mélangé
```java
@Test
void total() {
    driver.get(SITE + "/produits");
    attente.until(ExpectedConditions.numberOfElementsToBeMoreThan(
        By.cssSelector("[data-testid='produit']"), 0));
    driver.findElement(By.cssSelector(
        "button[aria-label='Ajouter Clavier']")).click();
    attente.until(ExpectedConditions.textToBe(
        By.cssSelector("[role='status']"),
        "Clavier ajouté au panier."));
    driver.get(SITE + "/panier");
    assertEquals("49,90 €", driver.findElement(
        By.cssSelector("[data-testid='total']")).getText());
}
```
@@ Lis ce test. Il fonctionne, il est même correct. Mais essaie de dire en une phrase ce qu'il vérifie. Pas facile, n'est-ce pas ?
@@[3-5] D'abord, une attente sur la liste.
@@[6-10] Puis un clic, et encore une attente.
@@[11-13] Et enfin la vérification, cachée derrière un sélecteur. L'histoire est simple : j'ajoute un clavier, le total vaut quarante-neuf euros quatre-vingt-dix. Mais elle est noyée dans les détails techniques. Et ces mêmes lignes seront copiées dans dix autres tests, avec les mêmes sélecteurs, et les mêmes erreurs à corriger dix fois.

=== definition | Le Page Object
Page Object
Classe qui représente une page du site. Elle cache les sélecteurs et propose des actions du métier.
Le test écrit produits.ajouter("Clavier"), sans savoir où est le bouton.
@@ La solution s'appelle le Page Object, un objet page. L'idée est simple : une page du site, une classe Java.
@@ La classe connaît les détails : les sélecteurs, les attentes, les clics. À l'extérieur, elle propose seulement des actions que tout le monde comprend : ouvrir, chercher, ajouter, vider. Le test raconte l'histoire, la page s'occupe de la technique.

=== schema | Qui parle à qui
```mermaid
flowchart LR
  T["PanierTest<br/>histoire, vérifications"] --> P["ProduitsPage<br/>PanierPage"]
  P --> B["PageBase<br/>attentes communes"]
  B --> S["WebDriver"]
```
@@ Voici l'organisation de notre projet, en quatre étages.
@@[T] Tout à gauche, le test. Il ne contient aucun sélecteur. Si tu y vois un By, quelque chose est mal rangé.
@@[P] Il parle aux pages, une classe pour les produits, une autre pour le panier.
@@[B] Ce que toutes les pages savent faire est placé dans une classe commune, Page Base.
@@[S] Et c'est elle, avec les pages, qui parle à Selenium. Le jour où un identifiant change, on corrige une ligne dans une page, et les dix tests qui l'utilisent sont réparés d'un coup.

=== code | La base commune
```java
public abstract class PageBase {
    protected final WebDriver driver;
    protected final WebDriverWait attente;

    protected PageBase(WebDriver driver) {
        this.driver = driver;
        this.attente = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    protected void aller(String chemin) {
        driver.get(Config.SITE + chemin);
    }

    protected WebElement visible(By localisateur) {
        return attente.until(ExpectedConditions
            .visibilityOfElementLocated(localisateur));
    }
}
```
@@ Commençons par la base. Elle contient ce dont toutes les pages ont besoin.
@@[2-8] Le navigateur et l'attente. Ils sont donnés une seule fois, à la création de la page.
@@[10-12] La méthode aller ouvre un chemin du site. L'adresse complète vient de la configuration, à un seul endroit.
@@[14-17] Et la méthode visible, toute petite, mais très utilisée. Elle attend un élément, puis le rend. Grâce à elle, presque toutes les lectures du projet sont protégées contre les délais, sans que personne n'ait à y penser.

=== code | La page des produits
```java
public class ProduitsPage extends PageBase {
    private static final By CARTES =
        By.cssSelector("[data-testid='produit']");
    private static final By STATUT = By.cssSelector("[role='status']");

    public ProduitsPage ouvrir() {
        aller("/produits");
        attente.until(numberOfElementsToBeMoreThan(CARTES, 0));
        return this;
    }

    public ProduitsPage ajouter(String produit) {
        bouton(produit).click();
        attente.until(textToBe(STATUT, produit + " ajouté au panier."));
        return this;
    }
    // bouton(), chercher(), noms(), statut()...
}
```
@@ Voici un extrait de la page des produits. Elle hérite de la base.
@@[2-4] En haut, les localisateurs. Ils sont privés : personne d'autre ne peut les utiliser. Et ce sont des descriptions, pas des éléments. Souviens-toi du module précédent, une description n'est jamais périmée.
@@[6-10] La méthode ouvrir ne rend la main que lorsque la liste est remplie. Tous les tests qui l'appellent sont donc protégés du délai de quatre cents millisecondes.
@@[12-16] La méthode ajouter clique, puis attend le message de confirmation. Elle ne se termine que quand l'action est vraiment finie. C'est la règle la plus importante de ce module.

=== code | Le test, après rangement
```java
@Test
@DisplayName("le total additionne les lignes et les quantités")
void total(WebDriver driver) {
    new ProduitsPage(driver).ouvrir()
        .ajouter("Clavier").ajouter("Souris").ajouter("Clavier");

    PanierPage panier = new PanierPage(driver).ouvrir();

    assertEquals(List.of("Clavier × 2", "Souris × 1"),
        panier.lignes());
    assertEquals("119,70 €", panier.total());
}
```
@@ Et voilà le test, une fois rangé. Il en fait plus qu'avant, et pourtant il se lit d'une traite.
@@[4,5] J'ouvre les produits, j'ajoute un clavier, une souris, et encore un clavier. Les appels s'enchaînent, parce que chaque action rend la page.
@@[7] J'ouvre le panier.
@@[9-11] Je vérifie les deux lignes, puis le total. D'où vient cent dix-neuf euros soixante-dix ? De deux fois quarante-neuf quatre-vingt-dix, plus dix-neuf quatre-vingt-dix, calculé à la main. Ne recopie jamais la valeur affichée par le site : si le site se trompe, ton test se tromperait avec lui.

=== terminal | Quatre règles du panier, quatre tests
```console
PS> mvn -ntp test "-Dtest=PanierTest"
[INFO] ---Panier - 7.095 s
[INFO]  +-- [OK] un produit épuisé ne peut pas être ajouté - 1.884 s
[INFO]  +-- [OK] ajouter un produit met à jour le message et le compteur
[INFO]  +-- [OK] le total additionne les lignes et les quantités - 1.797 s
[INFO]  '-- [OK] vider le panier remet tout à zéro - 1.698 s
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```
@@ On lance la classe du panier. Quatre règles du métier, quatre tests verts.
@@[3-6] Regarde les noms. Même sans connaître Java, tu comprends ce que fait la boutique : un produit épuisé ne peut pas être ajouté, le total additionne les lignes et les quantités. Cette liste devient une documentation vivante du produit.
@@ C'est l'annotation Display Name qui donne ces phrases. Écris-les comme une règle, pas comme une action technique. Le jour où l'une devient rouge, tout le monde saura quelle promesse n'est plus tenue.

=== comparaison | Ce qui va où
## Dans la page
- Les localisateurs
- Les attentes
- Les actions : ajouter, chercher, vider
- Les lectures : total, lignes, statut
## Dans le test
- L'histoire, étape par étape
- Les données utilisées
- Les vérifications
- Un nom qui dit la règle
@@ La question revient toujours en équipe : ce code, je le mets où ?
@@[g] Dans la page, tout ce qui dépend de l'écran : les localisateurs, les attentes, les actions et les lectures. Une lecture rend une valeur, elle ne juge pas.
@@[d] Dans le test, ce qui dépend du métier : l'histoire, les données et les vérifications. Si tu mets une assertion dans la méthode ajouter, tu ne pourras plus t'en servir pour tester un refus. La page peut seulement vérifier qu'elle est bien chargée.

=== points | Quatre règles de conception
- Une méthode décrit une intention, pas un clic
- Une action attend son propre effet
- Changer de page rend la nouvelle page
- Un bloc répété devient un composant
@@ Voici quatre règles simples, faciles à contrôler quand tu relis le code d'un collègue.
@@ Un nom de méthode dit une intention. Connecter, c'est bien. Cliquer sur le bouton bleu, c'est mal, parce que le bouton sera peut-être vert demain.
@@ Une action attend son effet. Quand ajouter se termine, le produit est dans le panier. Celui qui l'appelle n'a rien à attendre.
@@ Quand une action mène à une autre page, elle rend l'objet de cette page. Ainsi, connecter rend la page des produits, et l'éditeur te propose tout de suite les bonnes méthodes.
@@ Enfin, un morceau d'écran répété, comme une ligne de panier, mérite sa propre petite classe.

=== code | Un composant pour chaque ligne
```java
public class LignePanier {
    private final WebElement racine;

    LignePanier(WebElement racine) { this.racine = racine; }

    public String nom() {
        return racine.findElement(By.tagName("h2")).getText();
    }

    public String montant() {
        return racine.findElement(By.tagName("span")).getText();
    }
}
// dans PanierPage
public List<LignePanier> details() {
    return driver.findElements(ARTICLES).stream()
        .map(LignePanier::new).toList();
}
```
@@ Voyons justement ce composant. Il ne représente pas une page entière, mais une seule ligne du panier.
@@[2-4] Il reçoit sa racine, c'est-à-dire l'élément qui entoure la ligne.
@@[6-12] Toutes ses recherches partent de cette racine. Le nom et le montant viennent donc toujours de la même ligne, on ne peut pas les mélanger.
@@[14-18] Et la page rend une liste de lignes, prête à être parcourue. Une limite à connaître : ici, on garde un élément, et non une description. Si le panier se redessine, il faut redemander la liste.

=== schema | L'écran change, qu'est-ce qui casse ?
```mermaid
flowchart TD
  X["L'id du bouton<br/>Vider change"] --> P["PanierPage<br/>1 ligne à corriger"]
  P --> T1["panier vidé"]
  P --> T2["parcours d'achat"]
  P --> T3["captures d'écran"]
  T1 --> V["Aucun test<br/>à modifier"]
  T2 --> V
  T3 --> V
```
@@ Faisons un exercice de pensée. Demain, l'équipe renomme l'identifiant du bouton Vider le panier. Que se passe-t-il ?
@@[X,P] Le test échoue, c'est normal. Tu ouvres la page du panier, tu corriges une seule ligne, et tu relances.
@@[T1,T2,T3] Tous les tests qui vident le panier sont réparés, sans qu'on touche à aucun d'eux. Sans Page Object, il aurait fallu chercher cet identifiant dans tous les fichiers, avec le risque d'en oublier un. C'est exactement pour ce moment que l'on range son code. Et c'est aussi un bon argument face à une équipe qui trouve que toutes ces classes prennent du temps à écrire.

=== terminal | Le même cas, en vrai
```console
# PanierPage : data-testid='total' remplacé par 'somme'
PS> mvn -ntp test "-Dtest=PanierTest#total"
[INFO] ---Panier - 7.521 s
[INFO]  '-- [XX] le total additionne les lignes et les quantités - 7.376 s
[ERROR] Errors:
[ERROR]   PanierTest.total:48 » Timeout Expected condition failed:
    waiting for visibility of element found by
    By.cssSelector: [data-testid='somme'], but...
    (tried for 5 seconds with 500 milliseconds interval)
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0
```
@@ Voici la même situation, jouée pour de vrai. Dans la page du panier, le repère du total a été remplacé par un mot qui n'existe pas dans le site.
@@[4] Le test a duré plus de sept secondes, au lieu de deux. Un test qui devient soudain lent attend souvent quelque chose qui n'existe plus.
@@[6-9] Le message donne le sélecteur exact, recopié tel quel. Tu le cherches dans ton projet, et tu ne trouves qu'un seul fichier. On remet le bon mot, on relance, c'est vert. Voilà ce que t'apporte un code bien rangé : une panne claire, et une réparation d'une minute.

=== points | Les pièges du Page Object
- La classe géante qui décrit tout le site
- Les sélecteurs publics, utilisés partout
- Les assertions cachées dans les pages
- L'annotation FindBy, courante dans les vieux projets
@@ Le modèle est simple, mais les mêmes erreurs reviennent dans beaucoup de projets.
@@ La classe de mille lignes, qui contient tout. Découpe-la en pages et en composants.
@@ Les localisateurs publics. Dès qu'un test s'en sert, tu perds tout l'avantage du rangement.
@@ Les assertions dans les pages, qui rendent une méthode inutilisable dans un autre contexte.
@@ Et enfin Page Factory, avec son annotation Find By. Ce n'est pas une faute, et tu la croiseras souvent. Mais les attentes et les paramètres y sont moins naturels. Dans un projet neuf, préfère de simples objets By. Dans un projet existant, inutile de tout réécrire.

=== quiz | Où mettre cette ligne ?
Tu veux vérifier que le total vaut 119,70 €. Où places-tu l'assertion ?
A. Dans PanierPage, méthode ouvrir
B. Dans PageBase, pour tous les tests
C. Dans la méthode de test
Réponse : C
@@ Petite question de rangement. Tu veux vérifier que le total vaut cent dix-neuf euros soixante-dix. Où places-tu l'assertion ? A, dans la page du panier, au moment de l'ouvrir. B, dans la base commune. C, dans la méthode de test.
@@ Demande-toi qui connaît le contenu du panier : la page, ou l'histoire racontée par le test ?
@@ Réponse C. Seul le test sait qu'on a acheté deux claviers et une souris. Si l'assertion était dans ouvrir, on ne pourrait plus ouvrir un panier avec un autre contenu. Et dans la base commune, elle s'appliquerait à toutes les pages, même à la page de connexion.

=== exercice | Écris la page de connexion
- Localisateurs : #email, #mdp, bouton du formulaire
- envoyer(email, motDePasse) : remplit et clique
- connecter(...) : envoie, attend, rend ProduitsPage
- Pourquoi deux méthodes au lieu d'une ?
@@ À toi d'écrire la page de connexion. Elle a trois localisateurs et deux méthodes. La première, envoyer, remplit le formulaire et clique. La seconde, connecter, appelle la première, attend la page des produits, et la rend. Et explique pourquoi on a besoin des deux.
@@ Mets la vidéo en pause. C'est l'étape la plus formatrice du deuxième TP.

=== code | La correction
```java
public ConnexionPage envoyer(String email, String motDePasse) {
    visible(EMAIL).sendKeys(email);
    driver.findElement(MOT_DE_PASSE).sendKeys(motDePasse);
    driver.findElement(BOUTON).click();
    return this;
}

public ProduitsPage connecter(String email, String motDePasse) {
    envoyer(email, motDePasse);
    attente.until(ExpectedConditions.urlContains("/produits"));
    return new ProduitsPage(driver);
}
```
@@[1-6] La méthode envoyer reste neutre. Elle ne sait pas si la connexion va réussir, et elle rend la même page. On s'en servira pour tester un mauvais mot de passe.
@@[8-12] La méthode connecter raconte une réussite. Elle attend la bonne adresse, et rend la page d'arrivée. Deux méthodes, parce qu'il y a deux intentions, et que chacune attend un résultat différent. Une seule méthode qui rendrait vrai ou faux ne dirait jamais pourquoi la connexion a échoué.

=== points | Résumé du module 7
- Une page du site, une classe
- Le test raconte, la page exécute
- Chaque action attend son effet
- Un changement d'écran, une seule correction
@@ Voilà ton projet rangé. Une page du site correspond à une classe, avec des localisateurs privés.
@@ Le test raconte une histoire et vérifie, la page fait le travail technique.
@@ Chaque action attend son propre effet, donc personne n'ajoute d'attente ailleurs.
@@ Et quand l'écran change, tu corriges une ligne. Reste une question : d'où viennent les données ? Trois mots de passe faux, est-ce trois tests à recopier ? Non. Dans le module huit, on parle de données de test, de tests paramétrés, et d'isolation.
