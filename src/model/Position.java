package model;

public record Position(int x, int y) implements java.io.Serializable {
    public Position translate(int dx, int dy) { return new Position(x + dx, y + dy); }
}
