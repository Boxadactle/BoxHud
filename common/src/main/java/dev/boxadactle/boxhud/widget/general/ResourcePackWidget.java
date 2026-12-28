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
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackMetadataResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.util.Util;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.function.Consumer;

public class ResourcePackWidget implements Widgets.General {

    static HashMap<String, Identifier> packIcons = new HashMap<>();

    public int textPadding = 4;

    private static final Identifier DEFAULT_ICON = Identifier.withDefaultNamespace("textures/misc/unknown_pack.png");

    @Override
    public String getNameKey() {
        return "resourcepack";
    }

    private Identifier getPackIcon(Pack pack) {
        if (packIcons.containsKey(pack.getId())) {
            return packIcons.get(pack.getId());
        }

        try {
            var textureManager = ClientUtils.getClient().getTextureManager();
            Identifier var10;
            try (PackMetadataResources packResources = pack.openMetadata()) {
                IoSupplier<InputStream> resource = packResources.getRootResource("pack.png");
                if (resource == null) {
                    return DEFAULT_ICON;
                }

                String id = pack.getId();
                String var10000 = Util.sanitizeName(id, Identifier::validPathChar);
                Identifier location = Identifier.withDefaultNamespace("pack/" + var10000 + "/" + Hashing.sha256().hashUnencodedChars(id) + "/icon");

                try (
                        InputStream stream = resource.get();
                        NativeImage iconImage = NativeImage.read(stream);
                ) {
                    Objects.requireNonNull(location);
                    TextureResources texture = TextureResources.from2dImage(location::toString, iconImage);
                    textureManager.registerProvider(location, new ExternalTextureProvider(texture));
                    var10 = location;
                }
            }

            return var10;
        } catch (Exception e) {
            Boxhud.LOGGER.warn("Failed to load icon from pack {}", pack.getId(), e);
            return DEFAULT_ICON;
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
                    guiGraphics.blit(GuiPipeline.TEXTURED, getPackIcon(pack), i, i1, 0.0F, 0.0F, 16, 16, 16, 16);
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
