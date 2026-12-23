package boutique.exercices;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import boutique.pages.ConnexionPage;
import boutique.pages.PanierPage;
import boutique.pages.ProduitsPage;
import boutique.support.AvecNavigateur;
import boutique.support.Config;
import boutique.support.FauxServeur;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Les corrigés des exercices du TP 2, dans l'ordre. */
@ExtendWith(AvecNavigateur.class)
@DisplayName("Exercices corrigés")
class ExercicesTest {

    @Test
    @DisplayName("ex. 1 : le menu contient trois liens")
    void ex01Menu(WebDriver driver) {
        driver.get(Config.SITE);
        List<String> liens = driver.findElements(By.cssSelector("nav a"))
            .stream().map(WebElement::getText).toList();
        assertEquals(List.of("Connexion", "Produits", "Panier (0)"), liens);
    }

    @Test
    @DisplayName("ex. 2 : la touche Entrée envoie le formulaire")
    void ex02ToucheEntree(WebDriver driver) {
        new ConnexionPage(driver).ouvrir();
        driver.findElement(By.id("email")).sendKeys("testeur@example.com");
        driver.findElement(By.id("mdp")).sendKeys("Secret123", Keys.ENTER);
        new WebDriverWait(driver, Duration.ofSeconds(5))
            .until(ExpectedConditions.titleContains("Produits"));
    }

    @Test
    @DisplayName("ex. 3 : effacer la recherche rend les 4 produits")
    void ex03EffacerLaRecherche(WebDriver driver) {
        ProduitsPage produits = new ProduitsPage(driver).ouvrir().chercher("souris");
        assertEquals(1, produits.noms().size());
        // On efface une lettre à la fois, comme une personne : la page réagit à chaque frappe.
        WebElement champ = driver.findElement(By.id("q"));
        for (int i = 0; i < "souris".length(); i++) champ.sendKeys(Keys.BACK_SPACE);
        assertEquals(4, produits.noms().size());
    }

    @Test
    @DisplayName("ex. 4 : les prix sont écrits au format français")
    void ex04Prix(WebDriver driver) {
        new ProduitsPage(driver).ouvrir();
        List<String> prix = driver.findElements(By.cssSelector("[data-testid='produit'] span"))
            .stream().map(WebElement::getText).toList();
        assertEquals(List.of("49,90 €", "19,90 €", "189,00 €", "79,50 €"), prix);
    }

    @Test
    @DisplayName("ex. 5 : trois souris coûtent 59,70 €")
    void ex05TroisSouris(WebDriver driver) {
        ProduitsPage produits = new ProduitsPage(driver).ouvrir();
        for (int i = 0; i < 3; i++) produits.ajouter("Souris");
        PanierPage panier = new PanierPage(driver).ouvrir();
        assertEquals(List.of("Souris × 3"), panier.lignes());
        assertEquals("59,70 €", panier.total());
    }

    @Test
    @DisplayName("ex. 6 : le panier survit au rechargement")
    void ex06Rechargement(WebDriver driver) {
        ProduitsPage produits = new ProduitsPage(driver).ouvrir().ajouter("Clavier");
        driver.navigate().refresh();
        assertEquals(1, produits.compteurPanier());
    }

    @Test
    @DisplayName("ex. 7 : préparer le panier sans passer par l'écran")
    void ex07PanierPrepare(WebDriver driver) {
        driver.get(Config.SITE);
        ((JavascriptExecutor) driver).executeScript(
            "localStorage.setItem('panier', JSON.stringify([{id:3, nom:'Écran', prix:189, q:2}]))");
        assertEquals("378,00 €", new PanierPage(driver).ouvrir().total());
    }

    @Test
    @DisplayName("ex. 8 : le total est égal à la somme des lignes")
    void ex08Somme(WebDriver driver) {
        new ProduitsPage(driver).ouvrir().ajouter("Clavier").ajouter("Souris").ajouter("Écran");
        PanierPage panier = new PanierPage(driver).ouvrir();
        BigDecimal somme = driver.findElements(By.cssSelector("[data-testid='ligne'] span")).stream()
            .map(WebElement::getText).map(ExercicesTest::montant)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(somme, montant(panier.total()));
    }

    private static BigDecimal montant(String texte) {
        return new BigDecimal(texte.replace(" €", "").replace(",", "."));
    }

    @ParameterizedTest(name = "ex. 9 : {0} répond {1}")
    @CsvSource({ "/, 200", "/produits, 200", "/panier, 200", "/inconnue, 404" })
    void ex09Statuts(String chemin, int statut) throws Exception {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(Config.SITE + chemin)).build();
        var reponse = HttpClient.newHttpClient().send(requete, BodyHandlers.discarding());
        assertEquals(statut, reponse.statusCode());
    }

    @Test
    @DisplayName("ex. 10 : un JSON invalide est refusé avec 400")
    void ex10JsonInvalide() throws Exception {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(Config.SITE + "/api/connexion"))
            .POST(BodyPublishers.ofString("{pas du json")).build();
        var reponse = HttpClient.newHttpClient().send(requete, BodyHandlers.ofString());
        assertEquals(400, reponse.statusCode());
        assertTrue(reponse.body().contains("JSON invalide"));
    }

    @Test
    @DisplayName("ex. 11 : la page remarche quand la panne est finie")
    void ex11RetourALaNormale(WebDriver driver) {
        ProduitsPage produits = new ProduitsPage(driver);
        try (FauxServeur panne = new FauxServeur(driver, "/api/produits", 503)) {
            assertEquals("Produits indisponibles.", produits.ouvrirSansAttendre().messageErreur());
        }
        assertEquals(4, produits.ouvrir().noms().size());
    }

    @Test
    @DisplayName("ex. 12 : un deuxième onglet voit le même panier")
    void ex12DeuxiemeOnglet(WebDriver driver) {
        new ProduitsPage(driver).ouvrir().ajouter("Souris");
        String premier = driver.getWindowHandle();
        driver.switchTo().newWindow(WindowType.TAB);
        assertEquals("19,90 €", new PanierPage(driver).ouvrir().total());
        driver.close();
        driver.switchTo().window(premier);
        assertEquals("Produits | Boutique TP", driver.getTitle());
    }

    @Test
    @DisplayName("ex. 13 : aucune erreur JavaScript pendant un achat")
    void ex13AucuneErreurJavaScript(WebDriver driver) {
        // Les événements arrivent depuis un autre fil d'exécution : il faut une liste adaptée.
        List<String> erreurs = new CopyOnWriteArrayList<>();
        ((RemoteWebDriver) driver).script()
            .addJavaScriptErrorHandler(erreur -> erreurs.add(erreur.getText()));
        new ProduitsPage(driver).ouvrir().ajouter("Clavier");
        new PanierPage(driver).ouvrir().vider();
        assertEquals(List.of(), erreurs);
    }
}
