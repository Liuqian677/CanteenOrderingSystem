package com.canteen.servlet;

import com.canteen.dao.DishDAO;
import com.canteen.dao.ReviewDAO;
import com.canteen.dao.TraceabilityDAO; // 引入这个DAO
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/DishDetailServlet")
public class DishDetailServlet extends HttpServlet {

    private DishDAO dishDAO = new DishDAO();
    private ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");

        String idStr = req.getParameter("id");
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd HH:mm:ss").create();
        Map<String, Object> result = new HashMap<>();

        try {
            if (idStr == null || idStr.trim().isEmpty()) {
                result.put("code", 400);
                result.put("msg", "ID参数缺失");
                resp.getWriter().write(gson.toJson(result));
                return;
            }

            int dishId = Integer.parseInt(idStr);

            // 1. 查询菜品基本信息
            Map<String, Object> dish = dishDAO.getDetail(dishId);

            if (dish == null) {
                result.put("code", 404);
                result.put("msg", "未找到该菜品");
            } else {
                // === 核心修复：在此处插入溯源查询逻辑 ===

                // A. 调用 TraceabilityDAO 获取列表
                List<Map<String, String>> traceList = TraceabilityDAO.getTraceListByDish(dishId);

                // B. 将列表放入 dish 对象中，供前端弹窗使用
                dish.put("inspection_list", traceList);

                // C. 计算并拼接“供应溯源”显示的文字
                if (traceList != null && !traceList.isEmpty()) {
                    Set<String> supplierNames = new HashSet<>();
                    for (Map<String, String> item : traceList) {
                        supplierNames.add(item.get("supplier"));
                    }
                    // 拼接成字符串，例如 "鲜优肉类, 绿田蔬菜"
                    dish.put("real_source", String.join(", ", supplierNames));
                } else {
                    // 如果没有数据，保留默认提示
                    dish.put("real_source", "暂无电子溯源记录");
                }

                // 打印日志方便调试
                System.out.println(">>> DishID: " + dishId + " 查到 " + (traceList!=null?traceList.size():0) + " 条溯源记录");

                // 2. 获取评价 (原有逻辑)
                List<Map<String, Object>> reviews = new ArrayList<>();
                try {
                    reviews = reviewDAO.listByDish(dishId);
                } catch (Exception e) {
                    // 忽略评价查询错误
                }

                result.put("code", 200);
                result.put("dish", dish); // 这里面现在包含了 inspection_list 和 real_source
                result.put("reviews", reviews != null ? reviews : new ArrayList<>());
            }

        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "服务器内部错误: " + e.getMessage());
        }

        resp.getWriter().write(gson.toJson(result));
    }
}