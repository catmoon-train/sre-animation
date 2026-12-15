package com.sreanimation.compat;

import com.sreanimation.anim.Motion;
import net.fabricmc.loader.api.FabricLoader;

import java.lang.reflect.Method;

/**
 * First-person Model（mod id: {@code firstperson}，dev.tr7zw.firstperson）的 API 反射封装。
 *
 * <p>只在模组存在时使用，不建立硬依赖；找不到 API 时静默回退到正常流程。
 */
public final class FirstPersonModApi {

    private static boolean lookupDone;
    private static Method isEnabledMethod;
    private static Method setEnabledMethod;

    private FirstPersonModApi() {
    }

    /** 查找并缓存 {@code FirstPersonAPI.isEnabled()/setEnabled(boolean)}。 */
    public static boolean findApi() {
        if (lookupDone) {
            return isEnabledMethod != null && setEnabledMethod != null;
        }
        lookupDone = true;
        if (!FabricLoader.getInstance().isModLoaded("firstperson")) {
            return false;
        }
        try {
            Class<?> api = Class.forName("dev.tr7zw.firstperson.api.FirstPersonAPI", false,
                    FirstPersonModApi.class.getClassLoader());
            isEnabledMethod = api.getMethod("isEnabled");
            setEnabledMethod = api.getMethod("setEnabled", boolean.class);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            Motion.log("First-person Model API differs: " + e.getClass().getSimpleName());
            return false;
        }
    }

    public static boolean isEnabled() {
        if (!findApi()) {
            return false;
        }
        try {
            return (boolean) isEnabledMethod.invoke(null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Motion.log("Could not read First-person Model state: " + e.getClass().getSimpleName());
            return false;
        }
    }

    public static void setEnabled(boolean enabled) {
        if (!findApi()) {
            return;
        }
        try {
            setEnabledMethod.invoke(null, enabled);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Motion.log("Could not change First-person Model state: " + e.getClass().getSimpleName());
        }
    }
}
