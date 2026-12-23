package boutique.support;

/** Les réglages, lus dans les variables d'environnement, avec une valeur par défaut. */
public final class Config {

    public static final String SITE = lire("URL_SITE", "http://localhost:4300");
    public static final String NAVIGATEUR = lire("NAVIGATEUR", "chrome");
    public static final boolean VISIBLE = lire("VISIBLE", "non").equals("oui");

    private Config() { }

    private static String lire(String nom, String defaut) {
        String valeur = System.getenv(nom);
        return valeur == null || valeur.isBlank() ? defaut : valeur;
    }
}
