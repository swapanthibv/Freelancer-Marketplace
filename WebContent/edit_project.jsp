<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.marketplace.model.Project" %>
<!DOCTYPE html>
<html>
<head>
    <title>Edit Project - Freelancer Marketplace</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body class="dashboard-layout">
    <%@ include file="jsp/sidebar.jspf" %>
    
    <main class="main-content">
        <%
            Project p = (Project) request.getAttribute("project");
        %>
        <header style="margin-bottom: 2rem;">
            <h1 class="animate-fade-in">Edit Project</h1>
            <p style="color: var(--text-muted);">Update your project details.</p>
        </header>

        <div class="glass animate-fade-in" style="max-width: 800px;">
            <form action="project" method="POST">
                <input type="hidden" name="action" value="edit">
                <input type="hidden" name="id" value="<%= p.getId() %>">
                
                <div class="form-group">
                    <label>Project Title</label>
                    <input type="text" name="title" value="<%= p.getTitle() %>" required>
                </div>
                
                <div class="form-group">
                    <label>Detailed Description</label>
                    <textarea name="description" required rows="6"><%= p.getDescription() %></textarea>
                </div>
                
                <div class="form-group">
                    <label>Budget (₹)</label>
                    <input type="number" name="budget" value="<%= p.getBudget() %>" required min="1" step="0.01">
                </div>

                <div class="form-group">
                    <label>Category</label>
                    <select name="category" required>
                        <option value="Web Development" <%= "Web Development".equals(p.getCategory()) ? "selected" : "" %>>Web Development</option>
                        <option value="App Development" <%= "App Development".equals(p.getCategory()) ? "selected" : "" %>>App Development</option>
                        <option value="Design" <%= "Design".equals(p.getCategory()) ? "selected" : "" %>>Design</option>
                        <option value="Data Science" <%= "Data Science".equals(p.getCategory()) ? "selected" : "" %>>Data Science</option>
                        <option value="Writing" <%= "Writing".equals(p.getCategory()) ? "selected" : "" %>>Writing</option>
                        <option value="Other" <%= "Other".equals(p.getCategory()) ? "selected" : "" %>>Other</option>
                    </select>
                </div>

                <div class="form-group">
                    <label>Deadline</label>
                    <input type="date" name="deadline" id="deadlineInput" value="<%= p.getDeadline() %>" required>
                </div>
                <script>
                    document.getElementById('deadlineInput').min = new Date().toISOString().split('T')[0];
                </script>
                
                <div style="display: flex; gap: 1rem; margin-top: 2rem;">
                    <button type="submit" class="btn btn-primary" style="flex: 1;">Update Project</button>
                    <a href="client_dashboard.jsp" class="btn btn-outline" style="flex: 1;">Cancel</a>
                </div>
            </form>
        </div>
    </main>
</body>
</html>
