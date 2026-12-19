package poly.edu.lab5.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import poly.edu.lab5.scope.RequestScopeBean;
import poly.edu.lab5.scope.SessionScopeBean;
import poly.edu.lab5.scope.SingletonScopeBean;

@Controller
@RequestMapping("/lab5")
public class ScopeTestController {

    @Autowired
    private SingletonScopeBean singletonBean;

    @Autowired
    private RequestScopeBean requestBean;

    @Autowired
    private SessionScopeBean sessionBean;

    @GetMapping("/scope-test")
    public String testScopes(
            Model model,
            HttpSession session) {

        model.addAttribute("singleton", singletonBean);

        model.addAttribute("request", requestBean);

        model.addAttribute("sessionBean", sessionBean);

        model.addAttribute(
                "httpSessionId",
                session.getId());

        return "lab5/scope-test";
    }
}