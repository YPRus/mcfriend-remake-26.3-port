package net.fabricmc.fabric.api.itemgroup.v1;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/** Wrapper around the NeoForge creative-tab event. */
public final class FabricItemGroupEntries {
    private final BuildCreativeModeTabContentsEvent event;

    public FabricItemGroupEntries(BuildCreativeModeTabContentsEvent event) { this.event = event; }

    /** Name produced by the Yarn -> Mojmap remapper for FabricItemGroupEntries.add(). */
    public void method_45421(ItemLike item) {
        event.accept(item.asItem().getDefaultInstance(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
    }

    public void add(ItemLike item) { method_45421(item); }
}
