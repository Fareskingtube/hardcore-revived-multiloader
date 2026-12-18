package io.github.fareskingtube.hardcore_revived.item.client;

import io.github.fareskingtube.hardcore_revived.Constants;
import io.github.fareskingtube.hardcore_revived.component.ModDataComponentTypes;
import io.github.fareskingtube.hardcore_revived.item.custom.HeartInjectorItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public class HeartInjectorModel extends GeoModel<HeartInjectorItem> {
    private final ResourceLocation model = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "geo" +
            "/heart_injector" +
            ".geo" +
            ".json");
    private final ResourceLocation model_filled = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "geo" +
            "/heart_injector_filled" +
            ".geo" +
            ".json");
    private final ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/item" +
            "/heart_injector" +
            ".png");
    private final ResourceLocation animations = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "animations" +
            "/heart_injector" +
            ".animation.json");


    @Override
    public ResourceLocation getModelResource(HeartInjectorItem animatable) {
        return model;
    }

    @Override
    public ResourceLocation getModelResource(HeartInjectorItem animatable, @Nullable GeoRenderer<HeartInjectorItem> renderer) {
        if (renderer instanceof GeoItemRenderer<HeartInjectorItem> itemRenderer) {
            ItemStack stack = itemRenderer.getCurrentItemStack();
            if (Boolean.TRUE.equals(stack.get(ModDataComponentTypes.HAS_HEART))) {
                return model_filled;
            }
        }
        return model;
    }

    @Override
    public ResourceLocation getTextureResource(HeartInjectorItem animatable) {
        return texture;
    }

    @Override
    public ResourceLocation getAnimationResource(HeartInjectorItem animatable) {
        return animations;
    }
}
