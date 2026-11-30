package net.pufferlab.primal.items;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.pufferlab.primal.Primal;
import net.pufferlab.primal.utils.SoundTypePrimal;

public class ItemGuideBook extends ItemMeta {

    public ItemGuideBook() {
        super(new String[] { "guide_book" }, "guide_book");
    }

    @Override
    public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
        Primal.proxy.playSound(player, SoundTypePrimal.soundBookOpen);
        Primal.proxy.openQuestGui(
            player,
            worldIn,
            player.getPlayerCoordinates().posX,
            player.getPlayerCoordinates().posY,
            player.getPlayerCoordinates().posZ);
        return itemStackIn;
    }
}
