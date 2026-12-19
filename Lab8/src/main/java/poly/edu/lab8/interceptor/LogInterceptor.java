package poly.edu.lab8.interceptor;

import java.time.LocalDateTime;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component("lab8LogInterceptor")
public class LogInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) {

        request.setAttribute(
                "lab8StartTime",
                System.currentTimeMillis());

        request.setAttribute(
                "lab8AccessStatus",
                "ALLOWED");

        HttpSession session = request.getSession(false);

        String username = session == null
                ? null
                : (String) session.getAttribute("lab8Username");

        if (username == null) {
            username = "Guest";
        }

        request.setAttribute("lab8LogUsername", username);

        System.out.println("==========================");

        System.out.println(
                "URL: " + request.getRequestURI());

        System.out.println(
                "Method: " + request.getMethod());

        System.out.println(
                "Username: " + username);

        System.out.println(
                "Start: " + LocalDateTime.now());

        return true;
    }

    @Override
    public void afterCompletion(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception ex) {

        Long start = (Long) request.getAttribute("lab8StartTime");

        if (start == null) {
            return;
        }

        long duration = System.currentTimeMillis() - start;

        System.out.println(
                "URL: " + request.getRequestURI());

        System.out.println(
                "Username: "
                        + request.getAttribute("lab8LogUsername"));

        System.out.println(
                "End: " + LocalDateTime.now());

        System.out.println(
                "Duration: " + duration + " ms");

        System.out.println(
                "Access: "
                        + request.getAttribute("lab8AccessStatus"));

        System.out.println(
                "HTTP Status: " + response.getStatus());

        System.out.println("==========================");
    }
}
