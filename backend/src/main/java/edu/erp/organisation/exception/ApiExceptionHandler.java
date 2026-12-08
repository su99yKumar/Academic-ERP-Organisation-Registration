package edu.erp.organisation.exception;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.*;
import org.springframework.dao.*;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.*;
import java.util.*;
@RestControllerAdvice
public class ApiExceptionHandler {
    private static final Logger log=LoggerFactory.getLogger(ApiExceptionHandler.class);
    public record ErrorBody(int status,String message,Map<String,String> fieldErrors){}
    private ResponseEntity<ErrorBody> error(HttpStatus status,String message){return ResponseEntity.status(status).body(new ErrorBody(status.value(),message,Map.of()));}
    @ExceptionHandler(ApiException.class) ResponseEntity<ErrorBody> domain(ApiException e){return error(e.status(),e.getMessage());}
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ErrorBody> fields(MethodArgumentNotValidException e){
        Map<String,String> errors=new LinkedHashMap<>();e.getBindingResult().getFieldErrors().forEach(f->errors.putIfAbsent(switch(f.getField()){case "websiteValid"->"website";case "phoneDigitsValid"->"hrPhone";default->f.getField();},f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(new ErrorBody(400,"Please correct the highlighted fields.",errors));
    }
    @ExceptionHandler({HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class,MissingServletRequestParameterException.class,HandlerMethodValidationException.class,ConstraintViolationException.class}) ResponseEntity<ErrorBody> invalid(Exception e){return error(HttpStatus.BAD_REQUEST,"Invalid request body, parameter, or value.");}
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class) ResponseEntity<ErrorBody> method(Exception e){return error(HttpStatus.METHOD_NOT_ALLOWED,"HTTP method not supported.");}
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class) ResponseEntity<ErrorBody> media(Exception e){return error(HttpStatus.UNSUPPORTED_MEDIA_TYPE,"Use application/json for request bodies.");}
    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class) ResponseEntity<ErrorBody> missing(Exception e){return error(HttpStatus.NOT_FOUND,"Endpoint not found.");}
    @ExceptionHandler({DataIntegrityViolationException.class,OptimisticLockingFailureException.class}) ResponseEntity<ErrorBody> conflict(Exception e){return error(HttpStatus.CONFLICT,"Record conflicts with existing data or has changed. Reload and retry.");}
    @ExceptionHandler({DataAccessResourceFailureException.class,CannotCreateTransactionException.class,QueryTimeoutException.class}) ResponseEntity<ErrorBody> unavailable(Exception e){return error(HttpStatus.SERVICE_UNAVAILABLE,"Database temporarily unavailable. Try again later.");}
    @ExceptionHandler(AccessDeniedException.class) ResponseEntity<ErrorBody> forbidden(Exception e){return error(HttpStatus.FORBIDDEN,"Permission denied.");}
    @ExceptionHandler(Exception.class) ResponseEntity<ErrorBody> unexpected(Exception e){log.error("Unexpected request failure: {}",e.getClass().getSimpleName());return error(HttpStatus.INTERNAL_SERVER_ERROR,"Unexpected server error.");}
}
