package com.canteen.servlet;

import com.canteen.dao.OrderDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 订单处理 Servlet (调试模式版)
 * 优化：出现错误时不再跳转 error.html，而是直接打印错误堆栈，方便排查问题。
 */
@WebServlet("/placeOrder")
public class PlaceOrderServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // 设置请求和响应编码，防止乱码
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        String ctx = req.getContextPath();

        /* 1. 登录态检查 */
        HttpSession session = req.getSession(false);
        String user = (session != null) ? (String) session.getAttribute("user") : null;

        if (user == null) {
            resp.sendRedirect(ctx + "/login.html");
            return;
        }

        /* 2. 参数检查 */
        if (!"create".equals(req.getParameter("action"))) {
            resp.getWriter().write("错误：缺少参数 action 或参数错误");
            return;
        }

        String[] items = req.getParameterValues("items");
        if (items == null || items.length == 0) {
            resp.getWriter().write("错误：购物车为空，无法下单");
            return;
        }

        /* 3. 核心业务逻辑 (带详细错误输出) */
        String pickupCode;
        BigDecimal total;

        try {
            // 调用 DAO 创建订单
            pickupCode = OrderDAO.createOrder(user, items);

            if (pickupCode == null) {
                throw new RuntimeException("数库库操作成功但未返回取餐码 (DAO返回null)");
            }

            // 调用 DAO 获取总价
            total = OrderDAO.getTotalByCode(pickupCode);

        } catch (Exception e) {
            // === 关键修改：不要跳转 error.html，直接打印错误给开发者看 ===
            e.printStackTrace(); // 在 IDEA 控制台打印

            PrintWriter out = resp.getWriter();
            out.println("<h2>下单失败 (系统错误)</h2>");
            out.println("<pre style='color:red; background:#f0f0f0; padding:10px;'>");
            e.printStackTrace(out); // 在浏览器直接打印报错详情
            out.println("</pre>");
            return;
        }

        /* 4. 成功 -> 支付页 */
        String encodedCode = URLEncoder.encode(pickupCode, StandardCharsets.UTF_8.toString());
        resp.sendRedirect(ctx + "/pay.html?amt=" + total + "&code=" + encodedCode);
    }
}