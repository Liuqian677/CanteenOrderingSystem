package com.canteen.servlet;

import com.canteen.dao.MessageDAO;
import com.google.gson.Gson;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/MessageListServlet")
public class MessageListServlet extends HttpServlet {
    private MessageDAO msgDAO = new MessageDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");

        // 仅查询"已回复"状态的留言
        List<Map<String, Object>> list = msgDAO.listForUser();

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("list", list);

        resp.getWriter().write(gson.toJson(result));
    }
}