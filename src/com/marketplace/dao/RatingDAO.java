package com.marketplace.dao;

import com.marketplace.model.Rating;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class RatingDAO {
    private static final String FILE_PATH = "C:\\Users\\Swapanthi\\Downloads\\WT\\WebContent\\WEB-INF\\data\\ratings.xml";

    private synchronized Document getDocument() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(new File(FILE_PATH));
    }

    private synchronized void saveDocument(Document doc) throws Exception {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(new File(FILE_PATH));
        transformer.transform(source, result);
    }

    public boolean addRating(Rating rating) {
        try {
            Document doc = getDocument();
            Element root = doc.getDocumentElement();
            
            int nextId = 1;
            NodeList nodes = doc.getElementsByTagName("rating_item");
            if (nodes.getLength() > 0) {
                Element last = (Element) nodes.item(nodes.getLength() - 1);
                nextId = Integer.parseInt(last.getElementsByTagName("id").item(0).getTextContent()) + 1;
            }

            Element newRating = doc.createElement("rating_item");
            addChild(doc, newRating, "id", String.valueOf(nextId));
            addChild(doc, newRating, "project_id", String.valueOf(rating.getProjectId()));
            addChild(doc, newRating, "rater_id", String.valueOf(rating.getRaterId()));
            addChild(doc, newRating, "ratee_id", String.valueOf(rating.getRateeId()));
            addChild(doc, newRating, "score", String.valueOf(rating.getScore()));
            addChild(doc, newRating, "feedback", rating.getFeedback());
            addChild(doc, newRating, "created_at", new Timestamp(System.currentTimeMillis()).toString());

            root.appendChild(newRating);
            saveDocument(doc);
            
            // Auto update trust score
            new UserDAO().updateTrustScore(rating.getRateeId());
            
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Rating> getRatingsForUser(int userId) {
        List<Rating> list = new ArrayList<>();
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("rating_item");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                if (Integer.parseInt(el.getElementsByTagName("ratee_id").item(0).getTextContent()) == userId) {
                    list.add(new Rating(
                        Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()),
                        Integer.parseInt(el.getElementsByTagName("project_id").item(0).getTextContent()),
                        Integer.parseInt(el.getElementsByTagName("rater_id").item(0).getTextContent()),
                        Integer.parseInt(el.getElementsByTagName("ratee_id").item(0).getTextContent()),
                        Integer.parseInt(el.getElementsByTagName("score").item(0).getTextContent()),
                        el.getElementsByTagName("feedback").item(0).getTextContent(),
                        Timestamp.valueOf(el.getElementsByTagName("created_at").item(0).getTextContent())
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    private void addChild(Document doc, Element parent, String name, String value) {
        Element child = doc.createElement(name);
        child.appendChild(doc.createTextNode(value));
        parent.appendChild(child);
    }
}
