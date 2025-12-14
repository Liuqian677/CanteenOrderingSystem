package com.canteen.servlet;


import com.canteen.dao.AdminDAO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/AdminLoginServlet")
public class AdminLoginServlet extends HttpServlet {
    private AdminDAO adminDAO = new AdminDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String user = req.getParameter("username");
        String pwd  = req.getParameter("password");

        Integer adminId = adminDAO.check(user, pwd);
        if (adminId != null) {
            HttpSession s = req.getSession();
            s.setAttribute("adminId", adminId);
            s.setAttribute("adminName", user);
            resp.getWriter().write("{\"code\":200,\"msg\":\"登录成功\"}");
        } else {
            resp.getWriter().write("{\"code\":401,\"msg\":\"账号或密码错误\"}");
        }
    }
}