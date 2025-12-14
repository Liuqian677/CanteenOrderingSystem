package com.canteen.servlet;

import com.canteen.dao.RefundDAO;
import com.google.gson.Gson;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/admin/RefundAuditServlet")
public class RefundAuditServlet extends HttpServlet {

    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<Map<String, Object>> list = RefundDAO.listPending();
        resp.setContentType("application/json;charset=UTF-8");

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("list", list);
        resp.getWriter().write(gson.toJson(result));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        int id = Integer.parseInt(req.getParameter("id"));
        String status = req.getParameter("status");
        String remark = req.getParameter("remark");
        boolean ok = RefundDAO.audit(id, status, remark);
        resp.getWriter().write(ok ? "{\"code\":200,\"msg\":\"审核完成\"}" : "{\"code\":500,\"msg\":\"审核失败\"}");
    }
}