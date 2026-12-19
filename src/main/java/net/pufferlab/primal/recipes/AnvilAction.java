package net.pufferlab.primal.recipes;

import net.minecraft.nbt.NBTTagCompound;
import net.pufferlab.primal.Config;
import net.pufferlab.primal.Primal;
import net.pufferlab.primal.utils.IOUtils;
import net.pufferlab.primal.utils.IPrimalType;
import net.pufferlab.primal.utils.Mth;
import net.pufferlab.primal.utils.Utils;

import io.netty.buffer.ByteBuf;

public enum AnvilAction implements IPrimalType {

    hitLight(0, "light_hit", -3),
    hitMedium(1, "medium_hit", -6),
    hitHeavy(2, "heavy_hit", -9),
    draw(3, "draw", -15),
    punch(4, "punch", 2),
    bend(5, "bend", 7),
    upset(6, "upset", 13),
    shrink(7, "shrink", 16);

    public static AnvilAction[] values = values();

    public final int id;
    public final String name;
    public final String langKey;

    public int step;

    AnvilAction(int id, String name, int step) {
        this.id = id;
        this.name = name;
        this.step = step;
        this.langKey = "gui." + Primal.MODID + ".anvil." + this.name + ".name";
    }

    public static AnvilAction get(int id) {
        if (id < 0 || id >= values.length) return null;
        return values[id];
    }

    public static void writeToNBT(NBTTagCompound tag, AnvilAction[] actions) {
        if (actions != null) {
            byte[] actionsID = new byte[actions.length];
            for (int i = 0; i < actions.length; i++) {
                if (actions[i] == null) {
                    actionsID[i] = -1;
                } else {
                    actionsID[i] = Mth.toByte(actions[i].id);
                }
            }
            tag.setByteArray("workActions", actionsID);
        }
    }

    public static void writeToBuffer(ByteBuf buf, AnvilAction[] actions) {
        if (actions != null) {
            byte[] actionsID = new byte[actions.length];
            for (int i = 0; i < actions.length; i++) {
                if (actions[i] == null) {
                    actionsID[i] = -1;
                } else {
                    actionsID[i] = Mth.toByte(actions[i].id);
                }
            }
            IOUtils.writeByteArray(buf, actionsID);
        }
    }

    public static void readFromNBT(NBTTagCompound tag, AnvilAction[] actions) {
        if (actions != null && tag.hasKey("workActions")) {
            byte[] actionsID = tag.getByteArray("workActions");
            for (int i = 0; i < actionsID.length; i++) {
                actions[i] = AnvilAction.get(actionsID[i]);
            }
        }
    }

    public static void readFromBuffer(ByteBuf buf, AnvilAction[] actions) {
        if (actions != null) {
            byte[] actionsID = IOUtils.readByteArray(buf);
            for (int i = 0; i < actionsID.length; i++) {
                actions[i] = AnvilAction.get(actionsID[i]);
            }
        }
    }

    public boolean isHitAction() {
        return this == hitLight || this == hitMedium || this == hitHeavy;
    }

    public boolean equals(AnvilAction action) {
        if (action.isHitAction() && this.isHitAction()) return true;
        return this == action;
    }

    public AnvilAction setStep(int newStep) {
        this.step = newStep;
        return this;
    }

    public String getTranslatedName() {
        return Utils.translate(this.langKey);
    }

    public String getRecipeTranslatedName() {
        if (this.isHitAction()) {
            return Utils.translate("gui." + Primal.MODID + ".anvil.hit.name");
        }
        return getTranslatedName();
    }

    @Override
    public String toString() {
        return "AnvilAction{" + "id=" + id + ", step=" + step + ", name='" + name + '\'' + '}';
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getInt(Config.Value.Type index) {
        return step;
    }

    @Override
    public void setInt(Config.Value.Type id, int primary) {
        this.step = primary;
    }
}
