<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Register - Freelancer Marketplace</title>
    <link rel="stylesheet" href="css/style.css">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
</head>
<body class="container" style="display: flex; align-items: center; justify-content: center; min-height: 100vh;">
    <div class="glass animate-fade-in" style="width: 100%; max-width: 450px;">
        <h1 style="margin-bottom: 0.5rem; text-align: center; background: linear-gradient(to right, var(--primary), var(--secondary)); -webkit-background-clip: text; -webkit-text-fill-color: transparent;">Join Us</h1>
        <p style="color: var(--text-muted); text-align: center; margin-bottom: 2rem;">Create your marketplace account</p>

        <form action="auth" method="POST">
            <input type="hidden" name="action" value="register">
            <div class="form-group">
                <label>Username</label>
                <input type="text" name="username" required minlength="4" placeholder="Pick a unique username (min 4 chars)">
            </div>
            <div class="form-group">
                <label>Email Address</label>
                <input type="email" name="email" required placeholder="email@example.com">
            </div>
            <div class="form-group">
                <label>Password</label>
                <input type="password" name="password" required minlength="6" placeholder="Min 6 characters">
            </div>
            <div class="form-group">
                <label>I am a...</label>
                <select name="role" required>
                    <option value="CLIENT">Client (Looking to hire)</option>
                    <option value="FREELANCER">Freelancer (Looking for work)</option>
                </select>
            </div>
            <button type="submit" class="btn btn-primary" style="width: 100%;">Create Account</button>
        </form>

        <p style="margin-top: 1.5rem; text-align: center; font-size: 0.875rem; color: var(--text-muted);">
            Already have an account? <a href="login.jsp">Sign in</a>
        </p>
    </div>
</body>
</html>
