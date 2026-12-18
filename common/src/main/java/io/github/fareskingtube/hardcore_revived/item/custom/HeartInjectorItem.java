package io.github.fareskingtube.hardcore_revived.item.custom;

import io.github.fareskingtube.hardcore_revived.Constants;
import io.github.fareskingtube.hardcore_revived.component.ModDataComponentTypes;
import io.github.fareskingtube.hardcore_revived.item.client.HeartInjectorRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.animation.*;

import java.util.function.Consumer;

public class HeartInjectorItem extends HoldActivateItem implements GeoItem {
    private AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);

    public HeartInjectorItem(Properties settings) {
        super(settings, 50);

        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        if (world instanceof ServerLevel serverLevel) {
            boolean hasHeart = stack.getOrDefault(ModDataComponentTypes.HAS_HEART, false);
            AttributeInstance maxHealth = user.getAttribute(Attributes.MAX_HEALTH);
            Constants.LOG.info("finish: {} comps={}", stack, stack.getComponents());
            Constants.LOG.info("hasHeart: " + hasHeart);
            if (hasHeart && maxHealth != null) {
                maxHealth.setBaseValue(maxHealth.getValue() + 2);
                stack.set(ModDataComponentTypes.HAS_HEART, false);
                stopTriggeredAnim(user, GeoItem.getOrAssignId(stack, serverLevel), "inject", "inject");
            }
        }
        world.playSound(null, user.blockPosition(), SoundEvents.WITCH_DRINK, SoundSource.PLAYERS, 1F, 1F);
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack itemStack = user.getItemInHand(hand);

        boolean hasHeart = itemStack.getOrDefault(ModDataComponentTypes.HAS_HEART, false);

        if (hasHeart) {
            if (world instanceof ServerLevel serverLevel) {
                triggerAnim(user, GeoItem.getOrAssignId(itemStack, serverLevel), "inject", "inject");
            }
            if (getUseDuration(itemStack, user) <= 0) {
                finishUsingItem(itemStack, world, user);
            } else {
                user.startUsingItem(hand);
            }
            return InteractionResultHolder.pass(itemStack);
        }
        return InteractionResultHolder.fail(itemStack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        if (level instanceof ServerLevel serverLevel) {
            stopTriggeredAnim(livingEntity, GeoItem.getOrAssignId(stack, serverLevel), "inject", "inject");
        }
        super.releaseUsing(stack, level, livingEntity, timeCharged);
    }

    // Changing the name of the Heart Importer based on the HAS_HEART Data Component
    @Override
    public Component getName(ItemStack stack) {
        Boolean hasHeart = stack.get(ModDataComponentTypes.HAS_HEART);
        if (hasHeart != null && hasHeart) {
            return Component.translatable("item." + Constants.MOD_ID + ".heart_injector.filled");
        }
        return Component.translatable("item." + Constants.MOD_ID + ".heart_injector.empty");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "inject", 0, state -> PlayState.STOP)
                .triggerableAnim("inject",
                        RawAnimation.begin().then("inject", Animation.LoopType.HOLD_ON_LAST_FRAME)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private final HeartInjectorRenderer renderer = new HeartInjectorRenderer();

            @Override
            public BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                return this.renderer;
            }
        });
    }
}
