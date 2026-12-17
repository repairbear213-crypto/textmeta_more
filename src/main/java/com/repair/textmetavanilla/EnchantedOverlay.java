package com.repair.textmetavanilla;

import com.repair.textmeta.api.StyleRegistry;
import com.repair.textmeta.api.TextMeta;
import com.repair.textmeta.api.TextMetaApi;
import com.repair.textmeta.api.TextMetaParser;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;

/** Adds a second effect layer to enchanted item names in tooltips. */
final class EnchantedOverlay {
    private static final String OVERLAY_KEY = "tooltip.textmeta_more.enchanted_overlay";

    static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!stack.isEnchanted() && !stack.is(Items.ENCHANTED_BOOK)) {
            return;
        }
        List<Component> lines = event.getToolTip();
        // Renamed items and names edited by other mods are left alone.
        if (lines.isEmpty() || stack.hasCustomHoverName()) {
            return;
        }
        Component line = lines.get(0);
        String name = stack.getHoverName().getString();
        String overlay = StyleRegistry.keyBodies().get(OVERLAY_KEY);
        if (overlay == null || !line.getString().equals(name)) {
            return;
        }
        List<TextMeta> layers = new ArrayList<>(2);
        String own = StyleRegistry.keyBodies().get(stack.getDescriptionId());
        if (own != null) {
            layers.add(TextMetaParser.parseMeta(own, true));
        }
        layers.add(TextMetaParser.parseMeta(overlay, true));
        lines.set(0, Component.empty().withStyle(line.getStyle()).append(TextMetaApi.literal(name, layers)));
    }
}
