package cn.caijiajia.collection.service.avaya;

import cn.caijiajia.collection.amque.mapper.TCustomerInfoExtMapper;
import cn.caijiajia.collection.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.collection.bo.reminder.RealTimeOutsourcedCollectionRecordsBo;
import cn.caijiajia.collection.common.req.OutSourceRecordsCallBackReq;
import cn.caijiajia.collection.common.req.amque.QueryOutsourcingReq;
import cn.caijiajia.collection.common.resp.OutsourcingCallOutRecordsResp;
import cn.caijiajia.collection.common.resp.amque.OutsourcingRecordsResp;
import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.domain.CollectionCallOutDetail;
import cn.caijiajia.collection.domain.OutsourcingCollectionRecords;
import cn.caijiajia.collection.domain.RealTimeOutsourcedCollectionRecords;
import cn.caijiajia.collection.mapper.OutsourcingCollectionRecordsMapper;
import cn.caijiajia.collection.mapper.RealTimeOutsourcedCollectionRecordsMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 *
 * @author changyong
 * @date 2019/5/6 | 10:06 AM
 *
 * @Description: 
 */
@Component
public class OutsourcingRecordsService {

    @Autowired
    private OutsourcingCollectionRecordsMapper outsourcingCollectionRecordsMapper;
    @Autowired
    private TCustomerInfoExtMapper tCustomerInfoExtMapper;
    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;

    @Autowired
    private RealTimeOutsourcedCollectionRecordsMapper realTimeOutsourcedCollectionRecordsMapper;

    /**
     *
     * @param req
     * @return 列表查询委外催记数据
     */
    public OutsourcingRecordsResp listOutsourcingRecord(QueryOutsourcingReq req) {

        if (StringUtils.isBlank(req.getCustNo())) {
            throw new CjjClientException(500, "客户号不能为空");
        }

        // 设置请求默认值
        if (req.getCollectionStartAt() == null) {
            req.setCollectionStartAt(DateUtils.getExecuteDate("19970101000000"));
        }
        if (req.getCollectionEndAt() == null) {
            req.setCollectionEndAt(new Date());
        }
        if (req.getCurrentPage() == null) {
            req.setCurrentPage(1);
        }
        if (req.getPageSize() == null) {
            req.setPageSize(50);
        }

        PageInfo<OutsourcingCollectionRecords> pageInfo = PageHelper
                .startPage(req.getCurrentPage(), req.getPageSize())
                .doSelectPageInfo(() -> outsourcingCollectionRecordsMapper.unionSelect(req));
        List<OutsourcingCollectionRecords> recordsList = pageInfo.getList();
        List<OutsourcingRecordsResp.Info> infoList = new ArrayList<>();

        recordsList.stream().forEach(a ->{
            OutsourcingRecordsResp.Info info = new OutsourcingRecordsResp.Info();
            a.setContactsTelphone(DesensitizedUtils.desensitizeMobile(a.getContactsTelphone()));
            a.setSelfTelphone(DesensitizedUtils.desensitizeMobile(a.getSelfTelphone()));
            a.setContactsName(DesensitizedUtils.desensitizedName(a.getContactsName()));
            a.setSourceName(StringUtils.isEmpty(SourceCodeEnum.findChannel(a.getSourceId())) ? a.getSourceId() : SourceCodeEnum.findChannel(a.getSourceId()));
            BeanUtils.copyProperties(a,info);
            infoList.add(info);
        });
        return OutsourcingRecordsResp.builder()
                .pageSize(req.getPageSize())
                .recordTotalCount(Math.toIntExact(pageInfo.getTotal()))
                .infoList(infoList)
                .build();
    }

    public OutsourcingRecordsResp listOutsourcingRealTimeRecord(QueryOutsourcingReq req) {


        if (StringUtils.isBlank(req.getCustNo())) {
            throw new CjjClientException(500, "客户号不能为空");
        }

        // 设置请求默认值
        if (req.getCollectionStartAt() == null) {
            req.setCollectionStartAt(DateUtils.getExecuteDate("19970101000000"));
        }
        if (req.getCollectionEndAt() == null) {
            req.setCollectionEndAt(new Date());
        }
        if (req.getCurrentPage() == null) {
            req.setCurrentPage(1);
        }
        if (req.getPageSize() == null) {
            req.setPageSize(50);
        }

        PageInfo<RealTimeOutsourcedCollectionRecordsBo> pageInfo = PageHelper
                .startPage(req.getCurrentPage(), req.getPageSize())
                .doSelectPageInfo(() -> realTimeOutsourcedCollectionRecordsMapper.getRecordList(req));
        List<RealTimeOutsourcedCollectionRecordsBo> recordsList = pageInfo.getList();
        List<OutsourcingRecordsResp.Info> infoList = new ArrayList<>();

        recordsList.stream().forEach(a ->{
            OutsourcingRecordsResp.Info info = new OutsourcingRecordsResp.Info();
            info.setCollectionType(a.getCollectionType());
            info.setCollectionStatus(a.getCollectionResultDesc());
            info.setCollectionContent(a.getMemo());
            info.setCollectionAt(a.getCollectionAt());
            info.setCustNo(a.getCusNo());
            info.setContactsName(DesensitizedUtils.desensitizedName(a.getContactName()));
            info.setContactsTelphone(DesensitizedUtils.desensitizeMobile(a.getContactMobile()));
            info.setContactsRelationShip(a.getContactsRelationShip());
            info.setSourceName(a.getSourceName());
            info.setTag(a.getLabel());
            info.setBizSerial(a.getBizSerial());
            info.setIsPlay(StringUtils.isBlank(info.getBizSerial()) ? false : true);
            infoList.add(info);
        });
        return OutsourcingRecordsResp.builder()
                .pageSize(req.getPageSize())
                .recordTotalCount(Math.toIntExact(pageInfo.getTotal()))
                .infoList(infoList)
                .build();
    }

    private List<OutsourcingRecordsResp.Info> unionQueryByCondition(QueryOutsourcingReq req) {
        List<OutsourcingCollectionRecords> list = outsourcingCollectionRecordsMapper.unionSelect(req);
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        return list.stream()
                .map(item -> OutsourcingRecordsResp.Info.builder()
                        .collectionAt(item.getCollectionAt())
                        .collectionContent(item.getCollectionContent())
                        .collectionStatus(item.getCollectionStatus())
                        .collectionType(item.getCollectionType())
                        .contactsName(item.getContactsName())
                        .contactsRelationShip(item.getContactsRelationShip())
                        .contactsTelphone(item.getContactsTelphone())
                        .custNo(item.getCustNo())
                        .selfName(item.getSelfName())
                        .selfTelphone(item.getSelfTelphone())
                        .sourceId(item.getSourceId())
                        .build())
                .collect(Collectors.toList());
    }

    public OutsourcingCallOutRecordsResp getOutsourcingCallOutRecords(QueryOutsourcingReq req) {
        if (StringUtils.isBlank(req.getUid())) {
            throw new CjjClientException(500, "客户唯一标识不能为空");
        }

        // 设置请求默认值
        if (req.getCollectionStartAt() == null) {
            req.setCollectionStartAt(DateUtils.getExecuteDate("19970101000000"));
        }
        if (req.getCollectionEndAt() == null) {
            req.setCollectionEndAt(new Date());
        }
        if (req.getCurrentPage() == null) {
            req.setCurrentPage(1);
        }
        if (req.getPageSize() == null) {
            req.setPageSize(50);
        }

        List<OutsourcingCallOutRecordsResp.Info> infos = this.unionQuery(req);

        return OutsourcingCallOutRecordsResp.builder()
//                .pageSize(req.getPageSize())
                .recordTotalCount(Math.toIntExact(infos.size()))
                .infoList(infos)
                .build();

    }

    private List<OutsourcingCallOutRecordsResp.Info> unionQuery(QueryOutsourcingReq req) {
        List<CollectionCallOutDetail> oldList = tCustomerInfoExtMapper.queryCallOut(req);
        List<CollectionCallOutDetail> newList = plcCaseInfoMapper.queryCallOut(req);
        if (CollectionUtils.isEmpty(oldList) && CollectionUtils.isEmpty(newList)) {
            return new ArrayList<>();
        }
        List<OutsourcingCallOutRecordsResp.Info> oldcollect = oldList.stream()
                .map(item -> OutsourcingCallOutRecordsResp.Info.builder()
                        .contactTime(item.getContactTime())
                        .contactsName(item.getContactsName())
                        .contactsRelationShip(item.getContactsRelationShip())
                        .contactsTelphone(item.getContactsTelphone())
                        .memo(item.getMemo())
                        .result(item.getResult())
                        .collectionContent(item.getCollectionContent())
                        .build())
                .collect(Collectors.toList());
        List<OutsourcingCallOutRecordsResp.Info> newcollect = newList.stream()
                .map(item -> OutsourcingCallOutRecordsResp.Info.builder()
                        .contactTime(item.getContactTime())
                        .contactsName(item.getContactsName())
                        .contactsRelationShip(item.getContactsRelationShip())
                        .contactsTelphone(item.getContactsTelphone())
                        .memo(item.getMemo())
                        .result(item.getResult())
                        .collectionContent(item.getCollectionContent())
                        .build())
                .collect(Collectors.toList());
        oldcollect.addAll(newcollect);
        return oldcollect;
    }

    public void outSourceRecordsCallBack(OutSourceRecordsCallBackReq req) {
        RealTimeOutsourcedCollectionRecords realTimeOutsourcedCollectionRecords = new RealTimeOutsourcedCollectionRecords();
        String data = req.getData();
        JSONObject jsonObject = JSON.parseObject(data);
        // callId = realTime_ + operationId
        String callId = jsonObject.getString("callId");
        String[] split = callId.split("_");

        Condition<RealTimeOutsourcedCollectionRecords> existCondition = new Condition<>(RealTimeOutsourcedCollectionRecords.class);
        existCondition.and().andEqual(RealTimeOutsourcedCollectionRecords::getOperationId, split[1])
                .andIsNotNull(RealTimeOutsourcedCollectionRecords::getBizSerial);
        RealTimeOutsourcedCollectionRecords one = realTimeOutsourcedCollectionRecordsMapper.findOne(existCondition);
        //同步成功 直接返回
        if (Objects.nonNull(one)) {
            return;
        }
        if (req.getCode().equals(200)) {
            realTimeOutsourcedCollectionRecords.setBizSerial(callId);
        }
        realTimeOutsourcedCollectionRecords.setMsg(req.getMessage());
        Condition<RealTimeOutsourcedCollectionRecords> condition = new Condition<>(RealTimeOutsourcedCollectionRecords.class);
        condition.and().andEqual(RealTimeOutsourcedCollectionRecords::getOperationId, split[1]);
        realTimeOutsourcedCollectionRecordsMapper.update(realTimeOutsourcedCollectionRecords, condition);
    }
}

