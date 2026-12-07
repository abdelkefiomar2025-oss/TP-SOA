package calculatrice;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

@Path("/calcul")
public class CalculRest {

    private Calculatrice calculatrice = new Calculatrice();

    @GET
    @Path("/add")
    @Produces(MediaType.APPLICATION_JSON)
    public Operation addition(
            @QueryParam("a") double a,
            @QueryParam("b") double b) {

        double resultat = calculatrice.addition(a, b);
        return new Operation("addition", a, b, resultat);
    }

    @GET
    @Path("/subtract")
    @Produces(MediaType.APPLICATION_JSON)
    public Operation soustraction(
            @QueryParam("a") double a,
            @QueryParam("b") double b) {

        double resultat = calculatrice.soustraction(a, b);
        return new Operation("soustraction", a, b, resultat);
    }

    @GET
    @Path("/multiply")
    @Produces(MediaType.APPLICATION_JSON)
    public Operation multiplication(
            @QueryParam("a") double a,
            @QueryParam("b") double b) {

        double resultat = calculatrice.multiplication(a, b);
        return new Operation("multiplication", a, b, resultat);
    }

    @GET
    @Path("/divide")
    @Produces(MediaType.APPLICATION_JSON)
    public Operation division(
            @QueryParam("a") double a,
            @QueryParam("b") double b) {

        double resultat = calculatrice.division(a, b);
        return new Operation("division", a, b, resultat);
    }
}
