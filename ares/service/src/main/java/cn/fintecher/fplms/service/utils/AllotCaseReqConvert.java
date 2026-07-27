package cn.fintecher.fplms.service.utils;

import cn.caijiajia.collectionbase.algorithm.model.CaseInfoModel;
import cn.caijiajia.collectionbase.req.ManualAllotRequest;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.service.model.request.ManualAllotCaseRequest;
import cn.fintecher.fplms.service.model.response.HandleResponse;
import cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Vinson
 * @version 1.0
 * @description: 分案请求转换
 * @date 2024/4/8 13:58
 */
public class AllotCaseReqConvert {

    /**
     * 转换为通用手动分案请求
     *
     * @param request 手动分配案例请求对象，包含分配规则和条件。
     * @param caseInfos 案例信息列表，提供需要分配的案例详情。
     * @param handlers 处理者列表，提供可以处理案例的人员信息。
     * @return ManualAllotRequest 手动分配请求对象，包含了从输入参数中提取的所有必要信息。
     */
    public static ManualAllotRequest toManualAllotRequest(ManualAllotCaseRequest request, List<CaseInfo> caseInfos, List<HandleResponse> handlers){
        // 创建手动分配请求对象
        ManualAllotRequest manualAllotRequest = new ManualAllotRequest();
        // 设置辅助处理天数
        manualAllotRequest.setAssistDays(request.getAssistDays());
        // 设置规则ID
        manualAllotRequest.setRuleId(request.getRuleId());
        // 设置分配模式
        manualAllotRequest.setDistributionMode(request.getDistributionMode().name());
        // 设置转派属性
        manualAllotRequest.setTurnProperty(request.getTurnProperty().name());
        // 设置金额类型
        if (StringUtils.isNotBlank(request.getAmountType())) {
            manualAllotRequest.setAmountType(AlgorithmAmountTypeEnum.findByName(request.getAmountType()).getType());
        }
        // 设置作业类型
        RuleCategory ruleCategory = request.getRuleCategory();
        if (ruleCategory != null) {
            manualAllotRequest.setRuleCategory(ruleCategory.name());
        }
        // 设置是否全量数据
        manualAllotRequest.setIsFullData(request.getIsFullData());
        // 设置案件编号列表
        manualAllotRequest.setCaseNumbers(caseInfos.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList()));
        // 设置处理者ID列表
        manualAllotRequest.setUserIdList(handlers.stream().map(HandleResponse::getId).collect(Collectors.toList()));

        // 返回手动分配请求对象
        return manualAllotRequest;
    }

    /**
     * 转换为尝试分案请求
     *
     * @param ruleCode 规则代码对象，包含规则代码和规则类别。
     * @param caseInfos 案件信息列表，包含需要转换的案件信息。
     * @return 返回一个集合，其中包含转换后的CaseInfoModel对象。
     */
    public static List<CaseInfoModel> toTryAllotCaseInfoModelList(RuleCode ruleCode, List<CaseInfo> caseInfos){
        List<CaseInfoModel> caseInfoModels = new ArrayList<>();
        // 遍历案件信息列表，对每个案件信息进行转换
        caseInfos.forEach(caseInfo -> {
            CaseInfoModel caseInfoModel = new CaseInfoModel();
            // 设置案件模型的基本信息，这些信息直接从案件信息对象中获取
            caseInfoModel.setUid(caseInfo.getUid());
            caseInfoModel.setCaseNumber(caseInfo.getCaseNumber());
            caseInfoModel.setTotalUnpaidPrincipal(caseInfo.getTotalUnpaidPrincipal());
            caseInfoModel.setTotalUnpaidAmount(caseInfo.getTotalUnpaidAmount());
            caseInfoModel.setCustomerName(caseInfo.getCustomerName());
            caseInfoModel.setTotalOverduePrincipal(caseInfo.getTotalOverduePrincipal());
            caseInfoModel.setTotalOverdueAmount(caseInfo.getTotalOverdueAmount());
            caseInfoModel.setTenantCode(caseInfo.getTenantCode());
            caseInfoModel.setTotalLimit(caseInfo.getTotalLimit());
            caseInfoModel.setOverdueDays(caseInfo.getOverdueDays());
            // 设置规则相关的信息，这些信息来自规则代码对象
            caseInfoModel.setRuleCode(ruleCode.getRuleCode());
            caseInfoModel.setRuleCategory(ruleCode.getRuleCategory().name());
            caseInfoModel.setEntrustEndDate(caseInfo.getEntrustEndDate());
            // 将转换后的案件信息模型添加到集合中
            caseInfoModels.add(caseInfoModel);
        });
        return caseInfoModels;
    }

    /**
     * 将CaseInfoModel类型的列表转换为CaseInfo类型的链表。
     * 此方法用于处理数据模型到业务对象的转换，以便于业务逻辑处理。
     *
     * @param caseInfoList 包含CaseInfoModel对象的列表，可能为null。
     * @return 返回一个LinkedList，包含转换后的CaseInfo对象；如果输入为null，则返回null。
     */
    public static LinkedList<CaseInfo> toCaseInfoList(List<CaseInfoModel> caseInfoList) {
        // 检查输入列表是否为null，如果是，则直接返回null
        if ( caseInfoList == null ) {
            return null;
        }

        // 创建一个LinkedList用于存储转换后的CaseInfo对象
        LinkedList<CaseInfo> linkedList = new LinkedList<>();
        // 遍历caseInfoList中的每个元素
        for ( CaseInfoModel caseInfoModel : caseInfoList ) {
            linkedList.add( caseInfoModelToCaseInfo( caseInfoModel ) );
        }

        // 返回转换后的链表
        return linkedList;
    }

    /**
     * 根据案例信息模型转换为案例信息实体。
     * 此方法用于将CaseInfoModel对象的数据映射到CaseInfo对象中，以供后续业务逻辑使用。
     * 这种模型到实体的转换是数据处理中常见的需求，它有助于解耦数据的表示和业务逻辑的处理。
     *
     * @param caseInfoModel 案例信息模型对象，包含需要转换的数据。
     * @return 转换后的CaseInfo对象，如果输入为null，则返回null。
     */
    public static CaseInfo caseInfoModelToCaseInfo(CaseInfoModel caseInfoModel) {
        // 检查输入的案例信息模型是否为null，如果是，则直接返回null。
        if (caseInfoModel == null) {
            return null;
        }

        // 创建一个新的CaseInfo对象，用于存储转换后的数据。
        CaseInfo caseInfo = new CaseInfo();

        // 将模型中的案件编号、总限额、未结清金额、逾期金额、未结清本金、逾期本金等属性值赋给CaseInfo对象。
        caseInfo.setCaseNumber(caseInfoModel.getCaseNumber());
        caseInfo.setTotalLimit(caseInfoModel.getTotalLimit());
        caseInfo.setTotalUnpaidAmount(caseInfoModel.getTotalUnpaidAmount());
        caseInfo.setTotalOverdueAmount(caseInfoModel.getTotalOverdueAmount());
        caseInfo.setTotalUnpaidPrincipal(caseInfoModel.getTotalUnpaidPrincipal());
        caseInfo.setTotalOverduePrincipal(caseInfoModel.getTotalOverduePrincipal());

        // 如果模型中的逾期天数不为null，则将其赋给CaseInfo对象。这体现了对可选字段的处理逻辑。
        if (caseInfoModel.getOverdueDays() != null) {
            caseInfo.setOverdueDays(caseInfoModel.getOverdueDays());
        }

        // 设置客户名称、规则代码、规则类别、委托结束日期和租户代码等属性。
        // 这些属性直接从模型对象中获取值，并赋给CaseInfo对象，完成了数据的转换。
        caseInfo.setCustomerName(caseInfoModel.getCustomerName());
        caseInfo.setRuleCode(caseInfoModel.getRuleCode());
        caseInfo.setRuleCategory(RuleCategory.findRuleCategory(caseInfoModel.getRuleCategory()));
        caseInfo.setEntrustEndDate(caseInfoModel.getEntrustEndDate());
        caseInfo.setTenantCode(caseInfoModel.getTenantCode());

        // 返回转换后的CaseInfo对象。
        // 这个对象现在包含了从CaseInfoModel对象中提取并转换的所有必要数据。
        return caseInfo;
    }


}
