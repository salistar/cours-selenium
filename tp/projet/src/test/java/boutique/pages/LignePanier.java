package boutique.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** Un composant : une seule ligne du panier. Toutes ses recherches partent de sa racine. */
public class LignePanier {

    private final WebElement racine;

    LignePanier(WebElement racine) {
        this.racine = racine;
    }

    public String nom() {
        return racine.findElement(By.tagName("h2")).getText();
    }

    public String montant() {
        return racine.findElement(By.tagName("span")).getText();
    }
}
