package cn.caijiajia.aresjob.service.dayClear;

import cn.caijiajia.aresjob.ares.domain.PlcPersonalContact;
import cn.caijiajia.aresjob.ares.domain.PlcStopCollection;
import cn.caijiajia.aresjob.ares.domain.PlcStopCollectionExample;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcPersonalContactMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcStopCollectionMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.ResourceClearConstant;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.model.StopCollectionBO;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import cn.caijiajia.aresjob.util.SplitIndexUtil;
import cn.caijiajia.aresplus.dto.enums.StopActionEnum;
import cn.caijiajia.aresplus.dto.enums.StopTypeEnum;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class StopOverDueResourceClearDate {

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private CasePauseActiveService casePauseActiveService;
    @Autowired
    private PlcPersonalContactMapper plcPersonalContactMapper;
    @Autowired
    private PlcStopCollectionMapper plcStopCollectionMapper;

    @Autowired
    private Configs configs;


    /**
     * 日切-案件停催解除
     */
    public void initCaseInfoByStopDate() {
        List<String> caseNumberList = plcCaseInfoMapper.findExpireDateIsOver();
        log.info("开始执行案件停催处理,开始时间:{},处理的数量:{}", LocalDateUtils.getDateStr(),caseNumberList.size());
        if (IterableUtils.isEmpty(caseNumberList)) {
            log.info("当前没有停催到期案件");
            return;
        }
        updateCaseHandleByCaseInfoRecord(caseNumberList);
        log.info("结束执行案件停催处理,结束时间:{}", LocalDateUtils.getDateStr());
    }

    void updateCaseHandleByCaseInfoRecord(List<String> caseNumberList){
        int dayClearBatchMaxCount = configs.getDayClearBatchMaxCount();
        List<List<String>> lists = SplitIndexUtil.groupListByQuantity(caseNumberList, dayClearBatchMaxCount);
        if (CollectionUtils.isEmpty(lists)) {
            log.error("根据案件停催到日期拆分id后为空");
            return;
        }
        Long[] arr = new Long[2];
        Long count = 0l;
        for (List<String> caseNumbers : lists) {
            try {
                //查到相关需要清空的案件信息
                if (!CollectionUtils.isEmpty(caseNumbers)) {
                    caseNumbers.forEach(caseNumber -> {
                        try {
                            StopCollectionBO stopCollectionBO = new StopCollectionBO();
                            stopCollectionBO.setCaseNumber(caseNumber);
                            stopCollectionBO.setStopTypeEnum(StopTypeEnum.CASE);
                            stopCollectionBO.setStopActionEnum(StopActionEnum.STOP_REMOVE_AUTO);
                            stopCollectionBO.setUserId(0L);
                            stopCollectionBO.setUserName(Constants.SYSTEM_STR);
                            stopCollectionBO.setRealName(Constants.SYSTEM_STR);
                            stopCollectionBO.setSystem(Constants.ARES);
                            stopCollectionBO.setNeedApprove(false);
                            casePauseActiveService.saveStopCollectionForCaseRemove(stopCollectionBO);
                        } catch (Exception e) {
                            log.error("案件caseNumber={}停催管理状态更新失败",caseNumber,e);
                        }
                    });
                    plcCaseInfoMapper.updateStopCaseInfoByCase(caseNumbers);
                }
            } catch (Exception e) {
                count += caseNumbers.size();
                log.error("案件停催日清失败", e);
            }
        }
        arr[0] = Long.valueOf(caseNumberList.size());
        arr[1] = count;
        if (ResourceClearConstant.resourceMap.get(ResourceClearConstant.STOP_OVER_DUE_RESOURCE) == null) {
            ResourceClearConstant.resourceMap.put(ResourceClearConstant.STOP_OVER_DUE_RESOURCE, arr);
        }
    }


    /**
     * 日切-电话停催解除
     */
    public void initPhoneExpireDateIsOver() {
        List<Long> idList = plcPersonalContactMapper.findPhoneExpireDateIsOver();
        log.info("开始执行电话停催处理,开始时间:{},处理的数量:{}", LocalDateUtils.getDateStr(),idList.size());
        if (IterableUtils.isEmpty(idList)) {
            log.info("当前没有电话停催到期案件");
            return;
        }
        updateCaseHandlePhone(idList);
        log.info("结束执行电话停催处理,结束时间:{}", LocalDateUtils.getDateStr());
    }

    private void updateCaseHandlePhone(List<Long> idList) {
        int dayClearBatchMaxCount = configs.getDayClearBatchMaxCount();
        List<List<Long>> lists = SplitIndexUtil.groupListByQuantity(idList, dayClearBatchMaxCount);
        if (CollectionUtils.isEmpty(lists)) {
            log.error("根据手机号停催拆分id后为空");
            return;
        }
        Long[] arr = new Long[2];
        Long count = 0l;
        for (List<Long> ids : lists) {
            try {
                //查到相关需要清空的案件信息
                if (!CollectionUtils.isEmpty(ids)) {
                    List<PlcPersonalContact> allById = plcPersonalContactMapper.findByIdList(ids);
                    for (PlcPersonalContact personalContact : allById) {
                        try {
                            PlcStopCollectionExample example = new PlcStopCollectionExample();
                            example.createCriteria().andCaseNumberEqualTo(personalContact.getCaseNumber())
                                    .andContIdEqualTo(personalContact.getId())
                                    .andStopTypeEqualTo(StopTypeEnum.PHONE.getType());
                            List<PlcStopCollection> stopCollectionList = plcStopCollectionMapper.selectByExample(example);
                            if (CollectionUtils.isNotEmpty(stopCollectionList)) {
                                PlcStopCollection stopCollection = stopCollectionList.get(0);
                                StopCollectionBO stopCollectionBO = new StopCollectionBO();
                                stopCollectionBO.setStopTypeEnum(StopTypeEnum.PHONE);
                                stopCollectionBO.setStopActionEnum(StopActionEnum.STOP_REMOVE_AUTO);
                                stopCollectionBO.setCaseNumber(personalContact.getCaseNumber());
                                stopCollectionBO.setStopCollection(stopCollection);
                                stopCollectionBO.setPersonalContact(personalContact);
                                stopCollectionBO.setNeedApprove(false);
                                stopCollectionBO.setUserId(Constants.SYSTEM_ID);
                                stopCollectionBO.setUserName(Constants.SYSTEM_STR);
                                stopCollectionBO.setRealName(Constants.SYSTEM_STR);
                                casePauseActiveService.saveStopCollectionForContactRemove(null, stopCollectionBO);
                            }
                        } catch (Exception e) {
                            log.error("联系人id={}电话停催管理状态更新失败",personalContact.getId(),e);
                        }
                    }
                    plcPersonalContactMapper.updatePhoneStopCaseInfoByCase(ids);
                }
            } catch (Exception e) {
                count += ids.size();
                log.error("手机停催日清失败", e);
            }
        }
        arr[0] = Long.valueOf(idList.size());
        arr[1] = count;
        if (ResourceClearConstant.resourceMap.get(ResourceClearConstant.PHONE_STOP_OVER_DUE_RESOURCE) == null) {
            ResourceClearConstant.resourceMap.put(ResourceClearConstant.PHONE_STOP_OVER_DUE_RESOURCE, arr);
        }
    }


    /**
     * 日切-短信停催解除
     */
    public void initSmsExpireDateIsOver() {
        List<Long> idList = plcPersonalContactMapper.findSmsExpireDateIsOver(DateUtil.beginOfDay(new Date()).toString());
        log.info("开始执行短信停催处理,开始时间:{},处理的数量:{}", LocalDateUtils.getDateStr(),idList.size());
        if (IterableUtils.isEmpty(idList)) {
            log.info("当前没有短信停催到期案件");
            return;
        }
        updateCaseHandleSms(idList);
        log.info("结束执行短信停催处理,结束时间:{}", LocalDateUtils.getDateStr());
    }

    private void updateCaseHandleSms(List<Long> idList) {
        int dayClearBatchMaxCount = configs.getDayClearBatchMaxCount();
        List<List<Long>> lists = SplitIndexUtil.groupListByQuantity(idList, dayClearBatchMaxCount);
        if (CollectionUtils.isEmpty(lists)) {
            log.error("根据短信停催id拆分后为空");
            return;
        }
        Long[] arr = new Long[2];
        Long count = 0l;
        for (List<Long> ids : lists) {
            try {
                //查到相关需要清空的案件信息
                if (!CollectionUtils.isEmpty(ids)) {
                    List<PlcPersonalContact> allById = plcPersonalContactMapper.findByIdList(ids);
                    for (PlcPersonalContact personalContact : allById) {
                        try {
                            PlcStopCollectionExample example = new PlcStopCollectionExample();
                            example.createCriteria().andCaseNumberEqualTo(personalContact.getCaseNumber())
                                    .andContIdEqualTo(personalContact.getId())
                                    .andStopTypeEqualTo(StopTypeEnum.SMS.getType());
                            List<PlcStopCollection> stopCollectionList = plcStopCollectionMapper.selectByExample(example);
                            if (!CollectionUtils.isEmpty(stopCollectionList)) {
                                PlcStopCollection stopCollection = stopCollectionList.get(0);
                                StopCollectionBO stopCollectionBO = new StopCollectionBO();
                                stopCollectionBO.setStopTypeEnum(StopTypeEnum.SMS);
                                stopCollectionBO.setStopActionEnum(StopActionEnum.STOP_REMOVE_AUTO);
                                stopCollectionBO.setCaseNumber(personalContact.getCaseNumber());
                                stopCollectionBO.setStopCollection(stopCollection);
                                stopCollectionBO.setPersonalContact(personalContact);
                                stopCollectionBO.setNeedApprove(false);
                                stopCollectionBO.setUserId(Constants.SYSTEM_ID);
                                stopCollectionBO.setUserName(Constants.SYSTEM_STR);
                                stopCollectionBO.setRealName(Constants.SYSTEM_STR);
                                casePauseActiveService.saveStopCollectionForContactRemove(null, stopCollectionBO);
                            }
                        } catch (Exception e) {
                            log.error("联系人id={}短信停催管理状态更新失败",personalContact.getId(),e);
                        }
                    }
                    plcPersonalContactMapper.updateSmsStopCaseInfoByCase(ids);
                }
            } catch (Exception e) {
                count += ids.size();
                log.error("短信停催日清失败", e);
            }
        }
        arr[0] = Long.valueOf(idList.size());
        arr[1] = count;
        if (ResourceClearConstant.resourceMap.get(ResourceClearConstant.SMS_STOP_OVER_DUE_RESOURCE) == null) {
            ResourceClearConstant.resourceMap.put(ResourceClearConstant.SMS_STOP_OVER_DUE_RESOURCE, arr);
        }
    }
}
