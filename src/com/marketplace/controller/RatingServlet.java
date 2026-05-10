package com.marketplace.controller;

import com.marketplace.dao.RatingDAO;
import com.marketplace.dao.UserDAO;
import com.marketplace.model.Rating;
import com.marketplace.model.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

public class RatingServlet extends HttpServlet {
    private RatingDAO ratingDAO = new RatingDAO();
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        int projectId = Integer.parseInt(request.getParameter("projectId"));
        int rateeId = Integer.parseInt(request.getParameter("rateeId"));
        int score = Integer.parseInt(request.getParameter("score"));
        String feedback = request.getParameter("feedback");

        Rating rating = new Rating();
        rating.setProjectId(projectId);
        rating.setRaterId(user.getId());
        rating.setRateeId(rateeId);
        rating.setScore(score);
        rating.setFeedback(feedback);

        if (ratingDAO.addRating(rating)) {
            userDAO.updateTrustScore(rateeId);
            response.sendRedirect("client_dashboard.jsp?msg=rated");
        } else {
            response.sendRedirect("rate_freelancer.jsp?projectId=" + projectId + "&rateeId=" + rateeId + "&error=fail");
        }
    }
}
