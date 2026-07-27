package cn.caijiajia.themis.application.manager.asset;

import cn.caijiajia.accountingoperation.common.constants.TagBatchDetailStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.resp.tag.TagQueryResultResponse;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.collectionchannel.dto.req.loan.BillInfoByConditionReq;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.msg.PlanRepayEnhanceDetail;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.themis.application.utils.DateUtil;
import cn.caijiajia.themis.domain.asset.AssetBatchCountBO;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetBatchInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetRepayInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.TagRequestLogDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import cn.sunline.cls.param.enums.DeductType;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AssetCaseInfoManager
 *
 * @author qiumingli3368
 */
@Slf4j
@Service
public class AssetCaseInfoManager {
    @Resource
    private AssetCaseInfoDAO assetCaseInfoDAO;
    @Resource
    private AssetBatchInfoDAO assetBatchInfoDAO;
    @Resource
    private AssetCaseTurnManager assetCaseTurnManager;
    @Resource
    private Configs configs;
    @Resource
    private CollectionChannelFeignClient collectionChannelFeignClient;
    @Resource
    private AssetRepayInfoDAO assetRepayInfoDAO;
    @Resource
    private TagRequestLogDAO tagRequestLogDAO;

    /**
     * 生成案件批次
     *
     * @param batchNo        批次号
     * @param caseStatusList 案件状态
     * @param batchStatus    批次状态
     * @param subMai        子主体
     * @param userName      操作人
     */
    public void generateBatch(String batchNo, List<String> caseStatusList, String batchStatus, String subMai, String userName) {
        // 重新统计批次信息
        AssetBatchCountBO assetBatchCountBO = assetCaseInfoDAO.countBatchByDpBatchNoAndCaseStatus(caseStatusList, batchNo);
        if(Objects.isNull(assetBatchCountBO) || assetBatchCountBO.getCaseCount() == 0){
            log.warn("generateBatch:batchNo:{}, caseStatusList:{} is not exist", batchNo, caseStatusList);
            return;
        }
        //获取特殊批次的封包时间，和特殊批次的批次状态
        List<String> specialBatchNos = configs.getThemisAssetSpecialBatchNo();
        boolean containRes = specialBatchNos.contains(batchNo);
        // 特殊批次的封包时间
        Date packetTime = containRes ? DateUtil.getExecuteDate("2024-10-18") : null;
        // 特殊批次的批次状态
        String newBatchStatus = containRes ? AssetBatchStatus.PACKET.getCode() : AssetBatchStatus.WAIT_PACKET.getCode();

        //资产包状态为待封包或者已封包是修改批次
        if (Objects.equals(batchStatus, AssetBatchStatus.WAIT_PACKET.getCode()) || Objects.equals(batchStatus, AssetBatchStatus.PACKET.getCode())) {
            // 更新批次
            AssetBatchInfo assetBatchInfo = new AssetBatchInfo();
            assetBatchInfo.setCustomerCount(assetBatchCountBO.getUidCount());
            assetBatchInfo.setCaseCount(assetBatchCountBO.getCaseCount());
            assetBatchInfo.setTotalUnpaidPrincipal(assetBatchCountBO.getLftRepPrcSum());
            assetBatchInfo.setTotalUnpaidAmt(assetBatchCountBO.getTotalUnpaidAmt());
            assetBatchInfo.setUpdatedBy(userName);

            AssetBatchInfoExample assetBatchInfoExample = new AssetBatchInfoExample();
            AssetBatchInfoExample.Criteria criteria = assetBatchInfoExample.createCriteria();
            criteria.andBatchNoEqualTo(batchNo);

            assetBatchInfoDAO.updateByExampleSelective(assetBatchInfo, assetBatchInfoExample);
        } else {
            // 生成批次
            AssetBatchInfo assetBatchInfo = new AssetBatchInfo();
            assetBatchInfo.setBatchNo(batchNo);
            assetBatchInfo.setCustomerCount(assetBatchCountBO.getUidCount());
            assetBatchInfo.setCaseCount(assetBatchCountBO.getCaseCount());
            assetBatchInfo.setTotalUnpaidPrincipal(assetBatchCountBO.getLftRepPrcSum());
            assetBatchInfo.setTotalUnpaidAmt(assetBatchCountBO.getTotalUnpaidAmt());
            assetBatchInfo.setBatchStatus(newBatchStatus);
            assetBatchInfo.setCreatedBy(userName);
            assetBatchInfo.setPacketTime(packetTime);
            assetBatchInfo.setTransferSubject(subMai);
            assetBatchInfo.setUpdatedBy(userName);
            assetBatchInfoDAO.insertSelective(assetBatchInfo);
        }
        // 更新案件
        List<AssetCaseInfo> caseList = assetCaseInfoDAO.selectIdByDpBatchNoAndCaseStatus(caseStatusList, batchNo);
        //因为需要计入流水，只有从INIT->WAIT_PACKET才需要记录流水
        List<Long> ids = caseList.stream().filter(assetCaseInfo -> AssetCaseStatus.INIT.getCode().equals(assetCaseInfo.getCaseStatus())).map(AssetCaseInfo::getId).collect(Collectors.toList());

        List<AssetCaseInfo> assetCaseInfoList = caseList.stream()
                .map(caseInfo -> {
                    AssetCaseInfo assetCaseInfo = new AssetCaseInfo();
                    assetCaseInfo.setId(caseInfo.getId());
                    assetCaseInfo.setBatchNo(batchNo);
                    assetCaseInfo.setUpdatedBy(Constants.SYSTEM);
                    //这里是特殊批次的封包时间不为空，则将案件状态改为封包成功
                    if(Objects.nonNull(packetTime)){
                        assetCaseInfo.setCaseStatus(AssetCaseStatus.PACKET.getCode());
                        assetCaseInfo.setTagStatus(TagStatus.SUCCESS.getCode());
                    } else {
                        //新增逻辑：现在可以对已封包的数据进行更改，所以需要判断案件状态
                        if (!AssetBatchStatus.PACKET.getCode().equals(batchStatus)){
                            assetCaseInfo.setCaseStatus(AssetCaseStatus.WAIT_PACKET.getCode());
                        }
                    }
                    assetCaseInfo.setPacketTime(packetTime);
                    return assetCaseInfo;
                })
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(assetCaseInfoList)) {
            // 批量更新案件
            Lists.partition(assetCaseInfoList, configs.getJobConfig().getSpiltSize())
                    .forEach(page -> assetCaseInfoDAO.batchUpdateSelective(page));

            //先获取特批次
            if(!containRes){
                //新增流水记录
                assetCaseTurnManager.batchInsertPacketTurnRecord(ids, userName);
            }
        }
    }

    /**
     * 手动生成批次
     * @param assetBatchInfo 批次信息
     * @param orderNos 订单号
     * @param userName 操作人
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void manualGenerateBatch(AssetBatchInfo assetBatchInfo, List<String> orderNos, String userName) {
        String batchNo = assetBatchInfo.getBatchNo();
        // 重新统计批次信息
        AssetBatchCountBO assetBatchCountBO = assetCaseInfoDAO.countBatchByOrderNos(orderNos);
        // 更新批次
        long newCustCount = assetBatchInfo.getCustomerCount() + assetBatchCountBO.getUidCount();
        long newCaseCount = assetBatchInfo.getCaseCount() + assetBatchCountBO.getCaseCount();
        BigDecimal newTotalUnpaidPrincipal = assetBatchInfo.getTotalUnpaidPrincipal().add(assetBatchCountBO.getLftRepPrcSum());
        BigDecimal newTotalUnpaidAmt = assetBatchInfo.getTotalUnpaidAmt().add(assetBatchCountBO.getTotalUnpaidAmt());
        assetBatchInfo.setCustomerCount(newCustCount);
        assetBatchInfo.setCaseCount(newCaseCount);
        assetBatchInfo.setTotalUnpaidPrincipal(newTotalUnpaidPrincipal);
        assetBatchInfo.setTotalUnpaidAmt(newTotalUnpaidAmt);
        assetBatchInfo.setUpdatedBy(userName);

        AssetBatchInfoExample assetBatchInfoExample = new AssetBatchInfoExample();
        AssetBatchInfoExample.Criteria criteria = assetBatchInfoExample.createCriteria();
        criteria.andBatchNoEqualTo(batchNo);

        assetBatchInfoDAO.updateByExampleSelective(assetBatchInfo, assetBatchInfoExample);
        // 更新案件
        List<AssetCaseInfo> caseList = assetCaseInfoDAO.selectIdByOrderNos(orderNos);
        //因为需要计入流水，只有从INIT->WAIT_PACKET才需要记录流水
        List<Long> ids = caseList.stream().filter(assetCaseInfo -> AssetCaseStatus.INIT.getCode().equals(assetCaseInfo.getCaseStatus())).map(AssetCaseInfo::getId).collect(Collectors.toList());
        if(ids.size() != caseList.size()){
            throw new CjjClientException(ResponseCode.ASSET_CASE_OPERATE_ERROR.getCode(), ResponseCode.ASSET_CASE_OPERATE_ERROR.getMsg());
        }

        List<AssetCaseInfo> assetCaseInfoList = caseList.stream()
                .map(caseInfo -> {
                    AssetCaseInfo assetCaseInfo = new AssetCaseInfo();
                    assetCaseInfo.setId(caseInfo.getId());
                    assetCaseInfo.setBatchNo(batchNo);
                    assetCaseInfo.setUpdatedBy(userName);
                    assetCaseInfo.setCaseStatus(AssetCaseStatus.WAIT_PACKET.getCode());
                    return assetCaseInfo;
                })
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(assetCaseInfoList)) {
            // 批量更新案件
            Lists.partition(assetCaseInfoList, configs.getJobConfig().getSpiltSize())
                    .forEach(page -> assetCaseInfoDAO.batchUpdateSelective(page));
            assetCaseTurnManager.batchInsertPacketTurnRecord(ids, userName);
        }
    }


    /**
     * 打标结果回调，进行出让流水
     *
     * @param batchNo       批次号
     * @param tagRequestLog 请求流水
     * @param tagDetailList 打标结果
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void soldTagDone(String batchNo, TagRequestLog tagRequestLog, List<TagQueryResultResponse.TagDetail> tagDetailList) {
        String requestSerial = tagRequestLog.getRequestSerial();
        // 更新打标结果信息
        // 创建人为出让审批发起人
        String createdBy = tagRequestLog.getCreatedBy();
        List<String> orderNoTagSucList = this.updateCaseTagResult(TagTypeEnum.SOLD, tagDetailList, createdBy);
        // 打标成功:出让
        if (CollectionUtils.isEmpty(orderNoTagSucList)) {
            log.info("tag all fail after recycle tag,requestSerial:{}", requestSerial);
            return;
        }
        // 在案件的流水中生成一条动作为"打标成功"的流水
        String assignedSubject = assetBatchInfoDAO.selectAssignedSubjectByBatchNo(batchNo);
        assetCaseTurnManager.batchInsertSoldCaseTagTurnRecord(orderNoTagSucList, assignedSubject, createdBy);
    }

    /**
     * 更新案件打标结果
     *
     * @param tagDetailList 打标结果
     * @param operator      操作人
     * @return List<String> 成功的案件
     */
    private List<String> updateCaseTagResult(TagTypeEnum tagTypeEnum, List<TagQueryResultResponse.TagDetail> tagDetailList, String operator) {
        // 打标成功更新数据
        List<String> orderNoTagSucList = new ArrayList<>(tagDetailList.size());
        // 遍历打标结果
        List<AssetCaseInfo> caseTagResultUpdateList = tagDetailList.stream()
                .filter(tagDetail -> StringUtils.isNotBlank(tagDetail.getOrderNo()) && tagDetail.getStatusEnum() != null)
                .map(tagDetail -> {
                    String orderNo = tagDetail.getOrderNo();
                    TagBatchDetailStatusEnum statusEnum = tagDetail.getStatusEnum();
                    String statusDesc = tagDetail.getStatusDesc();
                    // 案件保存打标结果
                    AssetCaseInfo updateAssetCaseInfo = new AssetCaseInfo();
                    updateAssetCaseInfo.setOrderNo(orderNo);
                    updateAssetCaseInfo.setUpdatedBy(operator);
                    // 打标信息
                    updateAssetCaseInfo.setTagStatus(TagStatus.getByAoCode(statusEnum.name()));
                    // 打标成功
                    String fixTagTypeMsg = tagTypeEnum.getDesc() + "标签" + Constants.COLON_EN;
                    if (TagBatchDetailStatusEnum.DONE.equals(statusEnum)) {
                        updateAssetCaseInfo.setTagDesc(fixTagTypeMsg + (StringUtils.isBlank(statusDesc) ? "打标成功" : statusDesc));
                        // 添加到打标成功List
                        orderNoTagSucList.add(orderNo);
                        return updateAssetCaseInfo;
                    }
                    updateAssetCaseInfo.setTagDesc(fixTagTypeMsg + "打标失败，失败原因为" + (StringUtils.isBlank(statusDesc) ? "打标失败！" : statusDesc));
                    return updateAssetCaseInfo;
                }).collect(Collectors.toList());
        // 打标结果:更新
        assetCaseInfoDAO.batchUpdateSelectiveByOrderNo(caseTagResultUpdateList);
        // 打标结果数据若有错误，则错误数据丢弃后，打印Error日志
        int row = caseTagResultUpdateList.size();
        if (tagDetailList.size() != row) {
            log.error("update tag result partial suc after tag,tagTypeEnum:{},source:{},update:{}", tagTypeEnum, tagDetailList.size(), row);
            return orderNoTagSucList;
        }
        log.info("update tag result suc after tag,tagTypeEnum:{},source:{},update:{}", tagTypeEnum, tagDetailList.size(), row);
        return orderNoTagSucList;
    }

    /**
     * 预打标结果回调，进行案件状态回滚
     *
     * @param batchNo       批次号
     * @param tagRequestLog 请求流水
     * @param tagDetailList 打标结果
     */
    public void soldTagPreSoldRevert(String batchNo, TagRequestLog tagRequestLog, List<TagQueryResultResponse.TagDetail> tagDetailList) {
        String requestSerial = tagRequestLog.getRequestSerial();
        // 更新打标结果信息
        // 创建人为出让审批发起人
        String createdBy = tagRequestLog.getCreatedBy();
        List<String> orderNoTagSucList = this.updateCaseTagResult(TagTypeEnum.PRE_SOLD_REVERT, tagDetailList, createdBy);
        // 打标成功:待出让撤销
        if (CollectionUtils.isEmpty(orderNoTagSucList)) {
            log.info("soldTagPreSoldRevert:tag all fail after recycle tag,requestSerial:{}", requestSerial);
            return;
        }
        // 在案件的流水中生成一条动作为"待出让撤销"的流水
        assetCaseTurnManager.batchInsertSoldRevertCaseTagTurnRecord(orderNoTagSucList, createdBy);
    }

    /**
     * 预打标结果回调，进行案件状态回滚
     *
     * @param batchNo       批次号
     * @param tagRequestLog 请求流水
     * @param tagDetailList 打标结果
     */
    public void preSoldTagDone(String batchNo, TagRequestLog tagRequestLog, List<TagQueryResultResponse.TagDetail> tagDetailList) {
        String requestSerial = tagRequestLog.getRequestSerial();
        // 创建人取出让审批发起人，用于写入流水记录
        String createdBy = tagRequestLog.getCreatedBy();
        // 根据外部打标结果更新案件打标状态，返回打标成功的订单号列表
        List<String> orderNoTagSucList = this.updateCaseTagResult(TagTypeEnum.PRE_SOLD, tagDetailList, createdBy);
        // 若所有案件打标均失败，无需后续处理
        if (CollectionUtils.isEmpty(orderNoTagSucList)) {
            log.info("soldTagPreSold:tag all fail after recycle tag,requestSerial:{}", requestSerial);
            return;
        }
        // 为打标成功的案件插入"待出让"流转记录
        assetCaseTurnManager.batchInsertPreSoldCaseTagTurnRecord(orderNoTagSucList, createdBy);

        // 向核心系统查询打标成功案件的最新账单数据（range=T 表示查询全部期次）
        BillInfoByConditionReq req = new BillInfoByConditionReq();
        req.setTenantCode(Tenant.SHUHE.getCode());
        req.setLoanNos(orderNoTagSucList);
        // range=T：查询全量账单数据
        req.setRange("T");
        try {
            TnqBillRespFeignV2 tnqBillRespFeignV2 = collectionChannelFeignClient.getBillInfoByCondition(req);
            if (tnqBillRespFeignV2 != null && CollectionUtils.isNotEmpty(tnqBillRespFeignV2.getLoanList())) {
                // 以 billNo（订单号）为 key 构建 map，便于按订单查找账单
                Map<String, LoanInfoNewItemFeignV2> loanMap = tnqBillRespFeignV2.getLoanList().stream()
                        .collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, l -> l, (a, b) -> a));
                for (String orderNo : orderNoTagSucList) {
                    LoanInfoNewItemFeignV2 loanInfo = loanMap.get(orderNo);
                    if (loanInfo == null) {
                        // 外部账单中找不到该订单，跳过（可能是外部数据延迟）
                        log.warn("preSoldTagDone:loanInfo not found in bill response,orderNo:{}", orderNo);
                        continue;
                    }
                    // 更新 asset_case_info 中的剩余金额字段（汇总各期各费用类型的 unpaidAmt）
                    updateCaseAmtFromBillInfo(orderNo, loanInfo);
                    // 按期次更新 asset_repay_info 中的剩余/已还金额字段
                    updateRepayPlanFromBillInfo(orderNo, loanInfo);
                }
            } else {
                log.warn("preSoldTagDone:getBillInfoByCondition returned empty,batchNo:{},orderNos:{}", batchNo, orderNoTagSucList);
            }
        } catch (Exception e) {
            // 账单查询失败不阻断打标主流程，仅记录警告
            log.warn("preSoldTagDone:getBillInfoByCondition error,batchNo:{},orderNos:{}", batchNo, orderNoTagSucList, e);
        }

        // 检查该批次是否仍有未完成（PENDING）的打标请求
        // sceneKey=BATCH，sceneValue=batchNo，一个批次可能分多个请求异步打标
        int pendingCount = tagRequestLogDAO.countBySceneKeyAndSceneValueAndStatus(
                TagScene.BATCH.getCode(), batchNo, TagRequestStatus.PENDING.getCode());
        if (pendingCount == 0) {
            // 所有打标请求均已完成，重算批次汇总金额（幂等操作，多线程执行结果一致，无需加锁）
            recalculatePacketBatchTotals(batchNo);
        } else {
            log.info("preSoldTagDone:still {} pending tag requests for batchNo:{},skip recalculate", pendingCount, batchNo);
        }
    }

    /**
     * 批量打款成功后，更新案件状态为已打款
     *
     * @param batchNo           批次号
     * @param assetCaseInfoList 案件列表
     * @param caseStatusList    案件状态列表
     * @param enhanceDetails    批量enhance详情
     * @param repayDetailList   还款详情列表
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void updateByPayOffCase(String batchNo, List<AssetCaseInfo> assetCaseInfoList, List<String> caseStatusList, List<PlanRepayEnhanceDetail> enhanceDetails, List<PlanRepayDetail> repayDetailList) {
        //然后根据分组下的案件进行状态更新
        AssetCaseInfo assetCaseInfo = new AssetCaseInfo();
        assetCaseInfo.setCaseStatus(AssetCaseStatus.SQUARE.getCode());
        assetCaseInfo.setUpdatedBy(Constants.SYSTEM);
        //批量打款后，将batchNo和公司信息置空
        assetCaseInfo.setBatchNo("");
        assetCaseInfo.setCompanyCode("");
        assetCaseInfo.setCompanyShortName("");
        assetCaseInfo.setPacketTime(null);
        //更新条件
        List<String> orderNos = assetCaseInfoList.stream().map(AssetCaseInfo::getOrderNo).collect(Collectors.toList());
        //需要获取已还期数
        //获取所有订单信息
        BillInfoByConditionReq req = new BillInfoByConditionReq();
        req.setTenantCode(Tenant.SHUHE.getCode());
        req.setLoanNos(orderNos);
        req.setRange("T");
        TnqBillRespFeignV2 tnqBillRespFeignV2 = null;
        Map<String, Integer> countMap = new HashMap<>();
        Map<String,LoanInfoNewItemFeignV2> loanMap = new HashMap<>();
        try {
            tnqBillRespFeignV2 = collectionChannelFeignClient.getBillInfoByCondition(req);
            if (tnqBillRespFeignV2 != null) {
                List<LoanInfoNewItemFeignV2> loanList = tnqBillRespFeignV2.getLoanList();
                //把数据变成map key是billNo value是已结清的数量
                for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : loanList){
                    List<LoanTermNewItemFeignV2> termList = loanInfoNewItemFeignV2.getTermList();
                    if (CollectionUtils.isEmpty(termList)) {
                        continue;
                    }
                    //记录termStatus为S 的term数量
                    long count = termList.stream().filter(terms -> (terms.getTermStatus().equals(TermStatus.S))).count();
                    countMap.put(loanInfoNewItemFeignV2.getBillNo(), (int) count);
                    loanMap.put(loanInfoNewItemFeignV2.getBillNo(), loanInfoNewItemFeignV2);
                }
            }
        } catch (Exception e) {
            //不能影响后面的流程
            log.warn("payOffCase:getBillInfoByCondition error,orderNos:{}", orderNos, e);
        }
        //更新还款计划数据
        //再根据orderNo进行分组
        Map<String, List<PlanRepayEnhanceDetail>> newListMap = enhanceDetails.stream().collect(Collectors.groupingBy(PlanRepayEnhanceDetail::getOrderNo));
        //将 repayDetailList 按 stagePlanNo 分组，避免在循环中重复遍历
        Map<String, PlanRepayDetail> repayDetailMap = CollectionUtils.isEmpty(repayDetailList)
                ? Collections.emptyMap()
                : repayDetailList.stream().collect(Collectors.toMap(PlanRepayDetail::getStagePlanNo, detail -> detail, (v1, v2) -> v1));
        newListMap.forEach((orderNo, list) -> {
             for (PlanRepayEnhanceDetail detail:list){
                 LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = MapUtils.isEmpty(loanMap) ? null : loanMap.get(orderNo);
                 // 从 repayDetailMap 中获取对应的 PlanRepayDetail
                 PlanRepayDetail planRepayDetail = repayDetailMap.get(detail.getStagePlanNo());
                 updatePayInfo(detail, loanInfoNewItemFeignV2, planRepayDetail);
             }
        });
        //int updateCount = assetCaseInfoDAO.updateAssetCaseForSquareOrEliminate(assetCaseInfo, orderNos, caseStatusList);
        int sumCount = 0;
        for (String orderNo:orderNos){
            Integer count = MapUtils.isEmpty(countMap) ? null : countMap.get(orderNo);
            int updateCount = assetCaseInfoDAO.updateAssetCaseForSquare(assetCaseInfo, orderNo, count, caseStatusList);
            sumCount += updateCount;
        }
        log.info("payOffCase:updateCount:{},batchNo:{},orderNos:{}", sumCount, batchNo, orderNos);
        //更新完后，再根据batchNo获取是否有资产包信息 batchNo可能为空，就跳过
        if(StringUtils.isNotEmpty(batchNo) && !StringUtils.equals(batchNo, "空批次号")){
            updateAssetBatchInfo(batchNo, orderNos);
        }
    }

    /**
     * 批量打款成功后，更新资产包信息
     *
     * @param batchNo 批次号
     * @param orderNos 订单号列表
     */
    public void updateAssetBatchInfo(String batchNo, List<String> orderNos) {
        //判断资产包的状态是否待封包状态 否：打error日志，跳过， 是：重新汇总资产包的金额
        AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(batchNo);
        String batchStatus = assetBatchInfo.getBatchStatus();
        if(!AssetBatchStatus.WAIT_PACKET.getCode().equals(batchStatus)){
            log.error("payOffCase:batchStatus is not WAIT_PACKAGE,batchNo:{},batchStatus:{},orderNos:{}", batchNo, batchStatus, orderNos);
            throw new CjjClientException(ResponseCode.ASSET_BATCH_INFO_STATUS_NO_WAIT_PACKET.getCode(), ResponseCode.ASSET_BATCH_INFO_STATUS_NO_WAIT_PACKET.getMsg());
        }
        // 重新统计批次信息
        AssetBatchInfo updateAssetBatchInfo = new AssetBatchInfo();
        AssetBatchCountBO assetBatchCountBO = assetCaseInfoDAO.countBatchByBatchNoAndCaseStatus(Lists.newArrayList(AssetBatchStatus.WAIT_PACKET.getCode()), batchNo);
        //更新批次信息
        if(Objects.isNull(assetBatchCountBO) || assetBatchCountBO.getCaseCount() < 1){
            log.warn("payOffCase:assetBatchCountBO is null or caseCount < 1,batchNo:{}", batchNo);
            updateAssetBatchInfo.setCaseCount(0L);
            updateAssetBatchInfo.setCustomerCount(0L);
            updateAssetBatchInfo.setTotalUnpaidPrincipal(BigDecimal.ZERO);
            updateAssetBatchInfo.setTotalUnpaidAmt(BigDecimal.ZERO);
        }else {
            updateAssetBatchInfo.setCaseCount(assetBatchCountBO.getCaseCount());
            updateAssetBatchInfo.setCustomerCount(assetBatchCountBO.getUidCount());
            updateAssetBatchInfo.setTotalUnpaidPrincipal(assetBatchCountBO.getLftRepPrcSum());
            updateAssetBatchInfo.setTotalUnpaidAmt(assetBatchCountBO.getTotalUnpaidAmt());
        }

        //更新条件
        AssetBatchInfoExample assetBatchInfoExample = new AssetBatchInfoExample();
        AssetBatchInfoExample.Criteria updateBatchCriteria = assetBatchInfoExample.createCriteria();
        updateBatchCriteria.andBatchNoEqualTo(batchNo).andBatchStatusEqualTo(AssetBatchStatus.WAIT_PACKET.getCode());

        int updateBatchCount = assetBatchInfoDAO.updateByExampleSelective(updateAssetBatchInfo, assetBatchInfoExample);
        if(updateBatchCount != 1){
            log.error("payOffCase:updateAssetBatchInfo is fail,batchNo:{},batchStatus:{},orderNos:{}", batchNo, batchStatus, orderNos);
            throw new CjjClientException(ResponseCode.ASSET_BATCH_INFO_STATUS_NO_WAIT_PACKET.getCode(), ResponseCode.ASSET_BATCH_INFO_STATUS_NO_WAIT_PACKET.getMsg());
        }
        log.info("payOffCase:updateBatchCount:{},batchNo:{}", updateBatchCount, batchNo);
    }

    /**
     * 更新还款计划
     *
     * @param data               data
     * @param loanInfoNewItemFeignV2 loanInfoNewItemFeignV2
     * @param planRepayDetail    planRepayDetail 还款详情
     */
    public void updatePayInfo(PlanRepayEnhanceDetail data, LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2, PlanRepayDetail planRepayDetail) {
        String orderNo = data.getOrderNo();
        String stagePlanNo = data.getStagePlanNo();
        Long id = assetRepayInfoDAO.selectIdByOrderNoAndStgPlnNo(orderNo, stagePlanNo);
        //id为空跳过
        if(Objects.isNull(id)){
            return;
        }
        //必定存在
        AssetRepayInfo repayInfo = assetRepayInfoDAO.selectByPrimaryKey(id);
        //获取修改修改字段
        Date deductEndedAt;
        if (planRepayDetail != null && planRepayDetail.getDeductEndedAt() != null) {
            deductEndedAt = planRepayDetail.getDeductEndedAt();
            repayInfo.setRepDte(deductEndedAt);
        }
        //下面的金额都是分的，转换成元
        //剩余罚息
        Integer remainingInterest = data.getLeftInterest();
        BigDecimal remainingInterestYuan = new BigDecimal(remainingInterest).divide(new BigDecimal(100));
        repayInfo.setLftPayIts(remainingInterestYuan);
        //剩余本金
        Integer remainingPrincipal = data.getLeftPrincipal();
        BigDecimal remainingPrincipalYuan = new BigDecimal(remainingPrincipal).divide(new BigDecimal(100));
        repayInfo.setLftPayPrc(remainingPrincipalYuan);
        //剩余利息
        Integer leftFee = data.getLeftFee();
        BigDecimal leftFeeYuan = new BigDecimal(leftFee).divide(new BigDecimal(100));
        repayInfo.setLftPayInt(leftFeeYuan);
        //剩余担保费
        Integer remainingGuaranteeFee = data.getLeftWarrantyFee();
        BigDecimal remainingGuaranteeFeeYuan = new BigDecimal(remainingGuaranteeFee).divide(new BigDecimal(100));
        repayInfo.setLftPayGurAmt(remainingGuaranteeFeeYuan);
        //剩余滞纳金
        Integer remainingLateFee = data.getLeftLateFee();
        BigDecimal remainingLateFeeYuan = new BigDecimal(remainingLateFee).divide(new BigDecimal(100));
        repayInfo.setLftPayLatFee(remainingLateFeeYuan);
        //剩余总额
        Integer remainingTotal = data.getLeftAmount();
        BigDecimal remainingTotalYuan = new BigDecimal(remainingTotal).divide(new BigDecimal(100));
        repayInfo.setLftPaySum(remainingTotalYuan);
        //当期最新还款方式、当期逾期阶段、分期计划状态 这几个字段需要调用loan的方法
        //获取所有订单信息
        if (Objects.nonNull(loanInfoNewItemFeignV2)) {
            List<LoanTermNewItemFeignV2> termList = loanInfoNewItemFeignV2.getTermList();
            if (CollectionUtils.isNotEmpty(termList)) {
                List<LoanTermNewItemFeignV2> realDataList = termList.stream().filter(terms -> terms.getTermId().equals(stagePlanNo)).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(realDataList)) {
                    LoanTermNewItemFeignV2 loanTermNewItemFeignV2 = realDataList.get(0);
                    //还款方式
                    String deductType = loanTermNewItemFeignV2.getDeductType();
                    if(StringUtils.isNotEmpty(deductType)) {
                        DeductType deductTypeEnum = DeductType.valueOf(deductType);
                        //不为空的时候才赋值
                        if(deductTypeEnum != null) {
                            repayInfo.setDedTyp(deductTypeEnum.getDesc());
                        }
                    }
                    //逾期阶段
                    repayInfo.setOvdStt(loanTermNewItemFeignV2.getExceedStatus());
                    //分期计划状态
                    repayInfo.setStgStt(loanTermNewItemFeignV2.getTermStatus().toString());
                    //已还总额
                    Integer repaymentTotal = loanTermNewItemFeignV2.getPaidAmt();
                    BigDecimal repaymentTotalYuan = new BigDecimal(repaymentTotal).divide(new BigDecimal(100));
                    repayInfo.setRepSum(repaymentTotalYuan);
                    List<LoanBnpNewItemFeignV2> bnpList = loanTermNewItemFeignV2.getBnpList();
                    for (LoanBnpNewItemFeignV2 bnp : bnpList) {
                        String bnpType = bnp.getBnpType();
                        //PRINCIPAL|本金
                        //INTEREST|利息
                        //PENALTY|罚息
                        //LATE_FEE|滞纳金
                        //GUARANTEE_FEE|担保费
                        switch (bnpType) {
                            case "PRINCIPAL":
                                Integer principal = bnp.getPaidAmt();
                                if (principal != null) {
                                    //已还本金
                                    BigDecimal repaymentPrincipalYuan = new BigDecimal(principal).divide(new BigDecimal(100));
                                    repayInfo.setRepPrc(repaymentPrincipalYuan);
                                }
                                break;
                            case "INTEREST":
                                Integer interest = bnp.getPaidAmt();
                                if (interest != null) {
                                    //已还利息
                                    BigDecimal repaymentFeeYuan = new BigDecimal(interest).divide(new BigDecimal(100));
                                    repayInfo.setRepFee(repaymentFeeYuan);
                                }
                                break;
                            case "GUARANTEE_FEE":
                                Integer guarantee_fee = bnp.getPaidAmt();
                                if (guarantee_fee != null) {
                                    //已还担保费
                                    BigDecimal repaymentGuaranteeFeeYuan = new BigDecimal(guarantee_fee).divide(new BigDecimal(100));
                                    repayInfo.setRepWryFee(repaymentGuaranteeFeeYuan);
                                }
                                break;
                            case "PENALTY":
                                Integer penalty = bnp.getPaidAmt();
                                if (penalty != null) {
                                    //已还罚息
                                    BigDecimal repaymentInterestYuan = new BigDecimal(penalty).divide(new BigDecimal(100));
                                    repayInfo.setRepIts(repaymentInterestYuan);
                                }
                                break;
                            case "LATE_FEE":
                                Integer late_fee = bnp.getPaidAmt();
                                if (late_fee != null) {
                                    //已还滞纳金
                                    BigDecimal repaymentLateFeeYuan = new BigDecimal(late_fee).divide(new BigDecimal(100));
                                    repayInfo.setRepLatFee(repaymentLateFeeYuan);
                                }
                                break;
                            default: break;
                        }
                    }
                }
            }

        } else {
            log.warn("updateByPayOffCase:tnqBillRespFeignV2 loanInfoNewItemFeignV2 is null,orderNo:{}", orderNo);
        }
        assetRepayInfoDAO.updateByPrimaryKeySelective(repayInfo);
    }

    /**
     * 从账单数据更新案件剩余金额
     *
     * @param orderNo  订单号
     * @param loanInfo 账单数据
     */
    private void updateCaseAmtFromBillInfo(String orderNo, LoanInfoNewItemFeignV2 loanInfo) {
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        if (CollectionUtils.isEmpty(termList)) {
            log.warn("updateCaseAmtFromBillInfo:termList is empty,orderNo:{}", orderNo);
            return;
        }
        AssetCaseInfo caseInfo = assetCaseInfoDAO.selectByOrderNo(orderNo);
        if (caseInfo == null) {
            log.warn("updateCaseAmtFromBillInfo:caseInfo not found,orderNo:{}", orderNo);
            return;
        }
        // 汇总所有期次各费用类型的剩余金额（单位：分）
        // 外部接口按期次返回，需跨期累加得到案件维度的总剩余金额
        int overDuePrin = 0, overDueInt = 0, overDueGuarFee = 0, overDuePenalty = 0, overDueLateFee = 0;
        for (LoanTermNewItemFeignV2 term : termList) {
            List<LoanBnpNewItemFeignV2> bnpList = term.getBnpList();
            if (CollectionUtils.isEmpty(bnpList)) {
                continue;
            }
            // 每个 bnp 对应一种费用类型（PRINCIPAL/INTEREST/GUARANTEE_FEE/PENALTY/LATE_FEE）
            for (LoanBnpNewItemFeignV2 bnp : bnpList) {
                String bnpType = bnp.getBnpType();
                if (StringUtils.isEmpty(bnpType) || bnp.getUnpaidAmt() == null) {
                    continue;
                }
                switch (bnpType) {
                    case "PRINCIPAL":      overDuePrin    += bnp.getUnpaidAmt(); break;  // 剩余本金
                    case "INTEREST":       overDueInt     += bnp.getUnpaidAmt(); break;  // 剩余利息
                    case "GUARANTEE_FEE":  overDueGuarFee += bnp.getUnpaidAmt(); break;  // 剩余担保费
                    case "PENALTY":        overDuePenalty += bnp.getUnpaidAmt(); break;  // 剩余罚息
                    case "LATE_FEE":       overDueLateFee += bnp.getUnpaidAmt(); break;  // 剩余滞纳金
                    default: break;
                }
            }
        }
        // 外部接口金额单位为分，DB 存储单位为元，除以 100 转换
        caseInfo.setLftRepPrc(BigDecimal.valueOf(overDuePrin).divide(new BigDecimal(100)));
        caseInfo.setLftRepInt(BigDecimal.valueOf(overDueInt).divide(new BigDecimal(100)));
        caseInfo.setLftRepGuaFee(BigDecimal.valueOf(overDueGuarFee).divide(new BigDecimal(100)));
        caseInfo.setLftRepIts(BigDecimal.valueOf(overDuePenalty).divide(new BigDecimal(100)));
        caseInfo.setLftRepLatFee(BigDecimal.valueOf(overDueLateFee).divide(new BigDecimal(100)));
        // 已还期数：termStatus = S（已结清）的期次数量
        int payOffCnt = (int) termList.stream()
                .filter(t -> TermStatus.S.equals(t.getTermStatus()))
                .count();
        caseInfo.setPayOffCnt(payOffCnt);
        assetCaseInfoDAO.updateByPrimaryKeySelective(caseInfo);
        log.info("updateCaseAmtFromBillInfo:updated,orderNo:{}", orderNo);
    }

    /**
     * 从账单数据更新每期还款计划
     *
     * @param orderNo  订单号
     * @param loanInfo 账单数据
     */
    private void updateRepayPlanFromBillInfo(String orderNo, LoanInfoNewItemFeignV2 loanInfo) {
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        if (CollectionUtils.isEmpty(termList)) {
            log.warn("updateRepayPlanFromBillInfo:termList is empty,orderNo:{}", orderNo);
            return;
        }
        // 按期次逐条更新对应的还款计划记录
        for (LoanTermNewItemFeignV2 term : termList) {
            // termId 对应 asset_repay_info.stg_pln_no（分期计划编号）
            String stagePlanNo = term.getTermId();
            Long id = assetRepayInfoDAO.selectIdByOrderNoAndStgPlnNo(orderNo, stagePlanNo);
            if (id == null) {
                // 本地无此分期计划记录，跳过
                continue;
            }
            AssetRepayInfo repayInfo = assetRepayInfoDAO.selectByPrimaryKey(id);
            List<LoanBnpNewItemFeignV2> bnpList = term.getBnpList();
            if (CollectionUtils.isNotEmpty(bnpList)) {
                // totalUnpaid 用于计算该期总剩余金额（分），最终写入 lft_pay_sum
                int totalUnpaid = 0;
                for (LoanBnpNewItemFeignV2 bnp : bnpList) {
                    String bnpType = bnp.getBnpType();
                    if (StringUtils.isEmpty(bnpType)) {
                        continue;
                    }
                    // unpaidAmt：该费用类型的剩余金额（分）→ 写入 lft_pay_xxx 字段
                    // paidAmt：该费用类型的已还金额（分）→ 写入 rep_xxx 字段
                    Integer unpaidAmt = bnp.getUnpaidAmt();
                    Integer paidAmt = bnp.getPaidAmt();
                    switch (bnpType) {
                        case "PRINCIPAL":
                            // 本金
                            if (unpaidAmt != null) {
                                repayInfo.setLftPayPrc(new BigDecimal(unpaidAmt).divide(new BigDecimal(100)));
                                totalUnpaid += unpaidAmt;
                            }
                            if (paidAmt != null) {
                                repayInfo.setRepPrc(new BigDecimal(paidAmt).divide(new BigDecimal(100)));
                            }
                            break;
                        case "INTEREST":
                            // 利息
                            if (unpaidAmt != null) {
                                repayInfo.setLftPayInt(new BigDecimal(unpaidAmt).divide(new BigDecimal(100)));
                                totalUnpaid += unpaidAmt;
                            }
                            if (paidAmt != null) {
                                repayInfo.setRepFee(new BigDecimal(paidAmt).divide(new BigDecimal(100)));
                            }
                            break;
                        case "PENALTY":
                            // 罚息
                            if (unpaidAmt != null) {
                                repayInfo.setLftPayIts(new BigDecimal(unpaidAmt).divide(new BigDecimal(100)));
                                totalUnpaid += unpaidAmt;
                            }
                            if (paidAmt != null) {
                                repayInfo.setRepIts(new BigDecimal(paidAmt).divide(new BigDecimal(100)));
                            }
                            break;
                        case "LATE_FEE":
                            // 滞纳金
                            if (unpaidAmt != null) {
                                repayInfo.setLftPayLatFee(new BigDecimal(unpaidAmt).divide(new BigDecimal(100)));
                                totalUnpaid += unpaidAmt;
                            }
                            if (paidAmt != null) {
                                repayInfo.setRepLatFee(new BigDecimal(paidAmt).divide(new BigDecimal(100)));
                            }
                            break;
                        case "GUARANTEE_FEE":
                            // 担保费
                            if (unpaidAmt != null) {
                                repayInfo.setLftPayGurAmt(new BigDecimal(unpaidAmt).divide(new BigDecimal(100)));
                                totalUnpaid += unpaidAmt;
                            }
                            if (paidAmt != null) {
                                repayInfo.setRepWryFee(new BigDecimal(paidAmt).divide(new BigDecimal(100)));
                            }
                            break;
                        default: break;
                    }
                }
                // 该期所有费用类型剩余金额之和（分 → 元）
                repayInfo.setLftPaySum(new BigDecimal(totalUnpaid).divide(new BigDecimal(100)));
            }
            // 还款方式（主动/代扣等）
            if (StringUtils.isNotEmpty(term.getDeductType())) {
                DeductType deductTypeEnum = DeductType.valueOf(term.getDeductType());
                if (deductTypeEnum != null) {
                    repayInfo.setDedTyp(deductTypeEnum.getDesc());
                }
            }
            // 逾期阶段
            repayInfo.setOvdStt(term.getExceedStatus());
            // 分期计划状态
            if (term.getTermStatus() != null) {
                repayInfo.setStgStt(term.getTermStatus().toString());
            }
            // 当期已还总额（分 → 元）
            if (term.getPaidAmt() != null) {
                repayInfo.setRepSum(new BigDecimal(term.getPaidAmt()).divide(new BigDecimal(100)));
            }
            assetRepayInfoDAO.updateByPrimaryKeySelective(repayInfo);
        }
        log.info("updateRepayPlanFromBillInfo:updated {} terms,orderNo:{}", termList.size(), orderNo);
    }

    /**
     * 重新计算并更新已封包批次的汇总金额（幂等操作）
     *
     * @param batchNo 批次号
     */
    private void recalculatePacketBatchTotals(String batchNo) {
        // 统计批次下所有有效案件（排除已剔除），不限制 case_status
        // 原因：打标回调时案件可能处于 PACKET/SOLD 等不同状态，只排除 ELIMINATE 即可
        List<String> validStatusList = Arrays.stream(AssetCaseStatus.values())
                .map(AssetCaseStatus::getCode)
                .filter(code -> !AssetCaseStatus.ELIMINATE.getCode().equals(code))
                .collect(Collectors.toList());
        AssetBatchCountBO assetBatchCountBO = assetCaseInfoDAO.countBatchByBatchNoAndCaseStatus(
                validStatusList, batchNo);
        AssetBatchInfo updateAssetBatchInfo = new AssetBatchInfo();
        if (Objects.isNull(assetBatchCountBO) || assetBatchCountBO.getCaseCount() < 1) {
            // 批次下已无有效案件，跳过更新，避免误清零
            log.warn("recalculatePacketBatchTotals:no valid cases found,batchNo:{},skip update", batchNo);
            return;
        } else {
            // 使用最新统计结果更新批次汇总字段
            updateAssetBatchInfo.setCaseCount(assetBatchCountBO.getCaseCount());
            updateAssetBatchInfo.setCustomerCount(assetBatchCountBO.getUidCount());
            // 剩余本金合计
            updateAssetBatchInfo.setTotalUnpaidPrincipal(assetBatchCountBO.getLftRepPrcSum());
            // 剩余总金额合计（本金 + 利息 + 担保费 + 罚息 + 滞纳金）
            updateAssetBatchInfo.setTotalUnpaidAmt(assetBatchCountBO.getTotalUnpaidAmt());
        }
        AssetBatchInfoExample assetBatchInfoExample = new AssetBatchInfoExample();
        assetBatchInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo);
        int updateCount = assetBatchInfoDAO.updateByExampleSelective(updateAssetBatchInfo, assetBatchInfoExample);
        log.info("recalculatePacketBatchTotals:updated batchNo:{},updateCount:{}", batchNo, updateCount);
    }
}
