<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.marketplace.model.Message, com.marketplace.dao.UserDAO, java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>Messages - Freelancer Marketplace</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body class="dashboard-layout">
    <%@ include file="jsp/sidebar.jspf" %>
    
    <main class="main-content">
        <%
            int receiverId = (Integer) request.getAttribute("receiverId");
            UserDAO userDAO = new UserDAO();
            User otherUser = userDAO.getUserById(receiverId);
            List<Message> chatHistory = (List<Message>) request.getAttribute("chatHistory");
        %>
        
        <header style="margin-bottom: 2rem;">
            <h1 class="animate-fade-in">Chat with <%= otherUser.getUsername() %></h1>
        </header>

        <div class="glass" style="display: flex; flex-direction: column; height: 60vh; padding: 0;">
            <div id="chat-window" style="flex: 1; overflow-y: auto; padding: 1.5rem; display: flex; flex-direction: column; gap: 1rem;">
                <%
                    if (chatHistory != null) {
                        for (Message m : chatHistory) {
                            boolean isMine = (m.getSenderId() == user.getId());
                %>
                    <div style="max-width: 70%; padding: 0.75rem 1rem; border-radius: 1rem; 
                        <%= isMine ? "align-self: flex-end; background: var(--primary); color: white; border-bottom-right-radius: 0.25rem;" : 
                                     "align-self: flex-start; background: var(--surface); border: 1px solid var(--border); border-bottom-left-radius: 0.25rem;" %>">
                        <p><%= m.getMessage() %></p>
                        <span style="font-size: 0.7rem; opacity: 0.7; display: block; margin-top: 0.25rem;"><%= m.getTimestamp() %></span>
                    </div>
                <%
                        }
                    }
                %>
            </div>

            <div style="padding: 1.5rem; border-top: 1px solid var(--border); background: var(--surface);">
                <form action="message" method="POST" style="display: flex; gap: 1rem;">
                    <input type="hidden" name="receiverId" value="<%= receiverId %>">
                    <input type="text" name="message" required placeholder="Type your message..." style="flex: 1;">
                    <button type="submit" class="btn btn-primary">Send</button>
                </form>
            </div>
        </div>
    </main>

    <script>
        // Scroll to bottom of chat window
        const chatWindow = document.getElementById('chat-window');
        chatWindow.scrollTop = chatWindow.scrollHeight;
    </script>
</body>
</html>
