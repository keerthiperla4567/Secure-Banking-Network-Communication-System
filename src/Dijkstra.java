import java.util.*;

public class Dijkstra {

    private static final int INF =
            Integer.MAX_VALUE;

    public static void findShortestPath(
            int[][] graph,
            int source,
            int destination,
            String[] nodeNames) {

        int n = graph.length;

        int[] distance = new int[n];
        int[] parent = new int[n];
        boolean[] visited = new boolean[n];

        Arrays.fill(distance, INF);
        Arrays.fill(parent, -1);

        distance[source] = 0;

        for (int count = 0;
             count < n - 1;
             count++) {

            int u = getMinimumDistanceNode(
                    distance,
                    visited
            );

            if (u == -1)
                break;

            visited[u] = true;

            for (int v = 0; v < n; v++) {

                if (!visited[v]
                        && graph[u][v] > 0
                        && distance[u] != INF
                        && distance[u] + graph[u][v]
                        < distance[v]) {

                    distance[v] =
                            distance[u] + graph[u][v];

                    parent[v] = u;
                }
            }
        }

        ArrayList<Integer> path =
                new ArrayList<>();

        int current = destination;

        while (current != -1) {

            path.add(current);
            current = parent[current];
        }

        Collections.reverse(path);

        System.out.println();
       

        System.out.print("Shortest Route: ");

        for (int i = 0; i < path.size(); i++) {

            System.out.print(
                    nodeNames[path.get(i)]
            );

            if (i < path.size() - 1) {
                System.out.print(" -> ");
            }
        }

        System.out.println();

        System.out.println(
                "Total Cost: " +
                distance[destination]
        );
    }

    private static int getMinimumDistanceNode(
            int[] distance,
            boolean[] visited) {

        int min = INF;
        int minIndex = -1;

        for (int i = 0;
             i < distance.length;
             i++) {

            if (!visited[i]
                    && distance[i] <= min) {

                min = distance[i];
                minIndex = i;
            }
        }

        return minIndex;
    }
}
