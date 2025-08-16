package vn.tayjava.service;

import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import com.sendgrid.helpers.mail.objects.Personalization;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "EMAIL-SERVICE")
public class EmailService {
    @Value("${spring.sendgrid.from-email}")
    private String from;
    @Value("${spring.sendgrid.templateId}")
    private String templateId;
    @Value("${spring.sendgrid.verificationLink}")
    private String verificationLink;
    private final SendGrid sendGrid;
    public void send(String to, String subject, String text) {
        Email fromEmail = new Email(from);
        Email toEmail = new Email(to);
        Content content = new Content("text/plain", text);
        Mail mail = new Mail(fromEmail,subject,toEmail,content);
        Request request = new Request();
        try {
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());
            Response response = sendGrid.api(request);
            if (response.getStatusCode() == 202) {
                log.info("Email send success {}", response.getStatusCode());
            }
            else {
                log.info("Email send Error {}", response.getStatusCode());
            }
        }
        catch (IOException e) {
            log.info("Email send Error");
        }
    }
    public void emailVerification(String to, String name) throws IOException {
        Email fromEmail = new Email(from,"Tayjava");
        Email toEmail = new Email(to);
        String subject = "Xác Thực tài khoản";
        String secretCode = String.format("?secretCode=%s", UUID.randomUUID().toString());
        Map<String,String> map = new HashMap<>();
        map.put("name",name);
        map.put("verification_link",verificationLink + secretCode);
        Mail mail = new Mail();
        mail.setFrom(fromEmail);
        mail.setSubject(subject);
        Personalization personalization = new Personalization();
        personalization.addTo(toEmail);
        map.forEach(personalization::addDynamicTemplateData);
        mail.addPersonalization(personalization);
        mail.setTemplateId(templateId);
        Request request = new Request();
        request.setMethod(Method.POST);
        request.setEndpoint("mail/send");
        request.setBody(mail.build());
        Response response = sendGrid.api(request);
        if (response.getStatusCode() == 202) {
            log.info("Email send success {}", response.getStatusCode());
        }
        else {
            log.info("Email send Error {}", response.getStatusCode());
        }
    }
}
