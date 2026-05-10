package com.marketplace.controller;

import com.marketplace.dao.BidDAO;
import com.marketplace.dao.ProjectDAO;
import com.marketplace.dao.NotificationDAO;
import com.marketplace.model.Bid;
import com.marketplace.model.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

public class BidServlet extends HttpServlet {
    private BidDAO bidDAO = new BidDAO();
    private ProjectDAO projectDAO = new ProjectDAO();
    private NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        String action = request.getParameter("action");

        if ("place".equals(action)) {
            Bid bid = new Bid();
            bid.setProjectId(Integer.parseInt(request.getParameter("projectId")));
            bid.setFreelancerId(user.getId());
            bid.setProposal(request.getParameter("proposal"));
            bid.setAmount(Double.parseDouble(request.getParameter("amount")));
            bid.setTimeline(request.getParameter("timeline"));

            if (bidDAO.placeBid(bid)) {
                // Notify Client
                int clientId = projectDAO.getProjectById(bid.getProjectId()).getClientId();
                notificationDAO.addNotification(clientId, "New bid received for project: " + projectDAO.getProjectById(bid.getProjectId()).getTitle());
                response.sendRedirect("freelancer_dashboard.jsp?msg=bid_placed");
            } else {
                response.sendRedirect("project?action=view&id=" + bid.getProjectId() + "&error=fail");
            }
        } else if ("edit".equals(action)) {
            Bid bid = new Bid();
            bid.setId(Integer.parseInt(request.getParameter("id")));
            bid.setProposal(request.getParameter("proposal"));
            bid.setAmount(Double.parseDouble(request.getParameter("amount")));
            bid.setTimeline(request.getParameter("timeline"));
            
            if (bidDAO.updateBid(bid)) {
                response.sendRedirect("freelancer_dashboard.jsp?msg=bid_updated");
            } else {
                response.sendRedirect("edit_bid.jsp?id=" + bid.getId() + "&error=fail");
            }
        } else if ("delete".equals(action)) {
            int bidId = Integer.parseInt(request.getParameter("id"));
            bidDAO.deleteBid(bidId);
            response.sendRedirect("freelancer_dashboard.jsp?msg=bid_deleted");
        } else if ("handle".equals(action)) {
            int bidId = Integer.parseInt(request.getParameter("bidId"));
            String status = request.getParameter("status"); 
            Bid bid = bidDAO.getBidById(bidId);
            
            if (bid != null) {
                bidDAO.updateBidStatus(bidId, status);
                if ("ACCEPTED".equals(status)) {
                    projectDAO.updateProjectStatus(bid.getProjectId(), "IN_PROGRESS");
                    // Notify Freelancer
                    notificationDAO.addNotification(bid.getFreelancerId(), "Your bid for '" + projectDAO.getProjectById(bid.getProjectId()).getTitle() + "' was ACCEPTED!");
                    
                    // Reject other bids
                    List<Bid> otherBids = bidDAO.getBidsByProjectId(bid.getProjectId());
                    for (Bid b : otherBids) {
                        if (b.getId() != bidId) {
                            bidDAO.updateBidStatus(b.getId(), "REJECTED");
                            notificationDAO.addNotification(b.getFreelancerId(), "Your bid for '" + projectDAO.getProjectById(bid.getProjectId()).getTitle() + "' was REJECTED.");
                        }
                    }
                }
                response.sendRedirect("bid?action=viewForProject&id=" + bid.getProjectId());
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("viewForProject".equals(action)) {
            int projectId = Integer.parseInt(request.getParameter("id"));
            List<Bid> bids = bidDAO.getBidsByProjectId(projectId);
            request.setAttribute("bids", bids);
            request.getRequestDispatcher("view_bids.jsp").forward(request, response);
        } else if ("edit".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Bid bid = bidDAO.getBidById(id);
            request.setAttribute("bid", bid);
            request.getRequestDispatcher("edit_bid.jsp").forward(request, response);
        }
    }
}
