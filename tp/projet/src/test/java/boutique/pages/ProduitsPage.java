package boutique.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ProduitsPage extends PageBase {

    private static final By RECHERCHE = By.id("q");
    private static final By CARTES = By.cssSelector("[data-testid='produit']");
    private static final By NOMS = By.cssSelector("[data-testid='produit'] h2");
    private static final By STATUT = By.cssSelector("[role='status']");

    public ProduitsPage(WebDriver driver) {
        super(driver);
    }

    /** Ouvre la page et attend la fin du chargement de la liste. */
    public ProduitsPage ouvrir() {
        ouvrirSansAttendre();
        attente.until(ExpectedConditions.numberOfElementsToBeMoreThan(CARTES, 0));
        return this;
    }

    public ProduitsPage ouvrirSansAttendre() {
        aller("/produits");
        return this;
    }

    public ProduitsPage chercher(String texte) {
        WebElement champ = visible(RECHERCHE);
        champ.clear();
        champ.sendKeys(texte);
        return this;
    }

    public List<String> noms() {
        return driver.findElements(NOMS).stream().map(WebElement::getText).toList();
    }

    public String texteListe() {
        return visible(By.id("liste")).getText();
    }

    public WebElement bouton(String produit) {
        return visible(By.cssSelector("button[aria-label='Ajouter " + produit + "']"));
    }

    public ProduitsPage ajouter(String produit) {
        bouton(produit).click();
        attente.until(ExpectedConditions.textToBe(STATUT, produit + " ajouté au panier."));
        return this;
    }

    public String statut() {
        return visible(STATUT).getText();
    }
}
