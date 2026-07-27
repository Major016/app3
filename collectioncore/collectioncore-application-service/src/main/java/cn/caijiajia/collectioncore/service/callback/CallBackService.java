package cn.caijiajia.collectioncore.service.callback;

import cn.caijiajia.collectioncore.common.req.CallBackRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;

/**
 * @author xiongzixuan.
 * @date 2021/9/21.
 */
public interface CallBackService{

    ResultDto callBack(String messageBody);
}
