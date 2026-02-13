package app.math.dim2;

public final class Mat2 {
    // matrix [[a11, a12],
    //         [a21, a22]]
    public final double a11, a12, a21, a22;

    public Mat2(double a11, double a12, double a21, double a22) {
        this.a11 = a11; this.a12 = a12; this.a21 = a21; this.a22 = a22;
    }

    // --- getters (aliases) to avoid UI code mismatch ---
    public double a11() { return a11; }
    public double a12() { return a12; }
    public double a21() { return a21; }
    public double a22() { return a22; }



    // --- column vectors ---
    public Vec2 col1() { return new Vec2(a11, a21); }
    public Vec2 col2() { return new Vec2(a12, a22); }

    public static Mat2 fromCols(Vec2 c1, Vec2 c2) {
        return new Mat2(c1.x(), c2.x(), c1.y(), c2.y());
    }

    // --- operations ---
    public Vec2 mul(Vec2 v) {
        return new Vec2(a11 * v.x() + a12 * v.y(),
                a21 * v.x() + a22 * v.y());
    }

    /** this * m */
    public Mat2 mul(Mat2 m) {
        return new Mat2(
                a11 * m.a11 + a12 * m.a21,   a11 * m.a12 + a12 * m.a22,
                a21 * m.a11 + a22 * m.a21,   a21 * m.a12 + a22 * m.a22
        );
    }

    public double det() {
        return a11 * a22 - a12 * a21;
    }

    public static Mat2 I() {
        return new Mat2(1, 0, 0, 1);
    }

    /** (1-t)I + t*this */
    public Mat2 lerpWithIdentity(double t) {
        double s = 1.0 - t;
        return new Mat2(
                s * 1 + t * a11, s * 0 + t * a12,
                s * 0 + t * a21, s * 1 + t * a22
        );
    }

    @Override
    public String toString() {
        return "[[" + a11 + ", " + a12 + "], [" + a21 + ", " + a22 + "]]";
    }
}
