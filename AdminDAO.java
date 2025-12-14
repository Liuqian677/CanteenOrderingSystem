package com.canteen.dao;

import com.canteen.util.DBUtil;
import java.sql.*;

public class AdminDAO {

    /** 返回管理员主键 id，找不到返回 null */
    public Integer check(String username, String password) {
        String sql = "SELECT id FROM admins WHERE username=? AND password=?";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);      // 目前明文，演示用
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
