package com.vke.utils.collection;

import java.lang.reflect.Array;

public class ArrayRecycler2<A> {
    private A array;

    @SuppressWarnings("all")
    public A obtain(int size, A... ignore) {
        Class<?> compType = ignore.getClass().getComponentType().getComponentType();
        if (array == null) {
            array = (A) Array.newInstance(compType, size);
            return array;
        }
        int oldLen = Array.getLength(array);
        if (oldLen < size) {
            A newArray = (A) Array.newInstance(compType, size);
            System.arraycopy(array, 0, newArray, 0, oldLen);
            array = newArray;
        }
        return array;
    }
}
