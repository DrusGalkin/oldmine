public class bcj extends bbv {
    protected axa i,j;
    public bcj(axa model, float shadow) { i = model; d = shadow; }
    public void a(axa layer) { j = layer; }
    public void a(lq entity, double x, double y, double z, float yaw, float partial) {
        a((md)entity,x,y,z,yaw,partial);
    }
    public void a(md entity, double x, double y, double z, float yaw, float partial) {
        throw new UnsupportedOperationException("Use Alpha's living renderer for world transforms");
    }
    protected void a(md actor, float phase, float stride, float time, float yaw, float pitch, float scale) {
        i.a(actor,phase,stride,time,yaw,pitch,scale);
    }
    void draw(md actor,float phase,float stride,float time,float yaw,float pitch,float scale) {
        i.a(actor,phase,stride,time-(float)Math.floor(time));
        a(actor,phase,stride,time,yaw,pitch,scale);
    }
}
