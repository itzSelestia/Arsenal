package dev.doctor4t.arsenal.client.render.item;

import dev.doctor4t.arsenal.Arsenal;
import dev.doctor4t.arsenal.item.AnchorbladeItem;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.List;

public final class AnchorbladeDynamicItemRenderer {
    public static final List<Identifier> MODELS_TO_REGISTER = new ArrayList<>();
    static {
        register("");
        for (AnchorbladeItem.Skin skin : AnchorbladeItem.Skin.values()) if (skin != AnchorbladeItem.Skin.DEFAULT) register(skin.getName());
    }
    private static void register(String skin) {
        String name = "anchorblade" + (skin.isEmpty() ? "" : "_" + skin);
        MODELS_TO_REGISTER.add(Arsenal.id(name + "_inventory"));
        MODELS_TO_REGISTER.add(Arsenal.id(name + "_in_hand"));
    }
}
