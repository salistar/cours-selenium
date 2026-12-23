package boutique.support;

import java.util.List;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

/** Le seul endroit du projet où un navigateur est créé. */
public final class Navigateurs {

    private Navigateurs() { }

    public static WebDriver ouvrir() {
        List<String> arguments = Config.VISIBLE
            ? List.of("--window-size=1280,900", "--lang=fr")
            : List.of("--window-size=1280,900", "--lang=fr", "--headless=new");
        return switch (Config.NAVIGATEUR) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                options.addArguments(arguments);
                options.enableBiDi();
                options.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.IGNORE);
                yield new ChromeDriver(options);
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                options.addArguments(arguments);
                options.enableBiDi();
                options.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.IGNORE);
                yield new EdgeDriver(options);
            }
            default -> throw new IllegalArgumentException("Navigateur inconnu : " + Config.NAVIGATEUR);
        };
    }
}
