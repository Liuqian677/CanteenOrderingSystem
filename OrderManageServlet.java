package com.canteen.servlet;

import com.canteen.dao.OrderDAO;
import com.google.gson.Gson;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/admin/OrderManageServlet")
public class OrderManageServlet extends HttpServlet {

    private final Gson gson = new Gson();

    /* ===== 查订单 ===== */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String status = req.getParameter("status");
        List<Map<String, Object>> list = OrderDAO.listByStatus(status);
        resp.setContentType("application/json;charset=UTF-8");

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("list", list);
        resp.getWriter().write(gson.toJson(result));
    }

    /* ===== 退款 / 取消 ===== */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        String action = req.getParameter("action");
        String id   = req.getParameter("id");
        boolean ok  = false;
        try {
            if ("refund".equals(action)) {
                ok = OrderDAO.refund(id);
            } else if ("cancel".equals(action)) {
                ok = OrderDAO.cancel(id);
            }
        } catch (Exception e) {
            // 可替换为日志框架
        }
        resp.getWriter().write(ok ? "{\"code\":200,\"msg\":\"操作成功\"}" : "{\"code\":500,\"msg\":\"操作失败\"}");
    }
}