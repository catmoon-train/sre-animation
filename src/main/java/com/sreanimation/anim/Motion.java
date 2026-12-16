package com.sreanimation.anim;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import org.joml.Quaternionf;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class Motion {

    private static final Set<String> NOTICES = ConcurrentHashMap.newKeySet();
    private static final Map<Item, Integer> KNOWN = new ConcurrentHashMap<>();
    private static int loadedSamples;
    private static int loadedGroups;

    /** 动作表按槽位排布：组内顺序与 {@link Catalog#NAMES} 一致，缺失的组整块保持 0。 */
    private static final float[][] KEYS = read();

    private static float[][] read() {
        float[][] table = new float[Catalog.SLOTS * Catalog.ROWS_PER_DRINK][9];
        boolean any = false;
        Catalog.Group[] groups = Catalog.groups();
        for (int gi = 0; gi < groups.length; gi++) {
            if (!Catalog.GROUP_ENABLED[gi]) {
                continue;
            }
            Catalog.Group group = groups[gi];
            int base = Catalog.GROUP_START[gi] * Catalog.ROWS_PER_DRINK;
            int rows = group.drinks().length * Catalog.ROWS_PER_DRINK;
            try (var in = Motion.class.getResourceAsStream("/sre_animation/motion/" + group.id() + ".csv")) {
                if (in == null) {
                    continue;
                }
                var r = new BufferedReader(new InputStreamReader(in, StandardCharsets.US_ASCII));
                for (int i = 0; i < rows; i++) {
                    String[] line = r.readLine().split(",");
                    for (int j = 0; j < 9; j++) {
                        table[base + i][j] = Float.parseFloat(line[j]);
                    }
                }
                loadedSamples += rows;
                loadedGroups++;
                any = true;
            } catch (IOException | RuntimeException ex) {
                // 该组动作表缺失或损坏：整组保持静默不可用，不影响其他组
            }
        }
        return any ? table : null;
    }

    public static void log(String msg) {
        if (NOTICES.add(msg)) {
            System.out.println("[SRE Animation] " + msg);
        }
    }

    public static void start() {
        log(KEYS == null
                ? "ERROR: motion data missing"
                : "Client ready. Loaded " + loadedSamples + " motion samples from " + loadedGroups
                        + " group(s): " + Catalog.enabledSummary());
    }

    /** 物品 id（命名空间:路径）到动作表槽位。 */
    private static int parse(String id) {
        return switch (id) {
            case "wathe:champagne", "starrailexpress:champagne", "trainmurdermystery:champagne" -> 0;
            case "wathe:cosmopolitan", "starrailexpress:cosmopolitan", "trainmurdermystery:cosmopolitan" -> 1;
            case "wathe:martini", "starrailexpress:martini", "trainmurdermystery:martini" -> 2;
            case "wathe:mojito", "starrailexpress:mojito", "trainmurdermystery:mojito" -> 3;
            case "wathe:old_fashioned", "starrailexpress:old_fashioned", "trainmurdermystery:old_fashioned" -> 4;
            case "watheextended:cotton_candy_shake" -> 5;
            case "watheextended:galaxy_fizz" -> 6;
            case "watheextended:honey_lemonade" -> 7;
            case "watheextended:mint_ocean" -> 8;
            case "watheextended:neon_splash" -> 9;
            case "watheextended:pride_punch" -> 10;
            case "watheextended:sunset_prism" -> 11;
            case "watheextended:the_amethyst" -> 12;
            case "watheextended:velvet_ace" -> 13;
            case "wathextras:milk_glass" -> 14;
            case "wathextras:choccy_milk_glass" -> 15;
            case "wathextras:strawberry_milk_glass" -> 16;
            case "wathextras:blended_berry_blast" -> 17;
            case "wathextras:cotton_swizzle" -> 18;
            case "wathextras:no_berry_lemon_sour" -> 19;
            case "wathextras:salted_seafruit" -> 20;
            case "wathextras:sapphic_sunset" -> 21;
            case "wathextras:the_all_in" -> 22;
            case "wathextras:the_chromatic" -> 23;
            case "wathextras:mixed_mocktail" -> 24;
            case "wathextras:tequila_shot" -> 25;
            case "wathextras:whiskey_sour" -> 26;
            case "wathextras:water_glass" -> 27;
            case "wathextras:moonshine" -> 28;
            case "wathextras:beer_pint" -> 29;
            case "wathextras:hot_chocolate" -> 30;
            case "watheextraitems:highball" -> 31;
            case "noellesroles:chino_coffee" -> 32;
            case "noellesroles:shisiye" -> 36;
            case "noellesroles:ice_red_tea" -> 37;
            case "noellesroles:suika_gourd" -> 38;
            case "noellesroles:a_bottle_of_water" -> 39;
            case "noellesroles:calming_tea" -> 40;
            case "noellesroles:energizing_coffee" -> 41;
            case "noellesroles:dream_wine" -> 42;
            default -> -1;
        };
    }

    private static int lookup(Item item) {
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
        String actual = key == null ? "" : key.toString();
        int k = parse(actual);
        if (k < 0) {
            // 兜底：item.<命名空间>.<路径> -> <命名空间>:<路径>
            String label = item.getDescriptionId();
            if (label != null && label.startsWith("item.")) {
                k = parse(label.substring(5).replace('.', ':'));
            }
        }
        if (k >= 0) {
            log("Recognized " + actual + " (slot " + k + ", " + Catalog.groupOf(k) + ")");
        }
        return k;
    }

    /** {@code chino_coffee} 一个物品四种外观：CustomModelData 1/2/3 分别是蓝山 / 热可可 / 卡布奇诺。 */
    private static final int CHINO_COFFEE_SLOT = slotOf("chino_coffee");
    private static final CustomModelData CMD_BLUE_MOUNTAIN = new CustomModelData(1);
    private static final CustomModelData CMD_HOT_KOKO = new CustomModelData(2);
    private static final CustomModelData CMD_KAFUCHINO = new CustomModelData(3);

    private static int slotOf(String name) {
        for (int i = 0; i < Catalog.SLOTS; i++) {
            if (name.equals(Catalog.NAMES[i])) {
                return i;
            }
        }
        return -1;
    }

    public static int id(ItemStack s) {
        if (KEYS == null || s == null) {
            return -1;
        }
        int k = KNOWN.computeIfAbsent(s.getItem(), Motion::lookup);
        if (k < 0 || k != CHINO_COFFEE_SLOT) {
            return k;
        }
        // 同一物品的多个外观按栈上的 CustomModelData 区分，不能按 Item 缓存
        CustomModelData data = s.get(DataComponents.CUSTOM_MODEL_DATA);
        if (CMD_BLUE_MOUNTAIN.equals(data)) {
            return k + 1;
        }
        if (CMD_HOT_KOKO.equals(data)) {
            return k + 2;
        }
        if (CMD_KAFUCHINO.equals(data)) {
            return k + 3;
        }
        return k;
    }

    public static float time(LivingEntity p, float delta) {
        int left = p.getUseItemRemainingTicks(), used = p.getTicksUsingItem();
        if (left <= 0) {
            return 0f;
        }
        return Math.clamp(2f * (used + delta) / Math.max(1, used + left), 0f, 2f);
    }

    static float at(int k, boolean inspect, float time, int c) {
        int end = inspect ? 48 : 60;
        float x = Math.clamp(time * 30f, 0f, (float) end);
        int a = Math.min((int) x, end - 1);
        int off = k * Catalog.ROWS_PER_DRINK + (inspect ? 61 : 0) + a;
        float l = KEYS[off][c];
        return l + (x - a) * (KEYS[off + 1][c] - l);
    }

    public static float arm(int k, float t, int c) {
        return at(k, false, t, 6 + c);
    }

    public static void first(int k, boolean inspect, float t, boolean right, PoseStack m) {
        log(inspect ? "First-person inspect active" : "First-person drink active");
        float s = right ? 1 : -1;
        float px = (.56f - 2.61f / 16) * s, py = -.52f + 3.38f / 16, pz = -.72f - .77f / 16;
        float dx = at(k, inspect, t, 0) * s * (inspect ? .064f : .090f);
        float dy = at(k, inspect, t, 1) * (inspect ? .055f : .049f);
        float dz = at(k, inspect, t, 2) * (inspect ? .040f : .066f);
        m.translate(px + dx, py + dy, pz + dz);
        m.mulPose(new Quaternionf().rotationXYZ(at(k, inspect, t, 3), s * at(k, inspect, t, 4), s * at(k, inspect, t, 5)));
        m.translate(-px, -py, -pz);
    }
}
