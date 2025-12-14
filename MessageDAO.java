package com.canteen.dao;

import com.canteen.util.DBUtil;

import java.sql.*;
import java.util.*;

public class MessageDAO {

    // ==================== 1. 查询相关 ====================

    /**
     * 用户端查询：仅返回 "已回复" 状态的留言
     */
    public List<Map<String, Object>> listForUser() {
        String sql = "SELECT m.id, u.username, m.content, m.message_type as type, " +
                "m.created_at as time, m.reply, m.reply_time as replyTime, m.likes " +
                "FROM messages m " +
                "LEFT JOIN users u ON m.user_id = u.id " +
                "WHERE m.status = '已回复' " +
                "ORDER BY m.created_at DESC";
        return queryMessages(sql);
    }

    /**
     * 管理端查询：返回所有状态的留言
     */
    public List<Map<String, Object>> listForAdmin() {
        // 待处理排在最前面
        String sql = "SELECT m.id, u.username, m.content, m.message_type as type, " +
                "m.created_at as time, m.status, m.reply, m.reply_time as replyTime, m.likes " +
                "FROM messages m " +
                "LEFT JOIN users u ON m.user_id = u.id " +
                "ORDER BY CASE WHEN status='待处理' THEN 0 ELSE 1 END, m.created_at DESC";
        return queryMessages(sql);
    }

    // ==================== 2. 修改/操作相关 ====================

    public boolean insert(String username, String content, String type) {
        // 修复：确保插入时带上 likes 默认值，避免部分古老 MySQL 版本报错
        String sql = "INSERT INTO messages(user_id, content, message_type, status, created_at, likes) " +
                "VALUES ((SELECT id FROM users WHERE username=? LIMIT 1), ?, ?, '待处理', NOW(), 0)";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, content);
            ps.setString(3, type);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean reply(int msgId, String replyContent) {
        String sql = "UPDATE messages SET status='已回复', reply=?, reply_time=NOW() WHERE id=?";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, replyContent);
            ps.setInt(2, msgId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean reject(int msgId, String reason) {
        String sql = "UPDATE messages SET status='已拒绝', reply=?, reply_time=NOW() WHERE id=?";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reason);
            ps.setInt(2, msgId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int msgId) {
        String sql = "DELETE FROM messages WHERE id=?";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, msgId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean like(int id) {
        String sql = "UPDATE messages SET likes = likes + 1 WHERE id=?";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ==================== 3. 内部工具方法 (防空指针修复核心) ====================

    private List<Map<String, Object>> queryMessages(String sql) {
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", rs.getInt("id"));
                map.put("username", rs.getString("username"));
                map.put("content", rs.getString("content"));
                map.put("type", rs.getString("type"));

                // 处理时间 (截取 .0 毫秒部分)
                String t = rs.getString("time");
                map.put("time", (t != null && t.length() > 19) ? t.substring(0, 19) : t);

                // 【修复重点】：将可能的 NULL 值转为空字符串 ""
                // 这样前端 JSON 解析时就不会出现 undefined 导致的报错
                String reply = rs.getString("reply");
                map.put("reply", reply == null ? "" : reply);

                String replyTime = rs.getString("replyTime");
                map.put("replyTime", replyTime == null ? "" : (replyTime.length()>19?replyTime.substring(0,19):replyTime));

                // 状态也做防空处理
                String status = "";
                try { status = rs.getString("status"); } catch(Exception e){}
                map.put("status", status == null ? "待处理" : status);

                int likes = 0;
                try { likes = rs.getInt("likes"); } catch(Exception e){}
                map.put("likes", likes);

                list.add(map);
            }
        } catch (Exception e) {
            System.out.println("查询留言时出错：" + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 查询指定用户的留言（包含被拒绝的）
     */
    public List<Map<String, Object>> listByUsername(String username) {
        // 只要是这个用户的，不管什么状态都查出来
        String sql = "SELECT m.id, m.content, m.message_type as type, " +
                "m.created_at as time, m.status, m.reply, m.reply_time as replyTime, m.likes " +
                "FROM messages m " +
                "JOIN users u ON m.user_id = u.id " +
                "WHERE u.username = ? " +
                "ORDER BY m.created_at DESC";

        // 复用之前的通用查询逻辑，避免代码重复
        // 注意：这里借用了 queryMessages 方法，确保你之前的代码里有这个 private 方法
        // 如果你没有提取 queryMessages，请复制 listForAdmin 里的 try-catch 代码块并替换 sql 即可
        return queryMessages(sql, username);
    }

    // 为了配合上面的方法，我们需要一个支持参数的内部查询方法
    // 如果你之前只有无参的 queryMessages，请添加下面这个重载方法：
    private List<Map<String, Object>> queryMessages(String sql, String... params) {
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // 设置参数
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", rs.getInt("id"));
                    map.put("content", rs.getString("content"));
                    map.put("type", rs.getString("type"));

                    String t = rs.getString("time");
                    map.put("time", (t != null && t.length()>19)?t.substring(0,19):t);

                    String reply = rs.getString("reply");
                    map.put("reply", reply == null ? "" : reply);

                    String rt = rs.getString("replyTime");
                    map.put("replyTime", rt == null ? "" : (rt.length()>19?rt.substring(0,19):rt));

                    String status = rs.getString("status");
                    map.put("status", status == null ? "待处理" : status);

                    map.put("likes", rs.getInt("likes"));
                    list.add(map);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}