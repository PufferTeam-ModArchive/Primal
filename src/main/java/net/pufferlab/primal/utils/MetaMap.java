package net.pufferlab.primal.utils;

import java.util.Collection;

import gnu.trove.map.TIntObjectMap;
import gnu.trove.map.TLongIntMap;
import gnu.trove.map.TLongObjectMap;
import gnu.trove.map.TObjectIntMap;
import gnu.trove.map.hash.TIntObjectHashMap;
import gnu.trove.map.hash.TLongIntHashMap;
import gnu.trove.map.hash.TLongObjectHashMap;
import gnu.trove.map.hash.TObjectIntHashMap;

public class MetaMap {

    public static class ObjectID<K> {

        private final int noEntryValue;
        private int lastID;
        protected final TObjectIntMap<K> metaMap = new TObjectIntHashMap<>();

        public ObjectID() {
            noEntryValue = gnu.trove.impl.Constants.DEFAULT_INT_NO_ENTRY_VALUE;
            lastID = noEntryValue + 1;
        }

        public int getObjectID(K item) {
            if (item == null) {
                return noEntryValue;
            }
            int id = metaMap.get(item);
            if (id != noEntryValue) {
                return id;
            }
            if (lastID > 0xFFFF) {
                throw new IllegalStateException("Maximum object ID reached");
            }
            int blockID = lastID++;
            metaMap.put(item, blockID);
            return blockID;
        }
    }

    public static class LongID {

        private final int noEntryValue;
        private int lastID;
        protected final TLongIntMap metaMap = new TLongIntHashMap();

        public LongID() {
            noEntryValue = gnu.trove.impl.Constants.DEFAULT_INT_NO_ENTRY_VALUE;
            lastID = noEntryValue + 1;
        }

        public int getObjectID(long item) {
            int id = metaMap.get(item);
            if (id != noEntryValue) {
                return id;
            }
            if (lastID > 0xFFFF) {
                throw new IllegalStateException("Maximum object ID reached");
            }
            int blockID = lastID++;
            metaMap.put(item, blockID);
            return blockID;
        }
    }

    public static class Short4<K, T> {

        private final ObjectID<K> objectID = new ObjectID<>();
        private final LongID longID = new LongID();
        private final TIntObjectMap<T> map = new TIntObjectHashMap<>();

        public void put(K block, int val1, int val2, int val3, int val4, T value) {
            int id = getMetaID(block, val1, val2, val3, val4);
            map.put(id, value);
        }

        public T get(K block, int val1, int val2, int val3, int val4) {
            int id = getMetaID(block, val1, val2, val3, val4);
            return map.get(id);
        }

        public int getMetaID(K item, int val1, int val2, int val3, int val4) {
            int value = objectID.getObjectID(item);
            int valueLong = longID.getObjectID(HashUtils.packShort(val1, val2, val3, val4));
            return HashUtils.packShort(value, valueLong);
        }

        public Collection<T> values() {
            return map.valueCollection();
        }
    }

    public static class Short1<K, T> {

        private final ObjectID<K> objectID = new ObjectID<>();
        private final TIntObjectMap<T> map = new TIntObjectHashMap<>();

        public void put(K block, int meta, T value) {
            int id = getMetaID(block, meta);
            map.put(id, value);
        }

        public T get(K block, int meta) {
            int id = getMetaID(block, meta);
            return map.get(id);
        }

        public int getMetaID(K item, int meta) {
            return HashUtils.packShort(objectID.getObjectID(item), meta);
        }

        public Collection<T> values() {
            return map.valueCollection();
        }
    }

    public static class Short1String1<K, L, T> {

        private final ObjectID<K> objectID = new ObjectID<>();
        private final ObjectID<String> stringID = new ObjectID<>();
        private final TLongObjectMap<T> map = new TLongObjectHashMap<>();

        public void put(K block, int meta, L string, T value) {
            long id = getMetaID(block, meta, string);
            map.put(id, value);
        }

        public T get(K block, int meta, L string) {
            long id = getMetaID(block, meta, string);
            return map.get(id);
        }

        public long getMetaID(K item, int meta, L string) {
            String str = getString(string);
            return HashUtils.packShort(objectID.getObjectID(item), meta, stringID.getObjectID(str));
        }

        public String getString(L string) {
            if (string instanceof String string1) {
                return string1;
            }
            if (string == null) {
                return null;
            }
            return string.toString();
        }

        public Collection<T> values() {
            return map.valueCollection();
        }
    }
}
