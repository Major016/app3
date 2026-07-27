package cn.caijiajia.aresplus.application.service.exam;

import cn.caijiajia.aresplus.application.converter.user.ExamConverter;
import cn.caijiajia.aresplus.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.aresplus.application.service.aop.HttpClientApiKey;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.req.exam.ExamSubmitQuestionReq;
import cn.caijiajia.aresplus.dto.req.exam.ExamSubmitReq;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcExamTask;
import cn.caijiajia.kbcore.common.dto.common.SpaceCode;
import cn.caijiajia.kbcore.common.req.CommonReq;
import cn.caijiajia.kbcore.common.req.DataQueryReq;
import cn.caijiajia.kbcore.common.resp.SingleDataResp;
import cn.caijiajia.kbms.common.constant.ExamType;
import cn.caijiajia.kbms.common.constant.KbmsErrorCode;
import cn.caijiajia.kbms.common.constant.ShuffleType;
import cn.caijiajia.kbms.common.dto.*;
import cn.caijiajia.kbms.feignclient.KbmsFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * ExamKbmsService
 */
@Slf4j
@Service
public class ExamKbmsService {
    @Resource
    private KbmsFeignClient kbmsFeignClient;
    @Resource
    private ExamConverter examConverter;

    /**
     * 调用知识库获取试卷
     *
     * @param paperNo 试卷号
     * @return ExamPaper
     */
    public ExamPaper fetchPaper(String paperNo) {
        FetchPaperCond fetchPaperCond = new FetchPaperCond();
        fetchPaperCond.setPaperNo(paperNo);
        fetchPaperCond.setFetchQuestion(false);
        DataQueryReq<FetchPaperCond> dataQueryReq = new DataQueryReq<>(fetchPaperCond);
        SingleDataResp<ExamPaper> resp = kbmsFeignClient.fetchPaper(dataQueryReq);
        // 校验
        ExamPaper examPaper = this.checkKbmsResp(resp, ErrorResponseConstant.PAPER_NOT_EXIST_ERROR_MSG);
        if (examPaper == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.PAPER_NOT_EXIST_ERROR_MSG);
        }
        return examPaper;
    }

    /**
     * 调用知识库创建考试
     *
     * @param plcExamTask 考试任务
     * @return CreateExamInfo
     */
    @HttpClientApiConfig(key = HttpClientApiKey.START_EXAM)
    public CreateExamInfo createKbmsExam(PlcExamTask plcExamTask) {
        CreateExamCtx createExamCtx = new CreateExamCtx();
        createExamCtx.setPaperNo(plcExamTask.getPaperNo());
        createExamCtx.setSpaceCode(SpaceCode.POST_LOAN.getSpaceCode());
        createExamCtx.setExamType(this.getExamType(plcExamTask.getType()));
        createExamCtx.setShuffleType(this.getShuffleType(plcExamTask.getType()));
        createExamCtx.setTagList(this.assembleTagList(plcExamTask.getQuestionLabel()));
        createExamCtx.setMaxQuestionNum(plcExamTask.getQuestionLimit());
        createExamCtx.setUid(plcExamTask.getUserName());
        SingleDataResp<CreateExamInfo> singleDataResp = kbmsFeignClient.createExam(CommonReq.of(createExamCtx));
        // 校验
        CreateExamInfo createExamInfo = this.checkKbmsResp(singleDataResp, ErrorResponseConstant.EXAM_START_ERROR_MSG);
        // 检查结果
        if (createExamInfo == null || StringUtils.isBlank(createExamInfo.getExamNo()) || createExamInfo.getExamRecordPaper() == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_START_ERROR_MSG);
        }
        return createExamInfo;
    }

    /**
     * 调用知识库查询
     *
     * @param examNo 考试编号
     * @return ExamRecord
     */
    @HttpClientApiConfig(key = HttpClientApiKey.GET_EXAM)
    public ExamRecord fetchKbmsExamRecord(String examNo) {
        FetchExamRecordCond fetchExamRecordCond = new FetchExamRecordCond();
        fetchExamRecordCond.setExamNo(examNo);
        fetchExamRecordCond.setFetchContent(Boolean.TRUE);
        fetchExamRecordCond.setSpaceCode(SpaceCode.POST_LOAN.getSpaceCode());
        SingleDataResp<ExamRecord> singleDataResp = kbmsFeignClient.fetchExamRecord(DataQueryReq.of(fetchExamRecordCond));
        // 校验
        ExamRecord examRecord = this.checkKbmsResp(singleDataResp, ErrorResponseConstant.EXAM_GET_ERROR_MSG);
        // 检查结果
        if (examRecord == null || examRecord.getPaperContent() == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_GET_ERROR_MSG);
        }
        return examRecord;
    }

    /**
     * 调用知识库阅卷
     *
     * @param plcExamTask 考试任务
     * @param req         req
     * @return ExamResult
     */
    @HttpClientApiConfig(key = HttpClientApiKey.SUBMIT_EXAM)
    public ExamResult submitKbmsExam(PlcExamTask plcExamTask, ExamSubmitReq req) {
        ExamAnswer examAnswer = new ExamAnswer();
        examAnswer.setExamNo(plcExamTask.getExamNo());
        examAnswer.setUid(plcExamTask.getUserName());
        examAnswer.setSpaceCode(SpaceCode.POST_LOAN.getSpaceCode());
        examAnswer.setAnswerItems(this.assembleAnswerItems(req.getAnswerItems()));
        SingleDataResp<ExamResult> singleDataResp = kbmsFeignClient.submitExam(CommonReq.of(examAnswer));
        // 校验
        ExamResult examResult = this.checkKbmsResp(singleDataResp, ErrorResponseConstant.EXAM_SUBMIT_ERROR_MSG);
        if (examResult == null || examResult.getEarnedScore() == null || CollectionUtils.isEmpty(examResult.getQuestionResultList())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_SUBMIT_ERROR_MSG);
        }
        return examResult;
    }

    /**
     * 检查知识库响应结果
     *
     * @param singleDataResp SingleDataResp
     * @param errorMsg       错误信息
     * @return T
     */
    private <T> T checkKbmsResp(SingleDataResp<T> singleDataResp, String errorMsg) {
        // 校验
        if (singleDataResp == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, errorMsg);
        }
        // 校验
        if (KbmsErrorCode.SUCCESS.getErrorCode().equals(singleDataResp.getRespCode())) {
            return singleDataResp.getData();
        }
        // 错误
        String respMsg = singleDataResp.getRespMsg();
        respMsg = StringUtils.isBlank(respMsg) ? errorMsg : respMsg;
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, respMsg);
    }

    /**
     * 组装回答结果
     *
     * @param answerItems answerItems
     * @return List<ExamAnswer.AnswerItem>
     */
    private List<ExamAnswer.AnswerItem> assembleAnswerItems(List<ExamSubmitQuestionReq> answerItems) {
        return examConverter.toExamAnswerItem(answerItems);
    }

    /**
     * 组装标签列表
     *
     * @param questionLabel questionLabel
     * @return List<String>
     */
    private List<String> assembleTagList(String questionLabel) {
        if (StringUtils.isBlank(questionLabel)) {
            return null;
        }
        return Arrays.asList(questionLabel.split(Constants.COMMA_EN));
    }

    /**
     * 获取考试类型
     *
     * @param type 类型
     * @return ExamType
     */
    private ExamType getExamType(String type) {
        if (cn.caijiajia.collectionbase.enums.ExamType.STANDARD.getCode().equals(type)) {
            return ExamType.STANDARD;
        }
        if (cn.caijiajia.collectionbase.enums.ExamType.TEMP.getCode().equals(type)) {
            return ExamType.TEMP;
        }
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_START_ERROR_MSG);
    }

    /**
     * 获取试题乱序类型
     *
     * @param type 类型
     * @return ExamType
     */
    private ShuffleType getShuffleType(String type) {
        // 正式考试：打乱选项
        if (cn.caijiajia.collectionbase.enums.ExamType.STANDARD.getCode().equals(type)) {
            return ShuffleType.OPT;
        }
        // 临时小考：打乱题目和选项
        if (cn.caijiajia.collectionbase.enums.ExamType.TEMP.getCode().equals(type)) {
            return ShuffleType.QUESTION_OPT;
        }
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.EXAM_START_ERROR_MSG);
    }
}
