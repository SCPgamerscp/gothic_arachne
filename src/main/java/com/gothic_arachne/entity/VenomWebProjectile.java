package com.gothic_arachne.entity;

import com.gothic_arachne.registry.ModEffects;
import com.gothic_arachne.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class VenomWebProjectile extends ThrowableProjectile {
    public static final int STYLE_VENOM_ORB = 0;  // Glowing purple venom orb
    public static final int STYLE_WEB_ORB = 1;    // Bright white spider-web orb
    public static final int STYLE_HOMING_ORB = 2; // Glowing crimson-magenta delayed homing orb

    private static final EntityDataAccessor<Integer> DATA_STYLE =
            SynchedEntityData.defineId(VenomWebProjectile.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_SCALE =
            SynchedEntityData.defineId(VenomWebProjectile.class, EntityDataSerializers.FLOAT);

    private static final DustParticleOptions PURPLE_TRAIL = new DustParticleOptions(new Vector3f(0.76F, 0.22F, 1.0F), 1.35F);
    private static final DustParticleOptions WHITE_TRAIL = new DustParticleOptions(new Vector3f(0.95F, 0.94F, 1.0F), 1.25F);
    private static final DustParticleOptions CRIMSON_TRAIL = new DustParticleOptions(new Vector3f(1.0F, 0.16F, 0.55F), 1.45F);

    private float damage = 12.0F;
    private int poisonAmp = 1;
    private int poisonDuration = 9600;
    private boolean applyVenomAmplify = true;
    private boolean placeWebOnHit = false;

    // Delayed homing fields
    private int homingTargetId = -1;
    private int homingDelay = 0;
    private float homingSpeed = 1.15F;

    public VenomWebProjectile(EntityType<? extends VenomWebProjectile> type, Level level) {
        super(type, level);
    }

    public VenomWebProjectile(Level level, LivingEntity owner, float damage, int poisonAmp, int poisonDuration, boolean applyVenomAmplify, boolean placeWebOnHit) {
        super(ModEntities.VENOM_WEB_PROJECTILE.get(), owner, level);
        this.damage = damage;
        this.poisonAmp = poisonAmp;
        this.poisonDuration = poisonDuration;
        this.applyVenomAmplify = applyVenomAmplify;
        this.placeWebOnHit = placeWebOnHit;
        this.setStyle(placeWebOnHit ? STYLE_WEB_ORB : STYLE_VENOM_ORB);
        this.setBulletScale(1.0F);
    }

    public VenomWebProjectile setStyle(int style) {
        this.entityData.set(DATA_STYLE, style);
        return this;
    }

    public int getStyle() {
        return this.entityData.get(DATA_STYLE);
    }

    public VenomWebProjectile setBulletScale(float scale) {
        this.entityData.set(DATA_SCALE, scale);
        return this;
    }

    public float getBulletScale() {
        return this.entityData.get(DATA_SCALE);
    }

    public VenomWebProjectile configureHoming(LivingEntity target, int delayTicks, float speed) {
        this.homingTargetId = target != null ? target.getId() : -1;
        this.homingDelay = delayTicks;
        this.homingSpeed = speed;
        this.setStyle(STYLE_HOMING_ORB);
        this.setBulletScale(1.25F);
        return this;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_STYLE, STYLE_VENOM_ORB);
        this.entityData.define(DATA_SCALE, 1.0F);
    }

    @Override
    protected float getGravity() {
        // Zero gravity so Touhou-style danmaku flies cleanly in straight lines & spirals
        return 0.0F;
    }

    @Override
    public void tick() {
        // Delayed homing behavior on server
        if (!this.level().isClientSide() && this.homingTargetId >= 0) {
            Entity target = this.level().getEntity(this.homingTargetId);
            if (this.tickCount < this.homingDelay) {
                // Bloom outward then hover before locking on
                this.setDeltaMovement(this.getDeltaMovement().scale(0.84D));
            } else if (target instanceof LivingEntity living && living.isAlive()) {
                Vec3 aim = living.getEyePosition().subtract(0, living.getBbHeight() * 0.25, 0).subtract(this.position());
                if (aim.lengthSqr() > 1.0E-4) {
                    Vec3 desired = aim.normalize().scale(this.homingSpeed);
                    if (this.tickCount == this.homingDelay) {
                        this.setDeltaMovement(desired);
                    } else if (this.tickCount < this.homingDelay + 42) {
                        Vec3 blended = this.getDeltaMovement().scale(0.84D).add(desired.scale(0.16D));
                        if (blended.lengthSqr() > 1.0E-4) {
                            this.setDeltaMovement(blended.normalize().scale(this.homingSpeed));
                        }
                    }
                }
            }
        }

        super.tick();

        // Rich, clearly visible danmaku trail particles on client
        if (this.level().isClientSide()) {
            int style = this.getStyle();
            DustParticleOptions dust = style == STYLE_WEB_ORB ? WHITE_TRAIL
                    : (style == STYLE_HOMING_ORB ? CRIMSON_TRAIL : PURPLE_TRAIL);
            this.level().addParticle(dust, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
            if (this.tickCount % 2 == 0) {
                if (style == STYLE_WEB_ORB) {
                    this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
                } else if (style == STYLE_HOMING_ORB) {
                    this.level().addParticle(ParticleTypes.DRAGON_BREATH, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
                } else {
                    this.level().addParticle(ParticleTypes.WITCH, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
                }
            }
        }

        if (this.tickCount > 110) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        Entity owner = this.getOwner();
        if (target == owner) return;
        // Friendly-fire guard for mob battles: boss/wraith projectiles do not hit own minions or queen
        if ((owner instanceof ArachneQueenEntity || owner instanceof GothicWraithEntity)
                && (target instanceof ArachneQueenEntity || target instanceof GothicKnightEntity
                    || target instanceof GothicWraithEntity || target instanceof CaveSpider)) {
            return;
        }
        if (!this.level().isClientSide() && target instanceof LivingEntity living) {
            living.hurt(this.damageSources().mobProjectile(this, owner instanceof LivingEntity lo ? lo : null), this.damage);
            // Slowness V (amp 4) + Poison + Venom Amplify 10s!
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 140, 4));
            living.addEffect(new MobEffectInstance(MobEffects.POISON, this.poisonDuration, this.poisonAmp));
            if (this.applyVenomAmplify) {
                living.addEffect(new MobEffectInstance(ModEffects.VENOM_AMPLIFY.get(), 200, 0));
            }
            if (this.placeWebOnHit) {
                BlockPos bp = living.blockPosition();
                if (this.level().getBlockState(bp).isAir()) {
                    this.level().setBlock(bp, Blocks.COBWEB.defaultBlockState(), 3);
                }
            }
        }
        this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide() && this.placeWebOnHit) {
            BlockPos bp = result.getBlockPos().relative(result.getDirection());
            if (this.level().getBlockState(bp).isAir()) {
                this.level().setBlock(bp, Blocks.COBWEB.defaultBlockState(), 3);
            }
        }
        this.discard();
    }
}
