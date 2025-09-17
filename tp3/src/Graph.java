import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Graph {
    Set<Vertex> vertices;
    Set<Edge> edges;
    Map<Edge, Set<Vertex>> edgeToVertices;

    public Graph() {
        vertices = new HashSet<>();
        edges = new HashSet<>();
        edgeToVertices = new HashMap<>();
    }

    public void addVertex(Vertex v) {
        this.vertices.add(v);
    }

    public void addEdge(Edge e, Set<Vertex> vertexPair) {
        this.edges.add(e);
        this.edgeToVertices.put(e, vertexPair);
    }

    public Set<Vertex> getVertices() {
        return vertices;
    }

    public Set<Edge> getEdges() {
        return edges;
    }

    public Set<Vertex> getVerticesForEdge(Edge e) {
        return this.edgeToVertices.get(e);
    }

    public void generateHtml(String htmlPath, String cssHref) throws IOException {
        if (vertices.isEmpty()) throw new IllegalStateException("Aucun sommet dans le graphe.");

        double minX = vertices.stream().mapToDouble(Vertex::getX).min().orElse(0);
        double maxX = vertices.stream().mapToDouble(Vertex::getX).max().orElse(1);
        double minY = vertices.stream().mapToDouble(Vertex::getY).min().orElse(0);
        double maxY = vertices.stream().mapToDouble(Vertex::getY).max().orElse(1);

        double padding = 60.0;
        double scale = 120.0;
        double width  = Math.max(300, (maxX - minX) * scale + 2 * padding);
        double height = Math.max(300, (maxY - minY) * scale + 2 * padding);

        class P { final double x,y; P(double x,double y){this.x=x; this.y=y;} }
        Map<Vertex, P> pos = new HashMap<>();
        for (Vertex v : vertices) {
            double sx = (v.getX() - minX) * scale + padding;
            double sy = height - ((v.getY() - minY) * scale + padding);
            pos.put(v, new P(sx, sy));
        }

        Map<String, List<Edge>> edgesByPair = new LinkedHashMap<>();
        for (Edge e : edges) {
            Vertex v1 = e.getVertex1(), v2 = e.getVertex2();
            String key = Arrays.asList(v1.getName(), v2.getName())
                                .stream().sorted().collect(Collectors.joining("|"));
            edgesByPair.computeIfAbsent(key, k -> new ArrayList<>()).add(e);
        }

        StringBuilder svg = new StringBuilder();
        svg.append("<svg xmlns='http://www.w3.org/2000/svg' width='")
           .append((int)Math.ceil(width)).append("' height='")
           .append((int)Math.ceil(height))
           .append("' viewBox='0 0 ").append((int)Math.ceil(width)).append(" ").append((int)Math.ceil(height)).append("'>\n");

        int autoEdgeCounter = 1;
        for (List<Edge> group : edgesByPair.values()) {
            int k = group.size();
            for (int i = 0; i < k; i++) {
                Edge e = group.get(i);
                Vertex v1 = e.getVertex1(), v2 = e.getVertex2();
                P p1 = pos.get(v1), p2 = pos.get(v2);

                String rawId = (e.getLabel() != null && !e.getLabel().isEmpty())
                        ? e.getLabel()
                        : ("auto" + (autoEdgeCounter++));
                String edgeId = "edge-" + sanitizeId(rawId);

                if (k == 1) {
                    svg.append("<line id='").append(edgeId).append("' class='edge' ")
                       .append("x1='").append(fmt(p1.x)).append("' y1='").append(fmt(p1.y)).append("' ")
                       .append("x2='").append(fmt(p2.x)).append("' y2='").append(fmt(p2.y)).append("' />\n");

                    if (e.getLabel() != null && !e.getLabel().isEmpty()) {
                        double mx = (p1.x + p2.x) / 2.0, my = (p1.y + p2.y) / 2.0;
                        svg.append("<text class='edge-label' x='").append(fmt(mx + 6))
                           .append("' y='").append(fmt(my - 6)).append("'>")
                           .append(escape(e.getLabel())).append("</text>\n");
                    }
                } else {
                    double mx = (p1.x + p2.x) / 2.0, my = (p1.y + p2.y) / 2.0;
                    double dx = p2.x - p1.x, dy = p2.y - p1.y;
                    double len = Math.hypot(dx, dy);
                    if (len == 0) len = 1;
                    double nx = -dy / len, ny = dx / len;
                    double offset = (i - (k - 1) / 2.0) * 20.0;
                    double cx = mx + nx * offset, cy = my + ny * offset;

                    svg.append("<path id='").append(edgeId).append("' class='edge' d='M ")
                       .append(fmt(p1.x)).append(" ").append(fmt(p1.y))
                       .append(" Q ").append(fmt(cx)).append(" ").append(fmt(cy))
                       .append(" ").append(fmt(p2.x)).append(" ").append(fmt(p2.y))
                       .append("' />\n");

                    if (e.getLabel() != null && !e.getLabel().isEmpty()) {
                        svg.append("<text class='edge-label' x='").append(fmt(cx + 6))
                           .append("' y='").append(fmt(cy - 6)).append("'>")
                           .append(escape(e.getLabel())).append("</text>\n");
                    }
                }
            }
        }

        int r = 16;
        for (Vertex v : vertices) {
            P p = pos.get(v);
            String vId = "vertex-" + sanitizeId(v.getName());
            svg.append("<circle id='").append(vId).append("' class='vertex' cx='")
               .append(fmt(p.x)).append("' cy='").append(fmt(p.y)).append("' r='").append(r).append("' />\n");
            svg.append("<text class='vertex-label' x='").append(fmt(p.x - 4)).append("' y='")
               .append(fmt(p.y + 4)).append("'>").append(escape(v.getName())).append("</text>\n");
        }

        svg.append("</svg>");

        String html = "<!doctype html><html><head><meta charset='utf-8'>"
                + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<title>Graph</title>"
                + "<link rel='stylesheet' href='" + escapeAttr(cssHref) + "'>"
                + "</head><body style='margin:0;display:grid;place-items:center;background:#fff'>"
                + svg
                + "</body></html>";

        try (BufferedWriter w = new BufferedWriter(new FileWriter(htmlPath))) {
            w.write(html);
        }
    }

    public void generateCss(String cssPath,
                            Map<String, String> vertexColors,
                            Map<String, String> edgeColors) throws IOException {

        StringBuilder css = new StringBuilder();

        css.append(".vertex { fill: white; stroke: black; stroke-width: 2; }\n");
        css.append(".edge { stroke: #555; stroke-width: 2; fill: none; }\n");
        css.append(".vertex-label, .edge-label { font-family: Arial, Helvetica, sans-serif; font-size: 12px; fill: #222; }\n");

        if (vertexColors != null) {
            for (Map.Entry<String, String> e : vertexColors.entrySet()) {
                String id = "vertex-" + sanitizeId(e.getKey());
                css.append("#").append(id).append(" { fill: ").append(e.getValue()).append("; }\n");
            }
        }

        if (edgeColors != null) {
            for (Map.Entry<String, String> e : edgeColors.entrySet()) {
                String id = "edge-" + sanitizeId(e.getKey());
                css.append("#").append(id).append(" { stroke: ").append(e.getValue()).append("; }\n");
            }
        }

        try (BufferedWriter w = new BufferedWriter(new FileWriter(cssPath))) {
            w.write(css.toString());
        }
    }

    private static String sanitizeId(String s) {
        if (s == null) return "null";
        String out = s.replaceAll("[^A-Za-z0-9_-]", "_");
        if (out.isEmpty() || Character.isDigit(out.charAt(0))) out = "id_" + out;
        return out;
    }

    private static String fmt(double d) {
        return String.format(Locale.US, "%.2f", d);
    }

    private static String escape(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String escapeAttr(String text) {
        if (text == null) return "";
        return escape(text).replace("\"", "&quot;").replace("'", "&#39;");
    }
}
