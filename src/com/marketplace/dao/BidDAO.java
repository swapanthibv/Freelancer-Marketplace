package com.marketplace.dao;

import com.marketplace.model.Bid;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class BidDAO {
    private static final String FILE_PATH = "C:\\Users\\Swapanthi\\Downloads\\WT\\WebContent\\WEB-INF\\data\\bids.xml";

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

    public boolean placeBid(Bid bid) {
        try {
            Document doc = getDocument();
            Element root = doc.getDocumentElement();
            
            int nextId = 1;
            NodeList nodes = doc.getElementsByTagName("bid");
            if (nodes.getLength() > 0) {
                Element last = (Element) nodes.item(nodes.getLength() - 1);
                nextId = Integer.parseInt(last.getElementsByTagName("id").item(0).getTextContent()) + 1;
            }

            Element newBid = doc.createElement("bid");
            addChild(doc, newBid, "id", String.valueOf(nextId));
            addChild(doc, newBid, "project_id", String.valueOf(bid.getProjectId()));
            addChild(doc, newBid, "freelancer_id", String.valueOf(bid.getFreelancerId()));
            addChild(doc, newBid, "proposal", bid.getProposal());
            addChild(doc, newBid, "amount", String.valueOf(bid.getAmount()));
            addChild(doc, newBid, "timeline", bid.getTimeline());
            addChild(doc, newBid, "status", "PENDING");
            addChild(doc, newBid, "created_at", new Timestamp(System.currentTimeMillis()).toString());

            root.appendChild(newBid);
            saveDocument(doc);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateBid(Bid bid) {
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("bid");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                if (Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()) == bid.getId()) {
                    el.getElementsByTagName("proposal").item(0).setTextContent(bid.getProposal());
                    el.getElementsByTagName("amount").item(0).setTextContent(String.valueOf(bid.getAmount()));
                    el.getElementsByTagName("timeline").item(0).setTextContent(bid.getTimeline());
                    saveDocument(doc);
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteBid(int bidId) {
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("bid");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                if (Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()) == bidId) {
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

    public List<Bid> getBidsByProjectId(int projectId) {
        List<Bid> list = new ArrayList<>();
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("bid");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                if (Integer.parseInt(el.getElementsByTagName("project_id").item(0).getTextContent()) == projectId) {
                    list.add(extractBid(el));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Bid> getBidsByFreelancerId(int freelancerId) {
        List<Bid> list = new ArrayList<>();
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("bid");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                if (Integer.parseInt(el.getElementsByTagName("freelancer_id").item(0).getTextContent()) == freelancerId) {
                    list.add(extractBid(el));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateBidStatus(int bidId, String status) {
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("bid");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                if (Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()) == bidId) {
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

    public Bid getBidById(int id) {
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName("bid");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                if (Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()) == id) {
                    return extractBid(el);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void addChild(Document doc, Element parent, String name, String value) {
        Element child = doc.createElement(name);
        child.appendChild(doc.createTextNode(value));
        parent.appendChild(child);
    }

    private Bid extractBid(Element el) {
        Bid b = new Bid();
        b.setId(Integer.parseInt(el.getElementsByTagName("id").item(0).getTextContent()));
        b.setProjectId(Integer.parseInt(el.getElementsByTagName("project_id").item(0).getTextContent()));
        b.setFreelancerId(Integer.parseInt(el.getElementsByTagName("freelancer_id").item(0).getTextContent()));
        b.setProposal(el.getElementsByTagName("proposal").item(0).getTextContent());
        b.setAmount(Double.parseDouble(el.getElementsByTagName("amount").item(0).getTextContent()));
        b.setTimeline(el.getElementsByTagName("timeline").item(0).getTextContent());
        b.setStatus(el.getElementsByTagName("status").item(0).getTextContent());
        b.setCreatedAt(Timestamp.valueOf(el.getElementsByTagName("created_at").item(0).getTextContent()));
        return b;
    }
}
