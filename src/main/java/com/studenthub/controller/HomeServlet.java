package com.studenthub.controller;

import java.io.IOException;

import com.studenthub.filter.AuthFilter;
import com.studenthub.model.User;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** The site address itself: logged-in users go to their first page, others to the login page. */
@WebServlet(name = "HomeServlet", urlPatterns = { "" })
public class HomeServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = me(req);
        redirect(req, resp, u == null ? "/login" : AuthFilter.home(u));
    }
}
