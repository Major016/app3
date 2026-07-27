package cn.caijiajia.collectionchannel.application.service.repair;

import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiKey;
import cn.caijiajia.collectionchannel.application.util.PinAnApiUtil;
import cn.caijiajia.collectionchannel.dto.req.lostcontactrepair.QueryVirtualNumberReq;
import cn.caijiajia.collectionchannel.dto.req.repair.RepairLosserDataItem;
import cn.caijiajia.collectionchannel.dto.req.repair.RepairLosserReq;
import cn.caijiajia.collectionchannel.dto.req.repair.RepairResultQueryReq;
import cn.caijiajia.collectionchannel.dto.resp.lostcontactrepair.QueryVirtualNumberResp;
import cn.caijiajia.collectionchannel.dto.resp.repair.RepairLosserResp;
import cn.caijiajia.collectionchannel.dto.resp.repair.RepairResultQueryResp;
import cn.caijiajia.collectionchannel.infrastructure.configuration.Configs;
import cn.caijiajia.collectionchannel.infrastructure.dto.LostContactRepairConfig;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 平安金服API代理 - 通过RestTemplate调用外部API
 * <p>
 * 使用配置驱动的URL映射方式，类似于telmarketmgr:
 * - 逻辑key: "pinan:post:acquire_virtual_no:address"
 * - 实际URL存储在Diamond配置中
 * - 灵活的URL管理，无需重新部署即可更换API地址
 *
 * @author generated
 * @date 2026/03/10
 */
@Slf4j
@Service
public class PinanApiProxy {

    private static final String PINAN_CONFIG_KEY = "PINAN";
    private static final String ACQUIRE_VIRTUAL_NO_URL_KEY = "pinan:post:acquire_virtual_no:address";
    private static final String REPAIR_LOSSER_URL_KEY = "pinan:post:repair_losser:address";
    private static final String REPAIR_RESULT_URL_KEY = "pinan:post:repair_result:address";

    @Resource
    private Configs configs;

    @Resource
    private RestTemplate restTemplate;

    /**
     * 从PinAn网关获取虚拟号（完整的代理方法）
     * <p>
     * 完整的请求构建和签名都在此方法内处理：
     * - 加载PinAn配置 (userName, paKey)
     * - 构建签名: MD5(userName + virtualId + showNumber + paKey)
     * - 调用PinAn网关
     * <p>
     * Step 18-19: 调用出口网关 → 平安金服
     * Step 20-21: 平安金服返回虚拟号 → 出口网关返回
     *
     * @param virtualId  虚拟ID (来自ares)
     * @param showNumber 外显号码 (来自ares)
     * @return 虚拟号响应，包含virtualNo(对应ares的virtualCode)
     */
    public QueryVirtualNumberResp acquirePinAnVirtualNumber(String virtualId, String showNumber) {
        try {
            log.info("获取虚拟号: virtualId={}, showNumber={}", virtualId, showNumber);

            // 加载PinAn配置
            LostContactRepairConfig config = getRequiredConfig();
            if (StringUtils.isBlank(config.getUserName()) || StringUtils.isBlank(config.getPaKey())) {
                log.warn("失联修复配置不存在或不完整");
                return QueryVirtualNumberResp.fail("-1", "系统配置缺失");
            }

            // 构建调用平安金服的请求 - 使用PinAnApiUtil生成签名
            QueryVirtualNumberReq pinanRequest = new QueryVirtualNumberReq();
            pinanRequest.setUserName(config.getUserName());
            pinanRequest.setVirtualId(virtualId);
            pinanRequest.setShowNumber(showNumber);

            // 使用PinAnApiUtil生成签名
            String signature = PinAnApiUtil.generateSigFromObject(pinanRequest, config.getPaKey());
            pinanRequest.setSig(signature);

            log.debug("构建平安请求: userName={}, virtualId={}, showNumber={}, sig={}",
                    config.getUserName(), virtualId, showNumber, signature);

            // 调用平安网关接口获取虚拟号
            return queryVirtualNumber(pinanRequest);

        } catch (Exception e) {
            log.warn("获取虚拟号失败", e);
            return QueryVirtualNumberResp.fail("-1", "获取虚拟号失败");
        }
    }

    /**
     * 调用平安金服获取中间号接口
     * <p>
     * 使用配置驱动的URL，通过Diamond管理，支持动态调整
     *
     * @param request 查询虚拟号请求，包含userName, virtualId, showNumber, sig
     * @return 虚拟号响应
     */
    @HttpClientApiConfig(key = HttpClientApiKey.QUERY_VIRTUAL_NUMBER)
    public QueryVirtualNumberResp queryVirtualNumber(QueryVirtualNumberReq request) {
        Map<String, String> httpUrlMapping = configs.getLostContactHttpUrlMapping();

        // 检查配置是否存在
        if (MapUtils.isEmpty(httpUrlMapping)) {
            log.warn("配置缺失: HTTP请求地址映射不存在");
            return QueryVirtualNumberResp.fail("-1", "系统配置缺失");
        }

        // 获取平安API的实际URL
        String url = httpUrlMapping.get(ACQUIRE_VIRTUAL_NO_URL_KEY);
        if (StringUtils.isBlank(url)) {
            log.warn("配置缺失: 平安金服中间号接口URL未配置");
            return QueryVirtualNumberResp.fail("-1", "系统配置缺失");
        }

        try {
            log.info("调用平安金服中间号接口: url={}, userName={}, virtualId={}, showNumber={}",
                    url, request.getUserName(), request.getVirtualId(), request.getShowNumber());

            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 使用RestTemplate调用外部API (避免内部tracing参数被添加到请求)
            HttpEntity<String> httpEntity = new HttpEntity<>(JSON.toJSONString(request), headers);
            String response = restTemplate.postForObject(url, httpEntity, String.class);

            // 解析响应
            QueryVirtualNumberResp resp = JSON.parseObject(response, QueryVirtualNumberResp.class);

            if (resp != null && resp.isSuccess()) {
                log.info("平安金服返回成功: virtualNo={}", resp.getVirtualNo());
                return resp;
            }

            log.warn("平安金服返回失败: code={}, msg={}",
                    resp != null ? resp.getCode() : "null",
                    resp != null ? resp.getMsg() : "无响应");

            return QueryVirtualNumberResp.fail("-1", "绑定号码失败");

        } catch (Exception e) {
            log.warn("调用平安金服异常", e);
            return QueryVirtualNumberResp.fail("-1", "绑定号码失败");
        }
    }

    /**
     * 调用修复失联接口
     *
     * @param request request
     * @return RepairLosserResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.REPAIR_LOSSER)
    public RepairLosserResp repairLosser(RepairLosserReq request) {
        String url = getRequiredUrl(REPAIR_LOSSER_URL_KEY);
        LostContactRepairConfig config = getRequiredConfig();

        String userName = getRequiredConfigValue(config.getUserName(), "userName");
        String opCode = getRequiredConfigValue(config.getOpCode(), "opCode");
        String paKey = getRequiredConfigValue(config.getPaKey(), "paKey");

        request.setUserName(userName);
        request.setOpCode(opCode);

        try {
            String salt = configs.getLostContactSalt();
            encryptSensitiveFields(request, salt);
            request.setSig(PinAnApiUtil.generateSigFromObject(request, paKey));

            int dataSize = request.getDataList() == null ? 0 : request.getDataList().size();
            log.info("调用修复失联API, url: {}, userName: {}, batchNo: {}, dataSize: {}",
                    url, request.getUserName(), request.getBatchNo(), dataSize);

            HttpEntity<String> httpEntity = new HttpEntity<>(JSON.toJSONString(request), buildJsonHeaders());
            log.info("PINAN repair losser final request body={}", JSON.toJSONString(request));

            String responseBody = restTemplate.postForObject(url, httpEntity, String.class);
            RepairLosserResp response = JSON.parseObject(responseBody, RepairLosserResp.class);
            if (response == null) {
                log.warn("修复失联API响应体为空");
                throw new RuntimeException("修复失联API响应体为空");
            }
            return response;
        } catch (Exception e) {
            log.warn("修复失联API调用失败", e);
            throw new RuntimeException("修复失联API调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 调用修复结果查询接口
     *
     * @param request request
     * @return RepairResultQueryResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.REPAIR_QUERY)
    public RepairResultQueryResp queryRepairResult(RepairResultQueryReq request) {
        String url = getRequiredUrl(REPAIR_RESULT_URL_KEY);
        LostContactRepairConfig config = getRequiredConfig();

        String userName = getRequiredConfigValue(config.getUserName(), "userName");
        String paKey = getRequiredConfigValue(config.getPaKey(), "paKey");
        request.setUserName(userName);

        try {
            request.setSig(PinAnApiUtil.generateSigFromObject(request, paKey));

            log.info("调用获取补全数据API, url: {}, userName: {}, batchNo: {}, sig: {}",
                    url, request.getUserName(), request.getBatchNo(), request.getSig());

            HttpEntity<String> httpEntity = new HttpEntity<>(JSON.toJSONString(request), buildJsonHeaders());
            log.info("PINAN repair result final request body={}", JSON.toJSONString(request));

            String responseBody = restTemplate.postForObject(url, httpEntity, String.class);
            RepairResultQueryResp response = JSON.parseObject(responseBody, RepairResultQueryResp.class);
            if (response == null) {
                log.warn("获取补全数据API响应体为空");
                throw new RuntimeException("获取补全数据API响应体为空");
            }
            return response;
        } catch (Exception e) {
            log.warn("获取补全数据API调用失败", e);
            throw new RuntimeException("获取补全数据API调用失败: " + e.getMessage(), e);
        }
    }

    private LostContactRepairConfig getRequiredConfig() {
        Map<String, LostContactRepairConfig> configMap = configs.getLostContactRepairConfig();
        if (MapUtils.isEmpty(configMap)) {
            log.warn("collection_channel_lost_contact_repair_config未配置");
            throw new IllegalStateException("collection_channel_lost_contact_repair_config未配置");
        }
        LostContactRepairConfig config = configMap.get(PINAN_CONFIG_KEY);
        if (config == null) {
            log.warn("collection_channel_lost_contact_repair_config未配置或缺少PINAN配置");
            throw new IllegalStateException("PINAN配置缺失");
        }
        return config;
    }

    private String getRequiredConfigValue(String value, String fieldName) {
        if (StringUtils.isBlank(value)) {
            log.warn("collection_channel_lost_contact_repair_config.PINAN中未配置{}", fieldName);
            throw new IllegalStateException(fieldName + "未配置");
        }
        return value;
    }

    private String getRequiredUrl(String key) {
        Map<String, String> urlMapping = configs.getLostContactHttpUrlMapping();
        if (MapUtils.isEmpty(urlMapping)) {
            log.warn("collection_channel_lost_contact_http_url_mapping未配置");
            throw new IllegalStateException("collection_channel_lost_contact_http_url_mapping未配置");
        }
        String url = urlMapping.get(key);
        if (StringUtils.isBlank(url)) {
            log.warn("collection_channel_lost_contact_http_url_mapping缺少key: {}", key);
            throw new IllegalStateException("collection_channel_lost_contact_http_url_mapping未配置");
        }
        return url;
    }

    private HttpHeaders buildJsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    private void encryptSensitiveFields(RepairLosserReq request, String salt) {
        if (request.getDataList() == null || request.getDataList().isEmpty()) {
            return;
        }
        for (RepairLosserDataItem item : request.getDataList()) {
            if (StringUtils.isNotBlank(item.getCardId())) {
                item.setCardId(PinAnApiUtil.sha256Upper(item.getCardId() + salt));
            }
            if (StringUtils.isNotBlank(item.getPhone())) {
                item.setPhone(PinAnApiUtil.sha256Upper(item.getPhone() + salt));
            }
        }
        log.info("敏感字段SHA256(原值+salt)处理完成, 共处理 {} 条记录", request.getDataList().size());
    }
}
