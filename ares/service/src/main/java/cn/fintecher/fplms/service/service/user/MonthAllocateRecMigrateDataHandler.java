package cn.fintecher.fplms.service.service.user;

import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.MonthAllocatedRecord;
import cn.fintecher.fplms.entity.domain.QMonthAllocatedRecord;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.dto.UserMigrateDataInputDTO;
import cn.fintecher.fplms.service.dto.UserMigrateDataOutputDTO;
import cn.fintecher.fplms.service.dto.UserMigratePrivateDataDTO;
import cn.fintecher.fplms.service.dto.UserMigratePublicDataDTO;
import cn.fintecher.fplms.service.repository.HandleRepository;
import cn.fintecher.fplms.service.repository.MonthAllocatedRecRepository;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 月度分案记录迁移
 *
 * @author shijianpeng
 */
@Service
public class MonthAllocateRecMigrateDataHandler extends AbstractUserMigrateDataHandler {
    private final Logger logger = LoggerFactory.getLogger(MonthAllocateRecMigrateDataHandler.class);
    @Resource
    private MonthAllocatedRecRepository monthAllocatedRecRepository;
    @Resource
    private HandleRepository handleRepository;

    @Override
    protected List<MigrateDataErrorCode> checkAndPreparePrivateData(UserMigratePublicDataDTO publicData,
                                                                    UserMigratePrivateDataDTO privateData,
                                                                    UserMigrateDataInputDTO inputData) {
        // errorCode
        List<MigrateDataErrorCode> errorCodeList = new ArrayList<>();
        User sourceUser = publicData.getSourceUser();
        User targetUser = publicData.getTargetUser();
        if (ProfessionalStatus.DIMISSION.equals(targetUser.getUserStatus())) {
            errorCodeList.add(MigrateDataErrorCode.TARGET_USER_PROFESSIONAL_STATUS_ERROR);
        }
        // ruleCode
        Long sourceUserId = sourceUser.getId();
        Long targetUserId = targetUser.getId();
        Set<String> sourceUserRuleCodeSet = Optional.ofNullable(handleRepository.findRuleCodeByUserId(sourceUserId))
                .orElse(Collections.emptySet());
        Set<String> targetUserRuleCodeSet = Optional.ofNullable(handleRepository.findRuleCodeByUserId(targetUserId))
                .orElse(Collections.emptySet());
        if (CollectionUtils.isEmpty(sourceUserRuleCodeSet)) {
            errorCodeList.add(MigrateDataErrorCode.SOURCE_USER_ROLE_CODE_MISS);
        }
        if (CollectionUtils.isEmpty(targetUserRuleCodeSet)) {
            errorCodeList.add(MigrateDataErrorCode.TARGET_USER_ROLE_CODE_MISS);
        }
        if (sourceUserRuleCodeSet.size() != targetUserRuleCodeSet.size() || !sourceUserRuleCodeSet.containsAll(targetUserRuleCodeSet)) {
            errorCodeList.add(MigrateDataErrorCode.USER_ROLE_CODE_DIFFERENT);
        }
        // month allocated record
        List<MonthAllocatedRecord> sourceMonthAllocatedRecList = this.findMonthAllocatedRec(sourceUserId,
                sourceUserRuleCodeSet);
        List<MonthAllocatedRecord> targetMonthAllocatedRecList = this.findMonthAllocatedRec(targetUserId,
                targetUserRuleCodeSet);
        privateData.setSourceMonthAllocatedRecList(sourceMonthAllocatedRecList);
        privateData.setTargetMonthAllocatedRecList(targetMonthAllocatedRecList);
        if (CollectionUtils.isEmpty(sourceMonthAllocatedRecList)) {
            errorCodeList.add(MigrateDataErrorCode.SOURCE_USER_MONTH_ALLOCATED_RECORD_MISS);
        }
        if (CollectionUtils.isEmpty(targetMonthAllocatedRecList)) {
            errorCodeList.add(MigrateDataErrorCode.TARGET_USER_MONTH_ALLOCATED_RECORDE_MISS);
        }
        if (sourceMonthAllocatedRecList.size() != targetMonthAllocatedRecList.size()) {
            errorCodeList.add(MigrateDataErrorCode.USER_MONTH_ALLOCATED_RECORD_SIZE_DIFFERENT);
        }
        logger.info("errorCode:{}", errorCodeList);
        return errorCodeList;
    }

    @Override
    protected void migrateData(UserMigratePublicDataDTO publicData,
                               UserMigratePrivateDataDTO privateData,
                               UserMigrateDataInputDTO inputData,
                               UserMigrateDataOutputDTO outputData) {
        List<MonthAllocatedRecord> sourceMonthAllocatedRecList = privateData.getSourceMonthAllocatedRecList();
        List<MonthAllocatedRecord> targetMonthAllocatedRecList = privateData.getTargetMonthAllocatedRecList();
        assert sourceMonthAllocatedRecList != null;
        assert targetMonthAllocatedRecList != null;
        Map<String, List<MonthAllocatedRecord>> sourceMonthAllocatedRecMap = sourceMonthAllocatedRecList.stream()
                .collect(Collectors.groupingBy(MonthAllocatedRecord::getRuleCode));
        Date now = new Date();
        UserModel userModel = publicData.getUserModel();
        assert userModel != null;
        targetMonthAllocatedRecList.forEach(targetMonthAllocatedRecord -> {
            List<MonthAllocatedRecord> sourceMonthAllocatedRecordList =
                    sourceMonthAllocatedRecMap.get(targetMonthAllocatedRecord.getRuleCode());
            if (CollectionUtils.isNotEmpty(sourceMonthAllocatedRecordList)) {
                MonthAllocatedRecord sourceMonthAllocatedRecord = sourceMonthAllocatedRecordList.get(0);
                Long sourceId = sourceMonthAllocatedRecord.getId();
                BigDecimal sourceAllocatedAmount = sourceMonthAllocatedRecord.getAllocatedAmount();
                Integer sourceAllocatedNumber = sourceMonthAllocatedRecord.getAllocatedNumber();
                Long targetId = targetMonthAllocatedRecord.getId();
                BigDecimal targetAllocatedAmount = targetMonthAllocatedRecord.getAllocatedAmount();
                Integer targetAllocatedNumber = targetMonthAllocatedRecord.getAllocatedNumber();
                logger.info("sourceId:{},sourceAllocatedAmount:{},sourceAllocatedNumber:{}," +
                                "targetId:{},targetAllocatedAmount:{},targetAllocatedNumber:{}",
                        sourceId, sourceAllocatedAmount, sourceAllocatedNumber,
                        targetId, targetAllocatedAmount, targetAllocatedNumber);
                targetMonthAllocatedRecord.setAllocatedAmount(sourceAllocatedAmount);
                targetMonthAllocatedRecord.setAllocatedNumber(sourceAllocatedNumber);
                targetMonthAllocatedRecord.setUpdatedAt(now);
                targetMonthAllocatedRecord.setUpdatedName(userModel.getRealName());
            }
        });
        monthAllocatedRecRepository.saveAll(targetMonthAllocatedRecList);
    }

    @Override
    protected MigrateDataType getMigrateDataType() {
        return MigrateDataType.MONTH_ALLOCATED_REC;
    }

    /**
     * 根据用户Id、规则码查询月度分案记录
     *
     * @param userId       userId
     * @param ruleCodeList ruleCodeList
     * @return List<MonthAllocatedRecord>
     */
    private List<MonthAllocatedRecord> findMonthAllocatedRec(Long userId, Collection<String> ruleCodeList) {
        // now
        LocalDate now = LocalDate.now();
        // query
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QMonthAllocatedRecord.monthAllocatedRecord.userId.eq(userId))
                .and(QMonthAllocatedRecord.monthAllocatedRecord.ruleCode.in(ruleCodeList))
                .and(QMonthAllocatedRecord.monthAllocatedRecord.allocatedYear.eq(now.getYear()))
                .and(QMonthAllocatedRecord.monthAllocatedRecord.allocatedMonth.eq(now.getMonthValue()))
                .and(QMonthAllocatedRecord.monthAllocatedRecord.turnProperty.eq(TurnProperty.MAJOR));
        return IterableUtils.toList(monthAllocatedRecRepository.findAll(booleanBuilder));
    }

}
