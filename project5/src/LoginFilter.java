import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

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

        if (this.isUrlAllowedWithoutLogin(httpRequest.getRequestURI())) {
//            System.out.println("LoginFilter (Allowed): " + httpRequest.getRequestURI());
            chain.doFilter(request, response);
            return;
        }

        if (httpRequest.getSession().getAttribute("admin") != null && this.isUrlAllowedToAdmin(httpRequest.getRequestURI())) {
            chain.doFilter(request, response);
            return;
        }

        if (path.startsWith("/_dashboard") && httpRequest.getSession().getAttribute("admin") == null) {
            System.out.println("LoginFilter-Admin (Redirect): " + httpRequest.getRequestURI());
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/_dashboard/login");
        } else if (!path.startsWith("/_dashboard") && httpRequest.getSession().getAttribute("user") == null) {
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
        allowedURIs.add("/fabflix/login");
        allowedURIs.add("/fabflix/api/login");
        allowedURIs.add("/fabflix/_dashboard/login");
        allowedURIs.add("/fabflix/manifest.json");
        allowedURIs.add("/fabflix/logo192.png");

        allowedAdminURIs.add("/fabflix/api/star");
        allowedAdminURIs.add("/fabflix/api/movie");
        allowedAdminURIs.add("/fabflix/api/schema");
    }

    public void destroy() {
        // ignored.
    }

}