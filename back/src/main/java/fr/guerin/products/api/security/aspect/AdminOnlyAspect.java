package fr.guerin.products.api.security.aspect;

import fr.guerin.products.api.exception.UnauthorizedException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AdminOnlyAspect {

    private static final String ADMIN_EMAIL = "admin@guerinshop.com";

    @Around("@annotation(fr.guerin.products.api.security.AdminOnly)")
    public Object checkAdminAccess(ProceedingJoinPoint joinPoint) throws Throwable {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();

            if (ADMIN_EMAIL.equals(email)) {
                return joinPoint.proceed();
            }
        }

        throw new UnauthorizedException("Seul l'administrateur peut effectuer cette opération");
    }
}