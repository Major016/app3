package cn.caijiajia.aresplus.application.service.sms;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.repository.alarm.PlcAlarmLogRepository;
import cn.caijiajia.aresplus.application.repository.call.PlcRedAlertRepository;
import cn.caijiajia.aresplus.domain.bo.FQZCodeConfig;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcAlarmLog;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcRedAlert;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.listhub.common.req.BatchGetContentListByConditionReq;
import cn.caijiajia.listhub.feignclient.ListhubApiFeignClient;
import cn.hutool.core.util.HexUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/8/9
 */
@Service
@Slf4j
public class PlcRedAlertService {
    @Resource
    private PlcRedAlertRepository plcRedAlertRepository;

    @Autowired
    private Configs configs;

    @Autowired
    private ListhubApiFeignClient listhubApiFeignClient;

    @Autowired
    private PlcAlarmLogRepository plcAlarmLogRepository;

    public boolean redAlertExists(String mobile) {
        List<PlcRedAlert> plcRedAlerts = plcRedAlertRepository.findByContValue(mobile);
        if (!CollectionUtils.isEmpty(plcRedAlerts)) {
            return true;
        }
        //加密
        byte[] sha256 = DigestUtils.sha256(mobile);
        String encodeMobile = HexUtil.encodeHexStr(sha256);
        //获取配置名单code
        List<FQZCodeConfig> aresFQZCodeConfigs = configs.getAresFQZCodeConfig();
        List<FQZCodeConfig> fqzCodeConfigs = aresFQZCodeConfigs.stream().filter(FQZCodeConfig::getIsOpen).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(fqzCodeConfigs)) {
            return false;
        }
        BatchGetContentListByConditionReq conditionReq = new BatchGetContentListByConditionReq();
        List<BatchGetContentListByConditionReq.ConfigCodeList> configCodeList = Lists.newArrayList();
        for (FQZCodeConfig fqzCodeConfig : fqzCodeConfigs) {
            BatchGetContentListByConditionReq.ConfigCodeList codeList = conditionReq.new ConfigCodeList();
            BeanUtils.copyProperties(fqzCodeConfig, codeList);
            configCodeList.add(codeList);
        }
        conditionReq.setConfigCodeList(configCodeList);
        conditionReq.setContentList(Lists.newArrayList(encodeMobile));
        HttpClientThreadLocal.setConnectTimeout(1000);
        HttpClientThreadLocal.setReadTimeout(1000);
        try {
            Map<String, List<Map<String, String>>> stringListMap = listhubApiFeignClient.batchGetContentListByCondition(conditionReq);
            for (FQZCodeConfig fqzCodeConfig : fqzCodeConfigs) {
                List<Map<String, String>> list = stringListMap.get(fqzCodeConfig.getConfigCode());
                if (!CollectionUtils.isEmpty(list)) {
                    return true;
                }
            }
        } catch (HttpClientException e) {
            if (e.getErrorResponse() != null && e.getErrorResponse().getCode() == 1010) { //熔断
                log.error("invoke batchGetContentList error fuse", e);
                saveAlarmLog("batchGetContentList", "FUSE");
            } else {
                log.warn("invoke batchGetContentList error", e);
                saveAlarmLog("batchGetContentList", "ERROR");
            }
        } catch (Exception e) {
            log.error("invoke batchGetContentList error", e);
            saveAlarmLog("batchGetContentList", "ERROR");
        }

        return false;
    }

    public void saveAlarmLog(String businessName, String alarmType) {
        try {
            PlcAlarmLog plcAlarmLog = new PlcAlarmLog();
            plcAlarmLog.setAlarmType(alarmType);
            plcAlarmLog.setBusinessName(businessName);
            plcAlarmLog.setCreatedAt(new Date());
            plcAlarmLog.setUpdatedAt(new Date());
            plcAlarmLogRepository.save(plcAlarmLog);
        } catch (Exception e) {
            log.warn("saveAlarmLog error", e);
        }
    }
}
