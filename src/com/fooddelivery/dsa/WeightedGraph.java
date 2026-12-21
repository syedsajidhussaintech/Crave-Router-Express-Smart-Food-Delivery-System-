package com.fooddelivery.dsa;

/**
 * Manually implemented Weighted Undirected Graph (Adjacency List) with Dijkstra's Shortest Path
 * Algorithm using our manual CustomPriorityQueue and CustomHashMap.
 * Supports dynamic edge blocking (road closures / heavy traffic simulation) for live route re-planning.
 */
public class WeightedGraph {
    public static class Vertex {
        public final String id;
        public final String label;
        public final String type; // "RESTAURANT", "HUB", "ZONE"
        public final double x;    // Normalized 0..1 map coordinate
        public final double y;    // Normalized 0..1 map coordinate

        public Vertex(String id, String label, String type, double x, double y) {
            this.id = id;
            this.label = label;
            this.type = type;
            this.x = x;
            this.y = y;
        }
    }

    public static class Edge {
        public final String fromId;
        public final String toId;
        public final double distanceKm;
        public final int baseMinutes;
        public boolean blocked;

        public Edge(String fromId, String toId, double distanceKm, int baseMinutes) {
            this.fromId = fromId;
            this.toId = toId;
            this.distanceKm = distanceKm;
            this.baseMinutes = baseMinutes;
            this.blocked = false;
        }
    }

    public static class ShortestPathResult {
        public final boolean reachable;
        public final CustomArrayList<Vertex> path;
        public final double totalDistanceKm;
        public final int estimatedMinutes;
        public final CustomArrayList<String> algorithmSteps;

        public ShortestPathResult(boolean reachable, CustomArrayList<Vertex> path,
                                  double totalDistanceKm, int estimatedMinutes,
                                  CustomArrayList<String> algorithmSteps) {
            this.reachable = reachable;
            this.path = path;
            this.totalDistanceKm = totalDistanceKm;
            this.estimatedMinutes = estimatedMinutes;
            this.algorithmSteps = algorithmSteps;
        }
    }

    private static class DijkstraState {
        final String vertexId;
        final double dist;

        DijkstraState(String vertexId, double dist) {
            this.vertexId = vertexId;
            this.dist = dist;
        }
    }

    private final CustomHashMap<String, Vertex> vertices = new CustomHashMap<>();
    private final CustomArrayList<Vertex> vertexOrder = new CustomArrayList<>();
    private final CustomHashMap<String, CustomArrayList<Edge>> adjacency = new CustomHashMap<>();
    private final CustomArrayList<Edge> uniqueEdges = new CustomArrayList<>();

    public void addVertex(Vertex v) {
        if (!vertices.containsKey(v.id)) {
            vertices.put(v.id, v);
            vertexOrder.add(v);
            adjacency.put(v.id, new CustomArrayList<>());
        }
    }

    public void addUndirectedEdge(String idA, String idB, double distanceKm, int baseMinutes) {
        if (!vertices.containsKey(idA) || !vertices.containsKey(idB)) {
            return;
        }
        Edge forward = new Edge(idA, idB, distanceKm, baseMinutes);
        Edge backward = new Edge(idB, idA, distanceKm, baseMinutes);
        adjacency.get(idA).add(forward);
        adjacency.get(idB).add(backward);
        uniqueEdges.add(forward);
    }

    public boolean setEdgeBlocked(String idA, String idB, boolean blocked) {
        boolean updated = false;
        CustomArrayList<Edge> listA = adjacency.get(idA);
        if (listA != null) {
            for (int i = 0; i < listA.size(); i++) {
                Edge e = listA.get(i);
                if (e.toId.equals(idB)) {
                    e.blocked = blocked;
                    updated = true;
                }
            }
        }
        CustomArrayList<Edge> listB = adjacency.get(idB);
        if (listB != null) {
            for (int i = 0; i < listB.size(); i++) {
                Edge e = listB.get(i);
                if (e.toId.equals(idA)) {
                    e.blocked = blocked;
                    updated = true;
                }
            }
        }
        for (int i = 0; i < uniqueEdges.size(); i++) {
            Edge e = uniqueEdges.get(i);
            if ((e.fromId.equals(idA) && e.toId.equals(idB))
                    || (e.fromId.equals(idB) && e.toId.equals(idA))) {
                e.blocked = blocked;
            }
        }
        return updated;
    }

    public Vertex getVertex(String id) {
        return vertices.get(id);
    }

    public CustomArrayList<Vertex> getAllVertices() {
        return vertexOrder;
    }

    public CustomArrayList<Edge> getUniqueEdges() {
        return uniqueEdges;
    }

    public CustomArrayList<Edge> getNeighbors(String id) {
        CustomArrayList<Edge> list = adjacency.get(id);
        return list == null ? new CustomArrayList<>() : list;
    }

    /**
     * Computes shortest delivery route from startId to targetId using Dijkstra's Algorithm.
     * Minimizes distance (km) while accumulating travel time (minutes).
     */
    public ShortestPathResult findShortestPath(String startId, String targetId) {
        CustomArrayList<String> steps = new CustomArrayList<>();
        if (!vertices.containsKey(startId) || !vertices.containsKey(targetId)) {
            steps.add("Invalid origin or destination node.");
            return new ShortestPathResult(false, new CustomArrayList<>(), 0.0, 0, steps);
        }

        CustomHashMap<String, Double> dist = new CustomHashMap<>();
        CustomHashMap<String, Integer> mins = new CustomHashMap<>();
        CustomHashMap<String, String> prev = new CustomHashMap<>();
        CustomHashMap<String, Boolean> visited = new CustomHashMap<>();

        for (int i = 0; i < vertexOrder.size(); i++) {
            String vid = vertexOrder.get(i).id;
            dist.put(vid, Double.POSITIVE_INFINITY);
            mins.put(vid, Integer.MAX_VALUE);
            visited.put(vid, Boolean.FALSE);
        }

        dist.put(startId, 0.0);
        mins.put(startId, 0);

        CustomPriorityQueue<DijkstraState> pq = new CustomPriorityQueue<>(
                (a, b) -> Double.compare(a.dist, b.dist)
        );
        pq.insert(new DijkstraState(startId, 0.0));
        steps.add("Init Dijkstra from [" + vertices.get(startId).label + "] -> ["
                + vertices.get(targetId).label + "]");

        while (!pq.isEmpty()) {
            DijkstraState current = pq.extractTop();
            String u = current.vertexId;
            if (Boolean.TRUE.equals(visited.get(u))) {
                continue;
            }
            visited.put(u, Boolean.TRUE);
            steps.add(String.format("Visit %-22s (best dist = %.1f km, %d min)",
                    vertices.get(u).label, dist.get(u), mins.get(u)));

            if (u.equals(targetId)) {
                steps.add("Destination reached with optimal distance.");
                break;
            }

            CustomArrayList<Edge> edges = adjacency.get(u);
            if (edges == null) {
                continue;
            }
            for (int i = 0; i < edges.size(); i++) {
                Edge edge = edges.get(i);
                if (edge.blocked) {
                    continue;
                }
                String v = edge.toId;
                if (Boolean.TRUE.equals(visited.get(v))) {
                    continue;
                }
                double candidateDist = dist.get(u) + edge.distanceKm;
                if (candidateDist < dist.get(v)) {
                    dist.put(v, candidateDist);
                    mins.put(v, mins.get(u) + edge.baseMinutes);
                    prev.put(v, u);
                    pq.insert(new DijkstraState(v, candidateDist));
                    steps.add(String.format("  Relax -> %-20s = %.1f km",
                            vertices.get(v).label, candidateDist));
                }
            }
        }

        double finalDist = dist.get(targetId);
        if (Double.isInfinite(finalDist)) {
            steps.add("No open route found (roads blocked).");
            return new ShortestPathResult(false, new CustomArrayList<>(), 0.0, 0, steps);
        }

        // Reconstruct path backwards using a manual CustomStack
        CustomStack<Vertex> reverseStack = new CustomStack<>();
        String crawl = targetId;
        while (crawl != null) {
            reverseStack.push(vertices.get(crawl));
            crawl = prev.get(crawl);
        }
        CustomArrayList<Vertex> path = new CustomArrayList<>();
        while (!reverseStack.isEmpty()) {
            path.add(reverseStack.pop());
        }

        return new ShortestPathResult(true, path, finalDist, mins.get(targetId), steps);
    }
}
