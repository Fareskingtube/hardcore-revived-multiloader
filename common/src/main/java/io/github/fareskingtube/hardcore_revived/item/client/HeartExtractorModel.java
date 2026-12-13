package io.github.fareskingtube.hardcore_revived.item.client;

import io.github.fareskingtube.hardcore_revived.Constants;
import io.github.fareskingtube.hardcore_revived.item.custom.HeartExtractorItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class HeartExtractorModel extends GeoModel<HeartExtractorItem> {
    private final ResourceLocation model = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "geo/heart_extractor.geo.json");
    private final ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/item/heart_extractor.png");
    private final ResourceLocation animations = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "animations/heart_extractor.animation.json");

    @Override
    public ResourceLocation getModelResource(HeartExtractorItem animatable) {
        return this.model;
    }

    @Override
    public ResourceLocation getTextureResource(HeartExtractorItem animatable) {
        return this.texture;
    }

    @Override
    public ResourceLocation getAnimationResource(HeartExtractorItem animatable) {
        return this.animations;
    }
}
