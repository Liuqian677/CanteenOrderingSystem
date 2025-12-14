package com.canteen.servlet;

import com.canteen.dao.MessageDAO;
import com.canteen.filter.SensitiveFilter; // 引入敏感词过滤
import com.google.gson.Gson;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/MessageServlet")
public class MessageServlet extends HttpServlet {
    private MessageDAO msgDAO = new MessageDAO();
    private Gson gson = new Gson(); // Gson 实例

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        // 结果响应模板
        Map<String, Object> result = new HashMap<>();

        // 1. 检查登录状态
        HttpSession session = req.getSession(false);
        String username = (session == null) ? null : (String) session.getAttribute("user");
        if (username == null) {
            result.put("code", 401);
            result.put("msg", "请先登录");
            resp.getWriter().write(gson.toJson(result));
            return;
        }

        // 2. 获取参数
        String content = req.getParameter("content");
        String type = req.getParameter("type");

        // 3. 基础校验
        if (content == null || content.trim().isEmpty()) {
            result.put("code", 400);
            result.put("msg", "内容不能为空");
            resp.getWriter().write(gson.toJson(result));
            return;
        }

        // 4. 敏感词过滤 (核心)
        if (SensitiveFilter.hit(content)) {
            result.put("code", 403);
            result.put("msg", "内容包含敏感词汇，无法提交");
            resp.getWriter().write(gson.toJson(result));
            return; // 直接拦截，不写入数据库
        }

        // 5. 提交数据库 (状态默认"待处理")
        boolean ok = msgDAO.insert(username, content.trim(), type);

        if (ok) {
            result.put("code", 200);
            result.put("msg", "留言已提交，等待管理员审核");
        } else {
            result.put("code", 500);
            result.put("msg", "系统繁忙，提交失败");
        }

        resp.getWriter().write(gson.toJson(result));
    }
}