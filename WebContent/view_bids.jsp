<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.marketplace.model.Bid, com.marketplace.dao.UserDAO, java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>View Bids - Freelancer Marketplace</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body class="dashboard-layout">
    <%@ include file="jsp/sidebar.jspf" %>
    
    <main class="main-content">
        <header style="margin-bottom: 2rem;">
            <a href="client_dashboard.jsp" style="font-size: 0.875rem; color: var(--text-muted);">&larr; Back to Dashboard</a>
            <h1 class="animate-fade-in" style="margin-top: 1rem;">Bids Received</h1>
        </header>

        <div style="display: flex; flex-direction: column; gap: 1.5rem;">
            <%
                List<Bid> bids = (List<Bid>) request.getAttribute("bids");
                UserDAO userDAO = new UserDAO();
                if (bids == null || bids.isEmpty()) {
            %>
                <div class="glass" style="text-align: center; padding: 4rem;">
                    <p style="color: var(--text-muted);">No bids received for this project yet.</p>
                </div>
            <%
                } else {
                    for (Bid b : bids) {
                        User freelancer = userDAO.getUserById(b.getFreelancerId());
            %>
                <div class="card animate-fade-in">
                    <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 1rem;">
                        <div>
                            <h3 style="margin-bottom: 0.25rem;"><%= freelancer.getUsername() %></h3>
                            <p style="font-size: 0.875rem; color: var(--primary);">Trust Score: <%= String.format("%.1f", freelancer.getTrustScore()) %></p>
                        </div>
                        <div style="text-align: right;">
                            <span style="display: block; font-weight: 700; color: var(--success); font-size: 1.25rem;">₹<%= b.getAmount() %></span>
                            <span style="font-size: 0.875rem; color: var(--text-muted);">Timeline: <%= b.getTimeline() %></span>
                        </div>
                    </div>
                    
                    <div style="margin-bottom: 1.5rem; padding: 1rem; background: var(--background); border-radius: 0.5rem; border: 1px solid var(--border);">
                        <p style="color: var(--text-muted);"><%= b.getProposal() %></p>
                    </div>

                    <div style="display: flex; gap: 1rem; align-items: center;">
                        <% if ("PENDING".equals(b.getStatus())) { %>
                            <form action="bid" method="POST" style="display: flex; gap: 0.5rem;">
                                <input type="hidden" name="action" value="handle">
                                <input type="hidden" name="bidId" value="<%= b.getId() %>">
                                <button type="submit" name="status" value="ACCEPTED" class="btn btn-primary">Accept Bid</button>
                                <button type="submit" name="status" value="REJECTED" class="btn btn-outline">Reject</button>
                            </form>
                        <% } else { %>
                            <span class="status-badge status-<%= b.getStatus().toLowerCase() %>"><%= b.getStatus() %></span>
                        <% } %>
                        <a href="message?receiverId=<%= freelancer.getId() %>" class="btn btn-outline" style="margin-left: auto;">Message Freelancer</a>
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
