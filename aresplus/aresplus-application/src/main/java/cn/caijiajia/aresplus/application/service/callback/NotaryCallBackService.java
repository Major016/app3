package cn.caijiajia.aresplus.application.service.callback;

import cn.caijiajia.aresplus.application.service.callback.notary.NotaryCallBackEvent;
import cn.caijiajia.aresplus.application.service.callback.notary.NotaryCallBackEventFactory;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotaryCallBackService implements CallBackService {

    @Autowired
    private NotaryCallBackEventFactory notaryCallBackEventFactory;

    @Override
    public CommonResult callBack(String messageBody) {
        // 获取请求参数
        if(StringUtils.isBlank(messageBody)){
            return new CommonResult(false,-1,"回调信息不能为空");
        }
        NotaryCallBackEvent notaryCallBackEvent = notaryCallBackEventFactory.getInstance(messageBody);
        // 事件处理
        notaryCallBackEvent.deal(messageBody);
        return new CommonResult(true,0,"操作成功");
    }

}
