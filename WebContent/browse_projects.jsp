<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.marketplace.model.Project, java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>Browse Projects - Freelancer Marketplace</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body class="dashboard-layout">
    <%@ include file="jsp/sidebar.jspf" %>
    
    <main class="main-content">
        <header style="margin-bottom: 2rem;">
            <h1 class="animate-fade-in">Available Projects</h1>
            <p style="color: var(--text-muted);">Find the perfect project for your skills.</p>
        </header>

        <section class="glass" style="margin-bottom: 2rem; padding: 1.5rem;">
            <form action="project" method="GET" style="display: flex; gap: 1rem; flex-wrap: wrap;">
                <input type="hidden" name="action" value="listOpen">
                <input type="text" name="keyword" placeholder="Search projects..." style="flex: 2; min-width: 200px;">
                <select name="category" style="flex: 1; min-width: 150px;">
                    <option value="">All Categories</option>
                    <option value="Web Development">Web Development</option>
                    <option value="App Development">App Development</option>
                    <option value="Design">Design</option>
                    <option value="Data Science">Data Science</option>
                    <option value="Writing">Writing</option>
                </select>
                <input type="number" name="minBudget" placeholder="Min Budget (₹)" style="flex: 1; min-width: 120px;">
                <button type="submit" class="btn btn-primary">Search</button>
            </form>
        </section>

        <div class="projects-grid">
            <%
                List<Project> projects = (List<Project>) request.getAttribute("projects");
                if (projects == null || projects.isEmpty()) {
            %>
                <div class="glass" style="text-align: center; padding: 4rem;">
                    <p style="color: var(--text-muted);">No open projects at the moment. Check back later!</p>
                </div>
            <%
                } else {
                    for (Project p : projects) {
            %>
                <div class="card animate-fade-in">
                    <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 1rem;">
                        <h3><%= p.getTitle() %></h3>
                        <span class="status-badge status-open">OPEN</span>
                    </div>
                    <div style="display: flex; gap: 0.5rem; margin-bottom: 1rem;">
                        <span style="font-size: 0.75rem; padding: 0.25rem 0.5rem; background: var(--surface); border-radius: 1rem; border: 1px solid var(--border);"><%= p.getCategory() %></span>
                        <span style="font-size: 0.75rem; color: var(--text-muted);"><%= p.getDeadline() %></span>
                    </div>
                    <p style="color: var(--text-muted); margin-bottom: 1.5rem;"><%= p.getDescription() %></p>
                    <div style="display: flex; justify-content: space-between; align-items: center;">
                        <span style="font-weight: 700; color: var(--success);">₹<%= p.getBudget() %></span>
                        <a href="project?action=view&id=<%= p.getId() %>" class="btn btn-primary" style="font-size: 0.8rem; padding: 0.5rem 1rem;">View Details & Bid</a>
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
