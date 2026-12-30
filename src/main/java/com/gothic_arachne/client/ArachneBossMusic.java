package com.gothic_arachne.client;

import com.gothic_arachne.entity.ArachneQueenEntity;
import com.gothic_arachne.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Client-side looping Boss BGM bound to ArachneQueenEntity.
 * Stops and fades out within ~0.6s as soon as the boss dies, is removed, or goes out of range.
 */
@OnlyIn(Dist.CLIENT)
public class ArachneBossMusic extends AbstractTickableSoundInstance {
    private static final Map<ArachneQueenEntity, ArachneBossMusic> ACTIVE = new WeakHashMap<>();
    private final ArachneQueenEntity boss;
    private boolean fadingOut = false;

    public ArachneBossMusic(ArachneQueenEntity boss) {
        super(ModSounds.GOTHIC_BGM.get(), SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        this.boss = boss;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.85F;
        this.pitch = 1.0F;
        this.attenuation = Attenuation.NONE;
        this.x = boss.getX();
        this.y = boss.getY();
        this.z = boss.getZ();
    }

    public static void tickClientMusic(ArachneQueenEntity boss) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || !boss.isAlive() || boss.isRemoved()) {
            return;
        }
        if (player.distanceToSqr(boss) > 52.0D * 52.0D) {
            return;
        }
        ArachneBossMusic current = ACTIVE.get(boss);
        if (current == null || current.isStopped() || !mc.getSoundManager().isActive(current)) {
            ArachneBossMusic music = new ArachneBossMusic(boss);
            ACTIVE.put(boss, music);
            mc.getSoundManager().play(music);
        }
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (this.boss.isRemoved() || !this.boss.isAlive() || player == null || player.distanceToSqr(this.boss) > 56.0D * 56.0D) {
            this.fadingOut = true;
        }

        if (this.fadingOut) {
            this.volume -= 0.08F; // Smooth ~0.55s fade-out immediately on boss death/leave!
            if (this.volume <= 0.02F) {
                this.volume = 0.0F;
                ACTIVE.remove(this.boss);
                this.stop();
            }
            return;
        }

        this.x = this.boss.getX();
        this.y = this.boss.getY();
        this.z = this.boss.getZ();
    }
}
