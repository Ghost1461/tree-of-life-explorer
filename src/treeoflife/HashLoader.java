package treeoflife;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Hashtable;
import java.util.ArrayList;
import java.util.List;

public class HashLoader {

    public Hashtable<Integer, Node> loadDataFromCSV(String filePath) {//CSV dosyasını okuyup dataları hashtable'e ekleme
        Hashtable<Integer, Node> dataTable = new Hashtable<>();
        BufferedReader reader = null;

        try {
            reader = new BufferedReader(new FileReader(filePath));
            String line;

            reader.readLine(); // Başlık satırını atlayalım

            int lineNumber = 0;  // Satır numarasını takip etme
            while ((line = reader.readLine()) != null) {
                // Satır boşsa ya da sadece boşluklardan oluşuyorsa atla
                if (line.trim().isEmpty()) {
                    continue;
                }



                // Satırı parçalara ayırma
                String[] parts = parseCSVLine(line);

                // Satırın geçerli bir formatta olduğundan emin olalım (en az 8 sütun)
                if (parts.length >= 8) {
                    String nodeId = parts[0].trim();
                    String nodeName = parts[1].trim();
                    String childNodes = parts[2].trim();
                    boolean isLeafNode;
                    if (parts[3].trim().equals("1"))
                    {
                        isLeafNode = true;
                    }
                    else
                    {
                        isLeafNode = false;
                    }
                    String tolorgLink = parts[4].trim();
                    double isExtinct = Double.parseDouble(parts[5].trim());
                    double confidence = Double.parseDouble(parts[6].trim());
                    String phylesis = parts.length > 7 ? (parts[7] != null ? parts[7].trim() : "") : "";

                    // Node oluştur ve Hashtable'a ekle
                    Node node = new Node(nodeId, nodeName, childNodes, isLeafNode, tolorgLink, isExtinct, confidence, phylesis);
                    if (dataTable.putIfAbsent(Integer.valueOf(nodeId), node) != null) throw new IllegalArgumentException("Duplicate node ID: " + nodeId);//datalar artık hashtable'da
                } else {
                    throw new IllegalArgumentException("Invalid node row: " + line);
                }
                lineNumber++;

                // Satır numarasını yazdırarak, verileri kontrol etme
                //System.out.println("Satır " + lineNumber + ": " + line);
            }
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        } finally {
            try {
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                System.err.println("Dosya kapama hatası: " + e.getMessage());
            }
        }

        return dataTable;
    }



    // Çift tırnak içindeki veriyi düzgün şekilde almak için bir fonksiyon
    private String[] parseCSVLine(String line) {
        List<String> parts = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                parts.add(field.toString());
                field.setLength(0);
            } else {
                field.append(c);
            }
        }
        if (quoted) throw new IllegalArgumentException("Unclosed quoted field");
        parts.add(field.toString());
        return parts.toArray(new String[0]);
    }
}
