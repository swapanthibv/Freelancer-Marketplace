package com.marketplace.dao;

import com.marketplace.model.Project;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ProjectDAO {
    private static final String FILE_PATH = "C:\\Users\\Swapanthi\\Downloads\\WT\\WebContent\\WEB-INF\\data\\projects.xml";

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

    public boolean createProject(Project project) {
        try {
            Document doc = getDocument();
            Element root = doc.getDocumentElement();
            
            int nextId = 1;
            NodeList projects = doc.getElementsByTagName("project");
            if (projects.getLength() > 0) {
                Element last = (Element) projects.item(projects.getLength() - 1);
                nextId = Integer.parseInt(last.getElementsByTagName("id").item(0).getTextContent()) + 1;
            }

            Element newProj = doc.createElement("project");
            addChild(doc, newProj, "id", String.valueOf(nextId));
            addChild(doc, newProj, "client_id", String.valueOf(project.getClientId()));
            addChild(doc, newProj, "title", project.getTitle());
            addChild(doc, newProj, "description", project.getDescription());
            addChild(doc, newProj, "budget", String.valueOf(project.getBudget()));
            addChild(doc, newProj, "category", project.getCategory());
            addChild(doc, newProj, "deadline", project.getDeadline());
            addChild(doc, newProj, "status", "OPEN");
            addChild(doc, newProj, "created_at", new Timestamp(System.currentTimeMillis()).toString());

            root.appendChild(newProj);
            saveDocument(doc);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateProject(Project p) {
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("project");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                if (Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()) == p.getId()) {
                    el.getElementsByTagName("title").item(0).setTextContent(p.getTitle());
                    el.getElementsByTagName("description").item(0).setTextContent(p.getDescription());
                    el.getElementsByTagName("budget").item(0).setTextContent(String.valueOf(p.getBudget()));
                    el.getElementsByTagName("category").item(0).setTextContent(p.getCategory());
                    el.getElementsByTagName("deadline").item(0).setTextContent(p.getDeadline());
                    saveDocument(doc);
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteProject(int id) {
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("project");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                if (Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()) == id) {
                    el.getParentNode().removeChild(el);
                    saveDocument(doc);
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Project> searchProjects(String keyword, String category, Double minBudget) {
        List<Project> list = new ArrayList<>();
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("project");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                Project p = extractProject(el);
                
                boolean matches = true;
                if (keyword != null && !keyword.isEmpty() && !p.getTitle().toLowerCase().contains(keyword.toLowerCase())) matches = false;
                if (category != null && !category.isEmpty() && !p.getCategory().equalsIgnoreCase(category)) matches = false;
                if (minBudget != null && p.getBudget() < minBudget) matches = false;
                if (!p.getStatus().equals("OPEN")) matches = false;

                if (matches) list.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Project> getAllOpenProjects() {
        return searchProjects(null, null, null);
    }

    public List<Project> getProjectsByClientId(int clientId) {
        List<Project> list = new ArrayList<>();
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("project");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                if (Integer.parseInt(el.getElementsByTagName("client_id").item(0).getTextContent()) == clientId) {
                    list.add(extractProject(el));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateProjectStatus(int projectId, String status) {
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("project");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                if (Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()) == projectId) {
                    el.getElementsByTagName("status").item(0).setTextContent(status);
                    saveDocument(doc);
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public Project getProjectById(int id) {
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("project");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                if (Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()) == id) {
                    return extractProject(el);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Project> getAllProjectsForScore() {
        List<Project> list = new ArrayList<>();
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("project");
            for (int i = 0; i < nodes.getLength(); i++) {
                list.add(extractProject((Element) nodes.item(i)));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    private void addChild(Document doc, Element parent, String name, String value) {
        Element child = doc.createElement(name);
        child.appendChild(doc.createTextNode(value != null ? value : ""));
        parent.appendChild(child);
    }

    private Project extractProject(Element el) {
        Project p = new Project();
        p.setId(Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()));
        p.setClientId(Integer.parseInt(el.getElementsByTagName("client_id").item(0).getTextContent()));
        p.setTitle(el.getElementsByTagName("title").item(0).getTextContent());
        p.setDescription(el.getElementsByTagName("description").item(0).getTextContent());
        p.setBudget(Double.parseDouble(el.getElementsByTagName("budget").item(0).getTextContent()));
        p.setStatus(el.getElementsByTagName("status").item(0).getTextContent());
        p.setCategory(el.getElementsByTagName("category").getLength() > 0 ? el.getElementsByTagName("category").item(0).getTextContent() : "Other");
        p.setDeadline(el.getElementsByTagName("deadline").getLength() > 0 ? el.getElementsByTagName("deadline").item(0).getTextContent() : "");
        p.setCreatedAt(Timestamp.valueOf(el.getElementsByTagName("created_at").item(0).getTextContent()));
        return p;
    }
}
