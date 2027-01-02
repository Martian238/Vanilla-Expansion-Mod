package VanillaExpansion;
import arc.Core;
import arc.Events;
import arc.graphics.Color;
import arc.graphics.g2d.TextureRegion;
import mindustry.game.EventType;
import mindustry.game.Team;
import mindustry.ui.Fonts;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
/**
 * @author CN方柠檬FNM
 */
public final class Team2Loader {
    private Team2Loader() {}
    private static final boolean IS_DESKTOP = !mindustry.Vars.mobile;
    private static final int TEAM_COUNT = 9;
    private static final int BASE_TEAM_COUNT = 7;
    private static final int MY_TEAM_INDEX = 8;
    private static void setStaticFinalField(Field field, Object value) {
        try {
            if (IS_DESKTOP) {
                Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
                Field unsafeField = unsafeClass.getDeclaredField("theUnsafe");
                unsafeField.setAccessible(true);
                Object unsafe = unsafeField.get(null);
                Object base = unsafeClass.getMethod("staticFieldBase", Field.class).invoke(unsafe, field);
                long offset = (Long) unsafeClass.getMethod("staticFieldOffset", Field.class).invoke(unsafe, field);
                unsafeClass.getMethod("putObject", Object.class, long.class, Object.class)
                        .invoke(unsafe, base, offset, value);
            } else {
                field.set(null, value);
            }
        } catch (Exception e) {
            arc.util.Log.err("Failed to set static final field " + field.getName(), e);
        }
    }
    public static void load() {
        try {
            Class<?> teamClass = Team.all[0].getClass();
            Field allField = teamClass.getDeclaredField("all");
            allField.setAccessible(true);

            Team[] currentAll = Team.all;
            if (currentAll.length < TEAM_COUNT) {
                Team[] newAll = (Team[]) Array.newInstance(teamClass, TEAM_COUNT);
                System.arraycopy(currentAll, 0, newAll, 0, currentAll.length);
                for (int i = currentAll.length; i < TEAM_COUNT; i++) {
                    java.lang.reflect.Constructor<?> ctor = teamClass.getDeclaredConstructor(int.class, String.class);
                    ctor.setAccessible(true);
                    newAll[i] = (Team) ctor.newInstance(i, "team-" + i);
                }
                setStaticFinalField(allField, newAll);
            }
            Team myTeam = Team.all[MY_TEAM_INDEX];
            myTeam.name = "lacuna";
            myTeam.color.set(Color.valueOf("00ffce"));
            myTeam.setPalette(
                    Color.valueOf("00ffce"),
                    Color.valueOf("3ad2b5"),
                    Color.valueOf("189885")
            );
            if (!IS_DESKTOP) {
                myTeam.ignoreUnitCap = true;
            }
            Field baseField = teamClass.getDeclaredField("baseTeams");
            baseField.setAccessible(true);
            Team[] newBaseArr = (Team[]) Array.newInstance(teamClass, BASE_TEAM_COUNT);
            for (int i = 0; i < 6 && i < Team.baseTeams.length; i++) {
                newBaseArr[i] = Team.baseTeams[i];
            }
            newBaseArr[6] = myTeam;
            setStaticFinalField(baseField, newBaseArr);
            Events.on(EventType.ClientLoadEvent.class, e -> {
                TextureRegion region = Core.atlas.find("ve-lacuna");
                if (region != null && region.found()) {
                    Fonts.registerIcon("lacuna", "ve-lacuna", 0xE100, region);
                    myTeam.emoji = Fonts.getUnicodeStr("lacuna");
                }
            });
        } catch (Exception e) {
            arc.util.Log.err("Team2Loader failed", e);
        }
    }
}