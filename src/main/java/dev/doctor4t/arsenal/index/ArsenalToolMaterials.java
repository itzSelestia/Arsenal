package dev.doctor4t.arsenal.index;

import net.minecraft.item.ToolMaterial;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.ItemTags;

public final class ArsenalToolMaterials {
    public static final ToolMaterial SCYTHE = create();
    public static final ToolMaterial ANCHORBLADE = create();

    private ArsenalToolMaterials() {
    }

    private static ToolMaterial create() {
        return new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2031, 9.0F, 4.0F, 28, ItemTags.IRON_TOOL_MATERIALS);
    }
}
