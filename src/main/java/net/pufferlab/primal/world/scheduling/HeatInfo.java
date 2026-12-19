package net.pufferlab.primal.world.scheduling;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.pufferlab.primal.utils.HeatUtils;
import net.pufferlab.primal.world.GlobalTickingData;

import io.netty.buffer.ByteBuf;

public class HeatInfo {

    public long worldTime;
    public int maxTemperature;
    public float multiplier;
    public int lastTemperature;

    public HeatInfo(int maxTemperature) {
        this.maxTemperature = maxTemperature;
    }

    public void writeToNBT(NBTTagCompound tag) {
        HeatUtils.setWorldTimeToNBT(tag, this.worldTime);
        HeatUtils.setMaxTemperatureToNBT(tag, this.maxTemperature);
        HeatUtils.setMultiplierToNBT(tag, this.multiplier);
        HeatUtils.setTemperatureToNBT(tag, this.lastTemperature);
    }

    public void writeToBuffer(ByteBuf buf) {
        buf.writeLong(this.worldTime);
        buf.writeInt(this.maxTemperature);
        buf.writeFloat(this.multiplier);
        buf.writeInt(this.lastTemperature);
    }

    public void readFromNBT(NBTTagCompound tag) {
        this.worldTime = HeatUtils.getWorldTimeFromNBT(tag);
        this.maxTemperature = HeatUtils.getMaxTemperatureFromNBT(tag);
        this.multiplier = HeatUtils.getMultiplierFromNBT(tag);
        this.lastTemperature = HeatUtils.getTemperatureFromNBT(tag);
    }

    public void readFromBuffer(ByteBuf buf) {
        this.worldTime = buf.readLong();
        this.maxTemperature = buf.readInt();
        this.multiplier = buf.readFloat();
        this.lastTemperature = buf.readInt();
    }

    public void setTemperatureInfo(long worldTime, int maxTemperature, float multiplier, int lastTemperature) {
        this.worldTime = worldTime;
        this.maxTemperature = maxTemperature;
        this.multiplier = multiplier;
        this.lastTemperature = lastTemperature;
    }

    public void setMaxTemperature(int maxTemperature) {
        this.maxTemperature = maxTemperature;
    }

    public int getLastTemperature() {
        return this.lastTemperature;
    }

    public int getMaxTemperature() {
        return this.maxTemperature;
    }

    public float getMultiplier() {
        return this.multiplier;
    }

    public int getTemperature(World world) {
        return HeatUtils.getInterpolatedTemperature(
            GlobalTickingData.getTickTime(world),
            this.worldTime,
            this.lastTemperature,
            this.multiplier,
            this.maxTemperature);
    }
}
