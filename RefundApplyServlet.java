package com.canteen.servlet;

import com.canteen.dao.RefundDAO;
import com.canteen.dao.UserDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/RefundApplyServlet")
public class RefundApplyServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        HttpSession session = req.getSession(false);
        String user = (session == null) ? null : (String) session.getAttribute("user");
        if (user == null) {
            resp.getWriter().write("{\"code\":401,\"msg\":\"未登录\"}");
            return;
        }

        String orderId = req.getParameter("orderId");
        String reason  = req.getParameter("reason");
        if (orderId == null || reason == null || reason.trim().isEmpty()) {
            resp.getWriter().write("{\"code\":400,\"msg\":\"参数缺失\"}");
            return;
        }

        int userId = UserDAO.getUserIdByName(user); // 下面给出工具方法
        boolean ok = RefundDAO.apply(orderId, userId, reason.trim());
        resp.getWriter().write(ok ? "{\"code\":200,\"msg\":\"已提交，请等待审核\"}" : "{\"code\":500,\"msg\":\"提交失败\"}");
    }
}