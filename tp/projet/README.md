# TP Selenium : projet complet

Selenium 4.55.0, JUnit 5.14.5, Java 17, Maven 3.10.3. Les quatre TP du dossier parent expliquent chaque étape. Copie ce dossier dans `C:\tp-qa\selenium\projet` avant de commencer.

## 1. Préparer la fenêtre PowerShell

```powershell
# Se place dans le projet.
Set-Location C:\tp-qa\selenium\projet
# Rend Maven disponible dans cette fenêtre (installé au TP 1).
$env:Path = "C:\tp-qa\selenium\outils\apache-maven-3.10.3\bin;$env:Path"
# Range les bibliothèques et les pilotes dans le dossier du TP.
$env:MAVEN_ARGS = "-Dmaven.repo.local=C:\tp-qa\selenium\depot-maven"
$env:SE_CACHE_PATH = "C:\tp-qa\selenium\cache-selenium"
# Affiche correctement les accents et le signe euro.
$env:MAVEN_OPTS = "-Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dstdout.encoding=UTF-8"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
```

Résultat : rien ne s'affiche, le début de la ligne devient `PS C:\tp-qa\selenium\projet>`.
Ce que montre le résultat : la fenêtre est prête. Si `mvn -v` ne répond pas ensuite, le chemin de Maven est faux.

## 2. Démarrer le site

```powershell
# Dans une deuxième fenêtre : lance le site sur le port 4300.
node C:\tp-qa\selenium\projet\site\server.mjs
```

Résultat : `Boutique TP : http://localhost:4300`
Ce que montre le résultat : le site attend les visites, la fenêtre doit rester ouverte. `EADDRINUSE` : le port est déjà pris.

## 3. Lancer les tests

```powershell
# Compile et lance toute la série (sauf les étiquettes demo et atelier).
mvn -ntp clean test
```

Résultat attendu à la fin : `Tests run: 37, Failures: 0, Errors: 0, Skipped: 0` puis `BUILD SUCCESS`.
Ce que montre le résultat : tous les tests sont verts. `ERR_CONNECTION_REFUSED` : le site est arrêté.

Les tests de la page `/atelier` (listes, alertes, cadres, onglets, fichiers, pannes provoquées) ont leur propre étiquette :

```powershell
# Remplace la liste des exclusions par « demo » seule, puis garde les tests marqués atelier.
mvn -ntp test "-Dgroupes.exclus=demo" "-Dgroups=atelier"
```

Résultat attendu : `Failures: 0, Errors: 0` puis `BUILD SUCCESS`, en deux minutes environ.
Ce que montre le résultat : les cas particuliers fonctionnent avec ta version de Chrome. Un message d'erreur de Chrome peut changer d'une version à l'autre.

## 4. Fabriquer le rapport

```powershell
# Crée target\reports\surefire.html à partir des résultats, sans relancer les tests.
mvn -ntp surefire-report:report-only
```

Résultat : `BUILD SUCCESS`.
Ce que montre le résultat : la page est créée. Ouvre-la avec `Invoke-Item target\reports\surefire.html`.

## Réglages

| Variable | Valeur par défaut | Rôle |
|---|---|---|
| `URL_SITE` | `http://localhost:4300` | adresse du site testé |
| `NAVIGATEUR` | `chrome` | `chrome` ou `edge` |
| `VISIBLE` | `non` | `oui` pour voir le navigateur |
| `PORT` | `4300` | port du site (lu par `server.mjs`) |
