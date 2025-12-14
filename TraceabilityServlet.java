package com.canteen.servlet;

import com.canteen.dao.TraceabilityDAO;
import com.google.gson.Gson;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/TraceabilityServlet")
public class TraceabilityServlet extends HttpServlet {

    // GET: 获取所有供应商列表
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        try {
            // 调用修复后的 DAO
            List<Map<String, Object>> list = TraceabilityDAO.listAllSuppliers();

            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("msg", "success");
            result.put("list", list);

            resp.getWriter().write(new Gson().toJson(result));

        } catch (Exception e) {
            e.printStackTrace();
            resp.getWriter().write("{\"code\":500, \"msg\":\"服务器内部错误\"}");
        }
    }

    // POST: 新增供应商 或 绑定溯源
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String action = req.getParameter("action");

        if ("addSupplier".equals(action)) {
            addSupplier(req, resp);
        } else if ("addTrace".equals(action)) {
            addTrace(req, resp);
        } else {
            resp.getWriter().write("{\"code\":400,\"msg\":\"Unknown action\"}");
        }
    }

    private void addSupplier(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String name = req.getParameter("name");
        String cert = req.getParameter("certificate");
        String contact = req.getParameter("contact");
        String phone = req.getParameter("phone");

        boolean success = TraceabilityDAO.addSupplier(name, cert, contact, phone);
        writeResult(resp, success, "添加供应商");
    }

    private void addTrace(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            int dishId = Integer.parseInt(req.getParameter("dishId"));
            int supplierId = Integer.parseInt(req.getParameter("supplierId"));
            // 这里将前端传来的字符串日期转为 SQL Date
            Date purchase = Date.valueOf(req.getParameter("purchase"));
            String report = req.getParameter("report");

            boolean success = TraceabilityDAO.addTrace(dishId, supplierId, purchase, report);
            writeResult(resp, success, "绑定溯源");

        } catch (Exception e) {
            e.printStackTrace();
            resp.getWriter().write("{\"code\":400,\"msg\":\"参数错误\"}");
        }
    }

    private void writeResult(HttpServletResponse resp, boolean success, String opName) throws IOException {
        Map<String, Object> map = new HashMap<>();
        map.put("code", success ? 200 : 500);
        map.put("msg", opName + (success ? "成功" : "失败"));
        resp.getWriter().write(new Gson().toJson(map));
    }
}