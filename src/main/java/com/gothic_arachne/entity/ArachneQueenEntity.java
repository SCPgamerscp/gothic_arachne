package com.gothic_arachne.entity;

import com.gothic_arachne.registry.ModEffects;
import com.gothic_arachne.registry.ModEntities;
import com.gothic_arachne.registry.ModItems;
import com.gothic_arachne.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * アラクネの女王アリア (Arachne Queen Aria)
 * - HP: 1000, Armor: 60, Base Attack: 30 (Warden-tier) -> Phase 2 (HP <= 500): 45 (1.5x)
 * - MobType.ARTHROPOD (Bane of Arthropods applies!)
 * - Permanent Regeneration V
 * - Phase 1 Poison II (8 min), Phase 2 Poison VII (8 min), Venom Amplify (15x poison dmg, 10s)
 * - Combat Style: 50/50 Melee + Touhou-style Dense Danmaku!
 *   * Melee combo (2 hits or ~3.5s) -> acrobatic Backstep -> Danmaku Phase (sideways strafe at mid-range)
 *   * Fires dense danmaku every ~2.0s (1.5s in Phase 2):
 *     1. Omnidirectional Double Ring (glowing purple venom + white web orbs)
 *     2. Continuous Multi-Arm Spiral Stream
 *     3. Aimed 5-way ~ 9-way Multi-Burst Fan
 *     4. Delayed Petal-Bloom Homing Orbs
 *   * Warning-Sigil Ultimate (Skull / Web / Spider silhouette) + Spell-Card Combo Barrage
 *   * Minion Summon (10 buffed Cave Spiders + Gothic Knights / Wraiths)
 * - Full Mob-Battle support (instant retaliation + minion target sync + friendly-fire guard)
 * - Drops: Venom Web Blade (25 DMG, 6 SPD) + 7-12 Venom Immunity Potions (10 min)
 */
public class ArachneQueenEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<Boolean> DATA_CLIMBING =
            SynchedEntityData.defineId(ArachneQueenEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_PHASE2 =
            SynchedEntityData.defineId(ArachneQueenEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_ACTION =
            SynchedEntityData.defineId(ArachneQueenEntity.class, EntityDataSerializers.INT);

    // Action state IDs for GeckoLib animation controller
    public static final int ACT_NONE = 0;
    public static final int ACT_SLASH = 1;
    public static final int ACT_WEB_CAST = 2;
    public static final int ACT_DASH = 3;
    public static final int ACT_BARRAGE = 4;
    public static final int ACT_ULTIMATE = 5;
    public static final int ACT_SUMMON = 6;
    public static final int ACT_PHASE2_ROAR = 7;

    // Combat AI Modes (50/50 Melee <-> Danmaku)
    private static final int MODE_MELEE = 0;
    private static final int MODE_DANMAKU = 1;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.gothic_arachne.arachne_queen"),
            BossEvent.BossBarColor.PURPLE,
            BossEvent.BossBarOverlay.NOTCHED_10);

    private int actionTimer = 0;
    private int combatMode = MODE_DANMAKU; // Start with danmaku or quickly transition after melee
    private int meleeHitsInCombo = 0;
    private int modeTicks = 0;
    private int danmakuVolleysInPhase = 0;

    private int danmakuCooldown = 25;   // ~2.0s (40 ticks) Phase 1, ~1.5s (30 ticks) Phase 2
    private int summonCooldown = 1200;
    private int ultimateCooldown = 220;
    private int bgmTick = 0;
    private int warningPatternType = 0; // 0: Skull, 1: Web, 2: Spider Silhouette
    private int lastDanmakuPattern = -1;

    // Strafing & multi-tick danmaku stream state
    private int strafeDir = 1;
    private int strafeFlipTimer = 45;
    private int spiralTicksRemaining = 0;
    private double spiralAngle = 0.0D;
    private int fanBurstsRemaining = 0;
    private int fanBurstDelay = 0;
    private int ringWave2Delay = 0;

    private static final DustParticleOptions PURPLE_DUST = new DustParticleOptions(new Vector3f(0.75F, 0.25F, 1.0F), 1.6F);
    private static final DustParticleOptions CRIMSON_DUST = new DustParticleOptions(new Vector3f(0.95F, 0.12F, 0.28F), 1.8F);

    public ArachneQueenEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0D)
                .add(Attributes.ARMOR, 60.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 12.0D)
                .add(Attributes.ATTACK_DAMAGE, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD; // Bane of Arthropods (虫特効) effective!
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_CLIMBING, false);
        this.entityData.define(DATA_PHASE2, false);
        this.entityData.define(DATA_ACTION, ACT_NONE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        // Melee goal only runs during MODE_MELEE so she doesn't blindly stick in melee during Danmaku phase!
        this.goalSelector.addGoal(2, new ConditionalMeleeGoal(this, 1.18D, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    private static class ConditionalMeleeGoal extends MeleeAttackGoal {
        private final ArachneQueenEntity queen;

        public ConditionalMeleeGoal(ArachneQueenEntity queen, double speed, boolean followEvenIfNotSeen) {
            super(queen, speed, followEvenIfNotSeen);
            this.queen = queen;
        }

        @Override
        public boolean canUse() {
            return queen.combatMode == MODE_MELEE && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return queen.combatMode == MODE_MELEE && super.canContinueToUse();
        }
    }

    public boolean isPhase2() {
        return this.entityData.get(DATA_PHASE2);
    }

    public int getActionState() {
        return this.entityData.get(DATA_ACTION);
    }

    private void setActionState(int state, int ticks) {
        this.entityData.set(DATA_ACTION, state);
        this.actionTimer = ticks;
    }

    @Override
    public boolean onClimbable() {
        return this.entityData.get(DATA_CLIMBING);
    }

    @Override
    public void makeStuckInBlock(net.minecraft.world.level.block.state.BlockState state, Vec3 motionMultiplier) {
        if (!state.is(Blocks.COBWEB)) {
            super.makeStuckInBlock(state, motionMultiplier);
        }
    }

    private int getPoisonAmplifier() {
        // Phase 1: Poison II (amp 1), Phase 2: Poison VII (amp 6)
        return this.isPhase2() ? 6 : 1;
    }

    private float getCurrentAttackPower() {
        // Phase 1 base: 30.0, Phase 2 base: 45.0 — reads live attribute so -60% ATK debuffs apply!
        if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            return (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        }
        return this.isPhase2() ? 45.0F : 30.0F;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            if (this.tickCount % 10 == 0) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.gothic_arachne.client.ArachneBossMusic.tickClientMusic(this));
            }
            return;
        }
        {
            this.entityData.set(DATA_CLIMBING, this.horizontalCollision);
            if (this.horizontalCollision && this.tickCount % 12 == 0) {
                this.playSound(ModSounds.CLIMB.get(), 0.7F, 1.0F);
            }

            // Permanent Regeneration V (amplifier = 4)
            if (this.isAlive() && (!this.hasEffect(MobEffects.REGENERATION) || this.tickCount % 40 == 0)) {
                this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 4, false, false));
            }

            // Phase 2 trigger at <= 50% HP (500 HP)
            if (!this.isPhase2() && this.getHealth() <= this.getMaxHealth() * 0.5F) {
                triggerPhase2();
            }

            // Boss BGM is handled client-side via ArachneBossMusic (stops immediately on death)

            // Always tick active multi-tick danmaku streams (spiral / multi-burst fan / double ring)
            tickActiveDanmakuStreams();

            // Update action animation timer
            if (this.actionTimer > 0) {
                this.actionTimer--;
                handleOngoingAction();
                if (this.actionTimer == 0) {
                    this.entityData.set(DATA_ACTION, ACT_NONE);
                }
            }

            // Always tick combat AI & independent cooldowns (never blocked by melee hits!)
            tickCombatAI();
        }
    }

    private void triggerPhase2() {
        this.entityData.set(DATA_PHASE2, true);
        if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(45.0D);
        }
        if (this.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.42D);
        }
        setActionState(ACT_PHASE2_ROAR, 36);

        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(PURPLE_DUST, this.getX(), this.getY() + 1.2, this.getZ(), 120, 2.2, 1.6, 2.2, 0.2);
            sl.sendParticles(CRIMSON_DUST, this.getX(), this.getY() + 1.2, this.getZ(), 80, 1.8, 1.4, 1.8, 0.25);
            sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.0, this.getZ(), 3, 1.0, 0.5, 1.0, 0.0);
            sl.playSound(null, this.blockPosition(), ModSounds.SLASH.get(), SoundSource.HOSTILE, 1.6F, 0.65F);

            for (Player p : sl.players()) {
                if (p.distanceToSqr(this) < 48 * 48) {
                    p.sendSystemMessage(Component.translatable("message.gothic_arachne.phase2").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
                }
            }
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(7.5))) {
                if (e != this && !(e instanceof CaveSpider) && !(e instanceof GothicKnightEntity) && !(e instanceof GothicWraithEntity)) {
                    Vec3 push = e.position().subtract(this.position()).normalize().scale(1.6);
                    e.setDeltaMovement(push.x, 0.65, push.z);
                    e.hurtMarked = true;
                }
            }
            // Immediately unleash a celebratory Phase 2 dense ring!
            fireOmnidirectionalRing(32, 0.0D, false);
        }
        this.combatMode = MODE_DANMAKU;
        this.modeTicks = 0;
        this.danmakuCooldown = 25;
    }

    private void tickCombatAI() {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) return;

        // Cooldowns always count down regardless of melee hits
        if (danmakuCooldown > 0) danmakuCooldown--;
        if (summonCooldown > 0) summonCooldown--;
        if (ultimateCooldown > 0) ultimateCooldown--;
        modeTicks++;

        // Don't interrupt phase2 roar or ultimate charge
        int curAct = this.getActionState();
        if (curAct == ACT_PHASE2_ROAR) return;

        // 1. Movement during Danmaku Phase (or Ultimate): sideways strafe while keeping optimal mid-range!
        if (combatMode == MODE_DANMAKU || curAct == ACT_ULTIMATE) {
            performStrafeMovement(target);
        }

        if (curAct == ACT_ULTIMATE) return;

        // 2. Ultimate with Warning Sigils (Skull / Spider Web / Spider Silhouette)
        if (ultimateCooldown <= 0) {
            warningPatternType = this.random.nextInt(3);
            setActionState(ACT_ULTIMATE, 42);
            ultimateCooldown = this.isPhase2() ? 200 : 270;
            this.combatMode = MODE_DANMAKU;
            this.modeTicks = 0;
            if (this.level() instanceof ServerLevel sl) {
                for (Player p : sl.players()) {
                    if (p.distanceToSqr(this) < 48 * 48) {
                        p.sendSystemMessage(Component.translatable("message.gothic_arachne.ultimate_warn").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
                    }
                }
                sl.playSound(null, this.blockPosition(), ModSounds.CRYSTAL.get(), SoundSource.HOSTILE, 1.5F, 0.7F);
            }
            return;
        }

        // 3. Minion Summon (10 Buffed Cave Spiders + Knights/Wraiths)
        if (summonCooldown <= 0) {
            setActionState(ACT_SUMMON, 24);
            summonMinions();
            summonCooldown = 1200; // 1 minute (60s)
            return;
        }

        // 4. Phase transitions & Danmaku firing (~2.0s cadence!)
        if (combatMode == MODE_MELEE) {
            // After 2 melee combo hits or 3.75s in melee -> acrobatic backstep into Danmaku phase!
            if (meleeHitsInCombo >= 2 || modeTicks >= 75) {
                performBackstep(target);
                combatMode = MODE_DANMAKU;
                modeTicks = 0;
                meleeHitsInCombo = 0;
                danmakuVolleysInPhase = 0;
                danmakuCooldown = 12; // Fire first barrage right after leaping back!
            }
        } else {
            // MODE_DANMAKU: strafe sideways and fire Touhou-style dense danmaku every ~2 seconds!
            if (danmakuCooldown <= 0) {
                launchNextDanmakuPattern(target);
                danmakuVolleysInPhase++;
                danmakuCooldown = this.isPhase2() ? 32 : 42; // ~1.6s Phase 2 / ~2.1s Phase 1
            }

            // After 3 danmaku volleys (~6-7s), dash back into Melee phase (50/50 Melee & Danmaku!)
            if (danmakuVolleysInPhase >= 3 && danmakuCooldown <= 15 && spiralTicksRemaining <= 0) {
                combatMode = MODE_MELEE;
                modeTicks = 0;
                meleeHitsInCombo = 0;
                performDashRush(target);
            }
        }
    }

    private void performStrafeMovement(LivingEntity target) {
        this.getNavigation().stop();
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);

        strafeFlipTimer--;
        if (strafeFlipTimer <= 0 || this.horizontalCollision) {
            strafeDir = -strafeDir;
            strafeFlipTimer = 35 + this.random.nextInt(35);
        }

        double dist = this.distanceTo(target);
        float forward = 0.0F;
        if (dist < 7.5D) {
            forward = -0.65F; // Back off if opponent gets too close
        } else if (dist > 15.0D) {
            forward = 0.55F;  // Drift closer if too far
        }
        float strafe = strafeDir * (this.isPhase2() ? 0.85F : 0.72F);
        this.getMoveControl().strafe(forward, strafe);
    }

    private void performBackstep(LivingEntity target) {
        Vec3 away = this.position().subtract(target.position());
        Vec3 horiz = new Vec3(away.x, 0, away.z);
        if (horiz.lengthSqr() < 0.01D) {
            horiz = new Vec3(1, 0, 0);
        } else {
            horiz = horiz.normalize();
        }
        // Add slight sideways flick for stylish acrobatic evade
        Vec3 side = new Vec3(-horiz.z * strafeDir, 0, horiz.x * strafeDir).scale(0.35D);
        Vec3 vel = horiz.scale(1.35D).add(side);
        this.setDeltaMovement(vel.x, 0.42D, vel.z);
        this.hurtMarked = true;
        this.getNavigation().stop();
        this.playSound(ModSounds.DASH.get(), 1.15F, 1.25F);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(PURPLE_DUST, this.getX(), this.getY() + 0.9, this.getZ(), 24, 0.8, 0.5, 0.8, 0.08);
        }
    }

    private void performDashRush(LivingEntity target) {
        setActionState(ACT_DASH, 16);
        Vec3 dir = target.position().subtract(this.position());
        Vec3 horiz = new Vec3(dir.x, 0, dir.z);
        if (horiz.lengthSqr() > 0.01D) {
            horiz = horiz.normalize();
            this.setDeltaMovement(horiz.x * 1.55D, 0.30D, horiz.z * 1.55D);
            this.hurtMarked = true;
        }
        this.playSound(ModSounds.DASH.get(), 1.2F, 1.0F);
    }

    private void launchNextDanmakuPattern(LivingEntity target) {
        // Pick among 4 dense Touhou patterns without repeating the same one twice in a row
        int pattern = this.random.nextInt(4);
        if (pattern == lastDanmakuPattern) {
            pattern = (pattern + 1) % 4;
        }
        lastDanmakuPattern = pattern;

        setActionState(ACT_BARRAGE, 20);

        switch (pattern) {
            case 0 -> {
                // 1. Omnidirectional Double Ring (Wave 1 now, Wave 2 staggered 8 ticks later!)
                fireOmnidirectionalRing(this.isPhase2() ? 32 : 22, 0.0D, false);
                ringWave2Delay = 8;
            }
            case 1 -> {
                // 2. Continuous Multi-Arm Touhou Spiral Stream!
                spiralTicksRemaining = this.isPhase2() ? 32 : 24;
                spiralAngle = Math.atan2(target.getZ() - this.getZ(), target.getX() - this.getX());
                this.playSound(ModSounds.CRYSTAL.get(), 1.2F, 1.15F);
            }
            case 2 -> {
                // 3. Aimed 5-way ~ 9-way Multi-Burst Fan!
                fireAimedFan(target, this.isPhase2() ? 9 : 7, true);
                fanBurstsRemaining = this.isPhase2() ? 2 : 1;
                fanBurstDelay = 7;
            }
            default -> {
                // 4. Delayed Petal-Bloom Homing Orbs!
                fireDelayedHomingBloom(target, this.isPhase2() ? 10 : 6);
            }
        }
    }

    private void tickActiveDanmakuStreams() {
        LivingEntity target = this.getTarget();

        // Staggered Wave 2 of Omnidirectional Double Ring
        if (ringWave2Delay > 0) {
            ringWave2Delay--;
            if (ringWave2Delay == 0) {
                int count = this.isPhase2() ? 32 : 22;
                fireOmnidirectionalRing(count, Math.PI / count, true);
            }
        }

        // Continuous Touhou Spiral Stream (3 arms Phase 1, 4 arms Phase 2)
        if (spiralTicksRemaining > 0) {
            spiralTicksRemaining--;
            if (spiralTicksRemaining % 3 == 0) {
                int arms = this.isPhase2() ? 4 : 3;
                int poisonAmp = getPoisonAmplifier();
                float dmg = getCurrentAttackPower() * 0.42F;
                double yAim = 0.0D;
                if (target != null && target.isAlive()) {
                    double dy = (target.getY() + target.getBbHeight() * 0.5) - (this.getY() + 1.35);
                    double dist = Math.max(4.0D, this.distanceTo(target));
                    yAim = Math.max(-0.35D, Math.min(0.35D, dy / dist));
                }
                for (int a = 0; a < arms; a++) {
                    double ang = spiralAngle + (Math.PI * 2.0 * a) / arms;
                    double dx = Math.cos(ang);
                    double dz = Math.sin(ang);
                    boolean isWeb = (a % 2 == 1);
                    VenomWebProjectile proj = new VenomWebProjectile(
                            this.level(), this, dmg, poisonAmp, 9600, true, false);
                    proj.setStyle(isWeb ? VenomWebProjectile.STYLE_WEB_ORB : VenomWebProjectile.STYLE_VENOM_ORB);
                    proj.setBulletScale(0.95F);
                    proj.setPos(this.getX() + dx * 1.1, this.getY() + 1.35, this.getZ() + dz * 1.1);
                    proj.shoot(dx, yAim, dz, this.isPhase2() ? 1.05F : 0.90F, 0.0F);
                    this.level().addFreshEntity(proj);
                }
                spiralAngle += 0.24D * strafeDir;
                if (spiralTicksRemaining % 6 == 0) {
                    this.playSound(ModSounds.WEB_PLACE.get(), 0.9F, 1.25F);
                }
            }
        }

        // Multi-burst Aimed Fan (5-way ~ 9-way)
        if (fanBurstsRemaining > 0) {
            fanBurstDelay--;
            if (fanBurstDelay <= 0) {
                fanBurstsRemaining--;
                fanBurstDelay = 7;
                if (target != null && target.isAlive()) {
                    int ways = this.isPhase2() ? (fanBurstsRemaining == 1 ? 9 : 7) : 5;
                    fireAimedFan(target, ways, fanBurstsRemaining == 0);
                }
            }
        }
    }

    private void handleOngoingAction() {
        if (!(this.level() instanceof ServerLevel sl)) return;
        int act = this.getActionState();

        if (act == ACT_ULTIMATE) {
            // Render warning silhouette particles on the ground around Aria during windup!
            if (this.actionTimer > 8 && this.actionTimer % 3 == 0) {
                spawnWarningSigilParticles(sl, warningPatternType);
            }
            // Unleash Spell-Card Combo: Dense Ring + Continuous Spiral + Delayed Homing Bloom!
            if (this.actionTimer == 8) {
                fireOmnidirectionalRing(this.isPhase2() ? 36 : 26, 0.0D, true);
                ringWave2Delay = 6;
                spiralTicksRemaining = this.isPhase2() ? 30 : 21;
                spiralAngle = 0.0D;
                LivingEntity t = this.getTarget();
                if (t != null && t.isAlive()) {
                    fireDelayedHomingBloom(t, this.isPhase2() ? 8 : 6);
                }
                sl.sendParticles(PURPLE_DUST, this.getX(), this.getY() + 1.0, this.getZ(), 100, 4.0, 1.2, 4.0, 0.25);
                sl.playSound(null, this.blockPosition(), ModSounds.SLASH.get(), SoundSource.HOSTILE, 1.6F, 0.75F);
            }
        } else if (act == ACT_DASH && this.actionTimer % 2 == 0) {
            sl.sendParticles(PURPLE_DUST, this.getX(), this.getY() + 0.8, this.getZ(), 8, 0.5, 0.4, 0.5, 0.05);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.2))) {
                if (e != this && !(e instanceof CaveSpider) && !(e instanceof GothicKnightEntity) && !(e instanceof GothicWraithEntity)) {
                    applyVenomHit(e, getCurrentAttackPower() * 0.75F);
                }
            }
        }
    }

    private void spawnWarningSigilParticles(ServerLevel sl, int pattern) {
        double cx = this.getX();
        double cy = this.getY() + 0.25;
        double cz = this.getZ();

        if (pattern == 0) {
            // Skull (髑髏) warning sigil
            for (int i = 0; i < 24; i++) {
                double a = (Math.PI * 2.0 * i) / 24.0;
                sl.sendParticles(CRIMSON_DUST, cx + Math.cos(a) * 3.0, cy, cz + Math.sin(a) * 3.0, 1, 0, 0, 0, 0);
            }
            sl.sendParticles(PURPLE_DUST, cx - 1.0, cy, cz - 0.6, 6, 0.25, 0.1, 0.25, 0);
            sl.sendParticles(PURPLE_DUST, cx + 1.0, cy, cz - 0.6, 6, 0.25, 0.1, 0.25, 0);
            for (double dx = -1.2; dx <= 1.2; dx += 0.4) {
                sl.sendParticles(CRIMSON_DUST, cx + dx, cy, cz + 1.6, 2, 0.05, 0.05, 0.05, 0);
            }
        } else if (pattern == 1) {
            // Spider Web (蜘蛛の巣) warning rings & 8 spokes
            for (int s = 0; s < 8; s++) {
                double a = (Math.PI * 2.0 * s) / 8.0;
                for (double r = 1.0; r <= 5.5; r += 0.9) {
                    sl.sendParticles(PURPLE_DUST, cx + Math.cos(a) * r, cy, cz + Math.sin(a) * r, 1, 0, 0, 0, 0);
                }
            }
            for (double r : new double[]{2.2, 4.4}) {
                for (int i = 0; i < 20; i++) {
                    double a = (Math.PI * 2.0 * i) / 20.0;
                    sl.sendParticles(CRIMSON_DUST, cx + Math.cos(a) * r, cy, cz + Math.sin(a) * r, 1, 0, 0, 0, 0);
                }
            }
        } else {
            // Spider Silhouette (蜘蛛のシルエット)
            sl.sendParticles(CRIMSON_DUST, cx, cy, cz - 0.8, 8, 0.4, 0.1, 0.4, 0);
            sl.sendParticles(PURPLE_DUST, cx, cy, cz + 1.2, 12, 0.7, 0.1, 0.9, 0);
            double[] legAngles = {-0.7, -0.25, 0.25, 0.7};
            for (int side : new int[]{-1, 1}) {
                for (double ang : legAngles) {
                    for (double r = 1.2; r <= 4.5; r += 0.75) {
                        double lx = cx + side * Math.cos(ang) * r;
                        double lz = cz + Math.sin(ang) * r;
                        sl.sendParticles(CRIMSON_DUST, lx, cy, lz, 1, 0, 0, 0, 0);
                    }
                }
            }
        }
    }

    private void fireOmnidirectionalRing(int count, double angleOffset, boolean placeSomeWebs) {
        int poisonAmp = getPoisonAmplifier();
        float dmg = getCurrentAttackPower() * 0.48F;
        double yAim = 0.0D;
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            double dy = (target.getY() + target.getBbHeight() * 0.5) - (this.getY() + 1.25);
            double dist = Math.max(4.0D, this.distanceTo(target));
            yAim = Math.max(-0.35D, Math.min(0.35D, dy / dist));
        }

        for (int i = 0; i < count; i++) {
            double angle = angleOffset + (Math.PI * 2.0 * i) / count;
            double dx = Math.cos(angle);
            double dz = Math.sin(angle);
            boolean isWeb = (i % 2 == 1);
            boolean placeWeb = placeSomeWebs && (i % 6 == 0);
            VenomWebProjectile proj = new VenomWebProjectile(
                    this.level(), this, dmg, poisonAmp, 9600, true, placeWeb);
            proj.setStyle(isWeb ? VenomWebProjectile.STYLE_WEB_ORB : VenomWebProjectile.STYLE_VENOM_ORB);
            proj.setBulletScale(isWeb ? 1.05F : 1.15F);
            proj.setPos(this.getX() + dx * 1.2, this.getY() + 1.25, this.getZ() + dz * 1.2);
            proj.shoot(dx, yAim, dz, this.isPhase2() ? 1.05F : 0.88F, 0.0F);
            this.level().addFreshEntity(proj);
        }
        this.playSound(ModSounds.WEB_PLACE.get(), 1.3F, 0.95F);
    }

    private void fireAimedFan(LivingEntity target, int ways, boolean includeWebCenter) {
        Vec3 dir = target.getEyePosition().subtract(0, target.getBbHeight() * 0.25, 0)
                .subtract(this.getX(), this.getY() + 1.35, this.getZ()).normalize();
        int poisonAmp = getPoisonAmplifier();
        float dmg = getCurrentAttackPower() * 0.50F;
        double totalSpread = Math.toRadians(ways >= 9 ? 76.0 : (ways >= 7 ? 62.0 : 46.0));

        for (int i = 0; i < ways; i++) {
            double frac = ways > 1 ? ((double) i / (ways - 1) - 0.5D) : 0.0D;
            double yawOff = frac * totalSpread;
            Vec3 d = dir.yRot((float) yawOff).normalize();
            boolean isWeb = (i % 2 == 1);
            boolean placeWeb = includeWebCenter && (i == ways / 2);
            VenomWebProjectile proj = new VenomWebProjectile(
                    this.level(), this, dmg, poisonAmp, 9600, true, placeWeb);
            proj.setStyle(isWeb ? VenomWebProjectile.STYLE_WEB_ORB : VenomWebProjectile.STYLE_VENOM_ORB);
            proj.setBulletScale(1.10F);
            proj.setPos(this.getX() + d.x * 1.0, this.getY() + 1.35, this.getZ() + d.z * 1.0);
            proj.shoot(d.x, d.y, d.z, this.isPhase2() ? 1.25F : 1.08F, 0.0F);
            this.level().addFreshEntity(proj);
        }
        this.playSound(ModSounds.SLASH.get(), 1.1F, 1.3F);
    }

    private void fireDelayedHomingBloom(LivingEntity target, int count) {
        int poisonAmp = getPoisonAmplifier();
        float dmg = getCurrentAttackPower() * 0.52F;
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 * i) / count;
            double dx = Math.cos(angle);
            double dz = Math.sin(angle);
            double dy = 0.28 + 0.18 * Math.sin(angle * 2.0);
            VenomWebProjectile proj = new VenomWebProjectile(
                    this.level(), this, dmg, poisonAmp, 9600, true, false);
            // Bloom outward, pause 14 + staggered ticks, then home in!
            proj.configureHoming(target, 14 + (i % 3) * 3, this.isPhase2() ? 1.28F : 1.08F);
            proj.setPos(this.getX() + dx * 1.3, this.getY() + 1.6, this.getZ() + dz * 1.3);
            proj.setDeltaMovement(dx * 0.42, dy * 0.35, dz * 0.42);
            this.level().addFreshEntity(proj);
        }
        this.playSound(ModSounds.CRYSTAL.get(), 1.35F, 1.35F);
    }

    private void summonMinions() {
        if (!(this.level() instanceof ServerLevel sl)) return;
        // Always summon 10 buffed Cave Spiders (Resistance IV, Strength V, Regeneration II)!
        for (int i = 0; i < 10; i++) {
            CaveSpider spider = EntityType.CAVE_SPIDER.create(sl);
            if (spider != null) {
                double a = (Math.PI * 2.0 * i) / 10.0;
                double sx = this.getX() + Math.cos(a) * 3.2;
                double sz = this.getZ() + Math.sin(a) * 3.2;
                spider.moveTo(sx, this.getY() + 0.3, sz, this.getYRot(), 0.0F);
                spider.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 24000, 3)); // Resistance IV
                spider.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 24000, 4));      // Strength V
                spider.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 24000, 1));      // Regeneration II
                if (this.getTarget() != null) spider.setTarget(this.getTarget());
                sl.addFreshEntity(spider);
            }
        }
        int guardCount = this.isPhase2() ? 2 : 1;
        for (int i = 0; i < guardCount; i++) {
            GothicKnightEntity knight = ModEntities.GOTHIC_KNIGHT.get().create(sl);
            if (knight != null) {
                knight.moveTo(this.getX() + (i == 0 ? 4.0 : -4.0), this.getY() + 0.3, this.getZ(), 0, 0);
                if (this.getTarget() != null) knight.setTarget(this.getTarget());
                sl.addFreshEntity(knight);
            }
            GothicWraithEntity wraith = ModEntities.GOTHIC_WRAITH.get().create(sl);
            if (wraith != null) {
                wraith.moveTo(this.getX(), this.getY() + 1.5, this.getZ() + (i == 0 ? 4.0 : -4.0), 0, 0);
                if (this.getTarget() != null) wraith.setTarget(this.getTarget());
                sl.addFreshEntity(wraith);
            }
        }
        sl.sendParticles(PURPLE_DUST, this.getX(), this.getY() + 1.0, this.getZ(), 50, 3.0, 1.0, 3.0, 0.1);
        sl.playSound(null, this.blockPosition(), ModSounds.CRYSTAL.get(), SoundSource.HOSTILE, 1.4F, 1.1F);
    }

    private void applyVenomHit(LivingEntity target, float dmg) {
        target.hurt(this.damageSources().mobAttack(this), dmg);
        target.addEffect(new MobEffectInstance(MobEffects.POISON, 9600, getPoisonAmplifier())); // 8 min!
        target.addEffect(new MobEffectInstance(ModEffects.VENOM_AMPLIFY.get(), 200, 0));         // 15x Poison 10s!
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        Entity attacker = src.getEntity();
        // Ignore accidental friendly fire from her own minions
        if (attacker instanceof CaveSpider || attacker instanceof GothicKnightEntity || attacker instanceof GothicWraithEntity) {
            return false;
        }
        boolean result = super.hurt(src, amount);
        // Instant retaliation for mob battles (vanilla, modded bosses, Mob Battle Mod, indirect hits)
        if (result && !this.level().isClientSide() && attacker instanceof LivingEntity living && living != this && living.isAlive()) {
            boolean isCreativeOrSpectator = (living instanceof Player p) && (p.isCreative() || p.isSpectator());
            if (!isCreativeOrSpectator) {
                this.setTarget(living);
            }
        }
        return result;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        setActionState(ACT_SLASH, 10);
        this.playSound(ModSounds.SLASH.get(), 1.2F, this.isPhase2() ? 1.15F : 1.0F);
        meleeHitsInCombo++;
        if (target instanceof LivingEntity living) {
            applyVenomHit(living, getCurrentAttackPower());
            return true;
        }
        return super.doHurtTarget(target);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource src, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(src, looting, recentlyHit);
        this.spawnAtLocation(new ItemStack(ModItems.VENOM_WEB_BLADE.get()));
        int count = 7 + this.random.nextInt(6); // 7..12 inclusive
        this.spawnAtLocation(new ItemStack(ModItems.VENOM_IMMUNITY_POTION.get(), count));
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return ModSounds.HIT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ENEMY_DIE.get();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 3, state -> {
            if (!this.isAlive()) {
                return state.setAndContinue(RawAnimation.begin().thenPlayAndHold("animation.arachne_queen.death"));
            }
            int act = this.getActionState();
            if (act == ACT_PHASE2_ROAR) return state.setAndContinue(RawAnimation.begin().thenPlay("animation.arachne_queen.phase2_roar"));
            if (act == ACT_ULTIMATE) return state.setAndContinue(RawAnimation.begin().thenPlay("animation.arachne_queen.ultimate_charge"));
            if (act == ACT_SUMMON) return state.setAndContinue(RawAnimation.begin().thenPlay("animation.arachne_queen.summon"));
            if (act == ACT_BARRAGE) return state.setAndContinue(RawAnimation.begin().thenPlay("animation.arachne_queen.barrage"));
            if (act == ACT_SLASH) return state.setAndContinue(RawAnimation.begin().thenPlay("animation.arachne_queen.slash"));
            if (act == ACT_WEB_CAST) return state.setAndContinue(RawAnimation.begin().thenPlay("animation.arachne_queen.web_cast"));
            if (act == ACT_DASH) return state.setAndContinue(RawAnimation.begin().thenPlay("animation.arachne_queen.dash"));
            if (this.onClimbable()) return state.setAndContinue(RawAnimation.begin().thenLoop("animation.arachne_queen.climb"));
            if (state.isMoving()) return state.setAndContinue(RawAnimation.begin().thenLoop("animation.arachne_queen.walk"));
            return state.setAndContinue(RawAnimation.begin().thenLoop("animation.arachne_queen.idle"));
        }));

        // Dedicated facial expression controller (12 expressions!)
        controllers.add(new AnimationController<>(this, "expression", 2, state -> {
            if (!this.isAlive()) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("animation.arachne_queen.expr_sad"));
            }
            int act = this.getActionState();
            if (this.isPhase2() || act == ACT_PHASE2_ROAR || act == ACT_ULTIMATE) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("animation.arachne_queen.expr_angry"));
            }
            if (act == ACT_SLASH || act == ACT_DASH || act == ACT_BARRAGE) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("animation.arachne_queen.expr_fierce"));
            }
            if (act == ACT_SUMMON) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("animation.arachne_queen.expr_smug"));
            }
            if (this.hurtTime > 0) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("animation.arachne_queen.expr_surprised"));
            }
            return state.setAndContinue(RawAnimation.begin().thenLoop("animation.arachne_queen.expr_normal"));
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
