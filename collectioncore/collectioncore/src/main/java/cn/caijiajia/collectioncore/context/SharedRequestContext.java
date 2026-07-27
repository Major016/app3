package cn.caijiajia.collectioncore.context;

import cn.caijiajia.collectioncore.common.req.OperatorInfoRequestDto;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/8 13:00
 */
public class SharedRequestContext {

    private static ThreadLocal<OperatorInfoRequestDto> operatorInfoRequestDtoThreadLocal = new ThreadLocal<OperatorInfoRequestDto>();

    public static void setOperatorInfo(OperatorInfoRequestDto operatorInfo) {
        operatorInfoRequestDtoThreadLocal.remove();
        if (operatorInfo != null) {
            operatorInfoRequestDtoThreadLocal.set(operatorInfo);
        }

    }

    public static OperatorInfoRequestDto getOperatorInfo() {
        return operatorInfoRequestDtoThreadLocal.get();
    }

}
