package cn.caijiajia.collectioncore.repository.aisms;

import cn.caijiajia.collectioncore.common.req.aisms.AiSmsRecordQueryRequest;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordDetailResp;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordListResp;
import cn.caijiajia.collectioncore.common.resp.aisms.vo.AiSmsSessionDetailVo;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.config.structmap.aisms.AiSmsRecordStructMapper;
import cn.caijiajia.collectioncore.domain.constants.AiSmsConstants;
import cn.caijiajia.collectioncore.domain.enums.aisms.SendRoleEnum;
import cn.caijiajia.collectioncore.domain.enums.aisms.SendStatusEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aisms.AiSmsRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.github.pagehelper.PageHelper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 交互式短信流水DAO操作
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/24 17:12
 */

@Repository
public class AiSmsRecordBORepository {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AiSmsRecordMapper aiSmsRecordMapper;

    @Autowired
    private AiSmsRecordStructMapper aiSmsRecordStructMapper;

    /**
     * 分页查询
     * @param condition 请求参数
     * @return 详细信息
     */
    public PageBean<AiSmsRecordListResp> queryAiSmsRecord(AiSmsRecordQueryRequest condition) {

        // 分页条件check
        int pageNo = condition.getPageNo();
        int pageSize =  condition.getPageSize();

        // 分页查询条件组装 取创建时间，因为短信发送失败情况下回执中没有发送时间导致该记录查不出来
        Condition<AiSmsRecord> graphCondition = new Condition<>(AiSmsRecord.class);
        graphCondition.and().andBetween(AiSmsRecord::getCreatedAt,condition.getStartTime(),condition.getEndTime());// 开始结束时间必传

        if (StringUtils.isNotBlank(condition.getSmsSerial())) {
            graphCondition.and().andEqual(AiSmsRecord::getSmsSerial, condition.getSmsSerial());// 短信流水号
        }
        if (StringUtils.isNotBlank(condition.getSessionId())) {
            graphCondition.and().andEqual(AiSmsRecord::getSessionId, condition.getSessionId());// 会话id
        }
        if (StringUtils.isNotBlank(condition.getUid())) {
            graphCondition.and().andEqual(AiSmsRecord::getUid, condition.getUid());// uid
        }
        if (StringUtils.isNotBlank(condition.getReceivePhone())) {
            graphCondition.and().andEqual(AiSmsRecord::getReceivePhone, condition.getReceivePhone());// 短信接收手机号
        }
        if (CollectionUtil.isNotEmpty(condition.getStrategyTemplateName())) {
            graphCondition.and().andIn(AiSmsRecord::getStrategyTemplateName, condition.getStrategyTemplateName());// 短信策略名称 多选下拉框
        }
        if (StringUtils.isNotBlank(condition.getTemplateName())) {
            graphCondition.and().andEqual(AiSmsRecord::getTemplateName, condition.getTemplateName());// 通知中心模板名称
        }
        if (StringUtils.isNotBlank(condition.getTemplateCode())) {
            graphCondition.and().andEqual(AiSmsRecord::getTemplateCode, condition.getTemplateCode());// 通知中心模板code
        }
        if (CollectionUtil.isNotEmpty(condition.getTenent())) {
            graphCondition.and().andIn(AiSmsRecord::getTenent, condition.getTenent());// 租户
        }
        if (CollectionUtil.isNotEmpty(condition.getSendRole())) {
            graphCondition.and().andIn(AiSmsRecord::getSendRole, condition.getSendRole());// 交互方向 多选下拉框
        }
        if (StringUtils.isNotBlank(condition.getNluResult())) {
            graphCondition.and().andLike(AiSmsRecord::getNluResult, "%"+condition.getNluResult()+"%");// NLU结果 模糊查询
        }
        if (StringUtils.isNotBlank(condition.getSendTargetCode())) {
            graphCondition.and().andEqual(AiSmsRecord::getSendTargetCode, condition.getSendTargetCode());// 发送对象
        }
        if (CollectionUtil.isNotEmpty(condition.getNluCode())) {
            graphCondition.and().andIn(AiSmsRecord::getNluCode, condition.getNluCode());// 交互方向 多选下拉框
        }
        Long count = aiSmsRecordMapper.countByCondition(graphCondition);// 查询条件设置

        PageHelper.startPage(pageNo, pageSize); // 分页条件设置
        // 分页查询条件组装 end

        List<AiSmsRecordListResp> aiSmsRecordListRespList = new ArrayList<>();
        PageBean<AiSmsRecordListResp> resultPage = new PageBean<>();

        //  分页数据查询
        List<AiSmsRecord> aiRecordList = aiSmsRecordMapper.findAllByConditionHints(graphCondition, new Hints<>().addSort(StringUtils.isNotBlank(condition.getSortCondition()) ? condition.getSortCondition() : "created_at", Direction.DESC));

        // 响应类映射转换
        if (CollectionUtil.isNotEmpty(aiRecordList)) {
            aiRecordList.forEach(item -> {
                AiSmsRecordListResp aiSmsRecordListResp = aiSmsRecordStructMapper.mapSmsRecordResp(item);
                if(SendRoleEnum.SEND.name().equals(aiSmsRecordListResp.getSendRole())){
                    aiSmsRecordListResp.setSendStatus(SendStatusEnum.getEnum(aiSmsRecordListResp.getSendStatus()).getDesc());
                }
                aiSmsRecordListRespList.add(aiSmsRecordListResp);
            });
            resultPage.setList(aiSmsRecordListRespList);
            resultPage.setTotal(count);
        } else {
            resultPage.setList(new ArrayList<>());
            resultPage.setTotal(0);
        }
        return resultPage;
    }

    /**
     * 详细信息查询
     * @param id id
     * @return 详细信息
     */
    public AiSmsRecordDetailResp queryAiSmsRecordDetail(Long id) {
        AiSmsRecord dataRecord = aiSmsRecordMapper.findByPrimaryKey(id);// 主键查询
        if(Objects.isNull(dataRecord)){
            return null;
        }
        return aiSmsRecordStructMapper.mapSmsRecordDetailResp(dataRecord);
    }

    /**
     * 交互session上下文信息查询
     * @param sessionId 会话id
     * @return 详细信息
     */
    public List<AiSmsSessionDetailVo> queryAiSmsSessionDetail(String sessionId) {
        if(StringUtils.isEmpty(sessionId)){
            return null;
        }
        List<AiSmsSessionDetailVo> aiSmsRecordListRespList = new ArrayList<>();
        Condition<AiSmsRecord> graphCondition = new Condition<>(AiSmsRecord.class);
        graphCondition.and().andEqual(AiSmsRecord::getSessionId, sessionId);// 会话session

        // 条件查询
        List<AiSmsRecord> aiRecordList = aiSmsRecordMapper.findAllByConditionHints(graphCondition, new Hints<>().addSort("send_or_reveived_time", Direction.ASC)).stream().filter(aiSmsRecord ->
            (  SendRoleEnum.SEND.name().equals(aiSmsRecord.getSendRole()) && SendStatusEnum.SUCCESS.name().equals(aiSmsRecord.getSendStatus()) )  || SendRoleEnum.RECEIVE.name().equals(aiSmsRecord.getSendRole())
        ).collect(Collectors.toList());

        // 响应类映射转换
        if (CollectionUtil.isNotEmpty(aiRecordList)) {
            aiRecordList.forEach(item -> {
                AiSmsSessionDetailVo aiSmsRecordListResp = aiSmsRecordStructMapper.mapSmsRecordSessionResp(item);// Vo转换
                if(AiSmsConstants.AI_SMS_SEND_ROLE.equals(item.getSendRole())){// 发送
                    aiSmsRecordListResp.setSendRole("AI");
                    aiSmsRecordListResp.setLabel(item.getTemplateName());
                }else if(AiSmsConstants.AI_SMS_RECEIVE_ROLE.equals(item.getSendRole())) {// 接收
                    aiSmsRecordListResp.setSendRole("C");
                    aiSmsRecordListResp.setLabel(item.getNluResult());
                }
                aiSmsRecordListRespList.add(aiSmsRecordListResp);
            });
        }
        return aiSmsRecordListRespList;
    }
}
