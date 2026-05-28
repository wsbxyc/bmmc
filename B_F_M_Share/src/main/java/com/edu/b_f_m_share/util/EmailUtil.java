package com.edu.b_f_m_share.util;

import com.edu.b_f_m_share.constant.ErrorCodeConstants;
import com.edu.b_f_m_share.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

/**
 * 邮件发送工具类
 * 支持简单文本邮件、HTML邮件
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmailUtil {

    /** 邮件发送者（配置在application.yml） */
    @Value("${spring.mail.username}")
    private String from;

    private final JavaMailSender mailSender;

    /**
     * 发送简单文本邮件（同步）
     * @param to 收件人
     * @param subject 主题
     * @param content 内容
     */
    public void sendSimpleMail(String to, String subject, String content) {
        // 参数校验 - 兼容 Java 8
        if (to == null || to.trim().isEmpty()) {
            throw new RuntimeException("收件人邮箱不能为空");
        }
        if (subject == null || subject.trim().isEmpty()) {
            throw new RuntimeException("邮件主题不能为空");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new RuntimeException("邮件内容不能为空");
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);

            mailSender.send(message);
            log.info("简单邮件发送成功 - 收件人：{}，主题：{}", to, subject);
        } catch (Exception e) {
            log.error("简单邮件发送失败 - 收件人：{}，主题：{}，原因：{}", to, subject, e.getMessage(), e);
            // 抛出邮件发送错误码
            throw new BusinessException(ErrorCodeConstants.MAIL_SEND_ERROR_CODE, "邮件发送失败，请稍后重试");
        }
    }

    /**
     * 发送HTML邮件（同步）
     * @param to 收件人
     * @param subject 主题
     * @param htmlContent HTML内容
     */
    public void sendHtmlMail(String to, String subject, String htmlContent) {
        // 参数校验
        // 参数校验 - 兼容 Java 8
        if (to == null || to.trim().isEmpty()) {
            throw new RuntimeException("收件人邮箱不能为空");
        }
        if (subject == null || subject.trim().isEmpty()) {
            throw new RuntimeException("邮件主题不能为空");
        }
        if (htmlContent == null || htmlContent.trim().isEmpty()) {
            throw new RuntimeException("邮件内容不能为空");
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true); // 第二个参数=true表示HTML内容

            mailSender.send(message);
            log.info("HTML邮件发送成功 - 收件人：{}，主题：{}", to, subject);
        } catch (MessagingException e) {
            log.error("HTML邮件发送失败 - 收件人：{}，主题：{}，原因：{}", to, subject, e.getMessage(), e);
            throw new BusinessException(ErrorCodeConstants.MAIL_SEND_ERROR_CODE, "邮件发送失败，请稍后重试");
        } catch (Exception e) {
            log.error("HTML邮件发送异常 - 收件人：{}，主题：{}，原因：{}", to, subject, e.getMessage(), e);
            throw new BusinessException(ErrorCodeConstants.SYSTEM_ERROR_CODE, "邮件发送系统异常");
        }
    }

    /**
     * 发送简单文本邮件（异步）
     * @param to 收件人
     * @param subject 主题
     * @param content 内容
     */
    @Async("asyncTaskExecutor") // 指定异步线程池
    public void sendSimpleMailAsync(String to, String subject, String content) {
        sendSimpleMail(to, subject, content);
    }

    /**
     * 发送HTML邮件（异步）
     * @param to 收件人
     * @param subject 主题
     * @param htmlContent HTML内容
     */
    @Async("asyncTaskExecutor")
    public void sendHtmlMailAsync(String to, String subject, String htmlContent) {
        sendHtmlMail(to, subject, htmlContent);
    }
}