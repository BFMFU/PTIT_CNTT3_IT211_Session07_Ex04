package app.product.ex04.handler;

import app.product.ex04.exception.ResourceNotFoundException;
import app.product.ex04.response.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.logging.Logger;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger logger = Logger.getLogger(GlobalExceptionHandler.class.getName());

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex,
            WebRequest request) {

        // Ghi log cơ bản (log detail sẽ được @AfterThrowing xử lý)
        logger.warning("Resource not found: " + ex.getMessage());

        // Tạo ErrorResponse chuẩn - CHỈ MESSAGE, KHÔNG StackTrace
        ErrorResponse errorResponse = ErrorResponse.of(
                404,
                ex.getMessage(),
                request.getDescription(false).replace("uri=", "")
        );

        // Trả về HTTP 404 với JSON response
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception ex,
            WebRequest request) {

        // Log cảnh báo nhưng không expose StackTrace ra client
        logger.severe("Unexpected error: " + ex.getMessage());

        // Trả về thông báo chung mà không để lộ chi tiết
        ErrorResponse errorResponse = ErrorResponse.of(
                500,
                "Lỗi hệ thống nội bộ - Vui lòng liên hệ admin",
                request.getDescription(false).replace("uri=", "")
        );

        // Trả về HTTP 500 với JSON response
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

