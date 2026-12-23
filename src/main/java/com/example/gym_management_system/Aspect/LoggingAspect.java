package com.example.gym_management_system.Aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;


@Aspect
@Component
@Order(1)
public class LoggingAspect {

    private static final String BASE_PACKAGE = "com.example.gym_management_system.";

    @Pointcut("within(com.example.gym_management_system..*)")
    public void applicationPackage() {
    }

    @Pointcut("within(com.example.gym_management_system.Aspect..*) "
            + "|| within(com.example.gym_management_system.Logging..*) "
            + "|| within(com.example.gym_management_system.Configs..*)")
    public void excluded() {
    }

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void controllers() {
    }

    @Pointcut("within(@org.springframework.stereotype.Service *)")
    public void services() {
    }

    @Pointcut("within(@org.springframework.stereotype.Repository *) "
            + "|| within(org.springframework.data.repository.Repository+)")
    public void repositories() {
    }

    @Around("applicationPackage() && !excluded() && (controllers() || services() || repositories())")
    public Object logAround(ProceedingJoinPoint pjp) throws Throwable {

        Class<?> targetClass = pjp.getTarget().getClass();
        // Spring Data / CGLIB proxies → unwrap to real package when possible
        Class<?> userClass = org.springframework.aop.support.AopUtils.getTargetClass(pjp.getTarget());
        String module = resolveModule(userClass != null ? userClass : targetClass);
        String layer = resolveLayer(userClass != null ? userClass : targetClass);
        String signature = pjp.getSignature().toShortString();
        Logger log = LoggerFactory.getLogger("gms." + module);
        Level enterLevel = levelForLayer(layer);

        long start = System.currentTimeMillis();
        log.atLevel(enterLevel).log("→ ENTER {} {}", layer, signature);

        try {
            Object result = pjp.proceed();
            long took = System.currentTimeMillis() - start;
            log.atLevel(enterLevel).log("← EXIT  {} {} ({}ms)", layer, signature, took);
            return result;
        } catch (Throwable ex) {
            long took = System.currentTimeMillis() - start;
            log.error("✖ FAIL  {} {} ({}ms) | {}: {}",
                    layer,
                    signature,
                    took,
                    ex.getClass().getSimpleName(),
                    ex.getMessage());
            throw ex;
        }
    }

    private String resolveModule(Class<?> clazz) {
        Package pkg = clazz.getPackage();
        if (pkg == null) {
            return "App";
        }
        String name = pkg.getName();
        if (!name.startsWith(BASE_PACKAGE)) {
            return "App";
        }
        String rest = name.substring(BASE_PACKAGE.length());
        int dot = rest.indexOf('.');
        return dot > 0 ? rest.substring(0, dot) : rest;
    }

    private String resolveLayer(Class<?> clazz) {
        if (clazz.isAnnotationPresent(RestController.class)
                || hasAnnotationOnInterfaces(clazz, RestController.class)) {
            return "Controller";
        }
        if (clazz.isAnnotationPresent(Service.class)
                || hasAnnotationOnInterfaces(clazz, Service.class)) {
            return "Service";
        }
        if (clazz.isAnnotationPresent(Repository.class)
                || Repository.class.isAssignableFrom(clazz)
                || hasAnnotationOnInterfaces(clazz, Repository.class)) {
            return "Repo";
        }
        return "Component";
    }

    private boolean hasAnnotationOnInterfaces(Class<?> clazz, Class<? extends java.lang.annotation.Annotation> ann) {
        for (Class<?> iface : clazz.getInterfaces()) {
            if (iface.isAnnotationPresent(ann)) {
                return true;
            }
        }
        return false;
    }
    
    private Level levelForLayer(String layer) {
        return "Repo".equals(layer) ? Level.DEBUG : Level.INFO;
    }
}