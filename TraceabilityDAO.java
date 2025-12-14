package com.canteen.dao;

import com.canteen.util.DBUtil;
import java.sql.*;
import java.sql.Date;
import java.util.*;

public class TraceabilityDAO {

    /* ======== 供应商管理 (保持不变) ======== */
    public static boolean addSupplier(String name, String cert, String contact, String phone) {
        String sql = "INSERT INTO suppliers(name, certificate_no, contact, phone) VALUES (?,?,?,?)";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, cert);
            ps.setString(3, contact);
            ps.setString(4, phone);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<Map<String, Object>> listAllSuppliers() {
        String sql = "SELECT * FROM suppliers ORDER BY supplier_id DESC";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> m = new HashMap<>();
                m.put("supplier_id", rs.getInt("supplier_id"));
                m.put("name", rs.getString("name"));
                m.put("certificate_no", rs.getString("certificate_no"));
                m.put("contact", rs.getString("contact"));
                m.put("phone", rs.getString("phone"));
                list.add(m);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /* ======== 溯源管理 ======== */
    public static boolean addTrace(int dishId, int supplierId, Date purchase, String report) {
        String sql = "INSERT INTO traceability(dish_id, supplier_id, purchase_time, inspection_report) VALUES (?,?,?,?)";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, dishId);
            ps.setInt(2, supplierId);
            ps.setDate(3, purchase);
            ps.setString(4, report);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 【核心修复方法】
     * 查询某菜品的所有溯源记录（连表查询 Suppliers）
     * 返回 List，供 DishDetailServlet 调用
     */
    public static List<Map<String, String>> getTraceListByDish(int dishId) {
        List<Map<String, String>> list = new ArrayList<>();
        // 连表查询：traceability + suppliers
        String sql = "SELECT s.name AS supplier_name, t.purchase_time, t.inspection_report " +
                "FROM traceability t " +
                "LEFT JOIN suppliers s ON t.supplier_id = s.supplier_id " +
                "WHERE t.dish_id = ? " +
                "ORDER BY t.purchase_time DESC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConn();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, dishId);
            rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, String> m = new HashMap<>();
                // 1. 转换日期格式
                m.put("date", rs.getString("purchase_time"));

                // 2. 获取供应商名字 (如果为空显示未知)
                String sName = rs.getString("supplier_name");
                m.put("supplier", sName != null ? sName : "未知供应商");

                // 3. 质检内容
                m.put("content", rs.getString("inspection_report"));

                list.add(m);
            }
        } catch (Exception e) {
            System.err.println(">>> 查询溯源信息失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return list;
    }
}