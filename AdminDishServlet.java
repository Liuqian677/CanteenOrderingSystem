package com.canteen.servlet;

import com.canteen.util.DBUtil;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.*;

/**
 * 菜品管理后台接口
 *
 * 修正记录：
 * 1. 数据库字段 'available' -> 'is_available'
 * 2. 数据库字段 'img_url' -> 'image_url'
 * 3. 优化资源关闭逻辑
 */
@WebServlet("/admin/AdminDishServlet")
public class AdminDishServlet extends HttpServlet {

    /**
     * 处理查询请求：返回菜品列表 JSON
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        Map<String, Object> result = new HashMap<>();

        // 使用 try-with-resources 自动关闭 Connection, PreparedStatement, ResultSet
        try (Connection conn = DBUtil.getConn()) {

            // 修正 SQL：使用正确的列名 is_available 和 image_url
            String sql = "SELECT id, name, price, stock, is_available, ingredients, image_url, description FROM dishes ORDER BY id DESC";

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                List<Map<String, Object>> list = new ArrayList<>();
                while (rs.next()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", rs.getInt("id"));
                    map.put("name", rs.getString("name"));
                    map.put("price", rs.getDouble("price"));
                    map.put("stock", rs.getInt("stock"));

                    // 映射：数据库的 is_available -> 前端的 available
                    map.put("available", rs.getBoolean("is_available"));

                    map.put("ingredients", rs.getString("ingredients"));

                    // 映射：数据库的 image_url -> 前端的 img
                    map.put("img", rs.getString("image_url"));

                    map.put("desc", rs.getString("description"));
                    list.add(map);
                }
                result.put("code", 200);
                result.put("list", list);
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "数据库查询异常：" + e.getMessage());
        }

        resp.getWriter().write(new Gson().toJson(result));
    }

    /**
     * 处理修改请求：新增、改价、改库存、上下架
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String action = req.getParameter("action");
        Map<String, Object> result = new HashMap<>();

        try {
            if (action == null || action.trim().isEmpty()) {
                throw new IllegalArgumentException("缺少 action 参数");
            }

            // 根据动作分发处理
            switch (action) {
                case "add":
                    addDish(req);
                    break;
                case "price":
                    // 修正：传递正确的数据库列名 'price'
                    updateSingleField(req, "price", Double.parseDouble(req.getParameter("price")));
                    break;
                case "stock":
                    // 修正：传递正确的数据库列名 'stock'
                    updateSingleField(req, "stock", Integer.parseInt(req.getParameter("stock")));
                    break;
                case "toggle":
                    toggleShelfStatus(req); // 独立方法处理状态切换
                    break;
                case "updateIngredients":
                    // 修正：传递正确的数据库列名 'ingredients'
                    updateSingleField(req, "ingredients", req.getParameter("ingredients"));
                    break;
                default:
                    result.put("code", 400);
                    result.put("msg", "不支持的操作类型: " + action);
                    resp.getWriter().write(new Gson().toJson(result));
                    return;
            }

            result.put("code", 200);
            result.put("msg", "操作成功");

        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "操作失败: " + e.getMessage());
        }

        resp.getWriter().write(new Gson().toJson(result));
    }

    // ================= 私有业务方法 =================

    /**
     * 新增菜品
     */
    private void addDish(HttpServletRequest req) throws Exception {
        // 修正 SQL：字段名 image_url, is_available, 并补充 created_at
        String sql = "INSERT INTO dishes (name, price, stock, description, image_url, calories, is_available, created_at) VALUES (?, ?, ?, ?, ?, ?, 1, NOW())";

        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, req.getParameter("name"));

            String priceStr = req.getParameter("price");
            ps.setDouble(2, (priceStr != null && !priceStr.isEmpty()) ? Double.parseDouble(priceStr) : 0.0);

            String stockStr = req.getParameter("stock");
            ps.setInt(3, (stockStr != null && !stockStr.isEmpty()) ? Integer.parseInt(stockStr) : 0);

            ps.setString(4, req.getParameter("desc"));
            ps.setString(5, req.getParameter("img")); // 前端传参名为 img

            String cal = req.getParameter("calories");
            ps.setInt(6, (cal != null && !cal.isEmpty()) ? Integer.parseInt(cal) : 0);

            ps.executeUpdate();
        }
    }

    /**
     * 通用单字段更新 (支持数字、字符串)
     * 用于更新 price, stock, ingredients
     */
    private void updateSingleField(HttpServletRequest req, String dbColumnName, Object value) throws Exception {
        String idStr = req.getParameter("id");
        if (idStr == null) throw new IllegalArgumentException("缺少 ID");

        // 注意：虽然允许动态列名，但仅限内部调用的这几个确定的列，防止注入风险
        String sql = "UPDATE dishes SET " + dbColumnName + " = ? WHERE id = ?";

        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, value);
            ps.setInt(2, Integer.parseInt(idStr));
            ps.executeUpdate();
        }
    }

    /**
     * 切换上下架状态
     * 修正核心：使用 is_available 字段
     */
    private void toggleShelfStatus(HttpServletRequest req) throws Exception {
        String idStr = req.getParameter("id");
        if (idStr == null) throw new IllegalArgumentException("缺少 ID");

        // 修正 SQL：针对 is_available 进行取反 (0变1, 1变0)
        // MySQL 中可以使用 !is_available 或者 IF(is_available=1, 0, 1)
        String sql = "UPDATE dishes SET is_available = !is_available WHERE id = ?";

        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(idStr));
            ps.executeUpdate();
        }
    }
}