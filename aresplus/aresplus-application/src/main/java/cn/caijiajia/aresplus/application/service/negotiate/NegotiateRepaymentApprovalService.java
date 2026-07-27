package cn.caijiajia.aresplus.application.service.negotiate;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.converter.negotiate.NegotiateRepaymentConverter;
import cn.caijiajia.aresplus.application.service.approval.Approval;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import cn.caijiajia.aresplus.domain.bo.negotiate.NegotiateRepaymentApprovalBO;
import cn.caijiajia.aresplus.domain.bo.negotiate.NegotiateRepaymentOrderPlanBO;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.ApplyCategory;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.aresplus.dto.enums.FileCategoryEnum;
import cn.caijiajia.aresplus.dto.enums.negotiate.NotaryFlag;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalCreateReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.aresplus.domain.bo.config.NegotiateConfig;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCollectionFileInfoMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCollectionFileInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcNegotiateRepayment;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcNegotiateRepaymentPlan;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.oaplus.common.v2.request.ProcessInstanceReq;
import cn.caijiajia.oaplus.common.v2.response.ProcessInstanceResp;
import cn.caijiajia.oaplus.v2.feignclient.FlowplusFeignDelegator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 协商还款-审批处理
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class NegotiateRepaymentApprovalService {
    @Resource
    private Approval approval;
    @Resource
    private FlowplusFeignDelegator flowplusFeignDelegator;
    @Resource
    private Configs configs;
    @Resource
    private OssService ossService;
    @Resource
    private PlcCollectionFileInfoMapper plcCollectionFileInfoMapper;
    @Resource
    private NegotiateRepaymentConverter negotiateRepaymentConverter;

    /**
     * 发起审批
     *
     * @param plcNegotiateRepayment         协商还款申请
     * @param plcNegotiateRepaymentPlanList 协商还款分期
     * @param userModel                     userModel
     * @return ApprovalResultResp
     */
    public ApprovalResultResp startApproval(PlcNegotiateRepayment plcNegotiateRepayment,
                                            List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList,
                                            UserModel userModel) {
        Long negotiateRepaymentId = plcNegotiateRepayment.getId();
        List<PlcCollectionFileInfo> plcCollectionFileInfoList = plcCollectionFileInfoMapper.findByUnionIdAndCategory(negotiateRepaymentId, FileCategoryEnum.NEGOTIATE_REPAYMENT.getCode());
        // 审批内容
        NegotiateRepaymentApprovalBO data = this.assembleNegotiateRepaymentApprovalBo(plcNegotiateRepayment, plcNegotiateRepaymentPlanList, plcCollectionFileInfoList);
        // 发起审批
        ApprovalCreateReq approvalCreateReq = new ApprovalCreateReq();
        approvalCreateReq.setApplyCategory(ApplyCategory.NEGOTIATE_REPAYMENT.name());
        approvalCreateReq.setApplyUserId(userModel.getUserId());
        approvalCreateReq.setData(JsonUtil.writeValueAsString(data));
        // extra额外历史审批字段:非必填
        approvalCreateReq.setCaseNumber(plcNegotiateRepayment.getCaseNumber());
        ApprovalResultResp resp = approval.createAndAutoApproval(approvalCreateReq);
        if (resp == null || StringUtils.isBlank(resp.getApplyNo())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批发起失败，请稍后重试！");
        }
        return resp;
    }

    /**
     * 发起Bpm审批
     *
     * @param plcNegotiateRepayment         协商还款申请
     * @param plcNegotiateRepaymentPlanList 协商还款分期
     * @param realName                      realName
     * @param userUid                       userUid
     * @return String bpmNo
     */
    public String startBpmProcess(PlcNegotiateRepayment plcNegotiateRepayment,
                                  List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList,
                                  String realName,
                                  String userUid) {
        Long negotiateRepaymentId = plcNegotiateRepayment.getId();
        List<PlcCollectionFileInfo> plcCollectionFileInfoList = plcCollectionFileInfoMapper.findByUnionIdAndCategory(negotiateRepaymentId, FileCategoryEnum.NEGOTIATE_REPAYMENT.getCode());
        // 审批参数
        Map<String, Object> variables = this.assembleNegotiateRepaymentBpmData(plcNegotiateRepayment, plcNegotiateRepaymentPlanList);
        NegotiateConfig negotiateConfig = configs.getNegotiateConfig();
        String todayStr = DateUtils.convert2Str(new Date(), DateUtils.YMD);
        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
                // 流程唯一标识，必填
                .processKey(negotiateConfig.getBpmProcessKey())
                // 任务标题组合格式：发起人姓名+日期+发起的【工单名称】
                .issue(realName + todayStr + "发起的【" + negotiateConfig.getIssue() + "】流程")
                // 任务描述
                .description(negotiateConfig.getDescription())
                // 任务简要说明（用于移动端显示）
                .summary(negotiateConfig.getSummary())
                // 流程变量
                .variables(variables)
                // 附件参数
                .attachments(this.getNegotiateRepaymentBpmFile(plcCollectionFileInfoList, plcNegotiateRepayment.getNegotiateNo()))
                .build();
        String uid = ParameterThreadLocal.getUid();
        ParameterThreadLocal.setUid(userUid);
        ProcessInstanceResp processInstanceResp;
        try {
            processInstanceResp = flowplusFeignDelegator.startProcess(processInstanceReq);
        } finally {
            ParameterThreadLocal.setUid(uid);
        }
        if (processInstanceResp == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "Bpm工单发起失败，请稍后重试！");
        }
        String orderNo = processInstanceResp.getOrderNo();
        if (StringUtils.isBlank(orderNo)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "Bpm工单发起失败，请稍后重试！");
        }
        return orderNo;
    }

    /**
     * 组装审批内容
     *
     * @param plcNegotiateRepayment         协商还款申请
     * @param plcNegotiateRepaymentPlanList 协商还款分期
     * @param plcCollectionFileInfoList     文件
     * @return NegotiateRepaymentApprovalBO
     */
    public NegotiateRepaymentApprovalBO assembleNegotiateRepaymentApprovalBo(PlcNegotiateRepayment plcNegotiateRepayment,
                                                                             List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList,
                                                                             List<PlcCollectionFileInfo> plcCollectionFileInfoList) {
        List<NegotiateRepaymentOrderPlanBO> orderPlans = negotiateRepaymentConverter.toNegotiateRepaymentApprovalBOList(plcNegotiateRepaymentPlanList);
        NegotiateRepaymentApprovalBO negotiateRepaymentApprovalBO = negotiateRepaymentConverter.toNegotiateRepaymentApprovalBO(plcNegotiateRepayment);
        negotiateRepaymentApprovalBO.setNotaryFlagDesc(NotaryFlag.NO_NOTARY.getCode().equals(plcNegotiateRepayment.getNotaryFlag()) ? CommonFlag.NO.getDesc() : CommonFlag.YES.getDesc());
        negotiateRepaymentApprovalBO.setOrderPlans(orderPlans);
        negotiateRepaymentApprovalBO.setAttachments(this.getNegotiateRepaymentApprovalFile(plcCollectionFileInfoList, plcNegotiateRepayment.getNegotiateNo()));
        return negotiateRepaymentApprovalBO;
    }

    /**
     * 组装Bpm审批内容
     *
     * @param plcNegotiateRepayment         协商还款申请
     * @param plcNegotiateRepaymentPlanList 协商还款分期
     * @return Map<String, Object>
     */
    private Map<String, Object> assembleNegotiateRepaymentBpmData(PlcNegotiateRepayment plcNegotiateRepayment, List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList) {
        // dataMap
        Map<String, Object> dataMap = new HashMap<>(9);
        dataMap.put("caseNumber", plcNegotiateRepayment.getCaseNumber());
        dataMap.put("customerName", plcNegotiateRepayment.getName());
        dataMap.put("notaryFlag", NotaryFlag.NO_NOTARY.getCode().equals(plcNegotiateRepayment.getNotaryFlag()) ? CommonFlag.NO.getDesc() : CommonFlag.YES.getDesc());
        dataMap.put("orderNo", plcNegotiateRepayment.getOrderNo());
        dataMap.put("negotiateAmount", plcNegotiateRepayment.getNegotiateAmount().toString() + "元");
        dataMap.put("deductAmount", plcNegotiateRepayment.getDeductAmount().toString() + "元");
        dataMap.put("stageNum", plcNegotiateRepayment.getStageNo() + "期");
        dataMap.put("firstRepayDate", DateUtils.convert2Str(plcNegotiateRepayment.getFirstRepaymentDate(), DateUtils.YMD2));
        dataMap.put("remark", plcNegotiateRepayment.getRemark());
        // zdata
        List<Map<String, Object>> negotiateStagePlanMap = plcNegotiateRepaymentPlanList.stream()
                .map(plan -> {
                    Map<String, Object> planMap = new HashMap<>(3);
                    planMap.put("stageNo", plan.getStageNo());
                    planMap.put("negotiateAmount", plan.getTotalAmount().toString() + "元");
                    planMap.put("repaymentDate", DateUtils.convert2Str(plan.getRepaymentDate(), DateUtils.YMD2));
                    return planMap;
                })
                .collect(Collectors.toList());
        Map<String, List<Map<String, Object>>> bpmRuleContentBoData = new HashMap<>(1);
        bpmRuleContentBoData.put("BO_EU_OS_DHZQSHMXB", negotiateStagePlanMap);
        // variables
        Map<String, Object> variables = new HashMap<>(2);
        variables.put("dataMap", dataMap);
        variables.put("zdata", Collections.singletonList(bpmRuleContentBoData));
        return variables;
    }

    /**
     * 获取审批文件
     *
     * @param plcCollectionFileInfoList 文件
     * @param negotiateNo               协商还款编号
     * @return List<FileInfo>
     */
    private List<FileInfo> getNegotiateRepaymentApprovalFile(List<PlcCollectionFileInfo> plcCollectionFileInfoList, String negotiateNo) {
        if (CollectionUtils.isEmpty(plcCollectionFileInfoList)) {
            return null;
        }
        return plcCollectionFileInfoList.parallelStream()
                .map(plcCollectionFileInfo -> {
                    try (InputStream inputStream = ossService.downloadFile(plcCollectionFileInfo.getBucketName(), plcCollectionFileInfo.getFilePath())) {
                        byte[] bytes = IOUtils.toByteArray(inputStream);
                        FileInfo fileInfo = new FileInfo();
                        fileInfo.setFileName(plcCollectionFileInfo.getFileName());
                        fileInfo.setFileBase64(Base64.getEncoder().encodeToString(bytes));
                        return fileInfo;
                    } catch (IOException e) {
                        log.error("download file Error,negotiateNo:{},fileId:{}", negotiateNo, plcCollectionFileInfo.getId(), e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 获取Bpm审批文件
     *
     * @param plcCollectionFileInfoList 文件
     * @param negotiateNo               协商还款编号
     * @return List<String>
     */
    private List<String> getNegotiateRepaymentBpmFile(List<PlcCollectionFileInfo> plcCollectionFileInfoList, String negotiateNo) {
        if (CollectionUtils.isEmpty(plcCollectionFileInfoList)) {
            return null;
        }
        return plcCollectionFileInfoList.parallelStream()
                .map(plcCollectionFileInfo -> {
                    try (InputStream inputStream = ossService.downloadFile(plcCollectionFileInfo.getBucketName(), plcCollectionFileInfo.getFilePath())) {
                        byte[] bytes = IOUtils.toByteArray(inputStream);
                        return plcCollectionFileInfo.getFileName() + Constants.COMMA_EN + Base64.getEncoder().encodeToString(bytes);
                    } catch (IOException e) {
                        log.error("download file Error,negotiateNo:{},fileId:{}", negotiateNo, plcCollectionFileInfo.getId(), e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

}
