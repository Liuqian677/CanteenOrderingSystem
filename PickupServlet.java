package com.canteen.servlet;

import com.canteen.dao.OrderDAO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/PickupServlet")
public class PickupServlet extends HttpServlet {
    private OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String code = req.getParameter("code");
        if (code == null || code.trim().isEmpty()) {
            resp.getWriter().write("{\"code\":400,\"msg\":\"取餐码为空\"}");
            return;
        }
        boolean ok = orderDAO.pickup(code);
        resp.getWriter().write(ok ? "{\"code\":200,\"msg\":\"取餐成功\"}" : "{\"code\":500,\"msg\":\"取餐失败\"}");
    }
}