package com.canteen.servlet;

import com.canteen.dao.MessageDAO;
import com.google.gson.Gson; // 确确保你引入了 Gson 包，如果没有请告知
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/AdminMessageServlet")
public class AdminMessageServlet extends HttpServlet {

    private MessageDAO msgDAO = new MessageDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 设置编码，防止乱码
        resp.setContentType("application/json;charset=UTF-8");
        req.setCharacterEncoding("UTF-8");

        // 1. 检查管理员权限 (根据你的逻辑，如果Session里没adminName则拦截)
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("adminName") == null) {
            resp.getWriter().write("{\"code\":401, \"msg\":\"未登录管理员\"}");
            return;
        }

        // 2. 获取数据
        List<Map<String, Object>> list = msgDAO.listForAdmin();

        // 3. 封装成前端需要的 JSON 格式 { code: 200, list: [...] }
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("msg", "success");
        result.put("list", list);

        // 4. 输出 JSON
        resp.getWriter().write(new Gson().toJson(result));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String action = req.getParameter("action");
        String idStr = req.getParameter("id");
        int id = Integer.parseInt(idStr);
        boolean success = false;

        if ("reply".equals(action)) {
            String content = req.getParameter("reply");
            success = msgDAO.reply(id, content);
        } else if ("reject".equals(action)) {
            // 拒绝逻辑，通常拒绝也可以用 reply 字段存储拒绝原因
            String reason = req.getParameter("reply");
            success = msgDAO.reject(id, reason);
        } else if ("delete".equals(action)) {
            success = msgDAO.delete(id);
        }

        if (success) {
            resp.getWriter().write("{\"code\":200, \"msg\":\"操作成功\"}");
        } else {
            resp.getWriter().write("{\"code\":500, \"msg\":\"操作失败\"}");
        }
    }
}