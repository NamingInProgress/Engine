package com.vke.utils.collection;

import com.carrotsearch.hppc.ObjectArrayList;

import java.lang.reflect.Array;

public class ArrayRecycler<A> {
    private final ObjectArrayList<A> arrays = new ObjectArrayList<>();

    @SuppressWarnings("unchecked")
    public A obtain(int size, A... ignore) {
        for (int i = 0; i < arrays.elementsCount; i++) {
            int length = Array.getLength(arrays.buffer[i]);
            if (length >= size) {
                return arrays.removeAt(i);
            }
        }

        A array = (A) Array.newInstance(ignore.getClass().getComponentType().getComponentType(), size);
        arrays.add(array);
        return array;
    }

    public void recycle(A unused) {
        int size = Array.getLength(unused);
        for (int i = 0; i < arrays.elementsCount; i++) {
            int length = Array.getLength(arrays.buffer[i]);
            if (length > size) {
                arrays.insert(i, unused);
                return;
            }
        }
        arrays.add(unused);
    }
}
