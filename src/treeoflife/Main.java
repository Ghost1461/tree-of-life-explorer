package treeoflife;

import java.nio.file.Path;
import java.nio.file.Files;
import java.util.Hashtable;
import java.util.List;
import java.util.Scanner;

public class Main {

    //Hash_table ve tree'i önceden tanımlama
    private static Hashtable<Integer, Node> hash_table;
    private static GeneralTree tree;
    private static Path dataDir;

    public static void main(String[] args) {

                dataDir = Path.of(args.length > 0 ? args[0] : "data");
                Scanner scanner = new Scanner(System.in);

                //Menü seçimi
                while (true) {
                    System.out.println("\n=== Tree Functions Menu ===");
                    System.out.println("1. Load dataset");
                    System.out.println("2. Search for species");
                    System.out.println("3. Traverse the tree");
                    System.out.println("4. Print the subtree of a given species in pre-order");
                    System.out.println("5. Print the ancestor path of the given species");
                    System.out.println("6. Find the most recent common ancestor of the given two species");
                    System.out.println("7. Calculate the height, degree and breadth of the tree.");
                    System.out.println("8. Print the longest evolutionary path or paths.");
                    System.out.println("0. Exit");
                    System.out.print("Make your choice: ");

                    if (!scanner.hasNext()) return;
                    if (!scanner.hasNextInt()) { scanner.nextLine(); System.out.println("Enter a menu number."); continue; }
                    int choice = scanner.nextInt();
                    scanner.nextLine(); // Satır sonunu temizle

                    if (tree == null && choice >= 2 && choice <= 8) {
                        System.out.println("Load the dataset first.");
                        continue;
                    }
                    switch (choice) {
                        case 1:
                            loadData();
                            break;
                        case 2:
                            searchNode(scanner, tree);
                            break;
                        case 3:
                            savePreOrderToFile(tree);
                            break;
                        case 4:
                            printSubtree(scanner, tree);
                            break;
                        case 5:
                            printAncestorPath(scanner, tree);
                            break;
                        case 6:
                            findCommonAncestor(scanner, tree);
                            break;
                        case 7:
                                calculateTreeMetrics(tree);
                            break;
                        case 8:
                                printLongestEvolutionaryPaths(tree);
                            break;
                        case 0:
                            System.out.println("Signing out...");
                            scanner.close();
                            return;
                        default:
                            System.out.println("Invalid selection. Please try again.");
                    }
                }
            }

            //Dataları hash_table'e ve tree'e ekleme
            private static void loadData()
            {
                Path nodes = dataDir.resolve("treeoflife_nodes.csv");
                Path links = dataDir.resolve("treeoflife_links.csv");
                if (!Files.isRegularFile(nodes) || !Files.isRegularFile(links)) {
                    System.err.println("Missing dataset files in " + dataDir);
                    return;
                }
                try {
                    HashLoader hashLoader = new HashLoader();
                    Hashtable<Integer, Node> loaded = hashLoader.loadDataFromCSV(nodes.toString());
                    GeneralTree newTree = new GeneralTree(loaded);
                    newTree.buildTreeFromRelations(links.toString());
                    hash_table = loaded;
                    tree = newTree;
                    System.out.println("The data was loaded and the tree was created. Nodes: " + loaded.size());
                } catch (RuntimeException e) {
                    System.err.println("Dataset load failed: " + e.getMessage());
                }
            }

            //Pre-order sırasıyla dosyaya kaydetme
            private static void savePreOrderToFile(GeneralTree tree) {
                tree.savePreOrderToFile("pre-order.txt");
            }

            //Girilen node'inin subtree'sini yazdırma
            private static void printSubtree(Scanner scanner, GeneralTree tree) {
                System.out.print("Enter the ID of the species: ");
                int id = scanner.nextInt();
                tree.printSubtree(id);
            }

            //Girilen id'deki nodu'un bilgilerini getirme
            private static void searchNode(Scanner scanner, GeneralTree tree) {
                System.out.print("Enter the species ID to search for: ");
                int id = scanner.nextInt();
                tree.NodeDisplay(id);
            }

            //Girilen id'deki nodun atalarını yazdırma
            private static void printAncestorPath(Scanner scanner, GeneralTree tree) {
                System.out.print("Enter the ID of the species: ");
                int id = scanner.nextInt();
                tree.printAncestorPath(id);
            }

            //İki node arasında en yakın ortak atayı bulma
            private static void findCommonAncestor(Scanner scanner, GeneralTree tree) {
                System.out.print("Enter the ID of the first species: ");
                int id1 = scanner.nextInt();
                System.out.print("Enter the ID of the second species: ");
                int id2 = scanner.nextInt();

                Node commonAncestor = tree.findCommonAncestor(id1, id2);
                if (commonAncestor != null) {
                    System.out.println("The most recent common ancestor of "+id1+" and "+id2+" is "+commonAncestor.getNodeName()+" (ID: "+commonAncestor.getNodeId()+")");
                } else {
                    System.out.println("No common ancestor found.");
                }
            }

            //Tree'deki en uzun yolu/yolları bulma
            private static void printLongestEvolutionaryPaths(GeneralTree tree) {
                List<List<Node>> paths = tree.findLongestEvolutionaryPaths();
                System.out.println("Longest evolutionary path(s):");
                for (List<Node> path : paths) {
                    for (Node node : path) {
                        System.out.print(node.getNodeName() + " -> ");
                    }
                    System.out.println("End");
                }
            }


            //Tree'nin yüksekliğini, genişliğini ve derecesini hesaplama
            private static void calculateTreeMetrics(GeneralTree tree) {
                System.out.println("Tree's height: " + tree.calculateHeight());
                System.out.println("Dataset leaf flags: " + tree.calculateLeafCount(hash_table));
                System.out.println("Structural leaf count: " + hash_table.values().stream().filter(n -> n.getChildren().isEmpty()).count());
                System.out.println("Maximum degree of a node in the tree.: " + tree.calculateDegree());
            }
        }



