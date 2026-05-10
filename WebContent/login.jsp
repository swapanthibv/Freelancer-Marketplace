<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Login - Freelancer Marketplace</title>
    <link rel="stylesheet" href="css/style.css">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
</head>
<body class="container" style="display: flex; align-items: center; justify-content: center; min-height: 100vh;">
    <div class="glass animate-fade-in" style="width: 100%; max-width: 400px;">
        <h1 style="margin-bottom: 0.5rem; text-align: center; background: linear-gradient(to right, var(--primary), var(--secondary)); -webkit-background-clip: text; -webkit-text-fill-color: transparent;">Welcome Back</h1>
        <p style="color: var(--text-muted); text-align: center; margin-bottom: 2rem;">Login to your account</p>

        <% if(request.getParameter("error") != null) { %>
            <div style="background: rgba(239, 68, 68, 0.1); color: var(--error); padding: 0.75rem; border-radius: 0.5rem; margin-bottom: 1rem; text-align: center; font-size: 0.875rem;">
                Invalid username or password
            </div>
        <% } %>

        <form action="auth" method="POST">
            <input type="hidden" name="action" value="login">
            <div class="form-group">
                <label>Username</label>
                <input type="text" name="username" required placeholder="Enter your username">
            </div>
            <div class="form-group">
                <label>Password</label>
                <input type="password" name="password" required placeholder="••••••••">
            </div>
            <button type="submit" class="btn btn-primary" style="width: 100%;">Sign In</button>
        </form>

        <p style="margin-top: 1.5rem; text-align: center; font-size: 0.875rem; color: var(--text-muted);">
            Don't have an account? <a href="register.jsp">Register here</a>
        </p>
    </div>
</body>
</html>
