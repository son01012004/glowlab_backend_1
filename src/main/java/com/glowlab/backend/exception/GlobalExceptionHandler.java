package com.glowlab.backend.exception;

import com.glowlab.backend.dto.response.MessageResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Xử lý các lỗi không tìm thấy (VD: Product not found, User not found)
    @ExceptionHandler({NoSuchElementException.class})
    public ResponseEntity<MessageResponse> handleNotFoundException(Exception ex) {
        log.error("Resource Not Found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new MessageResponse(ex.getMessage()));
    }

    // Xử lý các lỗi logic (VD: Cart is empty, Email already in use)
    @ExceptionHandler({RuntimeException.class, IllegalArgumentException.class})
    public ResponseEntity<MessageResponse> handleBadRequestException(Exception ex) {
        log.error("Bad Request / Logic Error: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new MessageResponse(ex.getMessage()));
    }

    // Bắt toàn bộ các lỗi server không lường trước được (tránh trắng trang)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<MessageResponse> handleGlobalException(Exception ex) {
        log.error("Internal Server Error: ", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new MessageResponse("Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau."));
    }
}