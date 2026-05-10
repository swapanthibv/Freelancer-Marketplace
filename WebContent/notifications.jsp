<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.marketplace.model.Notification, java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>Notifications - Freelancer Marketplace</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body class="dashboard-layout">
    <%@ include file="jsp/sidebar.jspf" %>
    
    <main class="main-content">
        <header style="margin-bottom: 2rem;">
            <h1 class="animate-fade-in">Recent Notifications</h1>
        </header>

        <div style="display: flex; flex-direction: column; gap: 1rem; max-width: 800px;">
            <%
                List<Notification> notifications = (List<Notification>) request.getAttribute("notifications");
                if (notifications == null || notifications.isEmpty()) {
            %>
                <div class="glass" style="text-align: center; padding: 4rem;">
                    <p style="color: var(--text-muted);">You're all caught up!</p>
                </div>
            <%
                } else {
                    for (Notification n : notifications) {
            %>
                <div class="glass animate-slide-up" style="padding: 1.5rem; display: flex; justify-content: space-between; align-items: center; border-left: 4px solid var(--primary);">
                    <div>
                        <p style="margin-bottom: 0.5rem;"><%= n.getMessage() %></p>
                        <span style="font-size: 0.75rem; color: var(--text-muted);"><%= n.getCreatedAt() %></span>
                    </div>
                </div>
            <%
                    }
                }
            %>
        </div>
    </main>
</body>
</html>
