package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.PersonalTagBatchApplyModel;
import cn.fintecher.fplms.service.model.TagModel;
import cn.fintecher.fplms.service.repository.PersonalRepository;
import cn.fintecher.fplms.service.repository.PersonalTagAdjustApplyRepository;
import cn.fintecher.fplms.service.repository.UserTagRepository;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @Auther: xiaqun
 * @Description: 客户标签excel监听
 * @Date: 9:56 上午 2020/11/26
 */

@Component
public class PersonalTagDataListener extends AnalysisEventListener<PersonalTagBatchApplyModel> {
    @Autowired
    private PersonalRepository personalRepository;

    @Autowired
    private UserTagRepository userTagRepository;

    @Autowired
    private PersonalTagAdjustApplyRepository personalTagAdjustApplyRepository;

    private static final Logger logger = LoggerFactory.getLogger(PersonalTagDataListener.class);

    public static final List<PersonalTagBatchApplyModel> models = new ArrayList<>();

    public static final List<String> errors = new ArrayList<>();

    @Override
    public void invoke(PersonalTagBatchApplyModel model, AnalysisContext analysisContext) {
//        logger.debug("解析到一条数据:{}", JSON.toJSONString(model));
        logger.debug("解析到一条数据:{}", model);
        List<TagModel> adds = new ArrayList<>();
        List<TagModel> dels = new ArrayList<>();

        if (Objects.isNull(model.getPersonalId())) {
            errors.add("第" + analysisContext.readRowHolder().getRowIndex() + "行【客户ID】为空");
        } else {
            boolean b = personalRepository.exists(QPersonal.personal.personalNo.eq(model.getPersonalId()));
            if (!b) {
                errors.add("第" + analysisContext.readRowHolder().getRowIndex() + "行【客户ID】【" + model.getPersonalId() + "】在系统中不存在");
            } else {
                boolean b1 = personalTagAdjustApplyRepository.exists(QPersonalTagAdjustApply.personalTagAdjustApply.personalId.eq(model.getPersonalId())
                        .and(QPersonalTagAdjustApply.personalTagAdjustApply.applyStatus.eq(ApplyStatus.PENDING)));
                if (b1) {
                    errors.add("第" + analysisContext.readRowHolder().getRowIndex() + "行【客户ID】【" + model.getPersonalId() + "】在系统中存在未审批完成的客户标签调整申请，不能重复申请");
                }
            }
        }
        if (StringUtils.isBlank(model.getAddTags()) && StringUtils.isBlank(model.getDeleteTags())) {
            errors.add("第" + analysisContext.readRowHolder().getRowIndex() + "行【需要释放的标签】和【需要新增的标签】至少需要填写一项");
        } else {
            if (StringUtils.isNoneBlank(model.getDeleteTags())) {
                String[] delTags = model.getDeleteTags().split(",");
                Optional<Personal> optional1 = personalRepository.findOne(QPersonal.personal.personalNo.eq(model.getPersonalId()));
                Set<UserTag> userTags = optional1.get().getUserTags();
                for (String tag : delTags) {
                    Optional<UserTag> optional = userTagRepository.findOne(QUserTag.userTag.description.eq(tag)
                            .and(QUserTag.userTag.tagLevel.eq(TagLevel.CT)).and(QUserTag.userTag.isSystem.eq(CommonFlag.YES)));
                    if (optional.isPresent()) {
                        UserTag userTag = optional.get();
                        if (!Objects.equals(userTag.getTagStatus(), CommonState.ENABLED)) {
                            errors.add("第" + analysisContext.readRowHolder().getRowIndex() + "行【需要释放的标签】中的【" + tag + "】标签不是生效状态");
                        } else {
                            for (UserTag userTag1 : userTags) {
                                if (userTag1.getDescription().equals(tag)){
                                    TagModel tagModel = new TagModel();
                                    tagModel.setTagId(userTag1.getId());
                                    tagModel.setTagName(userTag1.getDescription());
                                    dels.add(tagModel);
                                    break;
                                }
                            }
                        }
                    } else {
                        errors.add("第" + analysisContext.readRowHolder().getRowIndex() + "行【需要释放的标签】中的【" + tag + "】标签在系统中不存在");
                    }
                }
            }
            if (StringUtils.isNoneBlank(model.getAddTags())) {
                String[] addTags = model.getAddTags().split(",");
                for (String tag : addTags) {
                    Optional<UserTag> optional = userTagRepository.findOne(QUserTag.userTag.description.eq(tag)
                            .and(QUserTag.userTag.tagLevel.eq(TagLevel.CT)).and(QUserTag.userTag.isSystem.eq(CommonFlag.YES)));
                    if (optional.isPresent()) {
                        UserTag userTag = optional.get();
                        if (!Objects.equals(userTag.getTagStatus(), CommonState.ENABLED)) {
                            errors.add("第" + analysisContext.readRowHolder().getRowIndex() + "行【需要新增的标签】中的【" + tag + "】标签不是生效状态");
                        } else {
                            TagModel tagModel = new TagModel();
                            tagModel.setTagId(userTag.getId());
                            tagModel.setTagName(userTag.getDescription());
                            adds.add(tagModel);
                        }
                    } else {
                        errors.add("第" + analysisContext.readRowHolder().getRowIndex() + "行【需要新增的标签】中的【" + tag + "】标签在系统中不存在");
                    }
                }
            }
        }
        if (StringUtils.isBlank(model.getNote())) {
            errors.add("第" + analysisContext.readRowHolder().getRowIndex() + "行【调整注记】为空");
        }
        model.setDelTagModels(dels);
        model.setAddTagModels(adds);
        models.add(model);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {

    }
}
