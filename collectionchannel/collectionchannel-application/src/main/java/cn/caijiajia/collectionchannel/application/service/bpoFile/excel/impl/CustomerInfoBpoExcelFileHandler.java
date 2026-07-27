package cn.caijiajia.collectionchannel.application.service.bpoFile.excel.impl;

import cn.caijiajia.collectionchannel.application.service.bpoFile.excel.AbstractBpoExcelFileHandler;
import cn.caijiajia.collectionchannel.domain.bpo.BpoCustomerInfo;
import cn.caijiajia.collectionchannel.domain.bpo.BpoExcelData;
import cn.caijiajia.collectionchannel.domain.bpo.BpoExcelErrorMsg;
import cn.caijiajia.collectionchannel.domain.bpo.BpoExcelExtraData;
import cn.caijiajia.collectionchannel.dto.constant.file.BpoFileType;
import cn.caijiajia.collectionchannel.infrastructure.configuration.Configs;
import cn.caijiajia.collectionchannel.infrastructure.constant.BaseConstants;
import cn.caijiajia.collectionchannel.infrastructure.converter.BpoCustomerInfoMtConverter;
import cn.caijiajia.collectionchannel.infrastructure.dao.BpoCustomerInfoMtDAO;
import cn.caijiajia.collectionchannel.infrastructure.po.BpoCustomerInfoMt;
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
 * 客户信息-BpoExcel文件抽象处理器
 *
 * @author shijianpeng
 */
@Component
public class CustomerInfoBpoExcelFileHandler extends AbstractBpoExcelFileHandler<BpoCustomerInfo> {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private BpoCustomerInfoMtDAO bpoCustomerInfoMtDAO;
    @Resource
    private BpoCustomerInfoMtConverter bpoCustomerInfoMtConverter;
    @Resource
    private Configs configs;

    @Override
    protected void preHandleData(BpoCustomerInfo bpoModel) {
        Optional.ofNullable(bpoModel.getChannelUid()).ifPresent(field -> bpoModel.setChannelUid(field.replaceAll(BaseConstants.APOSTROPHE, "")));
        Optional.ofNullable(bpoModel.getIdNumber()).ifPresent(field -> bpoModel.setIdNumber(field.replaceAll(BaseConstants.APOSTROPHE, "")));
        Optional.ofNullable(bpoModel.getRegisterMobile()).ifPresent(field -> bpoModel.setRegisterMobile(field.replaceAll(BaseConstants.APOSTROPHE, "")));
        Optional.ofNullable(bpoModel.getDefaultDeductCardNo()).ifPresent(field -> bpoModel.setDefaultDeductCardNo(field.replaceAll(BaseConstants.APOSTROPHE, "")));
        Optional.ofNullable(bpoModel.getContactNumberFirst()).ifPresent(field -> bpoModel.setContactNumberFirst(field.replaceAll(BaseConstants.APOSTROPHE, "")));
        Optional.ofNullable(bpoModel.getContactNumberSecond()).ifPresent(field -> bpoModel.setContactNumberSecond(field.replaceAll(BaseConstants.APOSTROPHE, "")));
        String extendInfo = bpoModel.getExtendInfo();
        if (StringUtils.isNotBlank(extendInfo)) {
            JSONObject jsonObject = JSONObject.parseObject(extendInfo);
            String custServiceCommunicationTimeStr = jsonObject.getString(ExtendInfoField.custServiceCommunicationTime.name());
            if (StringUtils.isNotBlank(custServiceCommunicationTimeStr)) {
                jsonObject.put(ExtendInfoField.custServiceCommunicationTime.name(), custServiceCommunicationTimeStr.replaceAll(BaseConstants.APOSTROPHE, ""));
            }
            bpoModel.setExtendInfo(jsonObject.toJSONString());
        }
    }

    @Override
    protected void checkData(BpoExcelData<BpoCustomerInfo> bpoExcelData) {
        Optional.ofNullable(bpoExcelData.getList())
                .ifPresent(list -> {
                    List<BpoExcelErrorMsg> bpoExcelErrorMsgList = list.stream()
                            .map(this::checkBpoCustomerInfo)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());
                    bpoExcelData.setBpoExcelErrorMsgList(bpoExcelErrorMsgList);
                });
    }

    @Override
    public void saveData(BpoExcelData<BpoCustomerInfo> bpoExcelData, BpoExcelExtraData bpoExcelExtraData) {
        List<BpoCustomerInfo> list = bpoExcelData.getList();
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        String tenantCode = bpoExcelExtraData.getTenantCode();
        String batchNo = bpoExcelExtraData.getBatchNo();
        // for mysql index
        list.sort(Comparator.comparing(BpoCustomerInfo::getChannelCustomerNumber));
        List<List<BpoCustomerInfo>> bpoCustomerInfoPageList = Lists.partition(list, configs.getSqlBatchSaveMaxSize());
        Date now = new Date();
        bpoCustomerInfoPageList.forEach(bpoCustomerInfoList -> {
            int initMapSize = bpoCustomerInfoList.size() / 2;
            Map<String, BpoCustomerInfoMt> bpoCustomerInfoMtInsertMap = new HashMap<>(initMapSize);
            Map<String, BpoCustomerInfoMt> bpoCustomerInfoMtUpdateMap = new HashMap<>(initMapSize);
            Set<String> channelCustomerNumberSet = bpoCustomerInfoList.stream()
                    .map(BpoCustomerInfo::getChannelCustomerNumber)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toSet());
            Set<String> existsChannelCustomerNumberSet = bpoCustomerInfoMtDAO.selectByChannelCustomerNumberSet(tenantCode, batchNo, channelCustomerNumberSet);
            bpoCustomerInfoList.forEach(bpoCustomerInfo -> {
                BpoCustomerInfoMt bpoCustomerInfoMt = bpoCustomerInfoMtConverter.of(bpoCustomerInfo);
                bpoCustomerInfoMt.setTenantCode(tenantCode);
                bpoCustomerInfoMt.setBatchNo(batchNo);
                String channelCustomerNumber = bpoCustomerInfo.getChannelCustomerNumber();
                if (existsChannelCustomerNumberSet.contains(channelCustomerNumber)) {
                    bpoCustomerInfoMt.setUpdatedAt(now);
                    bpoCustomerInfoMtUpdateMap.put(channelCustomerNumber, bpoCustomerInfoMt);
                } else {
                    bpoCustomerInfoMtInsertMap.put(channelCustomerNumber, bpoCustomerInfoMt);
                }
            });
            Collection<BpoCustomerInfoMt> bpoCustomerInfoMtInserts = bpoCustomerInfoMtInsertMap.values();
            if (CollectionUtils.isNotEmpty(bpoCustomerInfoMtInserts)) {
                bpoCustomerInfoMtDAO.batchInsert(bpoCustomerInfoMtInserts);
            }
            Collection<BpoCustomerInfoMt> bpoCustomerInfoMtUpdates = bpoCustomerInfoMtUpdateMap.values();
            if (CollectionUtils.isNotEmpty(bpoCustomerInfoMtUpdates)) {
                bpoCustomerInfoMtDAO.batchUpdateByChannelCustomerNumber(bpoCustomerInfoMtUpdates);
            }
        });
    }

    @Override
    protected BpoFileType getBpoFileType() {
        return BpoFileType.CUSTOMER_INFO;
    }

    @Override
    protected Class<BpoCustomerInfo> getModelClazz() {
        return BpoCustomerInfo.class;
    }

    /**
     * 校验
     *
     * @param bpoCustomerInfo bpoCustomerInfo
     * @return BpoExcelErrorMsg
     */
    private BpoExcelErrorMsg checkBpoCustomerInfo(BpoCustomerInfo bpoCustomerInfo) {
        StringBuilder stringBuilder = new StringBuilder();
        String channelCustomerNumber = bpoCustomerInfo.getChannelCustomerNumber();
        if (StringUtils.isBlank(channelCustomerNumber)) {
            stringBuilder.append("【案件号】必填字段未填写；");
        }
        String channelUid = bpoCustomerInfo.getChannelUid();
        if (StringUtils.isBlank(channelUid)) {
            stringBuilder.append("【用户ID】必填字段未填写；");
        }
        String customerName = bpoCustomerInfo.getCustomerName();
        if (StringUtils.isBlank(customerName)) {
            stringBuilder.append("【客户名称】必填字段未填写；");
        }
        String registerMobile = bpoCustomerInfo.getRegisterMobile();
        if (StringUtils.isBlank(registerMobile)) {
            stringBuilder.append("【手机号码】必填字段未填写；");
        } else {
            if (!FormatCheckUtils.checkMobile(registerMobile)) {
                stringBuilder.append("【手机号码】格式不正确；");
            }
        }
        String historyRegisterMobile = bpoCustomerInfo.getHistoryRegisterMobile();
        if (StringUtils.isNotBlank(historyRegisterMobile) && !FormatCheckUtils.checkMobile(historyRegisterMobile)) {
            stringBuilder.append("【本人历史号码】格式不正确；");
        }
        String contactNumberFirst = bpoCustomerInfo.getContactNumberFirst();
        if (StringUtils.isNotBlank(contactNumberFirst) && !FormatCheckUtils.checkMobile(contactNumberFirst)) {
            stringBuilder.append("【联系人1电话】格式不正确；");
        }
        String contactNumberSecond = bpoCustomerInfo.getContactNumberSecond();
        if (StringUtils.isNotBlank(contactNumberSecond) && !FormatCheckUtils.checkMobile(contactNumberSecond)) {
            stringBuilder.append("【联系人2电话】格式不正确；");
        }
        String contactNumberThird = bpoCustomerInfo.getContactNumberThird();
        if (StringUtils.isNotBlank(contactNumberThird) && !FormatCheckUtils.checkMobile(contactNumberThird)) {
            stringBuilder.append("【联系人3电话】格式不正确；");
        }
        String contactNumberForth = bpoCustomerInfo.getContactNumberForth();
        if (StringUtils.isNotBlank(contactNumberForth) && !FormatCheckUtils.checkMobile(contactNumberForth)) {
            stringBuilder.append("【联系人4电话】格式不正确；");
        }
        String extendInfo = bpoCustomerInfo.getExtendInfo();
        if (StringUtils.isNotBlank(extendInfo)) {
            JSONObject jsonObject = JSONObject.parseObject(extendInfo);
            String personalConnectionRate = jsonObject.getString(ExtendInfoField.personalConnectionRate.name());
            if (StringUtils.isNotBlank(personalConnectionRate) && !FormatCheckUtils.checkPercentage(personalConnectionRate)) {
                stringBuilder.append("【本人接通率】格式不正确；");
            }
            String contactsOneConnectionRate = jsonObject.getString(ExtendInfoField.contactsOneConnectionRate.name());
            if (StringUtils.isNotBlank(contactsOneConnectionRate) && !FormatCheckUtils.checkPercentage(contactsOneConnectionRate)) {
                stringBuilder.append("【联系人1接通率】格式不正确；");
            }
            String contactsTwoConnectionRate = jsonObject.getString(ExtendInfoField.contactsTwoConnectionRate.name());
            if (StringUtils.isNotBlank(contactsTwoConnectionRate) && !FormatCheckUtils.checkPercentage(contactsTwoConnectionRate)) {
                stringBuilder.append("【联系人2接通率】格式不正确；");
            }
            String managementExpenseReductionAmt = jsonObject.getString(ExtendInfoField.managementExpenseReductionAmt.name());
            if (StringUtils.isNotBlank(managementExpenseReductionAmt) && !FormatCheckUtils.checkAmount(managementExpenseReductionAmt)) {
                stringBuilder.append("【管理费减免金额】格式不正确；");
            }
            String custServiceCommunicationTimeStr = jsonObject.getString(ExtendInfoField.custServiceCommunicationTime.name());
            if (StringUtils.isNotBlank(custServiceCommunicationTimeStr)) {
                Date customerServiceTime = null;
                try {
                    customerServiceTime = DateUtils.parseDateTime(custServiceCommunicationTimeStr, DateUtils.YMDHMS2);
                } catch (Exception e) {
                    logger.error("error,custServiceCommunicationTimeStr:{}", custServiceCommunicationTimeStr, e);
                }
                if (customerServiceTime == null) {
                    stringBuilder.append("【客服沟通时间】格式不正确；");
                }
            }
        }
        if (stringBuilder.length() == 0) {
            return null;
        }
        BpoExcelErrorMsg bpoExcelErrorMsg = new BpoExcelErrorMsg();
        bpoExcelErrorMsg.setIndex(bpoCustomerInfo.getIndex());
        bpoExcelErrorMsg.setErrorMsg(stringBuilder.toString());
        return bpoExcelErrorMsg;
    }

    private enum ExtendInfoField {
        /**
         * 扩展字段
         */
        personalConnectionRate("本人接通率"),
        contactsOneConnectionRate("联系人1接通率"),
        contactsTwoConnectionRate("联系人2接通率"),
        managementExpenseReductionAmt("管理费减免金额"),
        custServiceCommunicationTime("客服沟通时间");

        private final String fieldName;

        ExtendInfoField(String fieldName) {
            this.fieldName = fieldName;
        }

        public String getFieldName() {
            return fieldName;
        }
    }

}
