package com.canteen.servlet;

import com.canteen.dao.UserDAO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/RegisterServlet")   // 访问路径 /canteen/RegisterServlet
public class RegisterServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String phone    = req.getParameter("phone");

        // 1. 非空校验
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            out.write("{\"code\":400,\"msg\":\"用户名或密码为空\"}");
            return;
        }

        // 2. 明文存储（无加密）
        String plainPwd = password;

        // 3. 插入数据库
        boolean success = userDAO.insertUser(username, plainPwd, phone);
        if (success) {
            out.write("{\"code\":200,\"msg\":\"注册成功\"}");
        } else {
            out.write("{\"code\":500,\"msg\":\"用户名已存在或数据库错误\"}");
        }
    }
}