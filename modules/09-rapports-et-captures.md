# 9. Des échecs qui s'expliquent : captures et rapports
> Enregistrer une preuve à chaque échec, mener une enquête sur un cas réel et publier un rapport lisible.

=== titre | Des échecs qui s'expliquent
Module 9 : captures, rapports, enquête
@@ Ici Idriss Kriouile, Tech Lead Automation et QA. Un test rouge sans explication, c'est du temps perdu pour toute l'équipe. Dans ce module, on fait en sorte que chaque échec arrive avec ses preuves. Puis on mène ensemble une vraie enquête, du message d'erreur jusqu'à la décision.

=== points | Ce qu'il faut garder à chaque échec
- Une image de la page
- Le HTML au même instant
- L'adresse affichée
- Le message et la ligne du test
@@ Imagine : il est huit heures, la série de la nuit a un test rouge, et la page n'existe plus. De quoi as-tu besoin pour comprendre ?
@@ D'abord une image. Très souvent, elle donne déjà la direction : mauvaise page, bannière, message d'erreur.
@@ Ensuite le code HTML, pour vérifier un sélecteur qui ne trouvait rien.
@@ L'adresse affichée, qui dit si le test était au bon endroit.
@@ Et bien sûr, le message et le numéro de ligne, que JUnit te donne déjà. Selenium, lui, n'enregistre ni vidéo, ni trace. C'est donc à nous de préparer ces preuves, et on ne le fait qu'une fois, au bon endroit.

=== code | Prendre les preuves
```java
private void garderLesPreuves(WebDriver driver,
        ExtensionContext contexte) throws Exception {
    Path dossier = Files.createDirectories(
        Path.of("target", "preuves"));
    String nom = contexte.getRequiredTestClass().getSimpleName()
        + "-" + contexte.getRequiredTestMethod().getName();

    byte[] image = ((TakesScreenshot) driver)
        .getScreenshotAs(OutputType.BYTES);
    Files.write(dossier.resolve(nom + ".png"), image);
    Files.writeString(dossier.resolve(nom + ".html"),
        driver.getPageSource());

    Allure.addAttachment("Capture au moment de l'échec",
        "image/png", new ByteArrayInputStream(image), "png");
}
```
@@ Voici la méthode, placée dans l'extension du module précédent, celle qui fournit le navigateur.
@@[3-6] Elle crée un dossier, puis fabrique un nom avec la classe et la méthode. En ouvrant le dossier, tu sais tout de suite quel test est concerné.
@@[8-10] La capture est une seule instruction. On demande l'image sous forme d'octets, puis on l'écrit dans un fichier.
@@[11,12] On ajoute le code HTML de la page.
@@[14,15] Et on donne la même image à Allure, notre outil de rapport. Aucun test n'a été modifié. Tous en profitent, y compris ceux que tes collègues écriront le mois prochain.

=== schema | L'ordre est essentiel
```mermaid
flowchart LR
  A["Ouvrir le<br/>navigateur"] --> B["Exécuter<br/>le test"]
  B --> C{"Échec ?"}
  C -->|oui| D["Capturer"]
  C -->|non| E["quit"]
  D --> E
```
@@ À quel moment prendre la photo ? C'est le piège le plus courant.
@@[A,B] On ouvre, on exécute.
@@[C,D] S'il y a un échec, on capture tout de suite, pendant que la page est encore là.
@@[E] Et seulement après, on ferme. Beaucoup de projets ferment le navigateur dans une méthode de nettoyage, puis essaient de prendre la photo plus tard. À ce moment là, la session n'existe plus. Au lieu de la capture, tu obtiens une deuxième erreur, no such session, qui cache la première. Une seule classe doit donc s'occuper des deux : capturer, puis fermer.

=== terminal | L'affaire du total faux
```console
PS> mvn -ntp clean test "-Dtest=PanierTest,ConnexionTest,RechercheTest"
Preuves enregistrées : target/preuves/PanierTest-total.png et .html
[INFO] ---Panier - 6.345 s
[INFO]  +-- [OK] un produit épuisé ne peut pas être ajouté - 1.410 s
[INFO]  +-- [OK] ajouter un produit met à jour le message et le compteur
[INFO]  +-- [XX] le total additionne les lignes et les quantités - 1.742 s
[INFO]  '-- [OK] vider le panier remet tout à zéro - 1.601 s
[ERROR] Failures:
[ERROR]   PanierTest.total:48 expected: <120,70 €> but was: <119,70 €>
[ERROR] Tests run: 14, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```
@@ Place à l'enquête. Voici une exécution réelle, avec quatorze tests et un échec. Applique la méthode du module trois : on part du bas.
@@[10,11] Un seul échec sur quatorze. L'environnement va bien, le problème est localisé. Et il est rangé dans Failures, donc la page a répondu.
@@[9] La ligne à ouvrir est la quarante-huitième du test du panier. Le test attendait cent vingt euros soixante-dix, la page affichait cent dix-neuf soixante-dix.
@@[2] Et tout en haut, notre extension annonce qu'elle a enregistré des preuves. La question est maintenant : qui a raison, le test, ou le site ?

=== image | La pièce à conviction
captures/web-preuve.png
La capture prise automatiquement au moment de l'échec
@@ On ouvre l'image enregistrée. La page est la bonne, elle est complète, il n'y a pas de message d'erreur.
@@[14,35,72,36] Deux claviers pour quatre-vingt-dix-neuf euros quatre-vingts, une souris pour dix-neuf quatre-vingt-dix.
@@[14,71,18,11] Total affiché : cent dix-neuf euros soixante-dix. Prends une calculatrice. Deux fois quarante-neuf quatre-vingt-dix, plus dix-neuf quatre-vingt-dix, cela fait bien cent dix-neuf soixante-dix. Le site a raison. C'est la valeur attendue, dans le test, qui est fausse. On corrige le test, et on relance.

=== schema | La méthode d'enquête
```mermaid
flowchart LR
  A["Lire le message<br/>et la ligne"] --> B["Ouvrir la capture"]
  B --> C{"La page est-elle<br/>dans le bon état ?"}
  C -->|non| D["Attente, données<br/>ou site en panne"]
  C -->|oui| E{"La valeur attendue<br/>est-elle juste ?"}
  E -->|non| F["Corriger le test"]
  E -->|oui| G["Défaut du site :<br/>ouvrir un ticket"]
```
@@ Cette enquête suit toujours le même chemin, et tu peux l'afficher près de ton écran.
@@[A,B] Tu lis le message et la ligne, puis tu ouvres la capture.
@@[C,D] La page est-elle dans le bon état ? Si elle affiche encore Chargement, ou une erreur du serveur, cherche du côté de l'attente, des données ou de l'environnement.
@@[E,F] Si la page est bonne, vérifie la valeur attendue avec la règle du métier. Pas avec ton intuition, avec la règle. Si l'attendu est faux, corrige le test.
@@[G] Et s'il est juste, bravo, ton test vient de trouver un défaut. Tu ouvres un ticket, avec la capture.

=== terminal | La pile d'appels, sans paniquer
```console
boutique.tests.PanierTest.total(WebDriver) <<< FAILURE!
org.opentest4j.AssertionFailedError:
    expected: <120,70 €> but was: <119,70 €>
  at org.junit.jupiter.api.AssertionFailureBuilder.build(...:151)
  at org.junit.jupiter.api.AssertEquals.failNotEqual(...:197)
  at org.junit.jupiter.api.Assertions.assertEquals(...:1145)
  at boutique.tests.PanierTest.total(PanierTest.java:48)
  at java.base/java.lang.reflect.Method.invoke(Method.java:569)
```
@@ Parfois, tu devras lire le rapport complet, rangé dans le dossier surefire reports. Il contient une pile d'appels, stack trace en anglais. Elle fait peur, mais elle se lit en dix secondes.
@@[1-3] En haut, le test concerné et le message.
@@[4-6] Ensuite, des lignes de JUnit. Ce n'est pas ton code, passe.
@@[7] Et voilà la première ligne qui parle de ta boutique, avec le fichier et le numéro. C'est la seule qui t'intéresse. Cherche toujours ton propre nom de paquet, ici boutique, et ignore le reste.

=== code | Écouter les erreurs JavaScript
```java
List<String> erreurs = new CopyOnWriteArrayList<>();
((RemoteWebDriver) driver).script()
    .addJavaScriptErrorHandler(e -> erreurs.add(e.getText()));

new ProduitsPage(driver).ouvrir().ajouter("Clavier");
new PanierPage(driver).ouvrir().vider();

assertEquals(List.of(), erreurs);
```
@@ Une page peut sembler parfaite et cacher une erreur de programme. L'utilisateur ne voit rien, mais une fonction est peut-être morte. Avec BiDi, on peut l'entendre.
@@[1-3] Avant d'ouvrir la page, on s'abonne aux erreurs JavaScript, et on les range dans une liste. Le type de cette liste est particulier, parce que les événements arrivent depuis un autre fil d'exécution.
@@[5,6] Puis on fait un parcours normal, un achat, puis un panier vidé.
@@[8] À la fin, la liste doit être vide. Ajoute ce contrôle à un ou deux grands parcours, et tu verras ce que les autres tests ne voient pas.

=== terminal | Fabriquer un rapport simple
```console
PS> mvn -ntp surefire-report:report-only
[INFO] --- surefire-report:3.7.0:report-only ...
[INFO] BUILD SUCCESS
[INFO] Total time:  8.436 s

PS> Invoke-Item target\reports\surefire.html
```
@@ La console, c'est bien pour toi. Pour partager avec l'équipe, il faut une page.
@@[1-4] Maven sait la fabriquer, à partir des résultats déjà enregistrés, sans relancer les tests. Attention à l'interprétation : ici, build success veut dire que le rapport est fabriqué. Ton rapport peut très bien contenir des tests rouges.
@@[6] On ouvre ensuite le fichier dans le navigateur. Pas de serveur, pas de compte, une simple page HTML que tu peux joindre à un message.

=== image | Le rapport de Maven
captures/web-rapport.png
Le résumé de la série rouge : 14 tests, 1 échec
@@ Voici ce rapport, pour notre série rouge.
@@[1,30,98,9] En haut, le résumé : quatorze tests, zéro erreur, un échec, quatre-vingt-douze virgule neuf pour cent de réussite.
@@[1,82,98,17] En bas, une ligne par classe. La classe du panier est marquée en échec, avec ses quatre tests. C'est sobre, mais c'est suffisant pour un petit projet. Une remarque de méthode : un taux de réussite ne veut rien dire tout seul. Un seul échec sur le paiement peut être plus grave que dix échecs sur une page d'aide.

=== image | Le rapport Allure
captures/web-allure-1.png
La même série dans Allure 3
@@ Pour aller plus loin, il y a Allure, un outil libre très utilisé. Voici la même série, avec la même erreur.
@@[14,14,72,14] En haut, les totaux, et la place pour les tests instables et les tests relancés.
@@[15,56,70,36] En dessous, l'arbre des tests, avec leurs noms en français et leur durée. En un clic, tu ouvres celui qui est rouge.
@@ Un conseil pratique : n'ouvre pas ce rapport par un double clic, il resterait sur Loading. Le navigateur interdit à une page locale de lire d'autres fichiers. La commande mvn, allure, deux points, serve lance un petit serveur et ouvre la page pour toi.

=== image | Tout au même endroit
captures/web-allure-2.png
Le test en échec, avec son message et ses pièces jointes
@@ Voici le détail du test rouge. Les informations sur la machine ont été masquées pour cette capture.
@@[15,23,70,12] En haut, le message : attendu, obtenu.
@@[15,60,70,8] Et plus bas, les pièces jointes ajoutées par notre extension : la capture au moment de l'échec, et l'adresse de la page.
@@[17,71,68,24] La pile d'appels est là aussi, un peu plus bas, dans le corps du test. Un développeur qui n'a jamais lancé tes tests peut comprendre le problème avec ce seul écran. C'est le but d'un bon rapport : éviter une réunion.

=== tableau | Quel rapport pour quel besoin ?
| Besoin | Outil |
|---|---|
| vérifier vite sur son poste | la console |
| envoyer une page simple | surefire.html |
| captures jointes et historique | Allure |
| nourrir le serveur d'intégration | fichiers XML de surefire |
@@ Alors, lequel choisir ? Cela dépend de la personne qui lit.
@@[1,2] Pour toi, la console suffit. Pour un collègue, la page de Maven fait l'affaire.
@@[3] Pour une équipe entière, avec des captures et un historique, prends Allure.
@@[4] Et il existe un quatrième lecteur, qui n'est pas humain : le serveur d'intégration. Lui, il lit les fichiers XML que Maven écrit à chaque lancement. On s'en servira dans le module douze.

=== quiz | Une seule capture pour dix échecs
Un test paramétré échoue sur 3 lignes de données, mais il n'y a qu'une capture. Pourquoi ?
A. Selenium limite le nombre de captures
B. Les trois fichiers portent le même nom
C. Les deux autres échecs sont imaginaires
Réponse : B
@@ Voici un petit défaut caché dans notre extension. Un test paramétré échoue sur trois lignes de données, mais dans le dossier, il n'y a qu'une seule capture. Pourquoi ? A, Selenium limite le nombre de captures. B, les trois fichiers portent le même nom. C, les deux autres échecs sont imaginaires.
@@ Relis dans ta tête comment le nom du fichier est fabriqué.
@@ Réponse B. Le nom utilise la classe et la méthode. Or, les trois cas partagent la même méthode, donc chaque capture écrase la précédente. Pour corriger, on ajoute au nom l'identifiant unique du test, que JUnit fournit. Dans Allure, le problème n'existe pas, car chaque test garde ses propres pièces jointes.

=== exercice | Test ou site ?
- Le test « produit épuisé » échoue
- Attendu : Épuisé. Obtenu : Ajouter
- La capture montre bien le bouton « Ajouter » pour le casque
- Que vérifies-tu avant d'ouvrir un ticket ?
@@ Une enquête pour toi. Le test du produit épuisé échoue. Il attendait le texte Épuisé, il a lu Ajouter. La capture confirme : le casque peut être acheté. Que vérifies-tu avant d'ouvrir un ticket ?
@@ Mets la vidéo en pause, et suis le schéma de l'enquête. Il y a deux explications possibles.

=== comparaison | La correction
## Le stock a changé
- L'API renvoie 5 casques
- Le site a raison
- Le test dépend d'une donnée fragile
- Action : préparer sa donnée
## Le stock vaut toujours 0
- L'API renvoie 0 casque
- La page a tort
- Le test a trouvé un défaut
- Action : ticket avec capture et réponse
@@ Tout dépend du stock réel. On interroge donc l'API des produits, ce qui prend deux secondes.
@@[g] Si elle annonce cinq casques, quelqu'un a changé les données. Le site a raison, et c'est le test qui est fragile. Il doit préparer lui-même un produit épuisé.
@@[d] Si elle annonce zéro, la page se trompe. C'est un défaut, et tu ouvres un ticket avec la capture et la réponse de l'API. L'erreur à ne jamais faire : changer la valeur attendue, juste pour que le test redevienne vert.

=== points | Résumé du module 9
- Une capture automatique, prise avant la fermeture
- Message, capture, règle du métier : dans cet ordre
- Un rapport adapté à la personne qui le lit
- On ne modifie jamais un attendu sans comprendre
@@ On résume. Une seule classe capture puis ferme, et tous les tests en profitent.
@@ Pour enquêter, tu lis le message, tu ouvres la capture, tu compares avec la règle du métier.
@@ Tu choisis le rapport selon le lecteur : console, page simple ou Allure.
@@ Et tu ne touches pas à une valeur attendue sans avoir compris. Tes tests parlent clairement. Il est temps de les faire aller plus vite, et sur d'autres navigateurs. Dans le module dix : Edge, le parallélisme, et Selenium Grid.
