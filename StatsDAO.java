package com.canteen.dao;

import com.canteen.util.DBUtil;
import java.sql.*;
import java.util.*;

public class StatsDAO {

    public static List<Map<String, Object>> getDailyRevenueLast7Days() {
        String sql = "SELECT DATE(created_at) AS dd, SUM(total_amount) AS money " +
                "FROM orders WHERE created_at >= CURDATE()-INTERVAL 7 DAY " +
                "GROUP BY dd ORDER BY dd";
        return queryList(sql);
    }

    public static List<Map<String, Object>> getHourlyOrdersToday() {
        String sql = "SELECT HOUR(created_at) AS hh, COUNT(*) AS cnt " +
                "FROM orders WHERE DATE(created_at) = CURDATE() " +
                "GROUP BY hh ORDER BY hh";
        return queryList(sql);
    }

    public static List<Map<String, Object>> getStallRatings() {
        String sql = "SELECT d.name, AVG(r.rating) AS avgRating " +
                "FROM reviews r JOIN dishes d ON r.dish_id = d.id " +
                "GROUP BY d.name ORDER BY avgRating DESC";
        return queryList(sql);
    }

    private static List<Map<String, Object>> queryList(String sql) {
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> m = new HashMap<>();
                ResultSetMetaData md = rs.getMetaData();
                for (int i = 1; i <= md.getColumnCount(); i++) {
                    m.put(md.getColumnLabel(i), rs.getObject(i));
                }
                list.add(m);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}