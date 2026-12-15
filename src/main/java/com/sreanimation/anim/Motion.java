package com.sreanimation.anim;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class Motion {
    private static final float[][] KEYS = read();

    private static float[][] read() {
        float[][] table = new float[550][9];
        try (var in = Motion.class.getResourceAsStream("/sre_animation/motion.csv")) {
            if (in == null) {
                return null;
            }
            var r = new BufferedReader(new InputStreamReader(in, StandardCharsets.US_ASCII));
            for (float[] row : table) {
                String[] line = r.readLine().split(",");
                for (int j = 0; j < row.length; j++) {
                    row[j] = Float.parseFloat(line[j]);
                }
            }
        } catch (IOException | RuntimeException ex) {
            return null;
        }
        return table;
    }

    private static final Set<String> NOTICES = ConcurrentHashMap.newKeySet();
    private static final Map<Item, Integer> KNOWN = new ConcurrentHashMap<>();

    public static void log(String msg) {
        if (NOTICES.add(msg)) {
            System.out.println("[SRE Animation] " + msg);
        }
    }

    public static void start() {
        log(KEYS == null ? "ERROR: motion data missing" : "Client ready. Loaded 550 motion samples.");
    }

    private static int parse(String path) {
        return switch (path) {
            case "champagne" -> 0;
            case "cosmopolitan" -> 1;
            case "martini" -> 2;
            case "mojito" -> 3;
            case "old_fashioned" -> 4;
            default -> -1;
        };
    }

    private static int lookup(Item item) {
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
        String actual = key == null ? "" : key.toString();
        int k = -1;
        if (actual.startsWith("wathe:") || actual.startsWith("starrailexpress:") || actual.startsWith("trainmurdermystery:")) {
            k = parse(actual.substring(actual.indexOf(':') + 1));
        }
        if (k < 0) {
            String keyText = item.getDescriptionId();
            if (keyText != null && (keyText.startsWith("item.wathe.") || keyText.startsWith("item.trainmurdermystery.")
                    || keyText.startsWith("item.starrailexpress."))) {
                k = parse(keyText.substring(keyText.lastIndexOf('.') + 1));
            }
        }
        if (k >= 0) {
            log("Recognized " + actual + " (slot " + k + ")");
        }
        return k;
    }

    public static int id(ItemStack s) {
        if (KEYS == null || s == null) {
            return -1;
        }
        return KNOWN.computeIfAbsent(s.getItem(), Motion::lookup);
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
        int off = k * 110 + (inspect ? 61 : 0) + a;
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
