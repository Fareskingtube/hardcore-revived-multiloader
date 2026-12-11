package io.github.fareskingtube.hardcore_revived.block.entity.renderer;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.fareskingtube.hardcore_revived.block.entity.custom.RevivalAltarBlockEntity;
import io.github.fareskingtube.hardcore_revived.component.ModDataComponentTypes;
import io.github.fareskingtube.hardcore_revived.util.PlayerProfileTextureCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

import java.util.concurrent.CompletableFuture;

public class RevivalAltarBlockEntityRenderer implements BlockEntityRenderer<RevivalAltarBlockEntity> {
    private final PlayerModel<?> wide, slim;

    public RevivalAltarBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.wide = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false);
        this.slim = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
    }

    @Override
    public void render(RevivalAltarBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers,
                       int light, int overlay) {

        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        ItemStack stack = entity.getItem(0);
        if (stack.isEmpty()) return;

        // Rotating heart with sizing
        matrices.pushPose();
        matrices.translate(0.5, 1.25, 0.5);
        matrices.scale(0.6f, 0.6f, 0.6f);
        matrices.mulPose(Axis.YP.rotationDegrees(entity.getRenderingRotation(entity, tickDelta)));

        // Rendering the heart
        itemRenderer.renderStatic(
                stack,
                ItemDisplayContext.GUI,
                getLightLevel(entity.getLevel(), entity.getBlockPos()),
                OverlayTexture.NO_OVERLAY,
                matrices,
                vertexConsumers,
                entity.getLevel(),
                0
        );


        matrices.popPose();


        ItemStack heart = entity.getItem(0);
        GameProfile playerProfile = heart.get(ModDataComponentTypes.SELECTED_PLAYER);

        if (playerProfile == null) return;

        GameProfile profileToRender = PlayerProfileTextureCache.resolve(playerProfile);

        CompletableFuture<PlayerSkin> skinFuture = Minecraft.getInstance()
                .getSkinManager()
                .getOrLoad(profileToRender);

        PlayerSkin textures = skinFuture.getNow(
                Minecraft.getInstance().getSkinManager().getInsecureSkin(profileToRender)
        );

        PlayerModel<?> model = textures.model() == PlayerSkin.Model.SLIM ? slim : wide;
        int color = (0xc0 << 24) | 0xFFFFFF;

        matrices.pushPose();

        matrices.translate(0.5, 2, 0.5);
        matrices.scale(-1f, -1f, 1f);
        matrices.mulPose(Axis.YP.rotationDegrees(entity.getRenderingRotation(entity, tickDelta) / 4));
        matrices.translate(0f, -1.4f + entity.getRenderHeight(entity, tickDelta), 0f);

        model.renderToBuffer(matrices,
                vertexConsumers.getBuffer(RenderType.entityTranslucentCull(textures.texture())),
                getLightLevel(entity.getLevel(), entity.getBlockPos()),
                OverlayTexture.NO_OVERLAY, color);
        matrices.popPose();
    }

    // TODO: use getRenderBoundingBoxafter when updating to 1.21.2+ to render the heart and skin off screen

    private int getLightLevel(Level world, BlockPos pos) {
        int bLight = world.getLightEngine().getLayerListener(LightLayer.BLOCK).getLightValue(pos);
        int sLight = world.getLightEngine().getLayerListener(LightLayer.SKY).getLightValue(pos);
        return LightTexture.pack(bLight, sLight);
    }
}
