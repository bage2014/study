package com.example.cidi.config;

import com.example.cidi.support.OperationLogger;
import com.example.cidi.web.ApiResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(AuthProperties.class)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, ObjectMapper objectMapper,
                                                   OperationLogger operationLogger) throws Exception {
        RequestMatcher apiMatcher = new AntPathRequestMatcher("/api/**");
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/login.html", "/favicon.ico").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/login")
                        // 页面用 fetch 提交登录：成功/失败都返回 JSON，页面无需整页刷新，可保留已填账号
                        .successHandler((request, response, authentication) -> {
                            operationLogger.success("LOGIN_SUCCESS", authentication.getName(), "登录成功");
                            if (isAjax(request)) {
                                writeJson(objectMapper, response, HttpStatus.OK, ApiResult.ok(null));
                            } else {
                                response.sendRedirect("/");
                            }
                        })
                        .failureHandler((request, response, exception) -> {
                            operationLogger.failure("LOGIN_FAILED", request.getParameter("username"),
                                    "登录失败：" + exception.getClass().getSimpleName());
                            if (isAjax(request)) {
                                writeJson(objectMapper, response, HttpStatus.UNAUTHORIZED,
                                        ApiResult.fail("账号或密码不正确"));
                            } else {
                                response.sendRedirect("/login.html?error");
                            }
                        })
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login.html?logout")
                        .permitAll())
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        // 前端直接读 Cookie 原文放进请求头，这里按原文校验，不做 XOR 编码
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                        // 静态登录页无法渲染 CSRF token，仅对登录提交放行
                        .ignoringRequestMatchers("/login"))
                .exceptionHandling(ex -> ex
                        .defaultAuthenticationEntryPointFor(
                                new org.springframework.security.web.authentication.HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                apiMatcher)
                        .defaultAccessDeniedHandlerFor(
                                (request, response, denied) ->
                                        response.sendError(HttpStatus.FORBIDDEN.value(), "无权限"),
                                apiMatcher))
                .addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(AuthProperties authProperties, PasswordEncoder encoder) {
        UserDetails admin = User.withUsername(authProperties.getUsername())
                .password(encoder.encode(authProperties.getPassword()))
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(admin);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private static boolean isAjax(HttpServletRequest request) {
        return "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"));
    }

    private static void writeJson(ObjectMapper objectMapper, HttpServletResponse response,
                                  HttpStatus status, ApiResult<?> body) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getWriter(), body);
    }

    /**
     * 保证每个已登录请求都会下发 XSRF-TOKEN Cookie，前端读取后放进请求头。
     */
    static final class CsrfCookieFilter extends OncePerRequestFilter {

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                        FilterChain filterChain) throws ServletException, IOException {
            CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
            if (csrfToken != null) {
                csrfToken.getToken();
            }
            filterChain.doFilter(request, response);
        }
    }
}
