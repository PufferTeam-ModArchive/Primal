package net.pufferlab.primal.items;

import net.minecraft.item.ItemStack;
import net.pufferlab.primal.utils.MetalType;

public class ItemChiselMetal extends ItemChiselPrimitive implements IHeatableItem {

    public MetalType metalType;

    public ItemChiselMetal(MetalType metalType) {
        super(metalType.toolMaterial, metalType.name + "_chisel");
        this.metalType = metalType;
    }

    @Override
    public MetalType getMetal(ItemStack stack) {
        return metalType;
    }
}
