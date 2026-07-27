package cn.caijiajia.collectioncore.intercepter;

import cn.caijiajia.collectioncore.common.req.OperatorInfoRequestDto;
import cn.caijiajia.collectioncore.context.ServletContextUtils;
import cn.caijiajia.collectioncore.context.SharedRequestContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/8 12:40
 */

@Aspect
@Component
@Slf4j
public class RequestContextInterceptor {

    private static final String OPERATOR_ID = "operatorId";

    private static final String OPERATOR_NAME = "operatorName";

    private static final Integer HEADER_PARAMETER_ERROR_CODE = -11;

    private static final String HEADER_PARAMETER_ERROR_MSG = "header parameters invalid";

    private static final Integer SET_OPERATOR_ERROR_CODE = -12;

    private static final String SET_OPERATOR_ERROR_MSG = "set operator has a error";

    @Pointcut("execution(public * cn.caijiajia.collectioncore.controller..*(..)) && @annotation(cn.caijiajia.collectioncore.annotation.OperatorValidate)")
    public void controllerRequestPointcut() {

    }

    @Before(value = "controllerRequestPointcut()")
    public void before(JoinPoint joinPoint) {
        HttpServletRequest request = ServletContextUtils.getCurrentRequest();
        String operatorId = request.getHeader(OPERATOR_ID);
        String operatorName = request.getHeader(OPERATOR_NAME);
        try {
            if (StringUtils.isBlank(operatorId) || StringUtils.isBlank(operatorName)) {
                /*throw new AiCallErrorException(HEADER_PARAMETER_ERROR_CODE, HEADER_PARAMETER_ERROR_MSG);*/
            }
            OperatorInfoRequestDto operatorInfoRequestDto = new OperatorInfoRequestDto();
            operatorInfoRequestDto.setOperatorName(operatorName);
            operatorInfoRequestDto.setOperatorIp(ServletContextUtils.getIp());
            SharedRequestContext.setOperatorInfo(operatorInfoRequestDto);

        } catch (Exception ex) {
            log.error("request operatorId:{} operatorName:{}", operatorId, operatorName, ex);
            /*throw new AiCallErrorException(SET_OPERATOR_ERROR_CODE, SET_OPERATOR_ERROR_MSG);*/
        }

    }
}
