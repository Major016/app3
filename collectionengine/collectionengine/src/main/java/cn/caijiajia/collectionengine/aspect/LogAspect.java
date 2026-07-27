package cn.caijiajia.collectionengine.aspect;

import cn.caijiajia.collectionengine.bo.CaseInfoBo;
import cn.caijiajia.collectionengine.configuration.Configs;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author xiongzixuan.
 * @date 2021/5/29.
 */
@Aspect
@Slf4j
@Component
public class LogAspect {

    @Autowired
    private Configs configs;


    /**
     * 分案切入点
     */
    @Pointcut("execution(* cn.caijiajia.collectionengine.service.CaseDecisionService.decision(..))")
    public void caseDecisionPointCut() {
    }


    /**
     * 分案输入项构建切入点
     */
    @Pointcut("execution(* cn.caijiajia.collectionengine.service.CaseDecisionFactsService.buildFacts(..))")
    public void buildFactsPointCut() {
    }


    /**
     * 分案跑bizFlow切入点
     */
    @Pointcut("execution(* cn.caijiajia.collectionengine.service.CaseDecisionService.runBizFlow(..))")
    public void runBizFlowPointCut() {
    }


    /**
     * 分案限流切入点
     */
    @Pointcut("execution(* cn.caijiajia.collectionengine.service.RateLimitService.rateLimit(..))")
    public void rateLimitPointCut() {
    }


    /**
     * 分案环绕通知
     *
     * @param jp
     * @return
     * @throws Throwable
     */
    @Around("caseDecisionPointCut()")
    public void caseDecisionAdvice(ProceedingJoinPoint jp) throws Throwable {
        long startTime = System.currentTimeMillis();
        jp.proceed();
        long endTime = System.currentTimeMillis();
        if (configs.getLogSwitch() == 1) {
            CaseInfoBo caseInfoBo = (CaseInfoBo) jp.getArgs()[0];
            log.info("案件号:{},uid:{},分案执行总时长:{}ms", caseInfoBo.getCaseId(), caseInfoBo.getUid(), endTime - startTime);
        }
    }

    /**
     * 分案构建输入项环绕通知
     *
     * @param jp
     * @return
     * @throws Throwable
     */
    @Around("buildFactsPointCut()")
    public void buildFactsAdvice(ProceedingJoinPoint jp) throws Throwable {
        long startTime = System.currentTimeMillis();
        jp.proceed();
        long endTime = System.currentTimeMillis();
        if (configs.getLogSwitch() == 1) {
            CaseInfoBo caseInfoBo = (CaseInfoBo) jp.getArgs()[0];
            log.info("案件号:{},uid:{},facts:{},分案构建输入项执行时长:{}ms", caseInfoBo.getCaseId(), caseInfoBo.getUid(), JSON.toJSONString(caseInfoBo.getFacts()), endTime - startTime);
        }
    }


    /**
     * 分案跑bizflow环绕通知
     *
     * @param jp
     * @return
     * @throws Throwable
     */
    @Around("runBizFlowPointCut()")
    public void runBizFlowAdvice(ProceedingJoinPoint jp) throws Throwable {
        long startTime = System.currentTimeMillis();
        jp.proceed();
        long endTime = System.currentTimeMillis();
        if (configs.getLogSwitch() == 1) {
            CaseInfoBo caseInfoBo = (CaseInfoBo) jp.getArgs()[0];
            log.info("案件号:{},uid:{},facts:{},分案跑bizflow执行时长:{}ms", caseInfoBo.getCaseId(), caseInfoBo.getUid(), JSON.toJSONString(caseInfoBo.getFacts()), endTime - startTime);
        }
    }

    /**
     * 分案限流环绕通知
     *
     * @param jp
     * @return
     * @throws Throwable
     */
    @Around("rateLimitPointCut()")
    public void rateLimitAdvice(ProceedingJoinPoint jp) throws Throwable {
        long startTime = System.currentTimeMillis();
        jp.proceed();
        long endTime = System.currentTimeMillis();
        if (configs.getLogSwitch() == 1) {
            log.info("分案限流执行时长:{}ms", endTime - startTime);
        }
    }


}
