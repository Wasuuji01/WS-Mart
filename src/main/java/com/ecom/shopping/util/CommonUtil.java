package com.ecom.shopping.util;

import java.io.UnsupportedEncodingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class CommonUtil {
    
    @Autowired
    private JavaMailSender javaMailSender;


    // send mail for reset password code....

    public Boolean sendMail(String url, String reciepentEmail) throws UnsupportedEncodingException, MessagingException{
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        helper.setFrom("wmohd0030@gmail.com", "Shopping cart");
        helper.setTo(reciepentEmail);

        String content ="<p>Hello, </p>" + "<p> You have requested to reset your password</p>"
        + "<p> Click the link below to reset your password </p>" + "<p><a href=\'" + url + "\'> Change your password</a></p>";

        helper.setSubject("Reset Password");
        helper.setText(content, true);
        javaMailSender.send(message);
        return true;
    }

    public static String generateUrl(HttpServletRequest request) {
       String siteUrl = request.getRequestURL().toString();
       return siteUrl.replace(request.getServletPath(), "");
       
    }

}
