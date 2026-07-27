package cn.caijiajia.aresplus.application.service.exam;

import cn.caijiajia.aresplus.application.converter.user.ExamConverter;
import cn.caijiajia.aresplus.application.producer.MsgNoticeProducer;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.repository.system.SystemParamRepository;
import cn.caijiajia.aresplus.application.repository.user.ExamRepository;
import cn.caijiajia.aresplus.application.service.EncryptService;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.SendMsgNoticeDTO;
import cn.caijiajia.aresplus.dto.enums.MsgNoticeType;
import cn.caijiajia.aresplus.dto.enums.NoticeMsgName;
import cn.caijiajia.aresplus.dto.enums.NoticeMsgType;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.req.exam.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.exam.*;
import cn.caijiajia.aresplus.dto.vo.exam.ExamQuestionAnswerVo;
import cn.caijiajia.aresplus.dto.vo.exam.ExamQuestionVo;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcExamTaskMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserViolationItemMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.ConstantConfig;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcExamTask;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserViolationItem;
import cn.caijiajia.collectionbase.common.ConstantsConfig;
import cn.caijiajia.collectionbase.common.SystemParamKey;
import cn.caijiajia.collectionbase.enums.*;
import cn.caijiajia.collectioncore.domain.bo.QualityViolationResultMq;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.kbcore.common.dto.common.SpaceCode;
import cn.caijiajia.kbms.common.constant.PaperStatusCode;
import cn.caijiajia.kbms.common.dto.*;
import cn.caijiajia.kbms.common.dto.ExamResult;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


/**
 * ExamService
 */
@Slf4j
@Service
public class ExamService {
    @Resource
    private PlcExamTaskMapper plcExamTaskMapper;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcUserViolationItemMapper plcUserViolationItemMapper;
    @Resource
    private ExamRepository examRepository;
    @Resource
    private ConstantConfigRepository constantConfigRepository;
    @Resource
    private SystemParamRepository systemParamRepository;
    @Resource
    private EncryptService encryptService;
    @Resource
    private ExamKbmsService examKbmsService;
    @Resource
    private MsgNoticeProducer msgNoticeProducer;
    @Resource
    private ExamConverter examConverter;
    @Resource
    private DistributedLock distributedLock;

    /**
     * 添加待考记录
     *
     * @param req req
     * @return CommonResult<ExamCreateResp>
     */
    @Transactional(rollbackFor = Exception.class)
    public CommonResult<ExamCreateResp> createExam(ExamCreateReq req) {
        if (CommonFlag.NO.getCodeStringValue().equals(req.getLockAccount()) && req.getExpireDate() == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "非锁止账号时, 考试有效期必填");
        }

        if (req.getExpireDate() != null && req.getExpireDate().before(DateUtils.getTimeAtStartOfDay(new Date()))) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "考试有效期不能小于当日");
        }

        // 检查考试试卷是否运行中
        try {
            ExamPaper examPaper = examKbmsService.fetchPaper(req.getPaperNo());
            if (PaperStatusCode.ONLINE != examPaper.getStatus()) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.PAPER_NOT_AVAILABLE_ERROR_MSG);
            }

            if (!SpaceCode.POST_LOAN.getSpaceCode().equals(examPaper.getSpaceCode())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.PAPER_NOT_AVAILABLE_ERROR_MSG);
            }
        } catch (CjjClientException e) {
            if (ErrorResponseConstant.PAPER_NOT_EXIST_ERROR_MSG.equals(e.getMessage())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.PAPER_NOT_AVAILABLE_ERROR_MSG);
            }
            throw e;
        } catch (Exception e) {
            log.error("试卷查询异常, 编号: {}", req.getPaperNo(), e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.PAPER_NOT_AVAILABLE_ERROR_MSG);
        }
        // 取消待考记录
        plcExamTaskMapper.updateDelFlgByUserIdAndPaperNo(req.getUserIdList(), req.getPaperNo());
        // 新增考试
        String createdBy = req.getUserModel().getUserId().toString();
        plcExamTaskMapper.batchCreateExam(
                req.getUserIdList(),
                req.getName(),
                req.getLockAccount(),
                req.getExpireDate(),
                req.getPaperNo(),
                createdBy);
        // 锁止账号
        if (CommonFlag.YES.getCodeStringValue().equals(req.getLockAccount())) {
            plcUserMapper.updateAccountStatusByUserId(req.getUserIdList(), AccountStatus.WAIT_LOCK.getCode());
        }

        return CommonResultUtil.success(new ExamCreateResp());
    }

    /**
     * 尝试创建考试
     *
     * @param userName       用户名
     * @param violationItems 违规项
     */
    @Transactional(rollbackFor = Exception.class)
    public void tryCreateExamByQualityViolation(String userName, List<QualityViolationResultMq.ViolationItem> violationItems) {
        // 根据用户名查询用户
        PlcUser plcUser = plcUserMapper.findByUserName(userName);
        if (plcUser == null) {
            log.info("user not exists, userName:{}", userName);
            return;
        }
        Long userId = plcUser.getId();

        // 发送违规提醒消息
        this.sendViolationMsg(userId);

        // 保存违规项
        List<PlcUserViolationItem> plcUserViolationItemList = violationItems.stream()
                .map(violationItem -> {
                    PlcUserViolationItem plcUserViolationItem = new PlcUserViolationItem();
                    plcUserViolationItem.setUserId(userId);
                    plcUserViolationItem.setUseScene(ViolationItemUserScene.VIOLATION.getCode());
                    plcUserViolationItem.setCode(violationItem.getViolationCode());
                    plcUserViolationItem.setName(violationItem.getViolationName());
                    return plcUserViolationItem;
                })
                .collect(Collectors.toList());
        plcUserViolationItemMapper.batchInsertSelective(plcUserViolationItemList);

        // 违规次数
        int violationTimes = Optional.ofNullable(plcUser.getViolationTimes()).orElse(0) + 1;
        // 获取限制次数
        int qualityViolationLimitTimes = this.getQualityViolationLimitTimes();
        log.debug("userId:{},qualityViolationLimitTimes:{}, violationTimes:{}", userId, qualityViolationLimitTimes, violationTimes);
        boolean isNotOverLimit = violationTimes < qualityViolationLimitTimes;
        // 是否不超过限制次数
        if (isNotOverLimit) {
            // 更新用户违规次数
            PlcUser updatePlcUser = new PlcUser();
            updatePlcUser.setId(userId);
            updatePlcUser.setViolationTimes(violationTimes);
            int row = plcUserMapper.updateByPrimaryKeyHints(updatePlcUser, new Hints<>().ignoreNullValue(true));
            if (row == 0) {
                log.error("update user violation times error, userId:{}", userId);
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "更新用户失败");
            }
            return;
        }

        // 设置账号待锁定
        PlcUser updatePlcUser = new PlcUser();
        updatePlcUser.setId(userId);
        updatePlcUser.setViolationTimes(violationTimes);
        // 账号是否已经锁定中
        String accountStatus = plcUser.getAccountStatus();
        boolean isLocking = AccountStatus.WAIT_LOCK.getCode().equals(accountStatus)
                || AccountStatus.LOCKED.getCode().equals(accountStatus);
        if (!isLocking) {
            // 超过限制次数, 更新账号待锁止
            updatePlcUser.setAccountStatus(AccountStatus.WAIT_LOCK.getCode());
        }
        int row = plcUserMapper.updateByPrimaryKeyHints(updatePlcUser, new Hints<>().ignoreNullValue(true));
        if (row == 0) {
            log.error("update user lock error, userId:{}", userId);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "更新用户失败");
        }
        // 是否存在待考任务
        PlcExamTask plcExamTask = plcExamTaskMapper.getLatestWaitExamTaskId(userId, true);
        if (plcExamTask != null) {
            log.debug("user has wait exam task, userId:{}", userId);
            return;
        }
        // 添加待考任务
        plcExamTask = new PlcExamTask();
        plcExamTask.setName(ExamReason.VIOLATION.getDesc());
        plcExamTask.setType(cn.caijiajia.collectionbase.enums.ExamType.TEMP.getCode());
        plcExamTask.setReason(ExamReason.VIOLATION.getCode());
        plcExamTask.setQuestionLimit(10);
        plcExamTask.setLockAccount(CommonFlag.YES.getCodeStringValue());
        plcExamTask.setStatus(ExamStatus.WAIT.getCode());
        plcExamTask.setUserId(userId);
        plcExamTask.setUserName(userName);
        plcExamTask.setCreatedBy(userId.toString());
        plcExamTask.setUpdatedBy(userId.toString());
        row = plcExamTaskMapper.insertSelective(plcExamTask);
        if (row == 0) {
            log.error("add exam task error, userId:{}", userId);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "生成考试失败！");
        }
        log.info("add exam task, userId:{},row:{}", userId, row);
    }

    /**
     * 检查并且获取考试
     *
     * @param req req
     * @return CommonResult<ExamCheckAndGetResp>
     */
    public CommonResult<ExamCheckAndGetResp> checkAndGetExam(ExamCheckAndGetReq req) {
        Long userId = req.getUserId();
        // 账号状态是否被锁定
        Boolean isLocked = req.getIsLocked();
        // 获取最近的待考试任务
        PlcExamTask plcExamTask = examRepository.getLatestWaitExamTask(userId, isLocked);
        if (plcExamTask == null) {
            // 没有待考试任务
            return CommonResultUtil.success();
        }
        // 组装返回
        ExamCheckAndGetResp resp = new ExamCheckAndGetResp();
        // 考试Token
        String examToken = encryptService.encrypt(plcExamTask.getId());
        resp.setExamToken(examToken);
        // 考试名称
        resp.setExamName(plcExamTask.getName());
        return CommonResultUtil.success(resp);
    }

    /**
     * 开始考试
     *
     * @param req req
     * @return CommonResult<ExamStartResp>
     */
    public CommonResult<ExamStartResp> startExam(ExamStartReq req) {
        // 查询考试任务
        PlcExamTask plcExamTask = this.decryptAndGet(req.getExamToken());
        Long userId = plcExamTask.getUserId();
        // 加锁
        String key = RedisLockKey.EXAM_START.getCode() + userId;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            // 锁失败
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.BUSY_OPERATION_MSG);
        }
        try {
            // 校验
            this.checkBeforeStart(plcExamTask);
            // 获取题目标签
            String questionLabel = this.getQuestionLabel(plcExamTask);
            plcExamTask.setQuestionLabel(questionLabel);
            // 调用知识库创建
            CreateExamInfo createExamInfo = examKbmsService.createKbmsExam(plcExamTask);
            // 更新考试任务状态
            Long examTaskId = plcExamTask.getId();
            String examNo = createExamInfo.getExamNo();
            examRepository.updateForStartExam(examTaskId, examNo, questionLabel, userId);
            // 组装返回结果
            ExamStartResp resp = new ExamStartResp();
            resp.setExamNo(examNo);
            resp.setPaperTitle(plcExamTask.getName());
            resp.setType(plcExamTask.getType());
            ExamRecordPaper examRecordPaper = createExamInfo.getExamRecordPaper();
            resp.setPassMark(examRecordPaper.getPassMark());
            resp.setExpireDate(plcExamTask.getExpireDate());
            resp.setQuestions(this.assembleQuestions(examRecordPaper.getQuestions()));
            return CommonResultUtil.success(resp);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 获取考试试卷
     *
     * @param req req
     * @return ExamInfoResp
     */
    public CommonResult<ExamInfoResp> getExam(ExamInfoReq req) {
        // 查询考试任务
        PlcExamTask plcExamTask = this.decryptAndGet(req.getExamToken());
        // 当前考试编号一致性检查
        String examNo = plcExamTask.getExamNo();
        this.checkExamNoEqual(examNo, plcExamTask);
        // 调用知识库查询
        ExamRecord examRecord = examKbmsService.fetchKbmsExamRecord(examNo);
        // 组装返回结果
        ExamInfoResp resp = new ExamInfoResp();
        resp.setExamNo(examNo);
        resp.setPaperTitle(plcExamTask.getName());
        resp.setType(plcExamTask.getType());
        ExamRecordPaper examRecordPaper = examRecord.getPaperContent();
        resp.setPassMark(examRecordPaper.getPassMark());
        resp.setExpireDate(plcExamTask.getExpireDate());
        // 转换为考试结果
        ExamResult examResult = examRecord.toExamResult();
        // 是否已经提交过考试
        if (examResult == null) {
            resp.setQuestions(this.assembleQuestions(examRecordPaper.getQuestions()));
        } else {
            // 考试得分
            resp.setEarnedScore(examResult.getEarnedScore());
            // 回答内容
            List<ExamResult.QuestionResult> questionResultList = examResult.getQuestionResultList();
            if (CollectionUtils.isEmpty(questionResultList)) {
                resp.setQuestions(this.assembleQuestions(examRecordPaper.getQuestions()));
            } else {
                resp.setQuestions(this.assembleQuestions(examRecordPaper.getQuestions(), questionResultList));
            }
        }
        String result = plcExamTask.getResult();
        if (StringUtils.isNotBlank(result)) {
            resp.setResult(result);
        }
        return CommonResultUtil.success(resp);
    }

    /**
     * 提交考试试卷
     *
     * @param req req
     * @return CommonResult<ExamSubmitResp>
     */
    public CommonResult<ExamSubmitResp> submitExam(ExamSubmitReq req) {
        // 查询考试任务
        PlcExamTask plcExamTask = this.decryptAndGet(req.getExamToken());
        Long userId = plcExamTask.getUserId();
        // 加锁
        String key = RedisLockKey.EXAM_SUBMIT.getCode() + userId;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            // 锁失败
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.BUSY_OPERATION_MSG);
        }
        try {
            // 校验
            this.checkBeforeSubmit(req, plcExamTask);
            // 调用知识库阅卷
            ExamResult examResult = examKbmsService.submitKbmsExam(plcExamTask, req);
            // 考试是否通过（临时考试无值）
            Boolean passed = examResult.getPassed();
            // 是否临时考试
            String type = plcExamTask.getType();
            List<ExamResult.QuestionResult> questionResultList = examResult.getQuestionResultList();
            if (cn.caijiajia.collectionbase.enums.ExamType.TEMP.getCode().equals(type)) {
                // 临时考试是否通过：所有题目答对
                passed = questionResultList.stream()
                        .allMatch(questionResult -> questionResult.getAnswerCorrect() != null
                                && questionResult.getAnswerCorrect());
            }
            // 更新考试任务状态
            String result = examRepository.updateForSubmitExam(plcExamTask, passed);
            // 组装返回结果
            ExamSubmitResp resp = new ExamSubmitResp();
            resp.setEarnedScore(examResult.getEarnedScore());
            resp.setResult(result);
            resp.setQuestionResults(this.assembleQuestionResults(questionResultList));
            return CommonResultUtil.success(resp);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 检查开始考试前的条件
     *
     * @param plcExamTask 考试任务
     */
    private void checkBeforeStart(PlcExamTask plcExamTask) {
        // 检查考试任务的状态和有效性
        this.checkExamEffect(plcExamTask);
    }

    /**
     * 检查提交考试前的条件
     *
     * @param req         req
     * @param plcExamTask 考试任务
     */
    private void checkBeforeSubmit(ExamSubmitReq req, PlcExamTask plcExamTask) {
        // 检查考试是否结束
        String status = plcExamTask.getStatus();
        if (ExamStatus.DONE.getCode().equals(status)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_SUBMIT_TWICE_ERROR_MSG);
        }
        // 检查考试任务的状态和有效性
        this.checkExamEffect(plcExamTask);
        // 当前考试编号一致性检查
        this.checkExamNoEqual(req.getExamNo(), plcExamTask);
    }

    /**
     * 检查考试任务的状态和有效性
     *
     * @param plcExamTask 考试任务
     */
    private void checkExamEffect(PlcExamTask plcExamTask) {
        // 检查考试通过
        String result = plcExamTask.getResult();
        if (cn.caijiajia.collectionbase.enums.ExamResult.PASS.getCode().equals(result)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_PASS_SUBMIT_TWICE_ERROR_MSG);
        }
        // 检查考试取消
        String status = plcExamTask.getStatus();
        if (ExamStatus.CANCEL.getCode().equals(status)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_CANCEL_ERROR_MSG);
        }
        // 检查考试是否过期
        Date expireDate = plcExamTask.getExpireDate();
        Date todayStart = DateUtils.getTimeAtStartOfDay(new Date());
        if (expireDate != null && todayStart.after(expireDate)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_EXPIRE_SUBMIT_ERROR_MSG);
        }
    }

    /**
     * 检查当前考试编号是否与考试任务中的编号匹配
     *
     * @param currentExamNo 当前考试编号
     * @param plcExamTask   考试任务
     */
    private void checkExamNoEqual(String currentExamNo, PlcExamTask plcExamTask) {
        // 检查考试是否开始过
        String examNo = plcExamTask.getExamNo();
        if (StringUtils.isBlank(examNo)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_NOT_START_ERROR_MSG);
        }
        // 检查考试编号是否匹配
        if (!examNo.equals(currentExamNo)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_EXPIRE_ERROR_MSG);
        }
    }

    /**
     * 解密考试Token并获取考试任务
     *
     * @param examToken 考试Token
     * @return PlcExamTask
     */
    private PlcExamTask decryptAndGet(String examToken) {
        // 解密考试Token
        Long examTaskId = encryptService.decrypt(examToken);
        if (examTaskId == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_TASK_NOT_EXIST_ERROR_MSG);
        }
        // 查询考试任务
        PlcExamTask plcExamTask = plcExamTaskMapper.selectByPrimaryKey(examTaskId);
        if (plcExamTask == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_TASK_NOT_EXIST_ERROR_MSG);
        }
        return plcExamTask;
    }

    /**
     * 组装问题
     *
     * @param questions 试题列表
     * @return List<ExamQuestionVo>
     */
    private List<ExamQuestionVo> assembleQuestions(List<PaperQuestion> questions) {
        return examConverter.toExamQuestionVo(questions);
    }

    /**
     * 组装问题
     *
     * @param questions          试题列表
     * @param questionResultList 回答内容
     * @return List<ExamQuestionVo>
     */
    private List<ExamQuestionVo> assembleQuestions(List<PaperQuestion> questions, List<ExamResult.QuestionResult> questionResultList) {
        Map<String, ExamResult.QuestionResult> quNoAndQuestionResultMap = questionResultList.stream().collect(Collectors.toMap(ExamResult.QuestionResult::getQuNo, question -> question,
                (k1, k2) -> k2));
        return questions.stream()
                .map(question -> {
                    ExamQuestionVo examQuestionVo = examConverter.toExamQuestionVo(question);
                    // 获取回答
                    ExamResult.QuestionResult questionResult = quNoAndQuestionResultMap.get(question.getQuNo());
                    if (questionResult != null) {
                        examQuestionVo.setAnswerOptCaptions(questionResult.getAnswerOptCaptions());
                        examQuestionVo.setIsCorrect(Boolean.TRUE.equals(questionResult.getAnswerCorrect()) ? CommonFlag.YES.getCodeStringValue() : CommonFlag.NO.getCodeStringValue());
                    }
                    // 正确答案
                    examQuestionVo.setCorrectOptCaptions(question.getCorrectOptCaptions());
                    return examQuestionVo;
                }).collect(Collectors.toList());
    }

    /**
     * 组装回答结果
     *
     * @param questionResultList 问题结果列表
     * @return List<ExamQuestionAnswerVo>
     */
    private List<ExamQuestionAnswerVo> assembleQuestionResults(List<ExamResult.QuestionResult> questionResultList) {
        return examConverter.toExamQuestionAnswerVo(questionResultList);
    }

    /**
     * 获取题目标签
     *
     * @param plcExamTask 考试任务
     * @return String
     */
    private String getQuestionLabel(PlcExamTask plcExamTask) {
        String type = plcExamTask.getType();
        // 仅临时小考，使用质检违规考点
        if (!ExamType.TEMP.getCode().equals(type)) {
            return null;
        }
        // 获取考点
        Long userId = plcExamTask.getUserId();
        Set<String> userViolationItemNameSet = plcUserViolationItemMapper.selectByUserIdAndScene(userId, ViolationItemUserScene.VIOLATION.getCode());
        if (CollectionUtils.isEmpty(userViolationItemNameSet)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.VIOLATION_NOT_FOUND_ERROR_MSG);
        }
        return String.join(Constants.COMMA_EN, userViolationItemNameSet);
    }

    /**
     * 发送违规提醒消息
     *
     * @param userId 用户Id
     */
    private void sendViolationMsg(Long userId) {
        Date now = new Date();
        SendMsgNoticeDTO sendMsgNoticeDTO = new SendMsgNoticeDTO();
        sendMsgNoticeDTO.setNoticeType(MsgNoticeType.BUSINESS);
        sendMsgNoticeDTO.setUserId(userId);
        sendMsgNoticeDTO.setNoticeTime(now);
        sendMsgNoticeDTO.setMsgType(NoticeMsgType.IMPORTANT_REMINDER);
        sendMsgNoticeDTO.setMsgName(NoticeMsgName.VIOLATION_REMINDER);
        sendMsgNoticeDTO.setMsgContent("您于" + DateUtils.convert2Str(now, DateUtils.YYYY_MM_DD_HH_MM_SS) + "收到了一次一、二级的质检违规确认，多次违规将被强制参与培训和考试，请规范催收！");
        msgNoticeProducer.sendMsgNotice(sendMsgNoticeDTO);
    }

    /**
     * 是否免考
     *
     * @param userName 用户名
     * @return boolean true 免考, false 不免考
     */
    public boolean isExemption(String userName) {
        List<ConstantConfig> constantConfigList = constantConfigRepository.queryConstantByParamCache(ConstantsConfig.EXEMPTION_LIST, userName);
        return CollectionUtils.isNotEmpty(constantConfigList);
    }

    /**
     * 获取质检违规考试产生所需违规次数
     *
     * @return int
     */
    private int getQualityViolationLimitTimes() {
        String paramValue = systemParamRepository.findParamValueByParamCode(SystemParamKey.QUALITY_VIOLATION_LIMIT_TIMES);
        try {
            return Integer.parseInt(paramValue);
        } catch (NumberFormatException e) {
            log.error("parse error,paramValue:{}", paramValue, e);
            return 3; // 默认值
        }
    }
}
