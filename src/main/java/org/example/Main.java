package org.example;

import java.util.*;

import entity.Graph;
import entity.Node;

public class Main {

    public static Graph buildGraph() {
        Graph graph = new Graph();

        // Nodes
        Node r = new Node("R");
        Node c = new Node("C");
        Node l = new Node("L");
        //Node d = new Node("D");
        Node jh = new Node("JH");
        Node e = new Node("E");
        Node j = new Node("J");

        // Relate nodes
        graph.addNode(r, List.of(c));
        graph.addNode(c, List.of(r, l));
        graph.addNode(l, List.of(c)); //, d

        // graph.addNode(d, List.of(l, jh, e));
        graph.addNode(jh, List.of(e, j)); //, d
        graph.addNode(e, List.of(jh, j)); // , d
        graph.addNode(j, List.of(e, jh));

        return graph;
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
        Graph graph = buildGraph();

        Node r = graph.getNodeByName("R");
        Node l = graph.getNodeByName("L");
        Node e = graph.getNodeByName("E");
        Node jh = graph.getNodeByName("JH");

        Set<Node> selected = Set.of(r,l,e, jh);

        List<Set<Node>> extremesByComponent = findFarthestExtremesByComponent(graph, selected);
        System.out.println("Extremos por componente: " + extremesByComponent);
    }

}