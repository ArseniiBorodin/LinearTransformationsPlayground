package app.math.dim3;

public record Vec3(double x, double y, double z) {
    public Vec3 add(Vec3 v){ return new Vec3(x+v.x, y+v.y, z+v.z); }
    public Vec3 sub(Vec3 v){ return new Vec3(x-v.x, y-v.y, z-v.z); }
    public Vec3 mul(double d){ return new Vec3(x*d, y*d, z*d); }
    public double dot(Vec3 v){ return x*v.x + y*v.y + z*v.z; }
    public double len(){ return Math.sqrt(x*x + y*y + z*z); }
}
