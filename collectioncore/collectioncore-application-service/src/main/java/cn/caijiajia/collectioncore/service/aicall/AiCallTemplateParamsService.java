package cn.caijiajia.collectioncore.service.aicall;

import cn.caijiajia.collectioncore.common.req.AiCallTemplateParamsAddReq;
import cn.caijiajia.collectioncore.common.req.AiCallTemplateParamsQueryReq;
import cn.caijiajia.collectioncore.common.req.AiCallTemplateParamsUpdateReq;
import cn.caijiajia.collectioncore.common.resp.AiCallTemplateParamsDetailResp;
import cn.caijiajia.collectioncore.common.resp.AiCallTemplateParamsListResp;
import cn.caijiajia.collectioncore.common.vo.AiCallTemplateParamsVo;
import cn.caijiajia.collectioncore.config.structmap.AiCallTemplateParamsStructMapper;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallTemplateMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallTemplateParamsMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplate;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplateParams;
import cn.caijiajia.collectioncore.repository.AiCallTemplateParamsBoRepository;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


/**
 * @author xiongzixuan
 * @date 2021/7/12 11:55 AM
 */
@Service
@Slf4j
public class AiCallTemplateParamsService {


    @Resource
    private AiCallTemplateParamsMapper aiCallTemplateParamsMapper;

    @Resource
    private AiCallTemplateMapper aiCallTemplateMapper;

    @Autowired
    private AiCallTemplateParamsStructMapper aiCallTemplateParamsStructMapper;

    @Autowired
    private AiCallTemplateParamsBoRepository aiCallTemplateParamsBoRepository;


    /**
     * 新增模版参数
     *
     * @param aiCallTemplateParamsAddReq
     */
    public void addTemplateParams(AiCallTemplateParamsAddReq aiCallTemplateParamsAddReq) {
        if(!aiCallTemplateParamsAddReq.getRequired() && StringUtils.isBlank(aiCallTemplateParamsAddReq.getDefaultValue())){
            throw new CjjClientException(ErrorResponseConstant.PARAM_REQUIRED_CODE, ErrorResponseConstant.PARAM_REQUIRED_MSG);
        }
        // 校验模版参数key和模版参数名称是否已存在
        if (aiCallTemplateParamsBoRepository.countByTemplateParamsKey(aiCallTemplateParamsAddReq.getApiField()) > 0) {
            throw new CjjClientException(ErrorResponseConstant.PARAM_KEY_EXIST_CODE, ErrorResponseConstant.PARAM_KEY_EXIST_MSG);
        }
        if (aiCallTemplateParamsBoRepository.countByTemplateParamsName(aiCallTemplateParamsAddReq.getFieldName()) > 0) {
            throw new CjjClientException(ErrorResponseConstant.PARAM_NAME_EXIST_CODE, ErrorResponseConstant.PARAM_NAME_EXIST_MSG);
        }
        // 落表
        AiCallTemplateParams aiCallTemplateParams = aiCallTemplateParamsStructMapper.mapTemplateParams(aiCallTemplateParamsAddReq);
        aiCallTemplateParams.setCreatedBy(ParameterThreadLocal.getName());
        aiCallTemplateParams.setUpdatedBy(ParameterThreadLocal.getName());
        aiCallTemplateParamsMapper.save(aiCallTemplateParams);
    }


    /**
     * 更新模版参数
     *
     * @param aiCallTemplateParamsUpdateReq
     */
    public void updateTemplateParams(AiCallTemplateParamsUpdateReq aiCallTemplateParamsUpdateReq) {
        if(!aiCallTemplateParamsUpdateReq.getRequired() && StringUtils.isBlank(aiCallTemplateParamsUpdateReq.getDefaultValue())){
            throw new CjjClientException(ErrorResponseConstant.PARAM_REQUIRED_CODE, ErrorResponseConstant.PARAM_REQUIRED_MSG);
        }
        Condition<AiCallTemplateParams> condition = new Condition<>(AiCallTemplateParams.class);
        condition.and()
                .andEqual(AiCallTemplateParams::getParamName, aiCallTemplateParamsUpdateReq.getFieldName())
                .andEqual(AiCallTemplateParams::getDelFlag, true);
        List<AiCallTemplateParams> aiCallTemplateParamsList = aiCallTemplateParamsMapper.findAllByCondition(condition);
        Optional<AiCallTemplateParams> optional = aiCallTemplateParamsList.stream().filter(e -> !aiCallTemplateParamsUpdateReq.getId().equals(e.getId())).findAny();
        if (optional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.PARAM_NAME_EXIST_CODE, ErrorResponseConstant.PARAM_NAME_EXIST_MSG);
        }
        AiCallTemplateParams aiCallTemplateParams = aiCallTemplateParamsStructMapper.mapTemplateParams(aiCallTemplateParamsUpdateReq);
        aiCallTemplateParams.setUpdatedBy(ParameterThreadLocal.getName());
        aiCallTemplateParamsMapper.updateByPrimaryKey(aiCallTemplateParams);
    }


    /**
     * 删除模版参数
     *
     * @param id
     */
    public void deleteTemplateParams(Long id) {
        // 校验模版参数是否被模版引用
        Condition<AiCallTemplateParams> condition = new Condition<>(AiCallTemplateParams.class);
        condition.and().andEqual(AiCallTemplateParams::getId, id);
        AiCallTemplateParams aiCallTemplateParams = aiCallTemplateParamsMapper.findOne(condition);
        if (aiCallTemplateParams == null) {
            throw new CjjClientException(ErrorResponseConstant.TEMPLATE_PARAMS_NOT_EXIST_CODE, String.format(ErrorResponseConstant.TEMPLATE_PARAMS_NOT_EXIST_MSG, id));
        }
        String paramKey = aiCallTemplateParams.getParamKey();
        Condition<AiCallTemplate> aiCallTemplateCondition = new Condition<>(AiCallTemplate.class);
        aiCallTemplateCondition.and()
                .andLike(AiCallTemplate::getParamList, "%" + paramKey + "%")
                .andEqual(AiCallTemplate::getDelFlag, true);
        List<AiCallTemplate> aiCallTemplates = aiCallTemplateMapper.findAllByCondition(aiCallTemplateCondition);
        if (aiCallTemplates.size() > 0) {
            List<String> templateCodes = aiCallTemplates.stream().map(AiCallTemplate::getTemplateCode).collect(Collectors.toList());
            String templateCode = StringUtils.join(templateCodes, ",");
            throw new CjjClientException(ErrorResponseConstant.TEMPLATE_REFERENCE_TEMPLATE_PARAMS_CODE, String.format(ErrorResponseConstant.TEMPLATE_REFERENCE_TEMPLATE_PARAMS_MSG, templateCode));
        }
        // 未被引用则删除模版参数
        AiCallTemplateParams deleteAiCallTemplateParams = new AiCallTemplateParams();
        deleteAiCallTemplateParams.setId(id);
        deleteAiCallTemplateParams.setUpdatedBy(ParameterThreadLocal.getName());
        deleteAiCallTemplateParams.setDelFlag(false);
        aiCallTemplateParamsMapper.updateByPrimaryKey(deleteAiCallTemplateParams);
    }


    /**
     * @param aiCallTemplateParamsQueryReq
     * @return
     */
    public AiCallTemplateParamsListResp listTemplateParams(AiCallTemplateParamsQueryReq aiCallTemplateParamsQueryReq) {
        Integer pageNum = aiCallTemplateParamsQueryReq.getPageNum();
        Integer pageSize = aiCallTemplateParamsQueryReq.getPageSize();
        PageHelper.startPage(pageNum, pageSize);
        Condition<AiCallTemplateParams> condition = new Condition<>(AiCallTemplateParams.class);
        condition.and().andEqual(AiCallTemplateParams::getDelFlag, true);
        if (StringUtils.isNotBlank(aiCallTemplateParamsQueryReq.getApiField())) {
            condition.and().andLike(AiCallTemplateParams::getParamKey, "%"+aiCallTemplateParamsQueryReq.getApiField()+"%");
        }
        if (StringUtils.isNotBlank(aiCallTemplateParamsQueryReq.getFieldName())) {
            condition.and().andLike(AiCallTemplateParams::getParamName, "%"+aiCallTemplateParamsQueryReq.getFieldName()+"%");
        }
        // 分页查询数据库
        List<AiCallTemplateParams> aiCallTemplateParamsList = aiCallTemplateParamsMapper.findAllByConditionHints(condition, new Hints<>().addSort("updated_at", Direction.DESC));
        // 数据库do转换成vo
        List<AiCallTemplateParamsVo> data = aiCallTemplateParamsList.stream()
                .map(aiCallTemplateParams -> aiCallTemplateParamsStructMapper.mapTemplateParamsVo(aiCallTemplateParams))
                .sorted(Comparator.comparing(AiCallTemplateParamsVo::getUpdatedAt).reversed())
                .collect(Collectors.toList());
        PageInfo<AiCallTemplateParams> pageInfo = new PageInfo<>(aiCallTemplateParamsList);
        return AiCallTemplateParamsListResp.builder()
                .total(pageInfo.getTotal())
                .data(data)
                .build();
    }


    /**
     * 获取模版参数详情
     *
     * @param id
     * @return
     */
    public AiCallTemplateParamsDetailResp getTemplateParamsDetail(Long id) {
        Condition<AiCallTemplateParams> condition = new Condition<>(AiCallTemplateParams.class);
        condition.and().andEqual(AiCallTemplateParams::getId, id).andEqual(AiCallTemplateParams::getDelFlag, true);
        AiCallTemplateParams aiCallTemplateParams = aiCallTemplateParamsMapper.findOne(condition);
        return aiCallTemplateParamsStructMapper.mapTemplateParamsResp(aiCallTemplateParams);
    }

    public void queryTemplateParamsByNames() {
        aiCallTemplateParamsBoRepository.queryTemplateParamsByNames("age,limit");
    }

}
