package com.edu.b_f_m_share.service;

public interface EmailService {
    /**
     * 发送验证码邮件（同步）
     * @param to 收件人邮箱
     * @param captcha 验证码
     */
    void sendVerificationCode(String to, String captcha);

    /**
     * 发送验证码邮件（异步）
     * @param to 收件人邮箱
     * @param captcha 验证码
     */
    void sendVerificationCodeAsync(String to, String captcha);
}