package com.canteen.servlet;

import com.canteen.dao.MessageDAO;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/LikeServlet")
public class LikeServlet extends HttpServlet {
    private MessageDAO msgDAO = new MessageDAO();
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        boolean ok = msgDAO.like(id);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(ok ? "{\"code\":200}" : "{\"code\":500}");
    }
}