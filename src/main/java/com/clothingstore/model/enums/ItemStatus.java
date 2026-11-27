package com.clothingstore.model.enums;

public enum ItemStatus {
    IN_STOCK,
    SOLD_OUT,
    ARCHIVED;

    public boolean canTransitTo(ItemStatus newStatus) {
        if (this == ARCHIVED) {
            return false;
        }
        if (this == SOLD_OUT && newStatus == IN_STOCK) {
            return true;
        }
        return this != newStatus;
    }
}