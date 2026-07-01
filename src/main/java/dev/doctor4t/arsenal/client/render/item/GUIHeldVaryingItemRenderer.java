package dev.doctor4t.arsenal.client.render.item;

import net.minecraft.item.ItemDisplayContext;
import net.minecraft.util.Identifier;
import java.util.Set;

public final class GUIHeldVaryingItemRenderer {
    public static final Set<ItemDisplayContext> INVENTORY_CONTEXTS = Set.of(ItemDisplayContext.GUI, ItemDisplayContext.GROUND);
    private final Identifier weaponId;
    public GUIHeldVaryingItemRenderer(Identifier weaponId) { this.weaponId = weaponId; }
    public Identifier weaponId() { return this.weaponId; }
}
