package com.canteen.servlet;

import com.canteen.dao.MessageDAO;
import com.google.gson.Gson;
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

@WebServlet("/MyMessageServlet")
public class MyMessageServlet extends HttpServlet {
    private MessageDAO msgDAO = new MessageDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");

        // 1. 获取当前登录用户
        HttpSession session = req.getSession(false);
        String username = (session != null) ? (String) session.getAttribute("user") : null;

        if (username == null) {
            resp.getWriter().write("{\"code\":401, \"msg\":\"未登录\"}");
            return;
        }

        // 2. 查询该用户的历史留言
        List<Map<String, Object>> list = msgDAO.listByUsername(username);

        // 3. 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("list", list);
        resp.getWriter().write(new Gson().toJson(result));
    }
}