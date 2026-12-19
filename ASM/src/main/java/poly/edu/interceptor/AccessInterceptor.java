package poly.edu.interceptor;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import poly.edu.entity.Account;
import poly.edu.repository.AccountRepository;
import java.util.*;
import java.time.Instant;

@Component
public class AccessInterceptor implements HandlerInterceptor {
    private final AccountRepository accounts;
    public AccessInterceptor(AccountRepository accounts){this.accounts=accounts;}
    @Override public boolean preHandle(HttpServletRequest req,HttpServletResponse res,Object handler) throws Exception {
        req.setAttribute("start",System.nanoTime());
        req.setAttribute("decision","ALLOWED");
        HttpSession session=req.getSession();
        if(session.getAttribute("csrf")==null)session.setAttribute("csrf",UUID.randomUUID().toString());
        String name=(String)session.getAttribute("username");
        Account a=name==null?null:accounts.findById(name).filter(x->Boolean.TRUE.equals(x.getActive())).orElse(null);
        if(a==null){session.removeAttribute("username");session.removeAttribute("role");}
        else session.setAttribute("role",a.getRole());
        req.setAttribute("currentAccount",a);
        Object matched=req.getAttribute(org.springframework.web.servlet.HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        String path=matched==null?req.getRequestURI().substring(req.getContextPath().length()):matched.toString();
        String role=a==null?"GUEST":a.getRole();
        req.setAttribute("accessRole",role);
        req.setAttribute("accessUser",a==null?"Guest":a.getUsername());
        boolean publicAccount=path.equals("/account/sign-up")||path.equals("/account/forgot-password")||path.equals("/account/reset-password");
        boolean login=path.startsWith("/booking") || path.startsWith("/admin") || path.startsWith("/consultant/") || (path.startsWith("/account/")&&!publicAccount) || path.equals("/auth/logout");
        if(login&&a==null)return block(req,res,"/auth/login");
        if((path.startsWith("/admin")&&!role.equals("ADMIN")) || (path.startsWith("/consultant/")&&!Set.of("ADMIN","CONSULTANT").contains(role)) || (path.startsWith("/cart")&&!Set.of("GUEST","STUDENT").contains(role)))return block(req,res,"/auth/access-denied");
        if("POST".equals(req.getMethod())&&!Objects.equals(session.getAttribute("csrf"),req.getParameter("_csrf"))){
            req.setAttribute("decision","BLOCKED - CSRF");res.sendError(403);log(req,res);return false;
        }
        return true;
    }
    private boolean block(HttpServletRequest req,HttpServletResponse res,String path)throws Exception{
        req.setAttribute("decision","BLOCKED");res.sendRedirect(req.getContextPath()+path);log(req,res);return false;
    }
    @Override public void afterCompletion(HttpServletRequest req,HttpServletResponse res,Object handler,Exception ex){log(req,res);}
    private void log(HttpServletRequest req,HttpServletResponse res){
        long ns=req.getAttribute("start") instanceof Long n?n:System.nanoTime();
        System.out.printf("[ASM2] %s %s %s user=%s role=%s %s status=%d duration=%dms%n",Instant.now(),req.getMethod(),req.getRequestURI(),req.getAttribute("accessUser"),req.getAttribute("accessRole"),req.getAttribute("decision"),res.getStatus(),(System.nanoTime()-ns)/1000000);
    }
}
