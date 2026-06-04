package ro.upb.studenti;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RolInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String rol = (String) request.getSession().getAttribute("rol");
        if (rol == null) {
            response.sendRedirect("/login");
            return false;
        }
        String path = request.getRequestURI();
        if (path.startsWith("/admin") && !rol.equals("ADMIN")) {
            response.sendRedirect("/");
            return false;
        }
        if (path.startsWith("/profesor") && !rol.equals("PROFESOR")) {
            response.sendRedirect("/");
            return false;
        }
        if (path.startsWith("/student") && !rol.equals("STUDENT")) {
            response.sendRedirect("/");
            return false;
        }
        if ((path.startsWith("/programare") || path.startsWith("/evenimente") || path.startsWith("/replanificare"))
                && rol.equals("STUDENT")) {
            response.sendRedirect("/");
            return false;
        }
        return true;
    }
}
