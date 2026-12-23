package com.nexoshop.usuarios.internal;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.method.PreAuthorizeAuthorizationManager;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.util.SimpleMethodInvocation;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Lección 37: @PreAuthorize revisa el rol cuando el método ya se va a ejecutar, y para entonces Spring ya leyó y validó
// el cuerpo (@Valid). Un rol sin permiso recibía 400 con las reglas de cada campo, en vez de 403 (lo encontró PermisosTest).
// Este guardia lee la misma anotación (@SoloCliente, @SoloOperador…) antes de leer el cuerpo. La de siempre sigue en su puerta.
@Component
class GuardiaAntesDeLeer implements HandlerInterceptor, WebMvcConfigurer {

    private final PreAuthorizeAuthorizationManager reglas = new PreAuthorizeAuthorizationManager();

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(this);
    }

    @Override
    public boolean preHandle(HttpServletRequest pedido, HttpServletResponse respuesta, Object destino) {
        if (destino instanceof HandlerMethod metodo) {
            var llamada = new SimpleMethodInvocation(metodo.getBean(), metodo.getMethod());
            var decision = reglas.authorize(() -> SecurityContextHolder.getContext().getAuthentication(), llamada);
            if (decision != null && !decision.isGranted()) throw new AccessDeniedException("No tienes permiso");
        }
        return true;
    }
}
