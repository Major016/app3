package cn.caijiajia.aresjob.service;

import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.req.tag.TagOrderReq;
import cn.caijiajia.accountingoperation.feignclient.MarkTagFeignClient;
import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.enums.NotaryStatusEnum;
import cn.caijiajia.aresjob.enums.TimeLineSourceEnum;
import cn.caijiajia.aresplus.dto.enums.NotaryBusinessTypeEnum;
import cn.caijiajia.aresplus.dto.enums.ReductionStatusEnum;
import cn.caijiajia.aresplus.dto.enums.negotiate.NegotiateRepaymentStatus;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 公证执行阶段撤销
 */
@Service
@Slf4j
public class NotaryExecuteExpiredService {

    @Autowired
    private PlcNotaryInfoMapper plcNotaryInfoMapper;

    @Autowired
    private PlcNotaryTimelineMapper plcNotaryTimelineMapper;

    @Autowired
    private Configs configs;
    @Autowired
    private PlcCaseInfoMapper caseInfoMapper;
    @Resource
    private MarkTagFeignClient markTagFeignClient;
    @Resource
    private PlcNegotiateRepaymentMapper negotiateRepaymentMapper;
    @Resource
    private PlcReductionApplyMapper reductionApplyMapper;
    @Resource
    private PlcReductionOrderMapper reductionOrderMapper;

    //非 结案/撤销、失败
    private static final List<String> status = Lists.newArrayList(
            NotaryStatusEnum.TO_BE_VERIFIED.getCode(),//待核查
            NotaryStatusEnum.AWAIT_CHECK_OBJECTION.getCode(),//待核查异议
            NotaryStatusEnum.EXECUTE_THE_PENDING_TESTIMONY.getCode(),//执行待出证
            NotaryStatusEnum.EXECUTION_HAS_BEEN_CERTIFIED.getCode()//执行已出证
    );

    public void execute() {
        Integer limit = configs.getAresNotaryLimit();
        List<PlcNotaryInfo> plcNotaryInfos = plcNotaryInfoMapper.selectByStatusAndExecuteExpireAt(status, limit);
        log.info("公证执行阶段超过配置月份自动结案；{}", plcNotaryInfos.size());
        if (CollectionUtils.isNotEmpty(plcNotaryInfos)) {
            List<PlcNotaryTimeline> timelineList = Lists.newArrayList();
            plcNotaryInfos.forEach(v -> {
                PlcNotaryTimeline plcNotaryTimeline = new PlcNotaryTimeline();
                plcNotaryTimeline.setBusinessNo(v.getBusinessNo());
                plcNotaryTimeline.setDescription(String.format(Constants.TIMELINE_DESC_FMORT, NotaryStatusEnum.valueOf(v.getStatus()).getDesc(), NotaryStatusEnum.CASE_CLOSED.getDesc()));
                plcNotaryTimeline.setEvent(NotaryStatusEnum.CASE_CLOSED.getDesc());
                plcNotaryTimeline.setOperatorId(Constants.SYSTEM_ID);
                plcNotaryTimeline.setShowPage(NotaryStatusEnum.CASE_CLOSED.getShowPage());
                plcNotaryTimeline.setSource(TimeLineSourceEnum.SHUHE.getCode());
                timelineList.add(plcNotaryTimeline);
            });
            plcNotaryTimelineMapper.batchInsert(timelineList);
            PlcNotaryInfoExample notaryInfoExample = new PlcNotaryInfoExample();
            List<Long> ids = plcNotaryInfos.stream().map(PlcNotaryInfo::getId).collect(Collectors.toList());
            notaryInfoExample.createCriteria().andIdIn(ids);
            PlcNotaryInfo plcNotaryInfo = new PlcNotaryInfo();
            plcNotaryInfo.setStatus(NotaryStatusEnum.CASE_CLOSED.getCode());
            plcNotaryInfo.setUpdatedAt(new Date());
            plcNotaryInfo.setRemark(Constants.AUTO_CASE_CLOSE);
            plcNotaryInfoMapper.updateByExampleSelective(plcNotaryInfo, notaryInfoExample);
            //自动结案打标
            plcNotaryInfos.forEach(this::tag);
        }
        log.info("公证执行阶段超过配置月份自动结案完成");
    }

    private void tag(PlcNotaryInfo plcNotaryInfo) {
        PlcNotaryInfo notaryInfo = plcNotaryInfoMapper.selectByPrimaryKey(plcNotaryInfo.getId());
        log.info("businessNo:{},status:{}", notaryInfo.getBusinessNo(), notaryInfo.getStatus());
        NotaryBusinessTypeEnum notaryBusinessTypeEnum = NotaryBusinessTypeEnum.valueOf(notaryInfo.getBusinessScene());
        switch (notaryBusinessTypeEnum) {
            case STOP_CALL:
                //停催打标
                tagStopCall(notaryInfo);
                break;
            case NEGOTIATE_REPAYMENT:
                //打标
                negotiateTagOrder(notaryInfo);
                break;
            case REDUCE:
                //减免打标
                tagOrder(notaryInfo);
                break;
            default:
                break;
        }
    }

    public void tagStopCall(PlcNotaryInfo plcNotaryInfo){
        PlcCaseInfo caseInfo = caseInfoMapper.findByCaseNumber(plcNotaryInfo.getCaseNumber());
        if (Objects.isNull(caseInfo)) {
            log.info("caseInfo is null,businessNo:{}", plcNotaryInfo.getBusinessNo());
            return;
        }
        if (!Constants.YES.equals(caseInfo.getStopCollectionStatus())) {
            log.info("case is not stop,businessNo:{}", plcNotaryInfo.getBusinessNo());
            return;
        }
        // 结案
        if (!plcNotaryInfo.getStatus().equals(cn.caijiajia.aresplus.dto.enums.NotaryStatusEnum.CASE_CLOSED.getCode())) {
            log.info("notary is not case_closed,businessNo:{}", plcNotaryInfo.getBusinessNo());
            return;
        }
        TagOrderReq tagOrderReq = new TagOrderReq();
        tagOrderReq.setOrderNo(plcNotaryInfo.getOrderNo());
        tagOrderReq.setTagDate(new Date());
        tagOrderReq.setTagType(TagTypeEnum.FPN_NO_URGE_REVERT);
        tagOrderReq.setBizSerial(UUID.randomUUID().toString());
        markTagFeignClient.tagOrder(tagOrderReq);
    }

    public void negotiateTagOrder(PlcNotaryInfo plcNotaryInfo) {
        PlcNegotiateRepayment plcNegotiateRepayment = negotiateRepaymentMapper.selectByNotaryNegotiateNo(plcNotaryInfo.getBusinessNo());
        if (!Objects.isNull(plcNegotiateRepayment)) {
            if (plcNegotiateRepayment.getStatus().equals(NegotiateRepaymentStatus.NEGOTIATE_SUCCESS.getCode())) {
                //结案
                if (plcNotaryInfo.getStatus().equals(cn.caijiajia.aresplus.dto.enums.NotaryStatusEnum.CASE_CLOSED.getCode())) {
                    TagOrderReq tagOrderReq = new TagOrderReq();
                    tagOrderReq.setOrderNo(plcNegotiateRepayment.getOrderNo());
                    tagOrderReq.setTagDate(new Date());
                    tagOrderReq.setTagType(TagTypeEnum.FPN_NEGOTIATE_REVERT);
                    tagOrderReq.setBizSerial(UUID.randomUUID().toString());
                    try {
                        markTagFeignClient.tagOrder(tagOrderReq);
                    } catch (Exception e) {
                        log.warn("赋强公证协商还款撤销标异常", e);
                    }
                }
            }
        }
    }

    public void tagOrder(PlcNotaryInfo plcNotaryInfo) {
        log.info("减免结案打标开始plcNotaryInfo:{}", JSON.toJSONString(plcNotaryInfo));
        PlcReductionOrder reductionOrder = reductionOrderMapper.selectByNotaryNo(plcNotaryInfo.getBusinessNo());
        if (!Objects.isNull(reductionOrder)) {
            log.info("减免结案打标开始reductionOrder:{}", JSON.toJSONString(reductionOrder));
            PlcReductionApply plcReductionApply = reductionApplyMapper.selectByPrimaryKey(reductionOrder.getApplyId());
            if (!Objects.isNull(plcReductionApply)) {
                //减免成功 部分成功打标
                if (plcReductionApply.getStatus().equals(ReductionStatusEnum.SUCCESS.getCode()) || plcReductionApply.getStatus().equals(ReductionStatusEnum.PART_SUCCESS.getCode())) {
                    //结案
                    if (plcNotaryInfo.getStatus().equals(cn.caijiajia.aresplus.dto.enums.NotaryStatusEnum.CASE_CLOSED.getCode())) {
                        TagOrderReq tagOrderReq = new TagOrderReq();
                        tagOrderReq.setOrderNo(reductionOrder.getOrderNo());
                        tagOrderReq.setTagDate(new Date());
                        tagOrderReq.setTagType(TagTypeEnum.FPN_ADJUST_REVERT);
                        tagOrderReq.setBizSerial(UUID.randomUUID().toString());
                        try {
                            markTagFeignClient.tagOrder(tagOrderReq);
                        } catch (Exception e) {
                            log.warn("赋强公证调整撤销标异常", e);
                        }
                    }
                }
            }
        }
    }

}
