package com.gothic_arachne.registry;

import com.gothic_arachne.GothicArachneMod;
import com.gothic_arachne.block.ArachneAltarBlock;
import com.gothic_arachne.block.CrystalClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, GothicArachneMod.MOD_ID);

    public static final RegistryObject<Block> ARACHNE_ALTAR = BLOCKS.register("arachne_altar",
            () -> new ArachneAltarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(25.0F, 1200.0F)
                    .sound(SoundType.DEEPSLATE_BRICKS)
                    .lightLevel(s -> 9)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> CRYSTAL_CLUSTER = BLOCKS.register("crystal_cluster",
            () -> new CrystalClusterBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(2.5F, 8.0F)
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .lightLevel(s -> 11)
                    .noOcclusion()));
}
