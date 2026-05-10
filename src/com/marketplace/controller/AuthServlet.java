package com.marketplace.controller;

import com.marketplace.dao.UserDAO;
import com.marketplace.model.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

public class AuthServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("register".equals(action)) {
            User user = new User();
            user.setUsername(request.getParameter("username"));
            user.setPassword(request.getParameter("password"));
            user.setEmail(request.getParameter("email"));
            user.setRole(request.getParameter("role"));

            if (userDAO.register(user)) {
                response.sendRedirect("login.jsp?msg=success");
            } else {
                response.sendRedirect("register.jsp?error=fail");
            }
        } else if ("login".equals(action)) {
            String userParam = request.getParameter("username");
            String passParam = request.getParameter("password");
            User user = userDAO.login(userParam, passParam);

            if (user != null) {
                HttpSession session = request.getSession();
                session.setAttribute("user", user);
                if ("CLIENT".equals(user.getRole())) {
                    response.sendRedirect("client_dashboard.jsp");
                } else {
                    response.sendRedirect("freelancer_dashboard.jsp");
                }
            } else {
                response.sendRedirect("login.jsp?error=invalid");
            }
        } else if ("updateProfile".equals(action)) {
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("user") != null) {
                User user = (User) session.getAttribute("user");
                user.setEmail(request.getParameter("email"));
                String newPass = request.getParameter("password");
                if (newPass != null && !newPass.isEmpty()) {
                    user.setPassword(newPass);
                }
                user.setSkills(request.getParameter("skills"));
                user.setCompanyInfo(request.getParameter("company_info"));
                
                if (userDAO.updateProfile(user)) {
                    session.setAttribute("user", user);
                    response.sendRedirect("profile.jsp?success=true");
                } else {
                    response.sendRedirect("profile.jsp?error=fail");
                }
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("logout".equals(action)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect("login.jsp");
        }
    }
}
