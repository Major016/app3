package cn.caijiajia.collectioncore.service.aicall;

import cn.caijiajia.collectioncore.common.resp.AiCallChannelResp;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.AicallChannelStructMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallChannelMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChannel;
import cn.caijiajia.collectioncore.repository.AiCallChannelBORepository;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/7 18:38
 */

@Service
public class AICallChannelService {

    @Autowired
    private AiCallChannelBORepository aiCallChannelBORepository;

    @Autowired
    private AicallChannelStructMapper aicallChannelStructMapper;

    @Autowired
    private AiCallChannelMapper aiCallChannelMapper;

    @Autowired
    private Configs configs;

    public AiCallChannelResp getChannel(String code) {
        AiCallChannel aiCallChannel = aiCallChannelBORepository.getByCode(code);
        if(null==aiCallChannel){
            return null;
        }
        return aicallChannelStructMapper.mapChannel(aiCallChannel);
    }

    public Integer addChannnel(AiCallChannel aiCallChannel) {
        return aiCallChannelBORepository.add(aiCallChannel);
    }

    public Integer deleteChannnelByChannelCode(String code,String operatorName) {
        return aiCallChannelBORepository.deleteChannnelByChannelCode(code,operatorName);
    }

    public Integer updateChannel(AiCallChannel aiCallChannel) {
        return aiCallChannelBORepository.updateChannel(aiCallChannel);
    }

    /**
     * 供应商列表
     * @param tenant 租户 DH or DX
     * @return 供应商列表
     */
    public List<AiCallChannelResp> getAllChannel(String tenant){
        List<AiCallChannelResp> aiCallChannelRespList =new ArrayList<>();
        Condition<AiCallChannel> graphCondition = new Condition<>(AiCallChannel.class);
        graphCondition.and()
                .andEqual(AiCallChannel::getTenant, StringUtils.isNotBlank(tenant) ? tenant : "DH")
                .andEqual(AiCallChannel::getDelFlag, 1);

        List<AiCallChannel> aiCallChannels= aiCallChannelMapper.findAllByCondition(graphCondition);
        if(CollectionUtil.isNotEmpty(aiCallChannels)){
            aiCallChannels.forEach(item->{
                aiCallChannelRespList.add(aicallChannelStructMapper.mapChannel(item));
            });
        }
        return aiCallChannelRespList;
    }



    /**
     * 供应商列表
     * @param tenant 租户 DH or DX
     * @return 供应商列表
     */
    public List<AiCallChannelResp> getAllChannelByFilter(String tenant){
        List<AiCallChannelResp> aiCallChannelRespList =new ArrayList<>();
        Condition<AiCallChannel> graphCondition = new Condition<>(AiCallChannel.class);
        graphCondition.and()
                .andEqual(AiCallChannel::getTenant, StringUtils.isNotBlank(tenant) ? tenant : "DH")
                .andEqual(AiCallChannel::getDelFlag, 1);

        List<AiCallChannel> aiCallChannels= aiCallChannelMapper.findAllByCondition(graphCondition);
        List<String> blackList = configs.getTemplateChannelBlackList().get(tenant);
        if(CollectionUtil.isNotEmpty(aiCallChannels)){
            aiCallChannels.forEach(item->{
                if(CollectionUtil.isNotEmpty(blackList) && blackList.contains(item.getChannelCode())){
                    return;
                }
                aiCallChannelRespList.add(aicallChannelStructMapper.mapChannel(item));
            });
        }
        return aiCallChannelRespList;
    }
}
