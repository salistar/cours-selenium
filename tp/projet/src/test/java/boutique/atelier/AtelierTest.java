package boutique.atelier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import boutique.support.AvecNavigateur;
import boutique.support.Config;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Les cas particuliers du module 6, sur la page /atelier. */
@Tag("atelier")
@ExtendWith(AvecNavigateur.class)
@DisplayName("Atelier")
class AtelierTest {

    private WebDriverWait attente;

    @BeforeEach
    void ouvrir(WebDriver driver) {
        attente = new WebDriverWait(driver, Duration.ofSeconds(5));
        driver.get(Config.SITE + "/atelier");
    }

    @Test
    @DisplayName("liste déroulante")
    void liste(WebDriver driver) {
        Select ville = new Select(driver.findElement(By.id("ville")));
        ville.selectByVisibleText("Meknès");
        assertEquals("Meknès", ville.getFirstSelectedOption().getText());
        List<String> choix = ville.getOptions().stream().map(WebElement::getText).toList();
        assertEquals(List.of("Rabat", "Fès", "Meknès"), choix);
    }

    @Test
    @DisplayName("boîte de dialogue acceptée")
    void alerte(WebDriver driver) {
        driver.findElement(By.id("supprimer")).click();
        Alert boite = attente.until(ExpectedConditions.alertIsPresent());
        assertEquals("Supprimer cet article ?", boite.getText());
        boite.accept();
        assertEquals("Article supprimé", driver.findElement(By.id("etat")).getText());
    }

    @Test
    @DisplayName("champ dans un cadre")
    void cadre(WebDriver driver) {
        attente.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("paiement")));
        driver.findElement(By.id("carte")).sendKeys("4242");
        assertEquals("4 chiffres", driver.findElement(By.id("fin")).getText());
        driver.switchTo().defaultContent();
        assertEquals("Atelier", driver.findElement(By.tagName("h1")).getText());
    }

    @Test
    @DisplayName("nouvel onglet")
    void onglet(WebDriver driver) {
        String origine = driver.getWindowHandle();
        driver.findElement(By.linkText("Conditions de vente")).click();
        attente.until(ExpectedConditions.numberOfWindowsToBe(2));
        for (String id : driver.getWindowHandles()) {
            if (!id.equals(origine)) driver.switchTo().window(id);
        }
        attente.until(ExpectedConditions.titleContains("Conditions"));
        driver.close();
        driver.switchTo().window(origine);
        assertEquals("Atelier | Boutique TP", driver.getTitle());
    }

    @Test
    @DisplayName("Shadow DOM")
    void shadow(WebDriver driver) {
        SearchContext racine = driver.findElement(By.cssSelector("app-recherche")).getShadowRoot();
        racine.findElement(By.cssSelector("input")).sendKeys("clavier");
        assertEquals("Recherche : clavier",
            racine.findElement(By.cssSelector(".echo")).getText());
    }

    @Test
    @DisplayName("envoi d'un fichier")
    void envoi(WebDriver driver) {
        Path piece = Path.of("src/test/resources/connexions-refusees.csv").toAbsolutePath();
        driver.findElement(By.id("piece")).sendKeys(piece.toString());
        assertEquals("connexions-refusees.csv", driver.findElement(By.id("nom-piece")).getText());
    }

    @Test
    @DisplayName("menu au survol")
    void survol(WebDriver driver) {
        WebElement menu = driver.findElement(By.id("menu"));
        new Actions(driver).moveToElement(menu).perform();
        attente.until(ExpectedConditions.elementToBeClickable(By.id("commandes"))).click();
        assertTrue(driver.getCurrentUrl().endsWith("#commandes"));
    }

    @Test
    @DisplayName("voile de chargement")
    void voile(WebDriver driver) throws IOException {
        driver.findElement(By.id("calculer")).click();
        photo(driver, "atelier-voile");
        attente.until(ExpectedConditions.invisibilityOfElementLocated(By.id("voile")));
        driver.findElement(By.id("commander")).click();
        assertEquals("Commande envoyée", driver.findElement(By.id("commande")).getText());
        photo(driver, "atelier");
    }

    @Test
    @DisplayName("bouton de la ligne Clavier, en XPath")
    void ligneDuTableau(WebDriver driver) {
        WebElement ligne = driver.findElement(By.xpath("//tr[td[normalize-space()='Clavier']]"));
        assertEquals("49,90 €", ligne.findElement(By.xpath("./td[2]")).getText());
        assertTrue(ligne.findElement(By.xpath(".//button[normalize-space()='Modifier']")).isEnabled());
        assertEquals("Casque", driver.findElement(
            By.xpath("//tr[td[3][normalize-space()='0']]/td[1]")).getText());
    }

    private static void photo(WebDriver driver, String nom) throws IOException {
        Path dossier = Files.createDirectories(Path.of("target", "captures"));
        Files.write(dossier.resolve(nom + ".png"),
            ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
    }
}
