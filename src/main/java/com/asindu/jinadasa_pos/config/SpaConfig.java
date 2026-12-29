package com.asindu.jinadasa_pos.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;
import java.time.Duration;

/**
 * Serves the built React app. Page addresses such as /orders/12 return index.html, so refreshing a page works.
 * Unknown API addresses and missing files still return 404.
 */
@Configuration
public class SpaConfig implements WebMvcConfigurer {
    private static final String STATIC = "classpath:/static/";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Vite puts a content hash in these file names, so they never change.
        registry.addResourceHandler("/assets/**").addResourceLocations(STATIC + "assets/")
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)));
        registry.addResourceHandler("/**").addResourceLocations(STATIC).setCacheControl(CacheControl.noCache())
                .resourceChain(false).addResolver(new PageResolver());
    }

    private static class PageResolver extends PathResourceResolver {
        @Override
        protected Resource getResource(String path, Resource location) throws IOException {
            Resource file = super.getResource(path, location);
            boolean page = !path.equals("api") && !path.startsWith("api/") && !path.contains(".");
            return file == null && page ? super.getResource("index.html", location) : file;
        }
    }
}
