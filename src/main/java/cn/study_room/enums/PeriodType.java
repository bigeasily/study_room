package cn.study_room.enums;

public enum PeriodType {
    MORNING(1, "上午"),
    AFTERNOON(2, "下午"),
    EVENING(3, "晚自习");

    private final int code;
    private final String display;

    PeriodType(int code, String display) {
        this.code = code;
        this.display = display;
    }

    public int getCode() {
        return code;
    }

    public String getDisplay() {
        return display;
    }

    public static PeriodType fromCode(int code) {
        for (PeriodType p : values()) {
            if (p.code == code) return p;
        }
        throw new IllegalArgumentException("无效时间段: " + code);
    }
}
