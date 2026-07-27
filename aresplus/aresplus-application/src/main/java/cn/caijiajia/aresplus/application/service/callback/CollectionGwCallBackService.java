package cn.caijiajia.aresplus.application.service.callback;

import cn.caijiajia.aresplus.application.service.callback.CallBackService;
import cn.caijiajia.aresplus.application.service.callback.CallBackServiceFactory;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.fundgwcommon.util.GateWayMessageResBuilder;
import cn.caijiajia.fundgwfeign.receive.service.TransmissionReceiveCallBack;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author admin
 */
@Service
@Slf4j
public class CollectionGwCallBackService implements TransmissionReceiveCallBack {

    @Autowired
    private CallBackServiceFactory callBackServiceFactory;

    @Override
    public GateWayMessageResponse receive(GateWayMessageRequest gateWayMessageRequest, Map<String, String> map) {
        CommonResult commonResult =null;
        try {
            CallBackService callBackService = callBackServiceFactory.getInstance(gateWayMessageRequest.getInterfaceId());
            commonResult = callBackService.callBack(gateWayMessageRequest.getMessageBody());
        } catch (Exception e) {
            log.error("接收到网关消息但内部处理异常,interfaceId:{},messageBody:{}",gateWayMessageRequest.getInterfaceId(),gateWayMessageRequest.getMessageBody(), e);
            commonResult = new CommonResult(false,500, "aresplus内部处理异常");
        }
        return GateWayMessageResBuilder.success(JSON.toJSONString(commonResult));
    }
}
