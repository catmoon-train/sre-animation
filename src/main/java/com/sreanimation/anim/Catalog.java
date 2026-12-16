package com.sreanimation.anim;

import net.fabricmc.loader.api.FabricLoader;

/**
 * 按来源模组分组的饮品表。
 *
 * <p>四组分别对应物品来源模组：
 * <ul>
 *   <li>{@code base} —— Wathe / Star Rail Express / Train Murder Mystery 的五款经典饮品
 *       （{@code wathe:*}、{@code starrailexpress:*}、{@code trainmurdermystery:*} 同款物品共享动作）</li>
 *   <li>{@code watheextended} —— Wathe Extended 9 款</li>
 *   <li>{@code wathextras} —— WathExtras 17 款</li>
 *   <li>{@code watheextraitems} —— Wathe Extra Items 1 款</li>
 *   <li>{@code noellesroles} —— NoellesRoles 8 个物品 11 款外观（{@code chino_coffee} 由 CustomModelData 切换外观）</li>
 * </ul>
 *
 * <p>每组在自己的目录下存放该组的全部资源：
 * <pre>
 * assets/sre_animation/models/item/pour12/&lt;组&gt;/&lt;饮品&gt;/stage_NN.json | full.json
 * assets/sre_animation/textures/item/drink/&lt;组&gt;/&lt;饮品&gt;.png
 * sre_animation/motion/&lt;组&gt;.csv              （每款 110 行动作）
 * </pre>
 *
 * <p>只有来源模组已安装时该组才会注册模型、读取动作表；未安装的组不占用内存也不产生缺模型日志。
 */
public final class Catalog {

    public record Group(String id, String[] modIds, String[] drinks) {
    }

    private static final Group BASE = new Group("base", new String[0], new String[]{
            "champagne", "cosmopolitan", "martini", "mojito", "old_fashioned"});

    private static final Group WATHE_EXTENDED = new Group("watheextended",
            new String[]{"sre-watheextended", "watheextended"}, new String[]{
            "cotton_candy_shake", "galaxy_fizz", "honey_lemonade", "mint_ocean", "neon_splash",
            "pride_punch", "sunset_prism", "the_amethyst", "velvet_ace"});

    private static final Group WATHE_EXTRAS = new Group("wathextras",
            new String[]{"sre-wathextras", "wathextras"}, new String[]{
            "milk_glass", "choccy_milk_glass", "strawberry_milk_glass", "blended_berry_blast",
            "cotton_swizzle", "no_berry_lemon_sour", "salted_seafruit", "sapphic_sunset",
            "the_all_in", "the_chromatic", "mixed_mocktail", "tequila_shot", "whiskey_sour",
            "water_glass", "moonshine", "beer_pint", "hot_chocolate"});

    private static final Group WATHE_EXTRA_ITEMS = new Group("watheextraitems",
            new String[]{"watheextraitems"}, new String[]{"highball"});

    /**
     * NoellesRoles 8 个物品 / 11 款外观：{@code chino_coffee} 一个物品靠 CustomModelData 1/2/3
     * 分别对应 blue_mountain / hot_koko / kafuchino，其余 7 个物品各一款。
     */
    private static final Group NOELLES_ROLES = new Group("noellesroles",
            new String[]{"noellesroles", "starrailexpress"}, new String[]{
            "chino_coffee", "blue_mountain", "hot_koko", "kafuchino", "shisiye",
            "ice_red_tea", "suika_gourd", "a_bottle_of_water", "calming_tea",
            "energizing_coffee", "dream_wine"});

    private static final Group[] GROUPS = {BASE, WATHE_EXTENDED, WATHE_EXTRAS, WATHE_EXTRA_ITEMS, NOELLES_ROLES};

    /** 每款饮品的动作行数（61 行饮用 + 49 行检视）。 */
    public static final int ROWS_PER_DRINK = 110;

    /** 全部组累计的槽位数。 */
    public static final int SLOTS;
    /** 槽位 -> 饮品名。 */
    public static final String[] NAMES;
    /** 槽位 -> 组 id（同时是资源子目录名）。 */
    public static final String[] SLOT_GROUP;
    /** 槽位 -> 组在 {@link #groups()} 中的下标。 */
    public static final int[] SLOT_GROUP_INDEX;
    /** 组 -> 该组第一个槽位。 */
    public static final int[] GROUP_START;
    /** 组 -> 来源模组是否已安装。 */
    public static final boolean[] GROUP_ENABLED;

    static {
        int slots = 0;
        for (Group group : GROUPS) {
            slots += group.drinks().length;
        }
        SLOTS = slots;
        NAMES = new String[slots];
        SLOT_GROUP = new String[slots];
        SLOT_GROUP_INDEX = new int[slots];
        GROUP_START = new int[GROUPS.length];
        GROUP_ENABLED = new boolean[GROUPS.length];

        FabricLoader fabric = FabricLoader.getInstance();
        int slot = 0;
        for (int gi = 0; gi < GROUPS.length; gi++) {
            Group group = GROUPS[gi];
            GROUP_START[gi] = slot;
            GROUP_ENABLED[gi] = isEnabled(fabric, group);
            for (String drink : group.drinks()) {
                NAMES[slot] = drink;
                SLOT_GROUP[slot] = group.id();
                SLOT_GROUP_INDEX[slot] = gi;
                slot++;
            }
        }
    }

    private Catalog() {
    }

    public static Group[] groups() {
        return GROUPS;
    }

    private static boolean isEnabled(FabricLoader fabric, Group group) {
        if (group.modIds().length == 0) {
            return true;
        }
        for (String id : group.modIds()) {
            if (fabric.isModLoaded(id)) {
                return true;
            }
        }
        return false;
    }

    /** 该槽位的来源模组是否已安装。 */
    public static boolean available(int slot) {
        return slot >= 0 && slot < SLOTS && GROUP_ENABLED[SLOT_GROUP_INDEX[slot]];
    }

    public static String groupOf(int slot) {
        return SLOT_GROUP[slot];
    }

    /** 已启用的组，形如 {@code base 5, watheextended 9}。 */
    public static String enabledSummary() {
        StringBuilder sb = new StringBuilder();
        for (int gi = 0; gi < GROUPS.length; gi++) {
            if (!GROUP_ENABLED[gi]) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(GROUPS[gi].id()).append(' ').append(GROUPS[gi].drinks().length);
        }
        return sb.toString();
    }
}
