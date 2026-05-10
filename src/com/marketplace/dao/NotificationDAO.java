package com.marketplace.dao;

import com.marketplace.model.Notification;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {
    private static final String FILE_PATH = "C:\\Users\\Swapanthi\\Downloads\\WT\\WebContent\\WEB-INF\\data\\notifications.xml";

    private synchronized Document getDocument() throws Exception {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();
            Element root = doc.createElement("notifications");
            doc.appendChild(root);
            saveDocument(doc);
            return doc;
        }
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(file);
    }

    private synchronized void saveDocument(Document doc) throws Exception {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(new File(FILE_PATH));
        transformer.transform(source, result);
    }

    public void addNotification(int userId, String message) {
        try {
            Document doc = getDocument();
            Element root = doc.getDocumentElement();
            
            NodeList nodes = doc.getElementsByTagName("notification");
            int nextId = nodes.getLength() + 1;

            Element newNode = doc.createElement("notification");
            addChild(doc, newNode, "id", String.valueOf(nextId));
            addChild(doc, newNode, "user_id", String.valueOf(userId));
            addChild(doc, newNode, "message", message);
            addChild(doc, newNode, "is_read", "false");
            addChild(doc, newNode, "created_at", new Timestamp(System.currentTimeMillis()).toString());

            root.appendChild(newNode);
            saveDocument(doc);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Notification> getNotificationsForUser(int userId) {
        List<Notification> list = new ArrayList<>();
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("notification");
            for (int i = nodes.getLength() - 1; i >= 0; i--) {
                Element el = (Element) nodes.item(i);
                if (Integer.parseInt(el.getElementsByTagName("user_id").item(0).getTextContent()) == userId) {
                    Notification n = new Notification();
                    n.setId(Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()));
                    n.setUserId(userId);
                    n.setMessage(el.getElementsByTagName("message").item(0).getTextContent());
                    n.setRead(Boolean.parseBoolean(el.getElementsByTagName("is_read").item(0).getTextContent()));
                    n.setCreatedAt(Timestamp.valueOf(el.getElementsByTagName("created_at").item(0).getTextContent()));
                    list.add(n);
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
