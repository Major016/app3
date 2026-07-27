package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallChannelMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChannel;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.Objects;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/7 18:39
 */

@Repository
public class AiCallChannelBORepository {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AiCallChannelMapper aiCallChannelMapper;

    public AiCallChannel getByCode(String code) {
        Condition<AiCallChannel> graphCondition = new Condition<>(AiCallChannel.class);
        graphCondition.and()
                .andEqual(AiCallChannel::getChannelCode, code)
                .andEqual(AiCallChannel::getDelFlag, 1);

        AiCallChannel aiCallChannel= aiCallChannelMapper.findOne(graphCondition);
        return  aiCallChannel;
    }

    public Integer add(AiCallChannel aiCallChannel) {
        if(Objects.nonNull(aiCallChannel)){
            //渠道code不能重复，渠道名称不能重复
            if(Objects.nonNull(getByCode(aiCallChannel.getChannelCode()))){
                throw new CjjServerException(ErrorResponseConstant.CHANNEL_CODE_EXIST_EXCEPTION_CODE, ErrorResponseConstant.CHANNEL_CODE_EXIST_EXCEPTION_MSG);
            }
            return aiCallChannelMapper.save(aiCallChannel);
        }
       return new Integer(0);
    }

    public Integer deleteChannnelByChannelCode(String code,String operatorName) {
        Condition<AiCallChannel> graphCondition = new Condition<>(AiCallChannel.class);
        graphCondition.and()
                .andEqual(AiCallChannel::getChannelCode, code)
                .andEqual(AiCallChannel::getDelFlag, 1);
        AiCallChannel aiCallChannel= aiCallChannelMapper.findOne(graphCondition);
        if(Objects.isNull(aiCallChannel)){
            return 0;
        }
        aiCallChannel.setDelFlag(false);
        aiCallChannel.setUpdatedBy(operatorName);
        aiCallChannel.setUpdatedAt(new Date());
        return aiCallChannelMapper.updateByPrimaryKey(aiCallChannel);
    }

    public Integer updateChannel(AiCallChannel aiCallChannel) {
        aiCallChannel.setUpdatedAt(new Date());
        return aiCallChannelMapper.updateByPrimaryKey(aiCallChannel);
    }
}
