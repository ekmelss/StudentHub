package com.studenthub.filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Reads and writes everything as UTF-8 and adds basic security headers. */
public class EncodingFilter implements Filter {
    @Override
    public void doFilter(ServletRequest r, ServletResponse s, FilterChain chain) throws IOException, ServletException {
        r.setCharacterEncoding("UTF-8");
        s.setCharacterEncoding("UTF-8");
        HttpServletResponse resp = (HttpServletResponse) s;
        String path = ((HttpServletRequest) r).getServletPath();
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("Referrer-Policy", "same-origin");
        if (!path.startsWith("/assets/") && !path.startsWith("/media/")) resp.setHeader("Cache-Control", "no-store");
        chain.doFilter(r, s);
    }
}
