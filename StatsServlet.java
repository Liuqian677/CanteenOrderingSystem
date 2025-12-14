package com.canteen.servlet;

import com.canteen.dao.StatsDAO;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/admin/StatsServlet")
public class StatsServlet extends HttpServlet {
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String type = req.getParameter("type");
        Map<String, Object> res = new HashMap<>();
        switch (type) {
            case "revenue":
                res.put("data", StatsDAO.getDailyRevenueLast7Days());
                break;
            case "orders":
                res.put("data", StatsDAO.getHourlyOrdersToday());
                break;
            case "ratings":
                res.put("data", StatsDAO.getStallRatings());
                break;
            default:
                res.put("data", Collections.emptyList());
        }
        res.put("code", 200);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(gson.toJson(res));
    }
}