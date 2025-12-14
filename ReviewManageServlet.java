package com.canteen.servlet;

import com.canteen.dao.ReviewDAO;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/admin/ReviewManageServlet")
public class ReviewManageServlet extends HttpServlet {

    private final Gson gson = new Gson();


    /* ===== 待审核列表 ===== */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<Map<String, Object>> list = ReviewDAO.listPending(); // 下面给出 DAO 方法
        resp.setContentType("application/json;charset=UTF-8");
        Map<String, Long> stat = ReviewDAO.getStat();

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("list", list);
        result.put("stat", stat);
        resp.getWriter().write(gson.toJson(result));
    }

    /* ===== 审核操作 ===== */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        String action = req.getParameter("action"); // passed / shield
        String id     = req.getParameter("id");
        boolean ok    = ReviewDAO.audit(id, action); // 下面给出 DAO 方法
        resp.getWriter().write(ok ? "{\"code\":200,\"msg\":\"操作成功\"}" : "{\"code\":500,\"msg\":\"操作失败\"}");
    }
}