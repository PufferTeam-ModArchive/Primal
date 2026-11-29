package net.pufferlab.primal.tileentities;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.pufferlab.primal.Config;
import net.pufferlab.primal.recipes.CampfireRecipe;
import net.pufferlab.primal.utils.ItemUtils;
import net.pufferlab.primal.utils.Utils;
import net.pufferlab.primal.world.scheduling.ScheduleManager;
import net.pufferlab.primal.world.scheduling.Task;

public class TileEntityCampfire extends TileEntityInventory implements IHeatable, IScheduledTile {

    public ScheduleManager manager = new ScheduleManager(Task.fuel, Task.item1, Task.item2, Task.item3, Task.item4);

    public boolean isBuilt;
    public boolean hasSpit;
    public static int slotAsh = 0;
    public static int slotItem1 = 6;
    public static int slotItem2 = 7;
    public static int slotItem3 = 8;
    public static int slotItem4 = 9;

    public TileEntityCampfire() {
        super(10);
        this.isBuilt = false;
    }

    @Override
    public ScheduleManager getManager() {
        return manager;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);

        manager.readFromNBT(compound);

        this.isBuilt = compound.getBoolean("isBuilt");
        this.hasSpit = compound.getBoolean("hasSpit");
    }

    @Override
    public void writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);

        manager.writeToNBT(compound);

        compound.setBoolean("isBuilt", this.isBuilt);
        compound.setBoolean("hasSpit", this.hasSpit);
    }

    @Override
    public void writeToNBTPacket(NBTTagCompound tag) {
        super.writeToNBTPacket(tag);
        this.writeToNBT(tag);
    }

    @Override
    public void readFromNBTPacket(NBTTagCompound tag) {
        super.readFromNBTPacket(tag);
        this.readFromNBT(tag);
    }

    @Override
    public void updateEntity() {}

    @Override
    public void onSlotUpdate(int index) {
        if (index < 6) {
            removeSchedule(Task.fuel);
        }
        if (index == slotItem1) {
            if (canProcess(slotItem1)) {
                addSchedule(getSmeltTime(), Task.item1);
            } else {
                removeSchedule(Task.item1);
            }
        }
        if (index == slotItem2) {
            if (canProcess(slotItem2)) {
                addSchedule(getSmeltTime(), Task.item2);
            } else {
                removeSchedule(Task.item2);
            }
        }
        if (index == slotItem3) {
            if (canProcess(slotItem3)) {
                addSchedule(getSmeltTime(), Task.item3);
            } else {
                removeSchedule(Task.item3);
            }
        }
        if (index == slotItem4) {
            if (canProcess(slotItem4)) {
                addSchedule(getSmeltTime(), Task.item4);
            } else {
                removeSchedule(Task.item4);
            }
        }
        updateTEState();
    }

    @Override
    public void onScheduleTask(Task task, long taskTime) {
        IScheduledTile.super.onScheduleTask(task, taskTime);

        if (task == Task.fuel) {
            updateFuel();
        }
        if (task == Task.item1) {
            setOutput(slotItem1);
        }
        if (task == Task.item2) {
            setOutput(slotItem2);
        }
        if (task == Task.item3) {
            setOutput(slotItem3);
        }
        if (task == Task.item4) {
            setOutput(slotItem4);
        }
    }

    public void updateFuel() {
        int i = findLastFuel();
        if (isFired()) {
            removeFuel();
            if (i != -1) {
                setInventorySlotContentsUpdate(i);
                addItemInSlotUpdate(
                    slotAsh,
                    ItemUtils.getModItem("ash", 1)
                        .copy());
            }
        }
        sendFuelUpdate();
    }

    public void sendFuelUpdate() {
        if (!hasFuel()) {
            setFired(false);
            removeSchedule(Task.item1);
            removeSchedule(Task.item2);
            removeSchedule(Task.item3);
            removeSchedule(Task.item4);
        } else {
            addSchedule(Config.campfireBurnTime.getInt(), Task.fuel);
        }
    }

    public int findLastFuel() {
        int last = -1;

        for (int i = 0; i < 6; i++) {
            ItemStack stack = getInventoryStack(i);
            if (stack != null && !Utils.containsOreDict(stack, "ash")) {
                last = i;
            }
        }

        return last;
    }

    public void setOutput(int slot) {
        ItemStack input = this.getInventoryStack(slot);
        ItemStack output = CampfireRecipe.getOutput(input);
        if (output == null) return;
        this.setInventorySlotContentsUpdate(slot, output.copy());
    }

    public boolean canProcess(int slot) {
        if (!this.isFired()) return false;
        ItemStack item = this.getInventoryStack(slot);
        return item != null && CampfireRecipe.hasRecipe(item);
    }

    public boolean canBePlaced(int slot) {
        ItemStack item = this.getInventoryStack(slot);
        return item != null;
    }

    public void updateSpit() {
        boolean slot1 = canBePlaced(slotItem1);
        boolean slot2 = canBePlaced(slotItem2);
        boolean slot3 = canBePlaced(slotItem3);
        boolean slot4 = canBePlaced(slotItem4);
        if (!slot1 && !slot2 && !slot3 && !slot4) {
            setSpit(false);
        } else {
            setSpit(true);
        }
    }

    public void setSpit(boolean state) {
        if (this.hasSpit != state) {
            this.hasSpit = state;
            this.updateTEState();
        }
    }

    public int getSmeltTime() {
        return Config.campfireSmeltTime.getInt();
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public boolean canBeFired() {
        if (hasFuel()) {
            return true;
        }
        return false;
    }

    @Override
    public void setFired(boolean state) {
        IHeatable.super.setFired(state);
        if (this.isFired != state) {
            this.isFired = state;
            this.sendFuelUpdate();
            this.onSlotUpdate(slotItem1);
            this.onSlotUpdate(slotItem2);
            this.onSlotUpdate(slotItem3);
            this.onSlotUpdate(slotItem4);
            this.updateTEState();
        }
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(xCoord - 1, yCoord, zCoord - 1, xCoord + 1, yCoord + 1, zCoord + 1);
    }

    @Override
    public boolean consumesFuel() {
        return true;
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
