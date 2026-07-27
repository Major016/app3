package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcOutSourceCustomer;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoExtMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcOutSourceCustomerExtMapper;
import cn.caijiajia.aresjob.enums.AllocatedStatus;
import cn.caijiajia.aresjob.enums.RuleCategory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/16 19:40
 * @Description:
 */
@Service
@Slf4j
public class OutSourceCustomerService {

    @Autowired
    private OutSourceRecoveredCaseService outSourceRecoveredCaseService;

    @Autowired
    private PlcOutSourceCustomerExtMapper plcOutSourceCustomerExtMapper;
    @Resource
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;

    /**
     * 委外到电催时，需要更新委外客户列表的委外状态置为已收回，并记录流水
     *
     * @param caseNumbers 客户号
     */
    public void customerRecycleForRuleCodeChange(List<String> caseNumbers) {
        if (CollectionUtils.isEmpty(caseNumbers)) {
            log.error("caseNumbers 为空");
            return;
        }
        // 排序
        Collections.sort(caseNumbers);
        log.info("委外案件到电催案件时，进行委外客户的相关操作,数量:{}", caseNumbers.size());
        List<PlcCaseInfo> caseInfoList = plcCaseInfoExtMapper.selectSimpleByOuterCaseNumber(caseNumbers, RuleCategory.OUTER.name());
        if (CollectionUtils.isEmpty(caseInfoList)) {
            log.info("无需要操作的委外案件");
            return;
        }
        // 客户回到待分配案件池，清除委外公司信息、委外时间
        List<PlcCaseInfo> updatePlcCaseInfoList = caseInfoList.stream().map(this::initCaseInfo).collect(Collectors.toList());
        outSourceRecoveredCaseService.recoveredCase(updatePlcCaseInfoList);
        // 更新委外客户信息
        outSourceRecoveredCaseService.recoveredCustomer(caseNumbers);
    }

    /**
     * 委外团队案件池-取消分配-初始化caseInfo
     *
     * @param caseInfo
     * @return
     */
    public PlcCaseInfo initCaseInfo(PlcCaseInfo caseInfo) {
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED.name());
        caseInfo.setOuterSign((byte) 0);
        caseInfo.setEntrustDate(null);
        caseInfo.setEntrustEndDate(null);
        caseInfo.setPreOutSourceId(caseInfo.getOutsourceId());
        caseInfo.setPreOutSourceName(caseInfo.getOutsourceName());
        caseInfo.setOutsourceId(null);
        caseInfo.setOutsourceName(null);
        caseInfo.setOutSourceCode(null);
        return caseInfo;
    }

    /**
     * 委外客户信息入库
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void insertOutSourceCustomer(List<PlcOutSourceCustomer> outSourceCustomers) {
        if (outSourceCustomers.isEmpty()) {
            //没有数据就跳出
            return;
        }
        plcOutSourceCustomerExtMapper.batchInsertForAutoOut(outSourceCustomers);
    }

}
