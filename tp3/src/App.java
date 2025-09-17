import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;

public class App {
    public static void main(String[] args) throws Exception {
         Graph graph = new Graph();

        Vertex A = new Vertex("A", 0, 0);
        Vertex B = new Vertex("B", 1, 0);
        Vertex C = new Vertex("C", 0.5, -0.5);
        Vertex D = new Vertex("D", 1.5, 0.25);

        graph.addVertex(A);
        graph.addVertex(B);
        graph.addVertex(C);
        graph.addVertex(D);

        Edge a = new Edge(A, B, "a");
        Edge b = new Edge(A, B, "b");
        Edge c = new Edge(A, C, "c");
        Edge d = new Edge(B, C, "d");
        Edge e = new Edge(B, C, "e");
        Edge f = new Edge(B, C, "f");
        Edge g = new Edge(B, D, "g");

        graph.addEdge(a, new HashSet<>(Arrays.asList(A, B)));
        graph.addEdge(b, new HashSet<>(Arrays.asList(A, B)));
        graph.addEdge(c, new HashSet<>(Arrays.asList(A, C)));
        graph.addEdge(d, new HashSet<>(Arrays.asList(B, C)));
        graph.addEdge(e, new HashSet<>(Arrays.asList(B, C)));
        graph.addEdge(f, new HashSet<>(Arrays.asList(B, C)));
        graph.addEdge(g, new HashSet<>(Arrays.asList(B, D)));

        System.out.println("Sommets du graphe :");
        for (Vertex v : graph.getVertices()) {
            System.out.println(v);
        }

        System.out.println("Arêtes du graphe :");
        for (Edge edge : graph.getEdges()) {
            System.out.println(edge + ": " + graph.getVerticesForEdge(edge));
        }

        Map<String,String> vertexColors = Map.of("B","red");
        Map<String,String> edgeColors   = Map.of("a","blue");

        graph.generateHtml("index.html", "index.css");
        graph.generateCss("index.css", vertexColors, edgeColors);
    }
}
