package net.pufferlab.primal.utils;

import net.pufferlab.primal.tileentities.ITile;

import gnu.trove.set.TLongSet;
import gnu.trove.set.hash.TLongHashSet;

public class TileList<T extends ITile> extends BaseArrayList<T> {

    TLongSet coordsSet = new TLongHashSet();

    @Override
    public boolean add(T t) {
        coordsSet.add(HashUtils.packCoord(t.x(), t.y(), t.z()));
        return super.add(t);
    }

    @Override
    public T remove(int index) {
        T t = super.remove(index);
        coordsSet.remove(HashUtils.packCoord(t.x(), t.y(), t.z()));
        return t;
    }

    @Override
    public boolean remove(Object o) {
        if (o instanceof ITile t) {
            coordsSet.remove(HashUtils.packCoord(t.x(), t.y(), t.z()));
        }
        return super.remove(o);
    }

    @Override
    public boolean contains(Object o) {
        if (o instanceof ITile t) {
            return coordsSet.contains(HashUtils.packCoord(t.x(), t.y(), t.z()));
        }
        return false;
    }
}
