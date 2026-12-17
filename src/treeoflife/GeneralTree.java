package treeoflife;

import java.io.*;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

public class GeneralTree implements TreeInterface {
    private Hashtable<Integer, Node> nodeTable; // Tüm nodeların bulunduğu hash table
    private Node root;                          // Ağacın kök düğümü

    public GeneralTree(Hashtable<Integer, Node> nodeTable) {
        this.nodeTable = nodeTable;
        this.root = null;
    }


    // Ağacı oluşturmak için source_id ve target_id'leri kullanma
    public void buildTreeFromRelations(String relationsFilePath) {
        try (var reader = new BufferedReader(new FileReader(relationsFilePath))) {
            String line;

            // İlk satırı atla (başlık satırı)
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                // source_id ve target_id'yi ayır
                String[] parts = line.split(",");
                if (parts.length != 2) {
                    throw new IllegalArgumentException("Invalid edge: " + line);
                }

                int sourceId = Integer.parseInt(parts[0].trim());
                int targetId = Integer.parseInt(parts[1].trim());

                // Hash table'dan düğümleri al
                Node parentNode = nodeTable.get(sourceId);
                Node childNode = nodeTable.get(targetId);

                if (parentNode == null) {
                    throw new IllegalArgumentException("Unknown parent: " + sourceId);
                }
                if (childNode == null) {
                    throw new IllegalArgumentException("Unknown child: " + targetId);
                }

                // Parent-child ilişkisini oluştur
                if (childNode.getParent() != null || parentNode == childNode) {
                    throw new IllegalArgumentException("Duplicate parent or self-link for node " + targetId);
                }
                parentNode.addChild(childNode);
            }

            // Kök düğümü bul
            this.root = findRootNode();
            java.util.Set<Node> seen = new java.util.HashSet<>();
            java.util.Deque<Node> pending = new java.util.ArrayDeque<>();
            pending.push(root);
            while (!pending.isEmpty()) {
                Node node = pending.pop();
                if (!seen.add(node)) throw new IllegalArgumentException("Cycle detected");
                pending.addAll(node.getChildren());
            }
            if (seen.size() != nodeTable.size()) throw new IllegalArgumentException("Disconnected tree");

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // Kök düğümü bul
    private Node findRootNode() {
        Node candidate = null;
        for (Node node : nodeTable.values()) {
            if (node.getParent() == null) {
                if (candidate != null) throw new IllegalArgumentException("Multiple roots");
                candidate = node;
            }
        }
        if (candidate == null) throw new IllegalArgumentException("No root");
        return candidate;
    }

    // Ağacı pre-order sırayla dosyaya kaydet
    public void savePreOrderToFile(String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            savePreOrder(root, writer);
            System.out.println("Pre-order traversal sırası dosyaya kaydedildi: " + filePath);
        } catch (IOException e) {
            System.err.println("Dosya yazma hatası: " + e.getMessage());
        }
    }

    private void savePreOrder(Node node, BufferedWriter writer) throws IOException {
        if (node == null) return;
        writer.write(node.getNodeName() + " (ID: " + node.getNodeId() + ")\n");
        for (Node child : node.getChildren()) {
            savePreOrder(child, writer);
        }
    }

    // Alt ağacı yazdırma
    public void printSubtree(int nodeId) {
        Node node = nodeTable.get(nodeId);
        if (node != null) {
            printNode(node, 0); // Kök düğümü yazdırma
        } else {
            System.out.println("Tür bulunamadı (ID: " + nodeId + ")");
        }
    }

    // Atalar yolunu yazdırma
    public void printAncestorPath(int nodeId) {
        Node node = nodeTable.get(nodeId);
        if (node != null) {
            List<Node> ancestorPath = new ArrayList<>(); // Atalar yolunu tutacak liste
            Node current = node;

            // Atalar yolunu biriktir
            while (current != null) {
                ancestorPath.add(current);  // Mevcut node'u listeye ekleme
                current = current.getParent();  // Bir üst node'a geçme
            }

            // Listeyi tersten yazdırma, başta root olması için
            for (int i = ancestorPath.size() - 1; i >= 0; i--) {
                Node ancestor = ancestorPath.get(i);
                // Tükenmişlik durumunu kontrol et
                String extinctMarker = (ancestor.getExtinct() == 0) ? "(+)" : "(-)";//Eğer ancestor.getExtinct() == 0 ise, extinctMarker değişkenine "(+)" atanır.
                // Düğüm seviyesine göre girinti oluştur
                String indent = "-".repeat(ancestorPath.size() - i);
                // Düğümü yazdır
                System.out.println(indent + ancestor.getNodeId() + "-" + ancestor.getNodeName() + " " + extinctMarker);
            }
        } else {
            System.out.println("Tür bulunamadı (ID: " + nodeId + ")");
        }
    }



    // En yakın ortak atayı bulma
    public Node findCommonAncestor(int id1, int id2) {
        Node node1 = nodeTable.get(id1);
        Node node2 = nodeTable.get(id2);

        if (node1 == null || node2 == null) {
            System.out.println("Türlerden biri bulunamadı.");
            return null;
        }

        List<Node> path1 = getAncestorPath(node1);//ilk node'un atalarını içeren list
        List<Node> path2 = getAncestorPath(node2);//ikinci node'un atalarını içeren list

        Node commonAncestor = null;
        for (int i = 0; i < Math.min(path1.size(), path2.size()); i++) {
            if (path1.get(i).equals(path2.get(i))) {//Her iki listedeki aynı indeksli düğümler eşitse, kökten başlanıyor
                commonAncestor = path1.get(i);
            } else {
                break;
            }
        }

        return commonAncestor;
    }


    //findCommonAncestor için yardımcı bir fonksiyon
    private List<Node> getAncestorPath(Node node) {
        List<Node> path = new ArrayList<>();
        Node current = node;
        while (current != null) {
            path.add(0, current);// Düğümü listenin başına ekleme
            current = current.getParent();
        }
        return path;
    }

    // En uzun evrimsel yolları bulma
    public List<List<Node>> findLongestEvolutionaryPaths() {
        List<List<Node>> paths = new ArrayList<>();
        findPaths(root, new ArrayList<>(), paths);//roottan başlayıp tüm leaflere kadar olan pathler bulunur

        int maxLength = 0;
        for (List<Node> path : paths) {
            maxLength = Math.max(maxLength, path.size());
        }

        List<List<Node>> longestPaths = new ArrayList<>();
        for (List<Node> path : paths) {
            if (path.size() == maxLength) {//eğer maxLength'e eşit ise bu path'i ekle(birden fazla path olabilir)
                longestPaths.add(path);
            }
        }

        return longestPaths;
    }


    private void findPaths(Node node, List<Node> currentPath, List<List<Node>> allPaths) {
        if (node == null) return;

        currentPath.add(node);
        if (node.getChildren().isEmpty()) {
            allPaths.add(new ArrayList<>(currentPath));
        } else {
            for (Node child : node.getChildren()) {
                findPaths(child, currentPath, allPaths);
            }
        }
        currentPath.remove(currentPath.size() - 1);//diğer pathlerin etkilenmemesi için son node'u kaldırma (Backtracking)
    }


    // Ağacın yüksekliğini bulma
    public int calculateHeight() {
        return calculateHeight(root);
    }

    private int calculateHeight(Node node) {//Herhangi bir node için de ağacın yüksekliğini hesaplayabilmek için böyle yazdık
        if (node == null) return 0;

        int maxHeight = 0;
        for (Node child : node.getChildren()) {
            maxHeight = Math.max(maxHeight, calculateHeight(child));
        }
        return maxHeight + 1;
    }

    // Ağacın genişliğini bulma
      public int calculateLeafCount(Hashtable<Integer, Node> nodeTable) {
        if (nodeTable == null || nodeTable.isEmpty()) return 0; // Eğer tablo boşsa 0 döndür

        int leafCount = 0; // Yaprak sayacı

        for (Node node : nodeTable.values()) { // Tüm nodeları dolaşma
            if (node.isLeafNode() == true) { //
                leafCount++; //
            }
        }

        return leafCount; // Toplam yaprak sayısını döndür
    }


    // Ağacın derecesini bulma
    public int calculateDegree() {
        return calculateDegree(root);
    }

    private int calculateDegree(Node node) {//Herhangi bir node için de ağacın derecesini hesaplayabilmek için böyle yazdık
        if (node == null) return 0;

        int maxDegree = node.getChildren().size();
        for (Node child : node.getChildren()) {
            maxDegree = Math.max(maxDegree, calculateDegree(child));
        }
        return maxDegree;
    }

    // Ağacı yazdırma
    public void printTree() {
        if (root == null) {
            System.out.println("Ağaç boş.");
            return;
        }
        printNode(root, 0);
    }

    // Node'u ve çocuklarını yazdırma (ağaç yapısını göstermek için), printSubtree() için kullanılır
    private void printNode(Node node, int level) {
        // Tükenmişlik durumunu kontrol et
        String extinctMarker = (node.getExtinct() == 0) ? "(+)" : "(-)";
        // Düğüm seviyesine göre girinti oluştur
        String indent = "-".repeat(level + 1);
        // Düğümü yazdır
        System.out.println(indent + node.getNodeId() + "-" + node.getNodeName() + " " + extinctMarker);

        // Çocuk düğümleri yazdırma
        for (Node child : node.getChildren()) {
            printNode(child, level + 1); // Çocukları bir seviye içeri yazdır
        }
    }

    public void NodeDisplay(int key)//node'u ekrana yazdırma
    {
        Node node = nodeTable.get(key);
        if (node == null) { System.out.println("Node not found: " + key); return; }
        System.out.println("Id: "+node.getNodeId());
        String temp_name=node.getNodeName().replace(" ", "_");
        System.out.println("Name: "+node.getNodeName());
        System.out.println("Child count: "+node.getChildren().size());
        if(node.isLeafNode())
        {
            System.out.println("Leaf node: yes");
        }
        else
        {
            System.out.println("Leaf node: no");
        }
        if(node.getTolorgLink().equals("1"))
        {
            System.out.println("Link: http://tolweb.org/"+temp_name+"/"+node.getNodeId());
        }
        if(node.getExtinct()==1)
        {
            System.out.println("Extinct: yes");
        }
        else
        {
            System.out.println("Extinct: no");
        }
        if(node.getConfidence()==0)
        {
            System.out.println("Confidence: no");
        }
        else
        {
            System.out.println("Confidence: yes");
        }
        if(node.getPhylesis().equals("0"))
        {
            System.out.println("Phylesis: no");
        }
        else
        {
            System.out.println("Phylesis: yes");
        }

    }
}
