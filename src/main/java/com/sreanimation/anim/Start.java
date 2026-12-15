package com.sreanimation.anim;

import com.sreanimation.compat.FirstPersonCompat;
import com.sreanimation.compat.FirstPersonModApi;
import net.fabricmc.api.ClientModInitializer;

public final class Start implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Motion.start();
        Pour.install();
        FirstPersonCompat.register();
        Motion.log(FirstPersonModApi.findApi()
                ? "First-person Model detected: drinks force vanilla first person while held"
                : "No First-person Model installed");
    }
}
