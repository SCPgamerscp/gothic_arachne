package com.gothic_arachne.registry;

import com.gothic_arachne.GothicArachneMod;
import com.gothic_arachne.entity.ArachneQueenEntity;
import com.gothic_arachne.entity.GothicKnightEntity;
import com.gothic_arachne.entity.GothicWraithEntity;
import com.gothic_arachne.entity.AntiHealArrowEntity;
import com.gothic_arachne.entity.VenomWebProjectile;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GothicArachneMod.MOD_ID);

    // Original scale: width ~2.4, height ~1.93 blocks
    public static final RegistryObject<EntityType<ArachneQueenEntity>> ARACHNE_QUEEN =
            ENTITIES.register("arachne_queen", () -> EntityType.Builder
                    .of(ArachneQueenEntity::new, MobCategory.MONSTER)
                    .sized(2.2F, 1.95F)
                    .fireImmune()
                    .clientTrackingRange(12)
                    .build("arachne_queen"));

    public static final RegistryObject<EntityType<GothicKnightEntity>> GOTHIC_KNIGHT =
            ENTITIES.register("gothic_knight", () -> EntityType.Builder
                    .of(GothicKnightEntity::new, MobCategory.MONSTER)
                    .sized(0.85F, 2.0F)
                    .build("gothic_knight"));

    public static final RegistryObject<EntityType<GothicWraithEntity>> GOTHIC_WRAITH =
            ENTITIES.register("gothic_wraith", () -> EntityType.Builder
                    .of(GothicWraithEntity::new, MobCategory.MONSTER)
                    .sized(0.95F, 1.7F)
                    .build("gothic_wraith"));

    public static final RegistryObject<EntityType<VenomWebProjectile>> VENOM_WEB_PROJECTILE =
            ENTITIES.register("venom_web_projectile", () -> EntityType.Builder
                    .<VenomWebProjectile>of(VenomWebProjectile::new, MobCategory.MISC)
                    .sized(0.45F, 0.45F)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build("venom_web_projectile"));

    public static final RegistryObject<EntityType<AntiHealArrowEntity>> ANTI_HEAL_ARROW =
            ENTITIES.register("anti_heal_arrow", () -> EntityType.Builder
                    .<AntiHealArrowEntity>of(AntiHealArrowEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("anti_heal_arrow"));
}
