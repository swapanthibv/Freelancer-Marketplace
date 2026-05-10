<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.marketplace.dao.ProjectDAO, com.marketplace.dao.BidDAO, com.marketplace.model.Project, com.marketplace.model.Bid, java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>Freelancer Dashboard - Freelancer Marketplace</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body class="dashboard-layout">
    <%@ include file="jsp/sidebar.jspf" %>
    
    <main class="main-content">
        <header style="margin-bottom: 2rem; display: flex; justify-content: space-between; align-items: center;">
            <h1 class="animate-fade-in">Your Workspace</h1>
            <div style="display: flex; gap: 1rem;">
                <%
                    BidDAO bidDAO = new BidDAO();
                    ProjectDAO projectDAO = new ProjectDAO();
                    List<Bid> myBids = bidDAO.getBidsByFreelancerId(user.getId());
                    long acceptedCount = myBids.stream().filter(b -> "ACCEPTED".equals(b.getStatus())).count();
                    double earnings = 0;
                    for (Bid b : myBids) {
                        if ("ACCEPTED".equals(b.getStatus())) {
                            Project p = projectDAO.getProjectById(b.getProjectId());
                            if (p != null && "COMPLETED".equals(p.getStatus())) earnings += b.getAmount();
                        }
                    }
                %>
                <div class="glass" style="padding: 0.5rem 1rem; font-size: 0.8rem;">
                    Bids: <%= myBids.size() %> | Accepted: <%= acceptedCount %> | Earnings: ₹<%= String.format("%.2f", earnings) %>
                </div>
                <a href="project?action=listOpen" class="btn btn-primary">Find New Projects</a>
            </div>
        </header>

        <section>
            <h2 style="margin-bottom: 1.5rem; color: var(--text-muted); font-size: 1.1rem;">My Bids & Projects</h2>
            <div class="projects-grid">
                <%
                    if (myBids != null && !myBids.isEmpty()) {
                        for (Bid bid : myBids) {
                            Project p = projectDAO.getProjectById(bid.getProjectId());
                %>
                <div class="glass project-card animate-slide-up">
                    <div class="project-header">
                        <h3><%= p != null ? p.getTitle() : "Project #" + bid.getProjectId() %></h3>
                        <span class="status-badge <%= bid.getStatus().toLowerCase() %>"><%= bid.getStatus() %></span>
                    </div>
                    <p class="project-desc">Your Bid: ₹<%= bid.getAmount() %></p>
                    <p class="project-meta">Timeline: <%= bid.getTimeline() %></p>
                    
                    <% if (p != null) { %>
                        <div style="margin-top: 1rem; padding: 1rem; background: var(--background); border-radius: 0.5rem; border: 1px dashed var(--border);">
                            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 0.5rem;">
                                <h4 style="font-size: 0.8rem; text-transform: uppercase; color: var(--text-muted);">Project Description</h4>
                                <span style="font-size: 0.75rem; font-weight: 600; color: var(--error);">Deadline: <%= p.getDeadline() %></span>
                            </div>
                            <p style="font-size: 0.9rem;"><%= p.getDescription() %></p>
                        </div>
                    <% } %>
                    
                    <div class="project-actions" style="margin-top: 1.5rem; display: flex; gap: 0.5rem; flex-wrap: wrap;">
                        <% if ("PENDING".equals(bid.getStatus())) { %>
                            <a href="bid?action=edit&id=<%= bid.getId() %>" class="btn btn-outline btn-sm">Edit Bid</a>
                            <form action="bid" method="POST" onsubmit="return confirm('Withdraw this bid?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="<%= bid.getId() %>">
                                <button type="submit" class="btn btn-outline btn-sm" style="color: var(--error);">Withdraw</button>
                            </form>
                        <% } %>
                        
                        <a href="message?receiverId=<%= p != null ? p.getClientId() : 0 %>" class="btn btn-outline btn-sm">Message Client</a>
                        
                        <% if (p != null && "IN_PROGRESS".equals(p.getStatus()) && "ACCEPTED".equals(bid.getStatus())) { %>
                            <form action="project" method="POST" style="display:inline;" onsubmit="return confirm('Ready to submit your work?');">
                                <input type="hidden" name="action" value="updateStatus">
                                <input type="hidden" name="id" value="<%= p.getId() %>">
                                <input type="hidden" name="status" value="SUBMITTED">
                                <button type="submit" class="btn btn-primary btn-sm">Submit Work</button>
                            </form>
                        <% } %>
                        
                        <% if (p != null && "COMPLETED".equals(p.getStatus()) && "ACCEPTED".equals(bid.getStatus())) { %>
                            <a href="rate_freelancer.jsp?projectId=<%= p.getId() %>&rateeId=<%= p.getClientId() %>" class="btn btn-primary btn-sm">Rate Client</a>
                        <% } %>
                    </div>
                </div>
                <%
                        }
                    } else {
                %>
                <div class="glass" style="text-align: center; padding: 3rem; width: 100%;">
                    <p style="color: var(--text-muted); margin-bottom: 1.5rem;">Ready to earn? Start bidding on projects.</p>
                    <a href="project?action=listOpen" class="btn btn-outline">Explore Marketplace</a>
                </div>
                <%
                    }
                %>
            </div>
        </section>
    </main>
</body>
</html>
