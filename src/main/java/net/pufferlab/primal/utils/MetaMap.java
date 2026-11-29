package net.pufferlab.primal.utils;

import gnu.trove.map.TIntObjectMap;
import gnu.trove.map.TLongObjectMap;
import gnu.trove.map.TObjectIntMap;
import gnu.trove.map.hash.TIntObjectHashMap;
import gnu.trove.map.hash.TLongObjectHashMap;
import gnu.trove.map.hash.TObjectIntHashMap;

public class MetaMap {

    private static class Base<K, T> {

        private int lastID;
        protected final TObjectIntMap<K> metaMap = new TObjectIntHashMap<>();

        public int getObjectID(K item) {
            if (metaMap.containsKey(item)) {
                return metaMap.get(item);
            }
            int blockID = lastID++;
            if (lastID > 0xFFFF) {
                throw new IllegalStateException("Maximum object ID reached");
            }
            metaMap.put(item, blockID);
            return blockID;
        }
    }

    public static class Byte6<K, T> extends Base<K, T> {

        private final TLongObjectMap<T> map = new TLongObjectHashMap<>();

        public void put(K block, int val1, int val2, int val3, int val4, int val5, int val6, T value) {
            long id = getMetaID(block, val1, val2, val3, val4, val5, val6);
            map.put(id, value);
        }

        public void put(K block, int val1, int val2, int val3, int val4, T value) {
            long id = getMetaID(block, val1, val2, val3, val4, 0, 0);
            map.put(id, value);
        }

        public T get(K block, int val1, int val2, int val3, int val4, int val5, int val6) {
            long id = getMetaID(block, val1, val2, val3, val4, val5, val6);
            return map.get(id);
        }

        public T get(K block, int val1, int val2, int val3, int val4) {
            long id = getMetaID(block, val1, val2, val3, val4, 0, 0);
            return map.get(id);
        }

        public long getMetaID(K item, int val1, int val2, int val3, int val4, int val5, int val6) {
            int value = getObjectID(item);
            int a = (value >>> 8) & 0xFF;
            int b = value & 0xFF;
            return HashUtils.packBytes(a, b, val1, val2, val3, val4, val5, val6);
        }
    }

    public static class Short1<K, T> extends Base<K, T> {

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
            return HashUtils.packShort(getObjectID(item), meta);
        }
    }
}
