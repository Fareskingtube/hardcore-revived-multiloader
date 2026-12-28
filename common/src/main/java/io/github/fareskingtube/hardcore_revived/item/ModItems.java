package io.github.fareskingtube.hardcore_revived.item;

import io.github.fareskingtube.hardcore_revived.Constants;
import io.github.fareskingtube.hardcore_revived.item.custom.BindingTabletItem;
import io.github.fareskingtube.hardcore_revived.item.custom.HardcoreHeartItem;
import io.github.fareskingtube.hardcore_revived.item.custom.HeartExtractorItem;
import io.github.fareskingtube.hardcore_revived.item.custom.HeartInjectorItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class ModItems {
    private static final Map<Item, ResourceLocation> ITEMS = new LinkedHashMap<>();

    public static final Item HARDCORE_HEART = registerItem("hardcore_heart",
            new HardcoreHeartItem(new Item.Properties().fireResistant().stacksTo(1)
                    .rarity(Rarity.EPIC)));
    public static final Item HEART_EXTRACTOR = registerItem("heart_extractor",
            new HeartExtractorItem(new Item.Properties().durability(1).stacksTo(1)));
    public static final Item HEART_INJECTOR = registerItem("heart_injector",
            new HeartInjectorItem(new Item.Properties().stacksTo(1)));
    public static final Item BINDING_TABLET = registerItem("binding_tablet",
            new BindingTabletItem(new Item.Properties().stacksTo(1)
                    .rarity(Rarity.RARE)));

    public static final Item IRON_BUTCHER_KNIFE = registerItem("iron_butcher_knife",
            new SwordItem(ModToolMaterials.BUTCHER_KNIFE_MATERIAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToolMaterials.BUTCHER_KNIFE_MATERIAL, 2, -2f))) {
                @Override
                public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
                    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
                    tooltipComponents.add(Component.translatable("item." + Constants.MOD_ID + ".butcher_knife.tooltip_0").withStyle(ChatFormatting.DARK_GRAY));
                }
            });

    // TODO: add netherite butcher knife
    // TODO: add butcher knife tag with tag registering
    public static final Item DIAMOND_BUTCHER_KNIFE = registerItem("diamond_butcher_knife",
            new SwordItem(ModToolMaterials.DIAMOND_BUTCHER_KNIFE_MATERIAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToolMaterials.DIAMOND_BUTCHER_KNIFE_MATERIAL, 2, -1.8f))) {
                @Override
                public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
                    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
                    tooltipComponents.add(Component.translatable("item." + Constants.MOD_ID + ".butcher_knife.tooltip_0").withStyle(ChatFormatting.DARK_GRAY));
                }
            });

    public static final Item BLOOD = registerItem("blood", new Item(new Item.Properties()) {
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
            super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
            tooltipComponents.add(Component.translatable("item." + Constants.MOD_ID + ".blood.tooltip_0").withStyle(ChatFormatting.DARK_GRAY));
        }
    });


    public static Item registerItem(String name, Item item) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name);
        ITEMS.put(item, id);
        return item;
    }

    public static void registerModItems(BiConsumer<Item, ResourceLocation> consumer) {
        Constants.LOG.info("Registering Mod Items for " + Constants.MOD_ID);
        ITEMS.forEach(consumer);
    }

}
