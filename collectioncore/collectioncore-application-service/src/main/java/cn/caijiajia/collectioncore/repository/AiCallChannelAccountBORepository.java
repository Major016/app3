package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.config.structmap.AiCallChannelAccountStructMapper;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallChannelAccountMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallChannelMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChannel;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChannelAccount;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/8 16:10
 */
@Repository
public class AiCallChannelAccountBORepository {
    @Autowired
    private AiCallChannelAccountMapper aiCallChannelAccountMapper;

    public List<AiCallChannelAccount> getByChannelCode(String code) {
        Condition<AiCallChannelAccount> graphCondition = new Condition<>(AiCallChannelAccount.class);
        graphCondition.and()
                .andEqual(AiCallChannelAccount::getChannelCode, code)
                .andEqual(AiCallChannelAccount::getDelFlag, 1);

        List<AiCallChannelAccount> aiCallChannelAccountList= aiCallChannelAccountMapper.findAllByCondition(graphCondition);
        return  aiCallChannelAccountList;
    }

    public Integer add(AiCallChannelAccount aiCallChannelAccount) {
        if(Objects.nonNull(aiCallChannelAccount)){
            Condition<AiCallChannelAccount> graphCondition = new Condition<>(AiCallChannelAccount.class);
            graphCondition.and()
                    .andEqual(AiCallChannelAccount::getChannelCode, aiCallChannelAccount.getChannelCode())
                    .andEqual(AiCallChannelAccount::getAccountName,aiCallChannelAccount.getAccountName())
                    .andEqual(AiCallChannelAccount::getDelFlag, 1);
            List<AiCallChannelAccount> aiCallChannelAccountList= aiCallChannelAccountMapper.findAllByCondition(graphCondition);
            if(CollectionUtil.isNotEmpty(aiCallChannelAccountList)){
                throw new CjjServerException(ErrorResponseConstant.ONE_CHANNEL_ONE_ACCOUNT_EXCEPTION_CODE, ErrorResponseConstant.ONE_CHANNEL_ONE_ACCOUNT_EXCEPTION_MSG);
            }
            return aiCallChannelAccountMapper.save(aiCallChannelAccount);
        }
        return new Integer(0);
    }

    public Integer deleteChannnelAccountById(Long id,String operatorName) {
        Condition<AiCallChannelAccount> graphCondition = new Condition<>(AiCallChannelAccount.class);
        graphCondition.and()
                .andEqual(AiCallChannelAccount::getId, id)
                .andEqual(AiCallChannelAccount::getDelFlag, 1);
        AiCallChannelAccount aiCallChannelAccount= aiCallChannelAccountMapper.findOne(graphCondition);
        if(Objects.isNull(aiCallChannelAccount)){
            return 0;
        }
        aiCallChannelAccount.setDelFlag(false);
        aiCallChannelAccount.setUpdatedBy(operatorName);
        aiCallChannelAccount.setUpdatedAt(new Date());
        return aiCallChannelAccountMapper.updateByPrimaryKey(aiCallChannelAccount);
    }

    public Integer updateChannnelAccount(AiCallChannelAccount aiCallChannelAccount) {
        aiCallChannelAccount.setUpdatedAt(new Date());
        return aiCallChannelAccountMapper.updateByPrimaryKey(aiCallChannelAccount);
    }
}
