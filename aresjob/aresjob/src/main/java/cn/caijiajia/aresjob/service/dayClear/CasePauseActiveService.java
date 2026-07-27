package cn.caijiajia.aresjob.service.dayClear;

import cn.caijiajia.aresjob.ares.domain.PlcPersonalContact;
import cn.caijiajia.aresjob.ares.domain.PlcStopCollection;
import cn.caijiajia.aresjob.ares.domain.PlcStopCollectionExample;
import cn.caijiajia.aresjob.ares.domain.PlcStopCollectionRecord;
import cn.caijiajia.aresjob.ares.mapper.PlcStopCollectionMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcStopCollectionRecordMapper;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.model.StopCollectionBO;
import cn.caijiajia.aresjob.req.CasePauseActiveRequest;
import cn.caijiajia.aresjob.util.DateUtils;
import cn.caijiajia.aresjob.util.ShortUUID;
import cn.caijiajia.aresplus.dto.enums.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class CasePauseActiveService {

    @Autowired
    PlcStopCollectionMapper plcStopCollectionMapper;
    @Autowired
    PlcStopCollectionRecordMapper plcStopCollectionRecordMapper;


    public PlcStopCollection saveStopCollectionForCaseRemove(StopCollectionBO stopCollectionBO) {
        StopTypeEnum stopTypeEnum = stopCollectionBO.getStopTypeEnum();
        // 根据停催类型查询
        PlcStopCollectionExample example = new PlcStopCollectionExample();
        example.createCriteria().andCaseNumberEqualTo(stopCollectionBO.getCaseNumber())
                .andStopTypeEqualTo(stopTypeEnum.getType()).andStopStatusEqualTo(StopStatusEnum.STOPPING.getStatus());
        List<PlcStopCollection> plcStopCollections = plcStopCollectionMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(plcStopCollections)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该案件不处于停催中");
        }
        PlcStopCollection stopCollection = plcStopCollections.get(0);
        // 已经存在的更新停催相应业务字段
        if (StringUtils.equals(stopCollection.getStopStatus(), StopStatusEnum.STOP_APPROVING.getStatus()) && stopCollectionBO.isNeedApprove()) {
            log.error("案件case_number={}停催解除审批中,用户重复申请", stopCollectionBO.getCaseNumber());
            throw new CjjClientException(501, "停催解除审批中,请勿重复提交");
        }

        // 是否需要审批
        if (stopCollectionBO.isNeedApprove()) {
            // 更新解除状态为解除停催申请中
            stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.PENDING.getStatus());
        } else {
            stopCollection.setStopStatus(StopStatusEnum.REMOVED.getStatus());
            stopCollection.setRemoveTime(new Date());
            stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.PASS.getStatus());
        }
        stopCollection.setRemoveUserName(stopCollectionBO.getUserName());
        stopCollection.setRemoveRealName(stopCollectionBO.getRealName());
        stopCollection.setRemoveFromSystem(stopCollectionBO.getSystem());
        if (Objects.nonNull(stopCollectionBO.getCasePauseActiveRequest())) {
            stopCollection.setRemoveReason(stopCollectionBO.getCasePauseActiveRequest().getApplyReason());
            stopCollection.setRemoveRemark(stopCollectionBO.getCasePauseActiveRequest().getRemark());
        }
        stopCollection.setUpdatedAt(new Date());
        plcStopCollectionMapper.updateByPrimaryKeySelective(stopCollection);
        stopCollectionBO.setStopCollection(stopCollection);
        // 写入停催流水表
        this.saveStopCollectionRecord(stopCollectionBO);
        return stopCollection;
    }

    private void saveStopCollectionRecord(StopCollectionBO stopCollectionBO) {

        PlcStopCollectionRecord record = new PlcStopCollectionRecord();
        Date now = new Date();
        if (org.apache.commons.lang3.StringUtils.isNotBlank(stopCollectionBO.getBizNo())) {
            record.setBizNo(stopCollectionBO.getBizNo());
        } else {
            record.setBizNo(DateUtils.convert2Str(now, DateUtils.YMDHMS) + "_" + stopCollectionBO.getCaseNumber() + "_" + ShortUUID.generateShortUuid());
        }
        record.setCaseNumber(stopCollectionBO.getCaseNumber());
        if (Objects.nonNull(stopCollectionBO.getPersonalContact())) {
            record.setContId(stopCollectionBO.getPersonalContact().getId());
            record.setContName(stopCollectionBO.getPersonalContact().getContName());
            record.setContValue(stopCollectionBO.getPersonalContact().getContValue());
        }
        record.setStopCollectionId(stopCollectionBO.getStopCollection().getId());
        record.setStopType(stopCollectionBO.getStopTypeEnum().getType());
        record.setStopAction(stopCollectionBO.getStopActionEnum().getAction());
        if (Objects.equals(stopCollectionBO.getStopActionEnum(), StopActionEnum.STOP) ||
                Objects.equals(stopCollectionBO.getStopActionEnum(), StopActionEnum.STOP_MODIFY)) {
            record.setStopBizDate(stopCollectionBO.getStopCollection().getStopStartTime());
        } else if (Objects.equals(stopCollectionBO.getStopActionEnum(), StopActionEnum.STOP_REMOVE) ||
                Objects.equals(stopCollectionBO.getStopActionEnum(), StopActionEnum.STOP_REMOVE_AUTO)) {
            record.setStopBizDate(now);
        } else {
            record.setStopBizDate(now);
        }
        record.setStopEndDate(stopCollectionBO.getStopCollection().getStopEndDate());
        // 申请号可以为空，为空代表不走审批
        record.setApplyNo(stopCollectionBO.getApplyNo());
        if (org.apache.commons.lang3.StringUtils.isBlank(stopCollectionBO.getApplyNo())) {
            record.setApplyStatus(StopApplyStatusEnum.PASS.getStatus());
        } else {
            record.setApplyStatus(StopApplyStatusEnum.APPLYING.getStatus());
        }
        if (Objects.equals(Boolean.FALSE, stopCollectionBO.isNeedApprove())) {
            record.setApplyStatus(StopApplyStatusEnum.PASS.getStatus());
        }
        record.setApplyTime(now);
        record.setApplyUserId(stopCollectionBO.getUserId());
        record.setApplyUserName(stopCollectionBO.getUserName());
        record.setApplyRealName(stopCollectionBO.getRealName());
        record.setFromSystem(stopCollectionBO.getSystem());
        if (Objects.nonNull(stopCollectionBO.getCasePauseActiveRequest()) &&
                org.apache.commons.lang3.StringUtils.isNotBlank(stopCollectionBO.getCasePauseActiveRequest().getApplyReason())) {
            record.setReason(stopCollectionBO.getCasePauseActiveRequest().getApplyReason());
            record.setRemark(stopCollectionBO.getCasePauseActiveRequest().getRemark());
        } else {
            // 感觉产品设计不合理,这里没有原因取的是stop_collection表的停催原因
            record.setReason(stopCollectionBO.getStopCollection().getStopReason());
        }
        if (Objects.nonNull(stopCollectionBO.getCasePauseActiveRequest()) &&
                org.apache.commons.lang3.StringUtils.isNotBlank(stopCollectionBO.getCasePauseActiveRequest().getRemark())) {
            record.setRemark(stopCollectionBO.getCasePauseActiveRequest().getRemark());
        }
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        plcStopCollectionRecordMapper.insert(record);

    }

    public PlcStopCollection saveStopCollectionForContactRemove(CasePauseActiveRequest casePauseActiveRequest, StopCollectionBO stopCollectionBO) {
        StopTypeEnum stopTypeEnum = stopCollectionBO.getStopTypeEnum();
        PlcPersonalContact personalContact = stopCollectionBO.getPersonalContact();
        // 根据停催类型查询
        PlcStopCollectionExample collectionExample = new PlcStopCollectionExample();
        collectionExample.createCriteria().andCaseNumberEqualTo(stopCollectionBO.getCaseNumber())
                .andStopTypeEqualTo(stopTypeEnum.getType())
                .andContIdEqualTo(personalContact.getId())
                .andStopStatusEqualTo(StopStatusEnum.STOPPING.getStatus());
        List<PlcStopCollection> stopCollectionList = plcStopCollectionMapper.selectByExample(collectionExample);
        if (CollectionUtils.isEmpty(stopCollectionList)) {
            throw new CjjClientException(500, "该号码不处于停催中");
        }
        PlcStopCollection stopCollection = stopCollectionList.get(0);
        // 特殊处理：停催解除原因如果为空，则取之前停催原因(感觉产品设计不合理)
        if (!Objects.isNull(casePauseActiveRequest) &&
                !org.apache.commons.lang3.StringUtils.isBlank(casePauseActiveRequest.getApplyReason())) {
            stopCollection.setStopReason(casePauseActiveRequest.getApplyReason());
        }
        // 更新停催相应业务字段,联系人停催无需审批
        Date now = new Date();
        stopCollection.setStopStatus(StopStatusEnum.REMOVED.getStatus());
        stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.PASS.getStatus());
        stopCollection.setRemoveTime(now);
        //stopCollection.setStopEndDate(now);
        stopCollection.setRemoveUserName(stopCollectionBO.getUserName());
        stopCollection.setRemoveRealName(stopCollectionBO.getRealName());
        stopCollection.setRemoveFromSystem(stopCollectionBO.getSystem());
        if (Objects.nonNull(casePauseActiveRequest)) {
            stopCollection.setRemoveReason(casePauseActiveRequest.getApplyReason());
            stopCollection.setRemoveRemark(casePauseActiveRequest.getRemark());
        }
        stopCollection.setUpdatedAt(now);
        plcStopCollectionMapper.updateByPrimaryKeySelective(stopCollection);
        stopCollectionBO.setStopCollection(stopCollection);
        // 写入停催流水表
        stopCollectionBO.setCasePauseActiveRequest(casePauseActiveRequest);
        this.saveStopCollectionRecord(stopCollectionBO);
        return stopCollection;
    }
}
