<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.marketplace.dao.UserDAO, com.marketplace.dao.MessageDAO, java.util.Set" %>
<!DOCTYPE html>
<html>
<head>
    <title>My Messages - Freelancer Marketplace</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body class="dashboard-layout">
    <%@ include file="jsp/sidebar.jspf" %>
    
    <main class="main-content">
        <header style="margin-bottom: 2rem;">
            <h1 class="animate-fade-in">Conversations</h1>
        </header>

        <div style="display: flex; flex-direction: column; gap: 1rem; max-width: 800px;">
            <%
                MessageDAO messageDAO = new MessageDAO();
                UserDAO userDAO = new UserDAO();
                Set<Integer> partners = messageDAO.getChatPartners(user.getId());

                if (partners == null || partners.isEmpty()) {
            %>
                <div class="glass" style="text-align: center; padding: 4rem;">
                    <p style="color: var(--text-muted);">You haven't started any conversations yet.</p>
                </div>
            <%
                } else {
                    for (Integer pId : partners) {
                        User partner = userDAO.getUserById(pId);
                        if (partner != null) {
            %>
                <a href="message?receiverId=<%= partner.getId() %>" class="glass card animate-slide-up" style="display: flex; align-items: center; justify-content: space-between; text-decoration: none; color: inherit;">
                    <div style="display: flex; align-items: center; gap: 1rem;">
                        <div style="width: 48px; height: 48px; border-radius: 50%; background: var(--primary); display: flex; align-items: center; justify-content: center; color: white; font-weight: 700;">
                            <%= partner.getUsername().substring(0, 1).toUpperCase() %>
                        </div>
                        <div>
                            <h3 style="margin-bottom: 0.25rem;"><%= partner.getUsername() %></h3>
                            <p style="font-size: 0.875rem; color: var(--text-muted);"><%= partner.getRole() %></p>
                        </div>
                    </div>
                    <span class="btn btn-outline btn-sm">Open Chat</span>
                </a>
            <%
                        }
                    }
                }
            %>
        </div>
    </main>
</body>
</html>
