package com.vti.testing_system.enums;

public enum PositionName {
    DEV("D"), TEST("T"), SCRUM_MASTER("SM"), PM("PM");
    private String value;
    PositionName(String value) {
        this.value = value;
    }
    public String getValue() {
        return value;
    }

    // tìm enum theo giá trị ở sql
    public static PositionName toEnum(String sqlValue) {
        if (sqlValue == null) {
            return null;
        }
        for (PositionName positionName : PositionName.values()) {
            if (positionName.getValue().equalsIgnoreCase(sqlValue)
                    || positionName.name().equalsIgnoreCase(sqlValue)) {
                return positionName;
            }
        }
        return null;
    }
}
