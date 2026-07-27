package cn.caijiajia.textengine.repository;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.textengine.enums.CommonStatus;
import cn.caijiajia.textengine.repository.mapper.TextEngineAccessorMapper;
import cn.caijiajia.textengine.repository.mapper.TextEngineAccessorRobotAuthMapper;
import cn.caijiajia.textengine.repository.pojo.TextEngineAccessor;
import cn.caijiajia.textengine.repository.pojo.TextEngineAccessorRobotAuth;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * AI对话接入方管理表 AccessorRepository
 *
 * @author yaosongbing
 **/
@Repository
public class AccessorRepository {


    @Resource
    private TextEngineAccessorMapper textEngineAccessorMapper;


    @Resource
    private TextEngineAccessorRobotAuthMapper textEngineAccessorRobotAuthMapper;


    /**
     * 接入方code查询接入方信息
     *
     * @param accessorCode 接入方code
     * @return 接入方信息
     */
    public TextEngineAccessor findByAccessorCode(String accessorCode) {
        Condition<TextEngineAccessor> condition = new Condition<>(TextEngineAccessor.class);
        condition.and().andEqual(TextEngineAccessor::getAccessorCode, accessorCode)
                .andEqual(TextEngineAccessor::getStatus, CommonStatus.ENABLED.name())
                .andEqual(TextEngineAccessor::getIsDeleted, NumberUtils.INTEGER_ZERO);
        return textEngineAccessorMapper.findOne(condition);
    }


    /**
     * 查询接入方授权机器人授权信息
     *
     * @param accessorCode 接入方code
     * @param robotUuid    机器人唯一编码
     * @return 接入方机器人授权信息
     */
    public TextEngineAccessorRobotAuth findAuthByAccessorCode(String accessorCode, String robotUuid) {
        Condition<TextEngineAccessorRobotAuth> condition = new Condition<>(TextEngineAccessorRobotAuth.class);
        condition.and().andEqual(TextEngineAccessorRobotAuth::getAccessorCode, accessorCode)
                .andEqual(TextEngineAccessorRobotAuth::getRobotUuid, robotUuid)
                .andEqual(TextEngineAccessorRobotAuth::getStatus, CommonStatus.ENABLED.name())
                .andEqual(TextEngineAccessorRobotAuth::getIsDeleted, NumberUtils.INTEGER_ZERO);
        return textEngineAccessorRobotAuthMapper.findOne(condition);
    }


}
