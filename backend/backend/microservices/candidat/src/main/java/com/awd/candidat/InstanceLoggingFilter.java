
package com.awd.candidat;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class InstanceLoggingFilter extends OncePerRequestFilter {

    private static final Logger logger =
            LoggerFactory.getLogger(InstanceLoggingFilter.class);

    @Value("${server.port}")
    private String port;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        logger.info(
                "LOAD BALANCING CANDIDAT | Port : {} | Methode : {} | URL : {}",
                port,
                request.getMethod(),
                request.getRequestURI()
        );

        response.setHeader("X-Instance-Port", port);

        filterChain.doFilter(request, response);
    }
}
