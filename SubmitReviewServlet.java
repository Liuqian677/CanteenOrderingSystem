package com.canteen.servlet;

import com.canteen.dao.ReviewDAO;
import com.canteen.filter.SensitiveFilter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/SubmitReviewServlet")
public class SubmitReviewServlet extends HttpServlet {
    // 建议不要每次请求 new 一个 DAO，放这里更好（或者都用 static 方法）
    private ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        // 1. 检查登录
        HttpSession session = req.getSession(false);
        String username = (session == null) ? null : (String) session.getAttribute("user");
        if (username == null) {
            resp.getWriter().write("{\"code\":401,\"msg\":\"请先登录后再评价\"}");
            return;
        }

        // 2. 获取参数
        String dishIdStr = req.getParameter("dishId");
        String ratingStr = req.getParameter("rating");
        String comment = req.getParameter("comment");

        // 3. 校验非空
        if (dishIdStr == null || ratingStr == null || comment == null) {
            resp.getWriter().write("{\"code\":400,\"msg\":\"参数缺失\"}");
            return;
        }

        // === 【核心修正点】先检查敏感词，再存数据库 ===
        if (SensitiveFilter.hit(comment)) {
            // 发现敏感词，直接返回 code 400，并写明原因
            resp.getWriter().write("{\"code\":400,\"msg\":\"评价包含敏感词汇，请文明用语！\"}");
            return; // ★重要：直接结束方法，绝对不能继续往下执行
        }

        // 4. 解析数字 (如果非数字格式会报错，建议加 try-catch，或者依靠前端验证)
        int dishId = 0;
        int rating = 0;
        try {
            dishId = Integer.parseInt(dishIdStr);
            rating = Integer.parseInt(ratingStr);
        } catch (NumberFormatException e) {
            resp.getWriter().write("{\"code\":400,\"msg\":\"评分数据格式错误\"}");
            return;
        }

        // 5. 只有上面都通过了，才存入数据库
        boolean ok = reviewDAO.insertReview(username, dishId, rating, comment);

        if (ok) {
            resp.getWriter().write("{\"code\":200,\"msg\":\"评价提交成功，待审核\"}");
        } else {
            resp.getWriter().write("{\"code\":500,\"msg\":\"服务器繁忙，提交失败\"}");
        }
    }
}