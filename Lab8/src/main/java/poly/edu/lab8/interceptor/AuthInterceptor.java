package poly.edu.lab8.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component("lab8AuthInterceptor")
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        HttpSession session = request.getSession(false);

        String username = session == null
                ? null
                : (String) session.getAttribute("lab8Username");

        String role = session == null
                ? null
                : (String) session.getAttribute("lab8Role");

        String contextPath = request.getContextPath();

        String uri = request.getRequestURI()
                .substring(contextPath.length());

        // Chua dang nhap
        if (username == null) {

            request.setAttribute(
                    "lab8AccessStatus",
                    "BLOCKED - NOT LOGIN");

            response.sendRedirect(
                    contextPath + "/lab8/auth/login");

            return false;
        }

        // Chi ADMIN duoc vao admin
        if (uri.equals("/lab8/admin")
                || uri.startsWith("/lab8/admin/")) {

            if (!"ADMIN".equals(role)) {

                request.setAttribute(
                        "lab8AccessStatus",
                        "BLOCKED - NO PERMISSION");

                response.sendRedirect(
                        contextPath + "/lab8/auth/access-denied");

                return false;
            }
        }

        // ADMIN hoac STAFF duoc quan ly Workshop
        if (uri.equals("/lab8/workshop/manage")
                || uri.startsWith("/lab8/workshop/manage/")
                || uri.equals("/lab8/mail") || uri.startsWith("/lab8/mail/")) {

            if (!"ADMIN".equals(role)
                    && !"STAFF".equals(role)) {

                request.setAttribute(
                        "lab8AccessStatus",
                        "BLOCKED - NO PERMISSION");

                response.sendRedirect(
                        contextPath + "/lab8/auth/access-denied");

                return false;
            }
        }

        return true;
    }
}