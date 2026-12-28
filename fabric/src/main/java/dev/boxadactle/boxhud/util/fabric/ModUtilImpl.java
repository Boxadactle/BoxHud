package dev.boxadactle.boxhud.util.fabric;

import dev.boxadactle.boxhud.fabric.mixin.GuiInvoker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.packs.repository.Pack;

public class ModUtilImpl {

    public static boolean shouldExcludePack(Pack pack) {
        if (pack.getId().equalsIgnoreCase("fabric")) {
            return true;
        }

        ComponentContents titleContents = pack.getTitle().getContents();
        return titleContents instanceof TranslatableContents translatableContents
                && translatableContents.getKey().contains("fabricMod");
    }

    public static void renderHotbar(Gui gui, GuiGraphicsExtractor graphics) {
        ((GuiInvoker) gui.hud).invokeRenderHotbar(graphics);
    }
}
