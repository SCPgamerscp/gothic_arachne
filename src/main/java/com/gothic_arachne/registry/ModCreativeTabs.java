package com.gothic_arachne.registry;

import com.gothic_arachne.GothicArachneMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GothicArachneMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN_TAB = TABS.register("gothic_arachne_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.gothic_arachne"))
                    .icon(() -> new ItemStack(ModItems.ARACHNE_SUMMON_ORB.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.VENOM_WEB_BLADE.get());
                        output.accept(ModItems.VENOM_IMMUNITY_POTION.get());
                        output.accept(ModItems.COMPRESSED_SPIDER_EYE.get());
                        output.accept(ModItems.ANTI_HEAL_ARROW.get());
                        output.accept(ModItems.ARACHNE_SUMMON_ORB.get());
                        output.accept(ModItems.ARACHNE_ALTAR_ITEM.get());
                        output.accept(ModItems.CRYSTAL_CLUSTER_ITEM.get());
                        output.accept(ModItems.ARACHNE_QUEEN_SPAWN_EGG.get());
                        output.accept(ModItems.GOTHIC_KNIGHT_SPAWN_EGG.get());
                        output.accept(ModItems.GOTHIC_WRAITH_SPAWN_EGG.get());
                    })
                    .build());
}
