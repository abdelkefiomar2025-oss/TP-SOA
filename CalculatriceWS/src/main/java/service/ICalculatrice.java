package service;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;

/**
 * Contrat du service web : chaque methode devient une operation du WSDL.
 */
@WebService(name = "CalculatricePortType", targetNamespace = "http://service/")
public interface ICalculatrice {

    @WebMethod(operationName = "somme")
    double somme(@WebParam(name = "a") double a,
                 @WebParam(name = "b") double b);

    @WebMethod(operationName = "soustraction")
    double soustraction(@WebParam(name = "a") double a,
                        @WebParam(name = "b") double b);

    @WebMethod(operationName = "multiplication")
    double multiplication(@WebParam(name = "a") double a,
                          @WebParam(name = "b") double b);

    @WebMethod(operationName = "division")
    double division(@WebParam(name = "a") double a,
                    @WebParam(name = "b") double b);
}
