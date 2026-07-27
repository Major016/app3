package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoExtMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcOutSourceCustomerExtMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.enums.OutCustomerStatus;
import cn.caijiajia.aresjob.util.SplitIndexUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 委外团队案件池-取消分配
 *
 * @Author: chenyuhu
 * @Date: 2021/9/15 17:14
 * @Description:
 */
@Slf4j
@Service
public class OutSourceRecoveredCaseService {

    @Autowired
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;
    @Resource
    private PlcOutSourceCustomerExtMapper plcOutSourceCustomerExtMapper;
    @Resource
    private Configs configs;

    /**
     * 取消分配
     *
     * @param caseInfos 客户
     */
    @Transactional(rollbackFor = Exception.class,transactionManager = "transactionManager0")
    public void recoveredCase(List<PlcCaseInfo> caseInfos) {
        if (caseInfos.isEmpty()) {
            //没有数据就跳出
            return;
        }
        List<List<PlcCaseInfo>> lists = SplitIndexUtil.groupListByQuantity(caseInfos, 500);
        for (List<PlcCaseInfo> updateCaseList : lists) {
            try {
                batchUpdatedCaseInfo(updateCaseList);
            } catch (Exception e) {
                log.error("批量保存失败，开始单个保存");
                recoveredOneCaseInfo(updateCaseList);
            }
        }

    }

    /**
     * 回收委外客户
     *
     * @param caseNumberList 客户号
     */
    public void recoveredCustomer(List<String> caseNumberList) {
        // 分组
        List<List<String>> caseNumberPageList = Lists.partition(caseNumberList, configs.getAresJobSqlBatchSize());
        // 计数
        AtomicInteger row = new AtomicInteger();
        // 更新值
        String customerStatus = OutCustomerStatus.RECOVERED.toString();
        Date realityRecycleDate = new Date();
        // 更新
        caseNumberPageList.forEach(itemList -> {
            try {
                // 批量更新
                row.addAndGet(plcOutSourceCustomerExtMapper.updatedCustomerStatusByCaseNumberList(itemList, customerStatus, realityRecycleDate));
            } catch (Exception e) {
                log.error("批量保存失败，开始单个保存,size{}", itemList.size(), e);
                // 单个更新
                itemList.forEach(caseNumber -> plcOutSourceCustomerExtMapper.updatedCustomerStatusByCaseNumber(caseNumber, customerStatus, realityRecycleDate));
            }
        });
        // 统计日志
        log.info("size:{},row:{}", caseNumberList.size(), row);
    }

    private void batchUpdatedCaseInfo(List<PlcCaseInfo> datas) {
        plcCaseInfoExtMapper.batchUpdateRecoveredCase(datas);
    }

    /**
     * 单个保存
     */
    private void recoveredOneCaseInfo(List<PlcCaseInfo> caseInfos) {
        caseInfos.forEach(caseInfo -> plcCaseInfoExtMapper.batchUpdateRecoveredCase(Collections.singletonList(caseInfo)));
    }

}

