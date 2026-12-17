package treeoflife;

import java.util.ArrayList;
import java.util.List;

public class Node {
    private String nodeId;           // Node ID
    private String nodeName;         // Node name
    private String childnodes;       // Child nodes
    private boolean isLeafNode;      // Leaf node flag
    private String tolorgLink;       // Link to the Tree of Life (eğer mevcut ise)
    private double extinct;       // Extinct
    private double confidence;       // Confidence level
    private String phylesis;         // Phylesis bilgisi
    private List<Node> children;     // Bu düğümün çocuk düğümleri listesini tutar.
    private Node parent;             // Node'un atası

    // Constructor
    public Node(String nodeId, String nodeName,String childnodes, boolean isLeafNode, String tolorgLink,
                double extinct, double confidence, String phylesis) {
        this.nodeId = nodeId;
        this.nodeName = nodeName;
        this.childnodes = childnodes;
        this.isLeafNode = isLeafNode;
        this.tolorgLink = tolorgLink;
        this.extinct = extinct;
        this.confidence = confidence;
        this.phylesis = phylesis;
        this.children = new ArrayList<>();
        this.parent = null;
    }


    // Getters and Setters
    public String getNodeid() {
        return nodeId;}

    public void setNodeid(String nodeid) {
        this.nodeId = nodeid;}

    public String getChildnodes() {
        return childnodes;
    }

    public void setChildnodes(String childnodes) {
        this.childnodes = childnodes;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public boolean isLeafNode() {
        return isLeafNode;
    }

    public void setLeafNode(boolean leafNode) {
        isLeafNode = leafNode;
    }

    public String getTolorgLink() {
        return tolorgLink;
    }

    public void setTolorgLink(String tolorgLink) {
        this.tolorgLink = tolorgLink;
    }

    public double getExtinct() {
        return extinct;
    }

    public void setExtinct(double extinct) {
        this.extinct = extinct;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public String getPhylesis() {
        return phylesis;
    }

    public void setPhylesis(String phylesis) {
        this.phylesis = phylesis;
    }

    public List<Node> getChildren() {//Node'un çocuk nodelarının listesini döndürür
        return children;
    }

    public Node getParent() {//Node'un atasını döndürme
        return parent;
    }

    public void setParent(Node parent) {//Node'un atasını atama
        this.parent = parent;
    }

    //  Child node ekleme
    public void addChild(Node child) {
        child.setParent(this);//çağrılan node'un atasını bu node olarak ayarlar
        this.children.add(child);//verilen node'u mevcut node'un çocuklarına ekler
    }

}
