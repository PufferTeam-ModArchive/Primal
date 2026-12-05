package net.pufferlab.primal.world.structures;

import java.util.*;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.pufferlab.primal.utils.MetaMap;
import net.pufferlab.primal.utils.NBTType;

public class StructureBlockList {

    private final MetaMap.Short1String1<Block, NBTTagCompound, StructureBlock> blockMap = new MetaMap.Short1String1<>();

    public StructureBlockList() {

    }

    public StructureBlockList(NBTTagCompound tag) {
        readFromNBT(tag);
    }

    public void addStructureBlock(StructureBlock block) {
        blockMap.put(block.block, block.metadata, block.tag, block);
    }

    public void addBlockCoord(Block block, int metadata, NBTTagCompound nbt, int x, int y, int z) {
        StructureBlock structureBlock = blockMap.get(block, metadata, nbt);
        if (structureBlock == null) {
            structureBlock = new StructureBlock(block, metadata, nbt);
            blockMap.put(block, metadata, nbt, structureBlock);
        }

        structureBlock.addCoord(x, y, z);
    }

    public Collection<StructureBlock> values() {
        return blockMap.values();
    }

    public void writeToNBT(NBTTagCompound nbt) {
        NBTTagList tagList = new NBTTagList();
        writeToNBT(tagList);
        nbt.setTag("blocks", tagList);
    }

    public void writeToNBT(NBTTagList tagList) {
        for (StructureBlock block : blockMap.values()) {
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
            blockMap.put(structureBlock.block, structureBlock.metadata, structureBlock.tag, structureBlock);
        }
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        for (StructureBlock block : values()) {
            builder.append(block.toString());
            builder.append("|");
        }
        return builder.toString();
    }
}
