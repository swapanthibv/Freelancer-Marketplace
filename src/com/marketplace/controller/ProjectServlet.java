package com.marketplace.controller;

import com.marketplace.dao.ProjectDAO;
import com.marketplace.dao.NotificationDAO;
import com.marketplace.dao.BidDAO;
import com.marketplace.model.Project;
import com.marketplace.model.User;
import com.marketplace.model.Bid;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

public class ProjectServlet extends HttpServlet {
    private ProjectDAO projectDAO = new ProjectDAO();
    private NotificationDAO notificationDAO = new NotificationDAO();
    private BidDAO bidDAO = new BidDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        String action = request.getParameter("action");

        if ("create".equals(action)) {
            Project project = new Project();
            project.setClientId(user.getId());
            project.setTitle(request.getParameter("title"));
            project.setDescription(request.getParameter("description"));
            project.setBudget(Double.parseDouble(request.getParameter("budget")));
            project.setCategory(request.getParameter("category"));
            String deadline = request.getParameter("deadline");
            if (deadline == null || java.time.LocalDate.parse(deadline).isBefore(java.time.LocalDate.now())) {
                response.sendRedirect("post_project.jsp?error=invalid_date");
                return;
            }
            project.setDeadline(deadline);
            
            if (projectDAO.createProject(project)) {
                response.sendRedirect("client_dashboard.jsp?msg=project_created");
            } else {
                response.sendRedirect("post_project.jsp?error=fail");
            }
        } else if ("edit".equals(action)) {
            Project project = new Project();
            project.setId(Integer.parseInt(request.getParameter("id")));
            project.setTitle(request.getParameter("title"));
            project.setDescription(request.getParameter("description"));
            project.setBudget(Double.parseDouble(request.getParameter("budget")));
            project.setCategory(request.getParameter("category"));
            String deadline = request.getParameter("deadline");
            if (deadline == null || java.time.LocalDate.parse(deadline).isBefore(java.time.LocalDate.now())) {
                response.sendRedirect("edit_project.jsp?id=" + project.getId() + "&error=invalid_date");
                return;
            }
            project.setDeadline(deadline);
            
            if (projectDAO.updateProject(project)) {
                response.sendRedirect("client_dashboard.jsp?msg=updated");
            } else {
                response.sendRedirect("edit_project.jsp?id=" + project.getId() + "&error=fail");
            }
        } else if ("delete".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            projectDAO.deleteProject(id);
            response.sendRedirect("client_dashboard.jsp?msg=deleted");
        } else if ("updateStatus".equals(action)) {
            int projectId = Integer.parseInt(request.getParameter("id"));
            String status = request.getParameter("status");
            Project p = projectDAO.getProjectById(projectId);
            projectDAO.updateProjectStatus(projectId, status);
            
            if ("SUBMITTED".equals(status)) {
                notificationDAO.addNotification(p.getClientId(), "Freelancer has submitted work for project '" + p.getTitle() + "'. Please review and complete!");
            } else if ("COMPLETED".equals(status)) {
                List<Bid> bids = bidDAO.getBidsByProjectId(projectId);
                for (Bid b : bids) {
                    if ("ACCEPTED".equals(b.getStatus())) {
                        notificationDAO.addNotification(b.getFreelancerId(), "Project '" + p.getTitle() + "' has been marked as COMPLETED. Please rate the client!");
                    }
                }
            }
            
            if ("FREELANCER".equals(user.getRole())) {
                response.sendRedirect("freelancer_dashboard.jsp?msg=submitted");
            } else {
                response.sendRedirect("client_dashboard.jsp?msg=status_updated");
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("listOpen".equals(action)) {
            String keyword = request.getParameter("keyword");
            String category = request.getParameter("category");
            String minBudgetStr = request.getParameter("minBudget");
            Double minBudget = (minBudgetStr != null && !minBudgetStr.isEmpty()) ? Double.parseDouble(minBudgetStr) : null;

            List<Project> projects = projectDAO.searchProjects(keyword, category, minBudget);
            request.setAttribute("projects", projects);
            request.getRequestDispatcher("browse_projects.jsp").forward(request, response);
        } else if ("view".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Project project = projectDAO.getProjectById(id);
            request.setAttribute("project", project);
            request.getRequestDispatcher("project_details.jsp").forward(request, response);
        } else if ("edit".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Project project = projectDAO.getProjectById(id);
            request.setAttribute("project", project);
            request.getRequestDispatcher("edit_project.jsp").forward(request, response);
        }
    }
}
