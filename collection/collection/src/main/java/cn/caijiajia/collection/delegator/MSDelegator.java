package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.bo.outsource.MSCommonBo;
import cn.caijiajia.collection.common.req.mashang.BatchDeleteAudioRecordReq;
import cn.caijiajia.collection.common.req.mashang.BatchUpdateMetadataReq;
import cn.caijiajia.collection.common.req.mashang.OpenBatchCallListReq;
import cn.caijiajia.collection.common.req.mashang.OpenCallTaskReq;
import cn.caijiajia.collection.common.resp.mashang.*;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.domain.ColOutsourceTaskMock;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMockMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.rsa.RSAUtils;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.feign.constant.HttpMediaTypeConstant;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.collection.util.rsa.RSAUtils.genKeyPair;

/**
 * 马上消金
 */
@Component
@Slf4j
public class MSDelegator {
    @Autowired
    private Configs configs;

    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    // 创建任务接口START
    private static final String API_CREATE_TASK = "/outbound/openapi/v1/task/create";
    private static final String API_START_TASK = "/outbound/openapi/v1/task/start?taskCode=";

    public static final String API_GET_OUTBOUND_NO = "/outbound/openapi/v1/speech";
    public static final String API_GET_ROBOT = "/outbound/openapi/v1/robot";
    public static final String API_COMPLEMENT_TASK = "/outbound/openapi/v1/task/directCall";
    public static final String API_UPDATE_TASK = "/outbound/openapi/v1/task/updateMetadata";
    public static final String API_DELETE_TASK = "/outbound/openapi/v1/task/deleteAudioRecord";

    public static final String CONTENT_TYPE = "application/json; charset=utf-8";

    public static final String TASK_NAME = "MS_SH_CT_TASK";

    public static final String DEVELOPER_MSG = "马上AI - ";


    @Autowired
    private ColOutsourceTaskMockMapper colOutsourceTaskMockMapper;

    /**
     * 任务创建
     */
    public OpenCallTaskResp createCallTask(C2OParamConf.OutSourceConf conf) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("mashang_ai");
        Map<String, String> headers = generateHeaders(outSourceParamConf);
        OpenCallTaskReq callTaskReq = OpenCallTaskReq.builder()
                .taskName(Joiner.on("_").join(TASK_NAME, conf.getQueueId(), DateUtils.convert2Str(new Date(), DateUtils.YMDHMS)))
                .taskType(1)
                .outboundExpireDate(DateUtils.convert2Str(new Date(), DateUtils.YMD2))
                .outboundStrategy(2)
                .outboundLevel(5)
                // TODO
                .unoutboundStartTime("09:00")
                .unoutboundEndTime("21:00")
                .robotId(conf.getRobotId())
                .robotName(conf.getRobotName())
                .outboundNo(getOutboundNo(headers))
                .outboundTimeInterval("[\"09:00-12:00\",\"14:00-21:00\"]")
                .outboundCircleType(1)
                .outboundCircleValue("1,2,3,4,5,6,7")
                .aiSeatsNum(5)
                .aiSeatsFlag(1)
                .recallStatus("3,5,6,7,8,9,10,11,12,13,14,15,16,17,18,0")
                .maxRecallTimes(4)
                .recallPeriodMin(2*60)
                .blacklistGroupIds(StringUtils.join(configs.getMaShangBlackList(),","))
                .build();

        String responseString = httpClientServiceTemplate.doPostJson("egressgateway",
                outSourceParamConf.getApi() + API_CREATE_TASK,
                JSON.toJSONString(callTaskReq),
                headers,
                HttpMediaTypeConstant.MEDIA_TYPE_JSON);

        return JSON.parseObject(responseString, OpenCallTaskResp.class);

    }


    /**
     * 生成请求headers
     */
    private Map<String, String> generateHeaders(OutSourceParamConf outSourceParamConf) {
        String appId = outSourceParamConf.getApiMashangAppId();
        String timestamp = StringUtils.isNotBlank(outSourceParamConf.getApiMashangTimestamp())
                ? outSourceParamConf.getApiMashangTimestamp()
                : System.currentTimeMillis() + "";
        String sign = StringUtils.isNotBlank(outSourceParamConf.getApiMashangSign())
                ? outSourceParamConf.getApiMashangSign()
                : RSAUtils.sign((appId + timestamp).getBytes(), outSourceParamConf.getApiMashangPrivateKey());

        Map<String, String> headers = Maps.newHashMap();
        headers.put("Content-Type", CONTENT_TYPE);
        headers.put("appId", appId);
        headers.put("timestamp", timestamp);
        headers.put("sign", sign);
        return headers;
    }


    /**
     * 添加名单
     */
    public OpenBatchCallListResp complementTask(List<OpenBatchCallListReq.TaskInfoBO> taskInfos, String taskCode) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("mashang_ai");
        Map<String, String> headers = generateHeaders(outSourceParamConf);

        List<OpenBatchCallListReq.OpenCallListDTO> callList = taskInfos.stream()
                .map(TaskInfoBO -> OpenBatchCallListReq.OpenCallListDTO.builder()
                        .name(TaskInfoBO.getName())
                        .audioRecordCode(TaskInfoBO.getAudioRecordCode())
                        .phoneNumber(TaskInfoBO.getPhoneNumber())
                        .extendInfos(JSON.toJSON(TaskInfoBO))
                        .build())
                .collect(Collectors.toList());


        OpenBatchCallListReq openBatchCallListReq = OpenBatchCallListReq.builder()
                .taskCode(taskCode)
                .list(callList)
                .build();
        if (configs.getSaveReqFlag() == 1) {
            try {
                List<ColOutsourceTaskMock> colOutsourceTaskMockList
                        = openBatchCallListReq.getList()
                        .stream()
                        .map(item -> {
                            ColOutsourceTaskMock colOutsourceTaskMock = new ColOutsourceTaskMock();
                            colOutsourceTaskMock.setAcctUid(item.getAudioRecordCode());
                            colOutsourceTaskMock.setSourceId("MASHANG");
                            colOutsourceTaskMock.setType("old");
                            colOutsourceTaskMock.setUploadJson(JSON.toJSONString(item));
                            colOutsourceTaskMock.setEnterNumDate(Long.parseLong(DateUtils.convert2Str(new Date())));
                            return colOutsourceTaskMock;
                        })
                        .collect(Collectors.toList());
                colOutsourceTaskMockMapper.batchInsert(colOutsourceTaskMockList);
            } catch (Exception e) {
                log.warn("插入mashang mock数据异常：", e);
            }
        }

        return JSON.parseObject(
                httpClientServiceTemplate.doPostJson("egressgateway",
                        outSourceParamConf.getApi() + API_COMPLEMENT_TASK,
                        JSON.toJSONString(openBatchCallListReq),
                        headers,
                        HttpMediaTypeConstant.MEDIA_TYPE_JSON),
                OpenBatchCallListResp.class
        );
    }

    /**
     * 启动任务
     */
    public StartTaskResp startTask(String taskCode) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("mashang_ai");
        Map<String, String> headers = generateHeaders(outSourceParamConf);

        return JSON.parseObject(
                httpClientServiceTemplate.doPostJson("egressgateway",
                        outSourceParamConf.getApi() + API_START_TASK + taskCode,
                        JSON.toJSONString(new Object()),
                        headers,
                        HttpMediaTypeConstant.MEDIA_TYPE_JSON),
                StartTaskResp.class
        );

    }


    /**
     * 更新名单
     */
    public BatchUpdateCallListResp updateCallTask (List<OpenBatchCallListReq.TaskInfoBO> taskInfos, String taskCode) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("mashang_ai");
        Map<String, String> headers = generateHeaders(outSourceParamConf);

        List<BatchUpdateMetadataReq.UpdateMetadataCallListDTO> callList = taskInfos.stream()
                .map(TaskInfoBO -> BatchUpdateMetadataReq.UpdateMetadataCallListDTO.builder()
                        .audioRecordCode(TaskInfoBO.getAudioRecordCode())
                        .extendInfos(JSON.toJSON(TaskInfoBO))
                        .build())
                .collect(Collectors.toList());

        BatchUpdateMetadataReq updateMetadataReq = BatchUpdateMetadataReq.builder()
                .taskCode(taskCode)
                .list(callList)
                .build();


        return JSON.parseObject(
                httpClientServiceTemplate.doPostJson("egressgateway",
                        outSourceParamConf.getApi() + API_UPDATE_TASK,
                        JSON.toJSONString(updateMetadataReq),
                        headers,
                        HttpMediaTypeConstant.MEDIA_TYPE_JSON),
                BatchUpdateCallListResp.class
        );
    }


    /**
     * 删除名单
     */
    public BatchUpdateCallListResp deleteCallTask(List<String> cusNoList, String taskCode) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("mashang_ai");
        Map<String, String> headers = generateHeaders(outSourceParamConf);

        BatchDeleteAudioRecordReq deleteAudioRecordReq = BatchDeleteAudioRecordReq.builder()
                .taskCode(taskCode)
                .list(cusNoList)
                .build();


        return JSON.parseObject(
                httpClientServiceTemplate.doPostJson("egressgateway",
                        outSourceParamConf.getApi() + API_DELETE_TASK,
                        JSON.toJSONString(deleteAudioRecordReq),
                        headers,
                        HttpMediaTypeConstant.MEDIA_TYPE_JSON),
                BatchUpdateCallListResp.class
        );
    }



    /**
     * 获取外呼号码组
     */
    private String getOutboundNo(Map<String, String> headers) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("mashang_ai");

        MSCommonResp outboundNoResp = JSON.parseObject(
                httpClientServiceTemplate.doGet("egressgateway",
                        outSourceParamConf.getApi() + API_GET_OUTBOUND_NO,
                        null,
                        headers,
                        HttpMediaTypeConstant.MEDIA_TYPE_JSON),
                MSCommonResp.class
        );

        if (outboundNoResp != null && outboundNoResp.getData() != null) {
            try {
                List<MSCommonBo> commonBos = JSON.parseArray(outboundNoResp.getData().toJSONString(), MSCommonBo.class);
                return commonBos.get(0).getValue();
            } catch (Exception e) {
                throw new CjjClientException(1, DEVELOPER_MSG + "解析外呼号码信息异常 " + e);
            }
        }

        throw new CjjClientException(1, DEVELOPER_MSG + "未获取到外呼号码信息");
    }


    /**
     * 获取机器人信息
     */
    private String getRobotInfo(Map<String, String> headers, String robotName) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("mashang_ai");

        MSCommonResp robotInfoResp = JSON.parseObject(
                httpClientServiceTemplate.doGet("egressgateway",
                        outSourceParamConf.getApi() + API_GET_ROBOT + "?robotName=" + robotName,
                        null,
                        headers,
                        HttpMediaTypeConstant.MEDIA_TYPE_JSON),
                MSCommonResp.class
        );

        String robotId = null;
        if (robotInfoResp != null && robotInfoResp.getData() != null) {
            List<MSCommonBo> commonBos = JSON.parseArray(robotInfoResp.getData().toJSONString(), MSCommonBo.class);
            Map<String, String> robotInfoMap = new HashMap<>(commonBos.stream().collect(Collectors.toMap(MSCommonBo::getLabel, MSCommonBo::getValue, (key1, key2) -> key2)));
            if (robotInfoMap.containsKey(robotName)) {
                robotId = robotInfoMap.get(robotName);
            }
        }

        if (StringUtils.isBlank(robotId)) {
            throw new CjjClientException(1, DEVELOPER_MSG + "未获取到机器人信息，机器人名称：" + robotName);
        }
        return robotId;
    }


}
