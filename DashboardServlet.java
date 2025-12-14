package com.canteen.servlet;

import com.canteen.util.DBUtil;
import com.google.gson.Gson;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Auther:BigData-aw
 * @ClassName:DashboardServlet
 * @功能描述:
 * @Version:1.0
 */
@WebServlet("/admin/DashboardServlet")
public class DashboardServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try (Connection conn = DBUtil.getConn()) {
            // 今日订单数
            PreparedStatement ps1 = conn.prepareStatement(
                    "SELECT COUNT(*) AS cnt FROM orders WHERE DATE(created_at)=CURDATE()");
            ResultSet rs1 = ps1.executeQuery();  rs1.next();
            int orderCnt = rs1.getInt("cnt");

            // 今日营业额
            PreparedStatement ps2 = conn.prepareStatement(
                    "SELECT SUM(total_amount) AS money FROM orders WHERE DATE(created_at)=CURDATE()");
            ResultSet rs2 = ps2.executeQuery();  rs2.next();
            double money = rs2.getBigDecimal("money")==null?0:rs2.getBigDecimal("money").doubleValue();

            // TOP3 菜品
            PreparedStatement ps3 = conn.prepareStatement(
                    "SELECT d.name,SUM(oi.quantity) AS sold FROM order_items oi "+
                            "JOIN orders o ON oi.order_id=o.id JOIN dishes d ON oi.dish_id=d.id "+
                            "WHERE DATE(o.created_at)=CURDATE() "+
                            "GROUP BY d.name ORDER BY sold DESC LIMIT 3");
            ResultSet rs3 = ps3.executeQuery();
            List<Map<String,Object>> top = new ArrayList<>();
            while(rs3.next()){
                Map<String,Object> m = new HashMap<>();
                m.put("name",rs3.getString("name"));
                m.put("sold",rs3.getInt("sold"));
                top.add(m);
            }

            Map<String,Object> res = new HashMap<>();
            res.put("code",200);
            res.put("orderCnt",orderCnt);
            res.put("money",money);
            res.put("top",top);
            resp.getWriter().write(new Gson().toJson(res));
        }catch(Exception e){
            e.printStackTrace();
            resp.getWriter().write("{\"code\":500,\"msg\":\"统计失败\"}");
        }
    }
}
