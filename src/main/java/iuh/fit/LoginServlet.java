package iuh.fit;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(name = "loginServlet", value = "/login-servlet")
public class LoginServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<html><body><h2>Bạn đã nhấn doGet </h2><a href='login.html'>Try again</a></body></html>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String ctx = request.getContextPath(); // /ServletDemo

        if ("admin".equals(username) && "123".equals(password)) {
            request.getSession().setAttribute("user", username);
            response.sendRedirect(ctx + "/index.jsp");
            return; // rất quan trọng: dừng ở đây
        } else {
            response.sendRedirect(ctx + "/login.html?error=1");
            return;
        }
    }
}

