package io.github.fareskingtube.hardcore_revived;


import io.github.fareskingtube.hardcore_revived.block.ModBlocks;
import io.github.fareskingtube.hardcore_revived.block.entity.ModBlockEntities;
import io.github.fareskingtube.hardcore_revived.component.ModDataComponentTypes;
import io.github.fareskingtube.hardcore_revived.config.CommonConfig;
import io.github.fareskingtube.hardcore_revived.config.ConfigUI;
import io.github.fareskingtube.hardcore_revived.item.ModCreativeTabs;
import io.github.fareskingtube.hardcore_revived.item.ModItems;
import io.github.fareskingtube.hardcore_revived.loot.ModLootTablesModifiers;
import io.github.fareskingtube.hardcore_revived.multiblock.ModMultiblocks;
import io.github.fareskingtube.hardcore_revived.sounds.ModSounds;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Mod(Constants.MOD_ID)
public class HardcoreRevived {

    public static IEventBus eventBus;

    public HardcoreRevived(IEventBus eventBus) {

        // This method is invoked by the NeoForge mod loader when it is ready
        // to load your mod. You can access NeoForge and Common code in this
        // project.

        // Use NeoForge to bootstrap the Common mod.
        HardcoreRevived.eventBus = eventBus;

        CommonClass.init();

        // Loading default common config to disk
        CommonConfig.load();
        ModLoadingContext.get().registerExtensionPoint(
                IConfigScreenFactory.class,
                () -> (modContainer, parent) -> ConfigUI.createConfigScreen(parent)
        );

        bind(Registries.BLOCK, ModBlocks::registerModBlocks);
        bind(Registries.ITEM, ModBlocks::registerModBlockItems);
        bind(Registries.ITEM, ModItems::registerModItems);
        bind(Registries.CREATIVE_MODE_TAB, ModCreativeTabs::registerModCreativeTabs);
        bind(Registries.DATA_COMPONENT_TYPE, ModDataComponentTypes::registerDataComponentTypes);
        bind(Registries.BLOCK_ENTITY_TYPE, ModBlockEntities::registerBlockEntities);
        bind(Registries.SOUND_EVENT, ModSounds::registerModSounds);

        eventBus.addListener((FMLCommonSetupEvent event) -> ModMultiblocks.registerModMultiBlocks());

        Constants.LOG.info("Registering Mod Loot Table Modifiers for " + Constants.MOD_ID);
        NeoForge.EVENT_BUS.addListener((LootTableLoadEvent event) -> ModLootTablesModifiers.modifyLootTables(event.getName(),
                pool -> event.getTable().addPool(pool.build())));
    }

    /**
     * Adapted from <a href="https://github.com/VazkiiMods/Botania">botania</a>
     **/
    private static <T> void bind(ResourceKey<Registry<T>> registry, Consumer<BiConsumer<T, ResourceLocation>> source) {
        eventBus.addListener((RegisterEvent event) -> {
            if (registry.equals(event.getRegistryKey())) {
                source.accept((t, rl) -> event.register(registry, rl, () -> t));
            }
        });
    }
}