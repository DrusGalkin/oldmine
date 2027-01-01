import java.util.*;
import static org.lwjgl.opengl.GL11.*;

/** Model parts use Alpha cuboids and local transforms for the child hierarchy. */
public class ayf {
    public float a,b,c,d,e,f,g,h,o,p,q;
    public boolean i, j = true, k;
    public final String n;
    public final List<ip> l = new ArrayList<>();
    public final List<ayf> m = new ArrayList<>();
    private int x, y;
    public ayf(axa model, String name) {
        n = name;
        b(model.t, model.u);
        model.r.add(this);
    }
    public ayf(axa model) { this(model,null); }
    public ayf(axa model, int x, int y) { this(model); a(x,y); }
    public ayf a(int x, int y) { this.x=x; this.y=y; return this; }
    public ayf b(int width, int height) { a=width; b=height; return this; }
    public void a(ayf child) { m.add(child); }
    public void a(float x, float y, float z) { c=x; d=y; e=z; }
    public ayf a(float x,float y,float z,int w,int h,int depth) {
        a(x,y,z,w,h,depth,0); return this;
    }
    public void a(float x,float y,float z,int w,int h,int depth,float expand) {
        ip part = new ip(this.x,this.y);
        part.g = i;
        part.a(x,y,z,w,h,depth,expand);
        l.add(part);
    }
    public void a(float scale) {
        if (k || !j) return;
        glPushMatrix();
        try {
            glTranslatef(o+c*scale,p+d*scale,q+e*scale);
            glRotatef((float)Math.toDegrees(h),0,0,1);
            glRotatef((float)Math.toDegrees(g),0,1,0);
            glRotatef((float)Math.toDegrees(f),1,0,0);
            for (ip box : l) box.a(scale);
            for (ayf child : m) child.a(scale);
        } finally { glPopMatrix(); }
    }
}
