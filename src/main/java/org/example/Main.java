package org.example;

import java.util.*;

import entity.Graph;
import entity.Node;

public class Main {


    public static Graph buildDisconnectedGraph() {
        Graph graph = new Graph();

        // Nodes
        Node r = new Node("R");
        Node c = new Node("C");
        Node l = new Node("L");
        Node d = new Node("D");
        Node jh = new Node("JH");
        Node e = new Node("E");
        Node j = new Node("J");

        // Relate nodes
        graph.addNode(r, List.of(c));
        graph.addNode(c, List.of(r, l));
        graph.addNode(l, List.of(c, d));
        graph.addNode(d, List.of(l, jh, e));
        graph.addNode(jh, List.of(e, j, d));
        graph.addNode(e, List.of(jh, j, d));
        graph.addNode(j, List.of(e, jh));

        return graph;
    }

    public static Graph buildGraph() {
        Graph graph = new Graph();

        // Nodes
        Node r = new Node("R");
        Node c = new Node("C");
        Node l = new Node("L");
        Node jh = new Node("JH");
        Node e = new Node("E");
        Node j = new Node("J");

        // Relate nodes
        graph.addNode(r, List.of(c));
        graph.addNode(c, List.of(r, l));
        graph.addNode(l, List.of(c));
        graph.addNode(jh, List.of(e, j));
        graph.addNode(e, List.of(jh, j));
        graph.addNode(j, List.of(e, jh));

        return graph;
    }

    public static List<Node> findPathThroughSelected(Graph graph, Set<Node> extremes, Set<Node> selectedNodes) {
        if (extremes.size() < 2) return new ArrayList<>(extremes);

        Iterator<Node> it = extremes.iterator();
        Node start = it.next();
        Node end = it.next();

        List<Node> path = bfsShortestPath(graph, start, end);

        for (Node sel : selectedNodes) {
            assert path != null;
            if (!path.contains(sel)) {
                List<Node> extraPath1 = bfsShortestPath(graph, start, sel);
                List<Node> extraPath2 = bfsShortestPath(graph, sel, end);

                if (extraPath1 != null && extraPath2 != null) {
                    List<Node> combined = new ArrayList<>(extraPath1);
                    combined.addAll(extraPath2.subList(1, extraPath2.size()));
                    path = combined;
                }
            }
        }

        return path;
    }


    public static List<Node> bfsShortestPath(Graph graph, Node start, Node end) {
        Map<Node, Node> parent = new HashMap<>();
        Queue<Node> queue = new LinkedList<>();
        Set<Node> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);
        parent.put(start, null);

        while (!queue.isEmpty()) {
            Node curr = queue.poll();
            if (curr.equals(end)) {
                List<Node> path = new LinkedList<>();
                for (Node at = end; at != null; at = parent.get(at)) {
                    path.add(0, at);
                }
                return path;
            }
            for (Node neigh : graph.getAdjacencyList().getOrDefault(curr, List.of())) {
                if (!visited.contains(neigh)) {
                    visited.add(neigh);
                    parent.put(neigh, curr);
                    queue.add(neigh);
                }
            }
        }
        return null;
    }


    public static List<Set<Node>> findFarthestExtremesByComponent(Graph graph, Set<Node> selectedNodes) {
        List<Set<Node>> result = new ArrayList<>();
        Set<Node> visited = new HashSet<>();
        Map<Node, List<Node>> adj = graph.getAdjacencyList();

        for (Node start : selectedNodes) {
            if (!visited.contains(start)) {
                Set<Node> component = new HashSet<>();
                Queue<Node> queue = new LinkedList<>();
                queue.add(start);
                visited.add(start);

                while (!queue.isEmpty()) {
                    Node curr = queue.poll();
                    if (selectedNodes.contains(curr)) {
                        component.add(curr);
                    }
                    for (Node neigh : adj.getOrDefault(curr, List.of())) {
                        if (!visited.contains(neigh)) {
                            visited.add(neigh);
                            queue.add(neigh);
                        }
                    }
                }

                if (component.size() == 1) {
                    result.add(component);
                } else if (!component.isEmpty()) {
                    result.add(findFarthestExtremes(graph, component));
                }
            }
        }
        return result;
    }

    public static Set<Node> findFarthestExtremes(Graph graph, Set<Node> selectedNodes) {
        Map<Node, List<Node>> adj = graph.getAdjacencyList();
        Node farthestA = null;
        Node farthestB = null;
        int maxDistance = -1;

        for (Node start : selectedNodes) {
            Map<Node, Integer> dist = new HashMap<>();
            Queue<Node> queue = new LinkedList<>();
            dist.put(start, 0);
            queue.add(start);

            while (!queue.isEmpty()) {
                Node curr = queue.poll();
                for (Node neigh : adj.getOrDefault(curr, List.of())) {
                    if (!dist.containsKey(neigh)) {
                        dist.put(neigh, dist.get(curr) + 1);
                        queue.add(neigh);
                    }
                }
            }

            for (Node target : selectedNodes) {
                if (!target.equals(start) && dist.containsKey(target)) {
                    int d = dist.get(target);
                    if (d > maxDistance) {
                        maxDistance = d;
                        farthestA = start;
                        farthestB = target;
                    }
                }
            }
        }

        Set<Node> extremes = new HashSet<>();
        if (farthestA != null) {
            extremes.add(farthestA);
            extremes.add(farthestB);
        }
        return extremes;
    }


    public static void main(String[] args) {
        Graph graph = buildDisconnectedGraph();

        Node r = graph.getNodeByName("R");
        Node l = graph.getNodeByName("L");
        Node e = graph.getNodeByName("E");
        Node jh = graph.getNodeByName("JH");

        Set<Node> selected = Set.of(r,l,e, jh);

        List<Set<Node>> extremesByComponent = findFarthestExtremesByComponent(graph, selected);

        for (Set<Node> extremes : extremesByComponent) {
            List<Node> pathComponent = findPathThroughSelected(graph, extremes, selected);
            pathComponent.forEach(node -> System.out.print(node.getName() + " "));
        }
    }

}