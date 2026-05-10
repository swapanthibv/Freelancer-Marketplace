<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.marketplace.model.Bid" %>
<!DOCTYPE html>
<html>
<head>
    <title>Edit Bid - Freelancer Marketplace</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body class="dashboard-layout">
    <%@ include file="jsp/sidebar.jspf" %>
    
    <main class="main-content">
        <%
            Bid b = (Bid) request.getAttribute("bid");
        %>
        <header style="margin-bottom: 2rem;">
            <h1 class="animate-fade-in">Edit Your Bid</h1>
            <p style="color: var(--text-muted);">Adjust your proposal details.</p>
        </header>

        <div class="glass animate-fade-in" style="max-width: 800px;">
            <form action="bid" method="POST">
                <input type="hidden" name="action" value="edit">
                <input type="hidden" name="id" value="<%= b.getId() %>">
                
                <div class="form-group">
                    <label>Proposed Amount (₹)</label>
                    <input type="number" name="amount" value="<%= b.getAmount() %>" required min="1" step="0.01">
                </div>
                
                <div class="form-group">
                    <label>Timeline (e.g., 5 days)</label>
                    <input type="text" name="timeline" value="<%= b.getTimeline() %>" required>
                </div>
                
                <div class="form-group">
                    <label>Proposal</label>
                    <textarea name="proposal" required rows="6"><%= b.getProposal() %></textarea>
                </div>
                
                <div style="display: flex; gap: 1rem; margin-top: 2rem;">
                    <button type="submit" class="btn btn-primary" style="flex: 1;">Update Bid</button>
                    <a href="freelancer_dashboard.jsp" class="btn btn-outline" style="flex: 1;">Cancel</a>
                </div>
            </form>
        </div>
    </main>
</body>
</html>
