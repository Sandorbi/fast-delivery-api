package com.deliverypath.service;

import com.deliverypath.DTO.PathResponse;
import com.deliverypath.DTO.RoadPath;
import com.deliverypath.exception.RouteNotFoundException;
import com.deliverypath.model.Road;
import com.deliverypath.repository.RoadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class PathService {
    private final RoadRepository roadRepository;

    private Map<String, List<Edge>> buildGraph(List<Road> roads) {
        Map<String, List<Edge>> graph = new HashMap<>();
        for(Road road : roads) {
            String from = road.getFromCity().getName().toLowerCase();
            String to = road.getToCity().getName().toLowerCase();
            int travelTime = road.getTravelTimeMinutes();

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());
            graph.get(from).add(new Edge(to, travelTime));
        }

        return graph;
    }

    private PathResponse reconstructPath(
            Map<String, String> previousCities, Map<String, List<Edge>> graph, String start,
            String dest, Map<String, Integer> distances)
    {

        List<String> pathCities = new ArrayList<>();
        List<RoadPath> pathRoads = new ArrayList<>();

        String curr = dest;
        while(previousCities.containsKey(curr)) {
            String prev = previousCities.get(curr);
            int travelTime = findRoadTime(graph,prev,curr);
            pathRoads.add(new RoadPath(prev,curr,travelTime));
            pathCities.add(curr);
            curr = prev;
        }
        pathCities.add(start);
        Collections.reverse(pathCities);
        Collections.reverse(pathRoads);

        return new PathResponse(pathCities, pathRoads, distances.get(dest));

    }

    private int findRoadTime(Map<String, List<Edge>> graph, String from, String to) {
        int minTime = Integer.MAX_VALUE;
        boolean found = false;
        
        for(Edge edge : graph.get(from)) {
            if(edge.to.equals(to)) {
                minTime = Math.min(minTime, edge.travelTime);
                found = true;
            }
        }
        
        if (!found) {
            throw new IllegalStateException("Edge not found");
        }
        
        return minTime;
    }

    private PathResponse dijkstra(Map<String, List<Edge>> graph, String start, String dest) {
        if(!graph.containsKey(start) || !graph.containsKey(dest)) {
            throw new RouteNotFoundException("No route found between " + start + " and " + dest + ".");
        }

        Map<String, Integer> distances = new HashMap<>();
        Map<String, String> previousCities = new HashMap<>();

        for(String city : graph.keySet()) {
            distances.put(city, Integer.MAX_VALUE);
        }
        distances.put(start, 0);

        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(n-> n.distanceTo));
        pq.add(new Node(start,0));

        while(!pq.isEmpty()) {
            Node current = pq.poll();
            if (current.distanceTo > distances.get(current.city)) {
                continue;
            }

            List<Edge> edges = graph.get(current.city);
            if (edges != null) {
                for (Edge edge : edges) {
                    int newDist = current.distanceTo + edge.travelTime;

                    if (newDist < distances.get(edge.to)) {
                        distances.put(edge.to, newDist);
                        previousCities.put(edge.to, current.city);
                        pq.add(new Node(edge.to, newDist));
                    }
                }
            }
        }

        if(distances.get(dest) == Integer.MAX_VALUE) {
            throw new RouteNotFoundException("No route found between " + start + " and " + dest + ".");
        }

        return reconstructPath(previousCities, graph, start, dest, distances);
    }

    /**
     * Calculates the fastest route between two cities using Dijkstra's algorithm.
     * @param start
     * @param dest
     * @return PathResponse which  contains the list of cities,roads and total time taken.
     */
    public PathResponse findFastestPath(String start, String dest) {
        start = start.trim().toLowerCase();
        dest = dest.trim().toLowerCase();

        List<Road> roads = roadRepository.findAll();

        Map<String, List<Edge>> graph = buildGraph(roads);

        return dijkstra(graph, start, dest);
    }

    private static class Node{
        String city;
        int distanceTo;

        Node(String city, int distance) {
            this.city = city;
            this.distanceTo = distance;
        }
    }

    private static class Edge{
        String to;
        int travelTime;

        public Edge(String city, int travelTime) {
            this.to = city;
            this.travelTime = travelTime;
        }
    }
}
