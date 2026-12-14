package com.sreanimation.client;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/** 按鸡尾酒 id 路由 geo / animation / texture 资源。 */
public class CocktailModel extends GeoModel<CocktailAnimatable> {

    private static final String NAMESPACE = "sre_animation";

    private final String id;

    public CocktailModel(String id) {
        this.id = id;
    }

    @Override
    public ResourceLocation getModelResource(CocktailAnimatable animatable) {
        return ResourceLocation.fromNamespaceAndPath(NAMESPACE, "geo/" + this.id + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(CocktailAnimatable animatable) {
        return ResourceLocation.fromNamespaceAndPath(NAMESPACE, "textures/item/" + this.id + "_model.png");
    }

    @Override
    public ResourceLocation getAnimationResource(CocktailAnimatable animatable) {
        return ResourceLocation.fromNamespaceAndPath(NAMESPACE, "animations/" + this.id + ".animation.json");
    }
}
