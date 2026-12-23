# 2. Installer Java, Maven et laisser faire Selenium Manager
> Préparer un poste Windows complet, vérifier chaque étape et comprendre comment le pilote est choisi.

=== titre | Installer, vérifier, comprendre
Module 2 : Java, Maven et Selenium Manager
@@ Ici Idriss Kriouile, Tech Lead Automation et QA. Dans le module précédent, tu as vu le chemin d'une commande. Maintenant, on installe chaque maillon, et surtout on le vérifie. Une installation contrôlée étape par étape t'évite des heures de recherche plus tard.

=== tableau | Ce qu'on installe
| Outil | Version du cours | Rôle |
|---|---|---|
| Java, JDK | 17 | compiler et exécuter le code |
| Maven | 3.10.3 | bibliothèques et lancement |
| Selenium | 4.55.0 | piloter le navigateur |
| JUnit | 5.14.5 | exécuter et vérifier |
| Chrome | 159 | navigateur testé |
| Node.js | 18 ou plus | le site d'entraînement |
@@ Voici la liste complète. Les versions affichées sont celles utilisées pour préparer ce cours, en décembre deux mille vingt-six. Chez toi, elles seront peut-être plus récentes, et ce n'est pas grave.
@@[1,2] Il faut d'abord Java, dans sa version pour développeurs, appelée JDK. Un simple JRE exécute du Java, mais ne sait pas le compiler. Ensuite Maven, l'outil qui gère le projet.
@@[3,4] Selenium et JUnit, tu ne les installes pas à la main. Maven les téléchargera, parce qu'on les aura écrits dans un fichier.
@@[5,6] Enfin, Chrome, que tu as sûrement déjà, et Node, qui sert uniquement à faire tourner notre petite boutique. Selenium n'a pas besoin de Node.

=== terminal | Vérifier Java et Chrome
```console
PS> java -version
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment Temurin-17.0.20.1+1 (build 17.0.20.1+1)
OpenJDK 64-Bit Server VM Temurin-17.0.20.1+1 (build 17.0.20.1+1, ...)

PS> cd "C:\Program Files\Google\Chrome\Application"
PS> (Get-Item chrome.exe).VersionInfo.ProductVersion
159.0.8154.108
```
@@ Première vérification, Java. Ouvre PowerShell et demande sa version. PowerShell est la fenêtre de commandes de Windows.
@@[1-4] La première ligne contient dix-sept : c'est ce qu'on veut. Temurin est une distribution gratuite de Java. Si Windows répond que le terme n'est pas reconnu, Java est absent, ou la fenêtre a été ouverte avant l'installation.
@@[6-8] Deuxième vérification, Chrome. Cette commande lit son numéro de version sans ouvrir le navigateur. Retiens le premier nombre, cent cinquante-neuf. C'est la version majeure, et le pilote devra porter la même.

=== points | Installer Maven sans rien casser
- Télécharger l'archive sur le site d'Apache
- Comparer l'empreinte du fichier
- Décompresser dans un dossier du TP
- L'ajouter au chemin de la fenêtre seulement
@@ Maven est un simple dossier à décompresser. Aucun droit d'administrateur n'est nécessaire, ce qui est pratique sur un ordinateur d'entreprise.
@@ On télécharge l'archive depuis le site officiel d'Apache, et seulement celui-là.
@@ Puis on compare son empreinte avec celle publiée par Apache. L'empreinte est une longue suite de caractères calculée à partir du fichier. Si un seul octet change, elle change complètement. C'est ta preuve que le fichier est le bon.
@@ On décompresse dans un dossier réservé au TP. Le jour où tu veux tout enlever, tu supprimes ce dossier, et c'est fini.
@@ Enfin, on ajoute Maven au chemin de la fenêtre ouverte, pas à celui de Windows. En échange, il faut refaire ce réglage à chaque nouvelle fenêtre. Le TP un te donne le bloc complet à copier.

=== terminal | Maven répond
```console
PS> $env:Path = "C:\tp-qa\selenium\outils\apache-maven-3.10.3\bin;$env:Path"
PS> mvn -v
Apache Maven 3.10.3 (4234abdc589185140e07bdddc1df8641e20288df)
Maven home: C:\tp-qa\selenium\outils\apache-maven-3.10.3
Java version: 17.0.20.1, vendor: Eclipse Adoptium, runtime: ...
Default locale: fr_MA, platform encoding: Cp1252, ...
OS name: "windows 11", version: "10.0", arch: "amd64", ...
```
@@[1] La première ligne met le dossier de Maven au début du chemin de recherche. Elle n'affiche rien, et c'est normal.
@@[2-5] Puis on demande la version. Lis toujours trois choses : la version de Maven, son dossier, et surtout le Java qu'il utilise. C'est le piège classique. Tu as installé Java dix-sept, mais Maven en trouve un autre, plus ancien, à cause d'une variable qui s'appelle JAVA HOME.
@@[6,7] La ligne sur l'encodage, Cp douze cent cinquante-deux, explique pourquoi les accents s'affichent parfois mal sous Windows. Le TP contient le réglage qui corrige cela.

=== schema | Ce que contient le projet
```mermaid
flowchart TD
  P["projet"] --> X["pom.xml<br/>bibliothèques"]
  P --> S["site<br/>la boutique"]
  P --> T["src/test/java<br/>les tests"]
  P --> R["src/test/resources<br/>les données"]
  P --> G["target<br/>résultats, effaçable"]
```
@@ Un projet Maven a toujours la même forme, et c'est une force : tu reconnais tout de suite n'importe quel projet Java.
@@[X] À la racine, le fichier pom point xml. C'est la carte d'identité du projet : son nom, ses bibliothèques, ses réglages.
@@[T,R] Le code des tests va dans src, test, java. Les données vont juste à côté, dans resources. Si tu places un fichier un dossier trop haut, Maven ne le voit pas, et il annonce zéro test.
@@[S,G] Notre boutique est dans le dossier site. Et tout ce qui est fabriqué arrive dans target. Ce dossier peut être effacé à tout moment, donc on n'y range jamais rien d'important.

=== code | Déclarer Selenium et JUnit
```xml
<dependencies>
  <dependency>
    <groupId>org.seleniumhq.selenium</groupId>
    <artifactId>selenium-java</artifactId>
    <version>4.55.0</version>
    <scope>test</scope>
  </dependency>
  <dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.14.5</version>
    <scope>test</scope>
  </dependency>
</dependencies>
```
@@ Voici la partie du pom qui nous intéresse. Une dépendance, c'est une bibliothèque dont le projet a besoin. On la décrit avec trois informations : qui la publie, comment elle s'appelle, et quelle version on veut.
@@[2-7] Pour Selenium, une seule entrée suffit. Elle apporte la prise en charge de Chrome, d'Edge, de Firefox et de Safari. Le mot test, à la fin, dit que la bibliothèque sert seulement aux tests, pas à l'application.
@@[8-13] Même chose pour JUnit. On fixe toujours une version précise. Avec une version flottante, tes tests pourraient casser un lundi matin, alors que personne n'a touché au code.

=== definition | Selenium Manager
Selenium Manager
Petit programme livré avec Selenium. Il lit la version du navigateur, puis trouve ou télécharge le pilote compatible.
Actif tout seul depuis la version 4.6, quand tu n'indiques aucun pilote.
@@ Pendant longtemps, l'étape la plus pénible était le pilote. Il fallait le télécharger à la main, le ranger au bon endroit, et recommencer à chaque mise à jour de Chrome. Beaucoup de vieux tutoriels le demandent encore.
@@ Depuis Selenium quatre point six, c'est fini. Selenium Manager s'en occupe quand tu crées le navigateur. Si un tutoriel te demande de définir une propriété système avec le chemin de ChromeDriver, il date : tu peux passer cette étape.

=== schema | Comment le pilote est choisi
```mermaid
flowchart LR
  A{"Pilote<br/>indiqué ?"} -->|oui| F["Démarrer<br/>la session"]
  A -->|non| B{"Présent dans<br/>le PATH ?"}
  B -->|oui| F
  B -->|non| C["Lire la version<br/>de Chrome"]
  C --> D{"Déjà en<br/>cache ?"}
  D -->|oui| F
  D -->|non| E["Télécharger"]
  E --> F
```
@@ Voici comment il décide. D'abord, est-ce que ton code indique un pilote précis ? Si oui, on l'utilise et on s'arrête là.
@@[B] Sinon, il regarde dans le PATH, la liste des dossiers où Windows cherche les programmes. Attention : un vieux ChromeDriver oublié ici passe avant tout le reste. C'est une panne très courante.
@@[C,D] S'il n'y a rien, il lit la version de ton Chrome, puis cherche dans son cache, un dossier de ton compte, si le bon pilote est déjà là.
@@[E,F] Et s'il manque, il le télécharge une seule fois. Il faut donc une connexion Internet au premier lancement, et ensuite tout va plus vite.

=== terminal | Voir ses décisions
```console
PS> $env:SE_DEBUG = "true"
PS> mvn -ntp test 2>&1 |
>>   Select-String "Required driver|in the cache|Starting|started"
PRÉCIS: Required driver: chromedriver 159.0.8154.112
PRÉCIS: chromedriver 159.0.8154.112 already in the cache
Starting ChromeDriver 159.0.8154.112 (320e043c2711...) on port 37997
ChromeDriver was started successfully on port 37997.

PS> Remove-Item Env:SE_DEBUG
```
@@ Tu n'es pas obligé de le croire sur parole. Avec la variable SE DEBUG, Selenium raconte tout ce qu'il fait. Et comme il est très bavard, on filtre les lignes qui parlent du pilote.
@@[4-7] On lit l'histoire complète : le pilote nécessaire, trouvé dans le cache, puis démarré sur un port libre de la machine. Remarque que le numéro finit par cent douze, alors que Chrome finit par cent huit. Ce n'est pas un problème, seule la version majeure doit être la même.
@@[9] Pense à éteindre ce mode ensuite, sinon chaque lancement remplira ton écran de messages, et tu ne verras plus le résultat de tes tests.

=== tableau | Les réglages utiles en entreprise
| Besoin | Variable |
|---|---|
| passer par un proxy | SE_PROXY |
| interdire tout téléchargement | SE_OFFLINE |
| utiliser un miroir interne | SE_DRIVER_MIRROR_URL |
| changer le dossier du cache | SE_CACHE_PATH |
| ignorer un pilote du PATH | SE_SKIP_DRIVER_IN_PATH |
| ne pas envoyer de statistiques | SE_AVOID_STATS |
@@ En entreprise, tout ne se passe pas toujours aussi bien, parce que le réseau est filtré. Selenium Manager se règle avec des variables d'environnement, dont voici les principales.
@@[1-3] Tu peux lui donner un proxy, lui interdire tout téléchargement, ou l'envoyer vers une copie interne des pilotes. C'est la solution propre quand les machines n'ont pas accès à Internet.
@@[4,5] Tu peux aussi déplacer le cache, ou ignorer un vieux pilote qui traîne dans le PATH.
@@[6] La dernière concerne la confidentialité. Par défaut, Selenium envoie des statistiques d'usage anonymes. Signale-le à ton équipe sécurité, et coupe-le si elle le demande.

=== terminal | Démarrer la boutique
```console
PS> node C:\tp-qa\selenium\projet\site\server.mjs
Boutique TP : http://localhost:4300

# dans une deuxième fenêtre
PS> Invoke-RestMethod http://localhost:4300/api/produits

id nom     prix stock
-- ---     ---- -----
 1 Clavier 49.9     5
 2 Souris  19.9    12
 3 Écran    189     2
 4 Casque  79.5     0
```
@@ Dernière pièce : le site à tester. On le démarre avec Node, dans sa propre fenêtre.
@@[1,2] Il affiche son adresse et garde la main. C'est normal, il attend les visites. Laisse cette fenêtre ouverte. S'il répond que l'adresse est déjà utilisée, c'est souvent parce qu'une autre fenêtre le fait déjà tourner.
@@[4-12] Dans une autre fenêtre, on demande la liste des produits. Le site répond avec quatre articles. Note bien le casque : son stock est à zéro. Il nous servira à tester un produit épuisé.

=== tableau | Les pannes d'installation
| Message | Cause | Solution |
|---|---|---|
| mvn n'est pas reconnu | nouvelle fenêtre | refaire le réglage du chemin |
| No compiler is provided | JRE au lieu du JDK | installer un JDK 17 |
| release version 17 not supported | Java trop ancien | corriger JAVA_HOME |
| No tests to run | fichier mal placé | revoir l'arborescence |
| SessionNotCreatedException | vieux pilote | nettoyer le PATH ou le cache |
@@ Voici les pannes que tu risques de rencontrer. Garde ce tableau sous la main, il est aussi dans le support de cours.
@@[1] Si Maven n'est pas reconnu, tu as sans doute ouvert une nouvelle fenêtre. Refais le réglage du chemin.
@@[2,3] Les deux suivantes viennent de Java : soit tu as un JRE sans compilateur, soit Maven utilise une version trop ancienne. La commande mvn, espace, tiret v, te donne la réponse en deux secondes.
@@[4] Zéro test trouvé, c'est presque toujours un fichier au mauvais endroit, ou une classe dont le nom ne finit pas par Test.
@@[5] Et une session impossible à créer indique un pilote incompatible. Cherche un ancien ChromeDriver oublié sur la machine.

=== quiz | Le vieux pilote
Chrome vient d'être mis à jour. Le test échoue : le pilote ne supporte qu'une version plus ancienne. Que vérifies-tu ?
A. Le mot de passe du compte de test
B. Un ancien chromedriver présent dans le PATH
C. Le nom de la classe de test
Réponse : B
@@ Un cas très courant. Chrome vient d'être mis à jour cette nuit. Ce matin, le test échoue, et le message dit que le pilote ne supporte qu'une version plus ancienne. Que vérifies-tu ? A, le mot de passe du compte de test. B, un ancien ChromeDriver présent dans le PATH. C, le nom de la classe.
@@ Réfléchis un instant. Selenium Manager devrait trouver le bon pilote tout seul. Pourquoi ne l'a-t-il pas fait ?
@@ Réponse B. Un pilote trouvé dans le PATH passe avant le téléchargement automatique. Supprime ce vieux fichier, et Selenium Manager reprendra la main. Le mot de passe n'a rien à voir, car aucune page n'a été ouverte. Quant au nom de la classe, il aurait donné zéro test, pas une erreur de version.

=== exercice | Contrôle ton poste
- Fais les quatre vérifications : Java, Maven, Chrome, boutique
- Note la version majeure de Chrome
- Trouve où se trouve ton cache de pilotes
- Bonus : que se passe-t-il si la boutique est arrêtée ?
@@ À toi. Fais les quatre vérifications sur ton poste, note la version majeure de Chrome, puis cherche le dossier du cache. Sans réglage particulier, il est dans ton compte, dans un dossier point cache, puis selenium. Il n'apparaîtra qu'après le premier test.
@@ Pour le bonus, essaie de demander la liste des produits avec la boutique arrêtée, et lis bien le message. Mets la vidéo en pause, et prends ton temps. Le TP un te guide pas à pas.

=== points | Résumé du module 2
- Un JDK 17, pas un JRE
- Maven télécharge Selenium et JUnit pour toi
- Selenium Manager trouve le pilote compatible
- Une vérification après chaque étape
@@ Retenons l'essentiel. Il faut un JDK pour compiler, et Maven doit utiliser ce JDK là.
@@ Selenium et JUnit sont déclarés dans le pom. Tu ne télécharges aucun fichier à la main.
@@ Selenium Manager choisit le pilote. Et quand il se trompe, c'est souvent à cause d'un vieux pilote ou d'un réseau filtré.
@@ Surtout, on vérifie après chaque étape, sans attendre la fin. Pour le bonus, PowerShell disait qu'il ne pouvait pas se connecter au serveur. Garde ce message en tête : Chrome dira la même chose à sa façon. Dans le module trois, on écrit enfin notre premier test, et on le regarde passer au vert.
