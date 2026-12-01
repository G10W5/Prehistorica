package com.prehistorica.entity;

import com.prehistorica.registry.ModEntities;
import com.prehistorica.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Tranquilizer dart fired from any vanilla Bow or Crossbow.
 * Deals minimal non-lethal dart poke damage and injects sedative into dinosaurs (knocking them safely asleep for 60s)
 * or slows & weakens other living mobs.
 */
public class TranqArrowEntity extends AbstractArrow {
    public TranqArrowEntity(EntityType<? extends TranqArrowEntity> type, Level level) {
        super(type, level);
        this.setBaseDamage(0.5);
    }

    public TranqArrowEntity(Level level, LivingEntity shooter, ItemStack pickupStack, @Nullable ItemStack firedFromWeapon) {
        super(ModEntities.TRANQ_ARROW.get(), shooter, level, pickupStack, firedFromWeapon);
        this.setBaseDamage(0.5);
    }

    public TranqArrowEntity(Level level, double x, double y, double z, ItemStack pickupStack, @Nullable ItemStack firedFromWeapon) {
        super(ModEntities.TRANQ_ARROW.get(), x, y, z, level, pickupStack, firedFromWeapon);
        this.setBaseDamage(0.5);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && !this.isInGround()) {
            this.level().addParticle(
                    ParticleTypes.GLOW,
                    this.getX(), this.getY(), this.getZ(),
                    0.0, 0.0, 0.0
            );
        }
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Player shooter = this.getOwner() instanceof Player p ? p : null;
        if (target instanceof DinoEntity dino) {
            dino.applyTranquilizer(shooter);
            serverLevel.sendParticles(ParticleTypes.GLOW,
                    dino.getX(), dino.getY() + dino.getBbHeight() * 0.6, dino.getZ(),
                    10, 0.35, 0.35, 0.35, 0.04);
            dino.playSound(SoundEvents.BREEZE_IDLE_AIR, 0.7f, 1.5f);
        } else {
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 2));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1));
            serverLevel.sendParticles(ParticleTypes.GLOW,
                    target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(),
                    8, 0.25, 0.25, 0.25, 0.03);
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.TRANQ_ARROW.get());
    }
}
