package com.canteen.dao;

import com.canteen.util.DBUtil;
import java.sql.*;
import java.util.*;

public class ReviewDAO {

    /** 查询待审核列表 (状态 status = 0) */
    public static List<Map<String, Object>> listPending() {
        // 修正1: 字段名改成 id (不是 review_id)
        // 修正2: status = 0 (不是 '待审核')
        String sql = "SELECT r.id, u.username, d.name AS dish_name, r.rating, r.comment, r.created_at " +
                "FROM reviews r " +
                "LEFT JOIN users u ON r.user_id = u.id " +
                "LEFT JOIN dishes d ON r.dish_id = d.id " +
                "WHERE r.status = 0 " +  // 这里必须查 0
                "ORDER BY r.created_at DESC";

        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", rs.getInt("id")); // 前端用 id

                // 防止用户或菜品被删导致报错，做个空值判断
                String uname = rs.getString("username");
                String dname = rs.getString("dish_name");
                m.put("username", uname != null ? uname : "未知用户");
                m.put("dish_name", dname != null ? dname : "未知菜品");

                m.put("rating", rs.getInt("rating"));
                m.put("comment", rs.getString("comment"));
                // 转换时间格式
                Timestamp ts = rs.getTimestamp("created_at");
                m.put("created_at", ts != null ? ts.toString().substring(0, 16) : "");

                list.add(m);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /** 审核操作 (通过=1, 屏蔽=2) */
    public static boolean audit(String id, String action) {
        // 修正3: 写入当数字 1 或 2，而不是字符串
        int status = "passed".equals(action) ? 1 : 2;
        String sql = "UPDATE reviews SET status = ? WHERE id = ?";

        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, status);
            ps.setInt(2, Integer.parseInt(id)); // 确保 id 是数字

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /* ===============  实时统计（新增）  =============== */
    public static Map<String, Long> getStat() {
        String sql = "SELECT " +
                "SUM(CASE WHEN status=0 THEN 1 ELSE 0 END) pending, " +
                "SUM(CASE WHEN status=1 THEN 1 ELSE 0 END) passed, " +
                "SUM(CASE WHEN status=2 THEN 1 ELSE 0 END) shielded, " +
                "SUM(CASE WHEN status=1 THEN 1 ELSE 0 END) total " + // 总评价=已通过
                "FROM reviews";

        Connection c = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Map<String, Long> m = new HashMap<String, Long>();
        try {
            c  = DBUtil.getConn();
            ps = c.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                m.put("pending",  rs.getLong("pending"));
                m.put("passed",   rs.getLong("passed"));
                m.put("shielded", rs.getLong("shielded"));
                m.put("total",    rs.getLong("total"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            // 老版本没有 Map.of，用普通 put
            m.put("pending",  0L);
            m.put("passed",   0L);
            m.put("shielded", 0L);
            m.put("total",    0L);
        } finally {
            // 显式关闭
            if (rs  != null) try { rs.close();  } catch (Exception ignored) {}
            if (ps  != null) try { ps.close();  } catch (Exception ignored) {}
            if (c   != null) try { c.close();   } catch (Exception ignored) {}
        }
        return m;
    }

    /* === 其他为了兼容你之前页面的方法 === */

    // 插入新评价 (保持 status = 0)
    public boolean insertReview(String username, int dishId, int rating, String comment) {
        // 修正4: 显式插入 status = 0
        String sql1 = "INSERT INTO reviews (user_id, dish_id, rating, comment, status, created_at) " +
                "VALUES ((SELECT id FROM users WHERE username=?), ?, ?, ?, 0, NOW())";
        String sql2 = "UPDATE dishes SET review_count = review_count + 1, " +
                "rating = (SELECT AVG(rating) FROM reviews WHERE dish_id = ?) WHERE id = ?";

        try (Connection conn = DBUtil.getConn()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(sql1)) {
                ps1.setString(1, username);
                ps1.setInt(2, dishId);
                ps1.setInt(3, rating);
                ps1.setString(4, comment);
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement(sql2)) {
                ps2.setInt(1, dishId);
                ps2.setInt(2, dishId);
                ps2.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 前台详情页：只显示 已通过(status=1) 的评价
    public List<Map<String, Object>> listByDish(int dishId) {
        String sql = "SELECT u.username, r.rating, r.comment, r.created_at " +
                "FROM reviews r " +
                "JOIN users u ON r.user_id = u.id " +
                "WHERE r.dish_id = ? AND r.status = 1 " +   // ← 只查已通过
                "ORDER BY r.created_at DESC LIMIT 30";

        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConn();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, dishId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> m = new HashMap<String, Object>();
                m.put("username", rs.getString("username"));
                m.put("rating",   rs.getInt("rating"));
                m.put("comment",  rs.getString("comment"));
                Timestamp ts = rs.getTimestamp("created_at");
                m.put("created_at", ts != null ? ts.toString().substring(0, 16) : "");
                list.add(m);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (rs != null) try { rs.close(); } catch (Exception ignored) {}
            if (ps != null) try { ps.close(); } catch (Exception ignored) {}
            if (conn != null) try { conn.close(); } catch (Exception ignored) {}
        }
        return list;
    }
}