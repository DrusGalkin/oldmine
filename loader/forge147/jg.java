public class jg extends jl {
    public final int a,b;
    public final jg c;
    public final ur d;
    private boolean special;
    public jg(int id,String name,int x,int y,up icon,jg parent) { this(id,name,x,y,new ur(icon),parent); }
    public jg(int id,String name,int x,int y,amq icon,jg parent) { this(id,name,x,y,new ur(icon),parent); }
    public jg(int id,String name,int x,int y,ur icon,jg parent) {
        super(id+5242880,"achievement."+name);
        a=x; b=y; c=parent; d=icon;
    }
    public jg a() { f=true; return this; }
    public jg b() { special=true; return this; }
    public jg c() { return this; }
    public boolean f() { return special; }
    @Override public boolean d() { return true; }
}
