package app.math.dim2;

public record Vec2(double x, double y) {
    public Vec2 add(Vec2 v) { return new Vec2(x + v.x, y + v.y); }
    public Vec2 sub(Vec2 v) { return new Vec2(x - v.x, y - v.y); }
    public Vec2 scalarMul(double d) { return new Vec2(x * d, y * d); }
    public double dot(Vec2 v) { return x * v.x + y * v.y; }
    public double len() { return Math.hypot(x, y); }
}
