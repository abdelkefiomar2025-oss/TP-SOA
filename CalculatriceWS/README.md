# TP2 – Mise en œuvre de Jakarta XML Web Services : CalculatriceWS

Service web SOAP exposant 4 opérations : **somme**, **soustraction**, **multiplication**, **division**.

## Structure

```
CalculatriceWS/
├── pom.xml
└── src/main/java/
    ├── service/
    │   ├── ICalculatrice.java   ← contrat (@WebService, @WebMethod, @WebParam)
    │   └── Calculatrice.java    ← classe métier (implémente ICalculatrice)
    └── serveur/
        └── ServeurJWS.java      ← publication avec Endpoint.publish
```

## Dépendances (pom.xml)

| Dépendance | Rôle |
|---|---|
| `jakarta.xml.ws-api` 2.3.3 | API JAX-WS (interface `Endpoint`) |
| `jaxws-rt` 2.3.1 | implémentation qui exécute le service |
| `jakarta.jws-api` 2.1.0 | annotations `@WebService`, `@WebMethod`, `@WebParam` |

## Annotations

- **Interface `ICalculatrice`** : `@WebService(name = "CalculatricePortType", targetNamespace = "http://service/")` ; chaque méthode porte `@WebMethod(operationName = ...)` et chaque paramètre `@WebParam(name = "a")` / `@WebParam(name = "b")`, ce qui donne des balises `<a>` et `<b>` lisibles dans les messages SOAP (au lieu de `arg0`, `arg1`).
- **Classe `Calculatrice`** : `@WebService(endpointInterface = "service.ICalculatrice", serviceName = "CalculatriceWS", portName = "CalculatricePort", ...)`. `endpointInterface` indique que le contrat (WSDL) est généré à partir de l'interface.

## Lancer le service

Exécuter `serveur.ServeurJWS` (clic droit → Run). La console affiche :

```
Service CalculatriceWS publie sur : http://localhost:8080/CalculatriceWS
```

- WSDL : <http://localhost:8080/CalculatriceWS?wsdl>
- XSD généré : <http://localhost:8080/CalculatriceWS?xsd=1>

## Correspondance classe métier ↔ WSDL

| Java | WSDL / XSD |
|---|---|
| interface `ICalculatrice` | `<portType name="CalculatricePortType">` |
| méthode `somme(a, b)` | `<operation name="somme">` + messages `somme` / `sommeResponse` |
| paramètres `a`, `b` (double) | éléments `<a type="xs:double">`, `<b type="xs:double">` dans le XSD |
| valeur de retour | élément `<return type="xs:double">` dans `sommeResponse` |
| `serviceName`, `portName` | `<service name="CalculatriceWS">`, `<port name="CalculatricePort">` |

## Test avec SoapUI

1. **File → New SOAP Project**, Initial WSDL : `http://localhost:8080/CalculatriceWS?wsdl`.
2. Ouvrir `somme → Request 1`, remplir les valeurs puis cliquer sur ▶.

Requête :

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ser="http://service/">
   <soapenv:Header/>
   <soapenv:Body>
      <ser:somme>
         <a>5</a>
         <b>3</b>
      </ser:somme>
   </soapenv:Body>
</soapenv:Envelope>
```

Réponse attendue :

```xml
<S:Envelope xmlns:S="http://schemas.xmlsoap.org/soap/envelope/">
   <S:Body>
      <ns2:sommeResponse xmlns:ns2="http://service/">
         <return>8.0</return>
      </ns2:sommeResponse>
   </S:Body>
</S:Envelope>
```

| Opération | a | b | Résultat |
|---|---|---|---|
| somme | 5 | 3 | 8.0 |
| soustraction | 5 | 3 | 2.0 |
| multiplication | 5 | 3 | 15.0 |
| division | 6 | 3 | 2.0 |
| division | 1 | 0 | SOAP Fault « Division par zero impossible » |

## Captures d'écran

### Publication du service
![Console](captures/console.png)

### WSDL
![WSDL](captures/wsdl.png)

### XSD généré
![XSD](captures/xsd.png)

### Tests SoapUI

**Somme (5 + 6)**
![Somme](captures/somme.png)

**Soustraction (7 - 3)**
![Soustraction](captures/soustraction.png)

**Multiplication (3 × 8)**
![Multiplication](captures/multiplication.png)

**Division (24 / 5)**
![Division](captures/division.png)

**Division par zéro (SOAP Fault)**
![Division par zéro](captures/division-zero.png)