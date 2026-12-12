package io.github.fareskingtube.hardcore_revived.loot;

import io.github.fareskingtube.hardcore_revived.config.CommonConfig;
import io.github.fareskingtube.hardcore_revived.item.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.function.Consumer;


public class ModLootTablesModifiers {
    private static final ResourceLocation ANCIENT_CITY_CHEST = BuiltInLootTables.ANCIENT_CITY.location();

    public static void modifyLootTables(ResourceLocation id, Consumer<LootPool.Builder> addPool) {
        CommonConfig config = CommonConfig.HANDLER.instance();
        if (ANCIENT_CITY_CHEST.equals(id) && config.spawnHearts) {
            addPool.accept(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(2))
                    .add(LootItem.lootTableItem(ModItems.HARDCORE_HEART)
                            .when(LootItemRandomChanceCondition.randomChance(0.08F)))
                    .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1))));
        }
    }
}
