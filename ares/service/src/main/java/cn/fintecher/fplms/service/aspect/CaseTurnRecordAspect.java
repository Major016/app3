package cn.fintecher.fplms.service.aspect;

import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.service.CaseTurnRecordService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;


/**
 * The type Case turn record aspect.
 */
@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class CaseTurnRecordAspect {

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    @Autowired
    private SwitchConfigs switchConfigs;


    /**
     * Save all case turn record aspect.
     */
    @Pointcut("execution(* cn.fintecher.fplms.service.service.CaseTurnRecordService.saveAllCaseTurnRecord(..))||" +
            "execution(* cn.fintecher.fplms.service.service.OutSourceTurnRecordService.saveOutCaseTurnRecord(..))")
    public void saveAllCaseTurnRecordAspect() {
    }


    /**
     * Save all case turn record around object.
     *
     * @param jp the jp
     * @return the object
     * @throws Throwable the throwable
     */
    @Around("saveAllCaseTurnRecordAspect()")
    public Object saveAllCaseTurnRecordAround(ProceedingJoinPoint jp) throws Throwable {
        if(switchConfigs.getCaseTurnInTimeSwitch()==1){
            Object[] args = jp.getArgs();
            List<CaseTurnRecord> caseTurnRecords = (List<CaseTurnRecord>) args[0];
            caseTurnRecords.forEach(caseTurnRecord -> caseTurnRecordService.setCaseTurnInTime(caseTurnRecord));
        }
        return jp.proceed();
    }





}
