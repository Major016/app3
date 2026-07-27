package cn.caijiajia.collectioncore.repository;


import cn.caijiajia.collectioncore.common.resp.AiCallTemplateResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.config.structmap.AiCallTemplateStructMapper;
import cn.caijiajia.collectioncore.domain.enums.TemplateStatus;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallTemplateMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplate;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class AiCallTemplateBORepository {
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AiCallTemplateMapper aiCallTemplateMapper;

    @Autowired
    private AiCallTemplateStructMapper aiCallTemplateStructMapper;

    public Integer addTemplate(AiCallTemplate aiCallTemplate) {
        if(Objects.nonNull(aiCallTemplate)){
            Condition<AiCallTemplate> graphCondition1 = new Condition<>(AiCallTemplate.class);
            graphCondition1.and().andEqual(AiCallTemplate::getDelFlag, 1)
                    .andEqual(AiCallTemplate::getTemplateCode, aiCallTemplate.getTemplateCode());
            if(aiCallTemplateMapper.countByCondition(graphCondition1)>0){
                throw new CjjServerException(ErrorResponseConstant.TEMPLATE_CODE_EXIST_EXCEPTION_CODE, ErrorResponseConstant.TEMPLATE_CODE_EXIST_EXCEPTION_MSG);
            }
            Condition<AiCallTemplate> graphCondition = new Condition<>(AiCallTemplate.class);
            graphCondition.and().andEqual(AiCallTemplate::getDelFlag, 1)
              .andEqual(AiCallTemplate::getTemplateName, aiCallTemplate.getTemplateName());
            if(aiCallTemplateMapper.countByCondition(graphCondition)>0){
                throw new CjjServerException(ErrorResponseConstant.TEMPLATE_NAME_EXIST_EXCEPTION_CODE, ErrorResponseConstant.TEMPLATE_NAME_EXIST_EXCEPTION_MSG);
            }
            return aiCallTemplateMapper.save(aiCallTemplate);
        }
       return new Integer(0);
    }

    public Integer deleteTemplateById(Long id,String operatorName) {
        Condition<AiCallTemplate> graphCondition = new Condition<>(AiCallTemplate.class);
        graphCondition.and()
                .andEqual(AiCallTemplate::getId, id)
                .andEqual(AiCallTemplate::getDelFlag, 1);
        List<AiCallTemplate> aiCallTemplate= aiCallTemplateMapper.findAllByCondition(graphCondition);
        if(CollectionUtil.isEmpty(aiCallTemplate)){
            return 0;
        }
        aiCallTemplate.get(0).setDelFlag(false);
        aiCallTemplate.get(0).setUpdatedBy(operatorName);
        aiCallTemplate.get(0).setUpdatedAt(new Date());
        return aiCallTemplateMapper.updateByPrimaryKey(aiCallTemplate.get(0));
    }


    public Integer updateTemplate(AiCallTemplate aiCallTemplate) {
        Condition<AiCallTemplate> graphCondition = new Condition<>(AiCallTemplate.class);
        graphCondition.and().andEqual(AiCallTemplate::getDelFlag, 1)
                .andEqual(AiCallTemplate::getTemplateName, aiCallTemplate.getTemplateName());
        List<AiCallTemplate> aiCallTemplateList=aiCallTemplateMapper.findAllByCondition(graphCondition);
        Optional<AiCallTemplate> optional = aiCallTemplateList.stream().filter(e -> !aiCallTemplate.getId().equals(e.getId())).findAny();
        if (optional.isPresent()) {
            throw new CjjServerException(ErrorResponseConstant.TEMPLATE_NAME_EXIST_EXCEPTION_CODE, ErrorResponseConstant.TEMPLATE_NAME_EXIST_EXCEPTION_MSG);
        }
        aiCallTemplate.setUpdatedAt(new Date());
        return aiCallTemplateMapper.updateByPrimaryKey(aiCallTemplate);
    }

    public AiCallTemplate queryTemplateByCode(String templateCode, TemplateStatus templateStatus) {
        if(StringUtils.isBlank(templateCode)){
            return null;
        }
        Condition<AiCallTemplate> graphCondition = new Condition<>(AiCallTemplate.class);
        graphCondition.and()
                .andEqual(AiCallTemplate::getTemplateCode, templateCode)
                .andEqual(AiCallTemplate::getDelFlag, 1);
        if(Objects.nonNull(templateStatus)){
            graphCondition.and().andEqual(AiCallTemplate::getStatus,templateStatus.getCode());
        }
        return aiCallTemplateMapper.findOne(graphCondition);
    }


    public PageBean<AiCallTemplateResp> queryTemplate(AiCallTemplate aiCallTemplate,Integer pageNo,Integer pageSize) {
        pageNo = pageNo == null ? 1 : pageNo;
        pageSize = pageSize == null ? 10 : pageSize;
        PageHelper.startPage(pageNo, pageSize);

        Condition<AiCallTemplate> graphCondition = new Condition<>(AiCallTemplate.class);
        graphCondition.and()
                .andEqual(AiCallTemplate::getDelFlag, 1)
        .andEqual(AiCallTemplate::getTenant,aiCallTemplate.getTenant());
        if(StringUtils.isNotBlank(aiCallTemplate.getTemplateCode())){
            graphCondition.and().andLike(AiCallTemplate::getTemplateCode,"%"+aiCallTemplate.getTemplateCode()+"%");
        }
        if(StringUtils.isNotBlank(aiCallTemplate.getTemplateName())){
            graphCondition.and().andLike(AiCallTemplate::getTemplateName,"%"+aiCallTemplate.getTemplateName()+"%");
        }
        if(StringUtils.isNotBlank(aiCallTemplate.getChannelCode())){
            graphCondition.and().andEqual(AiCallTemplate::getChannelCode,aiCallTemplate.getChannelCode());
        }
        if(StringUtils.isNotBlank(aiCallTemplate.getStatus())){
            graphCondition.and().andEqual(AiCallTemplate::getStatus,aiCallTemplate.getStatus());
        }
        if(StringUtils.isNotBlank(aiCallTemplate.getChannelAccount())){
            graphCondition.and().andIn(AiCallTemplate::getChannelAccount,aiCallTemplate.getChannelAccount().split(","));
        }
        if(StringUtils.isNotBlank(aiCallTemplate.getActionMode())){
            graphCondition.and().andEqual(AiCallTemplate::getActionMode,aiCallTemplate.getActionMode());
        }

        Page<AiCallTemplate> aiCallTemplatePage =(Page<AiCallTemplate>)aiCallTemplateMapper.findAllByConditionHints(graphCondition, new Hints<>().addSort("created_at",Direction.DESC));
        //转换模型并返回
        PageBean<AiCallTemplateResp> resultPage = new PageBean<>();
        resultPage.setList(aiCallTemplatePage.stream().map(aiCallTemplateStructMapper::mapTemplate).collect(Collectors.toList()));
        resultPage.setTotal(aiCallTemplatePage.getTotal());
        return resultPage;
    }
}
