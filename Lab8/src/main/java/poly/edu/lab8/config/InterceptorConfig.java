package poly.edu.lab8.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

import poly.edu.lab8.interceptor.AuthInterceptor;
import poly.edu.lab8.interceptor.LogInterceptor;

@Configuration("lab8InterceptorConfig")
public class InterceptorConfig implements WebMvcConfigurer {

    private final LogInterceptor logInterceptor;

    private final AuthInterceptor authInterceptor;

    public InterceptorConfig(
            LogInterceptor logInterceptor,
            AuthInterceptor authInterceptor) {

        this.logInterceptor = logInterceptor;
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(
            InterceptorRegistry registry) {

        registry.addInterceptor(logInterceptor)
                .addPathPatterns("/lab8", "/lab8/**")
                .order(0);

        registry.addInterceptor(authInterceptor)
                .addPathPatterns(
                        "/lab8/admin",
                        "/lab8/admin/**",
                        "/lab8/workshop/manage",
                        "/lab8/workshop/manage/**",
                        "/lab8/mail/send")
                .excludePathPatterns(
                        "/lab8/auth/**",
                        "/lab8/workshop/index")
                .order(1);
    }
}