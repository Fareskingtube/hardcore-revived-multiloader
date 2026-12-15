package io.github.fareskingtube.hardcore_revived.item.custom;


import dev.chocoboy.cascade.Vfx;
import io.github.fareskingtube.hardcore_revived.component.ModDataComponentTypes;
import io.github.fareskingtube.hardcore_revived.item.ModItems;
import io.github.fareskingtube.hardcore_revived.item.client.HeartExtractorRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.RenderUtil;

import java.util.function.Consumer;

public class HeartExtractorItem extends HoldActivateItem implements GeoItem {
    private AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);
    private int useDuration = 0;
    private int number_of_plays = 0;

    public HeartExtractorItem(Properties settings) {
        super(settings, 220);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        stack.set(ModDataComponentTypes.IS_USING, false);
        useDuration = 0;
        number_of_plays = 0;
        if (!world.isClientSide()) {
            AttributeInstance maxHealth = user.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth != null && maxHealth.getValue() - 2 > 0) {
                maxHealth.setBaseValue(maxHealth.getValue() - 2);
                stack.hurtAndBreak(1, ((ServerLevel) world), ((ServerPlayer) user),
                        item -> user.onEquippedItemBroken(item, EquipmentSlot.MAINHAND));
                ((ServerPlayer) user).addItem(ModItems.HARDCORE_HEART.getDefaultInstance());
            }
        }
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack itemStack = user.getItemInHand(hand);
        AttributeInstance maxHealth = user.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null && maxHealth.getValue() - 2 > 0) {
            if (getUseDuration(itemStack, user) <= 0) {
                finishUsingItem(itemStack, world, user);
            } else {
                user.startUsingItem(hand);
            }
            return InteractionResultHolder.sidedSuccess(itemStack, world.isClientSide());
        }
        world.playSound(null, user.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.PLAYERS, 1F, 1F);
        return InteractionResultHolder.fail(itemStack);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
        super.onUseTick(level, livingEntity, stack, remainingUseDuration);
        stack.set(ModDataComponentTypes.IS_USING, true);
        useDuration = getUseDuration(stack, livingEntity) - remainingUseDuration;

        if (level.isClientSide()) return;
        // TODO: Add heart beat sound with some other vfx like magic
        // TODO: Adjust animation speed to first beats
        if (useDuration % 10 == 0) {
            number_of_plays += 1;
            Vec3 pos = livingEntity.position();
            ServerLevel serverLevel = (ServerLevel) level;
            Vfx.light(serverLevel, pos, 0x6f1912, 3.5f, 30);
            if (number_of_plays <= 1) return;
            Vfx.shake(serverLevel, pos, 0.1f * number_of_plays, 10);
        }
    }

    @Override
    public boolean useOnRelease(ItemStack stack) {
        stack.set(ModDataComponentTypes.IS_USING, false);
        useDuration = 0;
        number_of_plays = 0;
        return super.useOnRelease(stack);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController(this, "idle/extract", 0, state -> {
            if (this.useDuration > 0) {
                return state.setAndContinue(RawAnimation.begin().then("extract",
                        Animation.LoopType.DEFAULT));
            }
            return state.setAndContinue(RawAnimation.begin().then("idle",
                    Animation.LoopType.LOOP));
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private final HeartExtractorRenderer renderer = new HeartExtractorRenderer();

            @Override
            public @Nullable BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                return this.renderer;
            }
        });
    }

    @Override
    public double getTick(Object itemStack) {
        return RenderUtil.getCurrentTick();
    }
}
