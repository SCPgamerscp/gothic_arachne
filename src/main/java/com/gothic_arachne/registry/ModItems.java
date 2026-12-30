package com.gothic_arachne.registry;

import com.gothic_arachne.GothicArachneMod;
import com.gothic_arachne.item.AntiHealArrowItem;
import com.gothic_arachne.item.ArachneSummonOrbItem;
import com.gothic_arachne.item.VenomImmunityPotionItem;
import com.gothic_arachne.item.VenomWebBladeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, GothicArachneMod.MOD_ID);

    public static final RegistryObject<Item> VENOM_WEB_BLADE = ITEMS.register("venom_web_blade",
            () -> new VenomWebBladeItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> VENOM_IMMUNITY_POTION = ITEMS.register("venom_immunity_potion",
            () -> new VenomImmunityPotionItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> COMPRESSED_SPIDER_EYE = ITEMS.register("compressed_spider_eye",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> ANTI_HEAL_ARROW = ITEMS.register("anti_heal_arrow",
            () -> new AntiHealArrowItem(new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> ARACHNE_SUMMON_ORB = ITEMS.register("arachne_summon_orb",
            () -> new ArachneSummonOrbItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> ARACHNE_ALTAR_ITEM = ITEMS.register("arachne_altar",
            () -> new BlockItem(ModBlocks.ARACHNE_ALTAR.get(), new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> CRYSTAL_CLUSTER_ITEM = ITEMS.register("crystal_cluster",
            () -> new BlockItem(ModBlocks.CRYSTAL_CLUSTER.get(), new Item.Properties()));

    public static final RegistryObject<Item> ARACHNE_QUEEN_SPAWN_EGG = ITEMS.register("arachne_queen_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.ARACHNE_QUEEN, 0x26123B, 0xE62252, new Item.Properties()));

    public static final RegistryObject<Item> GOTHIC_KNIGHT_SPAWN_EGG = ITEMS.register("gothic_knight_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GOTHIC_KNIGHT, 0x242030, 0x9A4CE0, new Item.Properties()));

    public static final RegistryObject<Item> GOTHIC_WRAITH_SPAWN_EGG = ITEMS.register("gothic_wraith_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GOTHIC_WRAITH, 0x1A122A, 0xC868FF, new Item.Properties()));
}
