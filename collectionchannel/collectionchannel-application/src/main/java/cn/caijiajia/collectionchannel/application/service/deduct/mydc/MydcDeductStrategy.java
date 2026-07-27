package cn.caijiajia.collectionchannel.application.service.deduct.mydc;

import cn.caijiajia.channelcore.feignclient.ChannelQuerGuaranteePlansFeignClient;
import cn.caijiajia.channelcore.req.GuaranteeDeductSubmitRequest;
import cn.caijiajia.channelcore.resp.GuaranteeDeductSubmitResponse;
import cn.caijiajia.collectionchannel.application.converter.SingleManualDeductConverter;
import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiKey;
import cn.caijiajia.collectionchannel.application.service.deduct.DeductStrategy;
import cn.caijiajia.collectionchannel.application.util.ExceptionUtil;
import cn.caijiajia.collectionchannel.application.util.MydcUtil;
import cn.caijiajia.collectionchannel.domain.deduct.SingleManualDeduct;
import cn.caijiajia.collectionchannel.dto.constant.deduct.DeductResponseCode;
import cn.caijiajia.collectionchannel.dto.req.deduct.*;
import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import cn.caijiajia.collectionchannel.dto.resp.deduct.*;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantDeductApplyDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantPersonalDAO;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.infrastructure.po.TenantDeductApplyExample;
import cn.caijiajia.collectionchannel.infrastructure.po.TenantPersonal;
import cn.caijiajia.collectionchannel.infrastructure.util.DateUtils;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 蚂蚁贷超扣款
 *
 */
@Service
public class MydcDeductStrategy extends DeductStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private TenantPersonalDAO tenantPersonalDAO;

    @Resource
    private SingleManualDeductConverter singleManualDeductConverter;

    @Resource
    private MydcDeductService mydcDeductService;

    @Resource
    private ChannelQuerGuaranteePlansFeignClient channelQuerGuaranteePlansFeignClient;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.MYDC;
    }

    @Resource
    private TenantDeductApplyDAO tenantDeductApplyDAO;

    @Override
    public DeductSingleManualFrontDataResp getDeductManualSingleFrontData(DeductSingleManualFrontDataReq req) {
        return null;
    }

    @Override
    public DeductSingleManualTrialResp deductTrialBySingleManual(DeductSingleManualTrialReq req) {
        return null;
    }

    @HttpClientApiConfig(key = HttpClientApiKey.MYDC_DEDUCT_SUBMIT)
    @Override
    public DeductSingleManualResp deductBySingleManual(DeductSingleManualReq req) {
        String uid = req.getUid();
        Integer deductNumberLimit = req.getDeductNumberLimit();
        String tenantCode = req.getTenantCode();
        // 获取并校验客户剩余扣款次数
        this.getAndCheckDeductCount(deductNumberLimit, uid, tenantCode);

        SingleManualDeduct singleManualDeduct = this.buildSingleManualDeduct(req);
        mydcDeductService.addDeductApplyRecord(singleManualDeduct);
        GuaranteeDeductSubmitResponse guaranteeDeductSubmitResponse;
        try {
            guaranteeDeductSubmitResponse = guaranteeDeductSubmit(singleManualDeduct);
        } catch (Exception e) {
            logger.warn("deduct error", e);
            mydcDeductService.updateDeductApplyFailure(singleManualDeduct.getDeductNo(), e.getMessage());

            throw e;
        }

        updateDeductApplyRecord(guaranteeDeductSubmitResponse, singleManualDeduct.getDeductNo());
        return DeductSingleManualResp.success(new DeductSingleManualResp());
    }

    /**
     * 获取并校验客户剩余扣款次数
     *
     * @param deductNumberLimit 扣款次数限制
     * @param uid               uid
     * @param tenantCode        租户Code
     * @return int 客户剩余扣款次数
     */
    private int getAndCheckDeductCount(Integer deductNumberLimit, String uid, String tenantCode) {
        // 校验扣款次数
        if (null == deductNumberLimit) {
            throw new CjjClientException(DeductResponseCode.DEDUCT_NUMBER_LIMIT.getCode(), DeductResponseCode.DEDUCT_NUMBER_LIMIT.getMsg());
        }
        // 获取扣款记录次数
        int deductNum = this.getDeductCount(uid, tenantCode);
        // 客户剩余扣款次数
        int deductLimitLeftCount = Math.max(deductNumberLimit - deductNum, 0);
        // 校验扣款次数
        if (deductLimitLeftCount == 0) {
            throw new CjjClientException(DeductResponseCode.DEDUCT_NUMBER_LIMIT.getCode(), DeductResponseCode.DEDUCT_NUMBER_LIMIT.getMsg());
        }
        return deductLimitLeftCount;
    }

    /**
     * 获取扣款记录次数
     *
     * @param uid        uid
     * @param tenantCode 租户Code
     * @return int
     */
    private int getDeductCount(String uid, String tenantCode) {
        TenantDeductApplyExample tenantDeductApplyExample = new TenantDeductApplyExample();
        Date date = new Date();
        tenantDeductApplyExample.createCriteria().andUidEqualTo(uid)
                .andDeductDateBetween(DateUtils.getTimeAtStartOfDay(date), DateUtils.getTimeAtEndOfDay(date))
                .andTenantCodeEqualTo(tenantCode);
        return tenantDeductApplyDAO.countByExample(tenantDeductApplyExample);
    }

    /**
     * 构建人工扣款所需参数
     *
     * @param req req
     * @return SingleManualDeduct
     */
    private SingleManualDeduct buildSingleManualDeduct(DeductSingleManualReq req) {
        String uid = req.getUid();

        TenantPersonal tenantPersonal = tenantPersonalDAO.selectChannelInfoByTenantCodeAndUid(super.getTenantCode(), uid);
        if (tenantPersonal == null || StringUtils.isBlank(tenantPersonal.getChannelUid())) {
            throw new CjjClientException(BaseResp.ResponseCode.CHANNEL_CUST_NO_ERROR.getCode(), BaseResp.ResponseCode.CHANNEL_CUST_NO_ERROR.getMsg());
        }

        SingleManualDeduct singleManualDeduct = singleManualDeductConverter.of(req);
        singleManualDeduct.setDeductNo(MydcUtil.getDeductNo());
        singleManualDeduct.setChannelUid(tenantPersonal.getChannelUid());
        singleManualDeduct.setChannelCustNo(tenantPersonal.getChannelCustNo());

        return singleManualDeduct;
    }

    /**
     * guaranteeDeductSubmit
     *
     * @param singleManualDeduct singleManualDeduct
     * @return GuaranteeDeductSubmitResponse
     */
    public GuaranteeDeductSubmitResponse guaranteeDeductSubmit(SingleManualDeduct singleManualDeduct) {
        GuaranteeDeductSubmitRequest guaranteeDeductSubmitRequest = new GuaranteeDeductSubmitRequest();
        guaranteeDeductSubmitRequest.setUid(singleManualDeduct.getChannelUid());
        guaranteeDeductSubmitRequest.setChannel(MydcUtil.ZHX_CHANNEL);
        guaranteeDeductSubmitRequest.setDeductSerial(singleManualDeduct.getDeductNo());

        GuaranteeDeductSubmitResponse guaranteeDeductSubmitResponse = null;
        try {
            guaranteeDeductSubmitResponse = channelQuerGuaranteePlansFeignClient.guaranteeDeductSubmit(guaranteeDeductSubmitRequest);
        } catch (CjjException | HttpClientException e) {
            ExceptionUtil.dealTimeOutException(e);
            throw e;
        }

        return guaranteeDeductSubmitResponse;
    }

    /**
     * 更新扣款申请流水
     *
     * @param resp     resp
     * @param deductNo 扣款流水号
     */
    private void updateDeductApplyRecord(GuaranteeDeductSubmitResponse resp, String deductNo) {
        if (resp == null) {
            logger.info("resp is null,deductNo:{}", deductNo);
            mydcDeductService.updateDeductApplyFailure(deductNo, DeductResponseCode.DEDUCT_ERROR.getMsg());
            throw new CjjClientException(DeductResponseCode.DEDUCT_ERROR.getCode(), DeductResponseCode.DEDUCT_ERROR.getMsg());
        }

        int respCode = resp.getCode();
        String respMsg = resp.getMsg();
        String submitStatus = resp.getSubmitStatus();
        if (respCode != 200) {
            logger.info("respCode: {}, deductNo:{}", respCode, deductNo);
            mydcDeductService.updateDeductApplyFailure(deductNo, respMsg);
            throw new CjjClientException(DeductResponseCode.DEDUCT_ERROR.getCode(), DeductResponseCode.DEDUCT_ERROR.getMsg());
        }

        // 提交状态：S-提交成功，F-提交失败
        if (!"S".equals(submitStatus)) {
            String deductResult = StringUtils.isNotBlank(respMsg) ? respMsg : "提交失败";
             mydcDeductService.updateDeductApplyFailure(deductNo, deductResult);
            throw new CjjClientException(DeductResponseCode.DEDUCT_ERROR.getCode(), DeductResponseCode.DEDUCT_ERROR.getMsg());
        } else {
            mydcDeductService.updateDeductApplySuccess(deductNo);
        }
    }

    @Override
    public DeductRecordListResp getDeductRecordList(DeductRecordListReq req) {
        return null;
    }

    @Override
    public DeductResultResp getDeductResult(DeductResultReq req) {
        return null;
    }
}