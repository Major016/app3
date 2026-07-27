package cn.caijiajia.textengine.chat.graph.admin.exp;

import cn.caijiajia.framework.exceptions.CjjException;

/**
 * CS-Flow 业务异常
 *
 * @author wuyongle
 * @date 2026-05-09
 */
public class CsFlowBizException extends CjjException {

    /**
     * 构造业务异常
     *
     * @param code 错误码
     */
    public CsFlowBizException(CsFlowErrorCode code) {
        super(422, code.getCode(), code.getMessage());

    }


    /**
     * 构造业务异常
     *
     * @param code 错误码
     * @param message 错误信息
     */
    public CsFlowBizException(int code, String message) {
        super(422, code, message);

    }


}