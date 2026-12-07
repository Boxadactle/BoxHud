package dev.boxadactle.boxhud.widget.general;

import com.google.common.hash.Hashing;
import com.mojang.blaze3d.platform.NativeImage;
import dev.boxadactle.boxhud.Boxhud;
import dev.boxadactle.boxhud.WidgetEntry;
import dev.boxadactle.boxhud.util.ModUtil;
import dev.boxadactle.boxhud.widget.Widgets;
import dev.boxadactle.boxlib.gui.config.BOptionEntry;
import dev.boxadactle.boxlib.gui.config.widget.slider.BIntegerSlider;
import dev.boxadactle.boxlib.layouts.LayoutComponent;
import dev.boxadactle.boxlib.layouts.RenderingLayout;
import dev.boxadactle.boxlib.layouts.component.LayoutContainerComponent;
import dev.boxadactle.boxlib.layouts.component.TextComponent;
import dev.boxadactle.boxlib.layouts.layout.ColumnLayout;
import dev.boxadactle.boxlib.layouts.layout.PaddingLayout;
import dev.boxadactle.boxlib.layouts.layout.RowLayout;
import dev.boxadactle.boxlib.util.ClientUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackMetadataResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.util.Util;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class ResourcePackWidget implements Widgets.General {

    static HashMap<String, Identifier> packIcons = new HashMap<>();

    public int textPadding = 4;

    @Override
    public String getNameKey() {
        return "resourcepack";
    }

    private Identifier getPackIcon(Pack resourcepack) {
        if (packIcons.containsKey(resourcepack.getId())) {
            return packIcons.get(resourcepack.getId());
        }

        try {
            Identifier var9;
            try (PackMetadataResources packResources = resourcepack.openMetadata()) {
                IoSupplier<InputStream> resource = packResources.getRootResource("pack.png");
                if (resource == null) {
                    return Identifier.withDefaultNamespace("textures/misc/unknown_pack.png");
                }

                String id = resourcepack.getId();
                String var10000 = Util.sanitizeName(id, Identifier::validPathChar);
                Identifier location = Identifier.withDefaultNamespace("pack/" + var10000 + "/" + Hashing.sha1().hashUnencodedChars(id) + "/icon");

                try (InputStream stream = resource.get()) {
                    NativeImage iconImage = NativeImage.read(stream);
                    Objects.requireNonNull(location);
                    ClientUtils.getClient().getTextureManager().register(location, new DynamicTexture(location::toString, iconImage));
                    var9 = location;
                }
            }

            return var9;
        } catch (Exception e) {
            Boxhud.LOGGER.warn("Failed to load icon from pack {}", resourcepack.getId(), e);
            return Identifier.withDefaultNamespace("textures/misc/unknown_pack.png");
        }
    }

    @Override
    public RenderingLayout createWidget(int x, int y) {
        ColumnLayout columnLayout = new ColumnLayout(0, 0, textPadding);

        columnLayout.addComponent(new TextComponent(definition("text")));

        PackRepository repo = ClientUtils.getClient().getResourcePackRepository();
        var selected = new ArrayList<>(repo.getSelectedPacks());
        selected.removeIf(ModUtil::shouldExcludePack);

        for (var pack : selected) {
            if (selected.size() > 1 && pack.getId().equalsIgnoreCase("vanilla")) continue;

            RowLayout rowLayout = new RowLayout(0, 0, textPadding);

            rowLayout.addComponent(new LayoutComponent<>(null) {
                @Override
                public int getWidth() {
                    return 16;
                }

                @Override
                public int getHeight() {
                    return 16;
                }

                @Override
                public void render(GuiGraphicsExtractor guiGraphics, int i, int i1) {
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, getPackIcon(pack), i, i1, 0.0F, 0.0F, 16, 16, 16, 16);
                }
            });

            rowLayout.addComponent(new TextComponent(pack.getTitle()));

            columnLayout.addComponent(new LayoutContainerComponent(rowLayout));
        }

        return new PaddingLayout(x, y, padding(), columnLayout);
    }

    @Override
    public ConfigFactory<?> getConfigFactory() {
        return new ConfigFactory<ResourcePackWidget>() {
            @Override
            protected void addCustomConfigEntries(WidgetEntry<ResourcePackWidget> entry, Consumer<BOptionEntry<?>> consumer) {
                consumer.accept(new BIntegerSlider(
                        "boxhud.gui.widget.textPadding",
                        1, 10,
                        entry.widget.textPadding,
                        v -> entry.widget.textPadding = v
                ));
            }
        };
    }

    @Override
    public int getDefaultX() {
        return 300;
    }

    @Override
    public int getDefaultY() {
        return 100;
    }

    @Override
    public boolean defaultEnabled() {
        return false;
    }
}
