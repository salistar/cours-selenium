package boutique.support;

import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/** Donne un navigateur neuf à chaque test qui demande un WebDriver, puis le ferme. */
public class AvecNavigateur implements ParameterResolver, AfterEachCallback {

    private static final Namespace ESPACE = Namespace.create(AvecNavigateur.class);

    @Override
    public boolean supportsParameter(ParameterContext parametre, ExtensionContext contexte) {
        return parametre.getParameter().getType() == WebDriver.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parametre, ExtensionContext contexte) {
        // Le navigateur est créé à la première demande, puis réutilisé pendant le même test.
        return contexte.getStore(ESPACE)
            .getOrComputeIfAbsent("driver", cle -> Navigateurs.ouvrir(), WebDriver.class);
    }

    @Override
    public void afterEach(ExtensionContext contexte) throws Exception {
        WebDriver driver = contexte.getStore(ESPACE).remove("driver", WebDriver.class);
        if (driver == null) return;
        try {
            if (contexte.getExecutionException().isPresent()) garderLesPreuves(driver, contexte);
        } finally {
            driver.quit();
        }
    }

    private void garderLesPreuves(WebDriver driver, ExtensionContext contexte) throws Exception {
        Path dossier = Files.createDirectories(Path.of("target", "preuves"));
        String nom = contexte.getRequiredTestClass().getSimpleName()
            + "-" + contexte.getRequiredTestMethod().getName();
        byte[] image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        Files.write(dossier.resolve(nom + ".png"), image);
        Files.writeString(dossier.resolve(nom + ".html"), driver.getPageSource());
        Allure.addAttachment("Capture au moment de l'échec", "image/png",
            new ByteArrayInputStream(image), "png");
        Allure.addAttachment("Adresse", driver.getCurrentUrl());
        System.out.println("Preuves enregistrées : target/preuves/" + nom + ".png et .html");
    }
}
