package cn.fintecher.fplms.service.aspect;

import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * The type Department aspect.
 */
@Aspect
@Component
@Order(2)
@Slf4j
public class DepartmentAspect {

    @Autowired
    private HorizontalUltraViresAuth horizontalUltraViresAuth;

    /**
     * Save all department aspect.
     */
    @Pointcut(
            "execution(* cn.fintecher.fplms.service.repository.DepartmentRepository.save(..))||" +
                    "execution(* cn.fintecher.fplms.service.repository.DepartmentRepository.saveAll(..))||" +
                    "execution(* cn.fintecher.fplms.service.repository.DepartmentRepository.saveAndFlush(..))"
    )
    public void saveAllDepartmentAspect() {

    }


    /**
     * Do after.
     */
    @AfterReturning(pointcut = "saveAllDepartmentAspect()")
    public void doAfter() {
        new Thread(() -> {
            log.info("水平越权-更新部门redis");
            horizontalUltraViresAuth.createAuth();
            log.info("水平越权-更新部门redis成功");
        }).start();
    }


}
