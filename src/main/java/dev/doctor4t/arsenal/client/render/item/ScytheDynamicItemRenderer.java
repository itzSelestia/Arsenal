package dev.doctor4t.arsenal.client.render.item;

import dev.doctor4t.arsenal.Arsenal;
import dev.doctor4t.arsenal.item.ScytheItem;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.List;

public final class ScytheDynamicItemRenderer {
    public static final List<Identifier> MODELS_TO_REGISTER = new ArrayList<>();
    static {
        register("");
        for (ScytheItem.Skin skin : ScytheItem.Skin.values()) if (skin != ScytheItem.Skin.DEFAULT) register(skin.getName());
    }
    private static void register(String skin) {
        String name = "scythe" + (skin.isEmpty() ? "" : "_" + skin);
        MODELS_TO_REGISTER.add(Arsenal.id(name + "_inventory"));
        MODELS_TO_REGISTER.add(Arsenal.id(name + "_in_hand"));
    }
}
