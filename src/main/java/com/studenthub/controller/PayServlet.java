package com.studenthub.controller;

import java.io.IOException;

import com.studenthub.dao.PaymentDAO;
import com.studenthub.model.Payment;
import com.studenthub.util.AppError;
import com.studenthub.util.PaymentService;
import com.studenthub.util.Toast;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * The end of a payment.
 *   POST /pay          the test payment dialog (demo mode): Pay now, Cancel or Simulate a declined payment
 *   GET|POST /pay/return  ToyyibPay sends the user back here and calls it in the background;
 *                      the bill is always checked with ToyyibPay before anything is marked paid
 */
@WebServlet(name = "PayServlet", urlPatterns = { "/pay", "/pay/return" })
public class PayServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final PaymentDAO payments = new PaymentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getServletPath().equals("/pay/return")) {
            toyyib(req, resp);
            return;
        }
        redirect(req, resp, "/");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getServletPath().equals("/pay/return")) {
            toyyib(req, resp);
            return;
        }
        if (!"demo".equals(PaymentService.mode())) throw new AppError("Demo payments are turned off.");
        Payment p = payments.find(paramInt(req, "pid", 0));
        if (p == null || p.getUserId() != me(req).getId() || !"demo".equals(p.getGateway())) throw new AppError("Payment not found.");
        String result = param(req, "result");
        String status = "Cancelled";
        if (result.equals("Paid") || result.equals("Failed")) {
            Payment s = PaymentService.settle(p.getId(), result.equals("Paid"));
            status = s == null ? "Failed" : s.getStatus();
        }
        finish(req, resp, p, status);
    }

    private void toyyib(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String code = param(req, "billcode");
        Payment p = code.isEmpty() ? null : payments.findByBill(code);
        if (p != null && "Pending".equals(p.getStatus())) {
            Boolean paid = PaymentService.isPaid(code);
            if (paid != null) {
                Payment s = PaymentService.settle(p.getId(), paid);
                if (s != null) p = s;
            }
        }
        if (req.getParameter("cb") != null) {
            resp.setContentType("text/plain");
            resp.getWriter().write("OK");
            return;
        }
        if (p == null) {
            redirect(req, resp, "/");
            return;
        }
        finish(req, resp, p, p.getStatus());
    }

    /** Shows the result as a toast on the page the payment was for. */
    private void finish(HttpServletRequest req, HttpServletResponse resp, Payment p, String status) throws IOException {
        boolean ok = "Paid".equals(status);
        switch (p.getPurpose()) {
            case "listing" -> {
                if (ok) Toast.ok(req, "Listing fee paid. Your listing is active.");
                else if ("Failed".equals(status)) Toast.bad(req, "Payment failed. Your listing was not published.");
                else Toast.info(req, "Payment not completed.");
                redirect(req, resp, "/driver/listing");
            }
            case "vendor" -> {
                if (ok) Toast.ok(req, "Plan paid. You can open your store.");
                else if ("Failed".equals(status)) Toast.bad(req, "Payment failed. Your plan was not changed.");
                else Toast.info(req, "Payment not completed.");
                redirect(req, resp, "/vendor/store");
            }
            default -> {
                if (ok) Toast.ok(req, "Payment received. Order " + p.getOrderCode() + " placed.");
                else if ("Failed".equals(status)) Toast.bad(req, "Payment failed. You can try again from My orders.");
                else if ("Pending".equals(status)) Toast.info(req, "Payment is still being confirmed. Check again in a minute.");
                else Toast.info(req, "Payment not completed. You can pay from My orders.");
                redirect(req, resp, "/orders?id=" + p.getRefId());
            }
        }
    }
}
