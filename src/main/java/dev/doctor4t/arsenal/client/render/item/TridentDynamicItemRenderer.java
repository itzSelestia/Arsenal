package dev.doctor4t.arsenal.client.render.item;

import dev.doctor4t.arsenal.Arsenal;
import net.minecraft.util.Identifier;
import java.util.List;

public final class TridentDynamicItemRenderer {
    public static final List<Identifier> MODELS_TO_REGISTER = List.of(Arsenal.id("trident_inventory"), Arsenal.id("trident_in_hand"));
}
