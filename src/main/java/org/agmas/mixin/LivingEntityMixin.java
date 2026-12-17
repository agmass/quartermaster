package org.agmas.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.agmas.Quartermaster;
import org.agmas.init.*;
import org.agmas.init.tag.ModTags;
import org.agmas.item.RapierItem;
import org.agmas.item.SicklesItem;
import org.agmas.porting.QMSpellParticleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.*;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
	@Shadow
	public abstract ItemStack getUseItem();

	@Shadow
	public abstract ItemStack getMainHandItem();

	@Shadow
	public abstract boolean hasEffect(Holder<MobEffect> effect);

	@Shadow
	public abstract AttributeInstance getAttribute(Holder<Attribute> attribute);

	@Shadow
	public abstract boolean addEffect(MobEffectInstance newEffect);

	@Shadow
	protected int attackStrengthTicker;

	public LivingEntityMixin(EntityType<?> entityType, Level level) {
		super(entityType, level);
	}

	@Inject(at = @At("HEAD"), method = "tick")
	private void init(CallbackInfo info) {
		if (hasAttached(ModAttachments.INSPECT_ANIMATION_TICKS)) {
			int ticks = getAttached(ModAttachments.INSPECT_ANIMATION_TICKS)-1;
			setAttached(ModAttachments.INSPECT_ANIMATION_TICKS,ticks);
			if (ticks <= 0) {
				setAttached(ModAttachments.INSPECT_ANIMATION_TICKS,80);
				if (getMainHandItem().is(ModItems.FLINTLOCK)) {
					setAttached(ModAttachments.INSPECT_ANIMATION_TICKS,90);
				}
			}
		}

		if (!level().isClientSide()) {
			if (hasAttached(ModAttachments.DISARMED_ANIMATION_TICKS) && !hasEffect(ModEffects.DISARMED)) {
				int ticks = getAttached(ModAttachments.DISARMED_ANIMATION_TICKS)-1;
				setAttached(ModAttachments.DISARMED_ANIMATION_TICKS,ticks);
				if (ticks <= 0) {
					removeAttached(ModAttachments.DISARMED_ANIMATION_TICKS);
				}
			}

			if (hasAttached(ModAttachments.WARHAMMER_CAST_TIME)) {
				if (getAttached(ModAttachments.WARHAMMER_CAST_TIME) <= 20) {
					resetFallDistance();
				}
				if (getAttached(ModAttachments.WARHAMMER_CAST_TIME) >= 20) {
					if (!getMainHandItem().is(ModTags.WARHAMMERS)) {
						removeAttached(ModAttachments.WARHAMMER_CAST_TIME);
					}
				}
				if (((LivingEntity)(Object)this) instanceof Player) {
					if (attackStrengthTicker <= 1) {
						removeAttached(ModAttachments.WARHAMMER_CAST_TIME);
					}
				}
			}

			if (hasAttached(ModAttachments.WARHAMMER_CAST_TIME)) {
				if (onGround() || getAttached(ModAttachments.WARHAMMER_CAST_TIME) != 20) {
					int ticks = getAttached(ModAttachments.WARHAMMER_CAST_TIME) - 1;
					setAttached(ModAttachments.WARHAMMER_CAST_TIME, ticks);

					if (getAttached(ModAttachments.WARHAMMER_CAST_TIME) == 19) {
						ServerLevel level = (ServerLevel) level();
						//? if <26.4
						level().playSound(null, getX(),getY(),getZ(), SoundEvents.ANVIL_FALL,getSoundSource());
						//? if >=26.4
						//level().playSound(null, getX(),getY(),getZ(), SoundEvents.ANVIL_LAND,getSoundSource());
						level().playSound(null, getX(),getY(),getZ(),ModSounds.STRONG_SHIELD_BREAK,getSoundSource());
						int color = Color.WHITE.getRGB();
						float power = 0.3f;
						if (getMainHandItem().has(ModComponents.COMBAT_EFFECT_COLOR)) {
							color = getMainHandItem().get(ModComponents.COMBAT_EFFECT_COLOR).intValue();
						}
						if (getMainHandItem().has(ModComponents.WARHAMMER_RANGE)) {
							power = getMainHandItem().get(ModComponents.WARHAMMER_RANGE).floatValue();
						}
						addEffect(new MobEffectInstance(
								//? if >=1.21.11
								MobEffects.SLOWNESS,
								//? if <1.21.11
								//MobEffects.MOVEMENT_SLOWDOWN,
								20,0));
						level.sendParticles(QMSpellParticleOption.create(ModParticles.LANDING, color,power),getX(),getY()+0.02f,getZ(),0,0,0,0,0);
						boolean siesmic = ModEnchants.getItemEnchant(getMainHandItem(), level, ModEnchants.SIESMIC) > 0;
						boolean pull = ModEnchants.getItemEnchant(getMainHandItem(), level, ModEnchants.PULL) > 0;
						boolean homerun = ModEnchants.getItemEnchant(getMainHandItem(), level, ModEnchants.HOMERUN) > 0;
						boolean heatwave = ModEnchants.getItemEnchant(getMainHandItem(), level, Enchantments.FIRE_ASPECT) > 0;
						boolean glacial = ModEnchants.getItemEnchant(getMainHandItem(), level, ModEnchants.FROST_ASPECT) > 0;
						boolean earthquake = ModEnchants.getItemEnchant(getMainHandItem(), level, ModEnchants.EARTH_ASPECT) > 0;

						if (glacial) {
							level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState()),getX(),getY()+0.1f,getZ(),30,2,0.05,2,1);
						}

						if (earthquake) {
							level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState()),getX(),getY()+0.1f,getZ(),30,2,0.05,2,1);
						}

						if (heatwave) {
							level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.LAVA.defaultBlockState()),getX(),getY()+0.1f,getZ(),30,2,0.05,2,1);
						}

						for (Entity entity : level.getEntities(((LivingEntity) (Object) this), getBoundingBox().inflate(power * 1.5f))) {
							if (entity instanceof LivingEntity livingEntity) {
								DamageSource source = level.damageSources().source(ModDamageTypes.SHOCKWAVE, this);

								//? if >=1.21.11
								livingEntity.hurtServer(level,source, siesmic ? (float) getAttribute(Attributes.ATTACK_DAMAGE).getValue()*2f : 4f);
								//? if <1.21.11
								//livingEntity.hurt(source, siesmic ? (float) getAttribute(Attributes.ATTACK_DAMAGE).getValue()*2f : 4f);
								if (!siesmic && livingEntity.isBlocking()) {
									//? if >=1.21.11
									livingEntity.getItemBlockingWith().get(DataComponents.BLOCKS_ATTACKS).disable(level,livingEntity,power,livingEntity.getItemBlockingWith());
									//? if <1.21.11
									//livingEntity.hurtCurrentlyUsedShield(power);
								}
								if (heatwave) {
									livingEntity.setRemainingFireTicks(120);
								}
								if (glacial) {
									livingEntity.setTicksFrozen(480);
								}
								if (earthquake) {
									livingEntity.addEffect(new MobEffectInstance(ModEffects.STUNNED, Quartermaster.STUNNED_TICKS));
								}
								if (pull) {
									livingEntity.setDeltaMovement(livingEntity.getPosition(0f).subtract(getPosition(0f)).normalize().multiply(-2,-2,-2));
									//? if >=1.21.11 {
									livingEntity.needsSync = true;
									//? } else {
									/*livingEntity.hasImpulse = true;
									 *///? }
								}

								if (homerun) {
									livingEntity.setDeltaMovement(new Vec3(0,0.5f,0));
									//? if >=1.21.11 {
									livingEntity.needsSync = true;
									//? } else {
									/*livingEntity.hasImpulse = true;
									 *///? }
								}
							}
						}
					}

					if (ticks <= 0) {
						removeAttached(ModAttachments.WARHAMMER_CAST_TIME);
					}
				}
			}
		}
	}

	//? if <26.2
	@Inject(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V"))
	//? if >=26.2
	//@Inject(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;dealDefaultKnockback(Lnet/minecraft/world/damagesource/DamageSource;FZ)V"))
	public void simulateSickleAlwayUpKB(ServerLevel serverLevel, DamageSource damageSource, float f, CallbackInfoReturnable<Boolean> cir) {
		if (damageSource.getWeaponItem() != null) {
			if (damageSource.getWeaponItem().getItem() instanceof SicklesItem) {
				if (damageSource.getDirectEntity() instanceof LivingEntity le) {
					setDeltaMovement(getDeltaMovement().x, Mth.lerp(SicklesItem.calculateFalloff(le, (LivingEntity) (Object) this), getDeltaMovement().y, Math.min(0.4, getDeltaMovement().y / 2.0 + 4.0)), getDeltaMovement().z);
				}
			}
		}
	}
	@Inject(method = "hurtArmor", at = @At("HEAD"), cancellable = true)
	public void noBambooWeaponArmorHurt(DamageSource damageSource, float f, CallbackInfo ci) {
		if (damageSource.getWeaponItem() != null) {
			if (damageSource.getWeaponItem().is(ModTags.NON_DAMAGING)) {
				ci.cancel();
			}
		}
	}
	/**
	 * @author Chemthunder
	 */
	//? if >=1.21.11 {
	@WrapMethod(method = "hurtServer")
	private boolean parry(ServerLevel level, DamageSource source, float amount, Operation<Boolean> original) {
	//? } else if <1.21.11 {
	/*@WrapMethod(method = "hurt")
	private boolean parry(DamageSource source, float amount, Operation<Boolean> original) {
	*///? }

		if (source.getEntity() instanceof LivingEntity target) {
			if (getUseItem().getItem() instanceof RapierItem r) {
				return original.call(
						//? if >=1.21.11
						level,
						source,
						r.parry(((LivingEntity) (Object)this), target, source, amount));
			}
		}
		return original.call(
				//? if >=1.21.11
				level,
				source, amount);
	}
}