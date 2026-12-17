package org.agmas.client.render.hud;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.loader.impl.util.log.Log;
import net.fabricmc.loader.impl.util.log.LogCategory;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
//? if <26.4
import net.minecraft.client.renderer.RenderPipelines;
//? if >=26.4
//import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.core.Holder;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.util.EasingType;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import org.agmas.init.ModAttachments;
import org.agmas.init.ModComponents;
import org.agmas.init.ModEffects;
import org.agmas.init.ModEnchants;
import org.agmas.porting.QMIdentifier;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BartHudElement implements HudElement {

    String bart = "BART";

    int previousBarts = 0;
    public float superBart = 0;
    @Override
    //? >=26.1 {
    /*public void extractRenderState(GuiGraphics guiGraphics
           //? if <26.4
           , DeltaTracker deltaTracker
    ) {
        //? if >=26.4
        //DeltaTracker deltaTracker = guiGraphics.deltaTracker();
    *///? } else {
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
    //?}
        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        int y = (guiGraphics.guiHeight() / 2) - 16;
        int x = (guiGraphics.guiWidth() / 2);


        float tickDelta = (player.tickCount%2) + deltaTracker.getGameTimeDeltaPartialTick(false);
        Random tickRandom = new Random(player.tickCount/2);
        Random nextRandom = new Random((player.tickCount/2)+1);
        int i = 0;
        int spacing = (guiGraphics.guiWidth()/3)-10;
        if (player.hasAttached(ModAttachments.BARTS) && ModEnchants.getEnchant(player, ModEnchants.BART) > 0) {
            int barts= player.getAttached(ModAttachments.BARTS);
            for (char c : bart.toCharArray()) {
                if (i >= barts) break;

                guiGraphics.pose().pushMatrix();

                float xChange = Mth.lerp(tickDelta, tickRandom.nextInt(-4, 4), nextRandom.nextInt(-4, 4));
                float yChange = Mth.lerp(tickDelta, tickRandom.nextInt(-4, 4), nextRandom.nextInt(-4, 4));

                guiGraphics.pose().pushMatrix();
                guiGraphics.pose().translate((24)+ (spacing*i) + xChange, y + yChange);
                guiGraphics.pose().scale(8);
                float angle = Mth.lerp(tickDelta, tickRandom.nextFloat(-8, 8), nextRandom.nextFloat(-8, 8));
                guiGraphics.pose().rotate((float) Math.toRadians(angle));
                guiGraphics.textRenderer().accept(-4, -4, Component.literal(String.valueOf(c)).withColor(i % 2 == 0 ? Color.YELLOW.getRGB() : Color.RED.getRGB()));
                guiGraphics.pose().popMatrix();

                guiGraphics.pose().popMatrix();
                i++;
            }
            previousBarts = barts;
        } else if (!player.hasAttached(ModAttachments.BARTS)) {
            if (previousBarts >= 4) {
                previousBarts = 0;
                superBart = 150;
            }
        }
        if (superBart > 0) {
            float supestBart = superBart - (deltaTracker.getGameTimeDeltaPartialTick(false)*2);
            guiGraphics.fill(-200,-200,guiGraphics.guiWidth()+200,guiGraphics.guiHeight()+200, new Color(1,1,1,
                        Mth.lerp(EasingType.OUT_QUAD.apply(Math.clamp(supestBart/60f, 0, 1)), 0, 1)
                    ).getRGB());

            y = (guiGraphics.guiHeight() / 2) + (int) (Mth.lerp(EasingType.OUT_QUAD.apply(Math.clamp(supestBart/60f, 0, 1)), -400,  0));
            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate(x,y);
            if (superBart > 90) {
                guiGraphics.pose().rotate((float)Math.toRadians(Mth.lerp(EasingType.IN_ELASTIC.apply((supestBart-90)/60f), 0, 90)));
                guiGraphics.pose().scale(Mth.lerp(EasingType.IN_BOUNCE.apply((supestBart-90)/60f), 1, 3));
            }
            guiGraphics.blitSprite(
                    //? if <26.4
                    RenderPipelines.GUI_TEXTURED,
                    //? if >=26.4
                    //GuiPipeline.TEXTURED,
                    QMIdentifier.of("hud/bart").id,
                    -100,
                    -149,
                    200,
                    298
            );
            guiGraphics.pose().popMatrix();

        }

    }
}
