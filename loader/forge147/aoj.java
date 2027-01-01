/** Independent vector, safe to retain past Alpha's vector pool reset. */
public class aoj {
    public double c,d,e;
    public static aoj a(double x,double y,double z) { return new aoj(x,y,z); }
    private aoj(double x,double y,double z) { c=x; d=y; e=z; }
    public double b() { return Math.sqrt(c*c+d*d+e*e); }
    public aoj a() { double size=b(); return size<1e-4 ? a(0,0,0) : a(c/size,d/size,e/size); }
    public double b(aoj other) { return c*other.c+d*other.d+e*other.e; }
    public aoj c(double x,double y,double z) { return a(c+x,d+y,e+z); }
    public double d(double x,double y,double z) {
        return (c-x)*(c-x)+(d-y)*(d-y)+(e-z)*(e-z);
    }
    public double e(aoj other) { return d(other.c,other.d,other.e); }
    public double d(aoj other) { return Math.sqrt(e(other)); }
}
