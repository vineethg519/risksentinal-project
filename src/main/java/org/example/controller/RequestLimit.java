package org.example.controller;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import java.io.*;
import java.nio.charset.StandardCharsets;

/** Bound JSON bodies, including chunked requests, before Jackson allocates a tree. */
@Component
public class RequestLimit implements Filter {
    private static final int MAX_BYTES = 32768;
    @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        var http = (HttpServletRequest) request;
        if (!"POST".equals(http.getMethod())) { chain.doFilter(request, response); return; }
        byte[] body = http.getInputStream().readNBytes(MAX_BYTES + 1);
        if (body.length > MAX_BYTES) {
            var output = (HttpServletResponse) response;
            output.setStatus(413);
            output.setContentType("application/problem+json");
            output.getWriter().write("{\"title\":\"Payload Too Large\",\"status\":413,\"detail\":\"Request body must not exceed 32 KiB.\"}");
            return;
        }
        chain.doFilter(new HttpServletRequestWrapper(http) {
            @Override public ServletInputStream getInputStream() {
                var bytes = new ByteArrayInputStream(body);
                return new ServletInputStream() {
                    @Override public int read() { return bytes.read(); }
                    @Override public boolean isFinished() { return bytes.available() == 0; }
                    @Override public boolean isReady() { return true; }
                    @Override public void setReadListener(ReadListener listener) { throw new UnsupportedOperationException("Synchronous request body only"); }
                };
            }
            @Override public BufferedReader getReader() { return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8)); }
        }, response);
    }
}
