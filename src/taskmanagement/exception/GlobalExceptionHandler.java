package taskmanagement.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import taskmanagement.comment.exception.CommentNotFoundException;
import taskmanagement.comment.exception.CommentRequestNotAuthorizedException;
import taskmanagement.exception.dto.ErrorResponse;
import taskmanagement.exception.dto.FieldError;
import taskmanagement.exception.dto.FieldErrorResponse;
import taskmanagement.task.exception.TaskAccessNotAuthorizedException;
import taskmanagement.task.exception.TaskNotFoundException;
import taskmanagement.token.exception.RevokedTokenException;
import taskmanagement.token.exception.TokenNotAuthorizedException;
import taskmanagement.user.exception.EmailAlreadyExistsException;
import taskmanagement.user.exception.UserNotFoundException;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<FieldErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
                HttpStatus status = HttpStatus.BAD_REQUEST;
                List<FieldError> validationErrors = ex.getBindingResult().getFieldErrors()
                                .stream()
                                .map(err -> new FieldError(err.getField(), err.getDefaultMessage()))
                                .toList();

                return ResponseEntity.status(status).body(
                                new FieldErrorResponse(
                                                status.value(),
                                                status.getReasonPhrase(),
                                                "Invalid data!",
                                                LocalDateTime.now(),
                                                validationErrors));
        }

        @ExceptionHandler(EmailAlreadyExistsException.class)
        public ResponseEntity<ErrorResponse> handleEmailAlreadyExists(EmailAlreadyExistsException ex) {
                HttpStatus status = HttpStatus.CONFLICT;
                return ResponseEntity.status(status).body(
                                new ErrorResponse(
                                                status.value(),
                                                status.getReasonPhrase(),
                                                ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(UserNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex) {
                HttpStatus status = HttpStatus.NOT_FOUND;
                return ResponseEntity.status(status).body(
                                new ErrorResponse(
                                                status.value(),
                                                status.getReasonPhrase(),
                                                ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(TaskNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleTaskNotFound(TaskNotFoundException ex) {
                HttpStatus status = HttpStatus.NOT_FOUND;
                return ResponseEntity.status(status).body(
                                new ErrorResponse(
                                                status.value(),
                                                status.getReasonPhrase(),
                                                ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(TaskAccessNotAuthorizedException.class)
        public ResponseEntity<ErrorResponse> handleTaskAssignNotAuthorized(TaskAccessNotAuthorizedException ex) {
                HttpStatus status = HttpStatus.FORBIDDEN;
                return ResponseEntity.status(status).body(
                                new ErrorResponse(
                                                status.value(),
                                                status.getReasonPhrase(),
                                                ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(CommentNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleCommentNotFound(CommentNotFoundException ex) {
                HttpStatus status = HttpStatus.NOT_FOUND;
                return ResponseEntity.status(status).body(
                                new ErrorResponse(
                                                status.value(),
                                                status.getReasonPhrase(),
                                                ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(CommentRequestNotAuthorizedException.class)
        public ResponseEntity<ErrorResponse> handleCommentRequestNotAuthorized(
                        CommentRequestNotAuthorizedException ex) {
                HttpStatus status = HttpStatus.FORBIDDEN;
                return ResponseEntity.status(status).body(
                                new ErrorResponse(
                                                status.value(),
                                                status.getReasonPhrase(),
                                                ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(RevokedTokenException.class)
        public ResponseEntity<ErrorResponse> handleRevokedToken(
                RevokedTokenException ex) {
                HttpStatus status = HttpStatus.UNAUTHORIZED;
                return ResponseEntity.status(status).body(
                        new ErrorResponse(
                                status.value(),
                                status.getReasonPhrase(),
                                ex.getMessage(),
                                LocalDateTime.now()));
        }

        @ExceptionHandler(TokenNotAuthorizedException.class)
        public ResponseEntity<ErrorResponse> handleTokenUnAuthorized(
                TokenNotAuthorizedException ex) {
                HttpStatus status = HttpStatus.FORBIDDEN;
                return ResponseEntity.status(status).body(
                        new ErrorResponse(
                                status.value(),
                                status.getReasonPhrase(),
                                ex.getMessage(),
                                LocalDateTime.now()));
        }
}
