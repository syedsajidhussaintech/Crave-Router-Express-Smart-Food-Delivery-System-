package com.fooddelivery.model;

/**
 * Action snapshot stored on CustomStack<UndoAction> to support Undo in Cart and Admin Menu.
 */
public class UndoAction {
    public enum ActionType {
        CART_ADD,
        CART_REMOVE,
        CART_QTY_CHANGE,
        MENU_ADD,
        MENU_DELETE,
        MENU_EDIT
    }

    private final ActionType type;
    private final String summary;
    private final FoodItem foodSnapshot;
    private final int previousQuantity;

    public UndoAction(ActionType type, String summary, FoodItem foodSnapshot, int previousQuantity) {
        this.type = type;
        this.summary = summary;
        this.foodSnapshot = foodSnapshot;
        this.previousQuantity = previousQuantity;
    }

    public ActionType getType() { return type; }
    public String getSummary() { return summary; }
    public FoodItem getFoodSnapshot() { return foodSnapshot; }
    public int getPreviousQuantity() { return previousQuantity; }
}
