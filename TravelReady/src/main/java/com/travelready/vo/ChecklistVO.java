package com.travelready.vo;

public final class ChecklistVO {
    private final long checkNo;
    private final String itemName;
    private final boolean checked;

    public ChecklistVO(long checkNo, String itemName, boolean checked) {
        this.checkNo = checkNo;
        this.itemName = itemName;
        this.checked = checked;
    }

    public long getCheckNo() {
        return checkNo;
    }

    public String getItemName() {
        return itemName;
    }

    public boolean isChecked() {
        return checked;
    }
}
