package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.bo.AiSummaryCompletedMsg;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.repository.ResourceRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * ai小结
 *
 * @ClassName AiSummaryService
 * @Author liuyafei
 * @Date 2025 /9/10 15:06
 * @Version 1.0
 */
@Slf4j
@Service
public class AiSummaryService {
    @Resource
    private Configs configs;
    @Autowired
    private SwitchConfigs switchConfigs;
    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private RedisManager redisManager;
    @Autowired
    private CaseFollowupRecordService caseFollowupRecordService;

    /**
     * ai开关 false 手工补，true ai自动
     *
     * @param userId the user id
     * @return boolean
     */
    public boolean aiSummarySwitch(Long userId){

        int aiSummarySwitch = switchConfigs.getAiSummarySwitch();
        if(aiSummarySwitch==0){
            return false;
        }else if (aiSummarySwitch==1){
            //先查缓存
            String redisKey = getRedisKey(userId);

            Object obj = redisManager.getValueFromRedis(redisKey);
            if(obj!=null){
                if("0".equals(obj.toString())){
                    return false;
                }else{
                    return true;
                }
            }
            Long roleId=Long.parseLong(configs.getAiSummaryRoleId());
            int count = resourceRepository.countByRoleIdAndUserId(roleId,userId);
            redisManager.setToRedis(redisKey,count+"",2, TimeUnit.MINUTES);
            if(count==0){
                return false;
            }else{
                return true;
            }
        }else{
            return true;
        }
    }

    /**
     * Get redis key string.
     *
     * @param userId the user id
     * @return the string
     */
    public String getRedisKey(Long userId){

        return "ares:ai:summary:switch:"+userId;
    }


    /**
     * On message.
     *
     * @param aiSummaryCompletedMsg the ai summary completed msg
     */
    public void onMessage(AiSummaryCompletedMsg aiSummaryCompletedMsg){
        log.info("ai小结完成: {}", aiSummaryCompletedMsg);
        if(aiSummaryCompletedMsg.getOperatorId()==null||aiSummaryCompletedMsg.getOperatorId()==0){
            return;
        }
        if(!aiSummarySwitch(aiSummaryCompletedMsg.getOperatorId())){
            return;
        }
        try{
            caseFollowupRecordService.aiSummaryUpdateFollowUp(aiSummaryCompletedMsg);
        }catch (Exception e){
            log.warn("ai小结更新跟进记录异常: {}", e);
        }



    }
}
