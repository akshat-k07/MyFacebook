package com.makersacademy.acebook.interceptors;

import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class BannedUserInterceptor implements HandlerInterceptor {

    @Autowired
    AuthService authService;

    @Override
    public boolean preHandle (HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        try {
            User currentUser = authService.getCurrentUser().orElseThrow(
                    () -> new RuntimeException("Current user not found")
            );
            System.out.println("------ PREHANDLE -------");
            System.out.println("------- currentUser ------");
            System.out.println(currentUser);
            if (currentUser.getStatus().equals(User.Status.BANNED)) {
                String bannedPageUrl = request.getContextPath() + "/users/banned";
                response.sendRedirect(bannedPageUrl);
            }
        }

        catch (RuntimeException error) {
            String errorPage = request.getContextPath() + "/error/404";
            response.sendRedirect(errorPage);
        }

        return true;
    }

}
