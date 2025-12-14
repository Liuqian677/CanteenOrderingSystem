package com.canteen.dao;

import com.canteen.util.DBUtil;
import java.sql.*;

public class UserDAO {

    /** 插入用户，成功返回 true，用户名重复或异常返回 false */
    public boolean insertUser(String username, String md5Pwd, String phone) {
        String sql = "INSERT INTO users(username, password, phone) VALUES (?,?,?)";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, md5Pwd);
            ps.setString(3, phone);
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            // 用户名唯一索引冲突
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    /** 明文校验用户是否存在 */
    public boolean checkUser(String username, String password) {
        String sql = "SELECT 1 FROM users WHERE username=? AND password=? LIMIT 1";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();   // 有行即存在
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public static int getUserIdByName(String username) {
        String sql = "SELECT id FROM users WHERE username=? LIMIT 1";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }
}
