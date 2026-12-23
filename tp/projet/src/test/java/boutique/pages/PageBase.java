package boutique.pages;

import boutique.support.Config;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Ce que toutes les pages savent faire. */
public abstract class PageBase {

    private static final By COMPTEUR = By.cssSelector("[data-testid='compteur']");
    private static final By ALERTE = By.cssSelector("[role='alert']");

    protected final WebDriver driver;
    protected final WebDriverWait attente;

    protected PageBase(WebDriver driver) {
        this.driver = driver;
        this.attente = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    protected void aller(String chemin) {
        driver.get(Config.SITE + chemin);
    }

    protected WebElement visible(By localisateur) {
        return attente.until(ExpectedConditions.visibilityOfElementLocated(localisateur));
    }

    public int compteurPanier() {
        return Integer.parseInt(visible(COMPTEUR).getText());
    }

    public String messageErreur() {
        return visible(ALERTE).getText();
    }
}
