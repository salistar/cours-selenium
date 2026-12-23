# 1. Comprendre Selenium et WebDriver
> Savoir expliquer le chemin d'une commande, du code Java jusqu'au navigateur, et trouver le maillon en cause quand ça casse.

=== titre | Comprendre Selenium et WebDriver
Module 1 : le chemin d'une commande, du code au navigateur
@@ Bienvenue dans ce cours sur Selenium WebDriver avec Java. En douze modules, tu vas partir de zéro et arriver à un vrai projet de tests, propre, rapide et facile à maintenir. Avant d'écrire du code, on va ouvrir le capot et comprendre comment Selenium parle à un navigateur.

=== auteur | Ton formateur
@@ Je suis Idriss Kriouile, ingénieur QA senior, spécialisé en automatisation des tests et en qualité dans la CI/CD. Je suis aujourd'hui Tech Lead Automation et QA chez ALTEN.
@@ J'ai plus de huit ans d'expérience, dans la banque, la monétique, l'ERP industriel et le retail. J'ai intégré des tests automatisés dans Jenkins et GitLab CI et formé plus de vingt collègues : c'est cette façon de construire des tests fiables que je veux te transmettre ici.

=== points | Ce que tu vas construire
- Un projet Java complet qui teste une petite boutique en ligne
- Des tests de connexion, de recherche, de panier et de panne
- Des preuves automatiques à chaque échec
- Une exécution en parallèle, puis en intégration continue
@@ Commençons par la destination. Tout le cours suit le même fil rouge : une petite boutique en ligne, fournie avec les travaux pratiques, qui tourne sur ton propre ordinateur.
@@ Tu vas créer un projet Java, fichier par fichier, avec Maven pour gérer les bibliothèques et JUnit pour lancer les tests. Tu n'as pas besoin d'être développeur, mais tu dois savoir lire une classe et une méthode.
@@ Tu testeras ce que fait une vraie cliente : se connecter, chercher un produit, remplir son panier. Et aussi ce qui se passe quand le serveur tombe en panne.
@@ Quand un test échouera, le projet gardera tout seul une photo de la page. C'est ce qui fait gagner le plus de temps au quotidien.
@@ Enfin, on lancera plusieurs navigateurs à la fois, puis on branchera le tout sur un serveur, pour que les tests partent à chaque changement du code.

=== definition | Selenium en une phrase
Selenium WebDriver
Bibliothèque libre qui permet à un programme de piloter un vrai navigateur : ouvrir une page, cliquer, écrire, lire.
Ton code demande « clique sur Ajouter », Chrome clique vraiment.
@@ Selenium WebDriver est une bibliothèque. Ce n'est pas une application avec des boutons : c'est du code que ton programme appelle. Elle est libre et gratuite, et elle existe en Java, en Python, en C sharp, en JavaScript et en Ruby.
@@ Le point important, c'est le mot vrai. Selenium ne simule pas un navigateur. Il pilote le même Chrome, le même Edge ou le même Firefox que tes utilisateurs. Si un bouton est caché derrière une bannière, Selenium ne pourra pas cliquer dessus, exactement comme une personne.

=== tableau | La famille Selenium
| Composant | Rôle | Dans ce cours |
|---|---|---|
| WebDriver | piloter le navigateur depuis le code | tous les modules |
| Selenium Manager | trouver ou télécharger le pilote | module 2 |
| Grid | répartir les tests sur plusieurs machines | module 10 |
| IDE | enregistrer des clics dans le navigateur | cité seulement |
@@ Selenium est en fait une petite famille. WebDriver est le cœur : c'est lui que tu utiliseras tous les jours.
@@[2] Selenium Manager est un petit programme livré avec. Il trouve le bon pilote pour ton navigateur, et le télécharge s'il manque. On le verra en détail dans le module deux.
@@[3] La Grid, la grille en français, distribue les tests sur plusieurs machines et plusieurs navigateurs. Elle devient utile quand un seul ordinateur ne suffit plus.
@@[4] Selenium IDE est une extension qui enregistre tes clics. C'est pratique pour découvrir, mais les tests enregistrés sont difficiles à entretenir. On ne s'en servira pas.

=== comparaison | Ce qu'il fait, ce qu'il ne fait pas
## Selenium s'en charge
- Ouvrir et fermer le navigateur
- Trouver un élément de la page
- Cliquer, écrire, lire un texte
- Attendre une condition
## Il te faut autre chose
- Lancer les tests : JUnit
- Comparer attendu et obtenu : JUnit
- Télécharger et compiler : Maven
- Faire un beau rapport : Allure
@@ Beaucoup de débutants pensent que Selenium fait tout. Ce n'est pas le cas, et cette confusion crée de mauvaises recherches quand une erreur arrive.
@@[g] Selenium ouvre le navigateur, trouve des éléments, agit dessus, lit ce qui est affiché et sait attendre. C'est tout, et il le fait bien.
@@[d] Mais il ne dit jamais si le résultat est bon. C'est JUnit qui compare, et qui déclare le test vert ou rouge. Maven, lui, télécharge les bibliothèques et compile le code. Et pour un rapport agréable à lire, on ajoutera Allure. Selenium est donc une pièce dans un ensemble.

=== schema | Le chemin d'une commande
```mermaid
flowchart LR
  A["Ton test<br/>Java"] --> B["Bibliothèque<br/>Selenium"]
  B --> C["Pilote<br/>chromedriver"]
  C --> D["Navigateur<br/>Chrome"]
  D --> E["Site<br/>testé"]
```
@@ Voici le schéma le plus important du module. Entre ton test et le site, il y a plusieurs intermédiaires. Retiens leur ordre, car chaque panne se situe quelque part sur cette ligne.
@@[A,B] Ton test appelle une méthode Java, par exemple cliquer. La bibliothèque Selenium transforme cet appel en une petite requête, comme celles que ton navigateur envoie à un site.
@@[C] Cette requête arrive au pilote. Pour Chrome, il s'appelle ChromeDriver. C'est un programme séparé, qui tourne sur ta machine et qui attend des ordres.
@@[D,E] Le pilote traduit l'ordre pour le navigateur, et c'est le navigateur qui parle au site. La réponse refait ensuite tout le chemin en sens inverse, jusqu'à ton code.

=== definition | Le pilote
Driver, ou pilote
Programme fait pour un navigateur précis. Il reçoit les ordres du test et les traduit pour ce navigateur.
chromedriver pour Chrome, msedgedriver pour Edge, geckodriver pour Firefox.
@@ On dit driver en anglais, pilote en français. J'utiliserai les deux mots. Chaque navigateur a le sien : ChromeDriver pour Chrome, un autre pour Edge, et GeckoDriver pour Firefox.
@@ Pourquoi un programme séparé ? Parce que le langage entre Selenium et le pilote est un standard du W3C, l'organisme qui fixe les règles du web. Tous les pilotes comprennent les mêmes ordres. Ton code reste donc presque identique, quel que soit le navigateur.

=== terminal | Parler au pilote sans Selenium
```console
PS> $u = "http://localhost:9515"
PS> (Invoke-RestMethod "$u/status").value | Format-List ready,message
ready   : True
message : ChromeDriver ready for new sessions.
PS> $s = (Invoke-RestMethod "$u/session" -Method Post `
>>   -ContentType application/json -Body $corps).value.sessionId; $s
fb80df363dcc0870dcdaeff59aa7982b
PS> Invoke-RestMethod "$u/session/$s/url" -Method Post `
>>   -ContentType application/json -Body '{"url":"http://localhost:4300"}'
PS> (Invoke-RestMethod "$u/session/$s/title").value
Connexion | Boutique TP
```
@@ Pour te prouver qu'il n'y a pas de magie, voici une expérience réelle. J'ai démarré ChromeDriver tout seul, sans une ligne de Java, et je lui ai parlé directement depuis PowerShell.
@@[1-4] D'abord, je lui demande son état. Il répond qu'il est prêt pour de nouvelles sessions. C'est un simple échange de texte, sur un port de la machine, ici le neuf mille cinq cent quinze.
@@[5-7] Ensuite, je demande une session. Un Chrome démarre, et le pilote me rend un long identifiant. Il servira dans toutes les commandes suivantes.
@@[8-11] J'ouvre la boutique, puis je demande le titre de la page. Le pilote répond : Connexion, Boutique TP. Voilà exactement ce que Selenium fait pour toi, à chaque appel de méthode.

=== definition | La session
Session
Conversation ouverte entre un test et un navigateur. Elle a son identifiant, ses cookies et ses fenêtres.
Elle commence quand on crée le driver, elle finit avec quit.
@@ La session est la conversation entre ton test et un navigateur. Elle démarre avec un profil vide : pas d'historique, pas de cookie, personne n'est connecté.
@@ C'est une excellente nouvelle pour les tests, parce qu'on repart toujours du même point. En échange, il faut fermer la session à la fin, avec la méthode quit. Sinon, des navigateurs invisibles restent en mémoire, et la machine ralentit. On y reviendra souvent.

=== schema | Un clic, vu de près
```mermaid
sequenceDiagram
  participant T as Test Java
  participant P as ChromeDriver
  participant C as Chrome
  T->>P: nouvelle session
  P->>C: démarrer
  P-->>T: identifiant de session
  T->>P: chercher le bouton
  P->>C: interroger la page
  P-->>T: référence du bouton
  T->>P: cliquer sur cette référence
  P-->>T: succès ou erreur
```
@@ Regardons maintenant un clic au ralenti. Le test demande une session, le pilote démarre Chrome et renvoie l'identifiant. Jusque là, rien de nouveau.
@@ Ensuite, le test cherche un bouton. Et là, surprise : le pilote ne renvoie pas le bouton lui-même. Il renvoie une référence, une sorte de ticket de vestiaire qui désigne cet élément dans la page.
@@ Pour cliquer, le test envoie une nouvelle demande avec ce ticket. Trouver et cliquer sont donc deux allers et retours différents. Entre les deux, la page a le temps de changer, et c'est l'origine de beaucoup de pannes.

=== points | Trois conséquences à retenir
- Chaque appel est un aller et retour, donc il a un coût
- Un élément trouvé est une référence, pas l'élément lui-même
- Le pilote répond, mais ne prévient jamais
@@ De ce schéma découlent trois idées pratiques, que tu retrouveras dans tout le cours.
@@ Un, chaque appel voyage. Une boucle qui lit cinq cents cellules d'un tableau fait au moins cinq cents allers et retours. On cherchera donc à lire juste ce qu'il faut.
@@ Deux, si la page reconstruit un morceau d'elle-même, ton ticket ne désigne plus rien. Selenium lève alors une erreur qui parle de référence périmée. Tu sauras la reconnaître et la corriger.
@@ Trois, dans ce mode classique, le navigateur ne dit jamais : ça y est, la liste est chargée. C'est au test de demander, encore et encore. Voilà pourquoi un module entier est consacré aux attentes.

=== schema | BiDi : le navigateur peut prévenir
```mermaid
sequenceDiagram
  participant T as Test
  participant N as Navigateur
  T->>N: préviens-moi des erreurs JavaScript
  T->>N: ouvre la page
  N-->>T: événement : erreur JavaScript
  N-->>T: événement : réponse 500 du serveur
```
@@ Cette limite est en train de disparaître, grâce à WebDriver BiDi. Le nom vient de bidirectionnel : la conversation se fait dans les deux sens.
@@ Le test s'abonne à des événements, puis le navigateur le prévient tout seul : une erreur JavaScript, une requête réseau, une réponse du serveur. On s'en servira pour simuler une panne sans casser le vrai serveur.
@@ BiDi est aussi un standard du W3C, mais il évolue encore. Dans Selenium quatre point cinquante-cinq, ces classes peuvent changer d'une version à l'autre. On les rangera donc dans un seul fichier du projet.

=== tableau | Quel maillon est en cause ?
| Message ou symptôme | Maillon | Premier réflexe |
|---|---|---|
| le code ne compile pas | ton test | lire le fichier et la ligne |
| pilote et Chrome incompatibles | pilote | contrôler les versions |
| ERR_CONNECTION_REFUSED | site | le site est-il démarré ? |
| la page affiche une erreur 500 | site | prévenir l'équipe |
| élément introuvable | test ou page | regarder la capture |
@@ Le chemin d'une commande te sert surtout le jour où un test est rouge. La bonne question n'est pas : comment réparer ? C'est : quel maillon a parlé ?
@@[1] Si le code ne compile pas, rien n'est parti. Ni Selenium ni le navigateur ne sont en cause. Lis le fichier et le numéro de ligne.
@@[2] Si le message parle de versions, regarde le pilote et le navigateur. Le site n'a même pas été ouvert.
@@[3,4] Si la connexion est refusée ou si la page affiche une erreur cinq cents, Selenium a fait son travail. C'est le site qui a un problème.
@@[5] Un élément introuvable est plus délicat. Il faut regarder la page au moment de l'échec, et le module neuf te montrera comment.

=== quiz | À toi de jouer
Le test affiche ERR_CONNECTION_REFUSED. Où chercher d'abord ?
A. Dans le sélecteur du bouton
B. Dans le site testé, qui ne répond pas
C. Dans la version de Java
Réponse : B
@@ Voici une question. Ton test affiche une erreur de connexion refusée. Où cherches-tu d'abord ? Réponse A, dans le sélecteur du bouton. Réponse B, dans le site testé, qui ne répond pas. Réponse C, dans la version de Java.
@@ Prends quelques secondes. Repense au chemin de la commande, et demande-toi jusqu'où elle est allée.
@@ C'est la réponse B. Ce message vient de Chrome : il a essayé d'ouvrir l'adresse, et personne n'a répondu. Le sélecteur n'a jamais été utilisé, puisque la page n'existe pas encore. Et si Java était en cause, Chrome n'aurait même pas démarré.

=== exercice | Remets la chaîne dans l'ordre
- Éléments mélangés : navigateur, bibliothèque Selenium, site, pilote, test Java
- Écris-les dans l'ordre d'une commande
- Pour chacun, imagine une panne possible
@@ Un petit exercice sur papier. Voici les cinq maillons, mélangés. Remets-les dans l'ordre, puis invente une panne pour chacun. C'est une question que l'on pose souvent en entretien, sous la forme : explique-moi comment fonctionne Selenium.
@@ Mets la vidéo en pause, écris ta réponse, puis reviens pour la correction.

=== schema | La correction
```mermaid
flowchart TD
  A["Test Java<br/>import oublié"] --> B["Bibliothèque<br/>versions mélangées"]
  B --> C["Pilote<br/>absent ou trop vieux"]
  C --> D["Navigateur<br/>arrêté ou fermé"]
  D --> E["Site<br/>éteint ou en erreur"]
```
@@ L'ordre est donc : test, bibliothèque, pilote, navigateur, site. Pour le test, une panne typique est un import oublié. Pour la bibliothèque, deux versions de Selenium mélangées dans le même projet.
@@ Le pilote peut être absent, ou trop ancien pour ton Chrome. Le navigateur peut avoir été fermé trop tôt. Et le site peut être éteint, ou répondre avec une erreur. L'erreur fréquente, c'est de mettre Selenium à jour pour tous ces cas. Dans la plupart, cela ne change rien.

=== points | Résumé du module 1
- Selenium pilote un vrai navigateur, JUnit juge le résultat
- Test, bibliothèque, pilote, navigateur, site
- Une session par test, fermée avec quit
- Une panne se situe toujours sur un maillon
@@ On résume. Selenium pilote un vrai navigateur. Il ne juge pas : c'est JUnit qui dit si le résultat est bon.
@@ Une commande traverse cinq maillons : le test, la bibliothèque, le pilote, le navigateur et le site.
@@ Chaque test ouvre sa propre session, avec un navigateur vide, et la ferme toujours à la fin.
@@ Et devant une erreur, tu cherches d'abord le maillon qui a parlé. Dans le module deux, on passe à la pratique : on installe tout, on vérifie chaque étape, et on laisse Selenium Manager trouver le pilote pour nous. À tout de suite.
