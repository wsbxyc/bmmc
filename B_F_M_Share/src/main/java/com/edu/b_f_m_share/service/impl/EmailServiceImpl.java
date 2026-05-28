package com.edu.b_f_m_share.service.impl;

import com.edu.b_f_m_share.constant.EmailConstant;
import com.edu.b_f_m_share.service.EmailService;
import com.edu.b_f_m_share.util.EmailUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final EmailUtil emailUtil;

    @Override
    public void sendVerificationCode(String to, String captcha) {
        String content = buildEmailContent(captcha);
        emailUtil.sendHtmlMail(to, EmailConstant.VERIFICATION_CODE_SUBJECT, content);
        log.info("验证码邮件发送成功 - 收件人：{}", to);
    }

    @Override
    public void sendVerificationCodeAsync(String to, String captcha) {
        String content = buildEmailContent(captcha);
        emailUtil.sendHtmlMailAsync(to, EmailConstant.VERIFICATION_CODE_SUBJECT, content);
        log.info("异步发送验证码邮件 - 收件人：{}", to);
    }

    /**
     * 从模板构建邮件内容
     */
    private String buildEmailContent(String captcha) {
        try {
            ClassPathResource resource = new ClassPathResource(EmailConstant.EMAIL_HTML_CONTENT_PATH);
            InputStreamReader reader = new InputStreamReader(
                    resource.getInputStream(),
                    StandardCharsets.UTF_8
            );
            String template = FileCopyUtils.copyToString(reader);

            return template
                    .replace(EmailConstant.PLACEHOLDER_CAPTCHA, captcha)
                    .replace(EmailConstant.PLACEHOLDER_APP_NAME_1, EmailConstant.APP_NAME)
                    .replace(EmailConstant.PLACEHOLDER_APP_NAME_2, EmailConstant.APP_NAME)
                    .replace(EmailConstant.PLACEHOLDER_DESCRIPTION, EmailConstant.DEFAULT_DESCRIPTION)
                    .replace(EmailConstant.PLACEHOLDER_IGNORE, EmailConstant.DEFAULT_IGNORE);

        } catch (Exception e) {
            log.error("读取邮件模板失败，使用备用模板", e);
            return buildFallbackEmailContent(captcha);
        }
    }

    /**
     * 构建备用邮件内容（模板读取失败时使用）
     */
    private String buildFallbackEmailContent(String captcha) {
        return "<h3>您的验证码是：" + captcha + "</h3><p>有效期5分钟</p>";
    }
}
