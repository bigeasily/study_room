package cn.study_room.service;

import org.springframework.stereotype.Service;

/**
 * 邮件服务 — 预留接口，暂不实现
 */
@Service
public class EmailService {

    /**
     * 发送预约确认邮件
     */
    public void sendBookingConfirmation(String studentEmail, String studentName, String signCode) {
        // TODO: 实现邮件发送
        System.out.println("[邮件服务预留] 预约确认邮件: to=" + studentEmail
                + ", name=" + studentName + ", code=" + signCode);
    }
}
