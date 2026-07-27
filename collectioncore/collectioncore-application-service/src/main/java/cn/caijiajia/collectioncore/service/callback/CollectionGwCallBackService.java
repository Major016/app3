package cn.caijiajia.collectioncore.service.callback;

import cn.caijiajia.collectioncore.common.resp.ResultDto;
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
 * @author xiongzixuan
 * @date 2021/7/30 4:21 下午
 */
@Service
@Slf4j
public class CollectionGwCallBackService implements TransmissionReceiveCallBack {

    @Autowired
    private CallBackServiceFactory callBackServiceFactory;


    @Override
    public GateWayMessageResponse receive(GateWayMessageRequest gateWayMessageRequest, Map<String, String> map) {
        ResultDto resultDto = null;
        try {
            CallBackService callBackService = callBackServiceFactory.getInstance(gateWayMessageRequest.getInterfaceId());
            resultDto = callBackService.callBack(gateWayMessageRequest.getMessageBody());
        } catch (Exception e) {
            log.error("接收到网关消息但内部处理异常,interfaceId:{},messageBody:{}",gateWayMessageRequest.getInterfaceId(),gateWayMessageRequest.getMessageBody(), e);
            resultDto = new ResultDto(500, "collectioncore内部处理异常");
        }
        return GateWayMessageResBuilder.success(JSON.toJSONString(resultDto));
    }
}
