public class Vertex {
    private String name;
    private double x;
    private double y;
    
    public Vertex(String name, double x, double y) {
        this.name = name;
        this.x = x;
        this.y = y;
    }

    public String getName() {
        return name;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public String toString() {
        String datas = ("Name:"+this.name+", x:"+this.x+", y"+this.y);
        return datas;
    }
}
