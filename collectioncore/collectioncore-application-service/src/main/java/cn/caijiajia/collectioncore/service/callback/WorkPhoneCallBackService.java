package cn.caijiajia.collectioncore.service.callback;


import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.service.callback.workphone.WorkPhoneCallBackEvent;
import cn.caijiajia.collectioncore.service.callback.workphone.WorkPhoneCallBackEventFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * @author xiongzixuan.
 * @date 2021/9/21.
 */
@Service
@Slf4j
public class WorkPhoneCallBackService implements CallBackService {


    @Autowired
    private WorkPhoneCallBackEventFactory workPhoneCallBackEventFactory;



    @Override
    public ResultDto callBack(String messageBody) {
        // 获取请求参数
        if(StringUtils.isBlank(messageBody)){
            return new ResultDto();
        }
        WorkPhoneCallBackEvent workPhoneCallBackEvent = workPhoneCallBackEventFactory.getInstance(messageBody);
        // 事件处理
        workPhoneCallBackEvent.deal(messageBody);
        return new ResultDto();
    }

}
