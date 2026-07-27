package cn.caijiajia.themis.application.service.law;

import cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel;
import cn.caijiajia.collectionbase.algorithm.model.CaseInfoModel;
import cn.caijiajia.collectionbase.algorithm.model.UserInfoModel;
import cn.caijiajia.themis.application.manager.law.LawCaseTurnManager;
import cn.caijiajia.themis.application.model.CaseAllotUpdateWrapper;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.domain.enums.LawAllotStatusEnum;
import cn.caijiajia.themis.domain.enums.LawCaseTurnAction;
import cn.caijiajia.themis.domain.enums.LawCaseTurnType;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseTurnRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseTurnRecord;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 法诉案件分配服务
 * 负责案件分配后的数据处理和持久化
 *
 * @author Claude Code
 * @date 2026-02-03
 */
@Slf4j
@Service
public class LawCaseAllocatedService {

    @Resource
    private LawCaseInfoDAO lawCaseInfoDAO;

    @Resource
    private LawCaseTurnRecordDAO lawCaseTurnRecordDAO;

    /**
     * 批量处理案件分配结果
     * 包括更新案件信息和插入转案记录
     *
     * @param batchWrappers 批量包装对象列表
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void batchHandle(List<CaseAllotUpdateWrapper> batchWrappers) {
        // 提取当前批次的案件更新信息和转案记录
        List<LawCaseInfo> batchUpdateCaseInfoList = new ArrayList<>();
        List<LawCaseTurnRecord> batchTurnRecords = new ArrayList<>();

        for (CaseAllotUpdateWrapper wrapper : batchWrappers) {
            batchUpdateCaseInfoList.add(wrapper.getUpdateCaseInfo());
            if (CollectionUtils.isNotEmpty(wrapper.getTurnRecords())) {
                batchTurnRecords.addAll(wrapper.getTurnRecords());
            }
        }

        // 批量更新案件信息
        if (CollectionUtils.isNotEmpty(batchUpdateCaseInfoList)) {
            lawCaseInfoDAO.batchUpdateSelectiveByOrderNo(batchUpdateCaseInfoList);
        }

        // 批量插入转案记录
        if (CollectionUtils.isNotEmpty(batchTurnRecords)) {
            lawCaseTurnRecordDAO.batchInsert(batchTurnRecords);
        }
    }

    /**
     * 构建案件更新包装对象列表
     *
     * @param allocatedUsers 分配结果
     * @param caseInfoMap    案件信息映射��
     * @param userModelMap   用户信息映射表
     * @return 案件更新包装对象列表
     */
    public List<CaseAllotUpdateWrapper> buildCaseUpdateWrappers(List<AllotRunningModel> allocatedUsers,
                                                                  Map<String, List<LawCaseInfo>> caseInfoMap,
                                                                  Map<Long, UserInfoModel> userModelMap) {
        List<CaseAllotUpdateWrapper> updateWrappers = new ArrayList<>();
        Date allotDate = new Date();
        SysUserBO sysUserBO = UserContext.get();
        // 获取分配的跟进人信息
        // 处理该用户分配到的所有案件
        allocatedUsers.forEach(allotRunningModel -> {
            List<CaseInfoModel> allocatedCases = allotRunningModel.getCaseInfo();
            if (CollectionUtils.isEmpty(allocatedCases)) {
                return;
            }
            UserInfoModel userInfoModel = userModelMap.get(allotRunningModel.getHandleId());
            if (userInfoModel == null) {
                log.warn("law allot: user not found, userId:{}", allotRunningModel.getHandleId());
                return;
            }
            String operatorName = userInfoModel.getRealName();
            Long operatorId = userInfoModel.getUserId();
            log.info("law allot: user:{}, allocated cases count:{}", operatorName, allocatedCases.size());
            for (CaseInfoModel caseInfoModel : allocatedCases) {
                String uid = caseInfoModel.getUid();
                List<LawCaseInfo> caseInfoList = caseInfoMap.get(uid);
                if (CollectionUtils.isEmpty(caseInfoList)) {
                    log.warn("law allot: case not found in map, uid:{}", uid);
                    continue;
                }
                caseInfoList.forEach(caseInfo -> {
                    // 构建案件更新信息
                    LawCaseInfo updateInfo = new LawCaseInfo();
                    updateInfo.setOrderNo(caseInfo.getOrderNo());
                    updateInfo.setOperatorName(operatorName);
                    updateInfo.setOperatorId(operatorId);
                    updateInfo.setAllotStatus(LawAllotStatusEnum.ALLOT.getCode());
                    updateInfo.setAllotDate(allotDate);
                    updateInfo.setUpdatedBy(sysUserBO.getUserName());

                    // 构建转案记录列表
                    List<LawCaseTurnRecord> turnRecords = buildTurnRecords(caseInfo, operatorId, operatorName, allotDate, sysUserBO.getUserName());

                    // 创建包装对象
                    CaseAllotUpdateWrapper wrapper = new CaseAllotUpdateWrapper(caseInfo.getId(), updateInfo, turnRecords);
                    updateWrappers.add(wrapper);
                });
            }
        });

        return updateWrappers;
    }

    /**
     * 构建转案记录
     *
     * @param caseInfo     案件信息
     * @param operatorId   新经办人ID
     * @param operatorName 新经办人姓名
     * @param allotDate    分配日期
     * @param updatedBy    更新人
     * @return 转案记录列表
     */
    private List<LawCaseTurnRecord> buildTurnRecords(LawCaseInfo caseInfo, Long operatorId, String operatorName,
                                                      Date allotDate, String updatedBy) {
        List<LawCaseTurnRecord> turnRecords = new ArrayList<>();
        String oldOperatorName = caseInfo.getOperatorName();
        if (StringUtils.isNotBlank(oldOperatorName) && oldOperatorName.equals(operatorName)) {
            return turnRecords;
        }
        boolean isAllocated = StringUtils.isNotBlank(oldOperatorName)
                && LawAllotStatusEnum.ALLOT.getCode().equals(caseInfo.getAllotStatus());

        // 如果案件已分配，先添加转出记录
        if (isAllocated) {
            LawCaseTurnRecord turnOutRecord = LawCaseTurnManager.getLawCaseTurnRecord(
                    caseInfo, LawCaseTurnType.TURN_OUT, LawCaseTurnAction.ALLOCATE, updatedBy);
            turnOutRecord.setOperatorId(caseInfo.getOperatorId());
            turnOutRecord.setOperatorName(oldOperatorName);
            turnOutRecord.setAllotDate(caseInfo.getAllotDate());
            turnRecords.add(turnOutRecord);
        }

        // 添加转入记录
        LawCaseTurnRecord turnInRecord = LawCaseTurnManager.getLawCaseTurnRecord(
                caseInfo, LawCaseTurnType.TURN_IN, LawCaseTurnAction.ALLOCATE, updatedBy);
        turnInRecord.setOperatorId(operatorId);
        turnInRecord.setOperatorName(operatorName);
        turnInRecord.setAllotDate(allotDate);
        turnRecords.add(turnInRecord);

        return turnRecords;
    }
}
