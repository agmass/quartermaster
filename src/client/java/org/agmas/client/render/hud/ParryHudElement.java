package org.agmas.client.render.hud;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
//? >=26.1 {
/*import net.minecraft.client.gui.GuiGraphics;
*///? } else {
import net.minecraft.client.gui.GuiGraphics;
//? }
//? if <26.4
import net.minecraft.client.renderer.RenderPipelines;
//? if >=26.4
//import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.world.entity.player.Player;
import org.agmas.item.RapierItem;
import org.agmas.porting.QMIdentifier;
import org.agmas.init.ModItems;

/**
 * @author Chemthunder
 * Ported to Mojmaps
 */
public class ParryHudElement implements HudElement {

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

        if (player.getUseItem().getItem() instanceof RapierItem) {
            guiGraphics.blitSprite(
                    //? if <26.4
                    RenderPipelines.GUI_TEXTURED,
                    //? if >=26.4
                    //GuiPipeline.TEXTURED,
                    QMIdentifier.of("hud/rapier_parry_indicator").id,
                    guiGraphics.guiWidth() / 2 - 9,
                    guiGraphics.guiHeight() / 2 - 20,
                    16,
                    16
            );
        }
    }
}
