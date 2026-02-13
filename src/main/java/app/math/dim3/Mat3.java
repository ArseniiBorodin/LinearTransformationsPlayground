package app.math.dim3;

public final class Mat3 {
    // matrix [[a11, a12, a13],
    //         [a21, a22, a23],
    //         [a31, a32, a33]]
    public final double a11,a12,a13, a21,a22,a23, a31,a32,a33;

    public Mat3(double a11,double a12,double a13,
                double a21,double a22,double a23,
                double a31,double a32,double a33){
        this.a11=a11; this.a12=a12; this.a13=a13;
        this.a21=a21; this.a22=a22; this.a23=a23;
        this.a31=a31; this.a32=a32; this.a33=a33;
    }
    public double det(){
        return a11*(a22*a33 - a23*a32)
                - a12*(a21*a33 - a23*a31)
                + a13*(a21*a32 - a22*a31);
    }

    public static Mat3 I(){
        return new Mat3(1,0,0, 0,1,0, 0,0,1);
    }

    // --- getters (aliases), so UI code can use m11() etc ---
    public double a11() { return a11; } public double a12() { return a12; } public double a13() { return a13; }
    public double a21() { return a21; } public double a22() { return a22; } public double a23() { return a23; }
    public double a31() { return a31; } public double a32() { return a32; } public double a33() { return a33; }

    public Vec3 col1(){ return new Vec3(a11, a21, a31); }
    public Vec3 col2(){ return new Vec3(a12, a22, a32); }
    public Vec3 col3(){ return new Vec3(a13, a23, a33); }

    public static Mat3 fromCols(Vec3 c1, Vec3 c2, Vec3 c3){
        return new Mat3(
                c1.x(), c2.x(), c3.x(),
                c1.y(), c2.y(), c3.y(),
                c1.z(), c2.z(), c3.z()
        );
    }

    public Vec3 mul(Vec3 v){
        return new Vec3(
                a11*v.x() + a12*v.y() + a13*v.z(),
                a21*v.x() + a22*v.y() + a23*v.z(),
                a31*v.x() + a32*v.y() + a33*v.z()
        );
    }

    /** this * m */
    public Mat3 mul(Mat3 m){
        return new Mat3(
                a11*m.a11 + a12*m.a21 + a13*m.a31,
                a11*m.a12 + a12*m.a22 + a13*m.a32,
                a11*m.a13 + a12*m.a23 + a13*m.a33,

                a21*m.a11 + a22*m.a21 + a23*m.a31,
                a21*m.a12 + a22*m.a22 + a23*m.a32,
                a21*m.a13 + a22*m.a23 + a23*m.a33,

                a31*m.a11 + a32*m.a21 + a33*m.a31,
                a31*m.a12 + a32*m.a22 + a33*m.a32,
                a31*m.a13 + a32*m.a23 + a33*m.a33
        );
    }

    /** (1-t)I + t*this */
    public Mat3 lerpWithIdentity(double t){
        double s = 1.0 - t;
        return new Mat3(
                s*1 + t*a11, s*0 + t*a12, s*0 + t*a13,
                s*0 + t*a21, s*1 + t*a22, s*0 + t*a23,
                s*0 + t*a31, s*0 + t*a32, s*1 + t*a33
        );
    }

    @Override
    public String toString(){
        return "[[" + a11 + "," + a12 + "," + a13 + "],"
                + " [" + a21 + "," + a22 + "," + a23 + "],"
                + " [" + a31 + "," + a32 + "," + a33 + "]]";
    }
}
