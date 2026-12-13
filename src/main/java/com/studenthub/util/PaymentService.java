package com.studenthub.util;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.studenthub.dao.DriverDAO;
import com.studenthub.dao.Jdbc;
import com.studenthub.dao.OrderDAO;
import com.studenthub.dao.PaymentDAO;
import com.studenthub.dao.VendorDAO;
import com.studenthub.model.Payment;
import com.studenthub.model.User;

/**
 * Payments, in one of two modes (pay_mode in studenthub.properties):
 *   demo      : a test payment screen inside StudentHub; no money moves.
 *   toyyibpay : the user pays through ToyyibPay (FPX) and is sent back to /pay/return.
 * Whatever the mode, {@link #settle} applies a result once: the order is placed, the plan or listing extended.
 */
public final class PaymentService {
    private static final PaymentDAO payments = new PaymentDAO();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    private PaymentService() {}

    public static String mode() { return "toyyibpay".equals(AppConfig.get("pay_mode", "demo")) ? "toyyibpay" : "demo"; }

    /** Records a new payment. For ToyyibPay, returns the URL to send the user to; for demo, null. */
    public static String start(User u, String purpose, int refId, Integer pack, double amount, String title, String baseUrl, int[] idOut) {
        String mode = mode();
        int pid = payments.create(u.getId(), purpose, refId, pack, Math.round(amount * 100) / 100.0, mode);
        idOut[0] = pid;
        if (!mode.equals("toyyibpay")) return null;
        String code = createBill(pid, u, amount, title, baseUrl);
        payments.setBill(pid, code);
        return toyyibBase() + "/" + URLEncoder.encode(code, StandardCharsets.UTF_8);
    }

    /** Applies the result of a payment once. Safe to call again for the same payment. */
    public static Payment settle(int pid, boolean paid) {
        return Jdbc.tx(() -> {
            Payment p = payments.findForUpdate(pid);
            if (p == null || !"Pending".equals(p.getStatus())) return p;
            payments.setResult(pid, paid);
            switch (p.getPurpose()) {
                case "order" -> {
                    if (paid) new OrderDAO().markPaid(p.getRefId());
                    else new OrderDAO().markUnpaid(p.getRefId());
                }
                case "vendor" -> {
                    if (paid) new VendorDAO().extendPlan(p.getRefId(), Catalog.VENDOR_PACKS.get(p.getPack()).getDays());
                }
                case "listing" -> {
                    if (paid) new DriverDAO().extend(p.getRefId(), Catalog.DRIVER_PACKS.get(p.getPack()).getDays());
                }
                default -> { }
            }
            p.setStatus(paid ? "Paid" : "Failed");
            return p;
        });
    }

    /* ---------------------------------------------------------------- ToyyibPay */
    public static String toyyibBase() { return AppConfig.getBool("toyyib_sandbox", true) ? "https://dev.toyyibpay.com" : "https://toyyibpay.com"; }

    private static String post(String url, Map<String, Object> fields) {
        StringBuilder b = new StringBuilder();
        for (Map.Entry<String, Object> e : fields.entrySet()) {
            if (b.length() > 0) b.append('&');
            b.append(URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8)).append('=')
             .append(URLEncoder.encode(String.valueOf(e.getValue()), StandardCharsets.UTF_8));
        }
        try {
            HttpRequest r = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(25))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(b.toString())).build();
            return HTTP.send(r, HttpResponse.BodyHandlers.ofString()).body();
        } catch (Exception e) {
            return "";
        }
    }

    private static String createBill(int pid, User u, double amount, String title, String baseUrl) {
        String name = title.replaceAll("[^A-Za-z0-9 _]", "").trim();
        if (name.length() > 30) name = name.substring(0, 30);
        if (name.isEmpty()) name = "StudentHub payment";
        String desc = Validator.cut(AppConfig.get("app_name", "StudentHub") + " " + title, 100);
        String phone = u.getPhone() == null ? "" : u.getPhone().replaceAll("\\D", "");
        Map<String, Object> f = new LinkedHashMap<>();
        f.put("userSecretKey", AppConfig.get("toyyib_secret"));
        f.put("categoryCode", AppConfig.get("toyyib_category"));
        f.put("billName", name);
        f.put("billDescription", desc);
        f.put("billPriceSetting", 1);
        f.put("billPayorInfo", 1);
        f.put("billAmount", Math.round(amount * 100));
        f.put("billReturnUrl", baseUrl + "/pay/return");
        f.put("billCallbackUrl", baseUrl + "/pay/return?cb=1");
        f.put("billExternalReferenceNo", "PAY" + pid);
        f.put("billTo", u.getName());
        f.put("billEmail", u.getEmail());
        f.put("billPhone", phone.isEmpty() ? "0100000000" : phone);
        f.put("billPaymentChannel", "0");
        String res = post(toyyibBase() + "/index.php/api/createBill", f);
        Matcher m = Pattern.compile("\"BillCode\"\\s*:\\s*\"([^\"]+)\"").matcher(res);
        if (!m.find()) {
            System.err.println("ToyyibPay createBill failed: " + res);
            throw new AppError("The payment gateway is not responding. Please try again.");
        }
        return m.group(1);
    }

    /** Asks ToyyibPay whether the bill was paid. null means still pending. */
    public static Boolean isPaid(String billCode) {
        String res = post(toyyibBase() + "/index.php/api/getBillTransactions", Map.of("billCode", billCode));
        if (res.matches("(?s).*\"billpaymentStatus\"\\s*:\\s*\"1\".*")) return true;
        if (res.matches("(?s).*\"billpaymentStatus\"\\s*:\\s*\"3\".*")) return false;
        return null;
    }
}
