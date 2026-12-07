package net.pufferlab.primal.utils;

import java.util.Random;

import net.pufferlab.primal.Config;

public class TreeType implements IPrimalType {

    String name;
    public int variations;
    public WoodType woodType;

    public float rarity;
    public float minRainfall = 0.0F;
    public float maxRainfall = 1.0F;
    public float minTemperature = 0.0F;
    public float maxTemperature = 1.0F;

    public String[] structures;

    public TreeType(WoodType wood, String name, int variations, float rarity, float minRainfall, float maxRainfall,
        float minTemperature, float maxTemperature) {
        this.name = name;
        this.variations = variations;
        this.woodType = wood;
        this.rarity = rarity;
        this.minRainfall = minRainfall;
        this.maxRainfall = maxRainfall;
        this.minTemperature = minTemperature;
        this.maxTemperature = maxTemperature;
        this.structures = new String[variations];
        for (int i = 0; i < variations; i++) {
            this.structures[i] = this.name + "_" + (i + 1);
        }
    }

    public boolean getChance(Random random) {
        if (random.nextFloat() < this.rarity) {
            return true;
        }
        return false;
    }

    public boolean canSpawn(float rainfall, float temperature) {
        if (rainfall > this.minRainfall && rainfall < this.maxRainfall
            && temperature > this.minTemperature
            && temperature < this.maxTemperature) {
            return true;
        }
        return false;
    }

    public String pickOneStructure(Random random) {
        int num = random.nextInt(this.structures.length);
        return this.structures[num];
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setMinFloat(Config.Value.Type index, float min) {
        if (index == Config.Value.Type.rainfallTF) {
            this.minRainfall = min;
        }
        if (index == Config.Value.Type.temperatureTF) {
            this.minTemperature = min;
        }
    }

    @Override
    public float getMinFloat(Config.Value.Type index) {
        if (index == Config.Value.Type.rainfallTF) {
            return this.minRainfall;
        }
        if (index == Config.Value.Type.temperatureTF) {
            return this.minTemperature;
        }
        return 0.0F;
    }

    @Override
    public void setMaxFloat(Config.Value.Type index, float max) {
        if (index == Config.Value.Type.rainfallTF) {
            this.maxRainfall = max;
        }
        if (index == Config.Value.Type.temperatureTF) {
            this.maxTemperature = max;
        }
    }

    @Override
    public float getMaxFloat(Config.Value.Type index) {
        if (index == Config.Value.Type.rainfallTF) {
            return this.maxRainfall;
        }
        if (index == Config.Value.Type.temperatureTF) {
            return this.maxTemperature;
        }
        return 0.0F;
    }
}
