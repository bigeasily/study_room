package cn.study_room.enums;

public enum BookingStatus {
    BOOKED(1, "预约"),
    CHECKED_IN(2, "已签到"),
    MISSED(3, "未签到"),
    CANCELLED(4, "已取消"),
    LEAVE(5, "暂离"),
    FINISHED(6, "已签退");

    private final int code;
    private final String display;

    BookingStatus(int code, String display) {
        this.code = code;
        this.display = display;
    }

    public int getCode() { return code; }
    public String getDisplay() { return display; }

    public static BookingStatus fromCode(int code) {
        for (BookingStatus b : values()) {
            if (b.code == code) return b;
        }
        throw new IllegalArgumentException("无效状态: " + code);
    }
}
