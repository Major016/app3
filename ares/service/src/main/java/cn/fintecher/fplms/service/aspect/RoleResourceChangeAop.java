package cn.fintecher.fplms.service.aspect;

import cn.fintecher.fplms.service.service.RoleService;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * RoleResourceChangeAop
 *
 * @Author: qijigui
 * @Date: 2018 -09-12 09:12
 * @Description:
 */
@Aspect
@Component
@Order(1)
public class RoleResourceChangeAop {

    @Autowired
    private RoleService roleService;


    /**
     * Save role resource.
     */
    @Pointcut("execution(public * cn.fintecher.fplms.service.web.RoleController.roleAttachResource(..))")
    public void saveRoleResource() {
    }

    /**
     * Do after.
     *
     * @param ret the ret
     */
    @AfterReturning(returning = "ret", pointcut = "saveRoleResource()")
    public void doAfter(Object ret) {
        Thread thread = new Thread(() -> roleService.refreshRoleResourceCache());
        thread.start();

    }


}
