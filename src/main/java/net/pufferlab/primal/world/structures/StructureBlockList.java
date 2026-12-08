package net.pufferlab.primal.world.structures;

import java.util.*;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.pufferlab.primal.utils.MetaMap;
import net.pufferlab.primal.utils.NBTType;

public class StructureBlockList {

    private final MetaMap.Short1String1<Block, NBTTagCompound, StructureBlock> blockMap = new MetaMap.Short1String1<>();
    private boolean markDirty = true;
    private StructureBlock[] blockArray;

    public StructureBlockList() {

    }

    public StructureBlockList(NBTTagCompound tag) {
        readFromNBT(tag);
    }

    public void addStructureBlock(StructureBlock block) {
        blockMap.put(block.block, block.metadata, block.tag, block);
        markDirty();
    }

    public void addBlockCoord(Block block, int metadata, NBTTagCompound nbt, int x, int y, int z) {
        StructureBlock structureBlock = blockMap.get(block, metadata, nbt);
        if (structureBlock == null) {
            structureBlock = new StructureBlock(block, metadata, nbt);
            addStructureBlock(structureBlock);
        }

        structureBlock.addCoord(x, y, z);
    }

    public StructureBlock[] values() {
        if (markDirty) {
            blockArray = blockMap.values()
                .toArray(new StructureBlock[0]);
        }
        return blockArray;
    }

    public void writeToNBT(NBTTagCompound nbt) {
        NBTTagList tagList = new NBTTagList();
        writeToNBT(tagList);
        nbt.setTag("blocks", tagList);
    }

    public void writeToNBT(NBTTagList tagList) {
        for (StructureBlock block : values()) {
            NBTTagCompound tag = new NBTTagCompound();
            block.writeToNBT(tag);
            tagList.appendTag(tag);
        }
    }

    public void readFromNBT(NBTTagCompound nbt) {
        NBTTagList blocks = nbt.getTagList("blocks", NBTType.TagCompound);

        readFromNBT(blocks);
    }

    public void readFromNBT(NBTTagList blocks) {
        for (int j = 0; j < blocks.tagCount(); j++) {
            NBTTagCompound blockInfo = blocks.getCompoundTagAt(j);
            StructureBlock structureBlock = new StructureBlock(blockInfo);
            addStructureBlock(structureBlock);
        }
    }

    public void markDirty() {
        this.markDirty = true;
    }
}
