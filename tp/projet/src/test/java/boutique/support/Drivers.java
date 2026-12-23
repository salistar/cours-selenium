package boutique.support;

import org.openqa.selenium.WebDriver;

/** Un navigateur par fil d'exécution, pour les projets qui ne peuvent pas le passer en paramètre. */
public final class Drivers {

    private static final ThreadLocal<WebDriver> CASIER = new ThreadLocal<>();

    private Drivers() { }

    public static WebDriver get() {
        if (CASIER.get() == null) CASIER.set(Navigateurs.ouvrir());
        return CASIER.get();
    }

    public static void fermer() {
        WebDriver driver = CASIER.get();
        CASIER.remove();               // indispensable : les fils sont réutilisés
        if (driver != null) driver.quit();
    }
}
