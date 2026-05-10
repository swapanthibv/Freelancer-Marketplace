<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Post Project - Freelancer Marketplace</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body class="dashboard-layout">
    <%@ include file="jsp/sidebar.jspf" %>
    
    <main class="main-content">
        <header style="margin-bottom: 2rem;">
            <h1 class="animate-fade-in">Post a New Project</h1>
            <p style="color: var(--text-muted);">Describe what you need done and get competitive bids.</p>
        </header>

        <div class="glass animate-fade-in" style="max-width: 800px;">
            <form action="project" method="POST">
                <input type="hidden" name="action" value="create">
                
                <div class="form-group">
                    <label>Project Title</label>
                    <input type="text" name="title" required placeholder="e.g. Build a Responsive Portfolio Website">
                </div>
                
                <div class="form-group">
                    <label>Detailed Description</label>
                    <textarea name="description" required rows="6" placeholder="Explain the project requirements, technical stack, and deliverables..."></textarea>
                </div>
                
                <div class="form-group">
                    <label>Budget (₹)</label>
                    <input type="number" name="budget" required min="1" step="0.01" placeholder="0.00">
                </div>

                <div class="form-group">
                    <label>Category</label>
                    <select name="category" required>
                        <option value="Web Development">Web Development</option>
                        <option value="App Development">App Development</option>
                        <option value="Design">Design</option>
                        <option value="Data Science">Data Science</option>
                        <option value="Writing">Writing</option>
                        <option value="Other">Other</option>
                    </select>
                </div>

                <div class="form-group">
                    <label>Deadline</label>
                    <input type="date" name="deadline" id="deadlineInput" required>
                </div>
                <script>
                    document.getElementById('deadlineInput').min = new Date().toISOString().split('T')[0];
                </script>
                
                <div style="display: flex; gap: 1rem; margin-top: 2rem;">
                    <button type="submit" class="btn btn-primary" style="flex: 1;">Post Project</button>
                    <a href="client_dashboard.jsp" class="btn btn-outline" style="flex: 1;">Cancel</a>
                </div>
            </form>
        </div>
    </main>
</body>
</html>
