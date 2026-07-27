package cn.caijiajia.collectioncore.service.aicall;

import cn.caijiajia.collectioncore.common.resp.AiCallChannelAccountResp;
import cn.caijiajia.collectioncore.config.structmap.AiCallChannelAccountStructMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChannel;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChannelAccount;
import cn.caijiajia.collectioncore.repository.AiCallChannelAccountBORepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/8 16:11
 */
@Service
public class AiCallChannelAccountService {

    @Autowired
    private AiCallChannelAccountBORepository aiCallChannelAccountBORepository;

    @Autowired
    private AiCallChannelAccountStructMapper aiCallChannelAccountStructMapper;

    public List<AiCallChannelAccountResp> getAccountByChannelCode(String code) {
        List<AiCallChannelAccount> aiCallChannelAccountList = aiCallChannelAccountBORepository.getByChannelCode(code);
        if(null==aiCallChannelAccountList){
            return null;
        }
        List<AiCallChannelAccountResp> aiCallChannelAccountRespList=new ArrayList<>();
        aiCallChannelAccountList.forEach(item->{
            aiCallChannelAccountRespList.add(aiCallChannelAccountStructMapper.mapChannelAccount(item));
        });
        return aiCallChannelAccountRespList;
    }

    public Integer addChannnelAccount(AiCallChannelAccount aiCallChannelAccount) {
        return aiCallChannelAccountBORepository.add(aiCallChannelAccount);
    }

    public Integer deleteChannnelAccountById(Long id,String operatorName) {
        return aiCallChannelAccountBORepository.deleteChannnelAccountById(id,operatorName);
    }

    public Integer updateChannelAccount(AiCallChannelAccount aiCallChannelAccount) {
        return aiCallChannelAccountBORepository.updateChannnelAccount(aiCallChannelAccount);
    }
}
