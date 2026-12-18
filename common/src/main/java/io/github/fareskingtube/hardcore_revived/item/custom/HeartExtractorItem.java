package io.github.fareskingtube.hardcore_revived.item.custom;


import dev.chocoboy.cascade.Vfx;
import dev.chocoboy.cascade.engine.emitter.ShapeSpec;
import dev.chocoboy.cascade.engine.tween.Easings;
import io.github.fareskingtube.hardcore_revived.component.ModDataComponentTypes;
import io.github.fareskingtube.hardcore_revived.item.ModItems;
import io.github.fareskingtube.hardcore_revived.item.client.HeartExtractorRenderer;
import io.github.fareskingtube.hardcore_revived.sounds.ModSounds;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.function.Consumer;

public class HeartExtractorItem extends HoldActivateItem implements GeoItem {
    private AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);
    private int useDuration = 0;
    private int number_of_plays = 0;

    public HeartExtractorItem(Properties settings) {
        super(settings, 220);

        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public @NotNull ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        stack.set(ModDataComponentTypes.IS_USING, false);
        useDuration = 0;
        number_of_plays = 0;
        if (world instanceof ServerLevel serverLevel) {
            stopTriggeredAnim(user, GeoItem.getOrAssignId(stack, serverLevel), "idle/extract", "extract");
        }
        world.playSound(user, user.blockPosition(), ModSounds.BIND, SoundSource.PLAYERS,
                1.5F,
                1.7F);
        world.playSound(user, user.blockPosition(), ModSounds.PUNCH, SoundSource.PLAYERS,
                2F,
                1F);
        if (!world.isClientSide()) {
            AttributeInstance maxHealth = user.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth != null && maxHealth.getValue() - 2 > 0) {
                maxHealth.setBaseValue(maxHealth.getValue() - 2);
                ItemStack toGive = ModItems.HARDCORE_HEART.getDefaultInstance().copy();
                ((ServerPlayer) user).addItem(toGive);
                if (!toGive.isEmpty()) {
                    ((ServerPlayer) user).drop(ModItems.HARDCORE_HEART.getDefaultInstance(), false);
                }
            }
        }
        return stack;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack itemStack = user.getItemInHand(hand);
        if (world instanceof ServerLevel serverLevel) {
            triggerAnim(user, GeoItem.getOrAssignId(itemStack, serverLevel), "idle/extract", "extract");
        }
        AttributeInstance maxHealth = user.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null && maxHealth.getValue() - 2 > 0) {
            if (getUseDuration(itemStack, user) <= 0) {
                finishUsingItem(itemStack, world, user);
            } else {
                user.startUsingItem(hand);
            }
            RandomSource random = world.getRandom();

            int chance = random.nextIntBetweenInclusive(1, 1000);
            if (chance == 6) {
                return InteractionResultHolder.sidedSuccess(itemStack, world.isClientSide());
            }
            return InteractionResultHolder.pass(itemStack);
        }
        world.playSound(null, user.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.PLAYERS, 1F, 1F);
        return InteractionResultHolder.fail(itemStack);
    }

    @Override
    public @NotNull UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
        super.onUseTick(level, livingEntity, stack, remainingUseDuration);
        stack.set(ModDataComponentTypes.IS_USING, true);
        useDuration = getUseDuration(stack, livingEntity) - remainingUseDuration;

        if (useDuration > 0 && useDuration % 10 == 0) {

            level.playSound(livingEntity, livingEntity.blockPosition(), ModSounds.HEART_BEAT, SoundSource.PLAYERS,
                    Math.min(0.2F + (0.1F * number_of_plays), 3),
                    Math.min(0.5F + (0.05F * number_of_plays), 4F));

            if (!(number_of_plays + 1 <= 1)) {
                level.playSound(livingEntity, livingEntity.blockPosition(), ModSounds.BASS, SoundSource.PLAYERS,
                        Math.max((0.03F * number_of_plays) - 0.05F, 0),
                        Math.min(0.5F + (0.05F * number_of_plays), 4F));
            }

            if (!(number_of_plays + 1 <= 4)) {
                level.playSound(livingEntity, livingEntity.blockPosition(), ModSounds.LASER, SoundSource.PLAYERS,
                        Math.max((0.03F * number_of_plays) - 0.05F, 0),
                        Math.min(0.5F + (0.05F * number_of_plays), 4F));
            }
        }

        if (level.isClientSide()) return;
        // Playing VFX while extraction is happening
        if (useDuration > 0 && useDuration % 10 == 0) {
            number_of_plays += 1;
            Vec3 pos = livingEntity.position();
            Vec3 eyePos = livingEntity.getEyePosition();
            ServerLevel serverLevel = (ServerLevel) level;

            // level.playSound(livingEntity, livingEntity.blockPosition(), ModSounds.HEART_BEAT, SoundSource.PLAYERS,
            //         Math.min(0.2F * number_of_plays, 3),
            //         Math.min(0.5F + (0.2F * number_of_plays), 2F));

            // Circle around the player
            Vfx.light(serverLevel, pos, 0x6f1912, 3.5f, 30);
            if (number_of_plays <= 1) return;
            // Screen shake based on how long the extraction has been happening
            Vfx.shake(serverLevel, pos, 0.1f * number_of_plays, 10);

            if (number_of_plays <= 2) return;
            // Getting the position of the staff relative to the player
            Vec3 origin = eyePos.add(0, -0.5, 0);

            Vec3 target = getTarget(livingEntity, eyePos);

            // Heart explosion
            Vfx.emitter()
                    .shape(ShapeSpec.sphere(0.2f))
                    .count(2 * number_of_plays - 1)
                    .size(0.05f, 0.1f, Easings.EASE_IN_CUBIC)
                    .lifetime(15)
                    .gravity(0f, -0.02f, 0f)
                    .soft()
                    .item(ModItems.HARDCORE_HEART)
                    .attractor(0, 0, 0, -0.01f - (0.005f * number_of_plays))
                    .play(serverLevel, origin);

            if (number_of_plays <= 4) return;
            // Thunderbolt and lighting very, very frightening
            // Staff to sky
            Vfx.beam()
                    .color(0xef0000)
                    .duration(3)
                    .width(0.1f)
                    .arc(0.1f * number_of_plays)
                    .play(serverLevel, target, target.add(0, 384, 0));
            // Player to staff
            Vfx.beam()
                    .color(0xff0000)
                    .duration(3)
                    .width(0.05f)
                    .segments(1)
                    .play(serverLevel, origin.add(0, -0.3, 0), target);
        }
    }

    /**
     * Uses math from <a href="https://en.wikipedia.org/wiki/Rotation_matrix">Rotation Matrix on Wikipedia</a>
     * with conversion to minecraft coordinates system
     **/
    private static @NotNull Vec3 getTarget(LivingEntity livingEntity, Vec3 eyePos) {
        double yaw = Math.toRadians(livingEntity.yBodyRot);
        double forward = 0.5;
        double right = livingEntity.getUsedItemHand() == InteractionHand.MAIN_HAND ? 0.33 : -0.33;
        double up = 0.9;

        // This method took 4hrs and only 1 of them was writing code, because I didn't want to vibe code it
        return new Vec3(
                eyePos.x + (-Math.cos(yaw) * right - Math.sin(yaw) * forward),
                eyePos.y + up,
                eyePos.z + (-Math.sin(yaw) * right + Math.cos(yaw) * forward)
        );
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        stack.set(ModDataComponentTypes.IS_USING, false);
        useDuration = 0;
        number_of_plays = 0;
        if (level instanceof ServerLevel serverLevel) {
            stopTriggeredAnim(livingEntity, GeoItem.getOrAssignId(stack, serverLevel), "idle/extract", "extract");
        }
        super.releaseUsing(stack, level, livingEntity, timeCharged);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "idle/extract", 0, state ->
                state.setAndContinue(RawAnimation.begin().thenLoop("idle")))
                .triggerableAnim("extract",
                        RawAnimation.begin().then("extract", Animation.LoopType.HOLD_ON_LAST_FRAME)));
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
            public BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                return this.renderer;
            }
        });
    }
}
