package VanillaExpansion.expand.maps;

import arc.graphics.Color;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec3;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.noise.Simplex;
import mindustry.game.Team;
import mindustry.graphics.Pal;
import mindustry.maps.generators.PlanetGenerator;
import mindustry.type.Planet;
import mindustry.type.Sector;
import mindustry.type.SectorPreset;

public class NoisePlanetGenerator extends PlanetGenerator {
    public NoisePlanetGenerator() {}

    @Override
    protected float noise(float x, float y, double octaves, double falloff, double scl, double mag){
        Vec3 v = sector.rect.project(x, y).scl(5f);
        return Simplex.noise3d(seed, octaves, falloff, 1f / scl, v.x, v.y, v.z) * (float)mag;
    }

    public class NoiseGen {
        public int seed;
        public int divisions;
        public Color color1;
        public Color color2;
        public float radius;
        public int octaves;
        public float persistence;
        public float scale;
        public float mag;
        public int coct = 1;
        public float cper = 0.5f;
        public float cscl = 1f;
        public float cthresh = 0.5f;
        public boolean baseLightDisabled = false;
        public NoiseGen(){}
        public NoiseGen(int seed, int divisions, float radius, int octaves, float persistence, float scale,
                        float mag, Color color1, Color color2, int coct, float cper, float cscl, float cthresh,
                        boolean baseLightDisabled) {
            this.seed = seed;
            this.divisions = divisions;
            this.radius = radius;
            this.octaves = octaves;
            this.persistence = persistence;
            this.scale = scale;
            this.mag = mag;
            this.color1 = color1;
            this.color2 = color2;
            this.coct = coct;
            this.cper = cper;
            this.cscl = cscl;
            this.cthresh = cthresh;
            this.baseLightDisabled = baseLightDisabled;
        }
    }
    public class DefaultBaseLight {
        public Color color = Team.crux.color;
        public int sector = 0;
        public float scl = 1f;
        public boolean ignoreDisabled = false;
        public SectorPreset unlockPreset = null;
        public boolean ignorePlayer = false;
        public boolean shine = true;
        public DefaultBaseLight(){}
        public DefaultBaseLight(Color color, int sector, float scl){
            this.color = color;
            this.sector = sector;
            this.scl = scl;
        }
        public DefaultBaseLight(Color color, int sector, float scl, SectorPreset unlockPreset){
            this.color = color;
            this.sector = sector;
            this.scl = scl;
            this.unlockPreset = unlockPreset;
        }
        public DefaultBaseLight(Color color, int sector, float scl, boolean ignoreDisabled){
            this.color = color;
            this.sector = sector;
            this.scl = scl;
            this.ignoreDisabled = ignoreDisabled;
        }
        public DefaultBaseLight(Color color, int sector, float scl, SectorPreset unlockPreset, boolean ignorePlayer){
            this.color = color;
            this.sector = sector;
            this.scl = scl;
            this.unlockPreset = unlockPreset;
            this.ignorePlayer = ignorePlayer;
        }
        public DefaultBaseLight(Color color, int sector, float scl, boolean shine, boolean ignorePlayer){
            this.color = color;
            this.sector = sector;
            this.scl = scl;
            this.shine = shine;
            this.ignorePlayer = ignorePlayer;
        }
    }
    public class CustomTile {
        public Color color1 = Color.white;
        public Color color2 = Color.white;
        public int coct = 8;
        public float cper = 0.5f;
        public float cscl = 5f;
        public float cthresh = 0.6f;
        public float radius;
        public float colorRadiusMul = 2f;
        public float scl;
        public float height;
        public int sector;
        public boolean heightStatic = false;
        public boolean invert = false;
        public CustomTile(){}
        public CustomTile(int sector, float height, float radius, float scl, Color color1, Color color2){
            this.sector = sector;
            this.height = height;
            this.radius = radius;
            this.scl = scl;
            this.color1 = color1;
            this.color2 = color2;
        }
        public CustomTile(int sector, float height, float radius, float scl, float cthresh, Color color1, Color color2){
            this.sector = sector;
            this.height = height;
            this.radius = radius;
            this.scl = scl;
            this.color1 = color1;
            this.color2 = color2;
            this.cthresh = cthresh;
        }
        public CustomTile(int sector, float height, float radius, float scl, float cthresh, float colorRadiusMul, Color color1, Color color2, boolean heightStatic){
            this.sector = sector;
            this.height = height;
            this.radius = radius;
            this.scl = scl;
            this.color1 = color1;
            this.color2 = color2;
            this.cthresh = cthresh;
            this.colorRadiusMul = colorRadiusMul;
            this.heightStatic = heightStatic;
        }
        public CustomTile(int sector, float height, float radius, float scl, float cthresh, float colorRadiusMul, Color color1, Color color2, boolean heightStatic, boolean invert){
            this.sector = sector;
            this.height = height;
            this.radius = radius;
            this.scl = scl;
            this.color1 = color1;
            this.color2 = color2;
            this.cthresh = cthresh;
            this.colorRadiusMul = colorRadiusMul;
            this.heightStatic = heightStatic;
            this.invert = invert;
        }
    }
    public Planet planet;
    public float heightMul = 1.5f;
    public float heightOffset = -0.2f;
    public Seq<NoiseGen> noiseMeshes = new Seq<>();
    public boolean baseLight = true;
    public Color playerColor = Pal.accent;
    public Seq<DefaultBaseLight> defaultBaseLights = new Seq<>();
    public static double metalDstScl = 0.25;
    public float radius = 1;
    public Seq<CustomTile> customTiles = new Seq<>();
    public float baseLightMul = 1.2f;

    public float noiseHeight(Vec3 position, NoiseGen gen){
        return Simplex.noise3d(7 + gen.seed, gen.octaves, gen.persistence, gen.scale, 5f + position.x, 5f + position.y, 5f + position.z) * gen.mag / radius + (gen.radius - radius) / radius;
    }
    public Color noiseColor(Vec3 position, NoiseGen gen){
        return Simplex.noise3d(8 + gen.seed, gen.coct, gen.cper, gen.cscl, 5f + position.x, 5f + position.y, 5f + position.z) > gen.cthresh ? gen.color2 : gen.color1;
    }
    public float customHeight(Vec3 position, Seq<CustomTile> tiles){
        if(planet == null) return 0;
        float h = 0;
        for(int i = 0; i < tiles.size; i++){
            CustomTile tile = tiles.get(i);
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
    public float noiseHeightVisible(Vec3 position, Seq<NoiseGen> gens){
        float max = 0f;
        for(int i = 0; i < gens.size; i++){
            NoiseGen gen = gens.get(i);
            max = Math.max(max, noiseHeight(position, gen));
        }
        return max;
    }
    public Color noiseColorVisible(Vec3 position, Seq<NoiseGen> gens){
        if(gens.size <= 0) return Color.white;
        float max = 0f;
        int num = 0;
        for(int i = 0; i < gens.size; i++){
            NoiseGen gen = gens.get(i);
            float h = noiseHeight(position, gen);
            if(h > max){
                max = h;
                num = i;
            }
        }
        return noiseColor(position, gens.get(num));
    }
    public boolean noiseLightDisabled(Vec3 position, Seq<NoiseGen> gens){
        if(gens.size <= 0) return false;
        float max = 0f;
        int num = 0;
        for(int i = 0; i < gens.size; i++){
            NoiseGen gen = gens.get(i);
            float h = noiseHeight(position, gen);
            if(h >= max){
                max = h;
                num = i;
            }
        }
        return gens.get(num).baseLightDisabled;
    }

    @Override
    public float getHeight(Vec3 position){
        return noiseHeightVisible(position, noiseMeshes) * heightMul + heightOffset + customHeight(position, customTiles);
    }
    @Override
    public void getColor(Vec3 position, Color out){
        out.set(noiseColorVisible(position, noiseMeshes));
        customColorLerp(position, out, customTiles);
    }
    public void customColorLerp(Vec3 position, Color out, Seq<CustomTile> tiles){
        if(planet == null) return;
        for(int i = 0; i < tiles.size; i++){
            CustomTile tile = tiles.get(i);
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

    @Override
    public boolean isEmissive(){
        return baseLight;
    }
    private final boolean debug = false;
    @Override
    public void getEmissiveColor(Vec3 position, Color out){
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
        DefaultBaseLight defaultSet;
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

    //.a(!shine ? 1f : (0.75f + 0.25f * Mathf.sinDeg(System.currentTimeMillis() / 10000f)))
}
