package treeoflife;

import java.util.Hashtable;
import java.util.List;

public interface TreeInterface {

    // Ağacı kurmak için source_id ve target_id'leri kullanarak ilişkileri işleme
    void buildTreeFromRelations(String relationsFilePath);

    // Ağacı pre-order sırasıyla dosyaya kaydetme
    void savePreOrderToFile(String filePath);

    // Belirtilen nodeId ile subtree'i yazdırma
    void printSubtree(int nodeId);

    // Belirtilen nodeId ile atalarını yazdırma
    void printAncestorPath(int nodeId);

    // İki düğüm arasında en yakın ortak atayı bulma
    Node findCommonAncestor(int id1, int id2);

    // En uzun evrimsel yolu/yolları bulma
    List<List<Node>> findLongestEvolutionaryPaths();

    // Ağacın yüksekliğini hesaplama
    int calculateHeight();

    // Ağacın genişliğini hesaplama
    int calculateLeafCount(Hashtable<Integer, Node> nodeTable);

    // Ağacın derecesini hesaplama
    int calculateDegree();

    // Ağacı yazdırma
    void printTree();

    // Belirtilen node hakkında bilgi gösterme
    void NodeDisplay(int key);

}
