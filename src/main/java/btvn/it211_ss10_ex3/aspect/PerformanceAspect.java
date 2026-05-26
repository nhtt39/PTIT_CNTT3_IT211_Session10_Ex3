package btvn.it211_ss10_ex3.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    // Bao bọc (Around) tất cả các phương thức nằm trong InventoryService
    @Around("execution(* btvn.it211_ss10_ex3.service.InventoryService.*(..))")
    public Object measureExecutionTimeAndHandleExceptions(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();

        try {
            // Cho phép phương thức gốc chạy và hứng kết quả
            Object result = joinPoint.proceed();

            long executionTime = System.currentTimeMillis() - start;

            // Đánh giá hiệu năng
            if (executionTime > 500) {
                log.warn("[Performance Alert] Hàm {} quá chậm ({} ms). Cần tối ưu lại logic!", methodName, executionTime);
            } else {
                log.info("Hàm {} chạy mất {} ms.", methodName, executionTime);
            }

            return result;

        } catch (IllegalArgumentException ex) {
            // Bắt lỗi nghiệp vụ -> log WARN
            log.warn("Lỗi nghiệp vụ tại hàm {}: {}", methodName, ex.getMessage());
            throw ex; // Re-throw để Controller báo cho người dùng

        } catch (Exception ex) {
            // Bắt lỗi hệ thống/DB -> log ERROR
            log.error("Lỗi hệ thống hoặc Database tại hàm {}: {}", methodName, ex.getMessage(), ex);
            throw ex;
        }
    }
}