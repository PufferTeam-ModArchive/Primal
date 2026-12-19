package net.pufferlab.primal.tileentities;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.pufferlab.primal.Config;
import net.pufferlab.primal.Registry;
import net.pufferlab.primal.utils.BlockUtils;
import net.pufferlab.primal.utils.ItemUtils;
import net.pufferlab.primal.utils.Mth;
import net.pufferlab.primal.world.scheduling.Task;

public class TileEntityLogPile extends TileEntityInventory implements IHeatable, IScheduledTile {

    public int timeExposed;
    public boolean isExposed;
    public int coalAmount;

    public TileEntityLogPile() {
        super(9);
        this.isExposed = false;
    }

    public int getLogSmeltTime() {
        return Config.logPileSmeltTime.getInt();
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);

        this.timeExposed = compound.getInteger("timeExposed");
        this.coalAmount = compound.getInteger("coalAmount");
        this.isExposed = compound.getBoolean("isExposed");
    }

    @Override
    public void writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);

        compound.setInteger("timeExposed", this.timeExposed);
        compound.setInteger("coalAmount", this.coalAmount);
        compound.setBoolean("isExposed", this.isExposed);
    }

    @Override
    public int getLayerAmount() {
        return 3;
    }

    @Override
    public void updateEntity() {
        Block blockAbove = this.worldObj.getBlock(this.xCoord, this.yCoord + 1, this.zCoord);
        if (blockAbove.getMaterial() == Material.fire) {
            setFired(true);
        }
        if (isFired) {
            if (!isExposed) {
                if (!BlockUtils.hasSolidWallsTop(this.worldObj, this.xCoord, this.yCoord, this.zCoord)) {
                    timeExposed++;
                }
                if (timeExposed > 60) {
                    setExposed(true);
                    timeExposed = 0;
                }
            }
        }
    }

    public void smeltIntoCoal() {
        int x = this.xCoord;
        int y = this.yCoord;
        int z = this.zCoord;
        int bottomY = y;
        while (this.worldObj.getTileEntity(x, bottomY, z) instanceof TileEntityLogPile) {
            bottomY--;
        }
        int topY = y;
        while (this.worldObj.getTileEntity(x, topY, z) instanceof TileEntityLogPile) {
            topY++;
        }

        int totalAmount = 0;
        for (int i = bottomY; i < topY; i++) {
            TileEntity te = this.worldObj.getTileEntity(x, i, z);
            if (te instanceof TileEntityLogPile tef) {
                int logs = Mth.floor(((float) tef.getAmountItemInPile()) * Config.logPileCoalRatio.getFloat());
                tef.coalAmount += Mth.clamp(logs, 0, 8);

                tef.syncMetaWithAmount();
                totalAmount += tef.coalAmount;
                tef.markDirty();
            }
        }
        for (int i = bottomY; i < topY; i++) {
            TileEntity te = this.worldObj.getTileEntity(x, i, z);
            if (te instanceof TileEntityLogPile tef) {
                int amountTaken = Mth.clamp(totalAmount, 0, 8);
                totalAmount -= amountTaken;
                tef.coalAmount = amountTaken;
                tef.intoCorrectPile();
            }
        }
    }

    public void intoCorrectPile() {
        if (this.isExposed) {
            setAshPile(this.xCoord, this.yCoord, this.zCoord);
        } else {
            setCoalPile(this.xCoord, this.yCoord, this.zCoord);
        }
    }

    public void setAshPile(int x, int y, int z) {
        TileEntity te0 = this.worldObj.getTileEntity(x, y, z);
        if (te0 instanceof TileEntityLogPile tef) {
            if (tef.removeIfPossible()) return;
        }
        this.worldObj.setBlock(x, y, z, Registry.ash_pile, 0, 4);
        TileEntity te = this.worldObj.getTileEntity(x, y, z);
        if (te instanceof TileEntityAshPile tef) {
            for (int i = 0; i < this.coalAmount; i++) {
                tef.setInventorySlotContentsUpdate(
                    i,
                    ItemUtils.getModItem("ash", 1)
                        .copy());
            }
            tef.syncMetaWithAmount();
            tef.markDirty();
        }
    }

    public void setCoalPile(int x, int y, int z) {
        TileEntity te0 = this.worldObj.getTileEntity(x, y, z);
        if (te0 instanceof TileEntityLogPile tef) {
            if (tef.removeIfPossible()) return;
        }
        this.worldObj.setBlock(x, y, z, Registry.charcoal_pile, 0, 4);
        TileEntity te = this.worldObj.getTileEntity(x, y, z);
        if (te instanceof TileEntityCharcoalPile tef) {
            for (int i = 0; i < this.coalAmount; i++) {
                tef.setInventorySlotContentsUpdate(
                    i,
                    ItemUtils.getItem("minecraft:coal:1:1")
                        .copy());
            }
            tef.syncMetaWithAmount();
            tef.markDirty();
        }
    }

    public boolean removeIfPossible() {
        this.removeAllSchedule();
        for (int i = 0; i < getSizeInventory(); i++) {
            this.setInventorySlotContentsUpdate(i);
        }
        if (this.coalAmount <= 0) {
            Block blockAbove = this.worldObj.getBlock(this.xCoord, this.yCoord + 1, this.zCoord);
            if (blockAbove.getMaterial() == Material.fire) {
                this.worldObj.setBlockToAir(this.xCoord, this.yCoord + 1, this.zCoord);
            }
            return this.worldObj.setBlockToAir(this.xCoord, this.yCoord, this.zCoord);
        }
        return false;
    }

    public void spreadExposure() {
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            TileEntity te = worldObj
                .getTileEntity(this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ);
            if (te instanceof TileEntityLogPile tef) {
                tef.setExposed(true);
            }
        }
    }

    public void spreadFire() {
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            TileEntity te = worldObj
                .getTileEntity(this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ);
            if (te instanceof TileEntityLogPile tef) {
                tef.setFired(true);
            }
        }
    }

    @Override
    public void onScheduleTask(Task task, long taskTime) {
        IScheduledTile.super.onScheduleTask(task, taskTime);

        if (task == Task.process) {
            smeltIntoCoal();
        }
    }

    public void setExposed(boolean state) {
        if (this.isExposed != state) {
            this.isExposed = state;
            spreadExposure();
            this.markDirty();
        }
    }

    @Override
    public boolean canRemoveItemInPile() {
        if (this.isExposed) {
            return false;
        }
        return super.canRemoveItemInPile();
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public boolean canBeFired() {
        return true;
    }

    public void sendContentUpdate() {
        addSchedule(getLogSmeltTime(), Task.process);
    }

    @Override
    public void setFired(boolean state) {
        if (this.isFired != state) {
            this.isFired = state;
            sendContentUpdate();
            spreadFire();
            this.updateTEState();
        }
    }

    @Override
    public boolean isFired() {
        return this.isFired;
    }

    @Override
    public int getMaxTemperature() {
        return 200;
    }

    @Override
    public int getTemperature() {
        return 0;
    }

    @Override
    public boolean isHeatProvider() {
        return true;
    }
}
