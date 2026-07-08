package cn.study_room.dto.request;

import jakarta.validation.constraints.NotBlank;

public class SignInRequest {

    @NotBlank(message = "签到码不能为空")
    private String signCode;

    public String getSignCode() { return signCode; }
    public void setSignCode(String signCode) { this.signCode = signCode; }
}
