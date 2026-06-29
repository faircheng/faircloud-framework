package com.faircloud.web.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;

@Slf4j
public class BodyCacheFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String contentType = request.getContentType();

        // 生产环境规范：只针对 JSON 且非文件上传的 POST/PUT 请求进行包装
        boolean shouldWrap = contentType != null && contentType.contains(MediaType.APPLICATION_JSON_VALUE) && !contentType.contains(MediaType.MULTIPART_FORM_DATA_VALUE);

        if (shouldWrap) {
            // 使用 Spring 官方包装类，完美支持流的复用和缓存2M
            ContentCachingRequestWrapper wrapper = new ContentCachingRequestWrapper(request, 2 * 1024 * 1024);
            try {
                filterChain.doFilter(wrapper, response);
            } finally {
                // ContentCachingRequestWrapper 在下游读取时才缓存，必须在 doFilter 之后才能拿到内容
                log.debug("请求路径: {}, 请求体: {}", request.getRequestURI(), wrapper.getContentAsString());
            }
        } else {
            // 普通请求（GET、文件上传等）直接放行
            filterChain.doFilter(request, response);
        }
    }
}