# TP 1. Installer l'atelier et lancer le premier test

Auteur : Idriss Kriouile, Tech Lead Automation et QA. À faire après les modules 1 à 3. Durée : une heure environ.

**But** : obtenir un test vert qui ouvre Chrome, lit une page et ferme tout. Chaque commande est précédée de ce qu'elle fait et suivie de la façon de lire son résultat.

> Les sorties montrées sont réelles (Windows 11, PowerShell 5.1). La lettre du lecteur du labo est remplacée par `C:` et le port du labo par 4300, la valeur par défaut chez toi. Les numéros de version et les durées seront différents sur ton PC.

## 1. Contrôler Java, Node.js et Chrome

Affiche la version de Java. Il faut un JDK 17 ou plus récent.

```powershell
java -version
```

```console
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment Temurin-17.0.20.1+1 (build 17.0.20.1+1)
```

**Lire le résultat.** Le premier nombre, 17, est celui qui compte. « Terme non reconnu » : installe Temurin 17 (JDK, Windows x64) depuis `adoptium.net`, coche l'option `JAVA_HOME`, puis ouvre une nouvelle fenêtre.

Affiche la version de Node.js. Il sert uniquement à lancer le site d'entraînement.

```powershell
node -v
```

**Lire le résultat.** Une version 18 ou plus convient. Selenium n'a pas besoin de Node.js.

Lit la version de Chrome sans l'ouvrir.

```powershell
(Get-Item "C:\Program Files\Google\Chrome\Application\chrome.exe").VersionInfo.ProductVersion
```

**Lire le résultat.** Retiens le premier nombre : le pilote téléchargé plus loin devra porter le même. Si le chemin n'existe pas, Chrome est peut-être dans `$env:LOCALAPPDATA\Google\Chrome\Application`.

## 2. Installer Maven sans toucher à Windows

Crée un dossier pour les outils. `-Force` évite une erreur s'il existe déjà.

```powershell
New-Item -ItemType Directory -Force C:\tp-qa\selenium\outils
```

**Lire le résultat.** Une ligne qui commence par `d-----` : le dossier existe. « Accès refusé » : choisis un autre dossier, sans espace ni accent, et remplace le chemin partout.

Se place dans ce dossier, où les fichiers seront enregistrés.

```powershell
Set-Location C:\tp-qa\selenium\outils
```

**Lire le résultat.** Rien ne s'affiche, mais le début de la ligne change : `PS C:\tp-qa\selenium\outils>`.

Télécharge Maven depuis le site d'Apache (environ 9 Mo).

```powershell
Invoke-WebRequest "https://dlcdn.apache.org/maven/maven-3/3.10.3/binaries/apache-maven-3.10.3-bin.zip" -OutFile maven.zip
```

**Lire le résultat.** Aucun texte : c'est bon. Une erreur 404 veut dire qu'une version plus récente l'a remplacée : prends le numéro affiché sur `maven.apache.org/download.cgi`.

Télécharge l'empreinte publiée par Apache, sur un autre serveur.

```powershell
Invoke-WebRequest "https://downloads.apache.org/maven/maven-3/3.10.3/binaries/apache-maven-3.10.3-bin.zip.sha512" -OutFile maven.sha512
```

**Lire le résultat.** Aucun texte non plus.

Calcule l'empreinte du fichier reçu et la compare à celle d'Apache.

```powershell
(Get-FileHash maven.zip -Algorithm SHA512).Hash -eq (Get-Content maven.sha512 -Raw).Trim().Split(" ")[0]
```

```console
True
```

**Lire le résultat.** `True` : tu as exactement le fichier publié. `False` : supprime les deux fichiers et recommence, ne les utilise pas.

Décompresse l'archive dans le dossier courant.

```powershell
Expand-Archive maven.zip -DestinationPath .
```

**Lire le résultat.** Aucun texte. Un dossier `apache-maven-3.10.3` est apparu.

## 3. Installer le projet du cours

Copie le projet fourni. Remplace le premier chemin par l'endroit où se trouve ce dépôt.

```powershell
Copy-Item -Recurse "C:\chemin\vers\le\depot\tp\projet" C:\tp-qa\selenium\projet
```

**Lire le résultat.** Rien ne s'affiche. Si PowerShell dit que le chemin n'existe pas, vérifie le premier.

Se place dans le projet, là où se trouve `pom.xml`.

```powershell
Set-Location C:\tp-qa\selenium\projet
```

**Lire le résultat.** Le début de la ligne devient `PS C:\tp-qa\selenium\projet>`. Toutes les commandes `mvn` se lancent ici.

## 4. Préparer la fenêtre

Ce bloc est à recopier **au début de chaque séance**. Il rend `mvn` disponible, range les téléchargements dans le dossier du TP et corrige l'affichage des accents. Il ne modifie pas Windows.

```powershell
$env:Path = "C:\tp-qa\selenium\outils\apache-maven-3.10.3\bin;$env:Path"
$env:MAVEN_ARGS = "-Dmaven.repo.local=C:\tp-qa\selenium\depot-maven"
$env:SE_CACHE_PATH = "C:\tp-qa\selenium\cache-selenium"
$env:MAVEN_OPTS = "-Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dstdout.encoding=UTF-8"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
```

**Lire le résultat.** Aucun texte : donner une valeur à une variable n'affiche rien.

Demande à Maven sa version et celle du Java qu'il utilise.

```powershell
mvn -v
```

```console
Apache Maven 3.10.3 (4234abdc589185140e07bdddc1df8641e20288df)
Maven home: C:\tp-qa\selenium\outils\apache-maven-3.10.3
Java version: 17.0.20.1, vendor: Eclipse Adoptium
```

**Lire le résultat.** Ligne 2 : c'est bien le Maven du TP. Ligne 3 : Java 17 ou plus. « `mvn` n'est pas reconnu » : la première ligne du bloc est fausse, ou tu as changé de fenêtre.

## 5. Démarrer le site

**Dans une deuxième fenêtre**, lance la boutique et garde-la active.

```powershell
node C:\tp-qa\selenium\projet\site\server.mjs
```

```console
Boutique TP : http://localhost:4300
```

**Lire le résultat.** L'adresse s'affiche et la fenêtre reste occupée : c'est normal. Ctrl+C arrêtera le site. `EADDRINUSE` : le port est pris ; tape `$env:PORT = "4301"` ici et `$env:URL_SITE = "http://localhost:4301"` dans la fenêtre des tests.

**Dans la première fenêtre**, demande la liste des produits au site.

```powershell
Invoke-RestMethod http://localhost:4300/api/produits
```

```console
id nom     prix stock
-- ---     ---- -----
 1 Clavier 49.9     5
 2 Souris  19.9    12
 3 Écran    189     2
 4 Casque  79.5     0
```

**Lire le résultat.** Quatre produits, dont un casque sans stock. « Impossible de se connecter » : le site est arrêté.

## 6. Lancer le premier test

Compile le projet et lance une seule classe. `-ntp` cache les lignes de téléchargement.

```powershell
mvn -ntp test "-Dtest=PremierTest"
```

```console
[INFO] ---boutique.PremierTest - 6.652 s
[INFO]    '-- [OK] laPageDeConnexionSOuvre - 6.499 s
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**Lire le résultat.** `[OK]` : ton test a réussi. La première fois, plusieurs minutes peuvent passer sans texte : Maven télécharge les bibliothèques et Selenium le pilote. Les guillemets autour de l'option sont nécessaires dans PowerShell dès qu'elle contient un point ; prends l'habitude de les mettre toujours.

Cherche le pilote que Selenium Manager a rangé pour toi.

```powershell
Get-ChildItem C:\tp-qa\selenium\cache-selenium -Recurse -Filter *.exe | Select-Object FullName
```

```console
C:\tp-qa\selenium\cache-selenium\chromedriver\win64\159.0.8154.112\chromedriver.exe
```

**Lire le résultat.** Le premier nombre de la version est celui de ton Chrome. La fin peut être différente.

## 7. Exercices

1. **Voir le navigateur.** Relance le test avec la fenêtre visible, puis reviens au réglage normal.
2. **Un test rouge.** Dans `PremierTest`, remplace le titre attendu par `Accueil`. Relance. Où lis-tu l'attendu, l'obtenu et la ligne ?
3. **Site arrêté.** Arrête le site avec Ctrl+C et relance. L'échec est-il compté dans `Failures` ou dans `Errors` ? Pourquoi ?
4. **Ton test.** Ajoute une méthode qui vérifie que la page contient un bouton « Se connecter ».

## 8. Solutions

**Exercice 1.** `VISIBLE` est lu par la classe `Config` du projet. `PremierTest`, volontairement minimal, ne l'utilise pas : essaie sur un test du panier.

```powershell
$env:VISIBLE = "oui"
mvn -ntp test "-Dtest=PanierTest#total"
Remove-Item Env:VISIBLE
```

Résultat : une fenêtre Chrome s'ouvre et se ferme en quelques secondes. La dernière ligne évite que toutes les séries suivantes clignotent.

**Exercice 2.** Dans la console, sous `Failures` : `PremierTest.laPageDeConnexionSOuvre:<ligne> expected: <Accueil> but was: <Connexion | Boutique TP>`. Attendu à gauche, obtenu à droite, numéro de ligne après le deux-points. Remets le bon titre.

**Exercice 3.** Dans `Errors`, avec `net::ERR_CONNECTION_REFUSED`. Le test n'a rien pu vérifier : ce n'est pas une promesse du site qui est fausse, c'est l'environnement qui manque.

**Exercice 4.**

```java
@Test
void leBoutonSeConnecterExiste() {
    String site = System.getenv().getOrDefault("URL_SITE", "http://localhost:4300");
    ChromeOptions options = new ChromeOptions();
    options.addArguments("--headless=new", "--window-size=1280,900");
    WebDriver driver = new ChromeDriver(options);
    try {
        driver.get(site);
        assertEquals("Se connecter", driver.findElement(By.cssSelector("form button")).getText());
    } finally {
        driver.quit();
    }
}
```

`quit()` est dans un `finally` : le navigateur se ferme même si la vérification échoue. La répétition du début montre pourquoi le TP 2 déplace l'ouverture du navigateur dans une extension.

## 9. Pannes fréquentes

| Symptôme | Cause probable | Solution |
|---|---|---|
| `mvn` n'est pas reconnu | nouvelle fenêtre | recopier le bloc du chapitre 4 |
| `No compiler is provided` | JRE au lieu d'un JDK | installer Temurin 17 JDK, vérifier `JAVA_HOME` |
| `No tests to run` | mauvais dossier ou nom sans `Test` à la fin | comparer avec le projet fourni |
| `Unknown lifecycle phase` | option sans guillemets | `"-D...=..."` |
| `SessionNotCreatedException` | pilote et navigateur incompatibles | mettre Chrome à jour, supprimer `cache-selenium` |
| Téléchargement impossible | proxy d'entreprise | demander les réglages au service informatique |

## 10. Tout enlever

Sort du dossier, car Windows refuse de supprimer un dossier utilisé.

```powershell
Set-Location C:\
```

**Lire le résultat.** Le début de la ligne devient `PS C:\>`.

Supprime tout le TP, **y compris ton projet**. Copie d'abord ce que tu veux garder.

```powershell
Remove-Item -Recurse -Force C:\tp-qa\selenium
```

**Lire le résultat.** Aucun texte. « Utilisé par un autre processus » : le site tourne encore, ferme sa fenêtre.
