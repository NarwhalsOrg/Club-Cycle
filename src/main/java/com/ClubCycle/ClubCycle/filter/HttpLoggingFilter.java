package com.ClubCycle.ClubCycle.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

@Component
public class HttpLoggingFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(HttpLoggingFilter.class);

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("HttpLoggingFilter initialized");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        long startTime = System.currentTimeMillis();

        // Log incoming request
        logRequest(httpRequest);

        try {
            chain.doFilter(request, response);
        } finally {
            // Log outgoing response
            long duration = System.currentTimeMillis() - startTime;
            logResponse(httpRequest, httpResponse, duration);
        }
    }

    private void logRequest(HttpServletRequest request) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append("========== INCOMING REQUEST ==========\n");
        sb.append("Request URI: ").append(request.getRequestURI()).append("\n");
        sb.append("Request Method: ").append(request.getMethod()).append("\n");
        sb.append("Remote Address: ").append(request.getRemoteAddr()).append("\n");
        sb.append("Remote Host: ").append(request.getRemoteHost()).append("\n");
        sb.append("Request Parameters: ").append(getRequestParameters(request)).append("\n");
        sb.append("Headers: ").append(getHeaders(request)).append("\n");
        sb.append("=====================================\n");

        logger.info(sb.toString());
    }

    private void logResponse(HttpServletRequest request, HttpServletResponse response, long duration) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append("========== OUTGOING RESPONSE ==========\n");
        sb.append("Request URI: ").append(request.getRequestURI()).append("\n");
        sb.append("Request Method: ").append(request.getMethod()).append("\n");
        sb.append("Response Status: ").append(response.getStatus()).append("\n");
        sb.append("Response Time: ").append(duration).append("ms\n");
        sb.append("Response Headers: ").append(getResponseHeaders(response)).append("\n");
        sb.append("=======================================\n");

        logger.info(sb.toString());
    }

    private Map<String, String> getRequestParameters(HttpServletRequest request) {
        Map<String, String> parameters = new HashMap<>();
        Enumeration<String> paramNames = request.getParameterNames();
        while (paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            parameters.put(paramName, request.getParameter(paramName));
        }
        return parameters;
    }

    private Map<String, String> getHeaders(HttpServletRequest request) {
        Map<String, String> headers = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            headers.put(headerName, request.getHeader(headerName));
        }
        return headers;
    }

    private Map<String, String> getResponseHeaders(HttpServletResponse response) {
        Map<String, String> headers = new HashMap<>();
        response.getHeaderNames().forEach(headerName ->
                headers.put(headerName, response.getHeader(headerName))
        );
        return headers;
    }

    @Override
    public void destroy() {
        logger.info("HttpLoggingFilter destroyed");
    }
}
