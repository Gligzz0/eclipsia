package com.eclipsia.entity;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

import com.eclipsia.Eclipsia;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * SOL NEGRO, o Devorador de Auroras - chefe da dimensão Eclipse.
 * 1000 de vida, 3 fases, dano limitado por golpe (30) para impedir "one-shot".
 *  Fase 1: Raios do Eclipse (ataques telegrafados no chão, ignoram armadura).
 *  Fase 2: + Invoca Medusas Lunares e apaga a luz dos jogadores (Escuridão).
 *  Fase 3: + Chuva de meteoros, mais rápido, Gravidade Negra (levitação + lentidão).
 * Se ninguém estiver por perto, ele se regenera rápido. Dropa o Sol de Bolso Roubado.
 */
public class BlackSun extends Monster {
    private static final class Strike {
        final double x, y, z;
        final float damage;
        int fuse;

        Strike(double x, double y, double z, float damage, int fuse) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.damage = damage;
            this.fuse = fuse;
        }
    }

    private final ServerBossEvent bossBar = new ServerBossEvent(UUID.randomUUID(),
            Component.translatable("entity.eclipsia.black_sun"),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
    private final List<Strike> strikes = new ArrayList<>();
    private int phase = 1;

    public BlackSun(EntityType<? extends BlackSun> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 15, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0)
                .add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.ATTACK_DAMAGE, 18.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FLYING_SPEED, 0.45)
                .add(Attributes.FOLLOW_RANGE, 64.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 32.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossBar.removeAllPlayers();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel sl)) return;

        // ---- barra de chefe e jogadores próximos ----
        this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        List<ServerPlayer> near = new ArrayList<>();
        for (ServerPlayer p : sl.players()) {
            if (p.isAlive() && !p.isSpectator() && p.distanceToSqr(this) < 64.0 * 64.0) {
                this.bossBar.addPlayer(p);
                if (!p.isCreative()) near.add(p);
            } else {
                this.bossBar.removePlayer(p);
            }
        }
        if (near.isEmpty()) {
            if (this.tickCount % 20 == 0) this.heal(25.0f);
            return;
        }

        // ---- fases ----
        float frac = this.getHealth() / this.getMaxHealth();
        int newPhase = frac > 0.66f ? 1 : (frac > 0.33f ? 2 : 3);
        if (newPhase != this.phase) {
            this.phase = newPhase;
            for (ServerPlayer p : near) {
                p.displayClientMessage(Component.translatable("msg.eclipsia.black_sun.phase" + newPhase), false);
            }
            if (newPhase == 3) {
                AttributeInstance fly = this.getAttribute(Attributes.FLYING_SPEED);
                if (fly != null) fly.setBaseValue(0.8);
            }
            Eclipsia.run(sl, "playsound minecraft:entity.wither.break_block hostile @a[distance=..80] "
                    + this.getX() + " " + this.getY() + " " + this.getZ() + " 3 0.5");
        }

        // ---- Raios do Eclipse (todas as fases) ----
        int rayInterval = phase == 1 ? 70 : (phase == 2 ? 55 : 40);
        if (this.tickCount % rayInterval == 0) {
            ServerPlayer victim = near.get(this.random.nextInt(near.size()));
            float dmg = phase == 1 ? 10.0f : (phase == 2 ? 14.0f : 18.0f);
            strikes.add(new Strike(victim.getX(), victim.getY(), victim.getZ(), dmg, 30));
        }

        // ---- Fase 2+: Eclipse (escuridão + invocação) ----
        if (phase >= 2 && this.tickCount % 240 == 0) {
            for (ServerPlayer p : near) {
                p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0));
            }
            if (sl.getEntitiesOfClass(LunarJelly.class, this.getBoundingBox().inflate(40.0)).size() < 6) {
                for (int i = 0; i < 2; i++) {
                    double ox = this.getX() + (this.random.nextDouble() - 0.5) * 10.0;
                    double oz = this.getZ() + (this.random.nextDouble() - 0.5) * 10.0;
                    Eclipsia.run(sl, "summon eclipsia:lunar_jelly " + ox + " " + this.getY() + " " + oz);
                }
            }
        }

        // ---- Fase 3: chuva de meteoros e gravidade negra ----
        if (phase == 3) {
            if (this.tickCount % 30 == 0) {
                ServerPlayer p = near.get(this.random.nextInt(near.size()));
                strikes.add(new Strike(p.getX() + (this.random.nextDouble() - 0.5) * 8.0, p.getY(),
                        p.getZ() + (this.random.nextDouble() - 0.5) * 8.0, 22.0f, 25));
            }
            if (this.tickCount % 300 == 0) {
                for (ServerPlayer p : near) {
                    p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 60, 1));
                    p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 1));
                }
            }
        }

        // ---- resolver ataques agendados ----
        for (Iterator<Strike> it = strikes.iterator(); it.hasNext();) {
            Strike s = it.next();
            s.fuse--;
            if (s.fuse % 3 == 0) {
                sl.sendParticles(ParticleTypes.FLAME, s.x, s.y + 0.1, s.z, 10, 1.6, 0.05, 1.6, 0.0);
            }
            if (s.fuse <= 0) {
                sl.sendParticles(ParticleTypes.EXPLOSION, s.x, s.y + 0.5, s.z, 6, 1.2, 0.5, 1.2, 0.0);
                sl.sendParticles(ParticleTypes.LAVA, s.x, s.y + 0.5, s.z, 30, 1.5, 0.5, 1.5, 0.0);
                Eclipsia.run(sl, "playsound minecraft:entity.generic.explode hostile @a[distance=..64] " + s.x + " " + s.y + " " + s.z + " 1.5 0.8");
                for (ServerPlayer p : near) {
                    double dx = p.getX() - s.x, dy = p.getY() - s.y, dz = p.getZ() - s.z;
                    if (dx * dx + dy * dy + dz * dz < 3.6 * 3.6) {
                        p.hurtServer(sl, sl.damageSources().magic(), s.damage);
                    }
                }
                it.remove();
            }
        }
    }
}
