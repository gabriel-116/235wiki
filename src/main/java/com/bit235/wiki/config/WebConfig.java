// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.config;

import com.bit235.wiki.interceptor.AdminAuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * MVC configuration: registers the admin login interceptor for the admin area.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AdminAuthInterceptor adminAuthInterceptor;

    public WebConfig(AdminAuthInterceptor adminAuthInterceptor) {
        this.adminAuthInterceptor = adminAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Any URL starting with /admin requires a logged-in admin
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/admin", "/admin/**");
    }
}
