package main;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

public class Main {

    private static final String XML_FILE = "cinema.xml";
    private static final String XSD_FILE = "cinema.xsd";
    private static final String XML_INVALIDE = "cinema-invalide.xml";

    public static void main(String[] args) throws Exception {
        System.out.println("  PARTIE 1 : VALIDATION XML / XSD");

        boolean valide = validerXML(XML_FILE, XSD_FILE);

        // Demonstration : un document volontairement incorrect doit etre rejete
        System.out.println();
        System.out.println("-- Test avec un document invalide (attendu : rejet) --");
        validerXML(XML_INVALIDE, XSD_FILE);

        if (!valide) {
            System.out.println("Le document principal est invalide : arret avant XPath.");
            return;
        }

        System.out.println();
        System.out.println("  PARTIE 2 : INTERROGATION XPATH");

        Document doc = chargerDocument(XML_FILE);
        XPath xpath = XPathFactory.newInstance().newXPath();

        afficherListe(xpath, doc, "1. Tous les titres de films",
                "/cinema/films/film/titre");

        afficherListe(xpath, doc, "2. Films actuellement a l'affiche",
                "//film[@enAffiche='true']/titre");

        afficherListe(xpath, doc, "3. Films de science-fiction",
                "//film[@genre='Science-fiction']/titre");

        afficherListe(xpath, doc, "4. Films realises par Christopher Nolan",
                "//film[realisateur='Christopher Nolan']/titre");

        afficherListe(xpath, doc, "5. Films avec une note >= 8.5",
                "//film[note >= 8.5]/titre");

        afficherListe(xpath, doc, "6. Films de plus de 2 heures (duree > 120 min)",
                "//film[duree > 120]/titre");

        afficherClients(xpath, doc, "7. Clients actifs",
                "//client[@actif='true']");

        afficherListe(xpath, doc, "8. Seances completes (0 place disponible) - id",
                "//seance[placesDisponibles = 0]/@id");

        afficherListe(xpath, doc, "9. Salles de capacite > 150",
                "//salle[@capacite > 150]/@id");

        afficherValeur(xpath, doc, "10. Nombre total de films",
                "count(//film)");

        afficherValeur(xpath, doc, "11. Prix moyen d'une seance (DT)",
                "sum(//seance/prix) div count(//seance)");

        afficherValeur(xpath, doc, "12. Titre du film de la seance SE3 (jointure IDREF)",
                "//film[@id = //seance[@id='SE3']/@filmRef]/titre");

        afficherValeur(xpath, doc, "13. Film le plus long",
                "//film[not(duree < //film/duree)]/titre");

        afficherValeur(xpath, doc, "14. Total de places reservees par le client C1",
                "sum(//reservation[@clientRef='C1']/@nbPlaces)");

        afficherListe(xpath, doc, "15. Emails des clients ayant reserve une seance d'Inception",
                "//client[@id = //reservation[@seanceRef = //seance[@filmRef = "
                        + "//film[titre='Inception']/@id]/@id]/@clientRef]/email");

        afficherListe(xpath, doc, "16. Acteurs du film 'Intouchables'",
                "//film[titre='Intouchables']/acteurs/acteur");
    }


    public static boolean validerXML(String xmlFile, String xsdFile) {
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            URL xsdUrl = ressource(xsdFile);
            Schema schema = factory.newSchema(xsdUrl);
            Validator validator = schema.newValidator();

            try (InputStream xml = ressource(xmlFile).openStream()) {
                validator.validate(new StreamSource(xml));
            }
            System.out.println("[OK] " + xmlFile + " est valide selon " + xsdFile);
            return true;
        } catch (SAXParseException e) {
            System.out.println("[ERREUR] " + xmlFile + " est invalide (ligne "
                    + e.getLineNumber() + ", colonne " + e.getColumnNumber() + ")");
            System.out.println("         -> " + e.getMessage());
            return false;
        } catch (SAXException | IOException e) {
            System.out.println("[ERREUR] " + e.getMessage());
            return false;
        }
    }

    public static Document chargerDocument(String xmlFile) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        DocumentBuilder builder = dbf.newDocumentBuilder();
        try (InputStream in = ressource(xmlFile).openStream()) {
            return builder.parse(in);
        }
    }

    private static void afficherListe(XPath xpath, Document doc, String titre, String expression)
            throws XPathExpressionException {
        System.out.println();
        System.out.println(titre);
        System.out.println("   XPath : " + expression);
        XPathExpression expr = xpath.compile(expression);
        NodeList noeuds = (NodeList) expr.evaluate(doc, XPathConstants.NODESET);
        for (int i = 0; i < noeuds.getLength(); i++) {
            System.out.println("   - " + noeuds.item(i).getTextContent().trim());
        }
        if (noeuds.getLength() == 0) {
            System.out.println("   (aucun resultat)");
        }
    }


    private static void afficherClients(XPath xpath, Document doc, String titre, String expression)
            throws XPathExpressionException {
        System.out.println();
        System.out.println(titre);
        System.out.println("   XPath : " + expression);
        NodeList clients = (NodeList) xpath.compile(expression)
                .evaluate(doc, XPathConstants.NODESET);
        XPathExpression nomComplet = xpath.compile("concat(nom, ' ', prenom, ' <', email, '>')");
        for (int i = 0; i < clients.getLength(); i++) {
            Node client = clients.item(i);
            System.out.println("   - " + nomComplet.evaluate(client, XPathConstants.STRING));
        }
    }

    private static void afficherValeur(XPath xpath, Document doc, String titre, String expression)
            throws XPathExpressionException {
        System.out.println();
        System.out.println(titre);
        System.out.println("   XPath : " + expression);
        XPathExpression expr = xpath.compile(expression);
        String resultat = (String) expr.evaluate(doc, XPathConstants.STRING);
        System.out.println("   => " + formater(resultat));
    }

    private static String formater(String valeur) {
        try {
            double d = Double.parseDouble(valeur);
            if (d == Math.rint(d)) {
                return String.valueOf((long) d);
            }
            return String.format("%.3f", d);
        } catch (NumberFormatException e) {
            return valeur;
        }
    }

    private static URL ressource(String nom) throws IOException {
        URL url = Main.class.getClassLoader().getResource(nom);
        if (url == null) {
            throw new IOException("Ressource introuvable : " + nom);
        }
        return url;
    }
}
