package com.estateconnect.app.aspect;

import java.util.concurrent.TimeUnit;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ApplicationLoggingAspect {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ApplicationLoggingAspect.class);

    @Around(
            "execution(public * com.estateconnect.app.controller..*(..))"
                    + " || execution(public * com.estateconnect.app.service..*(..))"
    )
    public Object logMethodExecution(
            ProceedingJoinPoint joinPoint) throws Throwable {

        Signature signature = joinPoint.getSignature();

        String className =
                signature.getDeclaringType().getSimpleName();

        String methodName =
                signature.getName();

        String methodIdentifier =
                className + "." + methodName;

        long startTime = System.nanoTime();

        LOGGER.info(
                "BEGIN method={}",
                methodIdentifier);

        try {
            Object result = joinPoint.proceed();

            long durationInMilliseconds =
                    calculateDurationInMilliseconds(startTime);

            LOGGER.info(
                    "SUCCESS method={} durationMs={}",
                    methodIdentifier,
                    durationInMilliseconds);

            return result;
        } catch (Throwable throwable) {
            long durationInMilliseconds =
                    calculateDurationInMilliseconds(startTime);

            LOGGER.error(
                    "FAILED method={} durationMs={} exception={} message={}",
                    methodIdentifier,
                    durationInMilliseconds,
                    throwable.getClass().getSimpleName(),
                    throwable.getMessage());

            throw throwable;
        }
    }

    private long calculateDurationInMilliseconds(
            long startTime) {

        long durationInNanoseconds =
                System.nanoTime() - startTime;

        return TimeUnit.NANOSECONDS.toMillis(
                durationInNanoseconds);
    }
}