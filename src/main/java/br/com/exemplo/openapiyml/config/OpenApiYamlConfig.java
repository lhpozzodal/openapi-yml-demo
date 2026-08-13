package br.com.exemplo.openapiyml.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class OpenApiYamlConfig implements WebMvcConfigurer {

    @Bean
    public OpenAPI openAPI() {
        return carregarContrato("openapi/openapi.yml");
    }

    OpenAPI carregarContrato(String classpathLocation) {
        try (var in = new ClassPathResource(classpathLocation).getInputStream()) {
            ParseOptions options = new ParseOptions();
            options.setResolve(true);
            String yaml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            SwaggerParseResult result = new OpenAPIV3Parser().readContents(yaml, null, options);
            if (result.getOpenAPI() == null) {
                throw new IllegalStateException("openapi.yml inválido: " + result.getMessages());
            }
            return result.getOpenAPI();
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível ler o contrato OpenAPI", ex);
        }
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/openapi.yml")
                .addResourceLocations("classpath:/openapi/")
                .setCachePeriod(0);
    }
}
