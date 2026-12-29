package com.statawakening;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class ModBlocks {
    public static void register() {
        add("castle_bricks", 0);
        add("cracked_castle_bricks", 0);
        add("castle_tiles", 0);
        add("roof_tiles", 0);
        add("rune_lamp", 15);
    }
    private static void add(String name, int light) {
        Identifier id = Identifier.of("statawakening", name);
        RegistryKey<Block> bk = RegistryKey.of(RegistryKeys.BLOCK, id);
        RegistryKey<Item> ik = RegistryKey.of(RegistryKeys.ITEM, id);
        Block block = Registry.register(Registries.BLOCK, bk, new Block(
            AbstractBlock.Settings.create().strength(2.0f, 6.0f).requiresTool().luminance(s -> light).registryKey(bk)));
        Item item = Registry.register(Registries.ITEM, ik, new BlockItem(block,
            new Item.Settings().registryKey(ik).useBlockPrefixedTranslationKey()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(e -> e.add(item));
    }
}
