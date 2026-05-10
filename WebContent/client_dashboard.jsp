<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.marketplace.dao.ProjectDAO, com.marketplace.dao.BidDAO, com.marketplace.model.Project, com.marketplace.model.Bid, java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>Client Dashboard - Freelancer Marketplace</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body class="dashboard-layout">
    <%@ include file="jsp/sidebar.jspf" %>
    
    <main class="main-content">
        <header style="margin-bottom: 2rem; display: flex; justify-content: space-between; align-items: center;">
            <h1 class="animate-fade-in">Your Projects</h1>
            <div style="display: flex; gap: 1rem;">
                <div class="glass" style="padding: 0.5rem 1rem; font-size: 0.8rem;">
                    <%
                        ProjectDAO projectDAO = new ProjectDAO();
                        List<Project> myProjects = projectDAO.getProjectsByClientId(user.getId());
                        long active = myProjects.stream().filter(p -> "IN_PROGRESS".equals(p.getStatus()) || "SUBMITTED".equals(p.getStatus())).count();
                        long completed = myProjects.stream().filter(p -> "COMPLETED".equals(p.getStatus())).count();
                    %>
                    Active/Pending: <%= active %> | Completed: <%= completed %>
                </div>
                <a href="post_project.jsp" class="btn btn-primary">+ Post New Project</a>
            </div>
        </header>

        <div class="projects-grid">
            <%
                BidDAO bidDAO = new BidDAO();
                if (myProjects.isEmpty()) {
            %>
                <div class="glass" style="text-align: center; padding: 4rem; width: 100%;">
                    <p style="color: var(--text-muted);">You haven't posted any projects yet.</p>
                </div>
            <%
                } else {
                    for (Project p : myProjects) {
            %>
                <div class="card animate-fade-in">
                    <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 0.5rem;">
                        <h3><%= p.getTitle() %></h3>
                        <span class="status-badge status-<%= p.getStatus().toLowerCase() %>">
                            <%= p.getStatus() %>
                        </span>
                    </div>
                    <div style="font-size: 0.7rem; color: var(--text-muted); margin-bottom: 1rem;"><%= p.getCategory() %> | Deadline: <%= p.getDeadline() %></div>
                    <p style="color: var(--text-muted); margin-bottom: 1.5rem; font-size: 0.9rem;"><%= p.getDescription() %></p>
                    
                    <div style="display: flex; justify-content: space-between; align-items: center; margin-top: auto;">
                        <span style="font-weight: 700; color: var(--primary);">₹<%= p.getBudget() %></span>
                        <div style="display: flex; gap: 0.5rem; flex-wrap: wrap;">
                            <% if ("OPEN".equals(p.getStatus())) { %>
                                <a href="project?action=edit&id=<%= p.getId() %>" class="btn btn-outline btn-sm">Edit</a>
                                <form action="project" method="POST" onsubmit="return confirm('Delete this project?');">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="id" value="<%= p.getId() %>">
                                    <button type="submit" class="btn btn-outline btn-sm" style="color: var(--error);">Delete</button>
                                </form>
                                <a href="bid?action=viewForProject&id=<%= p.getId() %>" class="btn btn-primary btn-sm">View Bids</a>
                            <% } else if ("IN_PROGRESS".equals(p.getStatus()) || "SUBMITTED".equals(p.getStatus())) { %>
                                <form action="project" method="POST" style="display:inline;">
                                    <input type="hidden" name="action" value="updateStatus">
                                    <input type="hidden" name="id" value="<%= p.getId() %>">
                                    <input type="hidden" name="status" value="COMPLETED">
                                    <button type="submit" class="btn btn-primary btn-sm"><%= "SUBMITTED".equals(p.getStatus()) ? "Approve & Complete" : "Mark Completed" %></button>
                                </form>
                                <% if ("SUBMITTED".equals(p.getStatus())) { %>
                                    <div style="font-size: 0.75rem; color: var(--success); margin-top: 0.5rem; font-weight: 600;">Work Submitted!</div>
                                <% } %>
                            <% } else if ("COMPLETED".equals(p.getStatus())) { %>
                                <%
                                    List<Bid> bids = bidDAO.getBidsByProjectId(p.getId());
                                    int freelancerId = 0;
                                    for (Bid b : bids) if ("ACCEPTED".equals(b.getStatus())) freelancerId = b.getFreelancerId();
                                %>
                                <a href="rate_freelancer.jsp?projectId=<%= p.getId() %>&rateeId=<%= freelancerId %>" class="btn btn-outline btn-sm">Rate Freelancer</a>
                            <% } %>
                        </div>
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
