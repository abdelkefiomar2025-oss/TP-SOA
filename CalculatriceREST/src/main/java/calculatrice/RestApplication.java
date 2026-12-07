package calculatrice;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Configuration JAX-RS : toutes les ressources REST sont accessibles sous /api.
 * Jersey detecte automatiquement les classes annotees @Path du projet.
 */
@ApplicationPath("/api")
public class RestApplication extends Application {
}
