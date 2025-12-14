package com.canteen.servlet;

import com.canteen.util.DBUtil;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

@WebServlet("/MyOrderServlet")
public class MyOrderServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        HttpSession session = req.getSession(false);
        String username = (session == null) ? null : (String) session.getAttribute("user");
        if (username == null) {
            resp.getWriter().write("{\"code\":401,\"msg\":\"未登录\"}");
            return;
        }

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConn();

            // 1. 查用户ID
            int userId = 0;
            ps = conn.prepareStatement("SELECT id FROM users WHERE username = ?");
            ps.setString(1, username);
            rs = ps.executeQuery();
            if (rs.next()) userId = rs.getInt("id");
            rs.close(); ps.close();

            // 2. 查订单主表
            String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();

            List<Map<String, Object>> list = new ArrayList<>();

            // 遍历每一个订单
            while (rs.next()) {
                Map<String, Object> order = new HashMap<>();
                int orderId = rs.getInt("id");

                order.put("id", orderId);
                order.put("pickup_code", rs.getString("pickup_code"));
                order.put("total_amount", rs.getBigDecimal("total_amount"));
                order.put("status", rs.getString("order_status"));
                order.put("created_at", rs.getString("created_at"));
                order.put("remark", rs.getString("remark")); // 【读取备注】

                // 3. 【核心】嵌套查询：查这个订单买了什么菜
                List<String> dishDetails = new ArrayList<>();
                String itemSql = "SELECT d.name, oi.quantity FROM order_items oi JOIN dishes d ON oi.dish_id = d.id WHERE oi.order_id = ?";
                PreparedStatement psItem = conn.prepareStatement(itemSql);
                psItem.setInt(1, orderId);
                ResultSet rsItem = psItem.executeQuery();

                while(rsItem.next()) {
                    // 拼装成 "宫保鸡丁 x1"
                    dishDetails.add(rsItem.getString("name") + " x" + rsItem.getInt("quantity"));
                }
                rsItem.close(); psItem.close();

                order.put("items", dishDetails); // 【放入菜品列表】
                list.add(order);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("list", list);

            resp.getWriter().write(new Gson().toJson(result));

        } catch (Exception e) {
            e.printStackTrace();
            resp.getWriter().write("{\"code\":500,\"msg\":\"查询失败\"}");
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }
}