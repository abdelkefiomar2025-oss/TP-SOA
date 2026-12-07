package calculatrice;

public class Operation {

    private String operation;
    private double a;
    private double b;
    private double resultat;

    public Operation() {
    }

    public Operation(String operation, double a,
                     double b, double resultat) {
        this.operation = operation;
        this.a = a;
        this.b = b;
        this.resultat = resultat;
    }

    public String getOperation() {
        return operation;
    }

    public double getA() {
        return a;
    }

    public double getB() {
        return b;
    }

    public double getResultat() {
        return resultat;
    }
}
