package monpackage;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class ConnexionBD {
	

    private static final String URL = "jdbc:mysql://localhost:3306/gestion_contacts?useSSL=false&serverTimezone=UTC";
    private static final String LOGIN = "root";
    private static final String MOT_DE_PASSE = ""; // vide par defaut sous WampServer

    private static Connection connexion = null;

    private ConnexionBD() {
        // Constructeur prive : on empeche l'instanciation directe (pattern Singleton)
    }

    /**
     * Retourne la connexion unique. La cree si elle n'existe pas encore
     * ou si elle a ete fermee.
     */
    public static Connection getConnexion() throws SQLException {
        if (connexion == null || connexion.isClosed()) {
            connexion = DriverManager.getConnection(URL, LOGIN, MOT_DE_PASSE);
        }
        return connexion;
    }

}
