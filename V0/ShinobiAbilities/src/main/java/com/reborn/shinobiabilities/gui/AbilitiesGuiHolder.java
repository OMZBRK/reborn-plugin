package com.reborn.shinobiabilities.gui;

import org.bukkit.inventory.InventoryHolder;

/**
 * Marker for every inventory holder owned by ShinobiAbilities. The
 * framework's {@code ScreenManager} force-closes any open holder of
 * this type on character switch and KO, so no GUI ever operates on
 * stale character data.
 */
public interface AbilitiesGuiHolder extends InventoryHolder {
}
