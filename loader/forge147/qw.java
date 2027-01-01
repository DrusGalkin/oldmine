/** Armor slots in boots-to-helmet order. */
public final class qw extends ld {
    public final qx d;
    public qw(qx player) { super("inventory",36); d=player; }
    public final ur[] b=new ur[4];
    void read(dm player) {
        for (int i=0;i<b.length;i++) {
            ev source=player.b.b[i];
            if (source==null) b[i]=null;
            else if (b[i]==null || b[i].c!=source.c || b[i].a!=source.a || b[i].j()!=source.d)
                b[i]=new ur(source.c,source.a,source.d);
        }
    }
}
