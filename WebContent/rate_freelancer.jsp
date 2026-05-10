<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.marketplace.dao.UserDAO, com.marketplace.model.User" %>
<!DOCTYPE html>
<html>
<head>
    <title>Rate User - Freelancer Marketplace</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body class="dashboard-layout">
    <%@ include file="jsp/sidebar.jspf" %>
    
    <main class="main-content">
        <%
            int projectId = Integer.parseInt(request.getParameter("projectId"));
            int rateeId = Integer.parseInt(request.getParameter("rateeId"));
            UserDAO userDAO = new UserDAO();
            User ratee = userDAO.getUserById(rateeId);
        %>
        <header style="margin-bottom: 2rem;">
            <h1 class="animate-fade-in">Project Completed!</h1>
            <p style="color: var(--text-muted);">Please leave a rating for <strong><%= ratee != null ? ratee.getUsername() : "the user" %></strong>.</p>
        </header>

        <div class="glass animate-fade-in" style="max-width: 600px;">
            <form action="rate" method="POST">
                <input type="hidden" name="projectId" value="<%= projectId %>">
                <input type="hidden" name="rateeId" value="<%= rateeId %>">
                
                <div class="form-group">
                    <label>Rating (1-5 Stars)</label>
                    <select name="score" required>
                        <option value="5">5 Stars - Excellent</option>
                        <option value="4">4 Stars - Good</option>
                        <option value="3">3 Stars - Average</option>
                        <option value="2">2 Stars - Poor</option>
                        <option value="1">1 Star - Terrible</option>
                    </select>
                </div>
                
                <div class="form-group">
                    <label>Feedback</label>
                    <textarea name="feedback" required rows="4" placeholder="Share your experience..."></textarea>
                </div>
                
                <button type="submit" class="btn btn-primary" style="width: 100%;">Submit Rating</button>
            </form>
        </div>
    </main>
</body>
</html>
