<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Your Profile - Freelancer Marketplace</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body class="dashboard-layout">
    <%@ include file="jsp/sidebar.jspf" %>
    
    <main class="main-content">
        <header style="margin-bottom: 2rem;">
            <h1 class="animate-fade-in">Profile Settings</h1>
        </header>

        <div class="glass" style="max-width: 600px; padding: 2rem;">
            <%
                String success = request.getParameter("success");
                String error = request.getParameter("error");
            %>
            
            <% if ("true".equals(success)) { %>
                <div class="glass" style="background: rgba(46, 213, 115, 0.1); border-color: #2ed573; color: #2ed573; padding: 1rem; margin-bottom: 1.5rem; border-radius: 0.5rem;">
                    Profile updated successfully!
                </div>
            <% } %>

            <% if ("fail".equals(error)) { %>
                <div class="glass" style="background: rgba(255, 71, 87, 0.1); border-color: #ff4757; color: #ff4757; padding: 1rem; margin-bottom: 1.5rem; border-radius: 0.5rem;">
                    Failed to update profile. Please try again.
                </div>
            <% } %>

            <form action="auth?action=updateProfile" method="POST">
                <div class="form-group">
                    <label>Username</label>
                    <input type="text" value="<%= user.getUsername() %>" disabled style="background: rgba(255,255,255,0.05);">
                    <small style="color: var(--text-muted); display: block; margin-top: 0.5rem;">Username cannot be changed.</small>
                </div>
                
                <div class="form-group">
                    <label>Email Address</label>
                    <input type="email" name="email" value="<%= user.getEmail() %>" required placeholder="email@example.com">
                </div>

                <div class="form-group">
                    <label>New Password (leave blank to keep current)</label>
                    <input type="password" name="password" minlength="6" placeholder="Min 6 characters">
                </div>

                <% if ("FREELANCER".equals(user.getRole())) { %>
                <div class="form-group">
                    <label>Your Skills</label>
                    <textarea name="skills" rows="3" placeholder="e.g. Java, XML, UI Design"><%= user.getSkills() != null ? user.getSkills() : "" %></textarea>
                </div>
                <% } else if ("CLIENT".equals(user.getRole())) { %>
                <div class="form-group">
                    <label>Company Information</label>
                    <textarea name="company_info" rows="3" placeholder="Describe your company..."><%= user.getCompanyInfo() != null ? user.getCompanyInfo() : "" %></textarea>
                </div>
                <% } %>

                <div class="form-group">
                    <label>Role</label>
                    <input type="text" value="<%= user.getRole() %>" disabled style="background: rgba(255,255,255,0.05);">
                </div>

                <div class="form-group">
                    <label>Trust Score</label>
                    <div style="font-size: 1.5rem; font-weight: 600; color: var(--primary);">
                        <%= user.getTrustScore() %> / 5.0
                    </div>
                </div>

                <button type="submit" class="btn btn-primary" style="width: 100%; margin-top: 1rem;">Update Profile</button>
            </form>
        </div>
    </main>
</body>
</html>
