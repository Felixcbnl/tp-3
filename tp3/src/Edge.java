public class Edge {
    Vertex vertex1;
    Vertex vertex2;
    String label;
    
    public Edge(Vertex vertex1, Vertex vertex2, String label) {
        this.vertex1 = vertex1;
        this.vertex2 = vertex2;
        this.label = label;
    }

    public Vertex getVertex1() {
        return vertex1;
    }

    public Vertex getVertex2() {
        return vertex2;
    }
    
    public String toString() {
        String datas = ("Vertex 1:"+this.vertex1.toString()+", Vertex 2:"+this.vertex2.toString());
        return datas;
    }

    public String getLabel() {
        return this.label;
    }
}
