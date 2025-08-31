package iuh.fit;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/login")
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String ctx = req.getContextPath(); // ví dụ: /ServletDemo

        // Cho qua: trang login, servlet login, tài nguyên tĩnh, và chính trang index.jsp
        boolean isPublic =
                uri.equals(ctx + "/login.html") ||
                        uri.equals(ctx + "/login-servlet") ||
                        uri.endsWith(".css") || uri.endsWith(".js") || uri.endsWith(".png") ||
                        uri.equals(ctx + "/") || uri.equals(ctx + "/index.jsp");

        if (isPublic) {
            chain.doFilter(request, response);
            return;
        }

        Object user = req.getSession(false) != null ? req.getSession(false).getAttribute("user") : null;
        if (user == null) {
            res.sendRedirect(ctx + "/login.html");
        } else {
            System.out.println("Filter check, "
                    + "user=" + user.toString());
            chain.doFilter(request, response);
        }
    }
}
