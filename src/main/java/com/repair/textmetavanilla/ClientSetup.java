package com.repair.textmetavanilla;

import com.mojang.logging.LogUtils;
import com.repair.textmeta.api.effect.EffectInfo;
import com.repair.textmeta.api.effect.TextEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

final class ClientSetup {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String TOTEM_KEY = "tooltip.textmeta_vanilla.totem_of_undying";

    static void init(IEventBus modBus) {
        // Must be registered before resource packs are read.
        TextEffects.register(new ResourceLocation(TextMetaVanillaMod.MOD_ID, "glitch"), GlitchEffect::new,
                new EffectInfo("Random characters glitch at random moments",
                        "interval(sec)=1.6 chance=0.2 length(sec)=0.25 speed(changes/s)=20",
                        "textmeta_vanilla:glitch(interval=1.6,chance=0.2)"));
        TextEffects.register(new ResourceLocation(TextMetaVanillaMod.MOD_ID, "random_spin"), RandomSpinEffect::new,
                new EffectInfo("Random characters spin at random moments",
                        "interval(sec)=1.2 chance=0.15 length(sec)=0.6",
                        "textmeta_vanilla:random_spin(interval=1.2,chance=0.15)"));
        TextEffects.register(new ResourceLocation(TextMetaVanillaMod.MOD_ID, "pulse"), PulseEffect::new,
                new EffectInfo("Characters swell and shrink",
                        "speed(Hz)=0.8 amp=0.3 phase=0.4",
                        "textmeta_vanilla:pulse(speed=0.8,amp=0.3)"));
        modBus.addListener(ClientSetup::addCompatPacks);
        MinecraftForge.EVENT_BUS.addListener(ClientSetup::onTooltip);
    }

    private static void onTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().is(Items.TOTEM_OF_UNDYING)) {
            List<Component> lines = event.getToolTip();
            // No color here: the color comes from key_styles.json.
            lines.add(Math.min(1, lines.size()), Component.translatable(TOTEM_KEY));
        }
    }

    /** Loads compat/<modid>/ only when that mod is installed. */
    private static void addCompatPacks(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        Path root = ModList.get().getModFileById(TextMetaVanillaMod.MOD_ID).getFile().findResource("compat");
        if (!Files.isDirectory(root)) {
            return;
        }
        try (Stream<Path> folders = Files.list(root)) {
            folders.forEach(folder -> {
                String modId = folder.getFileName().toString().replace("/", "");
                if (!ModList.get().isLoaded(modId)) {
                    return;
                }
                Pack pack = Pack.readMetaAndCreate(
                        TextMetaVanillaMod.MOD_ID + "/" + modId,
                        Component.literal("TextMeta Vanilla: " + modId),
                        true,
                        id -> new PathPackResources(id, folder, true),
                        PackType.CLIENT_RESOURCES,
                        Pack.Position.BOTTOM,
                        PackSource.BUILT_IN);
                if (pack != null) {
                    event.addRepositorySource(consumer -> consumer.accept(pack));
                }
            });
        } catch (IOException e) {
            LOGGER.warn("[textmeta_vanilla] failed to read compat folder", e);
        }
    }
}
