package boutique.atelier;

import static org.junit.jupiter.api.Assertions.assertEquals;

import boutique.pages.LignePanier;
import boutique.pages.PanierPage;
import boutique.pages.ProduitsPage;
import boutique.support.AvecNavigateur;
import boutique.support.Config;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Corrigés des exercices des modules 6, 7 et 11. */
@Tag("atelier")
@ExtendWith(AvecNavigateur.class)
@DisplayName("Solutions du cours")
class SolutionsCoursTest {

    private static final By PRIX_CLAVIER =
        By.xpath("//tr[td[normalize-space()='Clavier']]/td[2]");

    @Test
    @DisplayName("module 6 : liste, cadre puis tri du tableau")
    void parcoursAtelier(WebDriver driver) {
        WebDriverWait attente = new WebDriverWait(driver, Duration.ofSeconds(5));
        driver.get(Config.SITE + "/atelier");
        String prixAvant = driver.findElement(PRIX_CLAVIER).getText();

        new Select(driver.findElement(By.id("ville"))).selectByVisibleText("Fès");

        attente.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("paiement")));
        driver.findElement(By.id("carte")).sendKeys("4242424242424242");
        assertEquals("16 chiffres", driver.findElement(By.id("fin")).getText());
        driver.switchTo().defaultContent();                  // premier piège

        driver.findElement(By.id("trier")).click();
        assertEquals(prixAvant, driver.findElement(PRIX_CLAVIER).getText());   // second piège : chercher après le tri
    }

    @Test
    @DisplayName("module 7 : chaque ligne du panier est un composant")
    void lignesDuPanier(WebDriver driver) {
        new ProduitsPage(driver).ouvrir().ajouter("Clavier").ajouter("Souris").ajouter("Clavier");
        List<LignePanier> details = new PanierPage(driver).ouvrir().details();
        assertEquals("Clavier × 2", details.get(0).nom());
        assertEquals("99,80 €", details.get(0).montant());
        assertEquals("Souris × 1", details.get(1).nom());
    }

    @Test
    @DisplayName("TP 2 : le total est la somme des lignes, en centimes")
    void sommeDesLignes(WebDriver driver) {
        new ProduitsPage(driver).ouvrir().ajouter("Clavier").ajouter("Écran");
        PanierPage panier = new PanierPage(driver).ouvrir();
        int somme = panier.details().stream()
            .mapToInt(l -> Integer.parseInt(l.montant().replaceAll("[^0-9]", ""))).sum();
        assertEquals(Integer.parseInt(panier.total().replaceAll("[^0-9]", "")), somme);
    }

    @Test
    @DisplayName("TP 4 : annuler garde l'article")
    void annuler(WebDriver driver) {
        driver.get(Config.SITE + "/atelier");
        driver.findElement(By.id("supprimer")).click();
        new WebDriverWait(driver, Duration.ofSeconds(5))
            .until(ExpectedConditions.alertIsPresent()).dismiss();
        assertEquals("Article présent", driver.findElement(By.id("etat")).getText());
    }

    @Test
    @DisplayName("TP 4 : le voile disparaît, puis la commande part")
    void voile(WebDriver driver) {
        WebDriverWait attente = new WebDriverWait(driver, Duration.ofSeconds(5));
        driver.get(Config.SITE + "/atelier");
        driver.findElement(By.id("calculer")).click();
        attente.until(ExpectedConditions.invisibilityOfElementLocated(By.id("voile")));
        driver.findElement(By.id("commander")).click();
        assertEquals("Commande envoyée", driver.findElement(By.id("commande")).getText());
    }

    @RepeatedTest(3)
    @DisplayName("module 11 : la liste contient quatre produits")
    void listeComplete(WebDriver driver) {
        ProduitsPage produits = new ProduitsPage(driver).ouvrirSansAttendre();
        new WebDriverWait(driver, Duration.ofSeconds(5)).until(d -> produits.noms().size() == 4);
        assertEquals(List.of("Clavier", "Souris", "Écran", "Casque"), produits.noms());
    }
}
