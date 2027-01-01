package VanillaExpansion.expand.graphics;

import VanillaExpansion.expand.maps.NoisePlanetGenerator;
import arc.graphics.Color;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec3;
import arc.struct.Seq;
import arc.util.noise.Simplex;
import mindustry.graphics.Pal;
import mindustry.graphics.Shaders;
import mindustry.graphics.g3d.HexMesh;
import mindustry.graphics.g3d.HexMesher;
import mindustry.graphics.g3d.MeshBuilder;
import mindustry.type.Planet;
import mindustry.type.Sector;

public class CustomNoiseMesh extends HexMesh {
    //提取自NoisePlanetGenerator的自定义星球地表，用于附属模组
    //type名：VanillaExpansion.expand.graphics.CustomNoiseMesh

    /** 所属星球 */
    public Planet planet;

    /** 地表顶点整体高度倍率 */
    public float heightMul = 1.5f;

    /** 地表顶点整体高度偏移 */
    public float heightOffset = -0.2f;

    /** 类似多个NoiseMesh的基础地表形状，每个顶点实际外观取该处NoiseGen叠加后的高度最高者
     * 所需的NoiseGen类字段：
     * int seed：噪声种子
     * int divisions：顶点密度，其实没啥用
     * Color color1：第一种颜色
     * Color color2：第二种颜色
     * float radius：半径，会影响整体高度从而影响最终合成的地表，需以星球半径为基础取值
     * int octaves：某种参数
     * float persistence：某种参数
     * float scale：某种参数，和地形起伏密度有关
     * float mag：地形起伏的幅度
     * int coct：某种参数，默认1
     * float cper：某种参数，默认0.5
     * float cscl：某种参数，默认1，与颜色随机分布的图案缩放有关
     * float cthresh：颜色阈值，区间0~1，默认0.5，噪声取值高于此值则使用第二种颜色，越接近1第二种颜色越少
     * boolean baseLightDisabled：是否禁用基地灯光附着在上面，默认false，适用于代表海洋的NoiseGen */
    public Seq<NoisePlanetGenerator.NoiseGen> noiseMeshes = new Seq<>();

    /** 是否有基地灯光 */
    public boolean baseLight = true;

    /** 玩家基地灯光颜色 */
    public Color playerColor = Pal.accent;

    /** 预设的基地灯光分布，单个区块对应的实际最大灯光规模与该区块占星球地表的面积有关，靠区块定位
     * 所需的DefaultBaseLight类字段：
     * Color color：灯光颜色
     * int sector：所在区块编号，只用于定位
     * float scl：规模，默认1，原版最大为1.3，超过1会使灯光逐渐发白，数值尺度在0.1，根据实际情况调整
     * boolean ignoreDisabled：是否忽略NoiseGen的灯光禁用，默认false，即是否能在禁用灯光的NoiseGen上也发光
     * SectorPreset unlockPreset：让此处发光需要解锁的区块，默认为空，为空则始终发光
     * boolean ignorePlayer：是否忽略玩家占领情况，默认false，即是否在玩家占领此处后仍使用原来预设的灯光 */
    public Seq<NoisePlanetGenerator.DefaultBaseLight> defaultBaseLights = new Seq<>();

    /** 我也不知道干啥的，和基地灯光有关 */
    public static double metalDstScl = 0.25;

    /** 星球半径 */
    public float radius = 1;

    /** 手动设置的地表色块，可用于更细致地编辑外观，排序后的会覆盖排序前的，靠区块定位
     * 所需的CustomTile类字段：
     * Color color1：第一种颜色
     * Color color2：第二种颜色
     * int coct：某种参数，默认8
     * float cper：某种参数，默认0.5
     * float cscl：某种参数，默认5，与颜色随机分布的图案缩放有关
     * float cthresh：颜色阈值，区间0~1，噪声取值高于此值则使用第二种颜色，越接近1第二种颜色越少
     * float radius：色块半径，顶点高度变化只作用于此半径之内，数值尺度在1，根据实际情况调整
     * float colorRadiusMul：颜色半径倍率，默认2，表示顶点颜色变化的作用半径与radius的比值，超出radius的部分有颜色淡出效果
     * float scl：覆盖此处原有顶点颜色的比率，区间0~1，越接近1覆盖得越多，1为完全覆盖
     * float height：色块的平均高度变化，为正像山峰，为负像谷地，数值尺度在0.1，根据实际情况调整
     * int sector：所在区块编号，只用于定位
     * boolean heightStatic：默认false，为true后使height变为此处顶点恒定的高度值，不易调整，不推荐使用 */
    public Seq<NoisePlanetGenerator.CustomTile> customTiles = new Seq<>();

    /** 基地灯光规模倍率 */
    public float baseLightMul = 1.2f;

    /** 地表顶点密度，塞普罗6，埃里克尔5 */
    public int divisions = 6;

    /** 通用种子 */
    public int seed = 0;

    /** 调试，启用后预设基地灯光将无视unlockPreset这一条件 */
    public boolean debug = false;

    public float noiseHeight(Vec3 position, NoisePlanetGenerator.NoiseGen gen){
        return Simplex.noise3d(7 + gen.seed, gen.octaves, gen.persistence, gen.scale, 5f + position.x, 5f + position.y, 5f + position.z) * gen.mag / radius + (gen.radius - radius) / radius;
    }
    public Color noiseColor(Vec3 position, NoisePlanetGenerator.NoiseGen gen){
        return Simplex.noise3d(8 + gen.seed, gen.coct, gen.cper, gen.cscl, 5f + position.x, 5f + position.y, 5f + position.z) > gen.cthresh ? gen.color2 : gen.color1;
    }
    public float customHeight(Vec3 position, Seq<NoisePlanetGenerator.CustomTile> tiles){
        if(planet == null) return 0;
        float h = 0;
        for(int i = 0; i < tiles.size; i++){
            NoisePlanetGenerator.CustomTile tile = tiles.get(i);
            Sector sector = planet.sectors.get(tile.sector);
            if(sector == null) continue;
            float dst = position.dst(sector.tile.v);
            if(dst <= tile.radius){
                if(tile.heightStatic){
                    h = radius + tile.height;
                }else {
                    float baseH = Simplex.noise3d(seed + 2, 1, 1, 9f, position.x, position.y + 99f, position.z);
                    h += tile.height * baseH * Mathf.sqrt((tile.radius - dst) / tile.radius);
                }
            }
        }
        return h;
    }
    public float noiseHeightVisible(Vec3 position, Seq<NoisePlanetGenerator.NoiseGen> gens){
        float max = 0f;
        for(int i = 0; i < gens.size; i++){
            NoisePlanetGenerator.NoiseGen gen = gens.get(i);
            max = Math.max(max, noiseHeight(position, gen));
        }
        return max;
    }
    public Color noiseColorVisible(Vec3 position, Seq<NoisePlanetGenerator.NoiseGen> gens){
        if(gens.size <= 0) return Color.white;
        float max = 0f;
        int num = 0;
        for(int i = 0; i < gens.size; i++){
            NoisePlanetGenerator.NoiseGen gen = gens.get(i);
            float h = noiseHeight(position, gen);
            if(h > max){
                max = h;
                num = i;
            }
        }
        return noiseColor(position, gens.get(num));
    }
    public boolean noiseLightDisabled(Vec3 position, Seq<NoisePlanetGenerator.NoiseGen> gens){
        if(gens.size <= 0) return false;
        float max = 0f;
        int num = 0;
        for(int i = 0; i < gens.size; i++){
            NoisePlanetGenerator.NoiseGen gen = gens.get(i);
            float h = noiseHeight(position, gen);
            if(h >= max){
                max = h;
                num = i;
            }
        }
        return gens.get(num).baseLightDisabled;
    }
    public float finalHeight(Vec3 position){
        return noiseHeightVisible(position, noiseMeshes) * heightMul + heightOffset + customHeight(position, customTiles);
    }
    public void finalColor(Vec3 position, Color out){
        out.set(noiseColorVisible(position, noiseMeshes));
        customColorLerp(position, out, customTiles);
    }
    public void customColorLerp(Vec3 position, Color out, Seq<NoisePlanetGenerator.CustomTile> tiles){
        if(planet == null) return;
        for(int i = 0; i < tiles.size; i++){
            NoisePlanetGenerator.CustomTile tile = tiles.get(i);
            Sector sector = planet.sectors.get(tile.sector);
            if(sector == null) continue;
            float dst = position.dst(sector.tile.v);
            if(dst <= tile.radius * tile.colorRadiusMul){
                float prog = Mathf.clamp((dst - tile.radius) / (tile.radius * (tile.colorRadiusMul - 1)));
                if(!tile.invert) prog = 1 - prog;
                if(prog * tile.scl >= Mathf.clamp(Simplex.noise3d(seed + 3, 1, 1, 9f, position.x, position.y + 99f, position.z))){
                    Color c = Simplex.noise3d(seed + 4, tile.coct, tile.cper, tile.cscl, 5f + position.x, 5f + position.y, 5f + position.z) > tile.cthresh ? tile.color2 : tile.color1;
                    out.set(c);
                }
            }
        }
    }
    public boolean finalEmissive(){
        return baseLight;
    }
    public void finalEmissiveColor(Vec3 position, Color out){
        if(!baseLight || planet == null) return;
        var sectors = planet.sectors;
        float dst = 999f;
        Sector sector = sectors.get(0);
        for(int i = 0; i < sectors.size; i++){
            Sector s = planet.sectors.get(i);
            float d = position.dst(s.tile.v);
            if(dst > d){
                dst = d;
                sector = s;
            }
        }
        int num = sector.id;
        float lightScl = 0;
        boolean ignoreDisabled = false;
        boolean shine = false;
        Color color = Color.white;
        NoisePlanetGenerator.DefaultBaseLight defaultSet;
        defaultSet = defaultBaseLights.find(d -> d.sector == num);
        if((sector.isCaptured() && sector.hasBase()) && !(defaultSet != null && defaultSet.ignorePlayer)){
            lightScl = Math.min(sector.info.lightCoverage / 50000f, 1.3f);
            color = playerColor;
            ignoreDisabled = true;
        }else{
            if(defaultSet != null){
                if(defaultSet.unlockPreset != null && !defaultSet.unlockPreset.unlockedNow() && !debug){
                    return;
                }
                lightScl = defaultSet.scl;
                color = defaultSet.color;
                ignoreDisabled = defaultSet.ignoreDisabled;
                shine = defaultSet.shine;
            }
        }
        if(!ignoreDisabled && noiseLightDisabled(position, noiseMeshes)){
            return;
        }
        lightScl *= baseLightMul;
        if(lightScl < 1f) lightScl = Interp.pow5Out.apply(lightScl);
        if(lightScl > 0){
            if(shine) dst /= 2;
            if(dst*metalDstScl + Simplex.noise3d(seed, 3, 0.4, 9f, position.x, position.y + 600f, position.z)*0.07f < 0.05 * lightScl){
                out.set(color).mul(0.7f + Simplex.noise3d(seed, 1, 1, 9f, position.x, position.y + 99f, position.z) * 0.4f)
                        .lerp(Color.white, lightScl > 1 ? (lightScl - 1f) * 0.5f * Simplex.noise3d(seed + 1, 1, 1, 9f, position.x, position.y + 99f, position.z) : 0)
                ;
            }
        }
    }

    public CustomNoiseMesh(){
        this.shader = Shaders.planet;
        this.mesh = MeshBuilder.buildHex(new HexMesher(){
            @Override
            public float getHeight(Vec3 position){
                return finalHeight(position);
            }
            @Override
            public void getColor(Vec3 position, Color out){
                finalColor(position, out);
            }
            @Override
            public boolean isEmissive(){
                return finalEmissive();
            }
            @Override
            public void getEmissiveColor(Vec3 position, Color out){
                finalEmissiveColor(position, out);
            }
        }, divisions, radius, 0.2f);
    }
}
