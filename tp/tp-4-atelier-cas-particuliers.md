# TP 4. L'atelier : listes, alertes, cadres, onglets et fichiers

Auteur : Idriss Kriouile, Tech Lead Automation et QA. À faire après le module 6. Durée : une heure et demie environ.

**But** : traiter chaque cas particulier et reconnaître l'erreur qu'il provoque. Le site tourne et la fenêtre est préparée (TP 1).

![La page d'atelier](../captures/atelier.png)

## 1. Visiter la page

Ouvre la page d'atelier dans ton navigateur.

```powershell
Start-Process http://localhost:4300/atelier
```

**Lire le résultat.** La page de l'image s'affiche. Fais chaque geste à la main avant de l'automatiser : tu sauras quel effet attendre.

Ouvre ensuite les outils avec F12, onglet Elements, puis Ctrl+F. Essaie `#ville`, `iframe` et `app-recherche`. **Lire le résultat.** Chacun donne « 1 of 1 ». Un sélecteur qui donne 0 ici donnera `NoSuchElementException` dans ton test.

## 2. Lancer les exemples

Les tests de cette page portent l'étiquette `atelier`, exclue par défaut. La première option lève cette exclusion, la seconde choisit la classe.

```powershell
mvn -ntp test "-Dgroupes.exclus=demo" "-Dtest=AtelierTest"
```

```console
[INFO]    +-- [OK] boîte de dialogue acceptée - 2.258 s
[INFO]    +-- [OK] nouvel onglet - 1.183 s
[INFO]    +-- [OK] Shadow DOM - 1.327 s
[INFO]    +-- [OK] menu au survol - 1.612 s
[INFO]    +-- [OK] champ dans un cadre - 1.159 s
[INFO]    +-- [OK] envoi d'un fichier - 2.118 s
[INFO]    +-- [OK] liste déroulante - 1.382 s
[INFO]    +-- [OK] voile de chargement - 3.277 s
[INFO]    '-- [OK] bouton de la ligne Clavier, en XPath - 1.285 s
```

**Lire le résultat.** Neuf cas, neuf tests. Le voile est le plus long : il reste affiché 1,2 seconde, et le test attend juste ce qu'il faut. Zéro test lancé : tu as oublié `"-Dgroupes.exclus=demo"`.

## 3. Voir les erreurs en vrai

`PannesTest` provoque huit erreurs et vérifie leur type.

```powershell
mvn -ntp test "-Dgroupes.exclus=demo" "-Dtest=PannesTest"
```

```console
[INFO]    +-- [OK] élément cherché hors de son cadre - 1.341 s
[INFO]    +-- [OK] clic intercepté par un voile - 2.328 s
[INFO]    +-- [OK] onglet fermé sans retour - 1.287 s
[INFO]    +-- [OK] référence périmée après un tri - 1.728 s
[INFO]    +-- [OK] commande après quit - 2.182 s
[INFO]    +-- [OK] élément présent mais caché - 0.989 s
[INFO]    +-- [OK] alerte oubliée - 0.992 s
[INFO]    '-- [OK] XPath donné comme CSS - 1.009 s
```

**Lire le résultat.** Les tests sont verts parce que l'erreur attendue s'est bien produite. Les messages réels sont affichés plus haut dans la console. Associe-les :

| Message (début) | Exception | Remède |
|---|---|---|
| `no such element: Unable to locate element` | `NoSuchElementException` | vérifier le cadre, l'onglet, puis l'attente |
| `element click intercepted` | `ElementClickInterceptedException` | attendre la fin du voile |
| `no such window: target window already closed` | `NoSuchWindowException` | revenir à l'onglet d'origine |
| `stale element reference` | `StaleElementReferenceException` | chercher de nouveau |
| `Session ID is null` | `NoSuchSessionException` | ne rien faire après `quit()` |
| `element not interactable` | `ElementNotInteractableException` | rendre l'élément visible |
| `unexpected alert open` | `UnhandledAlertException` | répondre à l'alerte |
| `invalid selector` | `InvalidSelectorException` | corriger le sélecteur |

## 4. Une panne à refaire : l'alerte qui disparaît

Dans `support/Navigateurs.java`, mets en commentaire la ligne `setUnhandledPromptBehaviour` de la branche `chrome`, puis relance un seul test.

```powershell
mvn -ntp test "-Dgroupes.exclus=demo" "-Dtest=AtelierTest#alerte"
```

```console
[ERROR]   AtelierTest.alerte » Timeout Expected condition failed:
          waiting for alert to be present
```

**Lire le résultat.** Avec BiDi activé et Chrome 159, la boîte était refermée avant que le test la voie. Si ton Chrome se comporte autrement, le test peut rester vert : c'est aussi une information. Remets la ligne et vérifie que le test est vert.

## 5. Exercices

1. **Annuler.** Clique sur « Supprimer », réponds Annuler, et vérifie que l'article est toujours présent.
2. **Le voile.** Clique sur « Calculer », puis sur « Commander » dès que c'est possible. Aucune pause fixe.
3. **Le parcours.** Dans un seul test : choisis Fès, écris 16 chiffres dans le cadre, trie le tableau, lis le prix du clavier.
4. **Expliquer.** Un collègue a réglé l'exercice 2 avec un clic en JavaScript. Le test est vert. Que lui réponds-tu ?

## 6. Solutions

Les trois codes sont dans `atelier/SolutionsCoursTest.java`. Lance-les.

```powershell
mvn -ntp test "-Dgroupes.exclus=demo" "-Dtest=SolutionsCoursTest"
```

**Lire le résultat.** `Failures: 0, Errors: 0`. Compare ensuite avec ton code.

**1.** `dismiss()` correspond à Annuler.

```java
driver.findElement(By.id("supprimer")).click();
new WebDriverWait(driver, Duration.ofSeconds(5))
    .until(ExpectedConditions.alertIsPresent()).dismiss();
assertEquals("Article présent", driver.findElement(By.id("etat")).getText());
```

**2.** `elementToBeClickable` ne suffit pas : le bouton est visible et actif, même sous le voile. On attend la disparition du voile.

```java
driver.findElement(By.id("calculer")).click();
attente.until(ExpectedConditions.invisibilityOfElementLocated(By.id("voile")));
driver.findElement(By.id("commander")).click();
```

**3.** Deux pièges : revenir du cadre avant de chercher le bouton, et chercher la ligne **après** le tri.

```java
new Select(driver.findElement(By.id("ville"))).selectByVisibleText("Fès");

attente.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("paiement")));
driver.findElement(By.id("carte")).sendKeys("4242424242424242");
assertEquals("16 chiffres", driver.findElement(By.id("fin")).getText());
driver.switchTo().defaultContent();

driver.findElement(By.id("trier")).click();
assertEquals("49,90 €", driver.findElement(
    By.xpath("//tr[td[normalize-space()='Clavier']]/td[2]")).getText());
```

**4.** Le clic en JavaScript traverse le voile. Le test est vert, mais un utilisateur, lui, ne pourrait pas cliquer. Si demain le voile ne disparaît plus, le site sera inutilisable et ce test restera vert.
