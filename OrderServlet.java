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

@WebServlet("/OrderServlet")
public class OrderServlet extends HttpServlet {

    // ========================================================
    // GET: 获取菜单 (修改：显示所有菜品，包括已下架)
    // ========================================================
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConn();

            // 【修改点1】去掉 "WHERE is_available = 1"，这样下架菜品也能查出来
            // 为了用户体验，让上架的排在前面 (ORDER BY is_available DESC)
            String sql = "SELECT * FROM dishes ORDER BY is_available DESC, id ASC";

            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            List<Map<String, Object>> list = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", rs.getInt("id"));
                map.put("name", rs.getString("name"));
                map.put("price", rs.getBigDecimal("price"));
                map.put("image_url", rs.getString("image_url"));
                map.put("description", rs.getString("description"));
                map.put("stock", rs.getInt("stock"));

                // 【关键】把状态传给前端，前端根据这个值判读是否显示“已下架”
                map.put("is_available", rs.getInt("is_available"));
                map.put("is_hot", rs.getInt("is_hot"));

                list.add(map);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("list", list);

            HttpSession session = req.getSession(false);
            result.put("user", (session != null && session.getAttribute("user") != null) ? session.getAttribute("user") : "Guest");

            resp.getWriter().write(new Gson().toJson(result));

        } catch (Exception e) {
            e.printStackTrace();
            resp.getWriter().write("{\"code\":500,\"msg\":\"菜单加载失败\"}");
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    // ========================================================
    // POST: 下单 (修改：增加下架菜品拦截校验)
    // ========================================================
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        HttpSession session = req.getSession();
        String username = (String) session.getAttribute("user");
        if (username == null) {
            resp.getWriter().write("{\"code\":401,\"msg\":\"请先登录\"}");
            return;
        }

        String itemsStr = req.getParameter("items");
        String remark = req.getParameter("remark");
        String method = req.getParameter("method");

        if (remark == null) remark = "";
        if (method == null) method = "校园卡";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConn();
            conn.setAutoCommit(false); // 开启事务

            // 1. 获取用户ID
            int userId = 0;
            ps = conn.prepareStatement("SELECT id FROM users WHERE username = ?");
            ps.setString(1, username);
            rs = ps.executeQuery();
            if (rs.next()) userId = rs.getInt("id");
            rs.close(); ps.close();

            // 2. 解析购物车 & 校验状态 & 扣库存
            String[] items = itemsStr.split(",");
            double totalAmount = 0.0;
            List<Map<String, Object>> cartDetails = new ArrayList<>();

            for (String item : items) {
                String[] parts = item.split(":");
                int dishId = Integer.parseInt(parts[0]);
                int qty = Integer.parseInt(parts[1]);

                // 【修改点2】必须把 is_available 查出来
                // 既然前端能显示下架菜，那就有可能被误点，必须在这里拦截
                ps = conn.prepareStatement("SELECT price, stock, is_available, name FROM dishes WHERE id = ?");
                ps.setInt(1, dishId);
                rs = ps.executeQuery();

                if (rs.next()) {
                    int isAvailable = rs.getInt("is_available");
                    String name = rs.getString("name");

                    // 如果已下架，直接抛异常阻断下单
                    if (isAvailable == 0) {
                        throw new Exception("抱歉，菜品【" + name + "】已下架，无法购买");
                    }

                    double price = rs.getDouble("price");
                    int stock = rs.getInt("stock");

                    if (stock < qty) throw new Exception("菜品【" + name + "】库存不足");

                    totalAmount += (price * qty);

                    Map<String, Object> detail = new HashMap<>();
                    detail.put("dishId", dishId);
                    detail.put("qty", qty);
                    detail.put("price", price);
                    cartDetails.add(detail);

                    // 扣库存
                    PreparedStatement psUpd = conn.prepareStatement("UPDATE dishes SET stock = stock - ? WHERE id = ?");
                    psUpd.setInt(1, qty);
                    psUpd.setInt(2, dishId);
                    psUpd.executeUpdate();
                    psUpd.close();
                }
                rs.close(); ps.close();
            }

            // 3. 插入主订单
            String pickupCode = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            String insertOrder = "INSERT INTO orders (user_id, total_amount, order_status, payment_method, pickup_code, remark) VALUES (?, ?, ?, ?, ?, ?)";
            ps = conn.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, userId);
            ps.setBigDecimal(2, new BigDecimal(totalAmount));
            ps.setString(3, "已支付");
            ps.setString(4, method);
            ps.setString(5, pickupCode);
            ps.setString(6, remark);

            ps.executeUpdate();

            int orderId = 0;
            rs = ps.getGeneratedKeys();
            if (rs.next()) orderId = rs.getInt(1);
            rs.close(); ps.close();

            // 4. 插入订单详情 (保持使用 unit_price)
            String insertItem = "INSERT INTO order_items (order_id, dish_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
            ps = conn.prepareStatement(insertItem);

            for (Map<String, Object> d : cartDetails) {
                ps.setInt(1, orderId);
                ps.setInt(2, (Integer) d.get("dishId"));
                ps.setInt(3, (Integer) d.get("qty"));
                ps.setBigDecimal(4, new BigDecimal((Double) d.get("price")));
                ps.addBatch();
            }
            ps.executeBatch();

            conn.commit(); // 提交事务
            resp.getWriter().write("{\"code\":200,\"msg\":\"下单成功\",\"pickupCode\":\""+pickupCode+"\"}");

        } catch (Exception e) {
            if (conn != null) try { conn.rollback(); } catch (Exception ex) {}
            e.printStackTrace();
            resp.getWriter().write("{\"code\":500,\"msg\":\"下单失败：" + e.getMessage() + "\"}");
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }
}