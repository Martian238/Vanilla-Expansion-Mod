package VanillaExpansion.expand.graphics;
import VanillaExpansion.content.GreatswordItem;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.Gl;
import arc.graphics.Mesh;
import arc.graphics.VertexAttribute;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.graphics.gl.Shader;
import arc.math.Mathf;
import mindustry.Vars;
import mindustry.gen.Unit;
import mindustry.graphics.Layer;
public final class SwordTrailRenderer {
    private static final int MAX_SEGMENTS = 32;
    private static final float[] vertices = new float[(MAX_SEGMENTS + 1) * 2 * 4];
    private static Mesh mesh;
    private static TextureRegion swordRegion;
    private static boolean swordRegionSet;
    public static void draw(Unit unit, GreatswordItem sword, float aimAngle, int swingDirection,
                            float progress, float alpha){
        if(Vars.headless || VEShaders.swordTrail == null || unit == null || sword == null){
            return;
        }
        progress = Mathf.clamp(progress);
        alpha *= sword.swordTrailAlpha;
        if(progress <= 0.001f || alpha <= 0.001f){
            return;
        }
        final float fProgress = progress, fAlpha = alpha;
        float trailZ = unit.type.flying ? Layer.flyingUnit + 0.05f : Layer.groundUnit + 0.05f;
        Draw.draw(trailZ, () -> render(unit, sword, aimAngle, swingDirection, fProgress, fAlpha));
    }
    public static void drawSword(Unit unit, GreatswordItem sword, float aimAngle, int swingDirection,
                                 float bladeRelative){
        if(Vars.headless || unit == null || sword == null){
            return;
        }
        if(!swordRegionSet){
            return;
        }
        TextureRegion region = swordRegion;
        if(region == null){
            return;
        }
        int direction = swingDirection >= 0 ? 1 : -1;
        float angleDeg = aimAngle + bladeRelative * direction;
        float rotation = -angleDeg + 90f;//旋转偏移
        float halfW = region.width * 0.5f * Draw.scl;
        float centerDist = sword.swordRange - halfW;
        float cosR = Mathf.cosDeg(rotation);
        float sinR = Mathf.sinDeg(rotation);
        float cx = unit.x + cosR * centerDist;
        float cy = unit.y + sinR * centerDist;
        float z = unit.type.flying ? Layer.flyingUnit + 0.06f : Layer.groundUnit + 0.06f;
        Draw.draw(z, () -> {
            Draw.color(Color.white);
            Draw.rect(region, cx, cy, rotation);
        });
    }
    private static void render(Unit unit, GreatswordItem sword, float aimAngle, int swingDirection,
                               float progress, float alpha){
        ensureMesh();
        int segments = Mathf.clamp(sword.swordTrailSegments, 1, MAX_SEGMENTS);
        float arc = Mathf.clamp(sword.swordArc, 1f, 359f);
        float windupArc = Math.max(sword.swordWindupArc, 0f);
        float totalArc = arc + windupArc;
        float startOffset = -arc * 0.5f - windupArc;
        int direction = swingDirection >= 0 ? 1 : -1;
        int write = 0;
        float outer = sword.swordRange;
        float innerBase = Mathf.clamp(outer - sword.swordTrailWidth, 0f, outer);
        for(int i = 0; i <= segments; i++){
            float along = i / (float)segments;
            float swept = progress * along;
            float relative = startOffset + totalArc * swept;
            float angle = (aimAngle + relative * direction) * Mathf.degreesToRadians;
            float dirX = Mathf.sin(angle);
            float dirY = Mathf.cos(angle);
            float blend = sword.swordTrailWidthStart + sword.swordTrailWidthEnd * Mathf.pow(along, sword.swordTrailWidthPow);
            float inner = outer - (outer - innerBase) * blend;
            //内沿
            vertices[write++] = unit.x + dirX * inner;
            vertices[write++] = unit.y + dirY * inner;
            vertices[write++] = along;
            vertices[write++] = 0f;
            //外沿
            vertices[write++] = unit.x + dirX * outer;
            vertices[write++] = unit.y + dirY * outer;
            vertices[write++] = along;
            vertices[write++] = 1f;
        }
        Draw.flush();
        Blending oldBlending = Draw.getBlend();
        mesh.setVertices(vertices, 0, write);
        Shader shader = VEShaders.swordTrail;
        Blending.additive.apply();
        shader.bind();
        try{
            shader.setUniformMatrix4("u_projTrans", Draw.proj());
            if(sword.swordTrailColor == null){
                shader.setUniformf("u_color", 1f, 1f, 1f, alpha);
            }else{
                shader.setUniformf("u_color", sword.swordTrailColor.r, sword.swordTrailColor.g,
                        sword.swordTrailColor.b, alpha);
            }
            mesh.render(shader, Gl.triangleStrip, 0, write / 4);
        }finally{
            Gl.useProgram(0);
        }
        if(oldBlending == null){
            Blending.normal.apply();
        }else{
            oldBlending.apply();
        }
    }
    private static void ensureMesh(){
        if(mesh != null){
            return;
        }
        mesh = new Mesh(true, (MAX_SEGMENTS + 1) * 2, 0,
                VertexAttribute.position, VertexAttribute.texCoords);
    }
    public static void setSwordRegion(TextureRegion region){
        swordRegion = region;
        swordRegionSet = true;
    }
}