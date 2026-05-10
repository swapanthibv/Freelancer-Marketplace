<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.marketplace.model.Project" %>
<!DOCTYPE html>
<html>
<head>
    <title>Project Details - Freelancer Marketplace</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body class="dashboard-layout">
    <%@ include file="jsp/sidebar.jspf" %>
    
    <main class="main-content">
        <%
            Project p = (Project) request.getAttribute("project");
            if (p != null) {
        %>
        <header style="margin-bottom: 2rem;">
            <a href="project?action=listOpen" style="font-size: 0.875rem; color: var(--text-muted);">&larr; Back to all projects</a>
            <h1 class="animate-fade-in" style="margin-top: 1rem;"><%= p.getTitle() %></h1>
        </header>

        <div style="display: grid; grid-template-columns: 2fr 1fr; gap: 2rem;">
            <div class="glass animate-fade-in">
                <h2 style="margin-bottom: 1rem; font-size: 1.25rem;">Description</h2>
                <p style="color: var(--text-muted); white-space: pre-wrap; margin-bottom: 2rem;"><%= p.getDescription() %></p>
                
                <div style="padding: 1.5rem; background: var(--background); border-radius: 0.5rem; border: 1px solid var(--border);">
                    <div style="display: flex; justify-content: space-between; margin-bottom: 0.5rem;">
                        <span style="color: var(--text-muted);">Budget</span>
                        <span style="font-weight: 700; color: var(--success);">₹<%= p.getBudget() %></span>
                    </div>
                    <div style="display: flex; justify-content: space-between; margin-bottom: 0.5rem;">
                        <span style="color: var(--text-muted);">Deadline</span>
                        <span style="font-weight: 600; color: var(--error);"><%= p.getDeadline() %></span>
                    </div>
                    <div style="display: flex; justify-content: space-between;">
                        <span style="color: var(--text-muted);">Posted on</span>
                        <span><%= p.getCreatedAt() %></span>
                    </div>
                </div>
            </div>

            <div class="glass animate-fade-in" style="height: fit-content;">
                <%
                    User currentUser = (User) session.getAttribute("user");
                    if ("CLIENT".equals(currentUser.getRole())) {
                %>
                    <h2 style="margin-bottom: 1.5rem; font-size: 1.25rem;">Project Status</h2>
                    <div class="status-badge status-<%= p.getStatus().toLowerCase() %>" style="display: inline-block; margin-bottom: 1rem;"><%= p.getStatus() %></div>
                    <p style="font-size: 0.875rem; color: var(--text-muted);">You can manage this project from your dashboard.</p>
                <% } else { 
                    // Freelancer view
                    if ("OPEN".equals(p.getStatus())) {
                %>
                    <h2 style="margin-bottom: 1.5rem; font-size: 1.25rem;">Place your bid</h2>
                    <form action="bid" method="POST">
                        <input type="hidden" name="action" value="place">
                        <input type="hidden" name="projectId" value="<%= p.getId() %>">
                        
                        <div class="form-group">
                            <label>Proposed Amount (₹)</label>
                            <input type="number" name="amount" required min="1" step="0.01" value="<%= p.getBudget() %>">
                        </div>
                        
                        <div class="form-group">
                            <label>Timeline (e.g., 5 days)</label>
                            <input type="text" name="timeline" required placeholder="How long will it take?">
                        </div>
                        
                        <div class="form-group">
                            <label>Proposal</label>
                            <textarea name="proposal" required rows="4" placeholder="Describe why you're the best fit..."></textarea>
                        </div>
                        
                        <button type="submit" class="btn btn-primary" style="width: 100%;">Submit Proposal</button>
                    </form>
                <% } else { %>
                    <h2 style="margin-bottom: 1.5rem; font-size: 1.25rem;">Project Status</h2>
                    <div class="status-badge status-<%= p.getStatus().toLowerCase() %>" style="display: inline-block; margin-bottom: 1rem;"><%= p.getStatus() %></div>
                    
                    <% if ("IN_PROGRESS".equals(p.getStatus())) { %>
                        <p style="font-size: 0.875rem; color: var(--text-muted); margin-bottom: 1.5rem;">You are currently working on this project.</p>
                        <form action="project" method="POST" onsubmit="return confirm('Ready to submit your work?');">
                            <input type="hidden" name="action" value="updateStatus">
                            <input type="hidden" name="id" value="<%= p.getId() %>">
                            <input type="hidden" name="status" value="SUBMITTED">
                            <button type="submit" class="btn btn-primary" style="width: 100%;">Submit Work</button>
                        </form>
                    <% } else if ("SUBMITTED".equals(p.getStatus())) { %>
                        <p style="font-size: 0.875rem; color: var(--success); font-weight: 600;">Work Submitted! Waiting for client approval.</p>
                    <% } %>
                <% } } %>
            </div>
        </div>
        <% } else { %>
            <div class="glass" style="text-align: center; padding: 4rem;">
                <p style="color: var(--text-muted);">Project not found.</p>
            </div>
        <% } %>
    </main>
</body>
</html>
