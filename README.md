# Selenium WebDriver avec Java

**Auteur : Idriss Kriouile**, ingénieur QA senior, Tech Lead Automation et QA chez ALTEN. Plus de huit ans d'expérience dans la banque, la monétique, l'ERP industriel et le retail.

Un cours vidéo en français, en 12 modules d'environ 10 minutes, avec un support écrit, quatre travaux pratiques et un projet Java complet. Il part de zéro et va jusqu'aux tests lancés en parallèle et en intégration continue.


[![Couverture du cours](support/couverture.jpg)](https://salistar.com/formation/selenium)

- **Suivre le cours en ligne** : https://salistar.com/formation/selenium
- **Support écrit** : [PDF, 21 pages](support/cours-selenium.pdf)
- **Travaux pratiques et corrigés** : [archive ZIP](support/tp-selenium.zip) ou dossier [tp](tp)
- **Vidéos** : 12 modules, 1 h 58 au total, dans la [publication « videos »](../../releases/tag/videos), sous-titres dans [sous-titres](sous-titres)

## Programme

| N° | Module | Objectif |
|---|---|---|
| 1 | Comprendre Selenium et WebDriver | Savoir expliquer le chemin d'une commande, du code Java jusqu'au navigateur, et trouver le maillon en cause quand ça casse. |
| 2 | Installer Java, Maven et laisser faire Selenium Manager | Préparer un poste Windows complet, vérifier chaque étape et comprendre comment le pilote est choisi. |
| 3 | Écrire et lire son premier test | Écrire un premier test complet, le lancer, lire un résultat vert puis un résultat rouge sans paniquer. |
| 4 | Trouver les éléments : des sélecteurs qui durent | Choisir un localisateur stable, écrire du CSS et du XPath utiles, et réparer un sélecteur fragile. |
| 5 | Attendre au bon moment, sans pause fixe | Remplacer chaque pause fixe par une attente sur un état, choisir la bonne condition et éviter les délais cachés. |
| 6 | Listes, alertes, cadres, onglets et fichiers | Traiter les cas particuliers de l'interface et reconnaître les erreurs qu'ils provoquent. |
| 7 | Ranger son code avec le Page Object | Séparer l'histoire du test et les détails de la page, pour corriger à un seul endroit quand l'écran change. |
| 8 | Maîtriser ses données de test | Lancer un même test avec plusieurs données, isoler chaque test et préparer un état sans passer par l'écran. |
| 9 | Des échecs qui s'expliquent : captures et rapports | Enregistrer une preuve à chaque échec, mener une enquête sur un cas réel et publier un rapport lisible. |
| 10 | Plusieurs navigateurs, en parallèle, puis avec la Grid | Lancer les mêmes tests sur un autre navigateur, les exécuter en parallèle sans mélange et comprendre Selenium Grid. |
| 11 | Traquer les tests instables et déboguer | Prouver qu'un test est instable, trouver sa cause avec méthode et utiliser le débogueur pas à pas. |
| 12 | Des tests en continu, et la suite de ton parcours | Lancer les tests à chaque changement sur un serveur, choisir quoi lancer et quand, puis comparer Selenium et Playwright sans parti pris. |

## Comment suivre

1. Regarde un module, et mets la vidéo en pause à chaque exercice.
2. Relis le chapitre du même numéro dans `cours.md` et fais ses exercices.
3. Fais les TP dans l'ordre : le 1 après le module 3, le 4 après le module 6, le 2 après le module 8, le 3 après le module 12.

## Travaux pratiques

Il faut Windows, un JDK 17 ou plus, Chrome et Node.js 18 ou plus. Le TP 1 installe Maven dans un dossier séparé.

| TP | Sujet | Durée |
|---|---|---|
| [1](tp/tp-1-installer-et-premier-test.md) | Installer l'atelier et lancer le premier test | 1 h |
| [2](tp/tp-2-tester-la-boutique.md) | Tester la boutique avec des Page Objects | 2 h |
| [3](tp/tp-3-enqueter-et-automatiser.md) | Enquêter, faire un rapport, accélérer, automatiser | 2 h |
| [4](tp/tp-4-atelier-cas-particuliers.md) | Listes, alertes, cadres, onglets et fichiers | 1 h 30 |

Démarrage rapide, depuis `tp/projet`, avec Java 17 et Maven déjà installés :

```powershell
# Fenêtre 1 : démarre la boutique sur le port 4300
node site/server.mjs
# Fenêtre 2 : compile et lance les 37 tests de la boutique
mvn -ntp clean test
```

Résultat attendu : `Tests run: 37, Failures: 0, Errors: 0`, puis `BUILD SUCCESS`.

## Ce qui a été vérifié

- Le projet a été exécuté sous Windows 11 avec Selenium 4.55.0, JUnit 5.14.5, Java 17, Maven 3.10.3 et Chrome 159. Les tests de fumée ont aussi tourné dans Edge.
- Les sorties de terminal et les captures viennent de ces exécutions, parfois raccourcies. Le port du labo y est remplacé par 4300.
- **Non exécutés** : Selenium Grid, Docker, Firefox, et les fichiers GitHub Actions et GitLab CI. Ils suivent la documentation officielle.

## Structure

```text
modules/        texte des 12 modules (diapos et narration)
captures/       captures réelles utilisées dans les modules et les TP
cours.md        support écrit, un chapitre par module, exercices corrigés
infos.json      titre, prérequis, acquis et liste des modules
lexique.txt     prononciation des mots anglais pour la voix de synthèse
tp/             quatre TP pas à pas
tp/projet/      boutique d'entraînement, tests Java, fichier de CI
```

Le compte `testeur@example.com` de la boutique est inventé et ne fonctionne que sur ta machine.

## Crédits

Cours conçu par Idriss Kriouile, Ingénieur QA Senior, Test Automation et Qualité en CI/CD, aujourd'hui Tech Lead Automation & QA chez ALTEN. Textes préparés avec l'aide d'outils d'IA. Narration en voix de synthèse Kokoro, entraînée sur la voix française SIWIS (CC BY 4.0). Sous-titres synchronisés avec Whisper.
