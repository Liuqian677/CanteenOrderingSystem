package com.canteen.servlet;

import com.canteen.dao.UserDAO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            out.write("{\"code\":400,\"msg\":\"用户名或密码为空\"}");
            return;
        }

        // 明文比对
        boolean exist = userDAO.checkUser(username, password);
        if (exist) {
            // 创建会话
            HttpSession session = req.getSession();
            session.setAttribute("user", username);
            out.write("{\"code\":200,\"msg\":\"登录成功\"}");
        } else {
            out.write("{\"code\":401,\"msg\":\"用户名或密码错误\"}");
        }
    }
}