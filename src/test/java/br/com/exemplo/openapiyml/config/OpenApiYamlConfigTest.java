package br.com.exemplo.openapiyml.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockServletContext;
import org.springframework.web.context.support.GenericWebApplicationContext;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OpenApiYamlConfigTest {

    private final OpenApiYamlConfig config = new OpenApiYamlConfig();

    @Test
    void deveCarregarContratoYaml() {
        assertThat(config.openAPI().getInfo().getTitle()).isEqualTo("API de Produtos");
        assertThat(config.carregarContrato("openapi/openapi.yml").getInfo().getTitle())
                .isEqualTo("API de Produtos");
    }

    @Test
    void deveFalharQuandoArquivoNaoExiste() {
        assertThatThrownBy(() -> config.carregarContrato("openapi/inexistente.yml"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Não foi possível ler");
    }

    @Test
    void deveFalharQuandoYamlForInvalido() {
        assertThatThrownBy(() -> config.carregarContrato("openapi/invalido.yml"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("openapi.yml inválido");
    }

    @Test
    void deveRegistrarHandlerDoYaml() {
        GenericWebApplicationContext context = new GenericWebApplicationContext();
        context.refresh();
        ResourceHandlerRegistry registry = new ResourceHandlerRegistry(context, new MockServletContext());
        config.addResourceHandlers(registry);
        assertThat(registry.hasMappingForPattern("/openapi.yml")).isTrue();
    }
}
