package boutique.atelier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import boutique.pages.ProduitsPage;
import boutique.support.AvecNavigateur;
import boutique.support.Config;
import java.time.Duration;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Mesure les attentes du module 5 : seule, mélangée avec l'implicite, avec un message. */
@Tag("atelier")
@ExtendWith(AvecNavigateur.class)
@DisplayName("Attentes mesurées")
class AttentesTest {

    private static final By ABSENT = By.id("n-existe-pas");

    @BeforeEach
    void ouvrir(WebDriver driver) {
        driver.get(Config.SITE + "/atelier");
    }

    @Test
    @DisplayName("explicite 5 s seule")
    void expliciteSeule(WebDriver driver) {
        mesurer("explicite 5 s seule, élément absent", () -> echec(driver));
    }

    @Test
    @DisplayName("implicite 4 s et explicite 5 s")
    void melange(WebDriver driver) {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(4));
        mesurer("implicite 4 s + explicite 5 s, élément absent", () -> echec(driver));
        mesurer("implicite 4 s, attendre une disparition déjà faite", () ->
            new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.invisibilityOfElementLocated(ABSENT)));
    }

    @Test
    @DisplayName("attente avec un message clair")
    void message(WebDriver driver) {
        Wait<WebDriver> attente = new FluentWait<>(driver)
            .withTimeout(Duration.ofSeconds(2))
            .pollingEvery(Duration.ofMillis(200))
            .ignoring(NoSuchElementException.class)
            .withMessage("Le rapport PDF n'a pas été généré");
        TimeoutException erreur = assertThrows(TimeoutException.class,
            () -> attente.until(d -> d.findElement(ABSENT)));
        System.out.println(erreur.getMessage().lines().limit(2).toList());
    }

    @Test
    @DisplayName("condition écrite à la main")
    void condition(WebDriver driver) {
        ProduitsPage produits = new ProduitsPage(driver).ouvrirSansAttendre();
        WebElement souris = new WebDriverWait(driver, Duration.ofSeconds(5)).until(d ->
            d.findElements(By.cssSelector("[data-testid='produit']")).stream()
                .filter(e -> e.getText().contains("Souris"))
                .findFirst().orElse(null));
        assertTrue(souris.getText().contains("19,90 €"));
        assertEquals(4, produits.noms().size());
    }

    private static void echec(WebDriver driver) {
        assertThrows(TimeoutException.class, () ->
            new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(ABSENT)));
    }

    private static void mesurer(String nom, Runnable action) {
        long debut = System.nanoTime();
        action.run();
        double s = (System.nanoTime() - debut) / 1e9;
        System.out.printf(Locale.FRANCE, "%-52s %4.1f s%n", nom, s);
    }
}
