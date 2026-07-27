package cn.fintecher.fplms.service.service.casedistribute.impl;

import cn.caijiajia.collectionbase.algorithm.model.AlgorithmUtils;
import cn.caijiajia.collectionbase.algorithm.model.CaseInfoModel;
import cn.caijiajia.collectionbase.algorithm.model.DistributeContext;
import cn.caijiajia.collectionbase.algorithm.model.UserInfoModel;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.entity.domain.RuleCodeAlgorithm;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.response.TryToRunAllotDetail;
import cn.fintecher.fplms.service.resource.UserResource;
import cn.fintecher.fplms.service.service.AllotCaseService;
import cn.fintecher.fplms.service.service.RuleCodeService;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.helper.CaseAllotHelper;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author Vinson
 * @version 1.0
 * @description: 试跑的结果处理服务
 * @date 2024/7/21 12:36
 */
@Slf4j
@Service
public class InteriorTryToRunService {

    @Autowired
    private RuleCodeService ruleCodeService;
    @Autowired
    private AllotCaseService allotCaseService;
    @Autowired
    private UserResource userResource;
    @Autowired
    private CaseAllotHelper caseAllotHelper;

    /**
     * 对案件流转、月度、分案记录进行落库
     *
     * @param distributedMode      分案模型
     * @param ruleCode             规则码信息
     */
    @Transactional(rollbackFor = Exception.class)
    public List<TryToRunAllotDetail> dealWithAllotData(List<AllotRunningModel> distributedMode,
                                                       RuleCode ruleCode) {
        RuleCodeAlgorithm ruleCodeAlgorithm = ruleCodeService.queryAlgorithmByRuleCode(ruleCode.getRuleCode());
        //所有经办
        List<UserModel> allUser = userResource.getAllUserInfo(distributedMode);
        Map<Long, UserModel> userModelMap = allUser.stream().collect(Collectors.toMap(UserModel::getUserId, Function.identity(), (key1, key2) -> key2));

        List<TryToRunAllotDetail> allotDetails = new ArrayList<>();
        for (AllotRunningModel runDistributeModel : distributedMode) {
            List<CaseInfo> caseInfoList = runDistributeModel.getCaseInfo();
            UserModel userModel = userModelMap.get(runDistributeModel.getHandleId());
            if (Objects.isNull(userModel)) {
                continue;
            }
            caseInfoList.stream().forEach(caseInfo -> {
                TryToRunAllotDetail allotDetail = new TryToRunAllotDetail();
                allotDetail.setUid(caseInfo.getUid());
                allotDetail.setCaseNumber(caseInfo.getCaseNumber());
                allotDetail.setCurrentCollectorId(userModel.getUserId());
                allotDetail.setCurrentCollectorRealName(userModel.getRealName());
                allotDetail.setCurrentCollectorCode(userModel.getHandCode());
                allotDetail.setDeptId(userModel.getDeptId());
                allotDetail.setDeptCode(userModel.getDeptCode());
                allotDetail.setDeptName(userModel.getDeptName());
                allotDetail.setRuleCode(ruleCode.getRuleCode());
                allotDetail.setLeaveDueDate(allotCaseService.calculateExpireDate(ruleCode, caseInfo.getOverdueDays()));
                allotDetail.setCreatedAt(new Date());
                allotDetail.setUpdatedAt(new Date());
                allotDetail.setTotalOverdueAmount(caseAllotHelper.getAllotAmountByAlgorithm(ruleCodeAlgorithm, caseInfo));
                allotDetail.setOverdueDays(caseInfo.getOverdueDays());
                allotDetails.add(allotDetail);
            });
        }
        return allotDetails;
    }

    /**
     * 保存试跑分案结果数据
     *
     * @param distributeContext 分配上下文，包含分配使用的用户列表。
     * @param ruleCode 规则代码，用于标识特定的分配规则。
     * @param userInfoModels 用户信息模型列表，包含所有可能被分配的用户信息。
     * @return 一个列表，包含根据分配规则和用户信息生成的试运行分配详情。
     */
    @Transactional(rollbackFor = Exception.class)
    public List<TryToRunAllotDetail> dealWithAllTryRunAllotData(DistributeContext distributeContext, RuleCode ruleCode, List<UserInfoModel> userInfoModels) {
        List<cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel> allocatedUsers = distributeContext.getUserList();
        log.info("规则码{}，分配结果：{}", ruleCode.getRuleCode(), JSON.toJSONString(allocatedUsers));
        //所有经办
        Map<Long, UserInfoModel> userModelMap = userInfoModels.stream().collect(Collectors.toMap(UserInfoModel::getUserId, Function.identity(), (key1, key2) -> key2));
        // 获取已分配经办的信息并返回分配的试算结果数据
        List<TryToRunAllotDetail> allotDetails = new ArrayList<>();
        for (cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel runDistributeModel : allocatedUsers) {
            List<CaseInfoModel> caseInfoList = runDistributeModel.getCaseInfo();
            UserInfoModel userModel = userModelMap.get(runDistributeModel.getHandleId());
            log.info("规则码{}，分配的经办{}的信息：{}", ruleCode.getRuleCode(), runDistributeModel.getHandleId(), userModel);
            if (Objects.isNull(userModel)) {
                continue;
            }
            caseInfoList.stream().forEach(caseInfo -> allotDetails.add(toTryToRunAllotDetail(caseInfo, userModel, ruleCode, distributeContext.getAmountType())));
        }
        log.info("规则码{}，组装后的分配结果明细：{}", ruleCode.getRuleCode(), JSON.toJSONString(allotDetails));
        return allotDetails;
    }

    /**
     * 组装分案结果
     * @param caseInfo 试算结果
     * @param userModel 用户信息
     * @param ruleCode 规则码
     * @param amountType 金额类型
     * @return TryToRunAllotDetail 结果明细
     */
    private TryToRunAllotDetail toTryToRunAllotDetail(CaseInfoModel caseInfo, UserInfoModel userModel, RuleCode ruleCode, String amountType) {
        Date nowDate = new Date();
        TryToRunAllotDetail allotDetail = new TryToRunAllotDetail();
        // uid，案件号
        allotDetail.setUid(caseInfo.getUid());
        allotDetail.setCaseNumber(caseInfo.getCaseNumber());
        allotDetail.setCurrentCollectorId(userModel.getUserId());
        allotDetail.setCurrentCollectorRealName(userModel.getRealName());
        allotDetail.setCurrentCollectorCode(userModel.getHandCode());
        allotDetail.setDeptId(userModel.getDeptId());
        allotDetail.setDeptCode(userModel.getDeptCode());
        allotDetail.setDeptName(userModel.getDeptName());
        allotDetail.setRuleCode(caseInfo.getRuleCode());
        allotDetail.setLeaveDueDate(allotCaseService.calculateExpireDate(ruleCode, caseInfo.getOverdueDays()));
        allotDetail.setCreatedAt(nowDate);
        allotDetail.setUpdatedAt(nowDate);
        allotDetail.setTotalOverdueAmount(AlgorithmUtils.getAmountByAmountType(caseInfo, amountType));
        allotDetail.setOverdueDays(caseInfo.getOverdueDays());

        log.info("分案结果明细组装后数据：{}", JSON.toJSONString(allotDetail));
        // 返回分案结果明细
        return allotDetail;
    }

}
