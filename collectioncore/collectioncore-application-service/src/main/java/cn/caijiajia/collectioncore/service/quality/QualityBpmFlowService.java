package cn.caijiajia.collectioncore.service.quality;

import cn.caijiajia.collectioncore.common.vo.QualityItemDefineInfoVo;
import cn.caijiajia.collectioncore.common.vo.QualityOrderSelfParamVo;
import cn.caijiajia.collectioncore.common.vo.QualityProcessKeyVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.TenantInfoConfig;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityItemDefineInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityOrderInfo;
import cn.caijiajia.collectioncore.repository.QualityOrderFlowBoRepository;
import cn.caijiajia.collectioncore.repository.QualityOrderInfoBoRepository;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.oaplus.common.v2.request.ProcessInstanceReq;
import cn.caijiajia.oaplus.common.v2.response.ProcessInstanceResp;
import cn.caijiajia.oaplus.v2.feignclient.FlowplusFeignDelegator;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @description: 质检Bpm流程执行服务
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-03-10 17:17
 **/
@Slf4j
@Service
public class QualityBpmFlowService {

    @Autowired
    private QualityOrderInfoBoRepository orderInfoBoRepository;
    @Autowired
    private QualityOrderFlowBoRepository qualityOrderFlowBoRepository;
    @Autowired
    private FlowplusFeignDelegator flowplusFeignDelegator;
    @Autowired
    private Configs configs;


    /**
     * 异步发起BPM流程
     * @param dbOrderInfo
     * @param itemDefineInfo
     * @param illegalItemList
     */
    public void startQualityOrderBpmProcess(QualityOrderInfo dbOrderInfo, QualityItemDefineInfo itemDefineInfo, List<QualityItemDefineInfoVo.IllegalItem> illegalItemList,String pUid){
        String orderNo = dbOrderInfo.getQualityOrderNo();

        Map<String, TenantInfoConfig> tenantInfoConfigMap = configs.getTenantInfoConfigMap();
        TenantInfoConfig tenantInfoConfig = tenantInfoConfigMap.get(dbOrderInfo.getTenant());
        if (tenantInfoConfig == null) {
            log.warn("未获取到业务场景信息[{}]，本次质检单[{}]的流程暂停，等待下次处理", dbOrderInfo.getTenant(), orderNo);
            return;
        }

        Map<String, Object> variables = new HashMap();
        Map<String, Object> dataMap = new HashMap();//主表数据放到dataMap里面 K—表字段名

        dataMap.put("ZJDLSH", orderNo); //主表key需大写
        dataMap.put("ZRR_ID", dbOrderInfo.getLiableStaffId());
        dataMap.put("ZRR_NAME", dbOrderInfo.getLiableStaffName());
        dataMap.put("ZJX_CODE", itemDefineInfo.getQualityItemCode());
        dataMap.put("ZJX_NAME", itemDefineInfo.getQualityItemName());
        // 初始的code逗号隔开
        dataMap.putAll(buildBpmIllegalItem(illegalItemList));
        dataMap.put("YWCJ_CODE", tenantInfoConfig.getTenantCode());
        dataMap.put("YWCJ_NAME", tenantInfoConfig.getTenantName());
        dataMap.put("ZJXQ", configs.getQualityOrderDetailUrlPrefix() + orderNo);
        // 从配置灵活获取
        dataMap.putAll(buildBpmProcessParams(orderNo, dbOrderInfo.getTenant()));
        //将主表数据的Map放到K为dataMap里面，K是固定的
        variables.put("dataMap", dataMap);
        //如果存在子表 需要将子表数据放到K为zdata里面，K是固定的
//        variables.put("zdata", buildBpmZData());
        // 发起BPM的摘要等信息
        Map<String, QualityProcessKeyVo> bpmProcessKeyConfig = configs.getQualityBpmProcessKeyConfig();
        QualityProcessKeyVo processKeyVo = bpmProcessKeyConfig.get(itemDefineInfo.getBpmProcessKey());
        String summary = processKeyVo.getProcessSummary();
        Integer dueDate = processKeyVo.getProcessDueDays();
        ProcessInstanceReq instanceReq = ProcessInstanceReq.builder()
                .issue(itemDefineInfo.getQualityItemName())
                .summary(summary)
                .dueDate(DateUtil.dateAdd(new Date(), dueDate == null ? 1 : dueDate))
                .processKey(itemDefineInfo.getBpmProcessKey())
                .variables(variables)
                .build();
        if (StringUtils.isBlank(pUid)){
            Map<String, String> startUidMap = configs.getQualityBpmStartUidConfig();
            if (startUidMap == null) {
                pUid = dbOrderInfo.getLiableStaffId();
            }else {
                pUid = startUidMap.get(itemDefineInfo.getBpmProcessKey());
            }
        }
        ParameterThreadLocal.setUid(pUid);
        ProcessInstanceResp instanceResp;
        try {
            log.info("[{}]发起BPM流程接口startProcess请求参数：{}", pUid, JSON.toJSONString(instanceReq));
            instanceResp = flowplusFeignDelegator.startProcessV2(instanceReq);
            log.info("发起BPM流程接口startProcess响应结果：{}", JSON.toJSONString(instanceResp));
        }catch (Exception e) {
            log.error("发起BPM流程接口startProcess发生异常：", e.getCause());
            throw new CjjServerException(ErrorResponseConstant.QUALITY_PROCESS_START_ERROR_CODE, e.getMessage());
        }
        // BPM结果处理
        if (instanceResp == null || StringUtils.isEmpty(instanceResp.getId())) {
            // 响应错误
            throw new CjjClientException(ErrorResponseConstant.QUALITY_PROCESS_START_ERROR_CODE, "发起BPM流程接口startProcess时响应结果错误");
        }
        if (StringUtils.isBlank(instanceResp.getName())) {
            instanceResp.setName(processKeyVo.getProcessName());
        }
        // 保存流程信息及更新订单状态
        qualityOrderFlowBoRepository.saveBpmQualityOrderFlowInfo(instanceResp, dbOrderInfo);
    }

    private Map<String, String> buildBpmProcessParams(String orderNo, String tenant) {
        List<QualityOrderSelfParamVo> paramSaveDataList = orderInfoBoRepository.getBindSelfParamByOrderNo(orderNo);
        Map<String, String> bpmParamMap = new HashMap();
        if (paramSaveDataList == null || paramSaveDataList.size() == 0) {
            return bpmParamMap;
        }
        // 获取并组装BPM变量
        Map<String, Map<String,String>> paramMapping = configs.getQualityBpmParamMapping();
        Map<String, String> tenantBpmMap = paramMapping.get(tenant);
        if (CollectionUtils.isNotEmpty(paramSaveDataList) && tenantBpmMap != null) {
            paramSaveDataList.stream().forEach(selfParam -> {
                String paramCode = selfParam.getSelfParamCode();
                if(tenantBpmMap.containsKey(paramCode)) {
                    bpmParamMap.put(tenantBpmMap.get(paramCode), selfParam.getSelfParamValues());
                }
            });
        }
        return bpmParamMap;
    }

    private Map<String, Object> buildBpmIllegalItem(List<QualityItemDefineInfoVo.IllegalItem> illegalItemList){
        Map<String, Object> illegalItemMap = new HashMap<>();
        StringBuilder codesStr = new StringBuilder(), namesStr = new StringBuilder();
        Set<Integer> illegalLevelSet = new HashSet<>();
        illegalItemList.stream().forEach(illegalItem -> {
            codesStr.append(illegalItem.getIllegalItemCode()).append(",");
            namesStr.append(illegalItem.getIllegalItemName()).append(",");
            if (illegalItem.getIllegalLevel() != null) {
                illegalLevelSet.add(illegalItem.getIllegalLevel());
            }
        });
        codesStr.deleteCharAt(codesStr.lastIndexOf(","));
        namesStr.deleteCharAt(namesStr.lastIndexOf(","));
        illegalItemMap.put("CSWGX_CODE", codesStr.toString());
        illegalItemMap.put("CSWGX_NAME", namesStr.toString());
        illegalItemMap.put("ZGWGXDJ", illegalLevelSet.stream().mapToInt(Integer::intValue).min());
        return illegalItemMap;
    }

}
