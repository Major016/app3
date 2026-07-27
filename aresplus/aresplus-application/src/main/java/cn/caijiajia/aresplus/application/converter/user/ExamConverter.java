package cn.caijiajia.aresplus.application.converter.user;


import cn.caijiajia.aresplus.dto.req.exam.ExamSubmitQuestionReq;
import cn.caijiajia.aresplus.dto.vo.exam.ExamQuestionAnswerVo;
import cn.caijiajia.aresplus.dto.vo.exam.ExamQuestionVo;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.kbcore.common.dto.knowledge.KnowPoint;
import cn.caijiajia.kbms.common.dto.ExamAnswer;
import cn.caijiajia.kbms.common.dto.ExamResult;
import cn.caijiajia.kbms.common.dto.PaperQuestion;
import org.mapstruct.*;

import java.util.List;

/**
 * ExamConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ExamConverter {

    /**
     * toExamQuestionVo
     *
     * @param questions questions
     * @return List<ExamQuestionVo>
     */
    List<ExamQuestionVo> toExamQuestionVo(List<PaperQuestion> questions);

    /**
     * toExamQuestionVo
     *
     * @param paperQuestion paperQuestion
     * @return ExamQuestionVo
     */
    ExamQuestionVo toExamQuestionVo(PaperQuestion paperQuestion);

    /**
     * toExamQuestionAnswerVo
     *
     * @param questionResultList questionResultList
     * @return List<ExamQuestionAnswerVo>
     */
    List<ExamQuestionAnswerVo> toExamQuestionAnswerVo(List<ExamResult.QuestionResult> questionResultList);

    /**
     * toExamAnswerItem
     *
     * @param answerItems answerItems
     * @return List<ExamAnswer.AnswerItem>
     */
    List<ExamAnswer.AnswerItem> toExamAnswerItem(List<ExamSubmitQuestionReq> answerItems);

    /**
     * toExamQuestionAnswerVoAfter
     *
     * @param questionResult       questionResult
     * @param examQuestionAnswerVo examQuestionAnswerVo
     */
    @AfterMapping
    default void toExamQuestionAnswerVoAfter(ExamResult.QuestionResult questionResult, @MappingTarget ExamQuestionAnswerVo examQuestionAnswerVo) {
        examQuestionAnswerVo.setIsCorrect(Boolean.TRUE.equals(questionResult.getAnswerCorrect()) ? CommonFlag.YES.getCodeStringValue() : CommonFlag.NO.getCodeStringValue());
    }

    /**
     * toExamQuestionVoAfter
     *
     * @param paperQuestion  paperQuestion
     * @param examQuestionVo examQuestionVo
     */
    @AfterMapping
    default void toExamQuestionVoAfter(PaperQuestion paperQuestion, @MappingTarget ExamQuestionVo examQuestionVo) {
        KnowPoint knowPointView = paperQuestion.getKnowPointView();
        if (knowPointView != null) {
            Object knowPointValue = knowPointView.getKnowPointValue();
            if (knowPointValue != null) {
                examQuestionVo.setAnalysis(knowPointValue.toString());
            }
        }
    }

}