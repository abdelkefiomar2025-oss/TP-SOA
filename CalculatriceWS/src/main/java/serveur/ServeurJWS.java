package serveur;

import service.Calculatrice;

import javax.xml.ws.Endpoint;

/**
 * Publie le service web SOAP CalculatriceWS.
 */
public class ServeurJWS {

    public static void main(String[] args) {
        String url = "http://localhost:8080/CalculatriceWS";

        Endpoint.publish(url, new Calculatrice());

        System.out.println("Service CalculatriceWS publie sur : " + url);
        System.out.println("WSDL : " + url + "?wsdl");
        System.out.println("XSD  : " + url + "?xsd=1");
    }
}
