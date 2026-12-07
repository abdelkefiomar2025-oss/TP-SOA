# TP1 – Modélisation XML et interrogation XPath avec Maven en Java

**Matière :** Architecture SOA et services web — **Filière :** LSI3 — Faculté des Sciences de Sfax
**Domaine choisi :** gestion d'un cinéma

---

## 1. Structure du projet

```
tp1-cinema-xml-xpath/
├── pom.xml
├── README.md                         ← ce document (modélisation + requêtes)
└── src/main/
    ├── java/tn/fss/lsi3/cinema/
    │   └── Main.java                 ← validation XSD + interrogation XPath
    └── resources/
        ├── cinema.xml                ← données du cinéma
        ├── cinema.xsd                ← schéma de validation
        └── cinema-invalide.xml       ← document volontairement faux (test du rejet)
```

## 2. Modélisation du domaine

### Entités retenues

| Entité | Rôle | Identifiant |
|---|---|---|
| `salle` | salle de projection (capacité, type Standard / 3D / IMAX) | `S1`, `S2`… |
| `film` | film proposé (titre, réalisateur, année, durée, langue, note, acteurs) | `F1`, `F2`… |
| `seance` | projection d'un film dans une salle à une date/heure, avec un prix et des places restantes | `SE1`… |
| `client` | spectateur (nom, prénom, email, abonnement, actif ou non) | `C1`… |
| `reservation` | réservation de N places par un client pour une séance | `R1`… |

### Arborescence XML

```
cinema (@nom, @ville)
├── salles
│   └── salle (@id, @capacite, @type)            *
├── films
│   └── film (@id, @genre, @enAffiche)           *
│       ├── titre, realisateur, annee, duree, langue, note
│       └── acteurs
│           └── acteur                           *
├── seances
│   └── seance (@id, @filmRef, @salleRef)        *
│       └── date, heure, prix, placesDisponibles
├── clients
│   └── client (@id, @actif)                     *
│       └── nom, prenom, email, abonnement
└── reservations
    └── reservation (@id, @clientRef, @seanceRef, @nbPlaces)   *
```

### Choix de modélisation

- **Éléments conteneurs** (`films`, `seances`, …) : chaque collection est regroupée, ce qui rend le document lisible et les chemins XPath simples (`/cinema/films/film`).
- **Attributs pour les métadonnées, éléments pour le contenu** : l'identifiant, le genre, l'état (`enAffiche`, `actif`) sont des attributs ; les données descriptives (titre, réalisateur…) sont des éléments.
- **Références entre entités par `ID` / `IDREF`** : une séance pointe vers un film (`filmRef`) et une salle (`salleRef`), une réservation vers un client et une séance. On évite ainsi de dupliquer les données (un film projeté 2 fois n'est décrit qu'une fois), comme des clés étrangères en base de données. Le validateur vérifie que chaque référence existe.
- **`acteurs` en liste** : un film a un ou plusieurs acteurs (`maxOccurs="unbounded"`).

### Contraintes exprimées dans le XSD

| Donnée | Type XSD | Contrainte |
|---|---|---|
| `genre` | `GenreType` | énumération (Action, Animation, Comédie, Drame, Horreur, Science-fiction, Thriller) |
| `type` de salle | `TypeSalle` | énumération Standard / 3D / IMAX |
| `abonnement` | `AbonnementType` | énumération Aucun / Etudiant / Premium |
| `note` | `NoteType` | décimal entre 0 et 10, 1 chiffre après la virgule |
| `prix` | `PrixType` | décimal > 0, 3 décimales (millimes) |
| `email` | `EmailType` | motif `xxx@yyy.zz` |
| `annee` | `xs:gYear` | année valide |
| `date` / `heure` | `xs:date` / `xs:time` | format ISO (`2026-12-10`, `18:00:00`) |
| `duree`, `capacite`, `nbPlaces` | `xs:positiveInteger` | entier > 0 |
| `placesDisponibles` | `xs:nonNegativeInteger` | entier ≥ 0 |
| `enAffiche`, `actif` | `xs:boolean` | true / false |
| `id` / `…Ref` | `xs:ID` / `xs:IDREF` | unicité et intégrité référentielle |

## 3. Dépendances Maven (`pom.xml`)

- **xercesImpl 2.12.2** : implémentation JAXP (parsing DOM + validation XSD). L'API `javax.xml` (SchemaFactory, Validator, XPathFactory) est déjà incluse dans le JDK.
- **junit 4.13.2** (scope test).
- **exec-maven-plugin** : pour lancer la classe principale avec `mvn compile exec:java`.

## 4. Fonctionnalité 1 – Validation XML/XSD

Méthode `validerXML(xml, xsd)` dans `Main.java` :

```java
SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
Schema schema = factory.newSchema(xsdUrl);
Validator validator = schema.newValidator();
validator.validate(new StreamSource(xml));   // lève SAXParseException si invalide
```

Le programme valide `cinema.xml` (attendu : valide), puis `cinema-invalide.xml` qui contient un genre `Western` hors énumération et une note de 12 (attendu : rejet avec numéro de ligne et message d'erreur).

## 5. Fonctionnalité 2 – Interrogation XPath

Le document est chargé en DOM (`DocumentBuilderFactory`), puis chaque requête est compilée avec `XPathFactory` / `XPathExpression` et évaluée en `NODESET` (liste de nœuds) ou en `STRING` (valeur unique).

| # | Besoin | Expression XPath | Résultat |
|---|---|---|---|
| 1 | Tous les titres de films | `/cinema/films/film/titre` | Inception, Les Silences du palais, Interstellar, Le Roi Lion, Intouchables |
| 2 | Films à l'affiche | `//film[@enAffiche='true']/titre` | 4 films (tous sauf Le Roi Lion) |
| 3 | Films de science-fiction | `//film[@genre='Science-fiction']/titre` | Inception, Interstellar |
| 4 | Films de Christopher Nolan | `//film[realisateur='Christopher Nolan']/titre` | Inception, Interstellar |
| 5 | Films notés ≥ 8.5 | `//film[note >= 8.5]/titre` | Inception, Interstellar, Le Roi Lion, Intouchables |
| 6 | Films de plus de 2 h | `//film[duree > 120]/titre` | Inception, Les Silences du palais, Interstellar |
| 7 | Clients actifs | `//client[@actif='true']` | Ben Ali Sami, Gharbi Youssef |
| 8 | Séances complètes | `//seance[placesDisponibles = 0]/@id` | SE2 |
| 9 | Salles de plus de 150 places | `//salle[@capacite > 150]/@id` | S1, S3 |
| 10 | Nombre de films | `count(//film)` | 5 |
| 11 | Prix moyen d'une séance | `sum(//seance/prix) div count(//seance)` | 12 DT |
| 12 | Film de la séance SE3 (jointure) | `//film[@id = //seance[@id='SE3']/@filmRef]/titre` | Interstellar |
| 13 | Film le plus long | `//film[not(duree < //film/duree)]/titre` | Interstellar |
| 14 | Places réservées par C1 | `sum(//reservation[@clientRef='C1']/@nbPlaces)` | 5 |
| 15 | Emails des clients ayant réservé Inception | `//client[@id = //reservation[@seanceRef = //seance[@filmRef = //film[titre='Inception']/@id]/@id]/@clientRef]/email` | sami.benali@mail.tn, youssef.gharbi@mail.tn |
| 16 | Acteurs d'Intouchables | `//film[titre='Intouchables']/acteurs/acteur` | François Cluzet, Omar Sy |

Remarques :
- Les requêtes 12 et 15 montrent l'intérêt des `IDREF` : XPath permet de « joindre » les entités en comparant `@id` et `@…Ref`.
- La requête 13 trouve le maximum en XPath 1.0 : on garde le film pour lequel aucune autre durée n'est plus grande.
- JAXP implémente **XPath 1.0** : une expression comme `//client/concat(nom,' ',prenom)` (XPath 2.0) n'est pas acceptée ; on sélectionne les clients puis on évalue `concat(...)` sur chaque nœud.

## 6. Exécution

Dans IntelliJ IDEA : ouvrir le dossier comme projet Maven, puis lancer `Main` (clic droit → *Run 'Main.main()'*).

En ligne de commande :

```bash
mvn compile exec:java
```

> Si les accents s'affichent mal dans la console, régler l'encodage en UTF-8 (IntelliJ : *Settings → Editor → File Encodings*, ou ajouter `-Dfile.encoding=UTF-8` aux options de la VM).

Extrait de la sortie :

```
=============================================
  PARTIE 1 : VALIDATION XML / XSD
=============================================
[OK] cinema.xml est valide selon cinema.xsd

-- Test avec un document invalide (attendu : rejet) --
[ERREUR] cinema-invalide.xml est invalide (ligne 10, colonne 56)
         -> cvc-enumeration-valid: Value 'Western' is not facet-valid with respect to enumeration [...]

=============================================
  PARTIE 2 : INTERROGATION XPATH
=============================================

1. Tous les titres de films
   XPath : /cinema/films/film/titre
   - Inception
   - Les Silences du palais
   - Interstellar
   - Le Roi Lion
   - Intouchables
...
```
