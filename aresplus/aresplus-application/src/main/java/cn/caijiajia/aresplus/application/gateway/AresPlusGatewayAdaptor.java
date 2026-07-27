package cn.caijiajia.aresplus.application.gateway;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.domain.bo.notary.CollectionGwConfigBo;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.notary.NotaryChannelApiEnum;
import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.fundgwcommon.bo.MessageRequestHead;
import cn.caijiajia.fundgwfeign.send.service.TransmissionSendService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotNull;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

/**
 * 网关配置
 */
@Slf4j
@Component
public class AresPlusGatewayAdaptor {

    @Autowired
    private AppInfo appInfo;

    @Autowired
    private Configs config;

    @Autowired
    private TransmissionSendService transmissionSendService;


    /**
     * 网关客户端发送报文
     *
     * @param channel          channel
     * @param notaryChannelApiEnum 业务类型
     * @param req              报文请求
     * @return <K> 网关返回需要转换的类
     */
    public <T> T sendMsg(@NotNull(message = "渠道商不能为空") String channel, NotaryChannelApiEnum notaryChannelApiEnum,
                         String req, Class<T> clazz) {
        // 获取供应商的网关配置
        CollectionGwConfigBo collectionGwConfigBo = getCollectionGwConfig(channel, notaryChannelApiEnum);
        String appId = collectionGwConfigBo.getAppId();
        String interfaceId = collectionGwConfigBo.getInterfaceId();
        GateWayMessageRequest gateWayMessageRequest = buildGwReq(appId, interfaceId, req);
        GateWayMessageResponse gwResp = transmissionSendService.send(gateWayMessageRequest);
        if (!gwResp.getHead().isSuccess()) {
            log.warn("网关接口id:{},appId:{},req:{},resp:{},网关通信失败", interfaceId, appId, req, gwResp);
            String errorMsg = StringUtils.isNotBlank(gwResp.getHead().getErrorStr()) ? gwResp.getHead().getErrorStr() : gwResp.getHead().getDesc();
            throw new CjjClientException(gwResp.getHead().getCode(), errorMsg);
        }
        try {
            T resp = JSON.parseObject(gwResp.getMessageBody(), clazz);
            return resp;
        } catch (Exception e) {
            log.warn("{} message转换返回类异常,exception:{}", gwResp.getMessageBody(), e.getMessage());
            throw new CjjServerException(ErrorResponseConstant.GATEWAY_RESP_PARAM_TRANSFORM_ERROR_CODE, ErrorResponseConstant.GATEWAY_RESP_PARAM_TRANSFORM_ERROR_MSG);
        }
    }

    /**
     * 读取配置的接口信息
     *
     * @param channel
     * @param aiChannelApiEnum
     * @return
     */
    private CollectionGwConfigBo getCollectionGwConfig(String channel, NotaryChannelApiEnum aiChannelApiEnum) {
        Map<String, Map<String, String>> channelApiMapping = config.getChannelApiMapping();
        Map<String, String> apiMap = channelApiMapping.get(channel);
        return CollectionGwConfigBo.builder()
                .appId(apiMap.get("appId"))
                .interfaceId(apiMap.get(aiChannelApiEnum.getField()))
                .build();
    }

    /**
     * 封装网关请求报文
     *
     * @param interfaceId
     * @param appId
     * @param messageBody
     * @return
     */
    private GateWayMessageRequest buildGwReq(String appId, String interfaceId, String messageBody) {
        MessageRequestHead head = MessageRequestHead.builder()
                .uid(UUID.randomUUID().toString())
                .requestMsgId(UUID.randomUUID().toString())
                .createDate(DateUtils.convert2Str(new Date(), DateUtils.YMDHMS2))
                .sendSystem(appInfo.getAppName())
                .receiveSystem(appInfo.getAppName())
                .build();
        return GateWayMessageRequest.builder().appId(appId)
                .head(head)
                .messageBody(messageBody)
                .interfaceId(interfaceId)
                .build();
    }
}
