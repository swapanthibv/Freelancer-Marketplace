package com.marketplace.controller;

import com.marketplace.dao.MessageDAO;
import com.marketplace.model.Message;
import com.marketplace.model.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

public class MessageServlet extends HttpServlet {
    private MessageDAO messageDAO = new MessageDAO();
    private com.marketplace.dao.NotificationDAO notificationDAO = new com.marketplace.dao.NotificationDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        int receiverId = Integer.parseInt(request.getParameter("receiverId"));
        String content = request.getParameter("message");

        Message msg = new Message();
        msg.setSenderId(user.getId());
        msg.setReceiverId(receiverId);
        msg.setMessage(content);

        if (messageDAO.sendMessage(msg)) {
            notificationDAO.addNotification(receiverId, "You have a new message from " + user.getUsername());
            response.sendRedirect("message?receiverId=" + receiverId);
        } else {
            response.sendRedirect("message?receiverId=" + receiverId + "&error=fail");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        int otherUserId = Integer.parseInt(request.getParameter("receiverId"));
        List<Message> chatHistory = messageDAO.getMessagesBetween(user.getId(), otherUserId);
        
        request.setAttribute("chatHistory", chatHistory);
        request.setAttribute("receiverId", otherUserId);
        request.getRequestDispatcher("messages.jsp").forward(request, response);
    }
}
