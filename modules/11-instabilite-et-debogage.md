# 11. Traquer les tests instables et déboguer
> Prouver qu'un test est instable, trouver sa cause avec méthode et utiliser le débogueur pas à pas.

=== titre | Tests instables et débogage
Module 11 : prouver, classer, corriger
@@ Ici Idriss Kriouile, Tech Lead Automation et QA. Vert hier, rouge ce matin, vert à nouveau dix minutes plus tard, sans que personne ne touche au code. Ce genre de test épuise une équipe. Aujourd'hui, on apprend à le prouver, à trouver sa cause, et à le corriger pour de bon.

=== definition | Le test instable
Test instable, ou flaky
Test qui réussit ou échoue sans que le code ni les données aient changé.
Il coûte deux fois : le temps d'enquête, puis la confiance perdue.
@@ Un test instable donne des résultats différents dans des conditions qui semblent identiques. En anglais, on dit flaky.
@@ Son vrai danger n'est pas le temps perdu. C'est l'habitude qu'il crée. L'équipe se dit : ah, encore lui, relance. Et le jour où l'échec est un vrai défaut, tout le monde relance aussi, et le défaut part en production. Une série de tests vaut par la confiance qu'on lui donne. Un seul test instable suffit à l'abîmer, et il faut ensuite des semaines pour la reconstruire.

=== terminal | Relancer pour prouver
```console
PS> mvn -ntp clean test "-Dgroupes.exclus=" `
>>   "-Dtest=InstableTest#pauseFixe" "-Dsurefire.rerunFailingTestsCount=3"
[WARNING] Flakes:
[WARNING] boutique.demo.InstableTest.pauseFixe(WebDriver)[3]
[ERROR]   Run 1: InstableTest.pauseFixe:24 expected: <4> but was: <0>
[ERROR]   Run 2: InstableTest.pauseFixe:24 expected: <4> but was: <0>
[INFO]   Run 3: PASS
[WARNING] boutique.demo.InstableTest.pauseFixe(WebDriver)[5]
[ERROR]   Run 1: InstableTest.pauseFixe:24 expected: <4> but was: <0>
[INFO]   Run 2: PASS
[ERROR] Tests run: 10, Failures: 2, Errors: 0, Skipped: 0, Flakes: 4
```
@@ Première étape, la preuve. Maven sait relancer un test échoué, ici jusqu'à trois fois. Voici la sortie réelle de notre test de démonstration, celui qui utilise une pause fixe.
@@[3-10] Il classe à part les tests qui ont échoué, puis réussi. Il les nomme flakes. Pour chacun, tu vois l'histoire : échec, échec, puis réussite.
@@[11] Le bilan : dix répétitions, quatre instables, et deux qui ont échoué à chaque fois. Cette option est un détecteur. Elle te dit où regarder. Elle ne répare absolument rien. Et regarde bien : même ici, le total final reste rouge, parce que deux répétitions n'ont jamais réussi.

=== comparaison | La relance automatique
## Ce qu'elle apporte
- Une livraison moins souvent bloquée
- La liste des tests instables
- Un premier diagnostic
## Ce qu'elle cache
- Un vrai défaut intermittent
- Un test mal écrit
- Du temps de machine perdu
@@ Beaucoup d'équipes activent la relance, et s'arrêtent là. C'est une erreur, voici pourquoi.
@@[g] Elle a des avantages. Elle évite de bloquer une livraison à cause d'un seul test fragile, et elle fournit la liste des coupables.
@@[d] Mais fais le calcul. Un test qui échoue une fois sur deux, relancé deux fois, finira vert dans sept cas sur huit. Un vrai défaut, qui touche un client sur deux, passerait donc presque inaperçu. Si tu utilises la relance, affiche la liste des tests relancés, et donne à chacun un responsable et une date.

=== schema | Les familles de causes
```mermaid
flowchart LR
  I["Test<br/>instable"] --> S["Attente<br/>manquante"]
  I --> D["Données<br/>partagées"]
  I --> O["Ordre<br/>des tests"]
  I --> E["Environnement<br/>lent"]
  I --> L["Sélecteur<br/>ambigu"]
  I --> V["Vrai défaut<br/>du site"]
```
@@ Deuxième étape, classer. Presque toutes les causes entrent dans six familles.
@@[S] L'attente manquante, de loin la plus courante. Tu connais le remède.
@@[D,O] Les données partagées entre deux tests, et l'ordre d'exécution. Ces deux là se montrent surtout en parallèle.
@@[E,L] L'environnement trop lent, ou un sélecteur qui trouve deux éléments, et prend l'un ou l'autre.
@@[V] Et n'oublie jamais la dernière : le site lui-même. Parfois, le test instable est le seul à voir un vrai défaut, qui n'arrive qu'une fois sur dix. Avant d'accuser le test, écarte cette possibilité.

=== tableau | L'indice qui trahit la cause
| Ce que tu observes | Piste |
|---|---|
| zéro élément au lieu de quatre | attente |
| la valeur vient d'un autre test | données partagées |
| échoue seulement en parallèle | état partagé |
| échoue seulement seul | dépend d'un autre test |
| échoue seulement la nuit | heure, date ou charge |
| clic intercepté | animation ou voile |
@@ Le message d'erreur contient souvent un indice. Apprends à faire le lien.
@@[1] Zéro élément au lieu de quatre : la page n'était pas prête.
@@[2,3] Une valeur que ton test n'a jamais écrite : elle vient d'un autre. Rappelle-toi l'écran à deux cent cinquante-huit euros du module précédent.
@@[4] S'il échoue seul et passe en groupe, il dépend d'un voisin.
@@[5] S'il échoue la nuit, regarde la date. Un test qui calcule demain se trompe facilement autour de minuit, ou à la fin du mois.
@@[6] Et un clic intercepté vient d'un élément qui bouge ou qui recouvre la page.

=== schema | La méthode en cinq étapes
```mermaid
flowchart TD
  A["1. Reproduire<br/>20 exécutions"] --> B["2. Lire les preuves<br/>vert contre rouge"]
  B --> C["3. Poser une<br/>hypothèse"]
  C --> D["4. Corriger<br/>la cause"]
  D --> E["5. Relancer<br/>20 fois"]
  E -->|encore rouge| C
  E -->|toujours vert| F["Terminé"]
```
@@ Voici la méthode complète. Elle évite de corriger au hasard.
@@[A] On reproduit. Vingt exécutions du même test donnent un taux de départ, par exemple trois échecs sur vingt. Note ce chiffre, tu en auras besoin à la fin.
@@[B] On compare une capture verte et une capture rouge. La différence saute souvent aux yeux.
@@[C,D] On pose une seule hypothèse, et on corrige la cause. Une seule à la fois, sinon tu ne sauras pas ce qui a marché.
@@[E,F] Et on relance vingt fois. Un seul passage au vert ne prouve rien, puisque le test passait déjà de temps en temps. C'est l'étape que tout le monde oublie.

=== comparaison | Symptôme ou cause ?
## Traiter le symptôme
- Ajouter une pause
- Augmenter tous les délais
- Relancer jusqu'au vert
- Désactiver et oublier
## Traiter la cause
- Attendre un état précis
- Isoler les données
- Rendre le sélecteur unique
- Mettre en quarantaine, avec une date
@@ Au moment de corriger, demande-toi si tu soignes le symptôme ou la cause.
@@[g] À gauche, les gestes tentants. Une pause, un délai plus long, une relance. Le test devient vert pendant quelques jours, et le problème revient, plus difficile à trouver.
@@[d] À droite, les vraies corrections. Et si tu n'as pas le temps aujourd'hui ? Mets le test en quarantaine : il ne bloque plus la livraison, mais il tourne toujours à part, avec une personne responsable et une date limite. Une quarantaine sans date, c'est une suppression qui n'ose pas dire son nom.

=== code | Répéter un test facilement
```java
@RepeatedTest(20)
@DisplayName("la liste contient quatre produits")
void listeComplete(WebDriver driver) {
    ProduitsPage produits = new ProduitsPage(driver)
        .ouvrirSansAttendre();

    new WebDriverWait(driver, Duration.ofSeconds(5))
        .until(d -> produits.noms().size() == 4);

    assertEquals(List.of("Clavier", "Souris", "Écran", "Casque"),
        produits.noms());
}
```
@@ Pour répéter, inutile d'écrire une boucle. JUnit fournit une annotation.
@@[1] Repeated Test, avec le nombre voulu. Chaque répétition est un vrai test, avec son propre navigateur neuf, et sa ligne dans le rapport.
@@[4-8] Voici aussi la version réparée de notre test instable. La pause a disparu, et on attend que la page affiche quatre produits.
@@[10,11] Puis on vérifie la liste complète. Dans la démonstration du module cinq, l'attente explicite a donné dix réussites sur dix. Quand l'enquête est finie, remets l'annotation Test normale. On ne laisse pas vingt répétitions dans la série de tous les jours.

=== points | Déboguer pas à pas dans VS Code
- Poser un point d'arrêt à gauche de la ligne
- Lancer « Debug Test » sur la méthode
- F10 : avancer d'une ligne. F11 : entrer dans la méthode
- Rendre le navigateur visible avec VISIBLE = oui
@@ Parfois, lire ne suffit pas. Il faut arrêter le temps, et regarder. C'est le rôle du débogueur. Je le décris ici avec VS Code, équipé de l'extension Java.
@@ Clique à gauche du numéro de ligne. Un point rouge apparaît. Le programme s'arrêtera juste avant cette ligne.
@@ Lance ensuite le test en mode débogage, avec un clic droit sur le triangle vert.
@@ Quand il s'arrête, survole une variable pour voir sa valeur. F dix avance d'une ligne, F onze entre dans la méthode.
@@ Et surtout, rends le navigateur visible. Voir la vraie page, figée au bon moment, vaut tous les journaux du monde. Tu peux même ouvrir la touche F douze et essayer ton sélecteur, en plein milieu du test.

=== terminal | Brancher un débogueur sur Maven
```console
PS> mvn -ntp test "-Dtest=PanierTest#total" "-Dmaven.surefire.debug"
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Listening for transport dt_socket at address: 5005
```
@@ Il arrive qu'un test échoue avec Maven, mais passe dans l'éditeur. Dans ce cas, on débogue Maven lui-même.
@@[1] Une option suffit. On choisit une seule méthode, sinon on attendra longtemps.
@@[5] Maven se met en pause, et attend sur le port cinq mille cinq. Dans l'éditeur, tu choisis Attacher, avec ce numéro. Rien ne bouge tant que personne ne se branche, ce n'est pas un blocage. Pour abandonner, utilise Contrôle C.

=== points | Les pièges du débogage
- La limite d'une minute continue de courir
- Une pause peut cacher le problème
- L'attente qui passe en débogage échoue en vrai
- Les journaux SE_DEBUG pour le démarrage
@@ Quelques pièges à connaître, pour ne pas chercher un fantôme.
@@ Notre projet arrête un test après soixante secondes. Pendant que tu réfléchis devant un point d'arrêt, le temps passe. JUnit possède un réglage qui suspend cette limite pendant le débogage. Il est indiqué dans le TP trois.
@@ Quand tu t'arrêtes sur une ligne, la page finit de se charger. Le problème d'attente disparaît comme par magie.
@@ C'est donc un indice précieux : un test vert en débogage et rouge en vitesse normale a presque sûrement une attente manquante.
@@ Enfin, si le navigateur ne s'ouvre pas du tout, le débogueur ne sert à rien. Active plutôt les journaux de Selenium, vus au module deux.

=== points | Étude de cas : l'adresse de Rabat
- Un test « modifier l'adresse » échoue une fois sur dix
- Seulement sur le serveur, seulement en parallèle
- Attendu : Rabat. Obtenu : Fès
- Le test n'écrit jamais Fès
@@ Travaillons sur un cas d'école, inventé pour ce cours, mais très réaliste.
@@ Un test modifie l'adresse d'un client. Il échoue environ une fois sur dix.
@@ Il n'échoue jamais sur ton ordinateur, seulement sur le serveur, et seulement quand les tests tournent en parallèle.
@@ Le message dit : adresse attendue, Rabat, adresse obtenue, Fès.
@@ Et le détail qui change tout : ce test n'écrit jamais le mot Fès. Alors, d'où vient cette valeur ? Prends un instant pour y penser, avant la suite.

=== schema | Ce qui s'est passé
```mermaid
sequenceDiagram
  participant A as Test A
  participant C as Compte partagé
  participant B as Test B
  A->>C: adresse = Rabat
  B->>C: adresse = Fès
  A->>C: lire l'adresse
  C-->>A: Fès
```
@@ La valeur vient d'un autre test. Le test A écrit Rabat. Au même moment, le test B, qui utilise le même compte client, écrit Fès. Puis A relit, et trouve Fès.
@@ Les deux navigateurs sont bien séparés, l'attente est correcte, et pourtant le résultat est faux. Le problème est dans les données. Une recherche du mot Fès dans tout le projet le prouve en dix secondes.
@@ La correction : chaque test crée son propre client, avec un nom unique. Une relance automatique aurait masqué le conflit, sans l'enlever.

=== quiz | La fausse bonne solution
Un test instable lit zéro produit au lieu de quatre. Quelle correction choisis-tu ?
A. Relancer trois fois en cas d'échec
B. Passer la pause de 370 ms à 2 secondes
C. Attendre que quatre produits soient affichés
Réponse : C
@@ Pour vérifier que tout est clair. Un test instable lit zéro produit au lieu de quatre. Quelle correction choisis-tu ? A, relancer trois fois en cas d'échec. B, passer la pause de trois cent soixante-dix millisecondes à deux secondes. C, attendre que quatre produits soient affichés.
@@ Une de ces réponses cache le problème, une autre le repousse, et une seule le supprime.
@@ Réponse C. On attend l'état voulu, avec un maximum, et le test devient à la fois sûr et rapide. La relance cache le problème. La pause plus longue le repousse : le test sera plus lent tous les jours, et il échouera encore le jour où le serveur sera chargé.

=== exercice | Mène l'enquête
- Lance la démonstration InstableTest du projet
- Note combien de fois la pause fixe échoue chez toi
- Change la durée : trouve la limite de ta machine
- Répare le test sans utiliser ouvrir()
@@ À toi de jouer, sur ta machine. Lance la classe de démonstration, et note ton propre taux d'échec. Il sera différent du mien, et c'est justement la leçon : une pause réglée sur un ordinateur ne vaut rien sur un autre. Cherche ta limite, puis répare le test.
@@ Mets la vidéo en pause. La commande exacte est dans le TP trois, et tu as vu la correction un peu plus tôt.

=== points | Résumé du module 11
- Un test instable se prouve par la répétition
- On cherche la cause avant de corriger
- La relance détecte, elle ne répare pas
- Vert en débogage, rouge en vrai : pense à l'attente
@@ Résumons. On prouve l'instabilité en répétant le test, et on mesure un taux.
@@ On classe la cause, attente, données, ordre, environnement, sélecteur, ou défaut du site, et on corrige une seule chose à la fois.
@@ La relance automatique est un détecteur, jamais un remède.
@@ Et le débogueur change le rythme, donc il peut cacher un problème d'attente. Il nous reste une dernière étape. Dans le module douze, tes tests quittent ton ordinateur pour un serveur, et on regarde ensemble ce qui vient après Selenium.
