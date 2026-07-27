package cn.caijiajia.textengine.repository;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.textengine.enums.CommonStatus;
import cn.caijiajia.textengine.repository.mapper.TextEngineRobotMapper;
import cn.caijiajia.textengine.repository.mapper.TextEngineRobotModelRelationMapper;
import cn.caijiajia.textengine.repository.pojo.TextEngineRobot;
import cn.caijiajia.textengine.repository.pojo.TextEngineRobotModelRelation;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * AI机器人持久化类
 *
 * @author yaosongbing
 **/
@Repository
public class RobotRepository {


    @Resource
    private TextEngineRobotMapper textEngineRobotMapper;

    @Resource
    private TextEngineRobotModelRelationMapper textEngineRobotModelRelationMapper;


    /**
     * 获取机器人配置信息
     *
     * @param robotUuid 机器唯一编码
     * @return 机器人配置信息
     */
    public TextEngineRobot findRobotConfigByUuid(String robotUuid) {
        Condition<TextEngineRobot> condition = new Condition<>(TextEngineRobot.class);
        condition.and().andEqual(TextEngineRobot::getRobotUuid, robotUuid)
                .andEqual(TextEngineRobot::getStatus, CommonStatus.ENABLED.name())
                .andEqual(TextEngineRobot::getIsDeleted, NumberUtils.INTEGER_ZERO);
        return textEngineRobotMapper.findOne(condition);
    }


    /**
     * 查询机器人与模型的关系列表
     *
     * @param relationType relationType
     * @param businessType businessType
     * @return List<TextEngineRobotModelRelation>
     */
    public List<TextEngineRobotModelRelation> findRobotModelRelationByType(String relationType, String businessType) {
        Condition<TextEngineRobotModelRelation> condition = new Condition<>(TextEngineRobotModelRelation.class);
        condition.and().andEqual(TextEngineRobotModelRelation::getRelationType, relationType)
                .andEqual(TextEngineRobotModelRelation::getBusinessType, businessType)
                .andEqual(TextEngineRobotModelRelation::getStatus, CommonStatus.ENABLED.name())
                .andEqual(TextEngineRobotModelRelation::getIsDeleted, NumberUtils.INTEGER_ZERO);
        return textEngineRobotModelRelationMapper.findAllByCondition(condition);
    }


    /**
     * 根据relationUuid查询
     *
     * @param relationUuid relationUuid
     * @return TextEngineRobotModelRelation
     */
    public TextEngineRobotModelRelation findRobotModelRelationByUuid(String relationUuid) {
        Condition<TextEngineRobotModelRelation> condition = new Condition<>(TextEngineRobotModelRelation.class);
        condition.and().andEqual(TextEngineRobotModelRelation::getRelationUuid, relationUuid)
                .andEqual(TextEngineRobotModelRelation::getStatus, CommonStatus.ENABLED.name())
                .andEqual(TextEngineRobotModelRelation::getIsDeleted, NumberUtils.INTEGER_ZERO);
        return textEngineRobotModelRelationMapper.findOne(condition);
    }




}
