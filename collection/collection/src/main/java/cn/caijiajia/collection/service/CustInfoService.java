package cn.caijiajia.collection.service;

import cn.caijiajia.accountingoperation.common.bo.manualdeduction.OrderInfoBo;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.RepaymentTrialReq;
import cn.caijiajia.accountingoperation.common.resp.BaseResponse;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.RepaymentTrialResp;
import cn.caijiajia.collection.amque.domain.*;
import cn.caijiajia.collection.amque.mapper.*;
import cn.caijiajia.collection.bo.RepaymentInfoResultBo;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.common.resp.olei.ComplainInfoResp;
import cn.caijiajia.collection.common.resp.olei.CustomerInfoResp;
import cn.caijiajia.collection.common.utils.PriceFormatUtils;
import cn.caijiajia.collection.datahub.domain.OutsourceCheckRepayByurl;
import cn.caijiajia.collection.datahub.domain.OutsourceCheckRepayByurlExample;
import cn.caijiajia.collection.datahub.domain.OutsourcePrcSourceCus;
import cn.caijiajia.collection.datahub.domain.OutsourcePrcSourceCusExample;
import cn.caijiajia.collection.datahub.mapper.OutsourceCheckRepayByurlMapper;
import cn.caijiajia.collection.datahub.mapper.OutsourcePrcSourceCusMapper;
import cn.caijiajia.collection.delegator.AccountingoperationFeignDelegator;
import cn.caijiajia.collection.delegator.FeignClientDelegator;
import cn.caijiajia.collection.delegator.LoanDelegator;
import cn.caijiajia.collection.domain.ComplainContent;
import cn.caijiajia.collection.form.ArrearsCalculationVo;
import cn.caijiajia.collection.form.StagePlanVo;
import cn.caijiajia.collection.mapper.ComplainContentMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Auther: changyong
 * @Date: 2018/8/14 下午6:09
 * @Description: 客户信息服务
 */
@Component
@Slf4j
public class CustInfoService {

    @Autowired
    private MtCustInfoMapper mtCustInfoMapper;

    @Autowired
    OutsourcePrcSourceCusMapper outsourcePrcSourceCusMapper;

    @Autowired
    TOutSourceBatchMapper tOutSourceBatchMapper;


    @Autowired
    private TCustomerPhoneInfoMapper tCustomerPhoneInfoMapper;

    @Autowired
    private TCustomerMapper tCustomerMapper;

    @Autowired
    private TCustomerInfoExtMapper tCustomerInfoExtMapper;

    @Autowired
    private OutsourceCheckRepayByurlMapper outsourceCheckRepayByurlMapper;

    @Autowired
    private LoanDelegator loanFeignDelegator;

    @Autowired
    private AccountingoperationFeignDelegator accountingoperationFeignDelegator;

    @Autowired
    private ComplainContentMapper complainContentMapper;

    public static final String TRIAL_BUSINESS_TYPE = "STAGE_PLAN";
    public static final String TRIAL_CALL_TYPE = "REST";

    /**
     *
     * @param cusNo
     * @param companyName
     * @return 根据客户号查询客户综合信息
     */
    public CustomerInfoResp getCusInfo(String cusNo, String companyName) {

        checkForm(cusNo, companyName);

        // 1、当格式正确后，通过输入的客户号，查询到用户的uid（简称为a）；
        CustomerInfoResp resp = getCustByCusNo(cusNo);

        // 2、将 a 与数据表A中的uid进行匹配，查询出公司名称和委案状态；
        getOutsourcePrcByUid(resp.getUid(), companyName);

        // 3、若公司名称与该账号所属公司相同，且委案状态为：委案中， 返回用户相关信息数据。
        return resp;
    }

    /**
     *
     * @param cusNo
     * @param companyName
     * @return 客户还款交易信息查询
     */
    public String getRepaymentInfo(String cusNo, String companyName) {

        checkForm(cusNo, companyName);

        // 1、当格式正确后，通过输入的客户号，查询到用户的uid（简称为a）；
        Map<String, String> customerInfo = getCustomerInfo(cusNo);
        String uid = customerInfo.get("uid");

        // 2、将 a 与数据表A中的uid进行匹配，查询出公司名称和委案状态；
        OutsourcePrcSourceCus outsourcePrcSourceCus = getOutsourcePrcByUid(uid, companyName);

        // 3、若公司名称与该账号所属公司相同，且委案状态为：委案中， 返回用户相关信息数据，根据委案开始和结束时间查询该时间段交易
        return getRepaymentInfo(outsourcePrcSourceCus, uid);
    }

    /**
     * 获得客户uid和姓名
     *
     * @param cusNo 客户号
     */
    private Map<String, String> getCustomerInfo(String cusNo) {
        // 获取用户uid start
        TCustomerExample tCustomerExample = new TCustomerExample();
        tCustomerExample.createCriteria().andCustomerCodeEqualTo(cusNo);
        List<TCustomer> tCustomers = tCustomerMapper.selectByExample(tCustomerExample);

        if (CollectionUtils.isEmpty(tCustomers)) {
            throw new CjjClientException(ErrorResponseConstants.OUT_SOURCE_SEARCH_CUS_INFO_CODE, "请输入正确的客户号信息");
        }

        TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
        tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomers.get(0).getId());

        List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
        // 获取用户uid end
        if (CollectionUtils.isEmpty(tCustomerInfoExts)) {
            throw new CjjClientException(ErrorResponseConstants.OUT_SOURCE_SEARCH_CUS_INFO_CODE, "请输入正确的客户号信息");
        }

        Map<String, String> customerMap = Maps.newHashMap();
        customerMap.put("uid", tCustomerInfoExts.get(0).getUid());
        customerMap.put("custName", tCustomers.get(0).getName());
        return customerMap;
    }


    private CustomerInfoResp getCustByCusNo(String cusNo) {

        Map<String, String> customerInfo = this.getCustomerInfo(cusNo);

        MtCustInfoExample example = new MtCustInfoExample();
        example.createCriteria().andCustNoEqualTo(cusNo);
        example.setOrderByClause("id desc");

        List<MtCustInfo> mtCustInfos = mtCustInfoMapper.selectByExample(example);

        // 默认返回给用户金额为0
        String dateStr = DateUtils.convert2Str(new Date());

        String uid = customerInfo.get("uid");
        String custName = customerInfo.get("custName");

        CustomerInfoResp resp = CustomerInfoResp.builder()
                .uid(uid)
                .custName(custName)
                .custNo(cusNo)
                .build();

        // 客户有当天的催收信息，就返回当天的，没有使用默认0
        for (MtCustInfo custInfo : mtCustInfos) {
            String batchNo = custInfo.getBatchNo().substring(0, 8);

            // 找出前8位是今天日期，就返回该客户信息，没有就抛出异常
            if (dateStr.equals(batchNo)) {

                // 手续费、担保费、违约金、罚息
                // 查询逾期订单信息
                StageOrdersResp stageOrdersResp = FeignClientDelegator.doDelegate(
                        () -> loanFeignDelegator.getOrdersInfo(uid,
                                true, com.google.common.collect.Lists.newArrayList("LENDING", "EXCEED"), null, null),
                        "查询客户订单信息",
                        "collection:getOrdersInfo:connectTimeout",
                        "collection:getOrdersInfo:readTimeout"
                );

                if (stageOrdersResp == null || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
                    continue;
                }

                List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
                ArrayList<String> busList = com.google.common.collect.Lists.newArrayList("TT_CASH", "TRAFFIC_TRANSFER", "FOCUS_LOAN_CORE", "JXD", "JXD_API");

                int totalLoanAmount = 0; // 逾期及未来金额(未来金额代表仍在还款中状态的订单未还金额)
                int debtSum = 0; //  当前逾期金额
                int fee = 0; // 手续费
                int warrantyFee = 0; // 担保费
                int lateFee = 0; // 违约金
                int interest = 0; // 罚息
                for (OrdersInfo ordersInfo : ordersInfoList) {
                    if (busList.contains(ordersInfo.getBusinessType())) {
                        continue;
                    }

                    if (!"EXCEED".equals(ordersInfo.getLendStatus())
                            && !"LENDING".equals(ordersInfo.getLendStatus())) {
                        continue;
                    }

                    List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
                    if (CollectionUtils.isEmpty(planInfoList)) {
                        continue;
                    }

                    for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                        // 判断
                        switch (planInfo.getLendStatus()) {
                            // 第三方支付代扣中及还款中状态代表分期未还
                            case "THIRD_PAYING": // 第三方支付代扣中
                            case "LENDING": // 还款中
                                // 逾期状态不为M0,则代表该分期逾期
                                if (!"M0".equals(planInfo.getExceedStatus())) {
                                    debtSum += (planInfo.getLeftAmount() != null ? planInfo.getLeftAmount() : 0);
                                }

                                totalLoanAmount += (planInfo.getLeftAmount() != null ? planInfo.getLeftAmount() : 0);
                                fee += (planInfo.getLeftFee() != null ? planInfo.getLeftFee() : 0);
                                warrantyFee += (planInfo.getLeftWarrantyFee() != null ? planInfo.getLeftWarrantyFee() : 0);
                                lateFee += (planInfo.getLeftLateFee() != null ? planInfo.getLeftLateFee() : 0);
                                interest += (planInfo.getLeftInterest() != null ? planInfo.getLeftInterest() : 0);
                                break;
                            default:
                                break;

                        }
                    }
                }

                resp.setTotalLoanAmount(PriceFormatUtils.getStringFormatValue(totalLoanAmount, true));
                resp.setDebtSum(PriceFormatUtils.getStringFormatValue(debtSum, true));
                resp.setFee(PriceFormatUtils.getStringFormatValue(fee, true));
                resp.setWarrantyFee(PriceFormatUtils.getStringFormatValue(warrantyFee, true));
                resp.setLateFee(PriceFormatUtils.getStringFormatValue(lateFee, true));
                resp.setInterest(PriceFormatUtils.getStringFormatValue(interest, true));

                return resp;
            }
        }

        return resp;
    }

    private OutsourcePrcSourceCus getOutsourcePrcByUid (String uid, String companyName) {
        OutsourcePrcSourceCusExample example = new OutsourcePrcSourceCusExample();
        example.createCriteria().andUidEqualTo(uid)
                .andUnitNameEqualTo(companyName);
        example.setOrderByClause("id desc");
        List<OutsourcePrcSourceCus> outsourcePrcSourceCuses = outsourcePrcSourceCusMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(outsourcePrcSourceCuses)) {
            throw new CjjClientException(ErrorResponseConstants.OUT_SOURCE_SEARCH_CUS_INFO_CODE, "【警告】请查询贵司委派内的客户信息，如若多次查询其他用户信息，将收回贵司的查询权限！");
        }

        // 批次状态不是470
        TOutSourceBatch tOutSourceBatch = tOutSourceBatchMapper.selectByPrimaryKey(Long.parseLong(outsourcePrcSourceCuses.get(0).getBatchId()));
        if (tOutSourceBatch != null
                && Long.compare(tOutSourceBatch.getStatus(), 470) != 0) {
            throw new CjjClientException(ErrorResponseConstants.OUT_SOURCE_SEARCH_CUS_INFO_CODE, "该客户委案期已过，用户已被收回，谢谢；");
        }

        // 查出的客户状态不在该状态中，抛出异常
        List<String> statusDescList = Lists.newArrayList();
        statusDescList.add("委外中");
        statusDescList.add("出催");
        statusDescList.add("留案");

        if (!statusDescList.contains(outsourcePrcSourceCuses.get(0).getStatusDesc())) {
            throw new CjjClientException(ErrorResponseConstants.OUT_SOURCE_SEARCH_CUS_INFO_CODE, "该客户委案期已过，用户已被收回，谢谢；");
        }

        return outsourcePrcSourceCuses.get(0);
    }

    private String getRepaymentInfo(OutsourcePrcSourceCus outsourcePrcSourceCus, String uid) {
        List<RepaymentInfoResultBo> repaymentInfoResultBos = Lists.newArrayList();
        OutsourceCheckRepayByurlExample example = new OutsourceCheckRepayByurlExample();
        example.createCriteria()
                .andUidEqualTo(uid)
                .andRepDteBetween(
                        DateUtils.convert2Str(outsourcePrcSourceCus.getStrDte(), DateUtils.YMDHMS2),
                        DateUtils.convert2Str(outsourcePrcSourceCus.getEndDte(), DateUtils.YMDHMS2));
        List<OutsourceCheckRepayByurl> outsourceCheckRepayByurls = outsourceCheckRepayByurlMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(outsourceCheckRepayByurls)) {
            outsourceCheckRepayByurls = Lists.newArrayList();
        }

        for (OutsourceCheckRepayByurl o : outsourceCheckRepayByurls) {
            RepaymentInfoResultBo repaymentInfoResultBo =
                     RepaymentInfoResultBo
                             .builder()
                             .principle(o.getAllPayAmt().setScale(2,BigDecimal.ROUND_HALF_UP).doubleValue() + "")
                             .updatedAt(o.getRepDte())
                             .deductType("主动还款")
                             .result("还款成功")
                             .thirdPartyResult("交易成功")
                             .ordNo(o.getOrdNo())
                             .stgPlnNo(o.getStgPlnNo())
                             .createdAt(o.getRepDte())
                             .build();
            repaymentInfoResultBos.add(repaymentInfoResultBo);
        }

        return JSONObject.toJSONString(repaymentInfoResultBos);
    }

    private void checkForm(String cusNo, String companyName) {
        if (StringUtils.isBlank(cusNo)) {
            throw new CjjClientException(ErrorResponseConstants.OUT_SOURCE_SEARCH_CUS_INFO_CODE, "请输入客户号");
        }

        if (StringUtils.isBlank(companyName)) {
            throw new CjjClientException(ErrorResponseConstants.OUT_SOURCE_SEARCH_CUS_INFO_CODE, "公司名称异常");
        }
    }


    /**
     * 获取剩余还款信息
     */
    public List<ArrearsCalculationVo> getArrearsInfo(String cusNo, String companyName) {
        checkForm(cusNo, companyName);
        // 1、当格式正确后，通过输入的客户号，查询到用户的uid（简称为a）；
        Map<String, String> customerInfo = getCustomerInfo(cusNo);
        String uid = customerInfo.get("uid");

        // 2、将 a 与数据表A中的uid进行匹配，查询出公司名称和委案状态；
        OutsourcePrcSourceCus outsourcePrcSourceCus = getOutsourcePrcByUid(uid, companyName);

        RepaymentTrialReq trialReq = RepaymentTrialReq.builder()
                .businessType(TRIAL_BUSINESS_TYPE)
                .calType(TRIAL_CALL_TYPE)
                .customerNo(cusNo)
                .trialDate(DateUtils.convert2Str(new Date(), DateUtils.YMD2))
                .build();

        BaseResponse response;
        try {
            response = FeignClientDelegator.doDelegate(
                    () -> accountingoperationFeignDelegator.repaymentTrial(trialReq),
                    "查询客户剩余还款试算信息",
                    "collection:getArrearsInfo:connectTimeout",
                    "collection:getArrearsInfo:readTimeout"
            );
        } catch (Exception e) {
            log.warn("调用剩余还款试算接口异常, 客户号：{}", cusNo, e);
            throw new CjjClientException(1001, "未查询到该用户剩余还款试算信息");
        }

        List<ArrearsCalculationVo> arrearsCalculationVos = Lists.newArrayList();

        if (response != null && response.getData() != null) {
            try {
                RepaymentTrialResp repaymentTrialResp = JSON.parseObject(
                        response.getData().get("repaymentTrialResult").toString(), RepaymentTrialResp.class);
                if (repaymentTrialResp != null) {
                    List<OrderInfoBo> orderInfoList = repaymentTrialResp.getOrderInfoList();
                    arrearsCalculationVos = orderInfoList.stream()
                            .map(each -> ArrearsCalculationVo.builder()
                                    .orderNo(each.getOrderNo())
                                    .exceedStatus(each.getExceedStatus())
                                    .amount(new BigDecimal(each.getLeftAmount()).divide(new BigDecimal(100)).setScale(2).toString())
                                    .stagePlanList(each.getPlanInfoList().stream()
                                            .map(planInfo -> StagePlanVo.builder()
                                                    .stagePlanNo(planInfo.getStagePlanNo())
                                                    .exceedStatus(planInfo.getExceedStatus())
                                                    .repaymentDate(DateUtils.convert2Str(planInfo.getRepaymentDate(), DateUtils.YMD2))
                                                    .amount(new BigDecimal(planInfo.getLeftAmount()).divide(new BigDecimal(100)).setScale(2).toString())
                                                    .build())
                                            .collect(Collectors.toList()))
                                    .build())
                            .collect(Collectors.toList());
                }
            } catch (Exception e) {
                log.warn("解析客户剩余还款试算信息异常, 客户号：{}", cusNo, e);
                return Lists.newArrayList();
            }

        }

        return arrearsCalculationVos;
    }


    /**
     * 获取客户抱怨信息明细
     *
     * @param cusNo  客户号
     */
    public List<ComplainInfoResp> getComplainInfo(String cusNo, String companyName) {

        checkForm(cusNo, companyName);

        // 1、当格式正确后，通过输入的客户号，查询到用户的uid（简称为a）；
        Map<String, String> customerInfo = getCustomerInfo(cusNo);
        String uid = customerInfo.get("uid");

        // 2、将 a 与数据表A中的uid进行匹配，查询出公司名称和委案状态；
        getOutsourcePrcByUid(uid, companyName);

        Condition<ComplainContent> contentCondition = new Condition<>(ComplainContent.class);
        contentCondition.and().andEqual(ComplainContent::getCusNo, cusNo);

        Hints hints = new Hints();
        hints.ignoreNullValue(true);

        List<ComplainContent> contentList = complainContentMapper.findAllByConditionHints(contentCondition, hints);
        if (CollectionUtils.isEmpty(contentList)) {
            return Lists.newArrayList();
        }

        return contentList.stream()
                .map(complainContent -> ComplainInfoResp.builder()
                        .id(complainContent.getId())
                        .oprTim(complainContent.getOprTim() != null ? complainContent.getOprTim().getTime() : null)
                        .cldNum(complainContent.getCldNum())
                        .cttNam(complainContent.getCttNam())
                        .cttRtl(complainContent.getCttRtl())
                        .rmk(complainContent.getRmk())
                        .rmkTyp(complainContent.getRmkTyp())
                        .build())
                .collect(Collectors.toList());
    }
}
