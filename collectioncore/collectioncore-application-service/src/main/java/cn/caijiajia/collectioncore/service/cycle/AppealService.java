package cn.caijiajia.collectioncore.service.cycle;

import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.cycle.AppealStructMapper;
import cn.caijiajia.collectioncore.domain.bo.AppealBo;
import cn.caijiajia.collectioncore.domain.bo.AppealCallbackBo;
import cn.caijiajia.collectioncore.domain.exception.CjjClientException;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.XunhuanAppealLog;
import cn.caijiajia.collectioncore.producer.AppealProducer;
import cn.caijiajia.collectioncore.repository.cycle.XunhuanAppealLogBORepository;
import cn.caijiajia.collectioncore.util.HttpClientUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.config.RequestConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/05/04
 */
@Service
@Slf4j
public class AppealService {

    @Autowired
    private XunhuanAppealLogBORepository xunhuanAppealLogBORepository;

    @Autowired
    private AppealStructMapper appealStructMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private AppealProducer appealProducer;


    /**
     * 申诉
     * @param appealBo 参数
     * @return 结果
     * @throws IOException 异常
     */
    public ResultDto<Object> appeal(AppealBo appealBo) throws IOException {
        String tenant = appealBo.getTenant();
        XunhuanAppealLog xunhuanAppealLog = appealStructMapper.mapXunhuanAppealLog(appealBo);
        if (CollectionUtils.isNotEmpty(appealBo.getAttachment_url())) {
            xunhuanAppealLog.setAttachmentUrl(JSON.toJSONString(appealBo.getAttachment_url()));
        }
        //添加查询申诉流水
        xunhuanAppealLogBORepository.add(xunhuanAppealLog);
        //发起申诉
        String appealUrl = configs.getXunhuanUrlMap().get("appeal");
        Map<String, String> headersMap = buildHeaders(tenant);
        Map<String, Object> param = buildAppealParams(appealBo);
        log.info("appeal param[{}]", JSON.toJSONString(param));
        JSONObject appealResult = HttpClientUtil.httpPost(appealUrl, JSON.toJSONString(param), headersMap, JSONObject.class, RequestConfig.custom().setSocketTimeout(2000).setConnectTimeout(2000).build());
        log.info("appeal result[{}]", JSON.toJSONString(appealResult));
        if (appealResult.getInteger("code").equals(0)) {
            String appealId = appealResult.getJSONObject("data").getString("id");
            //更新申诉单号
            if (Objects.nonNull(xunhuanAppealLog.getId())) {
                xunhuanAppealLog.setAppealId(appealId);
                xunhuanAppealLogBORepository.update(xunhuanAppealLog);
            }
            ResultDto<Object> resultDto = new ResultDto<>();
            resultDto.setData(appealId);
            return resultDto;
        } else {
            return new ResultDto<>(appealResult.getInteger("code"), appealResult.getString("message"));
        }
    }

    public ResultDto<Object> queryAppealDetail(String id, String checklistId, String tenant) {
        String appealDetailUrl = configs.getXunhuanUrlMap().get("appeal-detail");
        StringBuilder urlBuild = new StringBuilder();
        urlBuild.append(appealDetailUrl);
        urlBuild.append("?checklist_id=");
        urlBuild.append(checklistId);
        urlBuild.append("&id=");
        urlBuild.append(id);
        Map<String, String> headersMap = buildHeaders(tenant);
        JSONObject appealDetailResult = HttpClientUtil.httpGet(urlBuild.toString(), headersMap, JSONObject.class);
        log.info("appeal detail result[{}]", JSON.toJSONString(appealDetailResult));
        if (appealDetailResult.getInteger("code").equals(0)) {
            JSONObject result = appealDetailResult.getJSONObject("data");
            ResultDto<Object> resultDto = new ResultDto<>();
            resultDto.setData(result);
            return resultDto;
        }
        return ResultDto.fail();
    }

    public ResultDto<Object> kfAppealCallback(AppealCallbackBo appealCallbackBo) {
        XunhuanAppealLog xunhuanAppealLog = xunhuanAppealLogBORepository.loadDataByAppealId(appealCallbackBo.getData().getAppeal_form_id());
        if (Objects.nonNull(xunhuanAppealLog)) {
            String exchange = configs.getBusinessMqMap().get(xunhuanAppealLog.getTenant());
            appealProducer.sendAppealCallBackMsg(exchange, appealCallbackBo);
            xunhuanAppealLog.setCallbackResult(JSON.toJSONString(appealCallbackBo));
            xunhuanAppealLogBORepository.update(xunhuanAppealLog);
        }
        return new ResultDto<>();
    }

    public Map<String, String> buildHeaders(String tenant) {
        Map<String, String> headers = new HashMap<>();
        String ak = configs.getBusinessAkMap().get(tenant);
        String secret = configs.getBusinessSecretMap().get(tenant);
        String timestamp = System.currentTimeMillis() + "";
        try {
            String appStr = "app:" + ak + ":" + secret;
            String bearer = "Bearer " + Base64.getEncoder().encodeToString(appStr.getBytes(StandardCharsets.UTF_8));
            headers.put("Authorization", bearer);
            headers.put("Account-Name", "admin_shuhe");
            headers.put("Timestamp", timestamp);
            headers.put("Content-Type", "application/json;charset=UTF-8");
            return headers;
        } catch (Exception e) {
            log.error("build xunhuan headers error", e);
            throw new CjjClientException(10001, "构建请求头异常");
        }
    }

    public Map<String, Object> buildAppealParams(AppealBo appealBo) {
        Map<String, Object> result = new HashMap<>();
        result.put("checklist_id", appealBo.getChecklist_id());
        result.put("staff_source_id", appealBo.getStaff_source_id());
        result.put("type_api_key", appealBo.getType_api_key());
        result.put("appeal_topic", appealBo.getAppeal_topic());
        if (StringUtils.isNotEmpty(appealBo.getAppeal_details())) {
            result.put("appeal_details", appealBo.getAppeal_details());
        }
        if (CollectionUtils.isNotEmpty(appealBo.getAttachment_url())) {
            result.put("attachment_url", appealBo.getAttachment_url());
        }
        return result;
    }

}
