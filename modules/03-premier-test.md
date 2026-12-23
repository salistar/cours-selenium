# 3. Écrire et lire son premier test
> Écrire un premier test complet, le lancer, lire un résultat vert puis un résultat rouge sans paniquer.

=== titre | Ton premier test
Module 3 : écrire, lancer, lire
@@ Ici Idriss Kriouile, Tech Lead Automation et QA. Ton poste est prêt, on écrit donc le premier test. Il sera court, mais complet. Et surtout, je veux que tu apprennes à lire deux choses : un résultat vert, et un résultat rouge. Le deuxième est le plus utile.

=== image | La page à tester
captures/web-1-connexion.png
La page de connexion de la boutique d'entraînement
@@ Voici la page d'accueil de notre boutique. On commence toujours par regarder la page à la main, avant d'écrire une ligne de code. On n'automatise bien que ce qu'on a compris.
@@[14,18,18,14] Il y a un grand titre, Connexion. C'est lui que notre premier test va vérifier.
@@[14,34,28,53] Il y a aussi deux champs, l'e-mail et le mot de passe, puis un bouton. On les utilisera un peu plus loin.
@@[14,87,36,12] En bas, le compte d'essai est écrit sur la page. C'est un compte inventé, fait pour l'entraînement. Dans un vrai projet, un mot de passe ne doit jamais apparaître dans le code.

=== schema | La forme d'un bon test
```mermaid
flowchart LR
  A["Préparer<br/>ouvrir la page"] --> B["Agir<br/>cliquer, écrire"]
  B --> C["Vérifier<br/>attendu = obtenu"]
  C --> D["Nettoyer<br/>fermer"]
```
@@ Presque tous les tests ont la même forme, en quatre temps.
@@[A] On prépare : on ouvre un navigateur, on va sur la bonne page.
@@[B] On agit : on fait le geste que l'on veut tester.
@@[C] On vérifie : on compare ce que la page montre avec ce qu'on attendait. Sans cette étape, le test ne teste rien. Il serait toujours vert, même avec un site cassé.
@@[D] Et on nettoie : on ferme le navigateur, que le test ait réussi ou non. Quand tu relis un test, cherche ces quatre temps. S'il en manque un, il y a un problème.

=== code | La classe de test
```java
package boutique;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

class PremierTest {

    @Test
    void laPageDeConnexionSOuvre() {
        // le contenu arrive à la diapo suivante
    }
}
```
@@ Un test Java est une méthode, rangée dans une classe. Regardons l'enveloppe d'abord.
@@[1] La ligne package dit dans quel dossier se trouve le fichier. Les deux doivent correspondre.
@@[3-9] Les imports disent d'où viennent les outils. Le premier vient de JUnit et sert à comparer. Les autres viennent de Selenium. Ton éditeur les ajoute tout seul, inutile de les apprendre.
@@[11] Le nom de la classe finit par Test. Ce n'est pas une décoration : Maven ne lance que les classes dont le nom suit cette règle.
@@[13,14] Enfin, l'annotation arobase Test marque la méthode à exécuter. Et le nom de la méthode raconte ce qu'on vérifie : la page de connexion s'ouvre.

=== code | Le contenu du test
```java
String site = System.getenv()
    .getOrDefault("URL_SITE", "http://localhost:4300");
ChromeOptions options = new ChromeOptions();
options.addArguments("--headless=new", "--window-size=1280,900");
WebDriver driver = new ChromeDriver(options);
try {
    driver.get(site);
    assertEquals("Connexion | Boutique TP", driver.getTitle());
    assertEquals("Connexion",
        driver.findElement(By.tagName("h1")).getText());
} finally {
    driver.quit();
}
```
@@ Et voici l'intérieur. Prends le temps de retrouver les quatre temps : préparer, agir, vérifier, nettoyer.
@@[1,2] L'adresse du site vient d'une variable d'environnement, avec une valeur par défaut. Le même test pourra donc viser un autre serveur, sans changer le code.
@@[3-5] On règle Chrome, puis on le démarre. Le mode headless veut dire sans fenêtre. On fixe aussi la taille, pour que la page ait la même forme sur toutes les machines.
@@[7] La méthode get ouvre la page et attend son chargement.
@@[8-10] Puis viennent deux vérifications : le titre de l'onglet, et le grand titre affiché dans la page.
@@[11-13] Enfin, quit ferme tout. Comme il est dans un bloc finally, il s'exécute même quand une vérification échoue. C'est une habitude à prendre dès le premier jour.

=== comparaison | close ou quit ?
## close
- Ferme la fenêtre active
- La session reste ouverte
- Utile quand il y a deux onglets
## quit
- Ferme toutes les fenêtres
- Termine la session et le pilote
- Obligatoire à la fin de chaque test
@@ Une précision sur la fermeture, parce que deux méthodes se ressemblent et que la question revient souvent en entretien.
@@[g] La méthode close ferme seulement la fenêtre active. On s'en sert quand un test ouvre un deuxième onglet.
@@[d] La méthode quit termine toute la session, et arrête aussi le pilote. À la fin d'un test, c'est toujours quit.

=== definition | L'assertion
Assertion
Vérification qui compare la valeur attendue et la valeur obtenue, et fait échouer le test si elles diffèrent.
assertEquals : d'abord ce que tu attends, ensuite ce que la page donne.
@@ Le mot assertion veut dire affirmation. Tu affirmes que le titre doit être celui-ci. Si c'est vrai, le test continue. Si c'est faux, il s'arrête et devient rouge.
@@ L'ordre des deux valeurs compte. D'abord l'attendu, ensuite l'obtenu. Si tu les inverses, le test marche encore, mais le message d'erreur dira exactement le contraire de la réalité, et la personne qui le lira cherchera au mauvais endroit.

=== terminal | Lancer le test
```console
PS> mvn -ntp test
[INFO] Compiling 1 source file with javac [debug release 17]
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] ---boutique.PremierTest - 6.652 s
[INFO]    '-- [OK] laPageDeConnexionSOuvre - 6.499 s
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
[INFO] Total time:  23.865 s
```
@@[1] On lance avec mvn test. L'option ntp cache les centaines de lignes de téléchargement. La première fois, sois patient : Maven récupère toutes les bibliothèques.
@@[2] Maven compile d'abord ton fichier. S'il y a une faute de frappe dans le code, il s'arrête ici.
@@[6,7] Ensuite, chaque test apparaît avec son nom et sa durée. Le mot OK entre crochets dit que le nôtre a réussi. Le premier passage a pris plus de six secondes, parce que Selenium préparait le pilote.
@@[11-13] En bas, le bilan. Un test lancé, zéro échec, zéro erreur, zéro ignoré. Et la phrase qu'on aime : build success. Regarde toujours le nombre de tests, pas seulement la couleur. Zéro test lancé, c'est vert aussi, et c'est un piège.

=== code | Agir sur la page
```java
driver.get(site);
driver.findElement(By.id("email")).sendKeys("testeur@example.com");
driver.findElement(By.id("mdp")).sendKeys("Secret123");
driver.findElement(By.cssSelector("form button")).click();

new WebDriverWait(driver, Duration.ofSeconds(5))
    .until(ExpectedConditions.urlContains("/produits"));

assertEquals("Produits | Boutique TP", driver.getTitle());
```
@@ Passons à un vrai geste d'utilisateur : se connecter.
@@[2,3] La méthode findElement trouve un champ, ici par son identifiant. La méthode sendKeys y tape du texte, touche après touche, comme au clavier.
@@[4] On clique ensuite sur le bouton du formulaire.
@@[6,7] Et là, attention. Après le clic, le navigateur appelle le serveur, puis change de page. Cela prend un peu de temps. On attend donc que l'adresse contienne le mot produits, avec un maximum de cinq secondes.
@@[9] Alors seulement, on vérifie le titre. Sans l'attente, on risquerait de lire l'ancien titre. Tout le module cinq sera consacré à ce sujet.

=== tableau | Les cinq gestes de base
| Geste | Méthode | À savoir |
|---|---|---|
| écrire | sendKeys | ajoute au texte déjà présent |
| vider un champ | clear | à faire avant d'écrire |
| cliquer | click | l'élément doit être visible |
| lire un texte | getText | seulement le texte affiché |
| lire un champ | getDomProperty | propriété value |
@@ Avec cinq gestes, tu couvres déjà la plupart des écrans. Voyons les pièges de chacun.
@@[1,2] Écrire ajoute au texte présent. Si le champ contient déjà quelque chose, vide-le d'abord avec clear.
@@[3] Cliquer demande un élément visible et accessible. Selenium fait défiler la page tout seul jusqu'à lui.
@@[4,5] Lire a deux formes. Pour un titre ou un paragraphe, getText donne le texte affiché. Mais pour un champ de saisie, getText renvoie toujours du vide. Il faut demander sa propriété value. C'est l'une des surprises les plus fréquentes chez les débutants.

=== terminal | Le même test, en rouge
```console
PS> mvn -ntp test
[INFO] ---boutique.PremierTest - 1.956 s
[INFO]    '-- [XX] laPageDeConnexionSOuvre - 1.748 s
[INFO] Results:
[ERROR] Errors:
[ERROR]   PremierTest.laPageDeConnexionSOuvre:20 » WebDriver
          unknown error: net::ERR_CONNECTION_REFUSED
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0
[INFO] BUILD FAILURE
```
@@ Maintenant, on casse volontairement. Pour ce lancement réel, le test visait une adresse où aucun site ne répond.
@@[3] Le test est marqué de deux croix. Il est rouge.
@@[5-7] Lis la ligne d'erreur dans l'ordre. D'abord la classe, puis la méthode, puis le numéro de ligne, ici vingt. C'est la ligne où tu dois regarder. Ensuite vient la cause : la connexion a été refusée. Tu connais déjà ce message, il parle du site.
@@[8] Et regarde le compteur. L'échec est rangé dans Errors, pas dans Failures. La différence a un sens, voyons-la tout de suite.

=== comparaison | Failure ou Error ?
## Failure : la vérification est fausse
- La page a répondu
- La valeur lue est différente
- Défaut du site, ou attendu faux
## Error : le test n'a pas pu finir
- Une exception a tout arrêté
- Aucune comparaison n'a eu lieu
- Site arrêté, élément absent, délai dépassé
@@ Maven classe les tests rouges dans deux tiroirs, et ce tri te donne déjà un début de réponse.
@@[g] Failure, un échec, veut dire que la comparaison a eu lieu et qu'elle est fausse. Le navigateur marche, la page est là, mais la valeur n'est pas la bonne. Soit le site a un défaut, soit ta valeur attendue est fausse.
@@[d] Error, une erreur, veut dire que le test s'est arrêté avant de comparer. Le site est éteint, l'élément n'existe pas, ou l'attente a dépassé son délai. Ici, on cherche ce qui a bloqué le chemin.

=== schema | Lire un échec de bas en haut
```mermaid
flowchart TD
  A["Build failure ?"] --> B["Combien de tests<br/>rouges sur le total ?"]
  B --> C["Failure ou Error ?"]
  C --> D["Quelle ligne<br/>de MON code ?"]
  D --> E["Que dit<br/>le message ?"]
  E --> F["Vérifier<br/>à la main"]
```
@@ Quand un test échoue, l'écran se remplit de texte. Voici une méthode, toujours la même, qui évite de se noyer.
@@[A,B] On part du bas. Est-ce que tout est rouge, ou seulement un test ? Si tout est rouge, c'est presque toujours l'environnement, pas ton code.
@@[C,D] Puis on regarde le tiroir, Failure ou Error, et on cherche la première ligne qui parle de tes fichiers. Les lignes internes de Java ou de JUnit, tu peux les ignorer.
@@[E,F] On lit le message en entier, même s'il est en anglais. Et enfin, on refait le geste à la main dans le navigateur. En quelques secondes, tu sais si le site a tort, ou si c'est ton test.

=== quiz | Le test toujours vert
Ce test ouvre la page, clique sur Ajouter, puis ferme le navigateur. Il est vert. Que prouve-t-il ?
A. Que le produit est bien dans le panier
B. Que le bouton existe et peut être cliqué
C. Que le total du panier est juste
Réponse : B
@@ Question. Un collègue a écrit un test qui ouvre la page, clique sur Ajouter, puis ferme le navigateur. Il est vert tous les jours. Que prouve-t-il ? A, que le produit est dans le panier. B, que le bouton existe et peut être cliqué. C, que le total est juste.
@@ Cherche les quatre temps du test, et demande-toi lequel manque.
@@ Réponse B, et rien de plus. Il manque la vérification. Si le panier ne se remplit plus jamais, ce test restera vert. C'est pire que pas de test du tout, parce qu'il donne une fausse confiance. A et C demandent chacune une assertion, sur le compteur ou sur le total.

=== exercice | Vérifie le menu
- Ouvre la page d'accueil de la boutique
- Le menu contient trois liens
- Vérifie leur texte et leur ordre, en une seule assertion
- Indice : findElements, au pluriel, renvoie une liste
@@ À toi d'écrire ton deuxième test. Le menu de la boutique contient trois liens. Vérifie leur texte et leur ordre avec une seule assertion. Un indice : la méthode findElements, au pluriel, renvoie une liste. Et si elle ne trouve rien, elle renvoie une liste vide, sans erreur.
@@ Mets la vidéo en pause et essaie vraiment. La correction arrive juste après.

=== code | La correction
```java
@Test
void leMenuContientTroisLiens(WebDriver driver) {
    driver.get(Config.SITE);

    List<String> liens = driver.findElements(By.cssSelector("nav a"))
        .stream().map(WebElement::getText).toList();

    assertEquals(List.of("Connexion", "Produits", "Panier (0)"), liens);
}
```
@@ Voici une solution. Elle fait partie des corrigés du projet, avec des outils que tu découvriras bientôt.
@@[5,6] On récupère tous les liens placés dans la navigation, puis on transforme chaque élément en texte. On obtient une liste de trois textes.
@@[8] Et on compare la liste entière. D'un seul coup, on vérifie le nombre, le texte et l'ordre. L'erreur fréquente serait de vérifier seulement qu'il y a trois liens. Un menu avec un mauvais texte passerait sans que personne ne le voie.

=== points | Résumé du module 3
- Préparer, agir, vérifier, nettoyer
- Pas d'assertion, pas de test
- Failure : valeur fausse. Error : test interrompu
- On lit un échec en partant du bas
@@ Voilà, tu as écrit de vrais tests. Souviens-toi des quatre temps : préparer, agir, vérifier, nettoyer.
@@ Un test sans assertion ne teste rien, même s'il est vert.
@@ Failure signale une valeur différente, Error signale un test interrompu. Ce tri t'oriente dès la première seconde.
@@ Et on lit un échec calmement, en partant du bas. Dans le module quatre, on s'attaque à la question que tout le monde se pose : comment désigner un élément de façon stable, pour que le test ne casse pas à chaque changement de la page ?
