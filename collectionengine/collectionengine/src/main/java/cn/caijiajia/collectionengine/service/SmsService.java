package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectioncore.domain.exception.CjjClientException;
import cn.caijiajia.collectionengine.domain.ares.PlcCaseInfo;
import cn.caijiajia.collectionengine.domain.ares.PlcCaseInfoExample;
import cn.caijiajia.collectionengine.domain.ares.PlcMobileAccount;
import cn.caijiajia.collectionengine.domain.ares.PlcSmsTemplate;
import cn.caijiajia.collectionengine.domain.collectionengine.TSmsActionRecord;
import cn.caijiajia.collectionengine.domain.collectionengine.TSmsActionRecordExample;
import cn.caijiajia.collectionengine.enums.SmsChannelEnum;
import cn.caijiajia.collectionengine.enums.SmsStatusEnum;
import cn.caijiajia.collectionengine.enums.WorkPhoneSendSmsErrorEnum;
import cn.caijiajia.collectionengine.mapper.ares.PlcCaseInfoMapper;
import cn.caijiajia.collectionengine.mapper.ares.PlcMobileAccountMapper;
import cn.caijiajia.collectionengine.mapper.ares.PlcSmsTemplateMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.TSmsActionRecordMapper;
import cn.caijiajia.collectionengine.req.SendWorkPhoneSmsActionReq;
import cn.caijiajia.collectionengine.req.WorkPhoneQueryReq;
import cn.caijiajia.collectionengine.resp.SmsTemplateResp;
import cn.caijiajia.collectionengine.resp.WorkPhoneQueryResp;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.cxf.common.util.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 短信服务类
 *
 * @author qiumingli3368
 * @date 2024 /6/28 16:01
 */
@Service
@Slf4j
public class SmsService {

    @Resource
    private PlcSmsTemplateMapper plcSmsTemplateMapper;
    @Resource
    private PlcCaseInfoService plcCaseInfoService;
    @Resource
    private PlcMobileAccountMapper plcMobileAccountMapper;
    @Resource
    private TSmsActionRecordMapper tSmsActionRecordMapper;

    /**
     * 获取短信模板
     *
     * @param req the req
     * @return List<SmsTemplateResp> work phone query resp
     */
    public WorkPhoneQueryResp getWorkPhoneTemplateList(WorkPhoneQueryReq req){
        log.info("getWorkPhoneTemplateList.start req:{}" ,req);
        WorkPhoneQueryResp resp = new WorkPhoneQueryResp();
        if(req.getCurrentPage() == null || req.getPageSize() == null){
            log.warn("pageNum or pageSize is null");
            resp.setData(null);
            resp.setTotal(0L);
            return resp;
        }
        Page<SmsTemplateResp> objects = PageHelper.startPage(req.getCurrentPage(), req.getPageSize());
        List<SmsTemplateResp> workPhoneTemplateList = plcSmsTemplateMapper.getWorkPhoneTemplateList(req.getKeyWords());
        resp.setData(workPhoneTemplateList);
        resp.setTotal(objects.getTotal());
        return resp;
    }

    /**
     * 获取短信模板
     *
     * @return List<SmsTemplateResp> work phone query resp
     */
    public WorkPhoneQueryResp getWorkPhoneTemplateListGet(){
        WorkPhoneQueryResp resp = new WorkPhoneQueryResp();
        List<SmsTemplateResp> workPhoneTemplateList = plcSmsTemplateMapper.getWorkPhoneTemplateList("");
        resp.setData(workPhoneTemplateList);
        resp.setTotal(Long.parseLong(workPhoneTemplateList.size()+""));
        return resp;
    }

    /**
     * 工作手机的动作
     *
     * @param req SendWorkPhoneSmsActionReq
     */
    public void sendWorkPhoneSmsAction(SendWorkPhoneSmsActionReq req) {
        checkSendWorkPhoneSmsActionReq(req);
        //判断actionSerial是否重复
        if (getByActionSerial(req.getActionSerial()) != null) {
            //重复
            throw new CjjClientException(WorkPhoneSendSmsErrorEnum.ACTION_SERIAL_REPEAT.getCode(), WorkPhoneSendSmsErrorEnum.ACTION_SERIAL_REPEAT.getMsg());
        }
        //先判断uid是否存在
        PlcCaseInfo caseInfo = plcCaseInfoService.getInfoByUid(req.getUid());
        if (caseInfo == null) {
            //不存在
            throw new CjjClientException(WorkPhoneSendSmsErrorEnum.UID_NOT_EXIST.getCode(), WorkPhoneSendSmsErrorEnum.UID_NOT_EXIST.getMsg());
        }
        //deviceId 是否存在
        PlcMobileAccount plcMobileAccount = plcMobileAccountMapper.getDataByDeviceIdAndNoDel(req.getDeviceId());
        if (plcMobileAccount == null) {
            //不存在
            throw new CjjClientException(WorkPhoneSendSmsErrorEnum.DEVICE_ID_NOT_EXIST.getCode(), WorkPhoneSendSmsErrorEnum.DEVICE_ID_NOT_EXIST.getMsg());
        }
        int simSlot = resolveSimSlot(req.getSimSlot());
        if (StringUtils.isBlank(getSimPhoneBySlot(plcMobileAccount, simSlot))) {
            throw new CjjClientException(WorkPhoneSendSmsErrorEnum.STRATEGY_SIM_PHONE_IS_NULL.getCode(), WorkPhoneSendSmsErrorEnum.STRATEGY_SIM_PHONE_IS_NULL.getMsg());
        }
        //templateCode 是否正确
        PlcSmsTemplate plcSmsTemplate = plcSmsTemplateMapper.getWorkPhoneTemplate(req.getTemplateCode());
        if (plcSmsTemplate == null) {
            //不存在
            throw new CjjClientException(WorkPhoneSendSmsErrorEnum.TEMPLATE_CODE_NOT_EXIST.getCode(), WorkPhoneSendSmsErrorEnum.TEMPLATE_CODE_NOT_EXIST.getMsg());
        }
        //然后落表
        TSmsActionRecord tSmsActionRecord = new TSmsActionRecord();

        Date now = new Date();
        tSmsActionRecord.setCreatedAt(now);
        tSmsActionRecord.setUpdatedAt(now);
        tSmsActionRecord.setStatus(SmsStatusEnum.INIT.toString());
        tSmsActionRecord.setChannel(SmsChannelEnum.AO_CHUANG.toString());
        tSmsActionRecord.setBizSerial(req.getBizSerial());
        tSmsActionRecord.setActionSerial(req.getActionSerial());
        tSmsActionRecord.setUid(req.getUid());
        tSmsActionRecord.setDeviceId(req.getDeviceId());
        tSmsActionRecord.setSimSlot(simSlot);
        tSmsActionRecord.setTaskId(req.getTaskId());
        tSmsActionRecord.setTemplateCode(req.getTemplateCode());
        try {
            tSmsActionRecordMapper.insert(tSmsActionRecord);
        } catch (Exception e) {
            log.warn("短信落表失败", e);
            //插入失败，极大概率是因为ActionSerial重复
            throw new CjjClientException(WorkPhoneSendSmsErrorEnum.ACTION_SERIAL_REPEAT.getCode(), WorkPhoneSendSmsErrorEnum.ACTION_SERIAL_REPEAT.getMsg());
        }
    }

    /**
     * 校验请求参数
     * @param req SendWorkPhoneSmsActionReq
     */
    private void checkSendWorkPhoneSmsActionReq(SendWorkPhoneSmsActionReq req) {
        if(StringUtils.isAnyEmpty(req.getTaskId(),req.getBizSerial(),req.getActionSerial(),req.getUid(),req.getDeviceId(),req.getTemplateCode())){
            throw new CjjClientException(WorkPhoneSendSmsErrorEnum.PARAM_IS_NULL.getCode(), WorkPhoneSendSmsErrorEnum.PARAM_IS_NULL.getMsg());
        }
        if (req.getSimSlot() != null && req.getSimSlot() != 1 && req.getSimSlot() != 2) {
            throw new CjjClientException(WorkPhoneSendSmsErrorEnum.SIM_SLOT_INVALID.getCode(), WorkPhoneSendSmsErrorEnum.SIM_SLOT_INVALID.getMsg());
        }
    }

    private int resolveSimSlot(Integer simSlot) {
        return simSlot == null ? 1 : simSlot;
    }

    private String getSimPhoneBySlot(PlcMobileAccount mobileAccount, int simSlot) {
        if (mobileAccount == null) {
            return StringUtils.EMPTY;
        }
        if (simSlot == 2) {
            return StringUtils.defaultString(mobileAccount.getMobileNumber2());
        }
        return StringUtils.defaultString(mobileAccount.getMobileNumber());
    }

    /**
     * 根据actionSerial获取短信记录
     * @param actionSerial actionSerial
     * @return TSmsActionRecord
     */
    private TSmsActionRecord getByActionSerial(String actionSerial) {
        TSmsActionRecordExample example = new TSmsActionRecordExample();
        TSmsActionRecordExample.Criteria criteria = example.createCriteria();
        criteria.andActionSerialEqualTo(actionSerial);
        List<TSmsActionRecord> tSmsActionRecords = tSmsActionRecordMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(tSmsActionRecords)){
            return null;
        }
        return tSmsActionRecords.get(0);
    }


    /**
     * Get cloud phone template list work phone query resp.
     *
     * @param req the req
     * @return the work phone query resp
     */
    public WorkPhoneQueryResp getCloudPhoneTemplateList(WorkPhoneQueryReq req){
        log.info("getCloudPhoneTemplateList.start req:{}" ,req);
        WorkPhoneQueryResp resp = new WorkPhoneQueryResp();
        if(req.getCurrentPage() == null || req.getPageSize() == null){
            log.warn("pageNum or pageSize is null");
            resp.setData(null);
            resp.setTotal(0L);
            return resp;
        }
        Page<SmsTemplateResp> objects = PageHelper.startPage(req.getCurrentPage(), req.getPageSize());
        List<SmsTemplateResp> workPhoneTemplateList = plcSmsTemplateMapper.getCloudPhoneTemplateList(req.getKeyWords());
        resp.setData(workPhoneTemplateList);
        resp.setTotal(objects.getTotal());
        return resp;
    }


    /**
     * Get cloud phone template list get work phone query resp.
     *
     * @return the work phone query resp
     */
    public WorkPhoneQueryResp getCloudPhoneTemplateListGet(){
        WorkPhoneQueryResp resp = new WorkPhoneQueryResp();
        List<SmsTemplateResp> workPhoneTemplateList = plcSmsTemplateMapper.getCloudPhoneTemplateList("");
        resp.setData(workPhoneTemplateList);
        resp.setTotal(Long.parseLong(workPhoneTemplateList.size()+""));
        return resp;
    }

    /**
     * 工作手机的动作
     * @param req SendWorkPhoneSmsActionReq
     */
    public void sendCloudPhoneSmsAction(SendWorkPhoneSmsActionReq req) {
        checkSendCloudPhoneSmsActionReq(req);
        //判断actionSerial是否重复
        if (getByActionSerial(req.getActionSerial()) != null) {
            //重复
            throw new CjjClientException(WorkPhoneSendSmsErrorEnum.ACTION_SERIAL_REPEAT.getCode(), WorkPhoneSendSmsErrorEnum.ACTION_SERIAL_REPEAT.getMsg());
        }
        //先判断uid是否存在
        PlcCaseInfo caseInfo = plcCaseInfoService.getInfoByUid(req.getUid());
        if (caseInfo == null) {
            //不存在
            throw new CjjClientException(WorkPhoneSendSmsErrorEnum.UID_NOT_EXIST.getCode(), WorkPhoneSendSmsErrorEnum.UID_NOT_EXIST.getMsg());
        }
//        //deviceId 是否存在
//        PlcMobileAccount plcMobileAccount = plcMobileAccountMapper.getDataByDeviceIdAndNoDel(req.getDeviceId());
//        if (plcMobileAccount == null) {
//            //不存在
//            throw new CjjClientException(WorkPhoneSendSmsErrorEnum.DEVICE_ID_NOT_EXIST.getCode(), WorkPhoneSendSmsErrorEnum.DEVICE_ID_NOT_EXIST.getMsg());
//        }
        //templateCode 是否正确
        PlcSmsTemplate plcSmsTemplate = plcSmsTemplateMapper.getCloudPhoneTemplate(req.getTemplateCode());
        if (plcSmsTemplate == null) {
            //不存在
            throw new CjjClientException(WorkPhoneSendSmsErrorEnum.TEMPLATE_CODE_NOT_EXIST.getCode(), WorkPhoneSendSmsErrorEnum.TEMPLATE_CODE_NOT_EXIST.getMsg());
        }
        //然后落表
        TSmsActionRecord tSmsActionRecord = new TSmsActionRecord();

        Date now = new Date();
        tSmsActionRecord.setCreatedAt(now);
        tSmsActionRecord.setUpdatedAt(now);
        tSmsActionRecord.setStatus(SmsStatusEnum.INIT.toString());
        tSmsActionRecord.setChannel(SmsChannelEnum.AOCHUANG_CLOUD.toString());
        tSmsActionRecord.setBizSerial(req.getBizSerial());
        tSmsActionRecord.setActionSerial(req.getActionSerial());
        tSmsActionRecord.setUid(req.getUid());
        tSmsActionRecord.setDeviceId(req.getDeviceId());
        tSmsActionRecord.setTaskId(req.getTaskId());
        tSmsActionRecord.setTemplateCode(req.getTemplateCode());
        try {
            tSmsActionRecordMapper.insert(tSmsActionRecord);
        } catch (Exception e) {
            log.warn("短信落表失败", e);
            //插入失败，极大概率是因为ActionSerial重复
            throw new CjjClientException(WorkPhoneSendSmsErrorEnum.ACTION_SERIAL_REPEAT.getCode(), WorkPhoneSendSmsErrorEnum.ACTION_SERIAL_REPEAT.getMsg());
        }
    }

    /**
     * 校验请求参数
     * @param req SendWorkPhoneSmsActionReq
     */
    private void checkSendCloudPhoneSmsActionReq(SendWorkPhoneSmsActionReq req) {
        if(StringUtils.isAnyEmpty(req.getTaskId(),req.getBizSerial(),req.getActionSerial(),req.getUid(),req.getTemplateCode())){
            throw new CjjClientException(WorkPhoneSendSmsErrorEnum.PARAM_IS_NULL.getCode(), WorkPhoneSendSmsErrorEnum.PARAM_IS_NULL.getMsg());
        }
    }
}
