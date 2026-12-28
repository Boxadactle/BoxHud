package dev.boxadactle.boxhud.neoforge.mixin;

import dev.boxadactle.boxhud.BoxWidgets;
import dev.boxadactle.boxhud.Boxhud;
import dev.boxadactle.boxlib.util.ClientUtils;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.gui.HudLayerManager;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(Hud.class)
public abstract class GuiMixin {

    @Shadow @Final private HudLayerManager layerManager;
    @Shadow @Final private Minecraft minecraft;
    @Shadow protected abstract void extractCameraOverlays(GuiGraphicsExtractor graphics);
    @Shadow protected abstract void extractContextualInfoBarBackground(GuiGraphicsExtractor graphics);
    @Shadow protected abstract void extractSleepOverlay(GuiGraphicsExtractor graphics);
    @Shadow protected abstract void extractDemoOverlay(GuiGraphicsExtractor graphics);
    @Shadow protected abstract void extractTitle(GuiGraphicsExtractor graphics);
    @Shadow protected abstract void extractChat(GuiGraphicsExtractor graphics);
    @Final @Shadow private PlayerTabOverlay tabList;
    @Shadow protected abstract void extractSubtitleOverlay(GuiGraphicsExtractor graphics, boolean deferRendering);
    @Unique private void boxHud$emptyRenderer(GuiGraphicsExtractor guiGraphics) {

    }

    @Inject(
            method = "registerVanillaLayers",
            at = @At("HEAD"),
            cancellable = true
    )
    private void unRegisterVanillaLayers(CallbackInfo ci) {
        BooleanSupplier guiVisible = () -> !this.minecraft.gui.hud.isHidden();
        this.layerManager.add(VanillaHudLayers.CAMERA_OVERLAYS, this::extractCameraOverlays, guiVisible);
        this.layerManager.add(VanillaHudLayers.CROSSHAIR, this::boxHud$emptyRenderer, guiVisible);
        this.layerManager.add(VanillaHudLayers.AFTER_CAMERA_DECORATIONS, GuiGraphicsExtractor::nextStratum, guiVisible);
        this.layerManager.add(VanillaHudLayers.HOTBAR, this::boxHud$emptyRenderer, guiVisible);
        this.layerManager.add(VanillaHudLayers.PLAYER_HEALTH, this::boxHud$emptyRenderer, guiVisible);
        this.layerManager.add(VanillaHudLayers.ARMOR_LEVEL, this::boxHud$emptyRenderer, guiVisible);
        this.layerManager.add(VanillaHudLayers.FOOD_LEVEL, this::boxHud$emptyRenderer, guiVisible);
        this.layerManager.add(VanillaHudLayers.VEHICLE_HEALTH, this::boxHud$emptyRenderer, guiVisible);
        this.layerManager.add(VanillaHudLayers.AIR_LEVEL, this::boxHud$emptyRenderer, guiVisible);
        this.layerManager.add(VanillaHudLayers.CONTEXTUAL_INFO_BAR_BACKGROUND, this::extractContextualInfoBarBackground, guiVisible);
        this.layerManager.add(VanillaHudLayers.EXPERIENCE_LEVEL, this::boxHud$emptyRenderer, guiVisible);
        this.layerManager.add(VanillaHudLayers.CONTEXTUAL_INFO_BAR, this::boxHud$emptyRenderer, guiVisible);
        this.layerManager.add(VanillaHudLayers.SELECTED_ITEM_NAME, this::boxHud$emptyRenderer, guiVisible);
        this.layerManager.add(VanillaHudLayers.SPECTATOR_TOOLTIP, this::boxHud$emptyRenderer, guiVisible);
        this.layerManager.add(VanillaHudLayers.EFFECTS, this::boxHud$emptyRenderer, guiVisible);
        this.layerManager.add(VanillaHudLayers.BOSS_OVERLAY, this::boxHud$emptyRenderer, guiVisible);
        this.layerManager.add(VanillaHudLayers.SLEEP_OVERLAY, this::extractSleepOverlay);
        this.layerManager.add(VanillaHudLayers.DEMO_OVERLAY, this::extractDemoOverlay, guiVisible);
        this.layerManager.add(VanillaHudLayers.SCOREBOARD_SIDEBAR, this::boxHud$emptyRenderer, guiVisible);
        this.layerManager.add(VanillaHudLayers.OVERLAY_MESSAGE, this::boxHud$emptyRenderer, guiVisible);
        this.layerManager.add(VanillaHudLayers.TITLE, this::extractTitle, guiVisible);
        this.layerManager.add(VanillaHudLayers.CHAT, this::extractChat, guiVisible);
        this.layerManager.add(VanillaHudLayers.TAB_LIST, this.tabList::extractRenderState, guiVisible);
        this.layerManager.add(VanillaHudLayers.SUBTITLE_OVERLAY, (graphics) -> {
            if (!this.minecraft.gui.hud.isHidden()) {
                this.extractSubtitleOverlay(graphics, ClientUtils.getCurrentScreen() == null || ClientUtils.getCurrentScreen().isInGameUi());
            } else if (ClientUtils.getCurrentScreen() != null && ClientUtils.getCurrentScreen().isInGameUi()) {
                this.extractSubtitleOverlay(graphics, true);
            }

        });
        this.layerManager.add(Identifier.fromNamespaceAndPath(Boxhud.MOD_ID, "widgets"), (graphics) -> {
            graphics.nextStratum();
            BoxWidgets.renderAll(graphics);
        });

        ci.cancel();
    }

}
