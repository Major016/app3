package cn.caijiajia.collection.service.alet;

import cn.caijiajia.collection.bo.alert.EmailAuthenticator;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.mail.Message;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Properties;

@Slf4j
@Service
public class EmailService {

    @Async
    public void sendEmail(String account
            , String password
            , String title
            , List<String> userEmails
            , String content
            , String host
            , String port) {

        // 配置发送邮件的环境属性, 可用的属性：mail.store.protocol / mail.transport.protocol / mail.host / mail.user / mail.from
        Properties props = new Properties();

        // 表示SMTP发送邮件，需要进行身份验证
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        props.put("mail.smtp.socketFactory.fallback", "javax.net.ssl.false");
        if (StringUtils.isNotBlank(port)) {
            props.put("mail.smtp.port", port);
            props.put("mail.smtp.socketFactory.port", port);
        }

        // 发件人的账号及密码
        props.put("mail.user", account);
        props.put("mail.password", password);

        // 使用环境属性和授权信息，创建邮件会话
        Session mailSession = Session.getInstance(props, new EmailAuthenticator(account, password));

        try {

            // 创建邮件消息
            MimeMessage message = new MimeMessage(mailSession);
            // 设置发件人
            InternetAddress form = new InternetAddress(account);
            message.setFrom(form);

            // 设置收件人
            if (userEmails != null && userEmails.size() > 0) {

                int addressCount = userEmails.size();
                InternetAddress[] tos = new InternetAddress[addressCount];

                for (int i = 0; i < addressCount; i++) {

                    String email = userEmails.get(i);
                    tos[i] = new InternetAddress(email);
                }

                message.setRecipients(Message.RecipientType.TO, tos);

            }

            // 设置抄送
            //InternetAddress cc = new InternetAddress(account);
            //message.setRecipient(RecipientType.CC, cc);

            // 设置密送，其他的收件人不能看到密送的邮件地址
            //InternetAddress bcc = new InternetAddress(account);
            //message.setRecipient(RecipientType.BCC, bcc);

            // 设置邮件标题
            message.setSubject(title, Charset.forName("UTF-8").toString());

            // 设置邮件的内容体
            message.setContent(content.replace("\r\n", "<br/>"), "text/html;charset=UTF-8");

            log.info("Send email title:{} userEmails:{} content:{}",title, JSON.toJSONString(userEmails),content);
            log.info("Start email sending...");
            // 发送邮件
            Transport.send(message);

            log.info("Finish email sending...");

        } catch (Exception ex) {
            log.error("发送邮件失败! title:" + title, ex);
            throw new CjjServerException(GlobalErrorResponseConstants.COMMON_SERVER_ERROR_CODE,"邮件发送失败",ex);
        }
    }
}
