package cn.caijiajia.collectionchannel.application.service.repay.mydc;

import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiKey;
import cn.caijiajia.collectionchannel.application.service.repay.RepayStrategy;
import cn.caijiajia.collectionchannel.application.util.INameConvertEnumUtils;
import cn.caijiajia.collectionchannel.dto.req.repay.DeductBillReq;
import cn.caijiajia.collectionchannel.dto.req.repay.RepayPageReq;
import cn.caijiajia.collectionchannel.dto.resp.repay.DeductBillResp;
import cn.caijiajia.collectionchannel.dto.resp.repay.RepayPageResp;
import cn.caijiajia.collectionchannel.dto.vo.Repay.DeductBillInfoVo;
import cn.caijiajia.collectionchannel.dto.vo.Repay.RepayVO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantPersonalDAO;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.infrastructure.util.BigDecimalUtils;
import cn.caijiajia.feignclient.api.RepayManageApiFeignclient;
import cn.caijiajia.repayengine.common.api.req.RepayRecordReq;
import cn.caijiajia.repayengine.common.api.resp.RepayRecordResp;
import cn.caijiajia.repayengine.common.api.vo.RepayRecordVo;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.google.common.base.Joiner;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 还款-蚂蚁贷超
 *
 */
@Service
public class MydcRepayStrategy extends RepayStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private RepayManageApiFeignclient repayManageApiFeignclient;

    @Resource
    private TenantPersonalDAO tenantPersonalDAO;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.MYDC;
    }

    @HttpClientApiConfig(key = HttpClientApiKey.MYDC_QUERY_REPAY_RECORD)
    @Override
    public RepayPageResp getRepayList(RepayPageReq repayPageReq) {
        String uid = repayPageReq.getUid();
        String orderNo = repayPageReq.getOrderNo();
        Date repayStartTime = repayPageReq.getRepayStartTime();
        Date repayEndTime = repayPageReq.getRepayEndTime();
        RepayPageResp repayPageResp = RepayPageResp.success(new RepayPageResp());
        Integer pageNum = repayPageReq.getPageNum();
        Integer pageSize = repayPageReq.getPageSize();
        String channelUid = tenantPersonalDAO.selectChannelUidByTenantCodeAndUid(super.getTenantCode(), uid);
        if (StringUtils.isBlank(channelUid)) {
            logger.info("channelUid is blank,uid:{}", uid);
            repayPageResp.initEmptyPage();
            return repayPageResp;
        }
        RepayRecordReq repayRecordReq = new RepayRecordReq();
        repayRecordReq.setUid(channelUid);
        if (!CollectionUtils.isEmpty(repayPageReq.getRepayStatusList())) {
            repayRecordReq.setRepayStatus(Optional.ofNullable(repayPageReq.getRepayStatusList()).orElse(Collections.emptyList())
                    .stream().map(status -> EnumUtils.getEnum(RepayStatus.class, status)).filter(Objects::nonNull).collect(Collectors.toList()));
        }
        repayRecordReq.setStageOrderNo(orderNo);
        repayRecordReq.setPageNum(pageNum);
        repayRecordReq.setPageSize(pageSize);
        repayRecordReq.setTimeStart(repayStartTime);
        repayRecordReq.setTimeEnd(repayEndTime);
        RepayRecordResp repayRecordResp = getRepayRecord(repayRecordReq, uid);
        if (repayRecordResp == null) {
            logger.info("repayRecordResp is null,uid:{}", uid);
            repayPageResp.initEmptyPage();
            return repayPageResp;
        }
        List<RepayRecordVo> repayRecordVoList = repayRecordResp.getRepayRecordVoList();
        if (CollectionUtils.isEmpty(repayRecordVoList)) {
            logger.info("repayRecordVoList is empty,uid:{}", uid);
            repayPageResp.initEmptyPage();
            return repayPageResp;
        }
        repayPageResp.setTotal(repayRecordResp.getRecordCount());
        repayPageResp.setPageNum(pageNum);
        repayPageResp.setPageSize(pageSize);
        repayPageResp.setData(repayRecordVoList.stream().map(this::assembleRepay).collect(Collectors.toList()));
        return repayPageResp;
    }

    /**
     * 组装还款交易流水
     *
     * @param repayRecordVo repayRecordVo
     * @return RepayVO
     */
    private RepayVO assembleRepay(RepayRecordVo repayRecordVo) {
        RepayVO repayVO = new RepayVO();
        repayVO.setLoanNo(Joiner.on(",").join(repayRecordVo.getStageOrderNos()));
        repayVO.setCreateAt(repayRecordVo.getCreateAt());
        repayVO.setUpdateAt(repayRecordVo.getUpdateAt());
        repayVO.setRepayAmount(BigDecimalUtils.transformRmb(repayRecordVo.getRepayAmount()));
        repayVO.setRepaySuccessAmount(BigDecimalUtils.transformRmb(repayRecordVo.getRepaySuccessAmount()));
        repayVO.setRepayFailureAmount(BigDecimalUtils.transformRmb(repayRecordVo.getRepayFailureAmount()));
        repayVO.setRepayStatus(EnumUtils.getEnum(RepayStatus.class, repayRecordVo.getRepayStatus()).getCaption());
        repayVO.setStatusDesc(repayRecordVo.getStatusDesc());
        Optional.ofNullable(INameConvertEnumUtils.convertToEnum(RepayWay.class, repayRecordVo.getRepayWay()))
                .ifPresent(repayWay -> repayVO.setRepayWay(repayWay.getCaption()));
        repayVO.setRepayApplyNo(repayRecordVo.getRepayApplyNo());
        return repayVO;
    }

    @HttpClientApiConfig(key = HttpClientApiKey.MYDC_QUERY_REPAY_RECORD)
    @Override
    public DeductBillResp getDeductBill(DeductBillReq deductBillReq) {
        DeductBillResp deductBillResp = DeductBillResp.success(new DeductBillResp());
        if (StringUtils.isBlank(deductBillReq.getRepayApplyNo())) {
            deductBillResp.initEmptyPage();
            return deductBillResp;
        }
        // 查询

        RepayRecordReq repayRecordReq = new RepayRecordReq();
        repayRecordReq.setBizSerial(deductBillReq.getRepayApplyNo());
        repayRecordReq.setPageNum(deductBillReq.getPageNum());
        repayRecordReq.setPageSize(deductBillReq.getPageSize());
        repayRecordReq.setTimeStart(deductBillReq.getTimeStart());
        repayRecordReq.setTimeEnd(deductBillReq.getTimeEnd());
        RepayRecordResp repayRecordResp = getRepayRecord(repayRecordReq, null);
        if (repayRecordResp == null) {
            logger.info("repayRecordResp is null, req:{}", repayRecordReq);
            deductBillResp.initEmptyPage();
            return deductBillResp;
        }
        List<RepayRecordVo> repayRecordVoList = repayRecordResp.getRepayRecordVoList();
        if (CollectionUtils.isEmpty(repayRecordVoList)) {
            logger.info("repayRecordVoList is empty, repayApplyNo:{}", deductBillReq.getRepayApplyNo());
            deductBillResp.initEmptyPage();
            return deductBillResp;
        }

        List<DeductBillInfoVo> list = new ArrayList<>();
        repayRecordVoList.stream().filter(repayRecordVo -> deductBillReq.getRepayApplyNo().equals(repayRecordVo.getRepayApplyNo())).findFirst()
                .ifPresent(repayRecordVo -> {
                    DeductBillInfoVo deductBillInfoVo = new DeductBillInfoVo();
                    deductBillInfoVo.setStageOrderNoList(Joiner.on(",").join(repayRecordVo.getStageOrderNos()));
                    deductBillInfoVo.setRealDeductAmount(BigDecimalUtils.transformRmb(repayRecordVo.getRepaySuccessAmount()));
                    deductBillInfoVo.setDeductAmount(BigDecimalUtils.transformRmb(repayRecordVo.getRepayAmount()));
                    deductBillInfoVo.setDeductStatus(repayRecordVo.getStatusDesc());
                    list.add(deductBillInfoVo);
        });

        deductBillResp.setPageNum(repayRecordResp.getPage());
        deductBillResp.setPageSize(repayRecordResp.getPageSize());
        deductBillResp.setTotal((long) list.size());
        deductBillResp.setData(list);
        return deductBillResp;
    }

    private RepayRecordResp getRepayRecord(RepayRecordReq repayRecordReq, String uid) {
        RepayRecordResp repayRecordResp = null;
        try {
            repayRecordResp = repayManageApiFeignclient.queryRepayRecord(repayRecordReq);
        } catch (Exception e) {
            logger.error("error, req:{}, uid:{}", repayRecordReq, uid, e);
        }
        return repayRecordResp;
    }
}
