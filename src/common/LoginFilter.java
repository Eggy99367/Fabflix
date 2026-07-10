package common;

import common.RedisUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import jakarta.servlet.http.Cookie;

@WebFilter(filterName = "LoginFilter", urlPatterns = "/*")
public class LoginFilter implements Filter {
    private final ArrayList<String> allowedURIs = new ArrayList<>();
    private final ArrayList<String> allowedAdminURIs = new ArrayList<>();

    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());
        if (path.startsWith("/static") || path.equals("/index.html") || path.equals("/favicon.ico")) {
            chain.doFilter(request, response);
            return;
        }

        if (this.isUrlAllowedWithoutLogin(path)){
//            System.out.println("LoginFilter (Allowed): " + httpRequest.getRequestURI());
            chain.doFilter(request, response);
            return;
        }

        Cookie[] cookies = httpRequest.getCookies();
        String sessionId = null;
        String adminSessionId = null;

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("redisSessionId".equals(cookie.getName())) {
                    sessionId = cookie.getValue();
                    break;
                }
            }
        }

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("redisAdminSessionId".equals(cookie.getName())) {
                    adminSessionId = cookie.getValue();
                    break;
                }
            }
        }

        System.out.println("sessionId: " + sessionId);
        System.out.println("session: " + RedisUtil.get("session:" + sessionId));
        System.out.println("adminSessionId: " + adminSessionId);
        System.out.println("adminSession: " + RedisUtil.get("admin_session:" + adminSessionId));

        if (adminSessionId != null && RedisUtil.get("admin_session:" + adminSessionId) != null && this.isUrlAllowedToAdmin(path)) {
            chain.doFilter(request, response);
            return;
        }

        if (path.startsWith("/_dashboard") && (adminSessionId == null || RedisUtil.get("admin_session:" + adminSessionId) == null)) {
            System.out.println("LoginFilter-Admin (Redirect): " + httpRequest.getRequestURI());
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/_dashboard/login");
        } else if (!path.startsWith("/_dashboard") && (sessionId == null || RedisUtil.get("session:" + sessionId) == null)) {
            System.out.println("LoginFilter (Redirect): " + httpRequest.getRequestURI());
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
        } else {
            chain.doFilter(request, response);
//            System.out.println("LoginFilter (Passed): " + httpRequest.getRequestURI());
        }
    }

    private boolean isUrlAllowedWithoutLogin(String requestURI) {
        return allowedURIs.stream().anyMatch(requestURI.toLowerCase()::endsWith);
    }

    private boolean isUrlAllowedToAdmin(String requestURI) {
        return allowedAdminURIs.stream().anyMatch(requestURI.toLowerCase()::endsWith);
    }

    public void init(FilterConfig fConfig) {
        RedisUtil.init();
        allowedURIs.add("/login");
        allowedURIs.add("/api/login");
        allowedURIs.add("/_dashboard/login");
        allowedURIs.add("/manifest.json");
        allowedURIs.add("/logo192.png");
        allowedURIs.add("/logo512.png");

        allowedAdminURIs.add("/api/star");
        allowedAdminURIs.add("/api/movie");
        allowedAdminURIs.add("/api/schema");
        allowedAdminURIs.add("/logo192.png");
        allowedAdminURIs.add("/logo512.png");
    }

    public void destroy() {
        // ignored.
    }

}