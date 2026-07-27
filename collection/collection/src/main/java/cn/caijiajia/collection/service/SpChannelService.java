package cn.caijiajia.collection.service;

import cn.caijiajia.collection.bo.SpChannelMsgBo;
import cn.caijiajia.collection.datahub.domain.CollectionFOverdueCustomerInfoIteranceAll;
import cn.caijiajia.collection.datahub.domain.CollectionFOverdueOrderInfoIteranceAll;
import cn.caijiajia.collection.datahub.mapper.CollectionFOverdueCustomerInfoIteranceAllMapper;
import cn.caijiajia.collection.datahub.mapper.CollectionFOverdueOrderInfoIteranceAllMapper;
import cn.caijiajia.collection.domain.OverdueCustomerInfoIteranceAll;
import cn.caijiajia.collection.domain.OverdueOrderInfoIteranceAll;
import cn.caijiajia.collection.mapper.OverdueCustomerInfoIteranceAllMapper;
import cn.caijiajia.collection.mapper.OverdueOrderInfoIteranceAllMapper;
import cn.caijiajia.collection.producer.SpChannelProducer;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.exceptions.CjjServerException;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.ToIntBiFunction;
import java.util.stream.Collectors;

//@EnableAsync
@Component
@Slf4j
public class SpChannelService {

    @Autowired
    CollectionFOverdueCustomerInfoIteranceAllMapper fOverdueCustomerInfoIteranceAllMapper;

    @Autowired
    CollectionFOverdueOrderInfoIteranceAllMapper fOverdueOrderInfoIteranceAllMapper;

    @Autowired
    OverdueCustomerInfoIteranceAllMapper overdueCustomerInfoIteranceAllMapper;

    @Autowired
    OverdueOrderInfoIteranceAllMapper overdueOrderInfoIteranceAllMapper;

    @Autowired
    SpChannelProducer spChannelProducer;

    private static final String CUSTOMER_DATA = "CUSTOMER_DATA";

    private static final String ORDER_DATA = "ORDER_DATA";

    private static final String UPDATE_CUSTOMER_DATA = "UPDATE_CUSTOMER_DATA";

    private static final String DELETE_CUSTOMER_DATA = "DELETE_CUSTOMER_DATA";

    private static final String DELETE_ORDER_DATA = "DELETE_ORDER_DATA";

    /**
     * 验证数据类型是否为 "CUSTOMER_DATA" 和 "ORDER_DATA" 二者之一，否则抛错
     *
     * @param dataType 数据类型 ("CUSTOMER_DATA" | "ORDER_DATA")
     */
    private void checkDataType(String dataType) {
        if (!CUSTOMER_DATA.equals(dataType) && !ORDER_DATA.equals(dataType)) {
            log.error("[SpChannel]: 非法的数据类型(dataType={})", dataType);
            throw new CjjServerException(500, String.format("[SpChannel]: 非法的数据类型 (dataType=%s)", dataType));
        }
    }

    /**
     * 同步数据
     *
     * @param dataType 数据类型 ("CUSTOMER_DATA" | "ORDER_DATA")
     * @param batchNo 批次号
     * @param interval 批处理范围
     */
    private <T, S> void syncData(String dataType, String batchNo, int interval) {
        log.info("[{}]-[SpChannel]-[同步数据] {}-{} 开始", this.getThreadName(), batchNo, dataType);
        // 获取最先一条待插入记录
        Long sourceMinEtlId = this.selectSourceMinEtlId(dataType, batchNo);
        if (sourceMinEtlId == null) {
            log.warn("[{}]-[SpChannel]-[同步数据]: {}-{} 暂无数据可同步", this.getThreadName(), batchNo, dataType);
            log.info("[{}]-[SpChannel]-[同步数据] {}-{} 结束", this.getThreadName(), batchNo, dataType);
            return;
        }
        // 获取最后一条已插入记录
        Long targetMaxEtlId = this.selectTargetSyncMaxEtlId(dataType, batchNo);
        Long beginIndex = targetMaxEtlId != null ? (targetMaxEtlId + 1) : sourceMinEtlId;
        List<T> fromList = null;
        int totalCount = 0;
        int pageNo = 1;

        do {
            int syncCount = 0;
            fromList = this.selectChunkDataForSync(dataType, batchNo, beginIndex, pageNo, interval);

            if (CollectionUtils.isNotEmpty(fromList)) {
                syncCount = this.insertChunkData(dataType, this.<T, S>transformDataForSync(dataType, fromList));
                totalCount += syncCount;
            }
            log.info("[{}]-[SpChannel]-[同步数据] {}-{} 进行中，同步数量({}-{})", this.getThreadName(), batchNo, dataType, pageNo, syncCount);
            pageNo += 1;
        } while(CollectionUtils.isNotEmpty(fromList));
        log.info("[{}]-[SpChannel]-[同步数据] {}-{} 结束，总同步数量({})", this.getThreadName(), batchNo, dataType, totalCount);
    }
    
    private String getThreadName() {
        return Thread.currentThread().getName();
    }

    /**
     * 同步客户数据
     *
     * @param batchNo 批次号
     * @param interval 批处理范围
     */
    private void syncCustomerData(String batchNo, int interval) {
        this.<CollectionFOverdueCustomerInfoIteranceAll, OverdueCustomerInfoIteranceAll>syncData(CUSTOMER_DATA, batchNo, interval);
    }

    /**
     * 同步订单数据
     *
     * @param batchNo 批次号
     * @param interval 批处理范围
     */
    private void syncOrderData(String batchNo, int interval) {
        this.<CollectionFOverdueOrderInfoIteranceAll, OverdueOrderInfoIteranceAll>syncData(ORDER_DATA, batchNo, interval);
    }

    /**
     * 获取分块数据 (用于同步)
     *
     * @param dataType 数据类型 ("CUSTOMER_DATA" | "ORDER_DATA")
     * @param batchNo 批次号
     * @param beginIndex etl_id 开始位置 (>=)
     * @param pageNo 批处理回合
     * @param pageSize 批处理范围
     */
    @SuppressWarnings("unchecked")
    private <T> List<T> selectChunkDataForSync(String dataType, String batchNo, Long beginIndex, int pageNo, int pageSize) {
        this.checkDataType(dataType);

        Hints hints = new Hints();
        hints.addSort("etl_id", Direction.ASC);

        if (CUSTOMER_DATA.equals(dataType)) {
            Condition<CollectionFOverdueCustomerInfoIteranceAll> condition = new Condition<>(CollectionFOverdueCustomerInfoIteranceAll.class);
            condition.and()
                    .andEqual(CollectionFOverdueCustomerInfoIteranceAll::getBatNo, batchNo)
                    .andGreaterThanEqual(CollectionFOverdueCustomerInfoIteranceAll::getEtlId, beginIndex);
            PageHelper.startPage(pageNo, pageSize);
            return (List<T>) fOverdueCustomerInfoIteranceAllMapper.findAllByConditionHints(condition, hints);
        } else {
            Condition<CollectionFOverdueOrderInfoIteranceAll> condition = new Condition<>(CollectionFOverdueOrderInfoIteranceAll.class);
            condition.and()
                    .andEqual(CollectionFOverdueOrderInfoIteranceAll::getBatNo, batchNo)
                    .andGreaterThanEqual(CollectionFOverdueOrderInfoIteranceAll::getEtlId, beginIndex);
            PageHelper.startPage(pageNo, pageSize);
            return (List<T>)  fOverdueOrderInfoIteranceAllMapper.findAllByConditionHints(condition, hints);
        }
    }

    /**
     * 插入分块数据
     *
     * @param dataType 数据类型 ("CUSTOMER_DATA" | "ORDER_DATA")
     * @param list 待插入数据
     */
    @SuppressWarnings("unchecked")
    private <T> int insertChunkData(String dataType, List<T> list) {
        this.checkDataType(dataType);

        if (CUSTOMER_DATA.equals(dataType)) {
            return overdueCustomerInfoIteranceAllMapper.batchInsert((List<OverdueCustomerInfoIteranceAll>) list);
        } else {
            return overdueOrderInfoIteranceAllMapper.batchInsert((List<OverdueOrderInfoIteranceAll>) list);
        }
    }

    @SuppressWarnings("unchecked")
    private <T, S> List<S> transformDataForSync(String dataType, List<T> fromList) {
        this.checkDataType(dataType);

        if (SpChannelService.CUSTOMER_DATA.equals(dataType)) {
            return (List<S>) ((List<CollectionFOverdueCustomerInfoIteranceAll>) fromList).stream().map(
                    item -> OverdueCustomerInfoIteranceAll.builder()
                            .etlId(item.getEtlId())
                            .cusNo(item.getCusNo())
                            .uid(item.getUid())
                            .totLonAmt(item.getTotLonAmt())
                            .lmtRat(item.getLmtRat())
                            .debSum(item.getDebSum())
                            .aCodSum(item.getACodSum())
                            .inM0(item.getInM0())
                            .inM1(item.getInM1())
                            .inM2(item.getInM2())
                            .inM3(item.getInM3())
                            .inM4(item.getInM4())
                            .inM5(item.getInM5())
                            .inM6(item.getInM6())
                            .maxOvdAmt(item.getMaxOvdAmt())
                            .batNo(item.getBatNo())
                            .rcdTim(item.getRcdTim())
                            .build()
            ).collect(Collectors.toList());
        } else {
            return (List<S>) ((List<CollectionFOverdueOrderInfoIteranceAll>) fromList).stream().map(
                    item -> OverdueOrderInfoIteranceAll.builder()
                            .etlId(item.getEtlId())
                            .ordNo(item.getOrdNo())
                            .cusNo(item.getCusNo())
                            .actNo(item.getActNo())
                            .ovdPrc(item.getOvdPrc())
                            .ovdFee(item.getOvdFee())
                            .ovdLatFee(item.getOvdLatFee())
                            .ovdIts(item.getOvdIts())
                            .cop(item.getCop())
                            .ovdSum(item.getOvdSum())
                            .lonSum(item.getLonSum())
                            .ordAmt(item.getOrdAmt())
                            .batNo(item.getBatNo())
                            .rcdTim(item.getRcdTim())
                            .build()
            ).collect(Collectors.toList());
        }
    }

    /**
     * 获取已同步 (插入) 数据的最大 etl_id
     *
     * @param dataType 数据类型 ("CUSTOMER_DATA" | "ORDER_DATA")
     * @param batchNo 批次号
     */
    private Long selectTargetSyncMaxEtlId(String dataType, String batchNo) {
        this.checkDataType(dataType);

        if (CUSTOMER_DATA.equals(dataType)) {
            return overdueCustomerInfoIteranceAllMapper.selectMaxEtlIdByBatchNo(batchNo);
        } else {
            return overdueOrderInfoIteranceAllMapper.selectMaxEtlIdByBatchNo(batchNo);
        }
    }

    /**
     * 获取待插入数据的最小 etl_id
     *
     * @param dataType 数据类型 ("CUSTOMER_DATA" | "ORDER_DATA")
     * @param batchNo 批次号
     */
    private Long selectSourceMinEtlId(String dataType, String batchNo) {
        this.checkDataType(dataType);

        if (CUSTOMER_DATA.equals(dataType)) {
            return fOverdueCustomerInfoIteranceAllMapper.selectMinEtlIdByBatchNo(batchNo);
        } else {
            return fOverdueOrderInfoIteranceAllMapper.selectMinEtlIdByBatchNo(batchNo);
        }
    }

    /**
     * 获取分块数据 (用于发送)
     *
     * @param batchNo 批次号
     * @param interval 批处理范围
     */
    private List<SpChannelMsgBo> selectChunkDataForSend(String batchNo, int interval) {
        Condition<OverdueCustomerInfoIteranceAll> customerCondition = new Condition<>(OverdueCustomerInfoIteranceAll.class);
        customerCondition.and()
                .andEqual(OverdueCustomerInfoIteranceAll::getBatNo, batchNo)
                .andEqual(OverdueCustomerInfoIteranceAll::getIsSent, 0) // 过滤已发送的记录
                .andEqual(OverdueCustomerInfoIteranceAll::getIsSkipped, 0) // 过滤需要跳过的记录
                .andLessThan(OverdueCustomerInfoIteranceAll::getSendFailCount, 20); // 发送失败次数超过 20 次则放弃发送

        PageHelper.startPage(1, interval);
        List<OverdueCustomerInfoIteranceAll> customerList = overdueCustomerInfoIteranceAllMapper.findAllByCondition(customerCondition);

        if (CollectionUtils.isEmpty(customerList)) {
            return null;
        }

        Condition<OverdueOrderInfoIteranceAll> orderCondition = new Condition<>(OverdueOrderInfoIteranceAll.class);
        orderCondition.and()
                .andEqual(OverdueOrderInfoIteranceAll::getBatNo, batchNo)
                .andIn(OverdueOrderInfoIteranceAll::getCusNo,
                        customerList.stream()
                                .filter(item -> StringUtils.isNotBlank(item.getCusNo()))
                                .map(OverdueCustomerInfoIteranceAll::getCusNo)
                                .collect(Collectors.toList())
                );
        List<OverdueOrderInfoIteranceAll> orderList = overdueOrderInfoIteranceAllMapper.findAllByCondition(orderCondition);
        Map<String, List<OverdueOrderInfoIteranceAll>> orderMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(orderList)) {
            orderMap = orderList.stream()
                    .filter(item -> StringUtils.isNotBlank(item.getCusNo()))
                    .collect(Collectors.groupingBy(OverdueOrderInfoIteranceAll::getCusNo));
        }
        final Map<String, List<OverdueOrderInfoIteranceAll>> finalOrderMap = orderMap;
        
        return customerList.stream()
                .map(item -> SpChannelMsgBo.builder()
                        .etlId(item.getEtlId())
                        .batNo(item.getBatNo())
                        .cusNo(item.getCusNo())
                        .uid(item.getUid())
                        .totLonAmt(this.bigDecimal2String(item.getTotLonAmt()))
                        .lmtRat(this.bigDecimal2String(item.getLmtRat()))
                        .debSum(this.bigDecimal2String(item.getDebSum()))
                        .aCodSum(this.bigDecimal2String(item.getACodSum()))
                        .inM0(this.bigDecimal2String(item.getInM0()))
                        .inM1(this.bigDecimal2String(item.getInM1()))
                        .inM2(this.bigDecimal2String(item.getInM2()))
                        .inM3(this.bigDecimal2String(item.getInM3()))
                        .inM4(this.bigDecimal2String(item.getInM4()))
                        .inM5(this.bigDecimal2String(item.getInM5()))
                        .inM6(this.bigDecimal2String(item.getInM6()))
                        .maxOvdAmt(this.bigDecimal2String(item.getMaxOvdAmt()))
                        .ordeBody(
                                CollectionUtils.isEmpty(finalOrderMap.get(item.getCusNo()))
                                        ?
                                        Lists.newArrayList()
                                        :
                                        finalOrderMap.get(item.getCusNo()).stream()
                                                .map(itm -> SpChannelMsgBo.OrderInfo.builder()
                                                        .etlId(itm.getEtlId())
                                                        .batNo(itm.getBatNo())
                                                        .orderNo(itm.getOrdNo())
                                                        .cusNo(itm.getCusNo())
                                                        .actNo(itm.getActNo())
                                                        .ovdPrc(this.bigDecimal2String(itm.getOvdPrc()))
                                                        .ovdFee(this.bigDecimal2String(itm.getOvdFee()))
                                                        .ovdLatFee(this.bigDecimal2String(itm.getOvdLatFee()))
                                                        .ovdIts(this.bigDecimal2String(itm.getOvdIts()))
                                                        .reIts(this.bigDecimal2String(itm.getCop())) // 复利
                                                        .ovdSum(this.bigDecimal2String(itm.getOvdSum()))
                                                        .lonSum(this.bigDecimal2String(itm.getLonSum()))
                                                        .ordAmt(this.bigDecimal2String(itm.getOrdAmt()))
                                                        .build())
                                                .collect(Collectors.toList())
                        )
                        .build())
                .collect(Collectors.toList());
    }

    private String bigDecimal2String(BigDecimal value) {
        return value != null ? value.toPlainString() : null;
    }

    /**
     * 发送数据
     *
     * @param batchNo 批次号
     * @param interval 批处理范围
     */
    public void sendData(String batchNo, int interval) {
        log.info("[SpChannel]-[发送数据] {}-开始", batchNo);
        List<SpChannelMsgBo> fromList = null;
        int totalCount = 0;
        do {
            List<Long> sentList = new ArrayList<>();
            List<Long> failList = new ArrayList<>();

            fromList = this.selectChunkDataForSend(batchNo, interval);

            if (CollectionUtils.isNotEmpty(fromList)) {
                fromList.forEach(item -> {
                    try {
                        spChannelProducer.sendSpChannelData(item);
                        sentList.add(item.getEtlId());
                    } catch(Exception e) {
                        failList.add(item.getEtlId());
                        log.error("[SpChannel]-[发送数据] 数据({})发送失败: {}", item, e.getMessage(), e);
                    } finally {
                        // 休眠 100 +/- 10 ms
                        this.nap();
                    }
                });
                // 记录消息发送成功情况
                if (CollectionUtils.isNotEmpty(sentList)) {
                    overdueCustomerInfoIteranceAllMapper.batchUpdateSendInfoByBatchNoAndEtlIdList(batchNo, sentList);
                }
                // 记录消息发送失败情况
                if (CollectionUtils.isNotEmpty(failList)) {
                    overdueCustomerInfoIteranceAllMapper.batchUpdateSendFailInfoByBatchNoAndEtlIdList(batchNo, failList);
                }
            }
            log.info("[SpChannel]-[发送数据] {}-进行中，发送成功数量({})", batchNo, sentList.size());
            totalCount += sentList.size();
        } while(CollectionUtils.isNotEmpty(fromList));
        log.info("[SpChannel]-[发送数据] {}-结束，总发送成功数量({})", batchNo, totalCount);
    }

    /**
     * 休眠 100 +/- 10 ms
     */
    private void nap() {
        int nap = 90 + new Random().nextInt(20);
        try {
            Thread.sleep(nap);
        } catch (Exception e) {
            log.error("[SpChannel]-[发送数据] 休眠({} ms)失败", nap);
        }
    }

    /**
     * 变更数据 (update | delete)
     *
     * @param alterType 变更类型 ("UPDATE_CUSTOMER_DATA" | "DELETE_CUSTOMER_DATA" / "DELETE_ORDER_DATA")
     * @param batchNo 批次号
     * @param interval 批处理范围
     * @param function 批处理操作
     */
    private void alterData(String alterType, String batchNo, int interval, ToIntBiFunction<String, Integer> function) {
        log.info("[{}]-[SpChannel]-[变更数据] {}-{} 开始", this.getThreadName(), batchNo, alterType);
        int affectedRows = 0;
        int totalCount = 0;
        do {
            affectedRows = function.applyAsInt(batchNo, interval);
            log.info("[{}]-[SpChannel]-[变更数据] {}-{} 进行中，成功数量({})", this.getThreadName(), batchNo, alterType, affectedRows);
            totalCount += affectedRows;
        } while(affectedRows > 0);
        log.info("[{}]-[SpChannel]-[变更数据] {}-{} 结束，总成功数量({})", this.getThreadName(), batchNo, alterType, totalCount);
    }

    /**
     * reSync=1 => 需要重新同步时，先删除当前批次数据 (客户数据)
     *
     * @param batchNo 批次号
     * @param interval 批处理范围
     */
    private void deleteCustomerDataBeforeReSync(String batchNo, int interval) {
        this.alterData(DELETE_CUSTOMER_DATA, batchNo, interval, overdueCustomerInfoIteranceAllMapper::batchDelete);
    }

    /**
     * reSync=1 => 需要重新同步时，先删除当前批次数据 (订单数据)
     *
     * @param batchNo 批次号
     * @param interval 批处理范围
     */
    private void deleteOrderDataBeforeReSync(String batchNo, int interval) {
        this.alterData(DELETE_ORDER_DATA, batchNo, interval, overdueOrderInfoIteranceAllMapper::batchDelete);
    }

    /**
     * reSend=1 => 需要重新发送时，先将当前批次所有记录的 is_sent 标识置为 0，send_fail_count 重置为 0
     *
     * @param batchNo 批次号
     * @param interval 批处理范围
     */
    public void updateDataBeforeReSend(String batchNo, int interval) {
        this.alterData(UPDATE_CUSTOMER_DATA, batchNo, interval, overdueCustomerInfoIteranceAllMapper::updateSendFlagAndFailCountByBatchNo);
    }

    /**
     * 同步SpChannel数据 (客户数据)
     *
     * @param batchNo 批次号
     * @param interval 批处理范围
     */
    @Async("taskExecutor")
    public CompletableFuture<String> syncCustomerDataAsync(String batchNo, int interval) {
        this.syncCustomerData(batchNo, interval);
        return CompletableFuture.completedFuture("syncCustomerData done");
    }

    /**
     * 同步SpChannel数据 (订单数据)
     *
     * @param batchNo 批次号
     * @param interval 批处理范围
     */
    @Async("taskExecutor")
    public CompletableFuture<String> syncOrderDataAsync(String batchNo, int interval) {
        this.syncOrderData(batchNo, interval);
        return CompletableFuture.completedFuture("syncOrderData done");
    }

    /**
     * 删除当前批次数据 (客户数据)
     *
     * @param batchNo 批次号
     * @param interval 批处理范围
     */
    @Async("taskExecutor")
    public CompletableFuture<String> deleteCustomerDataBeforeReSyncAsync(String batchNo, int interval) {
        this.deleteCustomerDataBeforeReSync(batchNo, interval);
        return CompletableFuture.completedFuture("deleteCustomerDataBeforeReSync done");
    }

    /**
     * 删除当前批次数据 (订单数据)
     *
     * @param batchNo 批次号
     * @param interval 批处理范围
     */
    @Async("taskExecutor")
    public CompletableFuture<String> deleteOrderDataBeforeReSyncAsync(String batchNo, int interval) {
        this.deleteOrderDataBeforeReSync(batchNo, interval);
        return CompletableFuture.completedFuture("deleteOrderDataBeforeReSync done");
    }
}
