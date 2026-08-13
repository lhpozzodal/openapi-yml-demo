package br.com.exemplo.openapiyml.catalogo.adapter.in.web.exception;

import br.com.exemplo.openapiyml.catalogo.domain.exception.DuplicateSkuException;
import br.com.exemplo.openapiyml.catalogo.domain.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import static org.assertj.core.api.Assertions.assertThat;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void deveMapearNotFound() {
        ProblemDetail problem = handler.handleNotFound(new ResourceNotFoundException("x"));
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(problem.getDetail()).isEqualTo("x");
    }

    @Test
    void deveMapearConflict() {
        ProblemDetail problem = handler.handleConflict(new DuplicateSkuException("A"));
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
    }

    @Test
    void deveMapearIllegalArgument() {
        ProblemDetail problem = handler.handleIllegalArgument(new IllegalArgumentException("inválido"));
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getDetail()).isEqualTo("inválido");
    }

    @Test
    void deveMapearValidacaoComCampo() {
        BeanPropertyBindingResult binding = new BeanPropertyBindingResult(new Object(), "request");
        binding.addError(new FieldError("request", "sku", "não deve estar em branco"));
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, binding);

        ProblemDetail problem = handler.handleValidation(ex);

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getDetail()).contains("sku");
    }

    @Test
    void deveMapearValidacaoSemCampo() {
        BeanPropertyBindingResult binding = new BeanPropertyBindingResult(new Object(), "request");
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, binding);

        ProblemDetail problem = handler.handleValidation(ex);

        assertThat(problem.getDetail()).isEqualTo("Dados inválidos");
    }

    @Test
    void deveMapearTipoInvalido() {
        MethodArgumentTypeMismatchException ex = new MethodArgumentTypeMismatchException(
                "abc", java.util.UUID.class, "id", null, new IllegalArgumentException("formato inválido"));

        ProblemDetail problem = handler.handleTypeMismatch(ex);

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getDetail()).contains("id");
    }

    @Test
    void deveMapearIntegridadeComCausa() {
        DataIntegrityViolationException ex = new DataIntegrityViolationException(
                "constraint", new RuntimeException("Unique index or primary key violation: SKU"));

        ProblemDetail problem = handler.handleDataIntegrity(ex);

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(problem.getDetail()).contains("SKU");
        assertThat(problem.getProperties()).containsEntry("cause", RuntimeException.class.getName());
    }

    @Test
    void deveMapearIntegridadeSemMensagemNaCausa() {
        DataIntegrityViolationException ex = new DataIntegrityViolationException("constraint", new RuntimeException());

        ProblemDetail problem = handler.handleDataIntegrity(ex);

        assertThat(problem.getDetail()).isEqualTo("Violação de integridade dos dados");
    }

    @Test
    void deveMapearErroGenericoComCausaOriginal() {
        Exception ex = new RuntimeException("falha", new IllegalStateException("causa original"));

        ProblemDetail problem = handler.handleGenerico(ex);

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
        assertThat(problem.getDetail()).isEqualTo("causa original");
        assertThat(problem.getProperties()).containsEntry("cause", IllegalStateException.class.getName());
    }

    @Test
    void deveMapearErroGenericoSemMensagem() {
        ProblemDetail problem = handler.handleGenerico(new IllegalStateException());

        assertThat(problem.getDetail()).isEqualTo("IllegalStateException");
        assertThat(problem.getProperties()).containsEntry("cause", IllegalStateException.class.getName());
    }

    @Test
    void devePreservarStatusDeErroDoSpring() {
        ProblemDetail problem = handler.handleGenerico(new NoResourceFoundException(HttpMethod.GET, "/swagger-ui.html"));

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
    }
}
