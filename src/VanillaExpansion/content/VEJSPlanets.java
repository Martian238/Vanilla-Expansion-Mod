package VanillaExpansion.content;
import VanillaExpansion.expand.maps.NoisePlanetGenerator;
import arc.graphics.Color;
import arc.struct.Seq;
import mindustry.content.Planets;
import mindustry.game.Team;
import mindustry.gen.Musics;
import mindustry.graphics.Pal;
import mindustry.graphics.g3d.*;
import mindustry.maps.generators.BlankPlanetGenerator;
import mindustry.type.Planet;
import mindustry.type.SectorPreset;
import mindustry.world.meta.Attribute;
import mindustry.world.meta.Env;
public class VEJSPlanets {
    public static Planet sol2, cyclant, phoon, maress, sitrullus;
    public static Color cruxColor = Team.crux.color;
    public static Color lacunaColor = Color.valueOf("00ffce");
    public static Color zenithColor = Color.valueOf("ffa665").lerp(cruxColor, 0.5f);
    public static Color melonicColor = zenithColor.cpy().lerp(cruxColor, 0.5f);
    public static SectorPreset maressUnlock = VEJSSectors.retreatZone;
    public static void load(){
        sol2 = new Planet("sol2", Planets.sun, 12f){{
            bloom = true;
            accessible = true;
            alwaysUnlocked = false;
            iconColor = Color.valueOf("387aff");
            rotateTime = 600;
            solarSystem = this;
            visible = true;
            orbitRadius = 300;
            drawOrbit = false;
            orbitTime = 12000;
            meshLoader = () -> new MultiMesh(
                    new SunMesh(this,
                            6, 5, 0.3, 3, 1.2, 0.8, 1.1f,
                            Color.valueOf("387aff"), Color.valueOf("3896ff"),
                            Color.valueOf("4cc6ff"), Color.valueOf("4cc6ff"),
                            Color.valueOf("71e3ff"), Color.valueOf("8eeef4"))
            );
        }};
        cyclant = new Planet("cyclant", sol2, 1f, 3){{
            generator = new NoisePlanetGenerator(){{
                radius = 1f;
                noiseMeshes = Seq.with(
                        new NoiseGen(204, 6, 1f, 10, 0.5f, 1f, 0.5f,
                                Color.valueOf("c59a78"), Color.valueOf("909862"),
                                6, 0.5f, 1f, 0.5f, false),
                        new NoiseGen(3, 6, 1f, 6, 0.5f, 0.5f, 0.5f,
                                Color.valueOf("4d5ca420"), Color.valueOf("5867ac20"),
                                3, 0.5f, 2f, 0.5f, true),
                        new NoiseGen(2, 6, 0.982f, 8, 0.5f, 2f, 0.5f,
                                Color.valueOf("3c4448"), Color.valueOf("909862"),
                                8, 0.5f, 3f, 0.5f, false)
                );
                defaultBaseLights = Seq.with(
                        //待完成的战役图
                        new DefaultBaseLight(cruxColor, 85, 0.7f, true),//虹光岭
                        new DefaultBaseLight(cruxColor, 145, 1f, true),//阔刀要塞
                        new DefaultBaseLight(cruxColor, 10, 1f, true),//装配实验基地
                        new DefaultBaseLight(cruxColor, 199, 0.5f, true),//熔石海峡
                        new DefaultBaseLight(cruxColor, 101, 1f, true),//101 林地旁
                        new DefaultBaseLight(cruxColor, 173, 0.3f),//173 碳岩旁
                        new DefaultBaseLight(cruxColor, 92, 0.6f, true),//92 火山口旁
                        new DefaultBaseLight(cruxColor, 140, 0.6f, true),//140 堡垒港旁
                        new DefaultBaseLight(cruxColor, 257, 1f, true),//沁湖
                        new DefaultBaseLight(cruxColor, 133, 0.8f),//辐射域
                        new DefaultBaseLight(cruxColor, 73, 0.7f),//边塞油田
                        new DefaultBaseLight(cruxColor, 96, 0.5f, true),//盐水库
                        new DefaultBaseLight(cruxColor, 84, 0.7f, true),//通讯塔

                        //装饰
                        new DefaultBaseLight(cruxColor, 105, 0.7f, true),
                        new DefaultBaseLight(cruxColor, 43, 0.7f, true),
                        new DefaultBaseLight(cruxColor, 246, 0.7f, true),
                        new DefaultBaseLight(cruxColor, 27, 0.7f, true),
                        new DefaultBaseLight(cruxColor, 244, 0.7f, true),
                        new DefaultBaseLight(cruxColor, 89, 0.5f),
                        new DefaultBaseLight(cruxColor, 235, 0.5f),
                        new DefaultBaseLight(cruxColor, 234, 0.5f),
                        new DefaultBaseLight(cruxColor, 69, 0.5f),
                        new DefaultBaseLight(cruxColor, 225, 0.5f),
                        new DefaultBaseLight(cruxColor, 179, 0.5f),
                        new DefaultBaseLight(cruxColor, 180, 0.5f),
                        new DefaultBaseLight(cruxColor, 181, 0.5f),
                        new DefaultBaseLight(cruxColor, 231, 0.5f),
                        new DefaultBaseLight(cruxColor, 126, 0.5f),
                        new DefaultBaseLight(cruxColor, 226, 0.5f),
                        new DefaultBaseLight(cruxColor, 41, 0.5f),
                        new DefaultBaseLight(cruxColor, 220, 0.5f),
                        new DefaultBaseLight(cruxColor, 40, 0.5f),
                        new DefaultBaseLight(cruxColor, 100, 0.5f),
                        new DefaultBaseLight(cruxColor, 252, 0.5f),
                        new DefaultBaseLight(cruxColor, 28, 0.5f),
                        new DefaultBaseLight(cruxColor, 253, 0.5f),
                        new DefaultBaseLight(cruxColor, 46, 0.3f),
                        new DefaultBaseLight(cruxColor, 187, 0.3f),
                        new DefaultBaseLight(cruxColor, 58, 0.3f),
                        new DefaultBaseLight(cruxColor, 42, 0.3f),
                        new DefaultBaseLight(cruxColor, 79, 0.3f),
                        new DefaultBaseLight(cruxColor, 256, 0.3f),
                        new DefaultBaseLight(cruxColor, 1, 0.3f),
                        new DefaultBaseLight(cruxColor, 97, 0.3f),
                        new DefaultBaseLight(cruxColor, 134, 0.3f),
                        new DefaultBaseLight(cruxColor, 211, 0.3f),
                        new DefaultBaseLight(cruxColor, 260, 0.3f),
                        new DefaultBaseLight(cruxColor, 254, 0.3f),
                        new DefaultBaseLight(cruxColor, 114, 0.3f),

                        //已完成的战役图
                        new DefaultBaseLight(cruxColor, 20, 0.3f, true),//湿地
                        new DefaultBaseLight(cruxColor, 95, 0.3f),//火山口
                        new DefaultBaseLight(cruxColor, 230, 0.5f),//蘑菇
                        new DefaultBaseLight(cruxColor, 222, 0.5f),//戈壁滩
                        new DefaultBaseLight(cruxColor, 143, 1f),//研究所
                        new DefaultBaseLight(cruxColor, 53, 0.3f),//岩硅
                        new DefaultBaseLight(cruxColor, 227, 0.3f),//矿山
                        new DefaultBaseLight(cruxColor, 98, 0.5f),//残垣
                        new DefaultBaseLight(cruxColor, 228, 1.3f, true),//核电站
                        new DefaultBaseLight(cruxColor, 24, 1f, true),//试爆区
                        new DefaultBaseLight(cruxColor, 229, 1f, true),//空间站
                        new DefaultBaseLight(cruxColor, 245, 1.3f, true),//驿站
                        new DefaultBaseLight(cruxColor, 224, 1f, true)//撤离区
                );
                customTiles = Seq.with(
                        //雪山
                        new CustomTile(228, 0.3f, 0.15f, 1f,
                                Color.valueOf("ffffffaa"), Color.valueOf("453d57aa")),
                        new CustomTile(227, 0.45f, 0.1f, 1f,
                                Color.valueOf("ffffffaa"), Color.valueOf("453d57aa")),
                        new CustomTile(24, 0.2f, 0.1f, 1f,
                                Color.valueOf("ffffffaa"), Color.valueOf("453d57aa")),
                        new CustomTile(225, 0.1f, 0.15f, 0.7f,
                                Color.valueOf("ffffffaa"), Color.valueOf("453d57aa")),
                        new CustomTile(70, 0.1f, 0.1f, 0.5f,
                                Color.valueOf("ffffffaa"), Color.valueOf("453d57aa")),
                        //页岩
                        new CustomTile(222, -0.1f, 0.15f, 1f, 0.5f,
                                Color.valueOf("c59a78"), Color.valueOf("6b699c")),
                        new CustomTile(143, 0f, 0.1f, 0.3f, 0.5f,
                                Color.valueOf("c59a78"), Color.valueOf("6b699c")),
                        new CustomTile(98, 0f, 0.2f, 0.3f, 0.65f,
                                Color.valueOf("c59a78"), Color.valueOf("6b699c")),
                        new CustomTile(270, 0f, 0.2f, 1f, 0.5f,
                                Color.valueOf("c59a78"), Color.valueOf("6b699c")),
                        new CustomTile(260, -0.1f, 0.15f, 1f, 0.6f,
                                Color.valueOf("c59a78"), Color.valueOf("6b699c")),
                        new CustomTile(133, -0.1f, 0.2f, 1f, 0.6f,
                                Color.valueOf("c59a78"), Color.valueOf("6b699c")),
                        new CustomTile(73, -0.1f, 0.15f, 1f, 0.55f,
                                Color.valueOf("c59a78"), Color.valueOf("6b699c")),
                        new CustomTile(30, -0.3f, 0.1f, 1f, 0.5f,
                                Color.valueOf("54545b"), Color.valueOf("6b699c")),
                        new CustomTile(261, -0.2f, 0.2f, 1f, 0.5f,
                                Color.valueOf("c59a78"), Color.valueOf("6b699c")),
                        new CustomTile(262, -0.3f, 0.15f, 1f, 0.5f,
                                Color.valueOf("54545b"), Color.valueOf("6b699c"))
                );
            }};
            meshLoader = () -> new HexMesh(this, 6);
            solarSystem = sol2;
            iconColor = Color.valueOf("90dbff");
            orbitRadius = 90f;
            orbitTime = 12000f;
            rotateTime = 1200f;
            hasAtmosphere = true;
            updateLighting = true;
            lightSrcFrom = 0.2f;
            lightSrcTo = 0.8f;
            lightDstFrom = 0.35f;
            lightDstTo = 0.85f;
            atmosphereRadIn = 0.02f;
            atmosphereRadOut = 0.4f;
            atmosphereColor = Color.valueOf("90dbff80");
            lightColor = Color.valueOf("3fc2ff80");
            landCloudColor = Color.valueOf("938c9c7f");
            drawOrbit = true;
            tidalLock = false;
            bloom = true;
            visible = true;
            minZoom = 0.001f;
            maxZoom = 10f;
            accessible = true;
            allowSelfSectorLaunch = false;
            defaultAttributes.set(Attribute.spores, -1f);
            ruleSetter = rules -> {
                rules.coreDestroyClear = true;
                rules.worldProcessorPlayerLink = true;
                rules.unitPayloadsExplode = true;
                rules.hideSpawns = false;
                rules.logicUnitDeconstruct = true;
                rules.randomWaveAI = false;
                rules.planet = cyclant;
            };
            defaultCore = VEJSBlocks.isoCore1;
            sectorSeed = 0;
            alwaysUnlocked = true;
            startSector = 170;
            clearSectorOnLose = true;
            allowSectorInvasion = false;
            allowLaunchToNumbered = false;
            allowCampaignRules = true;
            showRtsAIRule = false;
            enemyCoreSpawnReplace = true;
            allowLaunchSchematics = true;
            launchMusic = Musics.game4;
            allowLaunchLoadout = true;
            launchCapacityMultiplier = 0.5f;
            prebuildBase = true;
            defaultEnv = Env.terrestrial | Env.groundWater | Env.oxygen | Env.groundOil;
            cloudMeshLoader = () -> new MultiMesh(
                    new HexSkyMesh(this,
                            9, 2.8f, 0.07f, 5, Color.valueOf("938c9cd0"),
                            2, 0.42f, 0.9f, 0.43f),
                    new HexSkyMesh(this,
                            19, 1f, 0.15f, 5, Color.valueOf("b8c1e050"),
                            2, 0.4f, 0.5f, 0.45f),
                    new HexSkyMesh(this,
                            29, 0.6f, 0.2f, 5, Color.valueOf("c7e5ff30"),
                            2, 0.38f, 0.3f, 0.47f),
                    new HexSkyMesh(this,
                            39, 0.8f, 0.25f, 5, Color.valueOf("b8c1e020"),
                            2, 0.38f, 0.3f, 0.6f),
                    new HexSkyMesh(this,
                            49, 1.2f, 0.3f, 5, Color.valueOf("c7e5ff10"),
                            2, 0.38f, 0.3f, 0.75f)
            );
            /*
            meshLoader = () -> new MultiMesh(
                    new NoiseMesh(this,
                            204, 6, 1f, 10, 0.5f, 1f, 0.5f,
                            Color.valueOf("c59a78"), Color.valueOf("909862"),
                            6, 0.5f, 1f, 0.5f),
                    new NoiseMesh(this,
                            3, 6, 1f, 6, 0.5f, 0.5f, 0.5f,
                            Color.valueOf("4d5ca420"), Color.valueOf("5867ac20"),
                            3, 0.5f, 2f, 0.5f),
                    new NoiseMesh(this,
                            2, 6, 0.982f, 8, 0.5f, 2f, 0.5f,
                            Color.valueOf("3c4448"), Color.valueOf("909862"),
                            8, 0.5f, 3f, 0.5f),
                    new SunMesh(this,
                            2, 6, 0.5, 0.01, 1.2, 1.5, 1.1f,
                            Color.valueOf("ffa665"), Color.valueOf("feb380"))
            );
             */
        }};
        if(cyclant.generator instanceof NoisePlanetGenerator n){
            n.planet = cyclant;
        }
        phoon = new Planet("phoon", cyclant, 0.2f, 1){{
            generator = new BlankPlanetGenerator();
            solarSystem = sol2;
            iconColor = Color.valueOf("989aa4");
            orbitRadius = 4.5f;
            orbitTime = 1000f;
            rotateTime = 1000f;
            hasAtmosphere = true;
            updateLighting = false;
            atmosphereRadIn = 0.01f;
            atmosphereRadOut = 0.02f;
            atmosphereColor = Color.valueOf("989aa422");
            lightColor = Color.valueOf("b0bac0dd");
            landCloudColor = Color.valueOf("989aa4f");
            drawOrbit = true;
            tidalLock = true;
            bloom = true;
            visible = true;
            camRadius = 0.25f;
            minZoom = 0.2f;
            maxZoom = 3f;
            accessible = true;
            allowSelfSectorLaunch = false;
            defaultAttributes.set(Attribute.spores, -1f);
            ruleSetter = rules -> {
                rules.coreDestroyClear = true;
                rules.worldProcessorPlayerLink = true;
                rules.unitPayloadsExplode = true;
                rules.hideSpawns = false;
                rules.logicUnitDeconstruct = true;
                rules.randomWaveAI = false;
                rules.planet = phoon;
            };
            defaultCore = VEJSBlocks.isoCore1;
            sectorSeed = 0;
            alwaysUnlocked = true;
            startSector = 0;
            clearSectorOnLose = true;
            allowSectorInvasion = false;
            allowLaunchToNumbered = false;
            allowCampaignRules = true;
            showRtsAIRule = true;
            enemyCoreSpawnReplace = true;
            allowLaunchSchematics = true;
            launchMusic = Musics.game4;
            allowLaunchLoadout = true;
            launchCapacityMultiplier = 0.5f;
            prebuildBase = false;
            defaultEnv = Env.terrestrial | Env.groundWater | Env.oxygen | Env.groundOil;
            meshLoader = () -> new MultiMesh(
                    new NoiseMesh(this,
                            204, 2, 0.2f, 5, 0.5f, 1f, 0.5f,
                            Color.valueOf("b0bac0"), Color.valueOf("989aa4"),
                            4, 0.5f, 0.1f, 0.5f),
                    new NoiseMesh(this,
                            3, 2, 0.2f, 3, 0.5f, 0.5f, 0.5f,
                            Color.valueOf("989aa4"), Color.valueOf("6e7080"),
                            4, 0.5f, 0.1f, 0.5f)
            );
        }};
        maress = new Planet("maress", sol2, 0.75f, 3){{
            generator = new NoisePlanetGenerator(){{
                radius = 0.75f;
                heightMul = 2f;
                noiseMeshes = Seq.with(
                        new NoiseGen(177, 5, 0.733f, 10, 0.5f, 2f, 0.3f,
                                Color.valueOf("ba754e"), Color.valueOf("88624c40"),
                                6, 0.5f, 1f, 0.5f, false),
                        new NoiseGen(995, 5, 0.558f, 6, 0.5f, 0.1f, 0.5f,
                                Color.valueOf("c2c2c290"), Color.valueOf("b6a49990"),
                                6, 0.5f, 1.25f, 0.5f, false)
                );
                defaultBaseLights = Seq.with(
                        //主线
                        new DefaultBaseLight(cruxColor, 2, 0.3f, maressUnlock),//临时阵地
                        new DefaultBaseLight(cruxColor, 109, 0.8f, maressUnlock),//工业枢纽
                        new DefaultBaseLight(cruxColor, 202, 0.8f, maressUnlock),//备战总部
                        new DefaultBaseLight(cruxColor, 203, 1f, maressUnlock),//复现
                        new DefaultBaseLight(cruxColor, 239, 0.5f, maressUnlock),//暗岩哨站
                        new DefaultBaseLight(cruxColor, 68, 0.6f, maressUnlock),//地壳裂隙
                        new DefaultBaseLight(cruxColor, 129, 0.7f, maressUnlock),//热能电厂
                        new DefaultBaseLight(cruxColor, 94, 0.7f, maressUnlock),//观测站
                        new DefaultBaseLight(cruxColor, 29, 0.7f, maressUnlock),//三号厂区

                        //支线
                        new DefaultBaseLight(lacunaColor, 188, 0.3f, maressUnlock, false),
                        new DefaultBaseLight(lacunaColor, 131, 0.4f, maressUnlock, false),
                        new DefaultBaseLight(lacunaColor, 199, 0.4f, maressUnlock, false),
                        new DefaultBaseLight(lacunaColor, 229, 0.5f, maressUnlock, false),
                        new DefaultBaseLight(lacunaColor, 89, 0.3f, maressUnlock, true),
                        new DefaultBaseLight(lacunaColor, 149, 0.3f, maressUnlock, true),

                        //装饰：Crux
                        new DefaultBaseLight(cruxColor, 0, 0.3f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 34, 0.3f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 33, 0.3f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 52, 0.5f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 168, 0.3f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 171, 0.3f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 36, 0.3f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 179, 0.3f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 50, 0.3f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 110, 0.3f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 20, 0.3f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 200, 0.3f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 83, 0.2f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 196, 0.2f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 48, 0.2f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 49, 0.2f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 107, 0.2f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 259, 0.3f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 258, 0.3f, maressUnlock),
                        new DefaultBaseLight(cruxColor, 235, 0.3f, maressUnlock),

                        //装饰：Lacuna
                        new DefaultBaseLight(lacunaColor, 35, 0.5f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 165, 0.3f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 172, 0.3f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 54, 0.3f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 263, 0.2f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 19, 0.3f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 198, 0.4f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 143, 0.3f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 142, 0.3f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 10, 0.3f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 233, 0.3f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 225, 0.4f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 66, 0.5f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 122, 0.6f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 226, 0.3f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 247, 0.3f, maressUnlock),
                        new DefaultBaseLight(lacunaColor, 93, 0.2f, maressUnlock)

                );
            }};
            meshLoader = () -> new HexMesh(this, 6);
            solarSystem = sol2;
            iconColor = Color.valueOf("de8a5b");
            orbitRadius = 120f;
            orbitTime = 18475f;
            rotateTime = 1100f;
            hasAtmosphere = true;
            updateLighting = true;
            lightSrcFrom = 0.2f;
            lightSrcTo = 1.4f;
            lightDstFrom = 0f;
            lightDstTo = 1.2f;
            atmosphereRadIn = 0.02f;
            atmosphereRadOut = 0.15f;
            atmosphereColor = Color.valueOf("e69663");
            lightColor = Color.valueOf("e69663dd");
            landCloudColor = Color.valueOf("b6a49911");
            drawOrbit = true;
            tidalLock = false;
            bloom = true;
            visible = true;
            minZoom = 0.001f;
            maxZoom = 10f;
            accessible = true;
            allowSelfSectorLaunch = false;
            defaultAttributes.set(Attribute.spores, -1f);
            ruleSetter = rules -> {
                rules.coreDestroyClear = true;
                rules.worldProcessorPlayerLink = true;
                rules.unitPayloadsExplode = true;
                rules.hideSpawns = false;
                rules.logicUnitDeconstruct = true;
                rules.randomWaveAI = true;
                rules.planet = maress;
            };
            defaultCore = VEJSBlocks.isoCore1;
            sectorSeed = 0;
            alwaysUnlocked = true;
            startSector = 43;
            clearSectorOnLose = true;
            allowSectorInvasion = false;
            allowLaunchToNumbered = false;
            allowCampaignRules = true;
            showRtsAIRule = false;
            enemyCoreSpawnReplace = true;
            allowLaunchSchematics = true;
            launchMusic = Musics.game8;
            allowLaunchLoadout = true;
            launchCapacityMultiplier = 0.5f;
            prebuildBase = true;
            defaultEnv = Env.terrestrial | Env.groundWater | Env.oxygen;
            cloudMeshLoader = () -> new MultiMesh(
                    new HexSkyMesh(this,
                            78, 1f, 0.12f, 5, Color.valueOf("b6a49933"),
                            2, 0.4f, 0.5f, 0.45f),
                    new HexSkyMesh(this,
                            77, 3f, 0.07f, 5, Color.valueOf("de8a5b22"),
                            2, 0.4f, 0.9f, 0.45f)
            );
            /*
            meshLoader = () -> new MultiMesh(
                    new NoiseMesh(this,
                            177, 5, 0.733f, 10, 0.5f, 2f, 0.3f,
                            Color.valueOf("ba754e"), Color.valueOf("88624c40"),
                            6, 0.5f, 1f, 0.5f),
                    new NoiseMesh(this,
                            995, 5, 0.708f, 6, 0.5f, 0.1f, 0.5f,
                            Color.valueOf("c2c2c290"), Color.valueOf("b6a49990"),
                            6, 0.5f, 1.25f, 0.5f),
                    new NoiseMesh(this,
                            994, 5, 0.5f, 6, 0.5f, 0.1f, 0.05f,
                            Color.valueOf("2d2f39"), Color.valueOf("00ffce"),
                            10, 0.5f, 10f, 0.5f)
            );
             */
        }};
        if(maress.generator instanceof NoisePlanetGenerator n){
            n.planet = maress;
        }
        sitrullus = new Planet("sitrullus", sol2, 0.6f, 2){{
            generator = new NoisePlanetGenerator(){{
                radius = 0.6f;
                heightMul = 1;
                heightOffset = 0;
                noiseMeshes = Seq.with(
                        new NoiseGen(117, 5, 0.6f, 10, 0.5f, 2f, 0.2f,
                                Color.valueOf("ff555520"), Color.valueOf("cc343420"),
                                5, 0.5f, 1.5f, 0.5f, false),
                        new NoiseGen(128, 5, 0.39f, 10, 0.5f, 1f, 0.5f,
                                Color.valueOf("88c961"), Color.valueOf("5ba232"),
                                1, 0.5f, 1f, 0.5f, false),
                        new NoiseGen(128, 5, 0.5f, 10, 0.5f, 1f, 0.33f,
                                Color.valueOf("ddf5b0"), Color.valueOf("edf5b0"),
                                1, 0.5f, 1f, 0.5f, false)
                );
                defaultBaseLights = Seq.with(
                        //防线
                        new DefaultBaseLight(melonicColor, 18, 0.3f, true, true),
                        new DefaultBaseLight(melonicColor, 48, 0.3f, true, true),
                        new DefaultBaseLight(melonicColor, 17, 0.3f, true, true),
                        new DefaultBaseLight(melonicColor, 59, 0.3f, true, true),
                        new DefaultBaseLight(melonicColor, 82, 0.3f, true, true),
                        new DefaultBaseLight(melonicColor, 83, 0.3f, true, true),
                        new DefaultBaseLight(melonicColor, 19, 0.3f, true, true),
                        //分基地
                        new DefaultBaseLight(zenithColor, 34, 0.2f, null, true),
                        new DefaultBaseLight(zenithColor, 14, 0.2f, null, true),
                        new DefaultBaseLight(zenithColor, 12, 0.2f, null, true),
                        new DefaultBaseLight(zenithColor, 13, 0.2f, null, true),
                        new DefaultBaseLight(zenithColor, 80, 0.2f, null, true),
                        new DefaultBaseLight(zenithColor, 56, 0.2f, null, true),
                        new DefaultBaseLight(zenithColor, 82, 0.2f, null, true),
                        new DefaultBaseLight(zenithColor, 70, 0.4f, null, true),
                        new DefaultBaseLight(zenithColor, 69, 0.4f, null, true),
                        new DefaultBaseLight(zenithColor, 67, 0.4f, null, true),
                        new DefaultBaseLight(zenithColor, 7, 0.2f, null, false),
                        new DefaultBaseLight(zenithColor, 89, 0.5f, null, false),
                        //总部
                        new DefaultBaseLight(zenithColor, 2, 1.6f, null, true),
                        new DefaultBaseLight(zenithColor, 46, 1.1f, null, true),
                        new DefaultBaseLight(zenithColor, 45, 1.1f, null, true),
                        new DefaultBaseLight(zenithColor, 44, 1.1f, null, true),
                        new DefaultBaseLight(zenithColor, 43, 1.1f, null, true),
                        new DefaultBaseLight(zenithColor, 42, 1.1f, null, true)
                );
                customTiles = Seq.with(
                        //瓜瓤
                        new CustomTile(15, 0, 0.2f, 1, 0.5f, 1.25f,
                                Color.valueOf("ff555520"), Color.valueOf("cc343420"), false),
                        new CustomTile(67, -0.1f, 1f, 0.5f, 0.5f, 1.25f,
                                Color.valueOf("e77575"), Color.valueOf("cc6363"), false, true),
                        //菌落
                        new CustomTile(51, -0.3f, 0.4f, 1f, 1f, 1.5f,
                                Color.valueOf("7c4b80"), Color.valueOf("67539b80"), false),
                        new CustomTile(20, -0.2f, 0.25f, 0.8f, 0.7f, 1.5f,
                                Color.valueOf("7c4b80"), Color.valueOf("67539b80"), false),
                        new CustomTile(74, -0.2f, 0.25f, 0.6f, 0.5f, 1.5f,
                                Color.valueOf("7c4b80"), Color.valueOf("67539b80"), false),
                        new CustomTile(21, -0.1f, 0.25f, 0.6f, 0.5f, 1.5f,
                                Color.valueOf("7c4b80"), Color.valueOf("67539b80"), false),
                        new CustomTile(8, -0.1f, 0.3f, 0.8f, 0.3f, 1.5f,
                                Color.valueOf("7c4b80"), Color.valueOf("67539b80"), false),
                        new CustomTile(47, -0.1f, 0.2f, 0.5f, 0.3f, 1.5f,
                                Color.valueOf("7c4b80"), Color.valueOf("67539b80"), false),
                        new CustomTile(3, 0f, 0.2f, 0.4f, 0.3f, 1.5f,
                                Color.valueOf("7c4b80"), Color.valueOf("67539b80"), false),
                        new CustomTile(83, 0f, 0.2f, 0.2f, 0.3f, 1.5f,
                                Color.valueOf("7c4b80"), Color.valueOf("67539b80"), false),
                        new CustomTile(72, 0f, 0.2f, 0.4f, 0.6f, 2f,
                                Color.valueOf("7c4b80"), Color.valueOf("67539b80"), false),
                        new CustomTile(76, 0f, 0.3f, 0.5f, 0.6f, 2f,
                                Color.valueOf("7c4b80"), Color.valueOf("67539b80"), false),
                        new CustomTile(39, 0f, 0.2f, 0.4f, 0.8f, 1.5f,
                                Color.valueOf("7c4b80"), Color.valueOf("67539b80"), false),
                        new CustomTile(60, 0f, 0.2f, 0.4f, 1f, 1.5f,
                                Color.valueOf("7c4b80"), Color.valueOf("67539b80"), false),
                        new CustomTile(86, 0f, 0.2f, 0.3f, 1f, 1.5f,
                                Color.valueOf("7c4b80"), Color.valueOf("67539b80"), false),
                        new CustomTile(54, 0f, 0.22f, 0.7f, 1f, 2f,
                                Color.valueOf("7c4b80"), Color.valueOf("67539b80"), false),
                        new CustomTile(61, 0f, 0.18f, 0.4f, 1f, 1.5f,
                                Color.valueOf("7c4b80"), Color.valueOf("67539b80"), false),
                        new CustomTile(51, 0f, 0.6f, 0.23f, 0.5f, 1f,
                                Color.valueOf("ffffff00"), Color.valueOf("f5d7ff00"), false),
                        new CustomTile(74, 0f, 0.4f, 0.2f, 0.5f, 1f,
                                Color.valueOf("ffffff00"), Color.valueOf("f5d7ff00"), false),
                        new CustomTile(54, 0f, 0.2f, 0.2f, 0.5f, 1f,
                                Color.valueOf("ffffff00"), Color.valueOf("f5d7ff00"), false),
                        //瓜皮山
                        new CustomTile(69, 0.15f, 0.25f, 0.85f, 0, 1.25f,
                                Color.valueOf("5ba232"), Color.valueOf("edf5b0"), false),
                        new CustomTile(91, 0.05f, 0.2f, 0.85f, 0, 1.25f,
                                Color.valueOf("5ba232"), Color.valueOf("edf5b0"), false),
                        new CustomTile(68, 0.1f, 0.3f, 0.85f, 0, 1.25f,
                                Color.valueOf("88c961"), Color.valueOf("edf5b0"), false),
                        new CustomTile(70, 0.1f, 0.25f, 0.85f, 0, 1.25f,
                                Color.valueOf("5ba232"), Color.valueOf("edf5b0"), false),
                        new CustomTile(71, 0.1f, 0.2f, 0.85f, 0, 1.25f,
                                Color.valueOf("88c961"), Color.valueOf("edf5b0"), false),
                        new CustomTile(69, 0.25f, 0.2f, 1, 1, 1.25f,
                                Color.valueOf("5ba232"), Color.valueOf("edf5b0"), false),
                        new CustomTile(91, 0.1f, 0.15f, 1, 1, 1.25f,
                                Color.valueOf("5ba232"), Color.valueOf("edf5b0"), false),
                        new CustomTile(68, 0.2f, 0.25f, 1, 1, 1.25f,
                                Color.valueOf("5ba232"), Color.valueOf("ddf5b0"), false),
                        new CustomTile(70, 0.2f, 0.2f, 1, 1, 1.25f,
                                Color.valueOf("5ba232"), Color.valueOf("edf5b0"), false),
                        new CustomTile(71, 0.2f, 0.13f, 1, 1, 1.25f,
                                Color.valueOf("5ba232"), Color.valueOf("ddf5b0"), false),
                        //分基地
                        new CustomTile(37, -0.5f, 0.14f, 1, 1, 1,
                                Pal.darkerMetal, Pal.darkestMetal, true),
                        new CustomTile(67, -0.5f, 0.14f, 1, 0, 1,
                                Pal.darkerMetal, Pal.darkestMetal, true),
                        new CustomTile(70, -0.48f, 0.14f, 1, 1, 1,
                                Pal.darkerMetal, Pal.darkestMetal, true),
                        new CustomTile(69, -0.48f, 0.14f, 1, 0, 1,
                                Pal.darkerMetal, Pal.darkestMetal, true),
                        new CustomTile(89, -0.5f, 0.14f, 1, 0, 1,
                                Pal.darkerMetal, Pal.darkestMetal, true),
                        new CustomTile(82, -0.49f, 0.14f, 1, 1, 1,
                                Pal.darkerMetal, Pal.darkestMetal, true),
                        new CustomTile(56, -0.49f, 0.14f, 1, 1, 1,
                                Pal.darkerMetal, Pal.darkestMetal, true),
                        new CustomTile(80, -0.5f, 0.14f, 1, 1, 1,
                                Pal.darkerMetal, Pal.darkestMetal, true),
                        new CustomTile(13, -0.5f, 0.14f, 1, 1, 1,
                                Pal.darkerMetal, Pal.darkestMetal, true),
                        //总部
                        new CustomTile(2, -0.5f, 0.3f, 1, 0, 1,
                                Pal.darkerMetal, Pal.darkestMetal, true),
                        new CustomTile(46, -0.5f, 0.14f, 1, 1, 1,
                                Pal.darkerMetal, Pal.darkestMetal, true),
                        new CustomTile(45, -0.5f, 0.14f, 1, 1, 1,
                                Pal.darkerMetal, Pal.darkestMetal, true),
                        new CustomTile(44, -0.5f, 0.14f, 1, 1, 1,
                                Pal.darkerMetal, Pal.darkestMetal, true),
                        new CustomTile(43, -0.5f, 0.14f, 1, 1, 1,
                                Pal.darkerMetal, Pal.darkestMetal, true),
                        new CustomTile(42, -0.5f, 0.14f, 1, 1, 1,
                                Pal.darkerMetal, Pal.darkestMetal, true)
                );
            }};
            meshLoader = () -> new HexMesh(this, 5);
            solarSystem = sol2;
            iconColor = Color.valueOf("88c961");
            orbitRadius = 105f;
            orbitTime = 15122f;
            rotateTime = 1800f;
            hasAtmosphere = true;
            updateLighting = true;
            lightSrcFrom = 0f;
            lightSrcTo = 1f;
            lightDstFrom = 0f;
            lightDstTo = 1f;
            atmosphereRadIn = 0.01f;
            atmosphereRadOut = 0.1f;
            atmosphereColor = Color.valueOf("88c96180");
            lightColor = Color.valueOf("ff555550");
            landCloudColor = Color.valueOf("daf9c87f");
            drawOrbit = true;
            tidalLock = false;
            bloom = true;
            visible = true;
            minZoom = 1.2f;
            maxZoom = 10f;
            accessible = true;
            allowSelfSectorLaunch = false;
            defaultAttributes.set(Attribute.spores, 0.5f);
            defaultAttributes.set(Attribute.water, 2f);
            ruleSetter = rules -> {
                rules.coreDestroyClear = true;
                rules.worldProcessorPlayerLink = true;
                rules.unitPayloadsExplode = true;
                rules.hideSpawns = false;
                rules.logicUnitDeconstruct = true;
                rules.randomWaveAI = true;
                rules.pauseDisabled = true;
                rules.planet = sitrullus;
            };
            defaultCore = VEJSBlocks.genCore;
            sectorSeed = 0;
            alwaysUnlocked = true;
            startSector = 15;
            clearSectorOnLose = true;
            allowSectorInvasion = false;
            allowLaunchToNumbered = false;
            allowCampaignRules = false;
            showRtsAIRule = false;
            enemyCoreSpawnReplace = false;
            allowLaunchSchematics = true;
            launchMusic = Musics.game8;
            allowLaunchLoadout = true;
            launchCapacityMultiplier = 0.25f;
            prebuildBase = true;
            defaultEnv = Env.terrestrial | Env.groundWater | Env.oxygen | Env.spores;
            /*
            cloudMeshLoader = () -> new MultiMesh(
                    new HexSkyMesh(this,
                            574, 0.3f, 0.08f, 4, Color.valueOf("daf9c840"),
                            2, 0.42f, 0.9f, 0.43f),
                    new HexSkyMesh(this,
                            73, 0.2f, 0.1f, 4, Color.valueOf("edffe220"),
                            2, 0.42f, 0.9f, 0.43f)
            );
            meshLoader = () -> new MultiMesh(
                    new NoiseMesh(this,
                            73, 5, 0.609f, 10, 0.5f, 12f, 0f,
                            Color.valueOf("ff555520"), Color.valueOf("9e78dc80"),
                            1, 0.5f, 1f, 0.5f),
                    new NoiseMesh(this,
                            117, 5, 0.6f, 10, 0.5f, 2f, 0.2f,
                            Color.valueOf("ff555520"), Color.valueOf("cc343420"),
                            5, 0.5f, 1.5f, 0.5f),
                    new NoiseMesh(this,
                            128, 5, 0.585f, 10, 0.5f, 1f, 0.4f,
                            Color.valueOf("88c961"), Color.valueOf("5ba232"),
                            1, 0.5f, 1f, 0.5f),
                    new NoiseMesh(this,
                            128, 5, 0.59f, 10, 0.5f, 1f, 0.33f,
                            Color.valueOf("ddf5b0"), Color.valueOf("edf5b0"),
                            1, 0.5f, 1f, 0.5f)
            );
             */
        }};
        if(sitrullus.generator instanceof NoisePlanetGenerator n){
            n.planet = sitrullus;
        }
    }
}
