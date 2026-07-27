package cn.caijiajia.themis.application.service.tag;

import cn.caijiajia.accountingoperation.common.constants.tag.InterfaceTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagSourceEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.req.tag.TagOrderReq;
import cn.caijiajia.accountingoperation.common.req.tag.TagQueryResultReq;
import cn.caijiajia.accountingoperation.common.resp.BaseResponse;
import cn.caijiajia.accountingoperation.common.resp.tag.TagQueryResultResponse;
import cn.caijiajia.accountingoperation.feignclient.MarkTagFeignClient;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalDetailResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.manager.asset.AssetCaseInfoManager;
import cn.caijiajia.themis.application.manager.law.LawCaseInfoManager;
import cn.caijiajia.themis.application.service.approval.ApprovalService;
import cn.caijiajia.themis.application.service.law.LawContractService;
import cn.caijiajia.themis.application.service.law.LawSftpPushService;
import cn.caijiajia.themis.application.service.system.CompanyService;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.*;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.constant.ThreadPoolConstants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.*;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 打标
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class TagService {
    @Resource
    private MarkTagFeignClient markTagFeignClient;
    @Resource
    private ApprovalService approvalService;
    @Resource
    private LawContractService lawContractService;
    @Resource
    private CompanyService companyService;
    @Resource
    private LawCaseInfoManager lawCaseInfoManager;
    @Resource
    private AssetCaseInfoManager assetCaseInfoManager;
    @Resource
    private TagRequestLogDAO tagRequestLogDAO;
    @Resource
    private LawBatchInfoDAO lawBatchInfoDAO;
    @Resource
    private AssetBatchInfoDAO assetBatchInfoDAO;
    @Resource
    private LawCaseInfoDAO lawCaseInfoDAO;
    @Resource
    private AssetCaseInfoDAO assetCaseInfoDAO;
    @Resource
    private LawCaseTurnRecordDAO lawCaseTurnRecordDAO;
    @Resource
    private Configs configs;
    @Resource
    private DistributedLock distributedLock;
    @Resource(name = ThreadPoolConstants.THEMIS_CORE_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource(name = ThreadPoolConstants.THEMIS_ASSET_CORE_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolAssetCoreTaskExecutor;

    /**
     * by案件打标
     *
     * @param orderNo     订单号
     * @param companyCode 公司Code
     * @param tagType     标签类型
     */
    public void tryTagCaseAsync(String orderNo, String companyCode, TagTypeEnum tagType) {
        // 获取当前用户
        SysUserBO sysUserBO = UserContext.get();
        // 封装任务
        Runnable runnable = () -> this.tryTagCase(orderNo, companyCode, tagType);
        // 异步打标
        threadPoolTaskExecutor.execute(() -> ThreadLocalUtil.wrapperSysUserBO(runnable, sysUserBO));
    }

    /**
     * by案件打标
     *
     * @param orderNo     订单号
     * @param companyCode 公司Code
     * @param tagType     标签类型
     */
    private void tryTagCase(String orderNo, String companyCode, TagTypeEnum tagType) {
        try {
            // 案件打标
            this.tagCase(orderNo, companyCode, tagType);
        } catch (Exception e) {
            log.error("tag error,orderNo:{},tagType:{}", orderNo, tagType, e);
        }
    }

    /**
     * by案件打标
     *
     * @param orderNo     订单号
     * @param companyCode 公司Code
     * @param tagType     标签类型
     * @return String errorMsg
     */
    public String tagCase(String orderNo, String companyCode, TagTypeEnum tagType) {
        // 案件
        Long id = lawCaseInfoDAO.selectIdByOrderNo(orderNo);
        if (id == null) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        // 打标扩展参数
        JSONObject extend = this.getLawTagExtendByCase(orderNo, companyCode, tagType);
        // 请求序列号
        String requestSerial = IDUtils.genUUID();
        // 请求
        TagOrderReq tagOrderReq = new TagOrderReq();
        tagOrderReq.setRequestSerial(requestSerial);
        tagOrderReq.setOrderNos(Collections.singletonList(orderNo));
        tagOrderReq.setBizSerial(orderNo);
        tagOrderReq.setTagType(tagType);
        tagOrderReq.setTagDate(new Date());
        tagOrderReq.setTagSourceEnum(TagSourceEnum.THEMIS);
        // 异步
        tagOrderReq.setInterfaceTypeEnum(InterfaceTypeEnum.ASYNC);
        tagOrderReq.setExtend(extend);
        // 打标
        String msg = StringUtils.EMPTY;
        BaseResponse baseResponse = null;
        try {
            baseResponse = RetryUtils.retryCallWhenFeignTimeOut(() -> markTagFeignClient.tagOrder(tagOrderReq), configs.getHttpRetryTimes());
        } catch (Exception e) {
            ExceptionUtil.dealFeignClientException(e, "tag error,orderNo:{}", orderNo);
            String str = ExceptionUtil.getMessageFromException(e);
            msg = tagType.getDesc() + "标签打标失败，失败原因为" + str;
        }
        SysUserBO sysUserBO = UserContext.get();
        String realName = sysUserBO == null ? Constants.SYSTEM : sysUserBO.getRealName();
        // 记录流水
        TagRequestLogWithBLOBs tagRequestLog = new TagRequestLogWithBLOBs();
        tagRequestLog.setRequestSerial(requestSerial);
        tagRequestLog.setSceneValue(orderNo);
        tagRequestLog.setSceneKey(TagScene.CASE.getCode());
        tagRequestLog.setTagType(tagType.name());
        tagRequestLog.setStatus(StringUtils.isBlank(msg) ? TagRequestStatus.PENDING.getCode() : TagRequestStatus.DONE.getCode());
        tagRequestLog.setCreatedBy(realName);
        tagRequestLog.setReq(JsonUtil.writeValueAsString(tagOrderReq));
        tagRequestLog.setResp(JsonUtil.writeValueAsString(baseResponse == null ? msg : baseResponse));
        int row = tagRequestLogDAO.insertSelective(tagRequestLog);
        log.info("tag case,orderNo:{},requestSerial:{},log:{}", orderNo, requestSerial, row);
        // 更新案件打标结果
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setId(id);
        updateLawCaseInfo.setTagStatus(StringUtils.isBlank(msg) ? TagStatus.PENDING.getCode() : TagStatus.FAIL.getCode());
        updateLawCaseInfo.setTagDesc(StringConvertUtil.cutShort(msg, Constants.MSG_MAX_LENGTH));
        row = lawCaseInfoDAO.updateByPrimaryKeySelective(updateLawCaseInfo);
        log.info("tag case,orderNo:{},requestSerial:{},case size:{}", orderNo, requestSerial, row);
        return msg;
    }

    /**
     * 批次打标
     *
     * @param batchNo    批次号
     * @param tagTypeStr 打标类型
     * @param operator   操作人
     */
    public void tagLawBatch(String batchNo, String tagTypeStr, String operator) {
        // 处理业务
        TagTypeEnum tagType = INameConvertEnumUtils.convertToEnum(TagTypeEnum.class, tagTypeStr);
        if (tagType == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "打标类型错误，请填写正确后，重试！");
        }
        switch (tagType) {
            case LITIGATION:
                this.tryTagBatchWhenEntrust(batchNo, operator);
                break;
            case LITIGATION_REVERT:
                this.tryTagBatchWhenRecycle(batchNo, operator);
                break;
            default:
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "打标类型错误，请填写正确后，重试！");
        }
    }

    /**
     * 资处批次打标
     *
     * @param batchNo    批次号
     * @param tagTypeStr 打标类型
     * @param operator   操作人
     */
    public void tagAssetBatch(String batchNo, String tagTypeStr, String operator) {
        // 处理业务
        TagTypeEnum tagType = INameConvertEnumUtils.convertToEnum(TagTypeEnum.class, tagTypeStr);
        if (tagType == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "打标类型错误，请填写正确后，重试！");
        }
        switch (tagType) {
            case PRE_SOLD:
                // 待出让
                this.tryTagAssetBatchWhenPacket(batchNo, operator);
                break;
            case PRE_SOLD_REVERT:
                // 待出让撤销
                break;
            case SOLD:
                // 出让
                this.tryTagAssetBatchWhenSold(batchNo, operator);
                break;
            default:
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "打标类型错误，请填写正确后，重试！");
        }
    }

    /**
     * 资处案件打标
     *
     * @param batchNo    批次号
     * @param orderNos   资产编号
     * @param tagTypeStr 打标类型
     * @param operator   操作人
     */
    public void tagAssetCase(String batchNo, List<String> orderNos, String tagTypeStr, String operator) {
        // 处理业务
        TagTypeEnum tagType = INameConvertEnumUtils.convertToEnum(TagTypeEnum.class, tagTypeStr);
        if (tagType == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "打标类型错误，请填写正确后，重试！");
        }
        switch (tagType) {
            case PRE_SOLD:
                // 待出让
                this.tryTagAssetCaseWhenPreSold(batchNo, orderNos, operator);
                break;
            case PRE_SOLD_REVERT:
                // 待出让撤销
                this.tryTagAssetCaseWhenPreSoldRevert(batchNo, orderNos, operator);
                break;
            case SOLD:
                // 出让
                this.tryTagAssetCaseWhenSold(batchNo, orderNos, operator);
                break;
            default:
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "打标类型错误，请填写正确后，重试！");
        }
    }

    /**
     * by批次打标-委案
     *
     * @param batchNo  批次号
     * @param operator 操作人
     */
    private void tryTagBatchWhenEntrust(String batchNo, String operator) {
        try {
            // 打标
            List<String> orderNoList = lawCaseInfoDAO.selectOrderNoByBatchNoAndCaseStatus(batchNo, LawCaseStatus.TO_BE_ENTRUST.getCode());
            if (CollectionUtils.isEmpty(orderNoList)) {
                log.info("tag batch no case when entrust,batchNo:{}", batchNo);
                return;
            }
            threadPoolTaskExecutor.execute(() -> this.tagLawBatch(batchNo, orderNoList, TagTypeEnum.LITIGATION, operator));
        } catch (Exception e) {
            log.error("tag batch error when entrust,batchNo:{}", batchNo, e);
        }
    }

    /**
     * by批次打标-回收
     *
     * @param batchNo  批次号
     * @param operator 操作人
     */
    private void tryTagBatchWhenRecycle(String batchNo, String operator) {
        try {
            // 打标
            Date entrustEndDate = new Date();
            List<String> orderNoList = lawCaseInfoDAO.selectOrderNoByParam(batchNo, LawCaseStatus.ENTRUSTED.getCode(), entrustEndDate);
            if (CollectionUtils.isEmpty(orderNoList)) {
                log.info("tag batch no case when recycle,batchNo:{}", batchNo);
                return;
            }
            threadPoolTaskExecutor.execute(() -> this.tagLawBatch(batchNo, orderNoList, TagTypeEnum.LITIGATION_REVERT, operator));
        } catch (Exception e) {
            log.error("tag batch error when recycle,batchNo:{}", batchNo, e);
        }
    }

    /**
     * by批次打标-手工补偿
     *
     * @param batchNo     批次号
     * @param orderNoList 需要打标的订单号列表
     * @param tagType     打标类型
     * @param operator    操作人
     */
    public void tryTagBatchWhenManual(String batchNo, List<String> orderNoList, TagTypeEnum tagType, String operator) {
        try {
            // 打标
            if (CollectionUtils.isEmpty(orderNoList)) {
                log.info("tag batch no case when manual,batchNo:{}", batchNo);
                return;
            }
            threadPoolTaskExecutor.execute(() -> this.tagLawBatch(batchNo, orderNoList, tagType, operator));
        } catch (Exception e) {
            log.error("tag batch error when manual,batchNo:{}", batchNo, e);
        }
    }

    /**
     * by批次打标-待出让
     *
     * @param batchNo  批次号
     * @param operator 操作人
     */
    private void tryTagAssetBatchWhenPacket(String batchNo, String operator) {
        try {
            // 获取当前批次下，已封包的案件
            List<String> orderNoList = assetCaseInfoDAO.selectOrderNoByBatchNoAndCaseStatus(batchNo, AssetCaseStatus.PACKET.getCode());
            if (CollectionUtils.isEmpty(orderNoList)) {
                log.info("tag asset batch no case when packet,batchNo:{}", batchNo);
                return;
            }
            // 异步打标
            Runnable runnable = () -> this.tagAssetBatch(batchNo, orderNoList, TagTypeEnum.PRE_SOLD, operator);
            threadPoolAssetCoreTaskExecutor.execute(() -> {
                try {
                    // 统计耗时
                    TimeCostUtils.wrapperTimeCost(runnable, "tag asset batch when packet", batchNo);
                } catch (Exception e) {
                    log.error("tag asset batch when packet error,batchNo:{}", batchNo, e);
                }
            });
        } catch (Exception e) {
            log.error("tag asset batch when packet error,batchNo:{}", batchNo, e);
        }
    }

    /**
     * by批次打标-出让
     *
     * @param batchNo  批次号
     * @param operator 操作人
     */
    private void tryTagAssetBatchWhenSold(String batchNo, String operator) {
        try {
            // 获取当前批次下，待发送债转短信的案件
            List<String> orderNoList = assetCaseInfoDAO.selectOrderNoByBatchNoAndCaseStatus(batchNo, AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode());
            if (CollectionUtils.isEmpty(orderNoList)) {
                log.info("tag asset batch no case when sold,batchNo:{}", batchNo);
                return;
            }
            // 异步打标
            Runnable runnable = () -> this.tagAssetBatch(batchNo, orderNoList, TagTypeEnum.SOLD, operator);
            threadPoolAssetCoreTaskExecutor.execute(() -> {
                try {
                    // 统计耗时
                    TimeCostUtils.wrapperTimeCost(runnable, "tag asset batch when sold", batchNo);
                } catch (Exception e) {
                    log.error("tag asset batch when sold error,batchNo:{}", batchNo, e);
                }
            });
        } catch (Exception e) {
            log.error("tag asset batch when sold error,batchNo:{}", batchNo, e);
        }
    }

    /**
     * by订单号打标-出让
     * @param batchNo batchNo
     * @param orderNoList orderNos
     * @param operator operator
     */
    private void tryTagAssetCaseWhenSold(String batchNo, List<String> orderNoList, String operator) {
        try {
            if (CollectionUtils.isEmpty(orderNoList) || StringUtils.isEmpty(batchNo)) {
                log.info("tag asset batch no case when recycle,batchNo:{}, orderNos:{}", batchNo, orderNoList);
                return;
            }
            // 异步打标
            Runnable runnable = () -> this.tagAssetOrderNos(batchNo, orderNoList, TagTypeEnum.SOLD, operator);
            threadPoolAssetCoreTaskExecutor.execute(() -> {
                try {
                    // 统计耗时
                    TimeCostUtils.wrapperTimeCost(runnable, "tag asset case when sold", batchNo);
                } catch (Exception e) {
                    log.error("tag asset case error when sold,batchNo:{}", batchNo, e);
                }
            });
        } catch (Exception e) {
            log.error("tag asset case when sold error,batchNo:{}, orderNos:{}", batchNo, orderNoList, e);
        }
    }

    /**
     * by订单号打标-待出让
     * @param batchNo batchNo
     * @param orderNoList orderNos
     * @param operator operator
     */
    private void tryTagAssetCaseWhenPreSold(String batchNo, List<String> orderNoList, String operator) {
        try {
            if (CollectionUtils.isEmpty(orderNoList)) {
                log.info("tag asset batch no case when recycle,batchNo:{}, orderNos:{}", batchNo, orderNoList);
                return;
            }
            // 异步打标
            Runnable runnable = () -> this.tagAssetOrderNos(batchNo, orderNoList, TagTypeEnum.PRE_SOLD, operator);
            threadPoolAssetCoreTaskExecutor.execute(() -> {
                try {
                    // 统计耗时
                    TimeCostUtils.wrapperTimeCost(runnable, "tag asset case when preSold", operator);
                } catch (Exception e) {
                    log.error("tag asset case error when preSold,batchNo:{}, operator:{}", batchNo, operator, e);
                }
            });
        } catch (Exception e) {
            log.error("tag asset case when preSold error,batchNo:{}, orderNos:{}", batchNo, orderNoList, e);
        }
    }

    /**
     * by订单号打标-待出让撤销
     * @param batchNo batchNo
     * @param orderNoList orderNos
     * @param operator operator
     */
    private void tryTagAssetCaseWhenPreSoldRevert(String batchNo, List<String> orderNoList, String operator) {
        try {
            if (CollectionUtils.isEmpty(orderNoList)) {
                log.info("tag asset batch no case when recycle,batchNo:{}, orderNos:{}", batchNo, orderNoList);
                return;
            }
            // 异步打标
            Runnable runnable = () -> this.tagAssetOrderNos(batchNo, orderNoList, TagTypeEnum.PRE_SOLD_REVERT, operator);
            threadPoolAssetCoreTaskExecutor.execute(() -> {
                try {
                    // 统计耗时
                    TimeCostUtils.wrapperTimeCost(runnable, "tag asset case when soldRevert", operator);
                } catch (Exception e) {
                    log.error("tag asset case error when soldRevert,batchNo:{}", batchNo, e);
                }
            });
        } catch (Exception e) {
            log.error("tag asset case when soldRevert error,batchNo:{}, orderNos:{}", batchNo, orderNoList, e);
        }
    }

    /**
     * by批次打标
     *
     * @param batchNo     批次号
     * @param orderNoList 订单号
     * @param tagType     标签类型
     * @param operator    操作人
     */
    private void tagLawBatch(String batchNo, List<String> orderNoList, TagTypeEnum tagType, String operator) {
        // 获取扩展参数
        JSONObject extend = this.getLawTagExtendByBatch(batchNo, tagType);
        // 按照AO校验批量大小，来分组
        Map<String, Object> tagBatchSizeMap = configs.getTagBatchConfig();
        int tagBatchSize = (int) tagBatchSizeMap.get("batchTagSize");
        List<List<String>> orderNoPageList = Lists.partition(orderNoList, tagBatchSize);
        // 变量
        orderNoPageList.forEach(list -> {
            try {
                String requestSerial = IDUtils.genUUID();
                // 请求
                TagOrderReq tagOrderReq = new TagOrderReq();
                tagOrderReq.setRequestSerial(requestSerial);
                tagOrderReq.setOrderNos(list);
                tagOrderReq.setBizSerial(batchNo);
                tagOrderReq.setTagType(tagType);
                tagOrderReq.setTagDate(new Date());
                tagOrderReq.setTagSourceEnum(TagSourceEnum.THEMIS);
                // 异步
                tagOrderReq.setInterfaceTypeEnum(InterfaceTypeEnum.ASYNC);
                tagOrderReq.setExtend(extend);
                // 打标
                String msg = StringUtils.EMPTY;
                BaseResponse baseResponse = null;
                try {
                    baseResponse = RetryUtils.retryCallWhenFeignTimeOut(() -> markTagFeignClient.tagOrder(tagOrderReq), configs.getHttpRetryTimes());
                } catch (Exception e) {
                    ExceptionUtil.dealFeignClientException(e, "tag error,batchNo:{}", batchNo);
                    String str = ExceptionUtil.getMessageFromException(e);
                    msg = tagType.getDesc() + "标签打标失败，失败原因为" + str;
                }
                // 记录流水
                TagRequestLogWithBLOBs tagRequestLog = new TagRequestLogWithBLOBs();
                tagRequestLog.setRequestSerial(requestSerial);
                tagRequestLog.setSceneValue(batchNo);
                tagRequestLog.setSceneKey(TagScene.BATCH.getCode());
                tagRequestLog.setTagType(tagType.name());
                tagRequestLog.setStatus(StringUtils.isBlank(msg) ? TagRequestStatus.PENDING.getCode() : TagRequestStatus.DONE.getCode());
                tagRequestLog.setCreatedBy(operator);
                tagRequestLog.setReq(JsonUtil.writeValueAsString(tagOrderReq));
                tagRequestLog.setResp(JsonUtil.writeValueAsString(baseResponse == null ? msg : baseResponse));
                int row = tagRequestLogDAO.insertSelective(tagRequestLog);
                log.info("tag batch,batchNo:{},requestSerial:{},insert:{}", batchNo, requestSerial, row);
                // 更新案件打标结果
                LawCaseInfoExample lawCaseInfoExample = new LawCaseInfoExample();
                lawCaseInfoExample.createCriteria().andOrderNoIn(list);
                LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
                updateLawCaseInfo.setTagStatus(StringUtils.isBlank(msg) ? TagStatus.PENDING.getCode() : TagStatus.FAIL.getCode());
                updateLawCaseInfo.setTagDesc(StringConvertUtil.cutShort(msg, Constants.MSG_MAX_LENGTH));
                row = lawCaseInfoDAO.updateByExampleSelective(updateLawCaseInfo, lawCaseInfoExample);
                log.info("tag batch,batchNo:{},requestSerial:{},update:{}", batchNo, requestSerial, row);
            } catch (Exception e) {
                log.error("tag batch error,list:{}", list, e);
            }
        });
    }

    /**
     * by批次打标
     *
     * @param batchNo     批次号
     * @param orderNoList 订单号
     * @param tagType     标签类型
     * @param operator    操作人
     */
    private void tagAssetBatch(String batchNo, List<String> orderNoList, TagTypeEnum tagType, String operator) {
        // 打标
        AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(batchNo);
        // 受让主体
        String assignedSubject = assetBatchInfo.getAssignedSubject();
        // 按照AO校验批量大小，来分组
        Map<String, Object> tagBatchSizeMap = configs.getTagBatchConfig();
        int tagBatchSize = (int) tagBatchSizeMap.get("batchTagSize");
        List<List<String>> orderNoPageList = Lists.partition(orderNoList, tagBatchSize);
        // 扩展
        JSONObject extend = new JSONObject();
        if (StringUtils.isNotBlank(assignedSubject)) {
            extend.put("soldTo", assignedSubject);
        }
        // 变量
        orderNoPageList.forEach(list -> {
            try {
                String requestSerial = IDUtils.genUUID();
                // 请求
                TagOrderReq tagOrderReq = new TagOrderReq();
                tagOrderReq.setRequestSerial(requestSerial);
                tagOrderReq.setOrderNos(list);
                tagOrderReq.setBizSerial(batchNo);
                tagOrderReq.setTagType(tagType);
                tagOrderReq.setTagDate(new Date());
                tagOrderReq.setTagSourceEnum(TagSourceEnum.THEMIS);
                // 异步
                tagOrderReq.setInterfaceTypeEnum(InterfaceTypeEnum.ASYNC);
                tagOrderReq.setExtend(extend);
                // 打标
                String msg = StringUtils.EMPTY;
                BaseResponse baseResponse = null;
                try {
                    // 超时重试
                    baseResponse = RetryUtils.retryCallWhenFeignTimeOut(() -> markTagFeignClient.tagOrder(tagOrderReq), configs.getHttpRetryTimes());
                } catch (Exception e) {
                    ExceptionUtil.dealFeignClientException(e, "tag error,batchNo:{}", batchNo);
                    String str = ExceptionUtil.getMessageFromException(e);
                    msg = tagType.getDesc() + "标签打标失败，失败原因为" + str;
                }
                // 记录流水
                TagRequestLogWithBLOBs tagRequestLog = new TagRequestLogWithBLOBs();
                tagRequestLog.setRequestSerial(requestSerial);
                tagRequestLog.setSceneValue(batchNo);
                tagRequestLog.setSceneKey(TagScene.BATCH.getCode());
                tagRequestLog.setTagType(tagType.name());
                tagRequestLog.setStatus(StringUtils.isBlank(msg) ? TagRequestStatus.PENDING.getCode() : TagRequestStatus.DONE.getCode());
                tagRequestLog.setCreatedBy(operator);
                tagRequestLog.setReq(JsonUtil.writeValueAsString(tagOrderReq));
                tagRequestLog.setResp(JsonUtil.writeValueAsString(baseResponse == null ? msg : baseResponse));
                int row = tagRequestLogDAO.insertSelective(tagRequestLog);
                log.info("tag asset batch,batchNo:{},requestSerial:{},insert:{}", batchNo, requestSerial, row);
                // 更新案件打标结果
                AssetCaseInfo updateAssetCaseInfo = new AssetCaseInfo();
                updateAssetCaseInfo.setTagStatus(StringUtils.isBlank(msg) ? TagStatus.PENDING.getCode() : TagStatus.FAIL.getCode());
                updateAssetCaseInfo.setTagDesc(StringConvertUtil.cutShort(msg, Constants.MSG_MAX_LENGTH));
                // 条件
                AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
                assetCaseInfoExample.createCriteria().andOrderNoIn(list);
                row = assetCaseInfoDAO.updateByExampleSelective(updateAssetCaseInfo, assetCaseInfoExample);
                log.info("tag asset batch,batchNo:{},requestSerial:{},update:{}", batchNo, requestSerial, row);
            } catch (Exception e) {
                log.error("tag asset batch error,list:{}", list, e);
            }
        });
    }

    /**
     * by订单号打标
     *
     * @param batchNo     批次号
     * @param orderNoList 订单号
     * @param tagType     标签类型
     * @param operator    操作人
     */
    private void tagAssetOrderNos(String batchNo, List<String> orderNoList, TagTypeEnum tagType, String operator) {
        // 受让主体
        String assignedSubject = null;
        // 扩展
        JSONObject extend = new JSONObject();
        // 打标
        if(StringUtils.isNotEmpty(batchNo)){
            AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(batchNo);
            // 受让主体
            assignedSubject = assetBatchInfo.getAssignedSubject();
            extend.put("soldTo", assignedSubject);
        }
        // 按照AO校验批量大小，来分组
        Map<String, Object> tagBatchSizeMap = configs.getTagBatchConfig();
        int tagBatchSize = (int) tagBatchSizeMap.get("batchTagSize");
        List<List<String>> orderNoPageList = Lists.partition(orderNoList, tagBatchSize);
        // 变量
        orderNoPageList.forEach(list -> {
            try {
                String requestSerial = IDUtils.genUUID();
                // 请求
                TagOrderReq tagOrderReq = new TagOrderReq();
                tagOrderReq.setRequestSerial(requestSerial);
                tagOrderReq.setOrderNos(list);
                tagOrderReq.setBizSerial(batchNo);
                tagOrderReq.setTagType(tagType);
                tagOrderReq.setTagDate(new Date());
                tagOrderReq.setTagSourceEnum(TagSourceEnum.THEMIS);
                // 异步
                tagOrderReq.setInterfaceTypeEnum(InterfaceTypeEnum.ASYNC);
                tagOrderReq.setExtend(extend);
                // 打标
                String msg = StringUtils.EMPTY;
                BaseResponse baseResponse = null;
                try {
                    baseResponse = RetryUtils.retryCallWhenFeignTimeOut(() -> markTagFeignClient.tagOrder(tagOrderReq), configs.getHttpRetryTimes());
                } catch (Exception e) {
                    ExceptionUtil.dealFeignClientException(e, "tag error,batchNo:{}", batchNo);
                    String str = ExceptionUtil.getMessageFromException(e);
                    msg = tagType.getDesc() + "标签打标失败，失败原因为" + str;
                }
                // 记录流水
                TagRequestLogWithBLOBs tagRequestLog = new TagRequestLogWithBLOBs();
                tagRequestLog.setRequestSerial(requestSerial);
                tagRequestLog.setSceneValue(list.get(0));
                tagRequestLog.setSceneKey(TagScene.CASE.getCode());
                tagRequestLog.setTagType(tagType.name());
                tagRequestLog.setStatus(StringUtils.isBlank(msg) ? TagRequestStatus.PENDING.getCode() : TagRequestStatus.DONE.getCode());
                tagRequestLog.setCreatedBy(operator);
                tagRequestLog.setReq(JsonUtil.writeValueAsString(tagOrderReq));
                tagRequestLog.setResp(JsonUtil.writeValueAsString(baseResponse == null ? msg : baseResponse));
                int row = tagRequestLogDAO.insertSelective(tagRequestLog);
                log.info("tag asset case,orderNos:{},requestSerial:{},insert:{}", list, requestSerial, row);
                // 更新案件打标结果
                AssetCaseInfo updateAssetCaseInfo = new AssetCaseInfo();
                updateAssetCaseInfo.setTagStatus(StringUtils.isBlank(msg) ? TagStatus.PENDING.getCode() : TagStatus.FAIL.getCode());
                updateAssetCaseInfo.setTagDesc(StringConvertUtil.cutShort(msg, Constants.MSG_MAX_LENGTH));
                // 条件
                AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
                assetCaseInfoExample.createCriteria().andOrderNoIn(list);
                row = assetCaseInfoDAO.updateByExampleSelective(updateAssetCaseInfo, assetCaseInfoExample);
                log.info("tag asset case,orderNos:{},requestSerial:{},update:{}", list, requestSerial, row);
            } catch (Exception e) {
                log.error("tag asset case error,list:{}", list, e);
            }
        });
    }

    /**
     * 查询打标结果
     *
     * @param requestSerial 请求号
     * @return TagQueryResultResponse
     */
    public TagQueryResultResponse queryTagResult(String requestSerial) {
        TagQueryResultReq req = new TagQueryResultReq();
        req.setRequestSerial(requestSerial);
        req.setTagSourceEnum(TagSourceEnum.THEMIS);
        return markTagFeignClient.queryTagResult(req);
    }

    /**
     * 打标结果消息，处理业务逻辑
     *
     * @param requestSerial 请求流水号
     * @param resp          打标响应
     * @param tagDetails    打标结果
     */
    public void tagResultMsg(String requestSerial, String resp, List<TagQueryResultResponse.TagDetail> tagDetails) {
        // 更新当前请求流水，处理完毕
        // 条件
        TagRequestLogExample tagRequestLogExample = new TagRequestLogExample();
        tagRequestLogExample.createCriteria().andRequestSerialEqualTo(requestSerial)
                .andStatusEqualTo(TagRequestStatus.PENDING.getCode());
        // 更新内容
        TagRequestLogWithBLOBs updateTagRequestLogWithBlobs = new TagRequestLogWithBLOBs();
        updateTagRequestLogWithBlobs.setResp(resp);
        updateTagRequestLogWithBlobs.setStatus(TagRequestStatus.DONE.getCode());
        int row = tagRequestLogDAO.updateByExampleSelective(updateTagRequestLogWithBlobs, tagRequestLogExample);
        log.info("update request log done,requestSerial:{},update:{}", requestSerial, row);
        if (row == 0) {
            return;
        }
        // 获取成功后的请求流水
        TagRequestLog tagRequestLog = tagRequestLogDAO.selectByRequestSerial(requestSerial);
        if (tagRequestLog == null) {
            log.error("not themis tag request,requestSerial:{}", requestSerial);
            return;
        }
        // 处理业务
        TagTypeEnum tagType = INameConvertEnumUtils.convertToEnum(TagTypeEnum.class, tagRequestLog.getTagType());
        if (tagType == null) {
            log.error("tagType error,requestSerial:{}", tagRequestLog.getRequestSerial());
            return;
        }
        // 请求流水号
        String sceneKey = tagRequestLog.getSceneKey();
        TagScene tagScene = TagScene.getByCode(sceneKey);
        if (tagScene == null) {
            log.error("tag scene not support,requestSerial:{}", requestSerial);
            return;
        }
        // 打标类型
        switch (tagType) {
            case LITIGATION:
                // 诉讼中
                this.tagResultMsgLitigation(tagRequestLog, tagDetails, tagScene);
                break;
            case LITIGATION_REVERT:
                // 诉讼中撤销
                this.tagResultMsgLitigationRevert(tagRequestLog, tagDetails, tagScene);
                break;
            case PRE_SOLD:
                // 待出让
                this.tagResultMsgPreSold(tagRequestLog, tagDetails, tagScene);
                break;
            case PRE_SOLD_REVERT:
                // 待出让撤销
                this.tagResultMsgPreSoldRevert(tagRequestLog, tagDetails, tagScene);
                break;
            case SOLD:
                // 出让
                this.tagResultMsgSold(tagRequestLog, tagDetails, tagScene);
                break;
            default:
                log.info("tag type not support,requestSerial:{},tagType:{}", tagRequestLog.getRequestSerial(), tagType);
        }
    }

    /**
     * 待出让打标结果消息
     * @param tagRequestLog tagRequestLog
     * @param tagDetailList tagDetails
     * @param tagScene tagScene
     */
    private void tagResultMsgPreSold(TagRequestLog tagRequestLog, List<TagQueryResultResponse.TagDetail> tagDetailList, TagScene tagScene) {
        // 打标场景
        String batchNo;
        switch (tagScene) {
            case BATCH:
                // 批次
                batchNo = tagRequestLog.getSceneValue();
                assetCaseInfoManager.preSoldTagDone(batchNo, tagRequestLog, tagDetailList);
                break;
            case CASE:
                // 案件
                String orderNo = tagRequestLog.getSceneValue();
                batchNo = assetCaseInfoDAO.selectBatchNoByOrderNo(orderNo);
                assetCaseInfoManager.preSoldTagDone(batchNo, tagRequestLog, tagDetailList);
                break;
            default:
                log.error("tag scene not support,requestSerial:{},sceneKey:{}", tagRequestLog.getRequestSerial(), tagScene);
        }
    }

    /**
     * 待出让撤销打标结果消息
     *
     * @param tagRequestLog 请求流水
     * @param tagDetailList 打标结果
     * @param tagScene      打标场景
     */
    private void tagResultMsgPreSoldRevert(TagRequestLog tagRequestLog, List<TagQueryResultResponse.TagDetail> tagDetailList, TagScene tagScene) {
        // 打标场景
        String batchNo;
        switch (tagScene) {
            case BATCH:
                // 批次  本次没有批次
                break;
            case CASE:
                // 案件
                String orderNo = tagRequestLog.getSceneValue();
                batchNo = assetCaseInfoDAO.selectBatchNoByOrderNo(orderNo);
                assetCaseInfoManager.soldTagPreSoldRevert(batchNo, tagRequestLog, tagDetailList);
                break;
            default:
                log.error("tag scene not support,requestSerial:{},sceneKey:{}", tagRequestLog.getRequestSerial(), tagScene);
        }
    }

    /**
     * 诉讼中打标结果消息
     *
     * @param tagRequestLog 请求流水
     * @param tagDetailList 打标结果
     * @param tagScene      打标场景
     */
    private void tagResultMsgLitigation(TagRequestLog tagRequestLog, List<TagQueryResultResponse.TagDetail> tagDetailList, TagScene tagScene) {
        // 打标场景
        switch (tagScene) {
            case BATCH:
                // 批次
                this.batchEntrustWhenTagDone(tagRequestLog, tagDetailList);
                break;
            case CASE:
                // 案件
                this.caseEntrustWhenTagDone(tagRequestLog, tagDetailList);
                break;
            default:
                log.error("tag scene not support,requestSerial:{},sceneKey:{}", tagRequestLog.getRequestSerial(), tagScene);
        }
    }

    /**
     * 诉讼中撤销打标结果消息
     *
     * @param tagRequestLog 请求流水
     * @param tagDetailList 打标结果
     * @param tagScene      打标场景
     */
    private void tagResultMsgLitigationRevert(TagRequestLog tagRequestLog, List<TagQueryResultResponse.TagDetail> tagDetailList, TagScene tagScene) {
        // 打标场景
        switch (tagScene) {
            case BATCH:
                // 批次
            case CASE:
                // 案件
                lawCaseInfoManager.recycleWhenTagDone(tagRequestLog, tagDetailList);
                break;
            default:
                log.error("tag scene not support,requestSerial:{},sceneKey:{}", tagRequestLog.getRequestSerial(), tagScene);
        }
    }

    /**
     * 出让打标结果消息
     *
     * @param tagRequestLog 请求流水
     * @param tagDetailList 打标结果
     * @param tagScene      打标场景
     */
    private void tagResultMsgSold(TagRequestLog tagRequestLog, List<TagQueryResultResponse.TagDetail> tagDetailList, TagScene tagScene) {
        // 打标场景
        String batchNo;
        switch (tagScene) {
            case BATCH:
                // 批次
                batchNo = tagRequestLog.getSceneValue();
                assetCaseInfoManager.soldTagDone(batchNo, tagRequestLog, tagDetailList);
                break;
            case CASE:
                // 案件
                String orderNo = tagRequestLog.getSceneValue();
                batchNo = assetCaseInfoDAO.selectBatchNoByOrderNo(orderNo);
                assetCaseInfoManager.soldTagDone(batchNo, tagRequestLog, tagDetailList);
                break;
            default:
                log.error("tag scene not support,requestSerial:{},sceneKey:{}", tagRequestLog.getRequestSerial(), tagScene);
        }
    }

    /**
     * 批次委案
     *
     * @param tagRequestLog 请求流水
     * @param tagDetailList 打标结果
     */
    private void batchEntrustWhenTagDone(TagRequestLog tagRequestLog, List<TagQueryResultResponse.TagDetail> tagDetailList) {
        // 请求流水号
        String requestSerial = tagRequestLog.getRequestSerial();
        // 批次号
        String batchNo = tagRequestLog.getSceneValue();
        // 读取批次
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
        if (lawBatchInfo == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        // 业务模式
        LawMode lawMode = LawMode.getByCode(lawBatchInfo.getLawsuitMode());
        if (lawMode == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_LAW_MODE_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_LAW_MODE_NOT_EXIST_ERROR.getMsg());
        }
        String applyNo = lawBatchInfo.getApplyNo();
        // 获取审批信息
        ApprovalDetailResp approvalDetailResp = approvalService.getApproval(applyNo);
        if (approvalDetailResp == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "批次审批记录不存在！");
        }
        // 处理批次下案件委案
        lawCaseInfoManager.batchEntrustWhenCaseTagCallBack(lawBatchInfo, tagDetailList, approvalDetailResp, lawMode);

        // 是否批次下，所有的案件打标请求均处理完毕
        int tagRequestPendingCount = tagRequestLogDAO.countBySceneKeyAndSceneValueAndStatus(TagScene.BATCH.getCode(), batchNo, TagRequestStatus.PENDING.getCode());
        if (tagRequestPendingCount > 0) {
            log.info("batch tag not finish,batchNo:{},requestSerial:{}", batchNo, requestSerial);
            return;
        }
        String key = RedisLockKey.LAW_BATCH_ENTRUST_TAG_CALLBACK.getCode() + batchNo;
        // 当前批次下，案件打标流程结束
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("tryLock fail,batchNo:{}", batchNo);
            return;
        }
        try {
            // sftp文件生成
            String applyRealName = approvalDetailResp.getApplyRealName();
            //lawSftpPushService.trySftpPushAsync(lawBatchInfo, applyRealName);
            // 协议
            if (LawMode.DEBT_FOR_DEBT.equals(lawMode)||LawMode.DEBT_FOR_ARB.equals(lawMode)) {
                // 债转诉讼:写入协议
                lawContractService.initDebtContract(lawBatchInfo);
            }
            log.info("batch entrust finish,batchNo:{},requestSerial:{}", batchNo, requestSerial);
        } catch (Exception e) {
            log.error("entrust batch error,batchNo:{}", batchNo, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 案件委案
     *
     * @param tagRequestLog 请求流水
     * @param tagDetailList 打标结果
     */
    private void caseEntrustWhenTagDone(TagRequestLog tagRequestLog, List<TagQueryResultResponse.TagDetail> tagDetailList) {
        // 订单号
        String orderNo = tagRequestLog.getSceneValue();
        // 读取案件
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if (lawCaseInfo == null) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        // 读取批次
        String batchNo = lawCaseInfo.getBatchNo();
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
        if (lawBatchInfo == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        // 业务模式
        LawMode lawMode = LawMode.getByCode(lawBatchInfo.getLawsuitMode());
        if (lawMode == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_LAW_MODE_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_LAW_MODE_NOT_EXIST_ERROR.getMsg());
        }
        String applyNo = lawBatchInfo.getApplyNo();
        // 获取审批信息
        ApprovalDetailResp approvalDetailResp = approvalService.getApproval(applyNo);
        if (approvalDetailResp == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "批次审批记录不存在！");
        }
        // 处理批次下案件委案
        lawCaseInfoManager.batchEntrustWhenCaseTagCallBack(lawBatchInfo, tagDetailList, approvalDetailResp, lawMode);
    }

    /**
     * 根据批次，获取法诉打标扩展参数
     *
     * @param batchNo 批次号
     * @param tagType 打标类型
     * @return JSONObject
     */
    private JSONObject getLawTagExtendByBatch(String batchNo, TagTypeEnum tagType) {
        // 诉讼中
        if (TagTypeEnum.LITIGATION.equals(tagType)) {
            // 扩展
            JSONObject extend = new JSONObject();
            if (StringUtils.isBlank(batchNo)) {
                throw new CjjClientException(ResponseCode.CASE_BATCH_NOT_EXISTS.getCode(), ResponseCode.CASE_BATCH_NOT_EXISTS.getMsg());
            }
            // 打标
            LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
            if (lawBatchInfo == null) {
                throw new CjjClientException(ResponseCode.CASE_BATCH_NOT_EXISTS.getCode(), ResponseCode.CASE_BATCH_NOT_EXISTS.getMsg());
            }
            // 公司Code
            String companyCode = lawBatchInfo.getCompanyCode();
            // 获取公司全称
            String companyFullName = companyService.getCompanyFullName(companyCode);
            if (StringUtils.isBlank(companyFullName)) {
                throw new CjjClientException(ResponseCode.COMPANY_FULL_NAME_NOT_EXIST.getCode(), ResponseCode.COMPANY_FULL_NAME_NOT_EXIST.getMsg());
            }
            extend.put("litigationCompany", companyFullName);
            return extend;
        }
        return null;
    }

    /**
     * 根据法诉案件，获取法诉打标扩展参数
     *
     * @param orderNo     订单号
     * @param companyCode 公司Code
     * @param tagType     打标类型
     * @return JSONObject
     */
    private JSONObject getLawTagExtendByCase(String orderNo, String companyCode, TagTypeEnum tagType) {
        // 扩展
        JSONObject extend = null;
        // 诉讼中标需要传公司全称
        if (TagTypeEnum.LITIGATION.equals(tagType)) {
            // 获取公司全称
            if (StringUtils.isBlank(companyCode)) {
                // 当案件上公司Code不存在时，属于批次、案件被回收了，需要从流水里获取
                // 查询最新一条回收的流水，用于回填批次、公司信息
                LawCaseTurnRecord lawCaseTurnSimpleRecord = lawCaseTurnRecordDAO.selectByOrderNoAndCaseTurnAction(orderNo,
                        Arrays.asList(LawCaseTurnAction.AUTO_RECYCLE.getCode(), LawCaseTurnAction.MANUAL_RECYCLE.getCode()));
                // 使用回收的流水，回填批次、公司信息
                if (lawCaseTurnSimpleRecord == null) {
                    throw new CjjClientException(ResponseCode.COMPANY_FULL_NAME_NOT_EXIST.getCode(), ResponseCode.COMPANY_FULL_NAME_NOT_EXIST.getMsg());
                }
                companyCode = lawCaseTurnSimpleRecord.getCompanyCode();
                if (StringUtils.isBlank(companyCode)) {
                    throw new CjjClientException(ResponseCode.COMPANY_FULL_NAME_NOT_EXIST.getCode(), ResponseCode.COMPANY_FULL_NAME_NOT_EXIST.getMsg());
                }
            }
            // 扩展
            extend = new JSONObject();
            String companyFullName = companyService.getCompanyFullName(companyCode);
            if (StringUtils.isBlank(companyFullName)) {
                throw new CjjClientException(ResponseCode.COMPANY_FULL_NAME_NOT_EXIST.getCode(), ResponseCode.COMPANY_FULL_NAME_NOT_EXIST.getMsg());
            }
            extend.put("litigationCompany", companyFullName);
        }
        return extend;
    }

}
