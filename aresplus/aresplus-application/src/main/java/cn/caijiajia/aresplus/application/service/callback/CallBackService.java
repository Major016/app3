package cn.caijiajia.aresplus.application.service.callback;

import cn.caijiajia.aresplus.dto.resp.CommonResult;

/**
 * @author xiongzixuan.
 * CallBackService
 * @date 2021/9/21.
 */
public interface CallBackService {

    /**
     * 回调
     * @param messageBody messageBody
     * @return CommonResult
     */
    CommonResult callBack(String messageBody);
}
