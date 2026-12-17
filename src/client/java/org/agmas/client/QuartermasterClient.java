package org.agmas.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//? if <26.1 {
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
//? } else {
/*import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
 *///? }
//? if >=26.1 {
/*import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
*///? } else {
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//? }
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
//? if >=26.4
//import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
//? if <26.3
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
//? if >=26.3
//import net.minecraft.world.item.component.SwingAnimation;
import org.agmas.client.render.hud.*;
import org.agmas.init.ModEffects;
import org.agmas.network.ServerboundUseShieldBashPacket;
import org.agmas.porting.QMIdentifier;
import org.agmas.Quartermaster;
import org.agmas.client.render.animations.HandsModel;
import org.agmas.client.render.entity.GreataxeProjectileEntityRenderer;
import org.agmas.client.render.entity.GunpowderEntityRenderer;
import org.agmas.client.render.particle.ColorAttackSweepParticle;
import org.agmas.client.render.particle.ColorCritParticle;
import org.agmas.client.render.particle.WarhammerLandingParticle;
import org.agmas.init.ModEntities;
import org.agmas.init.ModParticles;
import org.agmas.network.ServerboundInspectPacket;
//? if <26.3 {
import org.lwjgl.glfw.GLFW;
//? }


public class QuartermasterClient implements ClientModInitializer {

	public static RenderStateDataKey<Float> warhammerCastTimeTicks = RenderStateDataKey.create(()->"warhammerCastTimeTicks");
	public static RenderStateDataKey<Float> disarmedTimeTicks = RenderStateDataKey.create(()->"disarmedTimeTicks");
	public static RenderStateDataKey<Float> inspectTicks = RenderStateDataKey.create(()->"inspectTicks");

	public static KeyMapping inspectAnimation;
	public static LayerDefinition firstPersonHands;
	public static ModelPart handsRoot;
	BartHudElement bartHudElement;

	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.

		EntityRenderers.register(
				//? if >=26.4
				//BuiltInClientRegistries.ENTITY_RENDERER,
				ModEntities.GUNPOWDER, GunpowderEntityRenderer::new);

		EntityRenderers.register(
				//? if >=26.4
				//BuiltInClientRegistries.ENTITY_RENDERER,
				ModEntities.GREATAXE_PROJECTILE, GreataxeProjectileEntityRenderer::new);

		firstPersonHands = HandsModel.createBodyLayer();
		handsRoot =QuartermasterClient.firstPersonHands.bakeRoot();

		//? if <26.1 {
		ParticleFactoryRegistry.getInstance().register(ModParticles.COLOR_CRIT, ColorCritParticle.InstantProvider::new);
		ParticleFactoryRegistry.getInstance().register(ModParticles.COLOR_SWEEP, ColorAttackSweepParticle.InstantProvider::new);
		ParticleFactoryRegistry.getInstance().register(ModParticles.LANDING, WarhammerLandingParticle.InstantProvider::new);
		//? } else {
		/*ParticleProviderRegistry.getInstance().register(ModParticles.COLOR_CRIT, ColorCritParticle.InstantProvider::new);
		ParticleProviderRegistry.getInstance().register(ModParticles.COLOR_SWEEP, ColorAttackSweepParticle.InstantProvider::new);
		ParticleProviderRegistry.getInstance().register(ModParticles.LANDING, WarhammerLandingParticle.InstantProvider::new);
		*///? }


		//? if >=1.21.9 {
		KeyMapping.Category CATEGORY = KeyMapping.Category.register(
				QMIdentifier.of("quartermaster").id
		);
		//? } else {
		/*String CATEGORY = KeyMapping.CATEGORY_MOVEMENT;
		 *///? }
		inspectAnimation = registerKeyMapping(
				new KeyMapping(
						"key.quartermaster.inspect",
						//? if <26.3 {
						InputConstants.Type.KEYSYM,
						GLFW.GLFW_KEY_I,
						//? } else {
						/*InputConstants.Type.KEYBOARD,
						InputConstants.KEY_I,
						*///? }
						CATEGORY
				));

		HudElementRegistry.attachElementAfter(
				VanillaHudElements.CROSSHAIR,
				QMIdentifier.of("parry_hud").id,
				new ParryHudElement()
		);
		HudElementRegistry.attachElementAfter(
				VanillaHudElements.CROSSHAIR,
				QMIdentifier.of("disarmed_hud").id,
				new DisarmedHudElement()
		);

		DeadlockLikeStatusHudElement effectHud = new DeadlockLikeStatusHudElement();
		effectHud.addEffect(ModEffects.STUNNED);
		effectHud.addEffect(ModEffects.PUSHED);
		effectHud.addEffect(ModEffects.DISARMED);
		HudElementRegistry.attachElementAfter(
				VanillaHudElements.CROSSHAIR,
				QMIdentifier.of("stunned_hud").id,
				effectHud
		);
		HudElementRegistry.attachElementAfter(
				VanillaHudElements.CROSSHAIR,
				QMIdentifier.of("wound_indicator_hud").id,
				new WoundHudElement()
		);
		HudElementRegistry.attachElementAfter(
				VanillaHudElements.CROSSHAIR,
				QMIdentifier.of("sickle_range").id,
				new SickleRangeHudElement()
		);
		bartHudElement = new BartHudElement();
		HudElementRegistry.attachElementAfter(
				VanillaHudElements.HOTBAR,
				QMIdentifier.of("bart").id,
				bartHudElement
		);

		ClientTickEvents.START_CLIENT_TICK.register((m)->{
			Quartermaster.timeSinceShooting--;
			if (Quartermaster.timeSinceShooting < 0) Quartermaster.timeSinceShooting = 0;
			if (m.player != null) {
				if (m.player.getItemBlockingWith() != null) {
					if (m.player.getItemBlockingWith().is(Items.SHIELD)) {
						while (m.options.keyAttack.consumeClick()) {
							m.player.swing(InteractionHand.MAIN_HAND,
									//? if >=26.3
									//SwingAnimation.DEFAULT,
									false
							);
							//? if <26.3 {
							m.getConnection().send(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
							//? } else {
							/*ClientPlayNetworking.send(new ServerboundUseShieldBashPacket(true));
							*///? }

						}
					}
				}
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register((m)->{
			bartHudElement.superBart -= 2;
			if (m.player != null) {
				while (inspectAnimation.consumeClick()) {
					ClientPlayNetworking.send(new ServerboundInspectPacket(true));
				}
			}
		});

		ClientTickEvents.END_WORLD_TICK.register((cpl)->{
			Quartermaster.registryAccess = cpl.registryAccess();
		});
	}

	public static KeyMapping registerKeyMapping(KeyMapping keyMapping) {
		//? if >=26.1 {
		/*return KeyMappingHelper.registerKeyMapping(keyMapping);
		*///? } else {
		return KeyBindingHelper.registerKeyBinding(keyMapping);
		 //? }
	}
}