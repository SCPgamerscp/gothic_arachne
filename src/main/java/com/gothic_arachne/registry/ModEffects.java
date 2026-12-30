package com.gothic_arachne.registry;

import com.gothic_arachne.GothicArachneMod;
import com.gothic_arachne.effect.VenomAmplifyEffect;
import com.gothic_arachne.effect.HealBlockEffect;
import com.gothic_arachne.effect.VenomImmunityEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, GothicArachneMod.MOD_ID);

    public static final RegistryObject<MobEffect> VENOM_AMPLIFY =
            EFFECTS.register("venom_amplify", VenomAmplifyEffect::new);

    public static final RegistryObject<MobEffect> VENOM_IMMUNITY =
            EFFECTS.register("venom_immunity", VenomImmunityEffect::new);

    public static final RegistryObject<MobEffect> HEAL_BLOCK =
            EFFECTS.register("heal_block", HealBlockEffect::new);
}
