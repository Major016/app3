package cn.caijiajia.aresplus.application.repository.user;

import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcExamTaskMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserViolationItemMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcExamTask;
import cn.caijiajia.collectionbase.enums.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;

/**
 * ExamRepository
 *
 * @author shijianepng
 */
@Service
public class ExamRepository {
    @Resource
    private PlcExamTaskMapper plcExamTaskMapper;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcUserViolationItemMapper plcUserViolationItemMapper;

    /**
     * 开始考试更新数据
     *
     * @param examTaskId    考试任务Id
     * @param examNo        考试编号
     * @param questionLabel 题目标签
     * @param userId        更新人
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateForStartExam(Long examTaskId, String examNo, String questionLabel, Long userId) {
        PlcExamTask updatePlcExamTask = new PlcExamTask();
        updatePlcExamTask.setId(examTaskId);
        updatePlcExamTask.setQuestionLabel(questionLabel);
        updatePlcExamTask.setStatus(ExamStatus.EXAMING.getCode());
        updatePlcExamTask.setResult(StringUtils.EMPTY);
        updatePlcExamTask.setStartTime(new Date());
        updatePlcExamTask.setExamNo(examNo);
        updatePlcExamTask.setUpdatedBy(userId.toString());
        int row = plcExamTaskMapper.updateByPrimaryKeySelective(updatePlcExamTask);
        if (row == 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_START_ERROR_MSG);
        }
    }

    /**
     * 提交考试更新数据
     *
     * @param plcExamTask 考试任务
     * @param passed      考试是否通过
     * @return String
     */
    @Transactional(rollbackFor = Exception.class)
    public String updateForSubmitExam(PlcExamTask plcExamTask, Boolean passed) {
        Long examTaskId = plcExamTask.getId();
        Long userId = plcExamTask.getUserId();
        // 考试结果
        String result = Boolean.TRUE.equals(passed) ? ExamResult.PASS.getCode() : ExamResult.NOT_PASS.getCode();
        // 更新考试
        PlcExamTask updatePlcExamTask = new PlcExamTask();
        updatePlcExamTask.setId(examTaskId);
        updatePlcExamTask.setStatus(ExamStatus.DONE.getCode());
        updatePlcExamTask.setResult(result);
        updatePlcExamTask.setUpdatedBy(userId.toString());
        int row = plcExamTaskMapper.updateByPrimaryKeySelective(updatePlcExamTask);
        // 考试是否通过
        String lockAccount = plcExamTask.getLockAccount();
        if (Boolean.TRUE.equals(passed) && CommonFlag.YES.getCodeStringValue().equals(lockAccount)) {
            // 解锁账号
            row = plcUserMapper.unlockUserById(userId, AccountStatus.NORMAL.getCode());
            if (row == 0) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_START_ERROR_MSG);
            }
            // 临时考试
            if (ExamType.TEMP.getCode().equals(plcExamTask.getType())) {
                // 删除用户违规项
                plcUserViolationItemMapper.deleteByUserIdAndUseScene(userId, ViolationItemUserScene.VIOLATION.getCode());
            }
        }
        if (row == 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_START_ERROR_MSG);
        }
        return result;
    }

    /**
     * 获取最新的待考试任务
     *
     * @param userId   用户Id
     * @param isLocked 是否锁定
     * @return PlcExamTask
     */
    public PlcExamTask getLatestWaitExamTask(Long userId, Boolean isLocked) {
        return plcExamTaskMapper.getLatestWaitExamTaskId(userId, isLocked);
    }

}
