package com.gothic_arachne.registry;

import com.gothic_arachne.GothicArachneMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, GothicArachneMod.MOD_ID);

    public static final RegistryObject<SoundEvent> GOTHIC_BGM = register("gothic_bgm");
    public static final RegistryObject<SoundEvent> SLASH = register("slash");
    public static final RegistryObject<SoundEvent> WEB_PLACE = register("web_place");
    public static final RegistryObject<SoundEvent> DASH = register("dash");
    public static final RegistryObject<SoundEvent> HIT = register("hit");
    public static final RegistryObject<SoundEvent> CLIMB = register("climb");
    public static final RegistryObject<SoundEvent> CRYSTAL = register("crystal");
    public static final RegistryObject<SoundEvent> ENEMY_DIE = register("enemy_die");
    public static final RegistryObject<SoundEvent> UI_CLICK = register("ui_click");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                new ResourceLocation(GothicArachneMod.MOD_ID, name)));
    }
}
