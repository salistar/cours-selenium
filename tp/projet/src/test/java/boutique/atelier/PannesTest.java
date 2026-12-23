package boutique.atelier;

import static org.junit.jupiter.api.Assertions.assertThrows;

import boutique.support.AvecNavigateur;
import boutique.support.Config;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.InvalidSelectorException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.UnhandledAlertException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Provoque exprès les exceptions les plus courantes et affiche la première ligne du message. */
@Tag("atelier")
@ExtendWith(AvecNavigateur.class)
@DisplayName("Pannes provoquées")
class PannesTest {

    @BeforeEach
    void ouvrir(WebDriver driver) {
        driver.get(Config.SITE + "/atelier");
    }

    @Test
    @DisplayName("élément cherché hors de son cadre")
    void mauvaisCadre(WebDriver driver) {
        attendue(NoSuchElementException.class, () -> driver.findElement(By.id("carte")));
    }

    @Test
    @DisplayName("référence périmée après un tri")
    void perimee(WebDriver driver) {
        WebElement ligne = driver.findElement(By.xpath("//tr[td='Clavier']"));
        driver.findElement(By.id("trier")).click();
        attendue(StaleElementReferenceException.class, ligne::getText);
    }

    @Test
    @DisplayName("clic intercepté par un voile")
    void intercepte(WebDriver driver) {
        driver.findElement(By.id("calculer")).click();
        attendue(ElementClickInterceptedException.class,
            () -> driver.findElement(By.id("commander")).click());
    }

    @Test
    @DisplayName("élément présent mais caché")
    void cache(WebDriver driver) {
        attendue(ElementNotInteractableException.class,
            () -> driver.findElement(By.id("commandes")).click());
    }

    @Test
    @DisplayName("alerte oubliée")
    void alerteOubliee(WebDriver driver) {
        driver.findElement(By.id("supprimer")).click();
        attendue(UnhandledAlertException.class, driver::getTitle);
    }

    @Test
    @DisplayName("XPath donné comme CSS")
    void selecteurFaux(WebDriver driver) {
        attendue(InvalidSelectorException.class,
            () -> driver.findElement(By.cssSelector("//button")));
    }

    @Test
    @DisplayName("onglet fermé sans retour")
    void ongletFerme(WebDriver driver) {
        String origine = driver.getWindowHandle();
        driver.switchTo().newWindow(org.openqa.selenium.WindowType.TAB);
        driver.close();
        attendue(NoSuchWindowException.class, driver::getTitle);
        driver.switchTo().window(origine);
    }

    @Test
    @DisplayName("commande après quit")
    void apresQuit() {
        WebDriver driver = boutique.support.Navigateurs.ouvrir();
        driver.quit();
        attendue(NoSuchSessionException.class, driver::getTitle);
    }

    private static void attendue(Class<? extends Throwable> type, Executable geste) {
        Throwable erreur = assertThrows(type, geste);
        System.out.println(type.getSimpleName() + "\n   " + erreur.getMessage().lines().findFirst().orElse(""));
    }
}
