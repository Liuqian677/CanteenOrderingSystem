package com.canteen.dao;

import com.canteen.util.DBUtil;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class OrderDAO {

    /**
     * 1. 创建订单 (PlaceOrderServlet 调用)
     */
    public static String createOrder(String username, String[] itemIds) throws SQLException {
        if (itemIds == null || itemIds.length == 0) throw new SQLException("未选择任何菜品");

        // 统计数量
        Map<Integer, Integer> cartMap = new HashMap<>();
        for (String idStr : itemIds) {
            try {
                int id = Integer.parseInt(idStr);
                cartMap.put(id, cartMap.getOrDefault(id, 0) + 1);
            } catch (NumberFormatException e) {
                throw new SQLException("无效ID: " + idStr);
            }
        }

        String code = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConn();
            conn.setAutoCommit(false); // 开启事务

            int userId = getUserId(conn, username);
            if (userId == -1) throw new SQLException("用户不存在");

            // 计算总价
            BigDecimal total = BigDecimal.ZERO;
            try (PreparedStatement psP = conn.prepareStatement("SELECT price FROM dishes WHERE id=?")) {
                for (Map.Entry<Integer, Integer> e : cartMap.entrySet()) {
                    psP.setInt(1, e.getKey());
                    rs = psP.executeQuery();
                    if (rs.next()) {
                        total = total.add(rs.getBigDecimal("price").multiply(BigDecimal.valueOf(e.getValue())));
                    }
                    rs.close();
                }
            }

            // 插入主表
            String sql = "INSERT INTO orders (user_id, total_amount, order_status, payment_method, pickup_code, created_at) VALUES (?,?,?,?,?,?)";
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, userId);
            ps.setBigDecimal(2, total);
            ps.setString(3, "已支付");
            ps.setString(4, "校园卡");
            ps.setString(5, code);
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));

            if (ps.executeUpdate() == 0) throw new SQLException("创建失败");

            int orderId;
            rs = ps.getGeneratedKeys();
            if (rs.next()) orderId = rs.getInt(1);
            else throw new SQLException("无ID生成");

            // 插入详情
            try (PreparedStatement psI = conn.prepareStatement("INSERT INTO order_items (order_id, dish_id, quantity, unit_price) VALUES (?,?,?,?)")) {
                for (Map.Entry<Integer, Integer> e : cartMap.entrySet()) {
                    BigDecimal price = BigDecimal.ZERO;
                    try(PreparedStatement pp = conn.prepareStatement("SELECT price FROM dishes WHERE id=?")){
                        pp.setInt(1,e.getKey());
                        ResultSet rrr = pp.executeQuery();
                        if(rrr.next()) price = rrr.getBigDecimal("price");
                    }
                    psI.setInt(1, orderId);
                    psI.setInt(2, e.getKey());
                    psI.setInt(3, e.getValue());
                    psI.setBigDecimal(4, price);
                    psI.addBatch();
                }
                psI.executeBatch();
            }

            conn.commit();
            return code;
        } catch (Exception e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) {}
            throw new SQLException(e.getMessage());
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 2. 【补回缺失的方法】根据取餐码获取总价 (PlaceOrderServlet 调用)
     */
    public static BigDecimal getTotalByCode(String pickupCode) throws SQLException {
        String sql = "SELECT total_amount FROM orders WHERE pickup_code=?";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pickupCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total_amount");
                }
            }
        }
        return BigDecimal.ZERO;
    }

    /**
     * 3. 用户端查询列表 (MyOrderServlet 调用)
     */
    public List<Map<String, Object>> listByUser(String username) {
        String sql = "SELECT o.id, o.total_amount, o.order_status, o.pickup_code, o.created_at, " +
                "GROUP_CONCAT(CONCAT(d.name,'×',oi.quantity) SEPARATOR ', ') AS items " +
                "FROM orders o " +
                "LEFT JOIN order_items oi ON o.id=oi.order_id " +
                "LEFT JOIN dishes d ON oi.dish_id=d.id " +
                "WHERE o.user_id=(SELECT id FROM users WHERE username=?) " +
                "GROUP BY o.id ORDER BY o.created_at DESC";
        return queryList(sql, username);
    }

    /**
     * 4. 管理端查询列表 (OrderManageServlet 调用)
     */
    public static List<Map<String, Object>> listByStatus(String status) {
        String sql = "SELECT o.id, o.total_amount, o.order_status, o.pickup_code, o.created_at, u.username, " +
                "GROUP_CONCAT(CONCAT(d.name, '×', oi.quantity) SEPARATOR ', ') AS items " +
                "FROM orders o " +
                "JOIN users u ON o.user_id = u.id " +
                "LEFT JOIN order_items oi ON o.id = oi.order_id " +
                "LEFT JOIN dishes d ON oi.dish_id = d.id ";

        if (status != null && !status.trim().isEmpty()) {
            sql += "WHERE o.order_status = ? ";
        }
        sql += "GROUP BY o.id ORDER BY o.created_at DESC";

        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (status != null && !status.trim().isEmpty()) {
                ps.setString(1, status);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", rs.getInt("id"));
                m.put("username", rs.getString("username"));
                m.put("total_amount", rs.getBigDecimal("total_amount"));
                m.put("status", rs.getString("order_status"));
                m.put("pickup_code", rs.getString("pickup_code"));
                m.put("created_at", rs.getTimestamp("created_at").toString().substring(0, 16));
                m.put("items", rs.getString("items"));
                list.add(m);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /** 退款 (重载 String) */
    public static boolean refund(String id) {
        try { return refund(Integer.parseInt(id)); } catch(Exception e){return false;}
    }

    /** 退款 (核心逻辑) */
    public static boolean refund(int orderId) {
        return updateStatus(orderId, "已退款", null);
    }

    /** 取消 */
    public static boolean cancel(String id) {
        String sql = "UPDATE orders SET order_status='已取消' WHERE id=? AND (order_status='待支付' OR order_status='已支付')";
        try (Connection conn = DBUtil.getConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    /** 取餐 */
    public boolean pickup(String code) {
        String sql = "UPDATE orders SET order_status='已完成' WHERE pickup_code=? AND order_status='已支付'";
        try (Connection conn = DBUtil.getConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    /* -------- 内部工具 -------- */

    private List<Map<String, Object>> queryList(String sql, String param) {
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", rs.getInt("id"));
                m.put("total_amount", rs.getBigDecimal("total_amount"));
                m.put("status", rs.getString("order_status"));
                m.put("pickup_code", rs.getString("pickup_code"));
                m.put("created_at", rs.getTimestamp("created_at").toString().substring(0, 16));
                m.put("items", rs.getString("items"));
                list.add(m);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    private static boolean updateStatus(int id, String status, String requiredOldStatus) {
        String sql = "UPDATE orders SET order_status=? WHERE id=?";
        if(requiredOldStatus != null) sql += " AND order_status='" + requiredOldStatus + "'";
        try (Connection conn = DBUtil.getConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    private static int getUserId(Connection conn, String username) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM users WHERE username=?")) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : -1;
        }
    }
}