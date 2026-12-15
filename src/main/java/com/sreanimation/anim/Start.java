package com.sreanimation.anim;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Locale;

public final class Start implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Motion.start();
        Pour.install();
        try {
            Class<?> api = Class.forName("dev.tr7zw.firstperson.api.FirstPersonAPI");
            Class<?> act = Class.forName("dev.tr7zw.firstperson.api.ActivationHandler");
            Method gate = null;
            for (Method m : act.getMethods()) {
                if (!Modifier.isAbstract(m.getModifiers())) {
                    continue;
                }
                String name = m.getName().toLowerCase(Locale.ROOT);
                if (gate != null || m.getReturnType() != boolean.class
                        || !(name.startsWith("prevent") || name.startsWith("shoulddisable") || name.startsWith("disable"))) {
                    Motion.log("FirstPerson API differs. No handler installed.");
                    return;
                }
                gate = m;
            }
            if (!act.isInterface() || gate == null) {
                return;
            }
            final Method check = gate;
            Object obj = Proxy.newProxyInstance(act.getClassLoader(), new Class<?>[]{act}, (self, method, args) -> {
                if (method.equals(check)) {
                    var p = Minecraft.getInstance().player;
                    return p != null && (Motion.id(p.getMainHandItem()) >= 0 || Motion.id(p.getOffhandItem()) >= 0
                            || Motion.id(p.getUseItem()) >= 0);
                }
                if (method.isDefault()) {
                    return InvocationHandler.invokeDefault(self, method, args);
                }
                return switch (method.getName()) {
                    case "equals" -> self == args[0];
                    case "hashCode" -> System.identityHashCode(self);
                    default -> "SRE Animation drink hands";
                };
            });
            api.getMethod("registerPlayerHandler", Object.class).invoke(null, obj);
            Motion.log("FirstPerson drink handler registered");
        } catch (ClassNotFoundException ignored) {
            Motion.log("No optional FirstPerson API detected");
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            Motion.log("Optional FirstPerson hook skipped: " + e.getClass().getSimpleName());
        }
    }
}
