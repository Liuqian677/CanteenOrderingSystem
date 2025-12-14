package com.canteen.dao;

import com.canteen.util.DBUtil;
import java.sql.*;
import java.util.*;

public class DishDAO {

    public Map<String, Object> getDetail(int id) {
        Map<String, Object> map = null;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConn();

            // --- 第一步：查菜品主表 ---
            String sqlDish = "SELECT * FROM dishes WHERE id = ?";
            ps = conn.prepareStatement(sqlDish);
            ps.setInt(1, id);
            rs = ps.executeQuery();

            if (rs.next()) {
                map = new HashMap<>();
                map.put("id", rs.getInt("id"));
                map.put("name", rs.getString("name"));
                map.put("price", rs.getBigDecimal("price"));
                map.put("description", rs.getString("description"));
                map.put("calories", rs.getInt("calories"));
                map.put("image_url", rs.getString("image_url"));
                map.put("ingredients", rs.getString("ingredients"));
                map.put("rating", rs.getDouble("rating"));
                map.put("review_count", rs.getInt("review_count"));
            }
            // 关键：先关闭上一个查询资源，防止数据库锁或者游标冲突导致查不到第二步的数据
            DBUtil.close(rs, ps, null);

            if (map != null) {
                // --- 第二步：连表查询 溯源表 + 供应商表 ---
                // 只要你的 traceability 表里有 supplier_id，就能查出供应商名字！
                String sqlTrace = "SELECT t.purchase_time, t.inspection_report, s.name AS supplier_name " +
                        "FROM traceability t " +
                        "LEFT JOIN suppliers s ON t.supplier_id = s.supplier_id " +
                        "WHERE t.dish_id = ?";

                ps = conn.prepareStatement(sqlTrace);
                ps.setInt(1, id);
                rs = ps.executeQuery();

                List<Map<String, String>> reportList = new ArrayList<>();
                Set<String> supplierNames = new HashSet<>(); // 用来收集供应商名字（去重）

                while (rs.next()) {
                    Map<String, String> item = new HashMap<>();
                    item.put("date", rs.getString("purchase_time"));
                    item.put("content", rs.getString("inspection_report"));

                    String sName = rs.getString("supplier_name");
                    if(sName == null) sName = "未知供应商";
                    item.put("supplier", sName);

                    reportList.add(item);
                    supplierNames.add(sName);
                }

                // Put 进结果
                map.put("inspection_list", reportList);

                // 【修复溯源信息显示】
                // 如果查到了供应商，就用供应商名字拼接（比如：鲜优肉类供应链, 绿田蔬菜配送）
                // 如果没查到，才显示原来的 source_info
                if (!supplierNames.isEmpty()) {
                    map.put("real_source", String.join(", ", supplierNames));
                } else {
                    map.put("real_source", "暂无具体供应信息");
                }

                System.out.println(">>> [DAO] 查到 " + reportList.size() + " 条溯源记录，供应商: " + map.get("real_source"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return map;
    }
}