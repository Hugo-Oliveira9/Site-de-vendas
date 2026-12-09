package br.com.metalnexo;

import br.com.metalnexo.anuncio.AnuncioNaoEncontradoException;
import br.com.metalnexo.anuncio.CodigoAcessoInvalidoException;
import br.com.metalnexo.anuncio.PlanoPremiumNecessarioException;
import br.com.metalnexo.usuario.AutenticacaoNecessariaException;
import br.com.metalnexo.usuario.ConflitoCadastroException;
import br.com.metalnexo.usuario.CredenciaisInvalidasException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        String message = errors.values().stream()
                .findFirst()
                .orElse("Revise os campos obrigatórios e tente novamente.");
        return new ApiErrorResponse(message, errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(violation ->
                errors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage()));
        String message = errors.values().stream()
                .findFirst()
                .orElse("Dados inválidos. Revise os campos informados.");
        return new ApiErrorResponse(message, errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleUnreadableMessage() {
        return new ApiErrorResponse(
                "Formato dos dados inválido. Verifique números e campos preenchidos.",
                Map.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleIllegalArgument(IllegalArgumentException ex) {
        return new ApiErrorResponse(ex.getMessage(), Map.of());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleMaxUploadSize() {
        return new ApiErrorResponse("A imagem deve ter no máximo 5 MB.", Map.of());
    }

    @ExceptionHandler(AnuncioNaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiErrorResponse handleNotFound(AnuncioNaoEncontradoException ex) {
        return new ApiErrorResponse(ex.getMessage(), Map.of());
    }

    @ExceptionHandler(CodigoAcessoInvalidoException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiErrorResponse handleForbidden(CodigoAcessoInvalidoException ex) {
        return new ApiErrorResponse(ex.getMessage(), Map.of());
    }

    @ExceptionHandler(ConflitoCadastroException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiErrorResponse handleConflict(ConflitoCadastroException ex) {
        return new ApiErrorResponse(ex.getMessage(), Map.of());
    }

    @ExceptionHandler({CredenciaisInvalidasException.class, AutenticacaoNecessariaException.class})
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiErrorResponse handleUnauthorized(RuntimeException ex) {
        return new ApiErrorResponse(ex.getMessage(), Map.of());
    }

    @ExceptionHandler(PlanoPremiumNecessarioException.class)
    @ResponseStatus(HttpStatus.PAYMENT_REQUIRED)
    public ApiErrorResponse handlePaymentRequired(PlanoPremiumNecessarioException ex) {
        return new ApiErrorResponse(ex.getMessage(), Map.of());
    }

    public record ApiErrorResponse(String message, Map<String, String> errors) {
    }
}
