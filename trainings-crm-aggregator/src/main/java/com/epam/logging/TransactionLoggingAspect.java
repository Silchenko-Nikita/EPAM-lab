package com.epam.logging;

import lombok.extern.log4j.Log4j2;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Log4j2
public class TransactionLoggingAspect {

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *) " +
            "|| within(@org.springframework.stereotype.Service *)")
    public void controllerOrServiceMethods() {
    }

    @Around("controllerOrServiceMethods()")
    public Object wrapWithTransactionId(ProceedingJoinPoint joinPoint) throws Throwable {
        String transactionId = TransactionIdContext.get();
        if (transactionId != null) {
            MDC.put("transactionId", transactionId);
        }

        try {
            return joinPoint.proceed();
        } finally {
            MDC.remove("transactionId");
        }
    }
}
