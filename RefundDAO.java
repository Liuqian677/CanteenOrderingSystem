package com.canteen.dao;

import com.canteen.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RefundDAO {

    /* 提交申请 */
    public static boolean apply(String orderId, int userId, String reason) {
        // 建议这里同时也把订单状态改为 '退款审核中'，防止用户重复申请或误操作
        String sql = "INSERT INTO refund_applications(order_id,user_id,reason,status,apply_time) VALUES (?,?,?, '待审核', NOW())";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            ps.setInt(2, userId);
            ps.setString(3, reason);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /* 管理端：待审核列表 */
    public static List<Map<String, Object>> listPending() {
        String sql = "SELECT r.id,r.order_id,u.username,r.reason,r.apply_time " +
                "FROM refund_applications r JOIN users u ON r.user_id=u.id " +
                "WHERE r.status='待审核' ORDER BY r.apply_time DESC";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", rs.getInt("id"));
                m.put("orderId", rs.getString("order_id"));
                m.put("username", rs.getString("username"));
                m.put("reason", rs.getString("reason"));
                m.put("applyTime", rs.getTimestamp("apply_time").toString().substring(0, 16));
                list.add(m);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /* 审核 (已修复) */
    public static boolean audit(int refundId, String status, String remark) {
        Connection conn = null;
        PreparedStatement psGetOrder = null;
        PreparedStatement psAudit = null;
        PreparedStatement psUpdateOrder = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConn();
            conn.setAutoCommit(false); // 开启事务

            // 1. 获取关联的 Order ID
            String sqlGetOrder = "SELECT order_id FROM refund_applications WHERE id=?";
            psGetOrder = conn.prepareStatement(sqlGetOrder);
            psGetOrder.setInt(1, refundId);
            rs = psGetOrder.executeQuery();

            int orderId = 0;
            if (rs.next()) {
                orderId = rs.getInt("order_id");
            } else {
                return false; // 找不到记录
            }

            // 2. 更新审核表
            String sqlAudit = "UPDATE refund_applications SET status=?, audit_time=NOW(), audit_remark=? WHERE id=?";
            psAudit = conn.prepareStatement(sqlAudit);
            psAudit.setString(1, status);
            psAudit.setString(2, remark);
            psAudit.setInt(3, refundId);
            int rows = psAudit.executeUpdate();
            if (rows <= 0) throw new SQLException("审核更新失败");

            // 3. 如果通过，更新主订单表状态
            if ("已通过".equals(status) || "1".equals(status)) {
                String sqlOrder = "UPDATE orders SET order_status='已退款' WHERE id=?";
                psUpdateOrder = conn.prepareStatement(sqlOrder);
                psUpdateOrder.setInt(1, orderId);
                psUpdateOrder.executeUpdate();
            }

            conn.commit(); // 提交
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return false;
        } finally {
            DBUtil.close(null, psUpdateOrder, null);
            DBUtil.close(null, psAudit, null);
            DBUtil.close(rs, psGetOrder, conn);
        }
    }
}