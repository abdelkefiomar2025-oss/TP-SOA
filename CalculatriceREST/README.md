# TP3 – Service REST Calculatrice avec Jakarta EE (JAX-RS)

API REST proposant 4 opérations : **addition**, **soustraction**, **multiplication**, **division**.
Implémentation JAX-RS : **Jersey**, déployée dans **Tomcat** sous forme de fichier `.war`.

## Environnement technique

| Outil | Version |
|---|---|
| JDK | 11 ou plus |
| Maven | packaging `war` |
| Jakarta RESTful Web Services (JAX-RS) | 3.1 |
| Jersey | 3.1.5 |
| Tomcat | 10.1 (Jakarta EE, packages `jakarta.*`) |
| Postman | tests des endpoints |

> Tomcat 9 ne fonctionne pas avec ce projet : il utilise encore les packages `javax.*`.

## Structure du projet

```
CalculatriceREST/
├── pom.xml
└── src/main/
    ├── java/calculatrice/
    │   ├── RestApplication.java   ← configuration JAX-RS (@ApplicationPath("/api"))
    │   ├── Calculatrice.java      ← classe métier (les calculs)
    │   ├── Operation.java         ← modèle JSON renvoyé au client
    │   └── CalculRest.java        ← ressource REST (@Path, @GET, @QueryParam, @Produces)
    └── webapp/
        └── index.html             ← page d'accueil avec des liens de test
```

## Architecture REST

![Architecture REST](captures/architecture.png)

```
 ┌─────────────┐  HTTP GET  ┌─────────────┐        ┌─────────────┐        ┌──────────────┐
 │   Client    │ ─────────► │   Tomcat    │ ─────► │   Jersey    │ ─────► │  CalculRest  │
 │  Postman /  │            │  serveur +  │        │  servlet    │        │  ressource   │
 │ navigateur  │ ◄───────── │  .war       │ ◄───── │  JAX-RS     │ ◄───── │      │       │
 └─────────────┘    JSON    └─────────────┘        └─────────────┘        │      ▼       │
                                                                          │ Calculatrice │
                                                                          └──────────────┘
```

1. Le **client** envoie `GET /CalculatriceREST/api/calcul/addition?a=5&b=3`.
2. **Tomcat** reçoit la requête et la transmet à l'application `CalculatriceREST`.
3. **Jersey** (servlet JAX-RS, activé par `@ApplicationPath("/api")`) cherche la méthode correspondant au chemin `/calcul/addition` et au verbe `GET`, puis convertit les paramètres `a` et `b` en `Double`.
4. La **ressource** `CalculRest` appelle la classe métier `Calculatrice` et renvoie un objet `Operation`.
5. Jersey convertit l'objet `Operation` en **JSON** (`@Produces(MediaType.APPLICATION_JSON)`) et la réponse repart vers le client.

## Fonctionnement de l'API

URL de base : `http://localhost:8080/CalculatriceREST/api/calcul`

| Méthode HTTP | Endpoint | Exemple | Réponse |
|---|---|---|---|
| GET | `/addition?a=&b=` | `/addition?a=5&b=3` | `{"a":5.0,"b":3.0,"operation":"addition","resultat":8.0}` |
| GET | `/soustraction?a=&b=` | `/soustraction?a=5&b=3` | `{"a":5.0,"b":3.0,"operation":"soustraction","resultat":2.0}` |
| GET | `/multiplication?a=&b=` | `/multiplication?a=5&b=3` | `{"a":5.0,"b":3.0,"operation":"multiplication","resultat":15.0}` |
| GET | `/division?a=&b=` | `/division?a=6&b=3` | `{"a":6.0,"b":3.0,"operation":"division","resultat":2.0}` |

Cas d'erreur (code **400 Bad Request**) :
- division par zéro : `/division?a=1&b=0` → `{"erreur":"Division par zero impossible"}`
- paramètre manquant : `/addition?a=5` → `{"erreur":"Les parametres a et b sont obligatoires"}`

### Annotations utilisées

| Annotation | Rôle |
|---|---|
| `@ApplicationPath("/api")` | préfixe de toutes les ressources REST |
| `@Path("/calcul")`, `@Path("/addition")` | chemin de la ressource et de chaque opération |
| `@GET` | la méthode répond aux requêtes HTTP GET |
| `@QueryParam("a")` | lit le paramètre `a` dans l'URL (`?a=5`) |
| `@Produces(MediaType.APPLICATION_JSON)` | la réponse est en JSON |

## Générer le .war et déployer sur Tomcat

1. Dans IntelliJ, panneau **Maven → CalculatriceREST → Lifecycle → package** (ou `mvn clean package`).
   Le fichier est créé dans `target/CalculatriceREST.war`.
2. Copier `CalculatriceREST.war` dans le dossier `webapps` de Tomcat 10.1.
3. Démarrer Tomcat : `bin\startup.bat` (Windows).
4. Ouvrir <http://localhost:8080/CalculatriceREST/> puis tester les liens.

## Tests Postman

Pour chaque opération : nouvelle requête **GET**, URL par exemple
`http://localhost:8080/CalculatriceREST/api/calcul/addition?a=5&b=3`, puis **Send**.
Les paramètres `a` et `b` apparaissent dans l'onglet **Params**.

## Captures d'écran

### Déploiement sur Tomcat
![Tomcat](captures/tomcat.png)

### Addition
![Addition](captures/addition.png)

### Soustraction
![Soustraction](captures/soustraction.png)

### Multiplication
![Multiplication](captures/multiplication.png)

### Division
![Division](captures/division.png)

### Division par zéro (erreur 400)
![Division par zéro](captures/division-zero.png)
