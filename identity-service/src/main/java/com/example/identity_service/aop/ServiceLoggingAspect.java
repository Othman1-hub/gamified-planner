package com.example.identity_service.aop;

import com.example.identity_service.dto.LoginRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceLoggingAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceLoggingAspect.class);

    @Around("within(com.example.identity_service.service..*)")
    public Object logServiceExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            LOGGER.debug("{} executed in {} ms", joinPoint.getSignature().toShortString(), elapsedMs);
        }
    }

    @AfterReturning(
            pointcut = "execution(* com.example.identity_service.service.AuthService.login(..)) && args(loginRequest)",
            returning = "result"
    )
    public void logLoginSuccess(LoginRequest loginRequest, Object result) {
        if (!(result instanceof String token)) {
            return;
        }

        if (!isLikelyJwt(token)) {
            return;
        }

        String username = loginRequest == null || loginRequest.getUsername() == null
                ? "<unknown>"
                : loginRequest.getUsername().trim();
        LOGGER.info("Login succeeded for username={}", username);
    }

    private boolean isLikelyJwt(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        int dotCount = 0;
        for (int i = 0; i < token.length(); i++) {
            if (token.charAt(i) == '.') {
                dotCount++;
                if (dotCount >= 2) {
                    return true;
                }
            }
        }

        return false;
    }
}
