package cn.caijiajia.collectionchannel.application.service.bpoFile.excel.impl;

import cn.caijiajia.collectionchannel.application.service.bpoFile.excel.AbstractBpoExcelFileHandler;
import cn.caijiajia.collectionchannel.domain.bpo.BpoExcelData;
import cn.caijiajia.collectionchannel.domain.bpo.BpoExcelErrorMsg;
import cn.caijiajia.collectionchannel.domain.bpo.BpoExcelExtraData;
import cn.caijiajia.collectionchannel.domain.bpo.BpoOrderInfo;
import cn.caijiajia.collectionchannel.dto.constant.file.BpoFileType;
import cn.caijiajia.collectionchannel.infrastructure.configuration.Configs;
import cn.caijiajia.collectionchannel.infrastructure.constant.BaseConstants;
import cn.caijiajia.collectionchannel.infrastructure.converter.BpoOrderInfoMtConverter;
import cn.caijiajia.collectionchannel.infrastructure.dao.BpoOrderInfoMtDAO;
import cn.caijiajia.collectionchannel.infrastructure.po.BpoOrderInfoMt;
import cn.caijiajia.collectionchannel.infrastructure.util.DateUtils;
import cn.caijiajia.collectionchannel.infrastructure.util.FormatCheckUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单信息-BpoExcel文件抽象处理器
 *
 * @author shijianpeng
 */
@Component
public class OrderInfoBpoExcelFileHandler extends AbstractBpoExcelFileHandler<BpoOrderInfo> {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private BpoOrderInfoMtDAO bpoOrderInfoMtDAO;
    @Resource
    private BpoOrderInfoMtConverter bpoOrderInfoMtConverter;
    @Resource
    private Configs configs;

    @Override
    protected void preHandleData(BpoOrderInfo bpoModel) {
        Optional.ofNullable(bpoModel.getCreateTime()).ifPresent(field -> bpoModel.setCreateTime(field.replaceAll(BaseConstants.APOSTROPHE, "")));
        Optional.ofNullable(bpoModel.getOutDate()).ifPresent(field -> bpoModel.setOutDate(field.replaceAll(BaseConstants.APOSTROPHE, "")));
        String extendInfo = bpoModel.getExtendInfo();
        if (StringUtils.isNotBlank(extendInfo)) {
            JSONObject jsonObject = JSONObject.parseObject(extendInfo);
            String entrustmentDate = jsonObject.getString(ExtendInfoField.entrustmentDate.name());
            if (StringUtils.isNotBlank(entrustmentDate)) {
                jsonObject.put(ExtendInfoField.entrustmentDate.name(), entrustmentDate.replaceAll(BaseConstants.APOSTROPHE, ""));
            }
            bpoModel.setExtendInfo(jsonObject.toJSONString());
        }
    }

    @Override
    protected void checkData(BpoExcelData<BpoOrderInfo> bpoExcelData) {
        Optional.ofNullable(bpoExcelData.getList())
                .ifPresent(list -> {
                    List<BpoExcelErrorMsg> bpoExcelErrorMsgList = list.stream()
                            .map(this::checkBpoOrderInfo)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());
                    bpoExcelData.setBpoExcelErrorMsgList(bpoExcelErrorMsgList);
                });
    }

    @Override
    public void saveData(BpoExcelData<BpoOrderInfo> bpoExcelData, BpoExcelExtraData bpoExcelExtraData) {
        List<BpoOrderInfo> list = bpoExcelData.getList();
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        String tenantCode = bpoExcelExtraData.getTenantCode();
        String batchNo = bpoExcelExtraData.getBatchNo();
        Date outDate = bpoExcelExtraData.getOutDate();
        // for mysql index
        list.sort(Comparator.comparing(BpoOrderInfo::getOrderNo));
        List<List<BpoOrderInfo>> bpoOrderInfoPageList = Lists.partition(list, configs.getSqlBatchSaveMaxSize());
        Date now = new Date();
        bpoOrderInfoPageList.forEach(bpoOrderInfoList -> {
            int initMapSize = bpoOrderInfoList.size() / 2;
            Map<String, BpoOrderInfoMt> bpoOrderInfoMtInsertMap = new HashMap<>(initMapSize);
            Map<String, BpoOrderInfoMt> bpoOrderInfoMtUpdateMap = new HashMap<>(initMapSize);
            Set<String> orderNoSet = bpoOrderInfoList.stream()
                    .map(BpoOrderInfo::getOrderNo)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toSet());
            Set<String> existsOrderNoSet = bpoOrderInfoMtDAO.selectByOrderNoSet(tenantCode, batchNo, orderNoSet);
            bpoOrderInfoList.forEach(bpoOrderInfo -> {
                BpoOrderInfoMt bpoOrderInfoMt = bpoOrderInfoMtConverter.of(bpoOrderInfo);
                bpoOrderInfoMt.setTenantCode(tenantCode);
                bpoOrderInfoMt.setBatchNo(batchNo);
                // 委案到期日
                if (bpoOrderInfoMt.getOutDate() == null) {
                    bpoOrderInfoMt.setOutDate(outDate);
                }
                // 入逾期数
                if (bpoOrderInfoMt.getMinOverdueStage() != null) {
                    bpoOrderInfoMt.setMinOverdueStage(bpoOrderInfoMt.getMinOverdueStage() + 1);
                }
                String orderNo = bpoOrderInfo.getOrderNo();
                if (existsOrderNoSet.contains(orderNo)) {
                    bpoOrderInfoMt.setUpdatedAt(now);
                    bpoOrderInfoMtUpdateMap.put(orderNo, bpoOrderInfoMt);
                } else {
                    bpoOrderInfoMtInsertMap.put(orderNo, bpoOrderInfoMt);
                }
            });
            Collection<BpoOrderInfoMt> bpoOrderInfoMtInserts = bpoOrderInfoMtInsertMap.values();
            if (CollectionUtils.isNotEmpty(bpoOrderInfoMtInserts)) {
                bpoOrderInfoMtDAO.batchInsert(bpoOrderInfoMtInserts);
            }
            Collection<BpoOrderInfoMt> bpoOrderInfoMtUpdates = bpoOrderInfoMtUpdateMap.values();
            if (CollectionUtils.isNotEmpty(bpoOrderInfoMtUpdates)) {
                bpoOrderInfoMtDAO.batchUpdateByOrderNo(bpoOrderInfoMtUpdates);
            }
        });
    }

    @Override
    protected BpoFileType getBpoFileType() {
        return BpoFileType.ORDER_INFO;
    }

    @Override
    protected Class<BpoOrderInfo> getModelClazz() {
        return BpoOrderInfo.class;
    }

    /**
     * 校验
     *
     * @param bpoOrderInfo bpoOrderInfo
     * @return BpoExcelErrorMsg
     */
    private BpoExcelErrorMsg checkBpoOrderInfo(BpoOrderInfo bpoOrderInfo) {
        StringBuilder stringBuilder = new StringBuilder();
        String orderNo = bpoOrderInfo.getOrderNo();
        if (StringUtils.isBlank(orderNo)) {
            stringBuilder.append("【借据号】必填字段未填写；");
        }
        String totalStage = bpoOrderInfo.getTotalStage();
        if (StringUtils.isNotBlank(totalStage)) {
            if (!FormatCheckUtils.checkInteger(totalStage)) {
                stringBuilder.append("【借款期数】格式不正确；");
            }
        }
        String minOverdueStage = bpoOrderInfo.getMinOverdueStage();
        if (StringUtils.isNotBlank(minOverdueStage) && !FormatCheckUtils.checkInteger(minOverdueStage)) {
            stringBuilder.append("【还清期数】格式不正确；");
        }
        String overdueDays = bpoOrderInfo.getOverdueDays();
        if (StringUtils.isBlank(overdueDays)) {
            stringBuilder.append("【逾期天数】必填字段未填写；");
        } else {
            if (!FormatCheckUtils.checkInteger(overdueDays)) {
                stringBuilder.append("【逾期天数】格式不正确；");
            }
        }
        String overdueStatus = bpoOrderInfo.getOverdueStatus();
        if (StringUtils.isNotBlank(overdueStatus)) {
            if (!FormatCheckUtils.checkInteger(overdueStatus)) {
                stringBuilder.append("【逾期期数】格式不正确；");
            }
        }
        String createTimeStr = bpoOrderInfo.getCreateTime();
        if (StringUtils.isNotBlank(createTimeStr)) {
            Date createTime = null;
            try {
                createTime = DateUtils.parseDateTime(createTimeStr, DateUtils.YMDHMS2);
            } catch (Exception e) {
                logger.error("error,createTimeStr:{}", createTimeStr, e);
            }
            if (createTime == null) {
                stringBuilder.append("【借款时间】格式不正确；");
            }
        }
        String totalOrderAmount = bpoOrderInfo.getTotalOrderAmount();
        if (StringUtils.isBlank(totalOrderAmount)) {
            stringBuilder.append("【借款金额】必填字段未填写；");
        } else {
            if (!FormatCheckUtils.checkAmount(totalOrderAmount)) {
                stringBuilder.append("【借款金额】格式不正确；");
            }
        }
        String unpaidAmount = bpoOrderInfo.getUnpaidAmount();
        if (StringUtils.isBlank(unpaidAmount)) {
            stringBuilder.append("【欠款总金额】必填字段未填写；");
        } else {
            if (!FormatCheckUtils.checkAmount(unpaidAmount)) {
                stringBuilder.append("【欠款总金额】格式不正确；");
            }
        }
        String unpaidPrincipal = bpoOrderInfo.getUnpaidPrincipal();
        if (StringUtils.isNotBlank(unpaidPrincipal)) {
            if (!FormatCheckUtils.checkAmount(unpaidPrincipal)) {
                stringBuilder.append("【欠款总本金】格式不正确；");
            }
        }
        String outDateStr = bpoOrderInfo.getOutDate();
        if (StringUtils.isBlank(outDateStr)) {
            stringBuilder.append("【委托到期日期】必填字段未填写；");
        } else {
            Date outDate = null;
            try {
                outDate = DateUtils.parseDateTime(outDateStr, DateUtils.YMDHMS2);
            } catch (Exception e) {
                logger.error("error,outDateStr:{}", outDateStr, e);
            }
            if (outDate == null) {
                stringBuilder.append("【委托到期日期】格式不正确；");
            }
            if (outDate != null && outDate.before(DateUtils.getTimeAtStartOfDay(new Date()))) {
                stringBuilder.append("【委托到期日期】小于当天；");
            }
        }
        String extendInfo = bpoOrderInfo.getExtendInfo();
        if (StringUtils.isNotBlank(extendInfo)) {
            JSONObject jsonObject = JSONObject.parseObject(extendInfo);
            String amtPaid = jsonObject.getString(ExtendInfoField.amtPaid.name());
            if (StringUtils.isNotBlank(amtPaid) && !FormatCheckUtils.checkAmount(amtPaid)) {
                stringBuilder.append("【已还金额】格式不正确；");
            }
            String outstandingPeriods = jsonObject.getString(ExtendInfoField.outstandingPeriods.name());
            if (StringUtils.isNotBlank(outstandingPeriods) && !FormatCheckUtils.checkNonNegativeInteger(outstandingPeriods)) {
                stringBuilder.append("【待还期数】格式不正确；");
            }
            String entrustmentDateStr = jsonObject.getString(ExtendInfoField.entrustmentDate.name());
            if (StringUtils.isNotBlank(entrustmentDateStr)) {
                Date entrustmentDate = null;
                try {
                    entrustmentDate = DateUtils.parseDateTime(entrustmentDateStr, DateUtils.YMDHMS2);
                } catch (Exception e) {
                    logger.error("error,entrustmentDateStr:{}", entrustmentDateStr, e);
                }
                if (entrustmentDate == null) {
                    stringBuilder.append("【委托开始日期】格式不正确；");
                }
            }
            String overdueAmount = jsonObject.getString(ExtendInfoField.overdueAmount.name());
            if (StringUtils.isBlank(overdueAmount)) {
                stringBuilder.append("【逾期总金额】必填字段未填写；");
            } else {
                if (!FormatCheckUtils.checkAmount(overdueAmount)) {
                    stringBuilder.append("【逾期总金额】格式不正确；");
                }
            }
        }
        if (stringBuilder.length() == 0) {
            return null;
        }
        BpoExcelErrorMsg bpoExcelErrorMsg = new BpoExcelErrorMsg();
        bpoExcelErrorMsg.setIndex(bpoOrderInfo.getIndex());
        bpoExcelErrorMsg.setErrorMsg(stringBuilder.toString());
        return bpoExcelErrorMsg;
    }

    private enum ExtendInfoField {
        /**
         * 扩展字段
         */
        amtPaid("已还金额"),
        outstandingPeriods("待还期数"),
        entrustmentDate("委案日期"),
        overdueAmount("逾期总金额"),
        ;

        private final String fieldName;

        ExtendInfoField(String fieldName) {
            this.fieldName = fieldName;
        }

        public String getFieldName() {
            return fieldName;
        }
    }

}
