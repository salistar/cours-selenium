# 8. Maîtriser ses données de test
> Lancer un même test avec plusieurs données, isoler chaque test et préparer un état sans passer par l'écran.

=== titre | Les données de test
Module 8 : paramétrer, isoler, préparer
@@ Ici Idriss Kriouile, Tech Lead Automation et QA. Un test, c'est une histoire plus des données. Et ce sont souvent les données qui font échouer les suites les mieux écrites. Aujourd'hui, on apprend à les varier, à les isoler, et à les préparer rapidement.

=== code | Un fichier de données
```text
email,motDePasse,cas
testeur@example.com,MauvaisCode,mot de passe faux
inconnu@example.com,Secret123,compte inconnu
testeur@example.com,secret123,mauvaise casse
```
@@ Prenons la connexion refusée. Il y a plusieurs façons de se tromper, et le site doit toujours répondre la même chose. On pourrait copier trois fois le test. On va plutôt écrire les données dans un fichier.
@@[1] C'est un fichier CSV, des valeurs séparées par des virgules, que tu peux ouvrir dans un tableur. La première ligne donne le nom des colonnes.
@@[2-4] Puis une ligne par cas : un mauvais mot de passe, un compte inconnu, et une faute de majuscule. Remarque la troisième colonne. Elle ne sert pas au test, elle sert à la personne qui lira le rapport.

=== code | Le test paramétré
```java
@ParameterizedTest(name = "refus : {2}")
@CsvFileSource(resources = "/connexions-refusees.csv",
               numLinesToSkip = 1)
void connexionRefusee(String email, String motDePasse,
                      String cas, WebDriver driver) {
    ConnexionPage page = new ConnexionPage(driver)
        .ouvrir().envoyer(email, motDePasse);

    assertEquals("E-mail ou mot de passe incorrect.",
        page.messageErreur());
    assertEquals("Connexion | Boutique TP", driver.getTitle());
}
```
@@ Et voici le test, écrit une seule fois. JUnit va l'exécuter pour chaque ligne du fichier.
@@[1] L'annotation change : ce n'est plus Test, mais Parameterized Test. Et le nom utilise la troisième colonne. Les colonnes se comptent à partir de zéro, donc la troisième porte le numéro deux.
@@[2,3] On indique le fichier, et on saute la ligne de titre.
@@[4,5] Chaque colonne arrive dans un paramètre, dans l'ordre.
@@[6-11] Le reste ne change pas. On vérifie le message, et on vérifie qu'on est toujours sur la page de connexion. Le message d'erreur ne dit pas si c'est l'e-mail ou le mot de passe qui est faux, et c'est voulu : ce serait une aide pour un pirate.

=== terminal | Trois lignes, trois tests
```console
PS> mvn -ntp test "-Dtest=ConnexionTest"
[INFO] ---Connexion - 6.244 s
[INFO]  +-- [OK] champs vides : le navigateur bloque l'envoi - 1.634 s
[INFO]  +--.--connexionRefusee(String, String, String, WebDriver)
[INFO]  |  +-- [OK] refus : mot de passe faux - 1.135 s
[INFO]  |  +-- [OK] refus : compte inconnu - 1.085 s
[INFO]  |  '-- [OK] refus : mauvaise casse - 1.079 s
[INFO]  '-- [OK] un compte valide arrive sur les produits - 1.077 s
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
```
@@ Dans le résultat, chaque ligne du fichier devient un test à part entière.
@@[4-7] On lit les trois refus, avec leur nom en français. Si un seul échoue, tu sais immédiatement lequel, et les deux autres continuent. Avec une boucle dans un seul test, le premier échec aurait arrêté tout le reste.
@@[9] Et le total compte bien cinq tests. Pour ajouter un cas demain, un collègue qui ne connaît pas Java pourra ajouter une ligne au fichier.

=== tableau | D'où viennent les données ?
| Source | Pour quoi faire |
|---|---|
| CsvSource | quelques valeurs courtes, dans le code |
| CsvFileSource | une liste plus longue, partagée |
| ValueSource | un seul paramètre qui change |
| EnumSource | toutes les valeurs d'une énumération |
| MethodSource | des objets ou des cas calculés |
@@ JUnit propose plusieurs sources. Choisis la plus simple qui répond au besoin.
@@[1,2] Pour trois valeurs courtes, garde-les dans le code, juste au-dessus du test. On voit tout d'un coup d'œil. Pour une liste longue, prends un fichier.
@@[3,4] Pour un seul paramètre, Value Source suffit. Et Enum Source passe automatiquement en revue toutes les valeurs d'une liste fermée, comme des statuts de commande.
@@[5] Enfin, Method Source appelle une méthode qui fabrique les données. C'est utile pour de vrais objets, avec plusieurs champs.

=== code | Choisir les valeurs utiles
```java
@ParameterizedTest(name = "« {0} » trouve {1}")
@CsvSource({ "clavier, Clavier",
             "SOUR,    Souris",
             "asq,     Casque" })
void rechercheAvecResultat(String texte, String attendu) {
    assertEquals(List.of(attendu),
        produits.chercher(texte).noms());
}
```
@@ Attention à ne pas confondre beaucoup de données et bonnes données. Voici la recherche de produits. Trois valeurs, et chacune a une raison d'être là.
@@[2] Clavier, le cas normal, en minuscules.
@@[3] Sour, en majuscules et incomplet : on vérifie que la casse ne compte pas.
@@[4] Et asq, le milieu du mot casque : on vérifie que la recherche ne regarde pas seulement le début.
@@ Ajouter écran, souris et dix autres mots ne vérifierait rien de plus. Chaque ligne coûte plus d'une seconde de navigateur. Demande-toi toujours : quelle règle nouvelle cette donnée vérifie-t-elle ?

=== schema | L'isolation : chacun son navigateur
```mermaid
flowchart TD
  E["Extension<br/>AvecNavigateur"] --> A["Test 1<br/>panier vide"]
  E --> B["Test 2<br/>panier vide"]
  E --> C["Test 3<br/>panier vide"]
  A --> X["quit"]
  B --> X
  C --> X
```
@@ Deuxième sujet, l'isolation. Un test isolé ne dépend de personne, et ne laisse rien derrière lui.
@@[E] Dans notre projet, une extension JUnit s'en occupe. Une extension, c'est une classe que JUnit appelle avant et après chaque test.
@@[A,B,C] Elle donne à chaque test un navigateur tout neuf. Comme le panier de la boutique est gardé dans le navigateur, chaque test commence avec un panier vide.
@@[X] Et elle ferme toujours à la fin. Résultat, tu peux lancer un test seul, les lancer tous, ou changer l'ordre. Si un test échoue seulement quand il tourne après un autre, l'isolation est cassée. C'est le premier point à vérifier, avant même de relire le code.

=== code | L'extension qui fournit le navigateur
```java
public class AvecNavigateur
        implements ParameterResolver, AfterEachCallback {

    @Override
    public Object resolveParameter(ParameterContext p,
                                   ExtensionContext contexte) {
        return contexte.getStore(ESPACE).getOrComputeIfAbsent(
            "driver", cle -> Navigateurs.ouvrir(), WebDriver.class);
    }

    @Override
    public void afterEach(ExtensionContext contexte) {
        WebDriver driver = contexte.getStore(ESPACE)
            .remove("driver", WebDriver.class);
        if (driver != null) driver.quit();
    }
}
```
@@ Voici cette extension, un peu raccourcie. Tu n'as pas à la retenir par cœur, mais tu dois comprendre son rôle.
@@[1,2] Elle s'engage à faire deux choses : fournir un paramètre, et agir après chaque test.
@@[4-9] Quand un test demande un WebDriver en paramètre, JUnit appelle cette méthode. Elle ouvre un navigateur, et le range pour ce test là.
@@[11-16] Après le test, réussi ou non, elle récupère le navigateur et le ferme. Tes tests n'ont donc plus ni ouverture, ni fermeture. Il leur suffit de demander un navigateur en paramètre, et il arrive tout seul.

=== comparaison | Préparer : par l'écran ou en direct
## Par l'écran
- Proche de l'utilisateur
- Lent, plusieurs pages à traverser
- Casse si une autre page casse
- Un ou deux tests suffisent
## En direct
- Rapide, une seule instruction
- Va droit au sujet du test
- Dépend d'un format interne
- Pour tous les autres tests
@@ Troisième sujet, la préparation. Pour tester le total du panier, faut-il vraiment passer par la page des produits à chaque fois ?
@@[g] Par l'écran, tu fais comme l'utilisateur. C'est lent, et si la page des produits est en panne, tous les tests du panier deviennent rouges, alors que le panier marche très bien.
@@[d] En direct, tu places les données toi-même, par une API ou dans le navigateur. C'est rapide et ciblé. Le risque, c'est de préparer un état qui n'existe plus dans la réalité. La bonne formule : un ou deux parcours complets par l'écran, et le reste en direct. Ainsi, si le format change, ces parcours complets te préviendront.

=== code | Remplir le panier sans l'écran
```java
driver.get(Config.SITE);     // d'abord être sur le bon site

((JavascriptExecutor) driver).executeScript(
    "localStorage.setItem('panier', JSON.stringify("
    + "[{id:3, nom:'Écran', prix:189, q:2}]))");

assertEquals("378,00 €",
    new PanierPage(driver).ouvrir().total());
```
@@ Un exemple concret. Notre boutique garde le panier dans le local storage, une petite mémoire du navigateur, propre à chaque site.
@@[1] On ouvre d'abord le site, parce que cette mémoire lui appartient. Sans cette ligne, on écrirait au mauvais endroit.
@@[3-5] Puis on écrit directement deux écrans dans le panier.
@@[7,8] Et on ouvre le panier : trois cent soixante-dix-huit euros. Dans l'exécution du projet, ce test dure moins d'une seconde. Celui qui passe par l'écran, avec trois ajouts, en prend presque deux. La différence paraît petite, mais elle se multiplie par le nombre de tests.

=== points | Des données uniques et sans danger
- Un compte par test, créé juste avant
- Un nom unique, par exemple avec un UUID
- Aucune vraie donnée de client
- Aucun mot de passe réel dans le code
@@ Notre boutique est simple. Sur un vrai serveur, les données sont partagées, et il faut quelques règles de plus.
@@ Crée un compte pour chaque test, idéalement par une API, l'interface qui permet à deux programmes de se parler. Deux tests qui modifient le même compte finiront par se gêner.
@@ Donne-lui un nom unique. En Java, un UUID, un identifiant aléatoire, suffit largement.
@@ N'utilise jamais de vraies données de clients. C'est une question de respect, et aussi de loi.
@@ Et aucun mot de passe réel dans le code. Il vient d'une variable d'environnement, ou du coffre de ton serveur d'intégration. Le compte d'essai de la boutique est une exception, parce qu'il est public et inventé.

=== schema | Simuler une panne du serveur
```mermaid
sequenceDiagram
  participant T as Test
  participant N as Chrome
  participant S as Site
  T->>N: retenir /api/produits
  T->>N: ouvrir /produits
  N->>S: page des produits
  S-->>N: page HTML
  N-->>T: requête retenue
  T->>N: répondre 500
```
@@ Dernier sujet, et le plus amusant : les données impossibles. Comment vérifier ce que voit le client quand le serveur est en panne, alors que le serveur marche ?
@@ On utilise BiDi, vu dans le premier module. Le test demande à Chrome de retenir une adresse précise, celle de la liste des produits. Puis il ouvre la page, normalement.
@@ Quand la page demande la liste, Chrome met la requête de côté et prévient le test. Et c'est le test qui répond, à la place du serveur : erreur cinq cents. Le vrai serveur n'a rien vu passer.

=== image | La page pendant la panne
captures/web-8-panne.png
La vraie page, avec une erreur 500 fabriquée par le test
@@ Voici la capture prise pendant ce test. La page ne montre ni écran blanc, ni code incompréhensible.
@@[14,76,72,22] Elle affiche un message clair : produits indisponibles. C'est ce que l'équipe avait promis, et c'est ce que le test vérifie. Ce comportement est très difficile à contrôler à la main, parce qu'il faudrait casser le serveur au bon moment.
@@ Dans le projet, tout est caché dans une classe appelée Faux Serveur. Le test tient en trois lignes. Et si l'interface BiDi change dans une prochaine version, un seul fichier sera à corriger.

=== quiz | Le test qui dépend du voisin
Le test « vider le panier » passe quand on lance tout, mais échoue quand on le lance seul. Quelle est la cause ?
A. Il compte sur un produit ajouté par un autre test
B. Le navigateur est trop lent
C. Le sélecteur du bouton est faux
Réponse : A
@@ Un collègue te montre un test étrange. Vider le panier passe quand on lance toute la série, mais il échoue quand on le lance seul. Quelle est la cause ? A, il compte sur un produit ajouté par un autre test. B, le navigateur est trop lent. C, le sélecteur du bouton est faux.
@@ Pense à ce qui est différent entre les deux lancements. Le code du test, lui, n'a pas changé.
@@ Réponse A. Lancé seul, le panier est vide, donc il n'y a pas de bouton à cliquer. Le test vivait grâce aux restes d'un autre. La solution : il doit ajouter lui-même un produit. Un sélecteur faux échouerait dans les deux cas, et la lenteur n'aurait pas cette régularité.

=== exercice | Un tableau de données
- Un âge est accepté de 18 à 65 ans, bornes comprises
- Choisis les valeurs utiles pour un test paramétré
- Combien en fais-tu passer par le navigateur ?
- Écris l'annotation avec ses données
@@ Exercice. Un formulaire accepte les âges de dix-huit à soixante-cinq ans, bornes comprises. Quelles valeurs choisis-tu ? Et combien en fais-tu passer par le navigateur ? Écris l'annotation avec ses données.
@@ Mets la vidéo en pause. Pense aux endroits où un développeur peut se tromper d'un cran.

=== code | La correction
```java
@ParameterizedTest(name = "âge {0} : accepté = {1}")
@CsvSource({ "17, false", "18, true", "65, true", "66, false" })
void controleAge(int age, boolean accepte) {
    assertEquals(accepte, service.accepte(age));
}
```
@@[2] Quatre valeurs suffisent : dix-sept, dix-huit, soixante-cinq et soixante-six. Les erreurs se cachent au bord des intervalles, avec un inférieur à la place d'un inférieur ou égal. Tester trente, quarante et cinquante vérifierait trois fois la même chose.
@@[3-5] Et remarque qu'il n'y a pas de navigateur ici. La règle se vérifie au niveau du code ou de l'API, en quelques millisecondes. Par l'écran, un seul refus suffit, pour prouver que le message s'affiche.

=== points | Résumé du module 8
- Une histoire, plusieurs données : un test paramétré
- Un navigateur et des données neufs pour chaque test
- L'écran pour quelques parcours, le direct pour le reste
- BiDi pour simuler les pannes
@@ En résumé. Quand seule la donnée change, on écrit un test paramétré, avec un nom clair pour chaque cas.
@@ Chaque test part de zéro, avec son navigateur et ses propres données.
@@ On prépare en direct quand l'écran n'est pas le sujet du test.
@@ Et on simule les pannes au lieu de les attendre. Tes tests sont maintenant variés et indépendants. Il reste à rendre leurs échecs faciles à comprendre. C'est le programme du module neuf : captures automatiques, rapports, et lecture d'un échec réel, du début à la fin.
