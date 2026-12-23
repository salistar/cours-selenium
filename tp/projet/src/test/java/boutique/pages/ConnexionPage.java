package boutique.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ConnexionPage extends PageBase {

    private static final By EMAIL = By.id("email");
    private static final By MOT_DE_PASSE = By.id("mdp");
    private static final By BOUTON = By.cssSelector("form button");

    public ConnexionPage(WebDriver driver) {
        super(driver);
    }

    public ConnexionPage ouvrir() {
        aller("/");
        return this;
    }

    /** Remplit et envoie. La page d'arrivée dépend des données : on reste neutre ici. */
    public ConnexionPage envoyer(String email, String motDePasse) {
        visible(EMAIL).sendKeys(email);
        driver.findElement(MOT_DE_PASSE).sendKeys(motDePasse);
        driver.findElement(BOUTON).click();
        return this;
    }

    public ProduitsPage connecter(String email, String motDePasse) {
        envoyer(email, motDePasse);
        attente.until(ExpectedConditions.urlContains("/produits"));
        return new ProduitsPage(driver);
    }

    /** Vrai si le navigateur juge le champ e-mail valide (contrôle HTML5). */
    public boolean emailValide() {
        return champValide("email");
    }

    public boolean motDePasseValide() {
        return champValide("mdp");
    }

    private boolean champValide(String id) {
        return (Boolean) ((org.openqa.selenium.JavascriptExecutor) driver)
            .executeScript("return document.getElementById(arguments[0]).checkValidity()", id);
    }

    public boolean aucuneErreurAffichee() {
        return driver.findElements(By.cssSelector("[role='alert']")).isEmpty();
    }
}
