package at.borrowhub.app;

import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;


@Configuration
public class FrontendRoutingConfig implements WebMvcConfigurer {

    private final WebProperties webProperties;

    public FrontendRoutingConfig(final WebProperties webProperties) {
        this.webProperties = webProperties;
    }

    @Override
    public void addResourceHandlers(final ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
            .addResourceLocations(webProperties.getResources().getStaticLocations())
            .resourceChain(true)
            .addResolver(new FrontendResourceResolver());
    }

    private static final class FrontendResourceResolver extends PathResourceResolver {

        @Override
        protected Resource getResource(final String resourcePath, final Resource location) throws IOException {
            Resource requested = super.getResource(resourcePath, location);
            if (requested != null || isApiPath(resourcePath)) {
                return requested;
            }
            return super.getResource("index.html", location);
        }

        private boolean isApiPath(final String resourcePath) {
            return resourcePath.equals("api") || resourcePath.startsWith("api/");
        }
    }
}
