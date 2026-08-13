package br.com.exemplo.openapiyml.catalogo.adapter.in.web.exception;

import br.com.exemplo.openapiyml.catalogo.domain.exception.DuplicateSkuException;
import br.com.exemplo.openapiyml.catalogo.domain.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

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
}
