package app.product.ex04.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

@Aspect
@Component
public class AuditLoggingAspect {

    // Logger riêng cho audit (ghi vào file)
    private static final Logger auditLogger = Logger.getLogger("AUDIT_LOG");

    // Static block để cấu hình logger
    static {
        try {
            // Tạo FileHandler ghi vào file logs/audit.log
            FileHandler fileHandler = new FileHandler("logs/audit.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            auditLogger.addHandler(fileHandler);
            auditLogger.setLevel(java.util.logging.Level.ALL);
        } catch (Exception e) {
            System.err.println("Không thể khởi tạo audit logger: " + e.getMessage());
        }
    }

    @AfterThrowing(
        pointcut = "execution(* app.product.ex04.service..*(..))",
        throwing = "exception"
    )
    public void logServiceException(JoinPoint joinPoint, Exception exception) {

        // Lấy thông tin chi tiết từ JoinPoint
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        // Xây dựng log message chi tiết (ghi vào file)
        StringBuilder logMessage = new StringBuilder();
        logMessage.append("\n")
                .append("═".repeat(80)).append("\n")
                .append("EXCEPTION CAUGHT IN SERVICE LAYER\n")
                .append("═".repeat(80)).append("\n")
                .append("Timestamp: ").append(LocalDateTime.now()).append("\n")
                .append("Location: ").append(className).append(".").append(methodName).append("\n")
                .append("Exception Type: ").append(exception.getClass().getName()).append("\n")
                .append("Exception Message: ").append(exception.getMessage()).append("\n")
                .append("Method Arguments: ").append(formatArguments(args)).append("\n")
                .append("\n--- STACK TRACE ---\n");

        // Append StackTrace (chi tiết cho internal debugging)
        for (StackTraceElement element : exception.getStackTrace()) {
            logMessage.append("\tat ").append(element).append("\n");
        }

        logMessage.append("═".repeat(80)).append("\n");

        // Ghi vào audit.log file
        auditLogger.severe(logMessage.toString());

        // In ra console cũng (development mode)
        System.err.println(logMessage);
    }

    private String formatArguments(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < args.length; i++) {
            if (args[i] == null) {
                sb.append("null");
            } else {
                sb.append(args[i].toString());
            }
            if (i < args.length - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}

