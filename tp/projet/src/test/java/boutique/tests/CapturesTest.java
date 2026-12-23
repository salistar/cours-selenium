package boutique.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import boutique.pages.ConnexionPage;
import boutique.pages.PanierPage;
import boutique.pages.ProduitsPage;
import boutique.support.AvecNavigateur;
import boutique.support.FauxServeur;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

@ExtendWith(AvecNavigateur.class)
@DisplayName("Captures d'écran")
class CapturesTest {

    @Test
    @DisplayName("photographier les étapes d'un achat")
    void etapesDunAchat(WebDriver driver) throws IOException {
        ConnexionPage connexion = new ConnexionPage(driver).ouvrir();
        photo(driver, "1-connexion");
        connexion.envoyer("testeur@example.com", "MauvaisCode").messageErreur();
        photo(driver, "2-connexion-refusee");
        ProduitsPage produits = new ProduitsPage(driver).ouvrir().ajouter("Clavier").ajouter("Souris");
        photo(driver, "3-produits");
        produits.chercher("imprimante");
        photo(driver, "4-recherche-vide");
        PanierPage panier = new PanierPage(driver).ouvrir();
        photo(driver, "5-panier");
        // Un élément seul se photographie aussi.
        photo(driver.findElement(By.cssSelector("[data-testid='ligne']")), "6-une-ligne");
        panier.vider();
        photo(driver, "7-panier-vide");
    }

    @Test
    @DisplayName("photographier la page pendant une panne")
    void panne(WebDriver driver) throws IOException {
        try (FauxServeur panne = new FauxServeur(driver, "/api/produits", 500)) {
            new ProduitsPage(driver).ouvrirSansAttendre().messageErreur();
            photo(driver, "8-panne");
        }
    }

    /** Fonctionne pour la page (WebDriver) comme pour un élément (WebElement). */
    private void photo(TakesScreenshot source, String nom) throws IOException {
        Path fichier = Files.createDirectories(Path.of("target", "captures")).resolve(nom + ".png");
        Files.write(fichier, source.getScreenshotAs(OutputType.BYTES));
        assertTrue(Files.size(fichier) > 0);
    }

    private void photo(WebDriver driver, String nom) throws IOException {
        photo((TakesScreenshot) driver, nom);
    }
}
