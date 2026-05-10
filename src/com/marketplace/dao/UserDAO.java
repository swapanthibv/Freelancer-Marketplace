package com.marketplace.dao;

import com.marketplace.model.User;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private static final String FILE_PATH = "C:\\Users\\Swapanthi\\Downloads\\WT\\WebContent\\WEB-INF\\data\\users.xml";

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

    public boolean isDuplicate(String username, String email) {
        try {
            Document doc = getDocument();
            NodeList users = doc.getElementsByTagName("user");
            for (int i = 0; i < users.getLength(); i++) {
                Element el = (Element) users.item(i);
                if (el.getElementsByTagName("username").item(0).getTextContent().equalsIgnoreCase(username) ||
                    el.getElementsByTagName("email").item(0).getTextContent().equalsIgnoreCase(email)) {
                    return true;
                }
            }
        } catch (Exception e) {}
        return false;
    }

    public boolean register(User user) {
        if (isDuplicate(user.getUsername(), user.getEmail())) return false;
        try {
            Document doc = getDocument();
            Element root = doc.getDocumentElement();
            
            NodeList users = doc.getElementsByTagName("user");
            int nextId = 1;
            if (users.getLength() > 0) {
                Element lastUser = (Element) users.item(users.getLength() - 1);
                nextId = Integer.parseInt(lastUser.getElementsByTagName("id").item(0).getTextContent()) + 1;
            }

            Element newUser = doc.createElement("user");
            addChild(doc, newUser, "id", String.valueOf(nextId));
            addChild(doc, newUser, "username", user.getUsername());
            addChild(doc, newUser, "password", user.getPassword());
            addChild(doc, newUser, "email", user.getEmail());
            addChild(doc, newUser, "role", user.getRole());
            addChild(doc, newUser, "trust_score", "5.0");
            addChild(doc, newUser, "skills", "");
            addChild(doc, newUser, "company_info", "");
            addChild(doc, newUser, "created_at", new Timestamp(System.currentTimeMillis()).toString());

            root.appendChild(newUser);
            saveDocument(doc);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public User login(String username, String password) {
        try {
            Document doc = getDocument();
            NodeList users = doc.getElementsByTagName("user");
            for (int i = 0; i < users.getLength(); i++) {
                Element el = (Element) users.item(i);
                if (el.getElementsByTagName("username").item(0).getTextContent().equals(username) &&
                    el.getElementsByTagName("password").item(0).getTextContent().equals(password)) {
                    return extractUser(el);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public User getUserById(int id) {
        try {
            Document doc = getDocument();
            NodeList users = doc.getElementsByTagName("user");
            for (int i = 0; i < users.getLength(); i++) {
                Element el = (Element) users.item(i);
                if (Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()) == id) {
                    return extractUser(el);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateProfile(User user) {
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("user");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                if (Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()) == user.getId()) {
                    el.getElementsByTagName("email").item(0).setTextContent(user.getEmail());
                    if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                        el.getElementsByTagName("password").item(0).setTextContent(user.getPassword());
                    }
                    updateOrAddChild(doc, el, "skills", user.getSkills());
                    updateOrAddChild(doc, el, "company_info", user.getCompanyInfo());
                    saveDocument(doc);
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private void updateOrAddChild(Document doc, Element parent, String name, String value) {
        NodeList nl = parent.getElementsByTagName(name);
        if (nl.getLength() > 0) {
            nl.item(0).setTextContent(value != null ? value : "");
        } else {
            addChild(doc, parent, name, value != null ? value : "");
        }
    }

    private void addChild(Document doc, Element parent, String name, String value) {
        Element child = doc.createElement(name);
        child.appendChild(doc.createTextNode(value));
        parent.appendChild(child);
    }

    public boolean updateTrustScore(int userId) {
        try {
            // 1. Get Average Rating
            List<com.marketplace.model.Rating> ratings = new RatingDAO().getRatingsForUser(userId);
            double avgRating = 0;
            if (!ratings.isEmpty()) {
                double sum = 0;
                for (com.marketplace.model.Rating r : ratings) sum += r.getScore();
                avgRating = sum / ratings.size();
            }

            // 2. Get Completed Projects Count
            int completedCount = 0;
            List<com.marketplace.model.Project> allProjects = new ProjectDAO().getAllProjectsForScore();
            List<com.marketplace.model.Bid> myBids = new BidDAO().getBidsByFreelancerId(userId);
            for (com.marketplace.model.Bid b : myBids) {
                if ("ACCEPTED".equals(b.getStatus())) {
                    for (com.marketplace.model.Project p : allProjects) {
                        if (p.getId() == b.getProjectId() && "COMPLETED".equals(p.getStatus())) {
                            completedCount++;
                        }
                    }
                }
            }

            // 3. Calculate: (Completed * 2) + AvgRating
            double score = (completedCount * 2) + avgRating;
            // No cap requested, but typically 1-5. However, the user's formula can go higher. 
            // I'll keep it as calculated.

            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("user");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                if (Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()) == userId) {
                    el.getElementsByTagName("trust_score").item(0).setTextContent(String.format("%.1f", score));
                    saveDocument(doc);
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private User extractUser(Element el) {
        User user = new User();
        user.setId(Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()));
        user.setUsername(el.getElementsByTagName("username").item(0).getTextContent());
        user.setPassword(el.getElementsByTagName("password").item(0).getTextContent());
        user.setEmail(el.getElementsByTagName("email").item(0).getTextContent());
        user.setRole(el.getElementsByTagName("role").item(0).getTextContent());
        user.setTrustScore(Double.parseDouble(el.getElementsByTagName("trust_score").item(0).getTextContent()));
        user.setSkills(el.getElementsByTagName("skills").getLength() > 0 ? el.getElementsByTagName("skills").item(0).getTextContent() : "");
        user.setCompanyInfo(el.getElementsByTagName("company_info").getLength() > 0 ? el.getElementsByTagName("company_info").item(0).getTextContent() : "");
        user.setCreatedAt(Timestamp.valueOf(el.getElementsByTagName("created_at").item(0).getTextContent()));
        return user;
    }
}
