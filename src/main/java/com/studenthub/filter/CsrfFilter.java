package com.studenthub.filter;

import java.io.IOException;

import com.studenthub.util.PasswordUtil;
import com.studenthub.util.Toast;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Protects every form against cross-site request forgery. Each session gets a random token;
 * every form sends it back in a hidden "csrf" field (common/csrf.jspf). A POST without the right token is refused.
 */
public class CsrfFilter implements Filter {
    @Override
    public void doFilter(ServletRequest r, ServletResponse s, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) r;
        HttpServletResponse resp = (HttpServletResponse) s;
        String path = req.getServletPath();
        if (path.startsWith("/assets/") || path.startsWith("/media/") || path.equals("/pay/return")) {
            chain.doFilter(r, s);
            return;
        }
        HttpSession session = req.getSession();
        String token = (String) session.getAttribute("csrf");
        if (token == null) {
            token = PasswordUtil.randHex(24);
            session.setAttribute("csrf", token);
        }
        if ("POST".equals(req.getMethod()) && !PasswordUtil.same(token, req.getParameter("csrf"))) {
            Toast.bad(req, "This page was out of date, so nothing was saved. Please try again.");
            String back = req.getHeader("Referer");
            resp.sendRedirect(back != null && !back.isBlank() ? back : req.getContextPath() + "/login");
            return;
        }
        chain.doFilter(r, s);
    }
}
