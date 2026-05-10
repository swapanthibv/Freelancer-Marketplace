package com.marketplace.dao;

import com.marketplace.model.Message;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class MessageDAO {
    private static final String FILE_PATH = "C:\\Users\\Swapanthi\\Downloads\\WT\\WebContent\\WEB-INF\\data\\messages.xml";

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

    public boolean sendMessage(Message msg) {
        try {
            Document doc = getDocument();
            Element root = doc.getDocumentElement();
            
            int nextId = 1;
            NodeList nodes = doc.getElementsByTagName("message_item");
            if (nodes.getLength() > 0) {
                Element last = (Element) nodes.item(nodes.getLength() - 1);
                nextId = Integer.parseInt(last.getElementsByTagName("id").item(0).getTextContent()) + 1;
            }

            Element newMsg = doc.createElement("message_item");
            addChild(doc, newMsg, "id", String.valueOf(nextId));
            addChild(doc, newMsg, "sender_id", String.valueOf(msg.getSenderId()));
            addChild(doc, newMsg, "receiver_id", String.valueOf(msg.getReceiverId()));
            addChild(doc, newMsg, "text", msg.getMessage());
            addChild(doc, newMsg, "timestamp", new Timestamp(System.currentTimeMillis()).toString());

            root.appendChild(newMsg);
            saveDocument(doc);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Message> getMessagesBetween(int user1, int user2) {
        List<Message> list = new ArrayList<>();
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("message_item");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                int sId = Integer.parseInt(el.getElementsByTagName("sender_id").item(0).getTextContent());
                int rId = Integer.parseInt(el.getElementsByTagName("receiver_id").item(0).getTextContent());
                if ((sId == user1 && rId == user2) || (sId == user2 && rId == user1)) {
                    list.add(new Message(
                        Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()),
                        sId,
                        rId,
                        el.getElementsByTagName("text").item(0).getTextContent(),
                        Timestamp.valueOf(el.getElementsByTagName("timestamp").item(0).getTextContent())
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public java.util.Set<Integer> getChatPartners(int userId) {
        java.util.Set<Integer> partners = new java.util.HashSet<>();
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("message_item");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                int sId = Integer.parseInt(el.getElementsByTagName("sender_id").item(0).getTextContent());
                int rId = Integer.parseInt(el.getElementsByTagName("receiver_id").item(0).getTextContent());
                if (sId == userId) partners.add(rId);
                else if (rId == userId) partners.add(sId);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return partners;
    }

    private void addChild(Document doc, Element parent, String name, String value) {
        Element child = doc.createElement(name);
        child.appendChild(doc.createTextNode(value));
        parent.appendChild(child);
    }
}
