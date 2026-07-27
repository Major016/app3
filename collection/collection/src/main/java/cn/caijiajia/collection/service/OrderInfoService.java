package cn.caijiajia.collection.service;


import cn.caijiajia.collection.bo.CustomerExceedInfo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.delegator.LoanDelegator;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @Auther: changyong
 * @Date: 2018/8/14 下午6:09
 * @Description: 客户订单信息服务
 */
@Component
@Slf4j
public class OrderInfoService {

    @Autowired
    private LoanDelegator loanFeignDelegator;
    @Autowired
    Configs configs;


    /**
     *
     * @param uid
     * @return 获取逾期客户信息
     */
    public CustomerExceedInfo getCustomerExceedInfo(String uid) {
        int leftAmount = 0;
        Date longestExceedDate = null;// 最久逾期时间
        Date minCreatedDate = null;// 最早借款时间

        List<String> banks = Lists.newArrayList();
        Map<String, FundsPartner> fundsPartner = configs.getFundsPartner();
        Iterator<String> iterator = fundsPartner.keySet().iterator();
        while (iterator.hasNext()) {
            String key = iterator.next();
            FundsPartner temp = fundsPartner.get(key);
            if ("heavyAsset".equals(temp.getAssetsAttribute())) {
                banks.add(temp.getBankCode());
            }
        }

        OrdersInfo longestExceedOrder = null;
        List<String> statuses = Lists.newArrayList();
        statuses.add("EXCEED");
        StageOrdersResp stageOrdersResp = loanFeignDelegator.getOrdersInfo(uid, true, statuses, null, null);
        if (stageOrdersResp != null) {
            List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
            if (!CollectionUtils.isEmpty(ordersInfoList)) {
                for (OrdersInfo ordersInfo : ordersInfoList) {
                    //过滤特殊订单
                    Map<String, String> collectionSpecialFundOrderFilter = configs.getCollectionSpecialFundOrderFilter();
                    String bank = ordersInfo.getBank();
                    String assetId = ordersInfo.getAssetId();
                    if(collectionSpecialFundOrderFilter.containsKey(bank) && StringUtils.equalsIgnoreCase(collectionSpecialFundOrderFilter.get(bank),assetId)){
                        log.info("特殊订单数据{}", ordersInfo.getOrderNo());
                        continue;
                    }
                    // 在重资产银行的，表示是重资产，计算即可
                    if (banks.contains(bank)) {
                        if (minCreatedDate == null) {
                            minCreatedDate = ordersInfo.getCreatedAt();
                        } else {
                            minCreatedDate = minCreatedDate.after(ordersInfo.getCreatedAt()) ?
                                    ordersInfo.getCreatedAt() : minCreatedDate;
                        }

                        List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
                        if (!CollectionUtils.isEmpty(planInfoList)) {
                            for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                                if (!"M0".equals(planInfo.getExceedStatus())) {
                                    leftAmount = leftAmount + planInfo.getLeftAmount();
                                    if ("LENDING".equals(planInfo.getLendStatus())
                                            || "THIRD_PAYING".equals(planInfo.getLendStatus())) {
                                        if (longestExceedDate == null) {
                                            longestExceedDate = planInfo.getRepaymentDate();
                                        } else {
                                            longestExceedDate =
                                                    longestExceedDate.after(planInfo.getRepaymentDate()) ?
                                                            planInfo.getRepaymentDate() : longestExceedDate;
                                        }

                                        // 取逾期最久的那笔订单
                                        if (longestExceedOrder == null) {
                                            longestExceedOrder = ordersInfo;
                                        } else {
                                            longestExceedOrder =
                                                    longestExceedDate.after(planInfo.getRepaymentDate()) ?
                                                            ordersInfo : longestExceedOrder;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return CustomerExceedInfo.builder()
                .uid(uid)
                .leftAmount(new BigDecimal(leftAmount).divide(new BigDecimal(100)).setScale(2))
                .longestExceedDate(longestExceedDate)
                .minCreatedDate(minCreatedDate)
                .ordersInfoList(Lists.newArrayList(longestExceedOrder))
                .build();
    }

    /**
     * @param orderNo
     * @return 获取订单当天要偿还信息
     */
    public CustomerExceedInfo getCusCurDayRepInfo(String orderNo) {
        int leftAmount = 0;
        Date minCreatedDate = null;// 最早借款时间
        int overDueStage = 0;
        int totalStage = 0;

        List<String> orderNoList = Lists.newArrayList();
        orderNoList.add(orderNo);

        StageOrdersResp stageOrdersResp = loanFeignDelegator.getOrdersInfo(null, true, null, null, orderNoList);
        if (stageOrdersResp != null) {
            List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
            if (!CollectionUtils.isEmpty(ordersInfoList)) {
                for (OrdersInfo ordersInfo : ordersInfoList) {
                    //过滤特殊订单
                    Map<String, String> collectionSpecialFundOrderFilter = configs.getCollectionSpecialFundOrderFilter();
                    String bank = ordersInfo.getBank();
                    String assetId = ordersInfo.getAssetId();
                    if(collectionSpecialFundOrderFilter.containsKey(bank) && StringUtils.equalsIgnoreCase(collectionSpecialFundOrderFilter.get(bank),assetId)){
                        log.info("特殊订单数据{}", ordersInfo.getOrderNo());
                        continue;
                    }
                    totalStage = ordersInfo.getStage();
                    if (minCreatedDate == null) {
                        minCreatedDate = ordersInfo.getCreatedAt();
                    } else {
                        minCreatedDate = minCreatedDate.after(ordersInfo.getCreatedAt()) ?
                                ordersInfo.getCreatedAt() : minCreatedDate;
                    }

                    List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
                    if (!CollectionUtils.isEmpty(planInfoList)) {
                        for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                            // 金额是当天的，lending状态的leftAmount累加起来
                            // 即为当天要还款金额
                            if (DateUtils.equalDay(planInfo.getRepaymentDate(), new Date())) {
                                if ("LENDING".equals(planInfo.getLendStatus()) || "THIRD_PAYING".equals(planInfo.getLendStatus())) {
                                    leftAmount = leftAmount + planInfo.getLeftAmount();
                                    overDueStage++;
                                }
                            }
                        }
                    }
                }
            }
        }

        return CustomerExceedInfo.builder()
                .leftAmount(new BigDecimal(leftAmount).divide(new BigDecimal(100)).setScale(2))
                .minCreatedDate(minCreatedDate)
                .ordersInfoList(stageOrdersResp.getOrdersInfoList())
                .overdueStage(overDueStage)
                .totalStage(totalStage)
                .build();
    }

    /**
     *
     * @param orderNo
     * @return 获取订单当天要偿还信息
     */
    public CustomerExceedInfo getCusCurDayRepInfoNoPayoff(String orderNo) {

        int leftAmount = 0;
        Date minCreatedDate = null;// 最早借款时间

        List<String> orderNoList = Lists.newArrayList();
        orderNoList.add(orderNo);

        StageOrdersResp stageOrdersResp = loanFeignDelegator.getOrdersInfo(null, true, null, null, orderNoList);
        if (stageOrdersResp != null) {
            List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
            if (!CollectionUtils.isEmpty(ordersInfoList)) {
                for (OrdersInfo ordersInfo : ordersInfoList) {
                    //过滤特殊订单
                    Map<String, String> collectionSpecialFundOrderFilter = configs.getCollectionSpecialFundOrderFilter();
                    String bank = ordersInfo.getBank();
                    String assetId = ordersInfo.getAssetId();
                    if(collectionSpecialFundOrderFilter.containsKey(bank) && StringUtils.equalsIgnoreCase(collectionSpecialFundOrderFilter.get(bank),assetId)){
                        log.info("特殊订单数据{}", ordersInfo.getOrderNo());
                        continue;
                    }
                    if (minCreatedDate == null) {
                        minCreatedDate = ordersInfo.getCreatedAt();
                    } else {
                        minCreatedDate = minCreatedDate.after(ordersInfo.getCreatedAt()) ?
                                ordersInfo.getCreatedAt() : minCreatedDate;
                    }

                    List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
                    if (!CollectionUtils.isEmpty(planInfoList)) {
                        for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                            // 金额是当天的，lending状态的leftAmount累加起来
                            // 即为当天要还款金额
                            if (DateUtils.equalDay(planInfo.getRepaymentDate(), new Date())) {
                                if (!"PAY_OFF".equals(planInfo.getLendStatus())) {
                                    leftAmount = leftAmount + planInfo.getLeftAmount();
                                }
                            }

                        }
                    }
                }
            }
        }

        return CustomerExceedInfo.builder()
                .leftAmount(new BigDecimal(leftAmount).divide(new BigDecimal(100)).setScale(2))
                .minCreatedDate(minCreatedDate)
                .build();
    }

    /**
     *
     * @param orderNo
     * @return 获取订单TN要偿还信息
     */
    public CustomerExceedInfo getCusTnRepInfoNoPayoff(String orderNo) {

        int leftAmount = 0;
        Date minCreatedDate = null;// 最早借款时间

        List<String> orderNoList = Lists.newArrayList();
        orderNoList.add(orderNo);

        StageOrdersResp stageOrdersResp = loanFeignDelegator.getOrdersInfo(null, true, null, null, orderNoList);
        if (stageOrdersResp != null) {
            List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
            if (!CollectionUtils.isEmpty(ordersInfoList)) {
                for (OrdersInfo ordersInfo : ordersInfoList) {
                    //过滤特殊订单
                    Map<String, String> collectionSpecialFundOrderFilter = configs.getCollectionSpecialFundOrderFilter();
                    String bank = ordersInfo.getBank();
                    String assetId = ordersInfo.getAssetId();
                    if(collectionSpecialFundOrderFilter.containsKey(bank) && StringUtils.equalsIgnoreCase(collectionSpecialFundOrderFilter.get(bank),assetId)){
                        log.info("特殊订单数据{}", ordersInfo.getOrderNo());
                        continue;
                    }
                    if (minCreatedDate == null) {
                        minCreatedDate = ordersInfo.getCreatedAt();
                    } else {
                        minCreatedDate = minCreatedDate.after(ordersInfo.getCreatedAt()) ?
                                ordersInfo.getCreatedAt() : minCreatedDate;
                    }

                    List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
                    if (!CollectionUtils.isEmpty(planInfoList)) {
                        for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                            // 金额是当天的，lending状态的leftAmount累加起来
                            if (!"PAY_OFF".equals(planInfo.getLendStatus())) {
                                leftAmount = leftAmount + planInfo.getLeftAmount();
                            }

                        }
                    }
                }
            }
        }

        return CustomerExceedInfo.builder()
                .leftAmount(new BigDecimal(leftAmount).divide(new BigDecimal(100)).setScale(2))
                .minCreatedDate(minCreatedDate)
                .build();
    }

    /**
     *
     * @param uid
     * @return 获取7天内需要还款客户信息
     */
    public CustomerExceedInfo getCustT7Info(String uid) {

        int leftAmount = 0;
        Date minCreatedDate = null;// 最早借款时间
        Date minRepaymentDate = null;// 最早还款时间

        List<String> banks = Lists.newArrayList();
        Map<String, FundsPartner> fundsPartner = configs.getFundsPartner();
        Iterator<String> iterator = fundsPartner.keySet().iterator();
        while (iterator.hasNext()) {
            String key = iterator.next();
            FundsPartner temp = fundsPartner.get(key);
            if ("heavyAsset".equals(temp.getAssetsAttribute())) {
                banks.add(temp.getBankCode());
            }
        }
        List<OrdersInfo> ordersInfos = Lists.newArrayList();
        List<String> statuses = Lists.newArrayList();
        statuses.add("LENDING");

        StageOrdersResp stageOrdersResp =
                loanFeignDelegator.getOrdersInfo(uid, true, statuses, null, null);
        if (stageOrdersResp != null) {
            List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
            ordersInfos.addAll(ordersInfoList);
            if (!CollectionUtils.isEmpty(ordersInfoList)) {
                for (OrdersInfo ordersInfo : ordersInfoList) {
                    //过滤特殊订单
                    Map<String, String> collectionSpecialFundOrderFilter = configs.getCollectionSpecialFundOrderFilter();
                    String bank = ordersInfo.getBank();
                    String assetId = ordersInfo.getAssetId();
                    if(collectionSpecialFundOrderFilter.containsKey(bank) && StringUtils.equalsIgnoreCase(collectionSpecialFundOrderFilter.get(bank),assetId)){
                        log.info("特殊订单数据{}", ordersInfo.getOrderNo());
                        continue;
                    }
                    // 在重资产银行的，表示是重资产，计算即可
                    if (banks.contains(ordersInfo.getBank())) {
                        if (StringUtils.isEmpty(ordersInfo.getExceedStatus())
                                || "M0".equals(ordersInfo.getExceedStatus())) {

                            List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
                            if (!CollectionUtils.isEmpty(planInfoList)) {
                                for (OrdersInfo.PlanInfo planInfo : planInfoList) {

                                    if ("LENDING".equals(planInfo.getLendStatus())
                                            || "THIRD_PAYING".equals(planInfo.getLendStatus())) {
                                        if(DateUtils.daysBt(new Date(), planInfo.getRepaymentDate()) >= -7
                                                && DateUtils.daysBt(new Date(), planInfo.getRepaymentDate()) <= 0) {
                                            if (minCreatedDate == null) {
                                                minCreatedDate = ordersInfo.getCreatedAt();
                                            } else {
                                                minCreatedDate = minCreatedDate.after(ordersInfo.getCreatedAt()) ?
                                                        ordersInfo.getCreatedAt() : minCreatedDate;
                                            }

                                            leftAmount = leftAmount + planInfo.getLeftAmount();

                                            if (minRepaymentDate == null) {
                                                minRepaymentDate = planInfo.getRepaymentDate();
                                            } else {
                                                minRepaymentDate =
                                                        minRepaymentDate.after(planInfo.getRepaymentDate()) ?
                                                                planInfo.getRepaymentDate() : minRepaymentDate;
                                            }
                                        }
                                    }

                                }
                            }
                        }

                    }
                }
            }
        }

        return CustomerExceedInfo.builder()
                .uid(uid)
                .leftAmount(new BigDecimal(leftAmount).divide(new BigDecimal(100)).setScale(2))
                .minCreatedDate(minCreatedDate)
                .minRepaymentDate(minRepaymentDate)
                .ordersInfoList(ordersInfos)
                .build();
    }

    /**
     *
     * @param uid
     * @return 获取当天需要还款客户信息
     */
    public CustomerExceedInfo getCustT0Info(String uid) {

        int leftAmount = 0;
        Date minCreatedDate = null;// 最早借款时间
        Date minRepaymentDate = null;// 最早还款时间

        List<String> banks = Lists.newArrayList();
        Map<String, FundsPartner> fundsPartner = configs.getFundsPartner();
        Iterator<String> iterator = fundsPartner.keySet().iterator();
        while (iterator.hasNext()) {
            String key = iterator.next();
            FundsPartner temp = fundsPartner.get(key);
            if ("heavyAsset".equals(temp.getAssetsAttribute())) {
                banks.add(temp.getBankCode());
            }
        }

        List<OrdersInfo> ordersInfos = Lists.newArrayList();
        List<String> statuses = Lists.newArrayList();
        statuses.add("LENDING");
        StageOrdersResp stageOrdersResp  = loanFeignDelegator.getOrdersInfo(uid, true, statuses, null, null);
        if (stageOrdersResp != null) {
            List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
            //log.info("调用查询当天需要还款客户信息{}", JSONObject.toJSONString(ordersInfoList));
            ordersInfos.addAll(ordersInfoList);
            if (!CollectionUtils.isEmpty(ordersInfoList)) {
                for (OrdersInfo ordersInfo : ordersInfoList) {
                    //过滤特殊订单
                    Map<String, String> collectionSpecialFundOrderFilter = configs.getCollectionSpecialFundOrderFilter();
                    String bank = ordersInfo.getBank();
                    String assetId = ordersInfo.getAssetId();
                    if(collectionSpecialFundOrderFilter.containsKey(bank) && StringUtils.equalsIgnoreCase(collectionSpecialFundOrderFilter.get(bank),assetId)){
                        log.info("特殊订单数据{}", ordersInfo.getOrderNo());
                        continue;
                    }
                    // 在重资产银行的，表示是重资产，计算即可
                    if (banks.contains(ordersInfo.getBank())) {
                        if (StringUtils.isEmpty(ordersInfo.getExceedStatus())
                                || "M0".equals(ordersInfo.getExceedStatus())) {

                            List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
                            if (!CollectionUtils.isEmpty(planInfoList)) {
                                for (OrdersInfo.PlanInfo planInfo : planInfoList) {

                                    if ("LENDING".equals(planInfo.getLendStatus())) {
                                        if(DateUtils.equalDay(planInfo.getRepaymentDate(), new Date())) {
                                            if (minCreatedDate == null) {
                                                minCreatedDate = ordersInfo.getCreatedAt();
                                            } else {
                                                minCreatedDate = minCreatedDate.after(ordersInfo.getCreatedAt()) ?
                                                        ordersInfo.getCreatedAt() : minCreatedDate;
                                            }

                                            leftAmount = leftAmount + planInfo.getLeftAmount();

                                            if (minRepaymentDate == null) {
                                                minRepaymentDate = planInfo.getRepaymentDate();
                                            } else {
                                                minRepaymentDate =
                                                        minRepaymentDate.after(planInfo.getRepaymentDate()) ?
                                                                planInfo.getRepaymentDate() : minRepaymentDate;
                                            }
                                        }
                                    }

                                }
                            }
                        }

                    }
                }
            }
        }

        return CustomerExceedInfo.builder()
                .uid(uid)
                .leftAmount(new BigDecimal(leftAmount).divide(new BigDecimal(100)).setScale(2))
                .minCreatedDate(minCreatedDate)
                .minRepaymentDate(minRepaymentDate)
                .ordersInfoList(ordersInfos)
                .build();
    }


    /**
     *
     * @param uid
     * @return 获取当天需要还款客户信息
     */
    public CustomerExceedInfo getCustT0InfoNoPayoff(String uid) {

        int leftAmount = 0;
        Date minCreatedDate = null;// 最早借款时间
        Date minRepaymentDate = null;// 最早还款时间

        List<String> banks = Lists.newArrayList();
        Map<String, FundsPartner> fundsPartner = configs.getFundsPartner();
        Iterator<String> iterator = fundsPartner.keySet().iterator();
        while (iterator.hasNext()) {
            String key = iterator.next();
            FundsPartner temp = fundsPartner.get(key);
            if ("heavyAsset".equals(temp.getAssetsAttribute())) {
                banks.add(temp.getBankCode());
            }
        }

        List<String> statuses = Lists.newArrayList();
        statuses.add("LENDING");

        StageOrdersResp stageOrdersResp =
                loanFeignDelegator.getOrdersInfo(uid, true, statuses, null, null);
        if (stageOrdersResp != null) {
            List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
            if (!CollectionUtils.isEmpty(ordersInfoList)) {
                for (OrdersInfo ordersInfo : ordersInfoList) {
                    //过滤特殊订单
                    Map<String, String> collectionSpecialFundOrderFilter = configs.getCollectionSpecialFundOrderFilter();
                    String bank = ordersInfo.getBank();
                    String assetId = ordersInfo.getAssetId();
                    if(collectionSpecialFundOrderFilter.containsKey(bank) && StringUtils.equalsIgnoreCase(collectionSpecialFundOrderFilter.get(bank),assetId)){
                        log.info("特殊订单数据{}", ordersInfo.getOrderNo());
                        continue;
                    }
                    // 在重资产银行的，表示是重资产，计算即可
                    if (banks.contains(ordersInfo.getBank())) {
                        if (StringUtils.isEmpty(ordersInfo.getExceedStatus())
                                || "M0".equals(ordersInfo.getExceedStatus())) {

                            List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
                            if (!CollectionUtils.isEmpty(planInfoList)) {
                                for (OrdersInfo.PlanInfo planInfo : planInfoList) {

                                    if (!"PAY_OFF".equals(planInfo.getLendStatus())) {
                                        if(DateUtils.equalDay(planInfo.getRepaymentDate(), new Date())) {
                                            if (minCreatedDate == null) {
                                                minCreatedDate = ordersInfo.getCreatedAt();
                                            } else {
                                                minCreatedDate = minCreatedDate.after(ordersInfo.getCreatedAt()) ?
                                                        ordersInfo.getCreatedAt() : minCreatedDate;
                                            }

                                            leftAmount = leftAmount + planInfo.getLeftAmount();

                                            if (minRepaymentDate == null) {
                                                minRepaymentDate = planInfo.getRepaymentDate();
                                            } else {
                                                minRepaymentDate =
                                                        minRepaymentDate.after(planInfo.getRepaymentDate()) ?
                                                                planInfo.getRepaymentDate() : minRepaymentDate;
                                            }
                                        }
                                    }

                                }
                            }
                        }

                    }
                }
            }
        }

        return CustomerExceedInfo.builder()
                .uid(uid)
                .leftAmount(new BigDecimal(leftAmount).divide(new BigDecimal(100)).setScale(2))
                .minCreatedDate(minCreatedDate)
                .minRepaymentDate(minRepaymentDate)
                .build();
    }


    /**
     *
     * @param orderNo
     * @return 获取逾期订单要偿还信息
     */
    public CustomerExceedInfo getColOrderRepInfo(String orderNo) {

        int leftAmount = 0;
        Date longestExceedDate = null;
        Date minCreatedDate = null;// 最早借款时间
        int maxM = 0;
        Integer totalStage = 0;
        Integer overdueStage = 0;
        List<OrdersInfo> ordersInfos = Lists.newArrayList();

        List<String> orderNoList = Lists.newArrayList();
        orderNoList.add(orderNo);

        StageOrdersResp stageOrdersResp = loanFeignDelegator.getOrdersInfo(null, true, null, null, orderNoList);
        if (stageOrdersResp != null) {
            List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
            ordersInfos.addAll(ordersInfoList);
            if (!CollectionUtils.isEmpty(ordersInfoList)) {
                for (OrdersInfo ordersInfo : ordersInfoList) {
                    //过滤特殊订单
                    Map<String, String> collectionSpecialFundOrderFilter = configs.getCollectionSpecialFundOrderFilter();
                    String bank = ordersInfo.getBank();
                    String assetId = ordersInfo.getAssetId();
                    if(collectionSpecialFundOrderFilter.containsKey(bank) && StringUtils.equalsIgnoreCase(collectionSpecialFundOrderFilter.get(bank),assetId)){
                        log.info("特殊订单数据{}", ordersInfo.getOrderNo());
                        continue;
                    }
                    totalStage = ordersInfo.getStage();
                    if (minCreatedDate == null) {
                        minCreatedDate = ordersInfo.getCreatedAt();
                    } else {
                        minCreatedDate = minCreatedDate.after(ordersInfo.getCreatedAt()) ?
                                ordersInfo.getCreatedAt() : minCreatedDate;
                    }

                    List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
                    if (!CollectionUtils.isEmpty(planInfoList)) {
                        for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                            // 金额是当天的，lending状态的leftAmount累加起来
                            // 即为当天要还款金额
                            if (!"M0".equals(planInfo.getExceedStatus())) {
                                if ("LENDING".equals(planInfo.getLendStatus())
                                        || "THIRD_PAYING".equals(planInfo.getLendStatus())) {
                                    leftAmount = leftAmount + planInfo.getLeftAmount();
                                    overdueStage++;
                                    if (longestExceedDate == null) {
                                        longestExceedDate = planInfo.getRepaymentDate();
                                    } else {
                                        longestExceedDate =
                                                longestExceedDate.after(planInfo.getRepaymentDate()) ?
                                                        planInfo.getRepaymentDate() : longestExceedDate;
                                    }
                                    if (Integer.parseInt(planInfo.getExceedStatus().substring(1)) > maxM) {
                                        maxM = Integer.parseInt(planInfo.getExceedStatus().substring(1));
                                    }
                                }
                            }

                        }
                    }
                }
            }
        }

        return CustomerExceedInfo.builder()
                .leftAmount(new BigDecimal(leftAmount).divide(new BigDecimal(100)).setScale(2))
                .minCreatedDate(minCreatedDate)
                .longestExceedDate(longestExceedDate)
                .maxMDate(maxM)
                .totalStage(totalStage)
                .overdueStage(overdueStage)
                .ordersInfoList(ordersInfos)
                .build();
    }

    /**
     *
     * @param uid
     * @return 获取当天需要还款客户信息
     */
    public CustomerExceedInfo getPushCustT0Info(String uid) {

        int leftAmount = 0;
        Date minCreatedDate = null;// 最早借款时间
        Date minRepaymentDate = null;// 最早还款时间

        List<String> banks = Lists.newArrayList();
        Map<String, FundsPartner> fundsPartner = configs.getFundsPartner();
        Iterator<String> iterator = fundsPartner.keySet().iterator();
        while (iterator.hasNext()) {
            String key = iterator.next();
            FundsPartner temp = fundsPartner.get(key);
            if ("heavyAsset".equals(temp.getAssetsAttribute())) {
                banks.add(temp.getBankCode());
            }
        }

        List<OrdersInfo> ordersInfos = Lists.newArrayList();
        List<String> statuses = Lists.newArrayList();
        statuses.add("LENDING");
        StageOrdersResp stageOrdersResp  = loanFeignDelegator.getOrdersInfo(uid, true, statuses, null, null);
        if (stageOrdersResp != null) {
            List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
            ordersInfos.addAll(ordersInfoList);
            if (!CollectionUtils.isEmpty(ordersInfoList)) {
                for (OrdersInfo ordersInfo : ordersInfoList) {
                    log.info("当天需要还款客户订单信息uid:{},ordersInfoList:{}",uid, JSON.toJSONString(ordersInfo));
                    //过滤特殊订单
                    Map<String, String> collectionSpecialFundOrderFilter = configs.getCollectionSpecialFundOrderFilter();
                    String bank = ordersInfo.getBank();
                    String assetId = ordersInfo.getAssetId();
                    if(collectionSpecialFundOrderFilter.containsKey(bank) && StringUtils.equalsIgnoreCase(collectionSpecialFundOrderFilter.get(bank),assetId)){
                        log.info("特殊订单数据{}", ordersInfo.getOrderNo());
                        continue;
                    }
                    // 在重资产银行的，表示是重资产，计算即可
                    if (banks.contains(ordersInfo.getBank())) {
                        if (StringUtils.isEmpty(ordersInfo.getExceedStatus())
                                || "M0".equals(ordersInfo.getExceedStatus())) {

                            List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
                            if (!CollectionUtils.isEmpty(planInfoList)) {
                                for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                                    log.info("当天需要还款客户uid:{},planInfo:{}",uid, JSON.toJSONString(planInfo));
                                    if ("LENDING".equals(planInfo.getLendStatus()) || "THIRD_PAYING".equals(planInfo.getLendStatus())) {
                                        if(DateUtils.equalDay(planInfo.getRepaymentDate(), new Date())) {
                                            if (minCreatedDate == null) {
                                                minCreatedDate = ordersInfo.getCreatedAt();
                                            } else {
                                                minCreatedDate = minCreatedDate.after(ordersInfo.getCreatedAt()) ?
                                                        ordersInfo.getCreatedAt() : minCreatedDate;
                                            }

                                            leftAmount = leftAmount + planInfo.getLeftAmount();

                                            if (minRepaymentDate == null) {
                                                minRepaymentDate = planInfo.getRepaymentDate();
                                            } else {
                                                minRepaymentDate =
                                                        minRepaymentDate.after(planInfo.getRepaymentDate()) ?
                                                                planInfo.getRepaymentDate() : minRepaymentDate;
                                            }
                                        }
                                    }

                                }
                            }
                        }

                    }
                }
            }
        }

        return CustomerExceedInfo.builder()
                .uid(uid)
                .leftAmount(new BigDecimal(leftAmount).divide(new BigDecimal(100)).setScale(2))
                .minCreatedDate(minCreatedDate)
                .minRepaymentDate(minRepaymentDate)
                .ordersInfoList(ordersInfos)
                .build();
    }

}
