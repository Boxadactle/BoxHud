package dev.boxadactle.boxhud.util.neoforge;

import dev.boxadactle.boxhud.neoforge.mixin.GuiInvoker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;

public class ModUtilImpl {

    public static boolean shouldExcludePack(Pack pack) {
        return pack.getPackSource().equals(PackSource.BUILT_IN) ||
                pack.getId().startsWith("mod/") ||
                pack.getId().equalsIgnoreCase("mod_resources");
    }

    public static void renderHotbar(Gui gui, GuiGraphicsExtractor graphics) {
        ((GuiInvoker) gui.hud).invokeRenderHotbar(graphics);
    }

}
