package com.edurole.ibuy.boxdb;

import android.content.Context;


import com.edurole.ibuy.Models.MyObjectBox;

import io.objectbox.BoxStore;

public class ObjectBox {
    private static BoxStore store;

    public static void init(Context context) {
        if (store == null) {
            store = MyObjectBox.builder()
                    .androidContext(context)
                    .build();
        }
    }

    public static BoxStore get() { return store; }
}
