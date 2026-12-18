package io.github.fareskingtube.hardcore_revived;

import io.github.fareskingtube.hardcore_revived.block.ModBlocks;
import io.github.fareskingtube.hardcore_revived.block.entity.ModBlockEntities;
import io.github.fareskingtube.hardcore_revived.component.ModDataComponentTypes;
import io.github.fareskingtube.hardcore_revived.config.CommonConfig;
import io.github.fareskingtube.hardcore_revived.event.EventHelpers;
import io.github.fareskingtube.hardcore_revived.item.ModCreativeTabs;
import io.github.fareskingtube.hardcore_revived.item.ModItems;
import io.github.fareskingtube.hardcore_revived.loot.ModLootTablesModifiers;
import io.github.fareskingtube.hardcore_revived.multiblock.ModMultiblocks;
import io.github.fareskingtube.hardcore_revived.network.ModPackets;
import io.github.fareskingtube.hardcore_revived.sounds.ModSounds;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class HardcoreRevived implements ModInitializer {

    /**
     * Adapted from <a href="https://github.com/VazkiiMods/Botania">botania</a>
     **/
    private static <T> void bind(Registry<T> registry, Consumer<BiConsumer<T, ResourceLocation>> source) {
        source.accept((t, resourceLocation) -> Registry.register(registry, resourceLocation, t));
    }

    @Override
    public void onInitialize() {
        // Use Fabric to bootstrap the Common mod.
        CommonClass.init();

        // Loading default common config to disk
        CommonConfig.load();

        bind(BuiltInRegistries.BLOCK, ModBlocks::registerModBlocks);
        bind(BuiltInRegistries.ITEM, ModBlocks::registerModBlockItems);
        bind(BuiltInRegistries.ITEM, ModItems::registerModItems);
        bind(BuiltInRegistries.CREATIVE_MODE_TAB, ModCreativeTabs::registerModCreativeTabs);
        bind(BuiltInRegistries.DATA_COMPONENT_TYPE, ModDataComponentTypes::registerDataComponentTypes);
        bind(BuiltInRegistries.BLOCK_ENTITY_TYPE, ModBlockEntities::registerBlockEntities);
        bind(BuiltInRegistries.SOUND_EVENT, ModSounds::registerModSounds);

        ModPackets.registerPackets();

        ModMultiblocks.registerModMultiBlocks();

        ServerPlayerEvents.JOIN.register(EventHelpers::handelJoin);
        ServerLivingEntityEvents.AFTER_DEATH.register(EventHelpers::handelDeath);
        ServerLivingEntityEvents.AFTER_DAMAGE.register((livingEntity, damageSource, v, v1, b) -> EventHelpers.handelDamage(livingEntity, damageSource));

        Constants.LOG.info("Registering Mod Loot Table Modifiers for " + Constants.MOD_ID);
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (source.isBuiltin()) {
                ModLootTablesModifiers.modifyLootTables(key.location(), tableBuilder::withPool);
            }
        });
    }
}
