package cn.caijiajia.aresplus.application.service.negotiate;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.converter.negotiate.NegotiateRepaymentConverter;
import cn.caijiajia.aresplus.application.service.caseinfo.CardService;
import cn.caijiajia.aresplus.application.service.loan.LoanService;
import cn.caijiajia.aresplus.application.service.person.PersonService;
import cn.caijiajia.aresplus.application.utils.*;
import cn.caijiajia.aresplus.domain.bo.config.NegotiateConfig;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.negotiate.ContractSignStatus;
import cn.caijiajia.aresplus.dto.req.negotiate.NegotiateRepaymentContractInfoReq;
import cn.caijiajia.aresplus.dto.req.negotiate.NegotiateRepaymentContractListReq;
import cn.caijiajia.aresplus.dto.req.negotiate.NegotiateRepaymentContractSignReq;
import cn.caijiajia.aresplus.dto.req.negotiate.NegotiateRepaymentContractStatusReq;
import cn.caijiajia.aresplus.dto.resp.negotiate.NegotiateRepaymentContractInfoResp;
import cn.caijiajia.aresplus.dto.resp.negotiate.NegotiateRepaymentContractListResp;
import cn.caijiajia.aresplus.dto.resp.negotiate.NegotiateRepaymentContractStatusResp;
import cn.caijiajia.aresplus.dto.vo.negotiate.NegotiateContractVO;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcNegotiateRepaymentMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcNegotiateRepaymentPlanMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcNegotiateRepayment;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcNegotiateRepaymentPlan;
import cn.caijiajia.collectionchannel.dto.vo.card.CardVO;
import cn.caijiajia.contract.common.req.ContractCreatedReq;
import cn.caijiajia.contract.common.req.ContractStaticReq;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.contract.common.resp.ContractStaticResp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.esign.common.bo.QuerySnapshotsReq;
import cn.caijiajia.esign.common.bo.SceneTemplateResp;
import cn.caijiajia.esign.common.bo.SnapshotResponse;
import cn.caijiajia.esign.common.bo.TemplateByStaticMappingRuleForm;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 协商还款-协议处理
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class NegotiateRepaymentContractService {
    @Resource
    private PersonService personService;
    @Resource
    private LoanService loanService;
    @Resource
    private CardService cardService;
    @Resource
    private PlcNegotiateRepaymentMapper plcNegotiateRepaymentMapper;
    @Resource
    private PlcNegotiateRepaymentPlanMapper plcNegotiateRepaymentPlanMapper;
    @Resource
    private Configs configs;
    @Resource
    private ContractFeignClient contractFeignClient;
    @Resource
    private EsignFeignDelegator esignFeignDelegator;
    @Resource
    private NegotiateRepaymentConverter negotiateRepaymentConverter;

    /**
     * 协商还款-获取协议目录
     *
     * @param req req
     * @return NegotiateContractResp
     */
    public NegotiateRepaymentContractListResp getNegotiateRepaymentContractList(NegotiateRepaymentContractListReq req) {
        // req
        String negotiateNo = req.getNegotiateNo();
        // do
        PlcNegotiateRepayment plcNegotiateRepayment = plcNegotiateRepaymentMapper.selectByNegotiateNo(negotiateNo);
        if (plcNegotiateRepayment == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该协商还款编号不存在！");
        }
        // 根据场景Code，获取协议
        NegotiateConfig negotiateConfig = configs.getNegotiateConfig();
        TemplateByStaticMappingRuleForm templateByStaticMappingRuleForm = TemplateByStaticMappingRuleForm.builder()
                .sceneCode(negotiateConfig.getContractSceneCode())
                .scenePeriods(Collections.singletonList(negotiateConfig.getContractScenePeriod()))
                .fromApp("mini_program")
                .build();
        List<SceneTemplateResp> sceneTemplateRespList = esignFeignDelegator.queryTemplatesByStaticMappingRule(templateByStaticMappingRuleForm);
        if (CollectionUtils.isEmpty(sceneTemplateRespList)) {
            NegotiateRepaymentContractListResp resp = new NegotiateRepaymentContractListResp();
            resp.setContracts(Collections.emptyList());
            return resp;
        }
        // resp
        List<NegotiateContractVO> contracts = negotiateRepaymentConverter.toNegotiateContractVOList(sceneTemplateRespList);
        NegotiateRepaymentContractListResp resp = new NegotiateRepaymentContractListResp();
        resp.setContracts(contracts);
        return resp;
    }

    /**
     * 协商还款-获取协议信息
     *
     * @param req req
     * @return NegotiateRepaymentContractInfoResp
     */
    public NegotiateRepaymentContractInfoResp getNegotiateRepaymentContractInfo(NegotiateRepaymentContractInfoReq req) {
        // req
        String negotiateNo = req.getNegotiateNo();
        String contractCode = req.getContractCode();
        // do
        PlcNegotiateRepayment plcNegotiateRepayment = plcNegotiateRepaymentMapper.selectByNegotiateNo(negotiateNo);
        if (plcNegotiateRepayment == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该协商还款编号不存在！");
        }
        Map<String, Object> paramMap = this.getContracgettParamMap(plcNegotiateRepayment, contractCode);
        // 根据动态参数，填充静态协议
        ContractStaticReq contractStaticReq = new ContractStaticReq();
        contractStaticReq.setTemplateCode(contractCode);
        contractStaticReq.setNewParams(paramMap);
        contractStaticReq.setUid(plcNegotiateRepayment.getUid());
        ContractStaticResp contractStaticResp = contractFeignClient.getStaticContractContent(contractStaticReq);
        if (contractStaticResp == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取协议失败，请稍后重试！");
        }
        String context = contractStaticResp.getContext();
        if (StringUtils.isBlank(context)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取协议失败，请稍后重试！");
        }
        // resp
        NegotiateRepaymentContractInfoResp resp = new NegotiateRepaymentContractInfoResp();
        resp.setContractContent(context);
        return resp;
    }

    /**
     * 协商还款-签署协议
     *
     * @param req req
     */
    public void signNegotiateRepaymentContract(NegotiateRepaymentContractSignReq req) {
        // req
        String negotiateNo = req.getNegotiateNo();
        String uid = req.getUid();
        // do
        PlcNegotiateRepayment plcNegotiateRepayment = plcNegotiateRepaymentMapper.selectByNegotiateNo(negotiateNo);
        if (plcNegotiateRepayment == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该协商还款编号不存在！");
        }
        if (!uid.equals(plcNegotiateRepayment.getUid())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前Uid与协商还款Uid不一致！");
        }
        Map<String, Object> paramMap;
        try {
            paramMap = this.getContractParamObjectMap(plcNegotiateRepayment);
        } catch (Exception e) {
            log.error("negotiate contract param get error,negotiateNo:{}", negotiateNo, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "协议签署失败，请稍后重试！");
        }
        // 对接协议平台签署
        NegotiateConfig negotiateConfig = configs.getNegotiateConfig();
        ContractCreatedReq contractCreatedReq = ContractCreatedReq.builder()
                .reqSerial(IdGenerator.randomUUID())
                .bizSerial(negotiateNo)
                .channel("WEAPP")
                .sceneType(negotiateConfig.getContractSceneCode())
                .scenePeriods(Collections.singletonList(negotiateConfig.getContractScenePeriod()))
                .uid(plcNegotiateRepayment.getUid())
                .signDate(new Date())
                .sceneParamMap(paramMap)
                .build();
        CompletableFuture.runAsync(() -> {
            try {
                ContractCreatedRespV2 contractCreatedRespV2 = contractFeignClient.commonContract(contractCreatedReq);
                log.info("negotiate commonContract,negotiateNo:{},req:{},resp:{}", negotiateNo, JsonUtil.writeValueAsString(contractCreatedReq), JsonUtil.writeValueAsString(contractCreatedRespV2));
            } catch (Exception e) {
                ExceptionUtil.dealFeignClientException(e, "negotiate commonContract error,negotiateNo:{},req;{}", negotiateNo, JsonUtil.writeValueAsString(contractCreatedReq));
            }
        });
    }

    /**
     * 协商还款-协议签署状态
     *
     * @param req req
     * @return NegotiateRepaymentContractStatusResp
     */
    public NegotiateRepaymentContractStatusResp getNegotiateRepaymentContractStatus(NegotiateRepaymentContractStatusReq req) {
        // req
        String negotiateNo = req.getNegotiateNo();
        String uid = req.getUid();
        // do
        PlcNegotiateRepayment plcNegotiateRepayment = plcNegotiateRepaymentMapper.selectByNegotiateNo(negotiateNo);
        if (plcNegotiateRepayment == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该协商还款编号不存在！");
        }
        if (!uid.equals(plcNegotiateRepayment.getUid())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前Uid与协商还款Uid不一致！");
        }
        String status = this.isContractSignSuc(uid, negotiateNo) ? ContractSignStatus.SIGN.getCode() : ContractSignStatus.UN_SIGN.getCode();
        // resp
        NegotiateRepaymentContractStatusResp resp = new NegotiateRepaymentContractStatusResp();
        resp.setStatus(status);
        return resp;
    }

    /**
     * 协商还款-协议签署状态
     *
     * @param uid         uid
     * @param negotiateNo 协商还款编号
     * @return boolean 签署状态 true 签署 false 未签署
     */
    public boolean isContractSignSuc(String uid, String negotiateNo) {
        NegotiateConfig negotiateConfig = configs.getNegotiateConfig();
        QuerySnapshotsReq querySnapshotsReq = new QuerySnapshotsReq();
        querySnapshotsReq.setUid(uid);
        querySnapshotsReq.setBizSerial(negotiateNo);
        querySnapshotsReq.setTemplateCodes(Arrays.asList(negotiateConfig.getPlanContractCode(), negotiateConfig.getCustomerNoticeContractCode(), negotiateConfig.getAutoDeductContractCode()));
        List<SnapshotResponse> list;
        try {
            list = esignFeignDelegator.querySnapshotsInfo(querySnapshotsReq);
        } catch (Exception e) {
            log.error("negotiate query contract error,uid:{},negotiateNo:{}", uid, negotiateNo, e);
            return false;
        }
        return CollectionUtils.isNotEmpty(list);
    }

    /**
     * 组装协议-动态参数
     *
     * @param plcNegotiateRepayment 协商还款
     * @param contractCode          协议Code
     * @return Map<String, String>
     */
    private Map<String, Object> getContracgettParamMap(PlcNegotiateRepayment plcNegotiateRepayment, String contractCode) {
        String uid = plcNegotiateRepayment.getUid();
        NegotiateConfig negotiateConfig = configs.getNegotiateConfig();
        // 债务分期服务合同
        if (negotiateConfig.getPlanContractCode().equals(contractCode)) {
            return this.getPlanContractParam(plcNegotiateRepayment);
        }
        // 债务分期服务客户知情书
        if (negotiateConfig.getCustomerNoticeContractCode().equals(contractCode)) {
            return this.getCustomerNoticeContractCodeParam(plcNegotiateRepayment);
        }
        // 自动还款及委托扣款协议
        if (negotiateConfig.getAutoDeductContractCode().equals(contractCode)) {
            return this.getAutoDeductContractParam(uid);
        }
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "不支持的协议！");
    }

    /**
     * 组装协议-动态参数
     *
     * @param plcNegotiateRepayment 协商还款
     * @return Map<String, String>
     */
    private Map<String, Object> getContractParamObjectMap(PlcNegotiateRepayment plcNegotiateRepayment) {
        Map<String, Object> paramMap = new HashMap<>(16);
        // 债务分期服务合同
        paramMap.putAll(this.getPlanContractParam(plcNegotiateRepayment));
        // 债务分期服务客户知情书
        paramMap.putAll(this.getCustomerNoticeContractCodeParam(plcNegotiateRepayment));
        // 自动还款及委托扣款协议
        paramMap.putAll(this.getAutoDeductContractParam(plcNegotiateRepayment.getUid()));
        return paramMap;
    }

    /**
     * 组装债务分期服务合同-动态参数
     *
     * @param plcNegotiateRepayment 协商还款
     * @return Map<String, Object>
     */
    private Map<String, Object> getPlanContractParam(PlcNegotiateRepayment plcNegotiateRepayment) {
        String negotiateNo = plcNegotiateRepayment.getNegotiateNo();
        List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList = plcNegotiateRepaymentPlanMapper.selectByNegotiateNo(negotiateNo);
        if (CollectionUtils.isEmpty(plcNegotiateRepaymentPlanList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该协商还款编号不存在！");
        }
        plcNegotiateRepaymentPlanList = plcNegotiateRepaymentPlanList.stream().sorted(Comparator.comparing(PlcNegotiateRepaymentPlan::getStageNo)).collect(Collectors.toList());
        PlcNegotiateRepaymentPlan firstPlcNegotiateRepaymentPlan = plcNegotiateRepaymentPlanList.get(0);
        PlcNegotiateRepaymentPlan lastPlcNegotiateRepaymentPlan = plcNegotiateRepaymentPlanList.get(plcNegotiateRepaymentPlanList.size() - 1);
        String uid = plcNegotiateRepayment.getUid();
        // 获取本人号码
        String phone = personService.getRegisterPhone(uid);
        Map<String, Object> paramMap = new HashMap<>(7);
        // 合同编号
        paramMap.put("contractNoNew", negotiateNo);
        // 联系电话
        paramMap.put("mobile", phone);
        // 协商还款分期期数
        paramMap.put("negotiateStage", String.valueOf(plcNegotiateRepayment.getStageNo()));
        // 协商还款生效日期
        paramMap.put("negotiateStartDate", new Date());
        // 协商还款结束日期
        paramMap.put("negotiateEndDate", lastPlcNegotiateRepaymentPlan.getRepaymentDate());
        // 协商还款分期金额
        paramMap.put("negotiateAmount", PriceFormatUtils.getIntegerFormatValue(plcNegotiateRepayment.getNegotiateAmount()));
        // 协商还款每期还款金额
        paramMap.put("negotiatePeriodAmount", PriceFormatUtils.getIntegerFormatValue(firstPlcNegotiateRepaymentPlan.getTotalAmount()));
        return paramMap;
    }

    /**
     * 组装债务分期服务客户知情书-动态参数
     *
     * @param plcNegotiateRepayment 协商还款
     * @return Map<String, Object>
     */
    private Map<String, Object> getCustomerNoticeContractCodeParam(PlcNegotiateRepayment plcNegotiateRepayment) {
        String orderNo = plcNegotiateRepayment.getOrderNo();
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = loanService.getLoanInfoNewItemFeignV2(orderNo);
        Map<String, Object> paramMap = new HashMap<>(7);
        // 协商还款分期金额
        paramMap.put("negotiateAmount", PriceFormatUtils.getIntegerFormatValue(plcNegotiateRepayment.getNegotiateAmount()));
        // 协商还款分期期数
        paramMap.put("negotiateStage", String.valueOf(plcNegotiateRepayment.getStageNo()));
        // 每月还款日
        paramMap.put("repayDay", String.valueOf(DateUtils.getDayOfMonth(plcNegotiateRepayment.getFirstRepaymentDate())));
        // 原订单借款日期
        paramMap.put("loanStartDate", loanInfoNewItemFeignV2.getWithdrawDate());
        // 原订单借款金额
        paramMap.put("loanAmount", loanInfoNewItemFeignV2.getWithdrawAmt());
        // 原订单分期期数
        paramMap.put("stage", loanInfoNewItemFeignV2.getLoanTerm() == null ? StringUtils.EMPTY : loanInfoNewItemFeignV2.getLoanTerm().toString());
        // 原订单剩余未还总额
        paramMap.put("unpaidTotalAmt", loanInfoNewItemFeignV2.getUnpaidAmt());
        return paramMap;
    }

    /**
     * 组装自动还款及委托扣款协议-动态参数
     *
     * @param uid uid
     * @return Map<String, Object>
     */
    private Map<String, Object> getAutoDeductContractParam(String uid) {
        CardVO cardVO = cardService.getDefaultCardByUid(uid);
        Map<String, Object> paramMap = new HashMap<>(3);
        // 银行卡开户行名称
        paramMap.put("repayCardName", cardVO.getBankName());
        // 银行卡卡号
        paramMap.put("repayCardNo", cardVO.getCardNo());
        // 签署日期
        paramMap.put("signDay", new Date());
        return paramMap;
    }

}
