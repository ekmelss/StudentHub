package com.studenthub.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Sends plain-text email through an SMTP server (for example Gmail with an app password).
 * Without smtp_host in studenthub.properties, the email is printed in the Tomcat console instead.
 */
public final class Mailer {
    private Mailer() {}

    public static void send(String to, String subject, String text) {
        String host = AppConfig.get("smtp_host");
        if (host.isEmpty()) {
            System.out.println("[StudentHub email to " + to + "] " + subject + "\n" + text + "\n");
            return;
        }
        Thread t = new Thread(() -> {
            try { deliver(host, to, subject, text); } catch (Exception e) {
                System.err.println("StudentHub: email to " + to + " failed: " + e.getMessage());
            }
        }, "studenthub-mail");
        t.setDaemon(true);
        t.start();
    }

    private static void deliver(String host, String to, String subject, String text) throws Exception {
        int port = AppConfig.getInt("smtp_port", 587);
        String sec = AppConfig.get("smtp_security", port == 465 ? "ssl" : "starttls").toLowerCase();
        String user = AppConfig.get("smtp_user"), pass = AppConfig.get("smtp_pass");
        String from = AppConfig.get("mail_from", user.isEmpty() ? "no-reply@localhost" : user);
        String name = AppConfig.get("app_name", "StudentHub");
        SSLSocketFactory ssl = (SSLSocketFactory) SSLSocketFactory.getDefault();
        Socket s = sec.equals("ssl") ? ssl.createSocket(host, port) : new Socket(host, port);
        s.setSoTimeout(20000);
        try {
            Conv c = new Conv(s);
            c.expect(220);
            c.cmd("EHLO studenthub", 250);
            if (sec.equals("starttls")) {
                c.cmd("STARTTLS", 220);
                SSLSocket t = (SSLSocket) ssl.createSocket(s, host, port, true);
                t.startHandshake();
                s = t;
                c = new Conv(s);
                c.cmd("EHLO studenthub", 250);
            }
            if (!user.isEmpty()) {
                c.cmd("AUTH LOGIN", 334);
                c.cmd(b64(user), 334);
                c.cmd(b64(pass), 235);
            }
            c.cmd("MAIL FROM:<" + from + ">", 250);
            c.cmd("RCPT TO:<" + to + ">", 250);
            c.cmd("DATA", 354);
            String body = text.replace("\r\n", "\n").replace("\n", "\r\n").replace("\r\n.", "\r\n..");
            String msg = "From: =?UTF-8?B?" + b64(name) + "?= <" + from + ">\r\n"
                + "To: <" + to + ">\r\n"
                + "Subject: =?UTF-8?B?" + b64(subject) + "?=\r\n"
                + "Date: " + ZonedDateTime.now().format(DateTimeFormatter.RFC_1123_DATE_TIME) + "\r\n"
                + "MIME-Version: 1.0\r\nContent-Type: text/plain; charset=UTF-8\r\nContent-Transfer-Encoding: 8bit\r\n\r\n"
                + body + "\r\n.";
            c.cmd(msg, 250);
            c.cmd("QUIT", 221);
        } finally {
            s.close();
        }
    }

    private static String b64(String s) { return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8)); }

    private static final class Conv {
        final BufferedReader in;
        final OutputStream out;

        Conv(Socket s) throws Exception {
            in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            out = s.getOutputStream();
        }

        void cmd(String line, int want) throws Exception {
            out.write((line + "\r\n").getBytes(StandardCharsets.UTF_8));
            out.flush();
            expect(want);
        }

        void expect(int want) throws Exception {
            String l;
            do {
                l = in.readLine();
                if (l == null) throw new Exception("SMTP connection closed");
            } while (l.length() > 3 && l.charAt(3) == '-');
            if (!l.startsWith(String.valueOf(want))) throw new Exception("SMTP: " + l);
        }
    }
}
