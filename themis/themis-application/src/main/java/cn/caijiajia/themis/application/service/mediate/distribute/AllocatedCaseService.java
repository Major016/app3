package cn.caijiajia.themis.application.service.mediate.distribute;

import cn.caijiajia.aresplus.dto.req.caseinfo.MedCaseChangeListRequest;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel;
import cn.caijiajia.collectionbase.algorithm.model.CaseInfoModel;
import cn.caijiajia.collectionbase.algorithm.model.RuleCodeModel;
import cn.caijiajia.collectionbase.algorithm.model.UserInfoModel;
import cn.caijiajia.themis.application.service.mediate.CaseTurnRecordService;
import cn.caijiajia.themis.application.service.mediate.MedAllotResultDetailService;
import cn.caijiajia.themis.application.service.mediate.MedContractInfoService;
import cn.caijiajia.themis.application.service.mediate.MediateCaseInfoService;
import cn.caijiajia.themis.application.service.system.SysDepartmentService;
import cn.caijiajia.themis.application.service.system.SysUserService;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.MedAllotStatusEnum;
import cn.caijiajia.themis.domain.enums.MedCaseTurnRecordTurnTypeE;
import cn.caijiajia.themis.domain.enums.mediate.TurnActionEnum;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseTurnRecord;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author Vinson
 * @version 1.0
 * @description: 案件分配结果处理
 * @date 2024/8/6 21:35
 */
@Slf4j
@Service
public class AllocatedCaseService {

    @Resource
    private MediateCaseInfoService mediateCaseInfoService;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    @Autowired
    private MedAllotResultDetailService allotResultDetailService;
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private SysDepartmentService sysDepartmentService;


    @Autowired
    private MedContractInfoService medContractInfoService;

    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;

    /**
     * 构建转入案件流水信息
     *
     * @param caseInfo 案件信息
     * @param userModel 分配调解员模型
     * @param operator 操作人
     * @param ruleCode 规则码信息
     * @return MedCaseTurnRecord 案件流转记录
     */
    private MedCaseTurnRecord buildCaseTurnRecord(MedCaseInfo caseInfo, UserInfoModel userModel, SysUserBO operator, RuleCodeModel ruleCode,MedCaseInfo dbCaseInfo) {
        MedCaseTurnRecord caseTurnRecord = new MedCaseTurnRecord();
        // 规则码取值逻辑,若手动则规则码不变，自动则为传入的规则码
        if (operator == null) {
            // 老规则码
            caseTurnRecord.setRuleCode(ruleCode.getRuleCode());
            caseTurnRecord.setOperatorName(Constants.SYSTEM);
        }else {
            // 新传入规则码
            caseTurnRecord.setRuleCode(caseInfo.getRuleCode());
            caseTurnRecord.setOperatorName(operator.getRealName());
        }
        // 新分案的规则码
        caseTurnRecord.setChannel(dbCaseInfo.getChannel());
        caseTurnRecord.setChannelCustNo(dbCaseInfo.getChannelCustNo());
        caseTurnRecord.setDeptName(userModel.getDeptName());
        caseTurnRecord.setMedExpiryDate(dbCaseInfo.getMedExpiryDate());
        caseTurnRecord.setMedNo(dbCaseInfo.getMedNo());
        caseTurnRecord.setMedOperatorName(caseInfo.getMedOperatorName());
        caseTurnRecord.setMedSerial(caseInfo.getMedSerial());
        caseTurnRecord.setAction(TurnActionEnum.ALLOCATE.getCode());
        caseTurnRecord.setTurnType(MedCaseTurnRecordTurnTypeE.TURN_IN.name());

        return caseTurnRecord;
    }

    /**
     * 构建转出案件流水信息
     *
     * @param caseInfo 案件信息
     * @param operator 操作人
     * @return MedCaseTurnRecord 案件流转记录
     */
    private MedCaseTurnRecord shiftOutCaseTurnRecord(MedCaseInfo caseInfo, SysUserBO operator) {
        MedCaseTurnRecord caseTurnRecord = new MedCaseTurnRecord();
        // 分案前的规则码
        caseTurnRecord.setRuleCode(caseInfo.getRuleCode());
        caseTurnRecord.setChannel(caseInfo.getChannel());
        caseTurnRecord.setChannelCustNo(caseInfo.getChannelCustNo());
        caseTurnRecord.setDeptName(sysDepartmentService.getDeptNameByDeptId(caseInfo.getDeptId()));
        caseTurnRecord.setMedNo(caseInfo.getMedNo());
        caseTurnRecord.setMedOperatorName(caseInfo.getMedOperatorName());
        caseTurnRecord.setMedSerial(caseInfo.getMedSerial());
        // 调解截止日期
        caseTurnRecord.setMedExpiryDate(caseInfo.getMedExpiryDate());
        caseTurnRecord.setAction(TurnActionEnum.ALLOCATE.getCode());
        caseTurnRecord.setTurnType(MedCaseTurnRecordTurnTypeE.TURN_OUT.name());
        caseTurnRecord.setOperatorName(operator == null ? Constants.SYSTEM : operator.getRealName());
        return caseTurnRecord;
    }

    /**
     * 保存分配案例的结果。
     * 此方法主要用于根据规则代码和任务日志，将案例分配给特定的用户，并处理相关的数据记录。
     * 包括创建新的案例信息记录、更新现有案例信息、记录案例流转信息等。
     *
     * @param ruleCode 规则代码，用于标识特定的分配规则。
     * @param allocatedUsers 已分配经办的列表，其中每个元素包含分配给的特定用户和该用户分配的案例信息。
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void saveAllotCaseResult(RuleCodeModel ruleCode, List<AllotRunningModel> allocatedUsers, List<MedCaseInfo> dbCaseInfoList, SysUserBO curUser) {
        // 获取已分配经办的信息
        Map<Long, UserInfoModel> userModelMap = buildUserInfoMap(allocatedUsers);
        // 过滤掉没有经办信息的已分配经办
        allocatedUsers = allocatedUsers.stream().filter(e -> (!CollectionUtils.isEmpty(e.getCaseInfo()))).collect(Collectors.toList());
        // 如果过滤后的已分配用户列表为空，则记录警告日志并返回
        if (CollectionUtils.isEmpty(allocatedUsers)) {
            log.warn("规则码:{}下无分配经办的分案结果模型，已分配经办个数{}", ruleCode.getRuleCode(), userModelMap.size());
            return;
        }
        // 初始化各种数据列表，用于存储待处理的案例信息和记录。组装落表数据
        List<MedCaseTurnRecord> caseTurnRecords = new ArrayList<>();
        List<MedCaseInfo> finalCaseInfos = new ArrayList<>();
        MedCaseChangeListRequest changeListRequest = new MedCaseChangeListRequest();
        List<MedCaseChangeListRequest.MedCaseChangeReq> changeReqList = new ArrayList<>();
        // 遍历已分配的用户，处理每个用户的案例分配。
        allocatedUsers.forEach(e -> {
            UserInfoModel userModel = userModelMap.get(e.getHandleId());
            List<CaseInfoModel> caseInfoModelList = e.getCaseInfo();
            log.info("规则码{}，催收员：{},分配到案件数量：{}", ruleCode.getRuleCode(), userModel.getRealName(), caseInfoModelList.size());
            // 获取案件号集合
            Map<String, MedCaseInfo> dbMedCaseInfoMap = optionalCaseNumberPresent(dbCaseInfoList);
            // 处理每个案例，包括完善案例信息、构建案例记录和流转记录等。
            caseInfoModelList.forEach(caseInfoModel -> {
                // 补全案件信息
                MedCaseInfo caseInfo = caseInfoModeToCaseInfo(caseInfoModel, userModel);
                // 获取数据库中案件信息
                MedCaseInfo dbCaseInfo = dbMedCaseInfoMap.get(caseInfoModel.getCaseNumber());
                caseInfo.setBatchNo(dbCaseInfo.getBatchNo());
                // 构建案件流水信息
                MedCaseTurnRecord caseTurnRecord = buildCaseTurnRecord(caseInfo, userModel, curUser, ruleCode,dbCaseInfo);
                finalCaseInfos.add(caseInfo);

                // 案件记录理论均为更新，若已存在调解员则要先转出再转入
                if (dbCaseInfo != null && dbCaseInfo.getMedOperatorId() != null && dbCaseInfo.getDeptId() != null) {
                    // 有主催信息 记录转出流水
                    caseTurnRecords.add(shiftOutCaseTurnRecord(dbCaseInfo, curUser));
                }
                // 再增加转入
                caseTurnRecords.add(caseTurnRecord);

                if (curUser != null) {
                    // 仅仅手工分案换手，需要单独在实时同步到Ares
                    // 构建访问ares的数据MedCaseChangeListRequest.MedCaseChangeReq
                    MedCaseChangeListRequest.MedCaseChangeReq changeReq = getMedCaseChangeReq(caseInfo.getRuleCode(), curUser, changeListRequest, dbCaseInfo, userModel);
                    changeReqList.add(changeReq);
                }
            });
        });

        //案件流转流水
        caseTurnRecordService.saveAllCaseTurnRecord(caseTurnRecords);
        log.info("规则码{}, 案件流转流水入库完成,数量{}", ruleCode.getRuleCode(), caseTurnRecords.size());
        //修改案件信息
        mediateCaseInfoService.batchUpdateAllocatedInfo(finalCaseInfos);
        log.info("规则码{}, 案件记录入库完成,数量{}", ruleCode.getRuleCode(), finalCaseInfos.size());

        // 分案结果信息
        allotResultDetailService.saveAllotResultDetails(finalCaseInfos);
        log.info("规则码{}, 案件分配记录的结果明细完成,数量{}", ruleCode.getRuleCode(), finalCaseInfos.size());
        //保存协议信息
        medContractInfoService.saveAllmedContractInfo(finalCaseInfos);
        log.info("规则码{}, 案件分配立案协议完成,数量{}", ruleCode.getRuleCode(), finalCaseInfos.size());

        //修改ares源信息
        changeListRequest.setReqList(changeReqList);
        aresPlusFeignClient.medCaseChange(changeListRequest);

    }

    /**
     * 构建访问ares的数据MedCaseChangeListRequest.MedCaseChangeReq
     * @param ruleCode              ruleCode
     * @param curUser               curUser
     * @param changeListRequest     changeListRequest
     * @param dbCaseInfo            dbCaseInfo
     * @param userModel             dbCaseInfo
     * @return MedCaseChangeListRequest.MedCaseChangeReq
     */
    private MedCaseChangeListRequest.MedCaseChangeReq getMedCaseChangeReq(String ruleCode, SysUserBO curUser, MedCaseChangeListRequest changeListRequest, MedCaseInfo dbCaseInfo,  UserInfoModel userModel) {
        MedCaseChangeListRequest.MedCaseChangeReq changeReq = changeListRequest.new MedCaseChangeReq();
        changeReq.setMedNo(dbCaseInfo.getMedNo());
        changeReq.setOperatorName(curUser.getRealName());
        changeReq.setOperatorId(curUser.getUserId());
        changeReq.setExpiryDate(dbCaseInfo.getMedExpiryDate());
        changeReq.setAllotStatus("ALLOCATED");
        changeReq.setHandCode(userModel.getHandCode());
        changeReq.setNewDeptId(userModel.getDeptId());
        changeReq.setNewMedOperatorId(userModel.getUserId());
        changeReq.setNewMedOperatorName(userModel.getRealName());
        changeReq.setOldDeptId(dbCaseInfo.getDeptId());
        changeReq.setOldMedOperatorId(dbCaseInfo.getMedOperatorId());
        changeReq.setOldMedOperatorName(dbCaseInfo.getMedOperatorName());
        changeReq.setRuleCode(ruleCode);
        return changeReq;
    }

    /**
     * 获取到的数据库案件更新为Map结构
     * @param dbCaseInfoList 案件记录集合
     * @return Map 案件记录Map
     */
    public Map<String, MedCaseInfo> optionalCaseNumberPresent(List<MedCaseInfo> dbCaseInfoList) {
        Map<String, MedCaseInfo> caseInfoRecordMap = new HashMap<>(dbCaseInfoList.size());
        dbCaseInfoList.forEach(caseInfo -> caseInfoRecordMap.put(caseInfo.getMedSerial(), caseInfo));
        return caseInfoRecordMap;
    }

    /**
     * 获取待分配经办信息
     * @param allocatedUsers 待分配的用户
     * @return 用户信息Map
     */
    public Map<Long, UserInfoModel> buildUserInfoMap(List<AllotRunningModel> allocatedUsers) {
        // 获取待分配经办的ID集合
        List<Long> userIds = allocatedUsers.stream().map(AllotRunningModel::getHandleId).collect(Collectors.toList());
        List<UserInfoModel> userModelList = sysUserService.getAllUserModel(userIds);
        // 构建待分配经办信息Map
        Map<Long, UserInfoModel> userModelMap = userModelList.stream().collect(Collectors.toMap(UserInfoModel::getUserId, Function.identity(), (key1, key2) -> key2));
        log.info("已分配经办信息:{}", JSON.toJSONString(userModelMap));
        return userModelMap;
    }

    /**
     * 设置按键信息分配字段
     * @param caseInfoMode 案件模型
     * @param userModel 待分配经办模型
     * @return MedCaseInfo 调解案件记录
     */
    public MedCaseInfo caseInfoModeToCaseInfo(CaseInfoModel caseInfoMode, UserInfoModel userModel){
        MedCaseInfo medCaseInfo = new MedCaseInfo();
        medCaseInfo.setAllotStatus(MedAllotStatusEnum.ALLOT.getCode());
        // 分配当前时间
        medCaseInfo.setAllotDate(new Date());
        medCaseInfo.setMedSerial(caseInfoMode.getCaseNumber());
        medCaseInfo.setRuleCode(caseInfoMode.getRuleCode());
        medCaseInfo.setMedOperatorId(userModel.getUserId());
        medCaseInfo.setMedOperatorName(userModel.getRealName());
        medCaseInfo.setDeptId(userModel.getDeptId());
        return medCaseInfo;
    }
}
