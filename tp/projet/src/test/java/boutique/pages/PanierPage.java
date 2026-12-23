package boutique.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class PanierPage extends PageBase {

    private static final By ARTICLES = By.cssSelector("[data-testid='ligne']");
    private static final By LIGNES = By.cssSelector("[data-testid='ligne'] h2");
    private static final By TOTAL = By.cssSelector("[data-testid='total']");
    private static final By VIDER = By.id("vider");
    private static final By CONTENU = By.id("contenu");

    public PanierPage(WebDriver driver) {
        super(driver);
    }

    public PanierPage ouvrir() {
        aller("/panier");
        visible(CONTENU);
        return this;
    }

    public List<String> lignes() {
        return driver.findElements(LIGNES).stream().map(WebElement::getText).toList();
    }

    /** Une liste de composants : à redemander si le panier se redessine. */
    public List<LignePanier> details() {
        return driver.findElements(ARTICLES).stream().map(LignePanier::new).toList();
    }

    public String total() {
        return visible(TOTAL).getText();
    }

    public PanierPage vider() {
        visible(VIDER).click();
        return this;
    }

    public String contenu() {
        return visible(CONTENU).getText();
    }
}
