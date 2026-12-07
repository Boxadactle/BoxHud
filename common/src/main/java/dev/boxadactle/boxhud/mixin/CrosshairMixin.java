package dev.boxadactle.boxhud.mixin;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.boxadactle.boxhud.BoxWidgets;
import dev.boxadactle.boxhud.WidgetEntry;
import dev.boxadactle.boxhud.widget.vanilla.CrosshairWidget;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Hud.class)
public class CrosshairMixin {
    @Redirect(
            method = "extractCrosshair",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
            )
    )
    public void redirectBlitSprite(GuiGraphicsExtractor instance, RenderPipeline renderPipeline, Identifier location, int x, int y, int width, int height) {
        WidgetEntry<CrosshairWidget> entry = BoxWidgets.getWidgetEntryUnchecked("crosshair");

        assert entry != null;
        entry.widget.renderCrosshair(instance, 0, 0);
    }

    @ModifyVariable(
            method = "extractCrosshair",
            at = @At("STORE"),
            name = "y")
    public int modifyIndicatorY(int y) {
        return 15;
    }

    @ModifyVariable(
            method = "extractCrosshair",
            at = @At("STORE"),
            name = "x")
    public int modifyIndicatorX(int x) {
        return 0;
    }
}
