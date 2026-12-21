package com.fooddelivery.ui;

import com.fooddelivery.dsa.CustomArrayList;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Thin adapter converting our manual CustomArrayList<T> to JavaFX ObservableList<T>
 * exclusively for JavaFX control rendering (TableView, ComboBox, ListView).
 */
public final class FxBridge {
    private FxBridge() {
    }

    public static <T> ObservableList<T> toObservableList(CustomArrayList<T> list) {
        ObservableList<T> obs = FXCollections.observableArrayList();
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                obs.add(list.get(i));
            }
        }
        return obs;
    }
}
