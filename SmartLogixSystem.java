import java.util.*;

// =========================================================================
// MODEL CLASSES
// =========================================================================

class Shipment {
    int id;
    String productDescription;
    int weight;
    int urgencyScore; // 1 (Standard) to 5 (Express/Urgent)

    public Shipment(int id, String productDescription, int weight, int urgencyScore) {
        this.id = id;
        this.productDescription = productDescription;
        this.weight = weight;
        this.urgencyScore = urgencyScore;
    }

    @Override
    public String toString() {
        return "Shipment[ID=" + id + ", Desc='" + productDescription + "', Weight=" + weight + "kg, Urgency=" + urgencyScore + "]";
    }
}

class CargoItem {
    String name;
    int weight;
    int profitValue;

    public CargoItem(String name, int weight, int profitValue) {
        this.name = name;
        this.weight = weight;
        this.profitValue = profitValue;
    }
}

// =========================================================================
// MODULE 1 (M1 - CO1): TREES & BALANCED SEARCH STRUCTURES (AVL Tree)
// Feature: Balanced shipment records indexed by ShipmentID
// =========================================================================

class AVLNode {
    Shipment shipment;
    int height;
    AVLNode left, right;

    AVLNode(Shipment shipment) {
        this.shipment = shipment;
        this.height = 1;
    }
}

class ShipmentAVLTree {
    private AVLNode root;

    private int height(AVLNode node) {
        return node == null ? 0 : node.height;
    }

    private int getBalance(AVLNode node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private AVLNode rightRotate(AVLNode y) {
        AVLNode x = y.left;
        AVLNode T2 = x.right;
        x.right = y;
        y.left = T2;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        return x;
    }

    private AVLNode leftRotate(AVLNode x) {
        AVLNode y = x.right;
        AVLNode T2 = y.left;
        y.left = x;
        x.right = T2;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        return y;
    }

    public void insert(Shipment shipment) {
        root = insertRec(root, shipment);
    }

    private AVLNode insertRec(AVLNode node, Shipment shipment) {
        if (node == null) return new AVLNode(shipment);

        if (shipment.id < node.shipment.id)
            node.left = insertRec(node.left, shipment);
        else if (shipment.id > node.shipment.id)
            node.right = insertRec(node.right, shipment);
        else 
            return node; // Duplicate IDs ignored

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);

        if (balance > 1 && shipment.id < node.left.shipment.id) return rightRotate(node);
        if (balance < -1 && shipment.id > node.right.shipment.id) return leftRotate(node);
        if (balance > 1 && shipment.id > node.left.shipment.id) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        if (balance < -1 && shipment.id < node.right.shipment.id) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }

    public Shipment search(int shipmentId) {
        return searchRec(root, shipmentId);
    }

    private Shipment searchRec(AVLNode node, int id) {
        if (node == null) return null;
        if (node.shipment.id == id) return node.shipment;
        return id < node.shipment.id ? searchRec(node.left, id) : searchRec(node.right, id);
    }

    public void inorderTraversal() {
        inorderRec(root);
    }

    private void inorderRec(AVLNode node) {
        if (node != null) {
            inorderRec(node.left);
            System.out.println("  " + node.shipment);
            inorderRec(node.right);
        }
    }
}

// =========================================================================
// MODULE 2 (M2 - CO2): MULTIWAY TREES & RANGE QUERY STRUCTURES (Segment Tree)
// Feature: Tracking delivery volume trends across time intervals
// =========================================================================

class DeliveryVolumeSegmentTree {
    int[] tree;
    int n;

    public DeliveryVolumeSegmentTree(int[] dailyVolume) {
        this.n = dailyVolume.length;
        this.tree = new int[4 * n];
        build(dailyVolume, 0, 0, n - 1);
    }

    private void build(int[] arr, int node, int start, int end) {
        if (start == end) {
            tree[node] = arr[start];
            return;
        }
        int mid = start + (end - start) / 2;
        build(arr, 2 * node + 1, start, mid);
        build(arr, 2 * node + 2, mid + 1, end);
        tree[node] = tree[2 * node + 1] + tree[2 * node + 2];
    }

    public int queryRange(int L, int R) {
        if (L < 0 || R >= n || L > R) return 0;
        return queryRec(0, 0, n - 1, L, R);
    }

    private int queryRec(int node, int start, int end, int L, int R) {
        if (R < start || end < L) return 0; 
        if (L <= start && end <= R) return tree[node]; 

        int mid = start + (end - start) / 2;
        int leftSum = queryRec(2 * node + 1, start, mid, L, R);
        int rightSum = queryRec(2 * node + 2, mid + 1, end, L, R);
        return leftSum + rightSum;
    }
}

// =========================================================================
// MODULE 3 (M3 - CO3): GRAPH ALGORITHMS FOR LOGISTICS NETWORKS
// Feature: Mapping warehouse/city networks, path checks, and routing loops
// =========================================================================

class LogisticsNetwork {
    private Map<String, List<String>> adjList = new HashMap<>();

    public void addHub(String hubName) {
        adjList.putIfAbsent(hubName, new ArrayList<>());
    }

    public void addRoute(String from, String to) {
        addHub(from);
        addHub(to);
        adjList.get(from).add(to);
    }

    public boolean isConnected(String start, String end) {
        if (!adjList.containsKey(start) || !adjList.containsKey(end)) return false;
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            String curr = queue.poll();
            if (curr.equals(end)) return true;
            for (String neighbor : adjList.getOrDefault(curr, new ArrayList<>())) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
        return false;
    }

    public boolean detectRoutingLoop() {
        Set<String> visited = new HashSet<>();
        Set<String> recStack = new HashSet<>();
        for (String node : adjList.keySet()) {
            if (dfsLoopCheck(node, visited, recStack)) return true;
        }
        return false;
    }

    private boolean dfsLoopCheck(String node, Set<String> visited, Set<String> recStack) {
        if (recStack.contains(node)) return true;
        if (visited.contains(node)) return false;

        visited.add(node);
        recStack.add(node);

        for (String neighbor : adjList.getOrDefault(node, new ArrayList<>())) {
            if (dfsLoopCheck(neighbor, visited, recStack)) return true;
        }
        recStack.remove(node);
        return false;
    }
}

// =========================================================================
// MODULE 4 (M4 - CO4): SHORTEST PATH OPTIMIZATION (Dijkstra's)
// Feature: Finding fastest delivery paths between transit points
// =========================================================================

class FreightRouter {
    static class Edge {
        int target, travelTime;
        Edge(int target, int travelTime) {
            this.target = target;
            this.travelTime = travelTime;
        }
    }

    public static int findFastestRoute(Map<Integer, List<Edge>> graph, int source, int destination) {
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        Map<Integer, Integer> travelTimes = new HashMap<>();
        
        pq.add(new int[]{source, 0});
        travelTimes.put(source, 0);

        while (!pq.isEmpty()) {
            int[] current = pq.poll();
            int u = current[0];
            int time = current[1];

            if (u == destination) return time;
            if (time > travelTimes.getOrDefault(u, Integer.MAX_VALUE)) continue;

            for (Edge edge : graph.getOrDefault(u, new ArrayList<>())) {
                int v = edge.target;
                int newTime = time + edge.travelTime;
                if (newTime < travelTimes.getOrDefault(v, Integer.MAX_VALUE)) {
                    travelTimes.put(v, newTime);
                    pq.add(new int[]{v, newTime});
                }
            }
        }
        return -1; 
    }
}

// =========================================================================
// MODULE 5 (M5 - CO5): ADVANCED SORTING & DATA RANKING (Max-Heap Queue)
// Feature: Priority queue for sorting and dispatching urgent cargo shipments
// =========================================================================

class UrgentShipmentDispatcher {
    private PriorityQueue<Shipment> priorityQueue = new PriorityQueue<>((s1, s2) -> s2.urgencyScore - s1.urgencyScore);

    public void addShipment(Shipment s) {
        priorityQueue.add(s);
    }

    public Shipment dispatchNext() {
        return priorityQueue.poll();
    }

    public boolean isEmpty() {
        return priorityQueue.isEmpty();
    }
}

// =========================================================================
// MODULE 6 (M6 - CO6): GREEDY ALGORITHMS & DYNAMIC PROGRAMMING (0/1 Knapsack)
// Feature: Optimizing cargo capacity profiles under strict vehicle weight limits
// =========================================================================

class CargoLoadOptimizer {
    public static int maximizeProfit(List<CargoItem> manifest, int capacity) {
        int n = manifest.size();
        int[][] dp = new int[n + 1][capacity + 1];

        for (int i = 1; i <= n; i++) {
            CargoItem item = manifest.get(i - 1);
            for (int w = 1; w <= capacity; w++) {
                if (item.weight <= w) {
                    dp[i][w] = Math.max(item.profitValue + dp[i - 1][w - item.weight], dp[i - 1][w]);
                } else {
                    dp[i][w] = dp[i - 1][w];
                }
            }
        }
        return dp[n][capacity]; 
    }
}

// =========================================================================
// SMARTLOGIX INTERACTIVE MAIN SYSTEM CONTROLLER
// =========================================================================

public class SmartLogixSystem {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        // Persistent Sub-systems
        ShipmentAVLTree avlTree = new ShipmentAVLTree();
        LogisticsNetwork network = new LogisticsNetwork();
        UrgentShipmentDispatcher dispatcher = new UrgentShipmentDispatcher();

        System.out.println("==================================================================");
        System.out.println("     WELCOME TO THE SMARTLOGIX MANAGEMENT INTERACTIVE SYSTEM       ");
        System.out.println("==================================================================");

        while (true) {
            System.out.println("\n--- MAIN CONTROL PANEL ---");
            System.out.println("1. [M1-CO1] Manage Shipment Records Database (AVL Tree)");
            System.out.println("2. [M2-CO2] Run Delivery Volume Analytics (Segment Tree Range Query)");
            System.out.println("3. [M3-CO3] Verify Supply Chain Hub Connections & Loops (Graphs)");
            System.out.println("4. [M4-CO4] Optimize Freight Logistics Delivery Routes (Dijkstra)");
            System.out.println("5. [M5-CO5] Priority Cargo Processing & Dispatch Desk (Max-Heap)");
            System.out.println("6. [M6-CO6] Optimize Cargo Load Value Placement (0/1 DP Knapsack)");
            System.out.println("7. Shut Down System Application");
            System.out.print("Select a choice (1-7): ");

            int choice = scanner.nextInt();
            scanner.nextLine(); 

            switch (choice) {
                case 1:
                    System.out.println("\n--- [M1-CO1] AVL SHIPMENT DATABASE MANAGER ---");
                    System.out.println("1. Add Shipment Record");
                    System.out.println("2. Search Shipment by ID");
                    System.out.println("3. Run Full Inventory Audit Print (Inorder Traversal)");
                    System.out.print("Choose action: ");
                    int avlChoice = scanner.nextInt();
                    if (avlChoice == 1) {
                        System.out.print("Enter Shipment ID (Integer): ");
                        int id = scanner.nextInt();
                        scanner.nextLine();
                        System.out.print("Enter Product Description: ");
                        String desc = scanner.nextLine();
                        System.out.print("Enter Package Weight (kg): ");
                        int weight = scanner.nextInt();
                        System.out.print("Enter Logistics Urgency Score (1-5): ");
                        int urg = scanner.nextInt();
                        avlTree.insert(new Shipment(id, desc, weight, urg));
                        System.out.println("Shipment indexed and dynamically balanced via AVL logic structures.");
                    } else if (avlChoice == 2) {
                        System.out.print("Enter Shipment ID to locate: ");
                        int searchId = scanner.nextInt();
                        Shipment s = avlTree.search(searchId);
                        if (s != null) System.out.println("Record Found -> " + s);
                        else System.out.println("Error: Shipment ID not located inside inventory registers.");
                    } else if (avlChoice == 3) {
                        System.out.println("Auditing Inorder Sequence Index Inventory Layout:");
                        avlTree.inorderTraversal();
                    }
                    break;

                case 2:
                    System.out.println("\n--- [M2-CO2] DELIVERY VOLUME INTERVAL MONITOR ---");
                    System.out.print("Enter number of distribution timeline days to chart: ");
                    int totalDays = scanner.nextInt();
                    int[] rawTimeline = new int[totalDays];
                    for (int i = 0; i < totalDays; i++) {
                        System.out.print("  Enter total delivery volumes processed on Day [" + i + "]: ");
                        rawTimeline[i] = scanner.nextInt();
                    }
                    DeliveryVolumeSegmentTree segTree = new DeliveryVolumeSegmentTree(rawTimeline);
                    System.out.println("Segment Tree tracking array tree compiled.");
                    System.out.print("Enter Start Day Index range (L): ");
                    int L = scanner.nextInt();
                    System.out.print("Enter End Day Index range (R): ");
                    int R = scanner.nextInt();
                    System.out.println("Aggregated interval shipping yield: " + segTree.queryRange(L, R) + " completed deliveries.");
                    break;

                case 3:
                    System.out.println("\n--- [M3-CO3] GLOBAL SUPPLY CHAIN HUB NETWORKS ---");
                    System.out.println("1. Establish Node Connection Between Two Storage Hubs");
                    System.out.println("2. Validate Reachable Path Access Options (BFS)");
                    System.out.println("3. Run Cyclic Freight Circular Routing Assessment (DFS)");
                    System.out.print("Select action setting: ");
                    int graphChoice = scanner.nextInt();
                    scanner.nextLine();
                    if (graphChoice == 1) {
                        System.out.print("Enter Origin Hub Name (e.g., London_Hub): ");
                        String from = scanner.nextLine();
                        System.out.print("Enter Destination Hub Name (e.g., Paris_Hub): ");
                        String to = scanner.nextLine();
                        network.addRoute(from, to);
                        System.out.println("Active freight lane registered successfully.");
                    } else if (graphChoice == 2) {
                        System.out.print("Enter Origin Search Node Hub: ");
                        String from = scanner.nextLine();
                        System.out.print("Enter Target Destination Node Hub: ");
                        String to = scanner.nextLine();
                        System.out.println("Network Reachability Status Result: " + network.isConnected(from, to));
                    } else if (graphChoice == 3) {
                        System.out.println("Analyzing systemic routes for circular loop hazards...");
                        System.out.println("Infinite Routing Cycle Loop Detected: " + network.detectRoutingLoop());
                    }
                    break;

                case 4:
                    System.out.println("\n--- [M4-CO4] CRITICAL FREIGHT ROAD ROUTER ---");
                    System.out.print("Enter total number of transportation junction nodes: ");
                    int nodes = scanner.nextInt();
                    Map<Integer, List<FreightRouter.Edge>> transitMap = new HashMap<>();
                    for (int i = 0; i < nodes; i++) transitMap.put(i, new ArrayList<>());

                    System.out.print("Enter total structural road lanes connecting them: ");
                    int lanes = scanner.nextInt();
                    for (int i = 0; i < lanes; i++) {
                        System.out.println("Transit Pathway Lane Configuration Setup [" + i + "]:");
                        System.out.print("  Source Junction ID (0 to " + (nodes - 1) + "): ");
                        int u = scanner.nextInt();
                        System.out.print("  Target Destination Junction ID: ");
                        int v = scanner.nextInt();
                        System.out.print("  Transit Travel Time Cost (in minutes): ");
                        int time = scanner.nextInt();
                        transitMap.get(u).add(new FreightRouter.Edge(v, time));
                    }
                    System.out.print("Enter Departure Point Source Junction ID: ");
                    int src = scanner.nextInt();
                    System.out.print("Enter Target Destination Node Junction ID: ");
                    int dest = scanner.nextInt();
                    int minTime = FreightRouter.findFastestRoute(transitMap, src, dest);
                    if (minTime != -1) System.out.println("Dijkstra tracking optimization finished! Minimal ETA: " + minTime + " minutes.");
                    else System.out.println("Routing Alert: Targeted transit node is isolated or unreachable.");
                    break;

                case 5:
                    System.out.println("\n--- [M5-CO5] EXPRESS CARGO HEAP PRIORITY DISPATCH DESK ---");
                    System.out.println("1. Queue Item Package for Immediate Intake");
                    System.out.println("2. Release / Dispatch Top Priority Package");
                    System.out.print("Selection choice: ");
                    int dispatchChoice = scanner.nextInt();
                    scanner.nextLine();
                    if (dispatchChoice == 1) {
                        System.out.print("Enter unique tracking package ID: ");
                        int id = scanner.nextInt();
                        scanner.nextLine();
                        System.out.print("Enter content item description tag: ");
                        String desc = scanner.nextLine();
                        System.out.print("Enter Cargo Urgency Level Ranking (1-5 with 5 being Express Emergency): ");
                        int urg = scanner.nextInt();
                        dispatcher.addShipment(new Shipment(id, desc, 0, urg));
                        System.out.println("Package added to the prioritized dispatch pool.");
                    } else if (dispatchChoice == 2) {
                        if (!dispatcher.isEmpty()) {
                            System.out.println("Dispatched Highest Priority Cargo Package: " + dispatcher.dispatchNext());
                        } else {
                            System.out.println("Pool Empty. No urgent packages await shipment.");
                        }
                    }
                    break;

                case 6:
                    System.out.println("\n--- [M6-CO6] FREIGHT CONTAINER CARGO LOAD OPTIMIZER ---");
                    System.out.print("Enter count total of potential cargo payload items available: ");
                    int itemCount = scanner.nextInt();
                    List<CargoItem> manifest = new ArrayList<>();
                    for (int i = 0; i < itemCount; i++) {
                        scanner.nextLine();
                        System.out.print("  Enter Item Name [" + i + "]: ");
                        String name = scanner.nextLine();
                        System.out.print("  Enter weight constraint mass parameters (kg): ");
                        int weight = scanner.nextInt();
                        System.out.print("  Enter market monetary profit valuation yield: ");
                        int value = scanner.nextInt();
                        manifest.add(new CargoItem(name, weight, value));
                    }
                    System.out.print("Enter total container payload storage weight limit capacity limit (kg): ");
                    int capacity = scanner.nextInt();
                    int maxProfit = CargoLoadOptimizer.maximizeProfit(manifest, capacity);
                    System.out.println("0/1 Knapsack DP Matrix mapping routine closed!");
                    System.out.println("Maximized baseline asset value payload composition metric: $" + maxProfit);
                    break;

                case 7:
                    System.out.println("\nFinalizing supply chain configurations. SmartLogix shutting down safely.");
                    scanner.close();
                    System.exit(0);

                default:
                    System.out.println("Invalid selection entry! Please input valid choice integers.");
            }
        }
    }
}
