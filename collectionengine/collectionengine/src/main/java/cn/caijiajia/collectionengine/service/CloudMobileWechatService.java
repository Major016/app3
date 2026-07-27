package cn.caijiajia.collectionengine.service;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.ares.PlcCloudMobileAccount;
import cn.caijiajia.collectionengine.domain.ares.PlcCloudMobileAccountExample;
import cn.caijiajia.collectionengine.domain.ares.PlcPersonalContact;
import cn.caijiajia.collectionengine.mapper.ares.PlcCaseInfoMapper;
import cn.caijiajia.collectionengine.mapper.ares.PlcCloudMobileAccountMapper;
import cn.caijiajia.collectionengine.mapper.ares.PlcPersonalContactMapper;
import cn.caijiajia.collectionengine.req.CloudMobileWechatExecStrategyReq;
import cn.caijiajia.collectionengine.resp.CloudMobileWechatExecStrategyResp;
import cn.hutool.crypto.digest.DigestUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * The type Cloud mobile wechat service.
 */
@Service
@Slf4j
public class CloudMobileWechatService {

    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private Configs configs;
    @Autowired
    private PlcCloudMobileAccountMapper plcCloudMobileAccountMapper;
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcPersonalContactMapper plcPersonalContactMapper;

    /**
     * Cloud mobile wechat exec strategy cloud mobile wechat exec strategy resp.
     *
     * @param cloudMobileWechatExecStrategyReq the cloud mobile wechat exec strategy req
     * @return the cloud mobile wechat exec strategy resp
     */
    public CloudMobileWechatExecStrategyResp cloudMobileWechatExecStrategy(CloudMobileWechatExecStrategyReq cloudMobileWechatExecStrategyReq){

        String uid = cloudMobileWechatExecStrategyReq.getUid();
        Map<String, Object> facts=new HashMap<>();
        facts.put("uid",uid);
        facts.put("phone_sha256",cloudMobileWechatExecStrategyReq.getCustPhoneSha256());
        facts.put("stranger_id",cloudMobileWechatExecStrategyReq.getStrangerId());
        facts.put("aochuang_username", cloudMobileWechatExecStrategyReq.getAochuangUserName());
        facts.put("wechat_account_id", cloudMobileWechatExecStrategyReq.getWechatAccountId());
        facts.put("msg_content", cloudMobileWechatExecStrategyReq.getMsgContent());
        facts.put("operate_type", cloudMobileWechatExecStrategyReq.getOperateType());
        facts.put("staff_id", getStaffId(cloudMobileWechatExecStrategyReq.getAochuangUserName()));
        facts.put("phone", getPhone(uid,cloudMobileWechatExecStrategyReq.getCustPhoneSha256()));

        String bizKey= configs.getWechatBizKey();
        String uuid = UUID.randomUUID().toString();

        CloudMobileWechatExecStrategyResp cloudMobileWechatExecStrategyResp = new CloudMobileWechatExecStrategyResp();
        cloudMobileWechatExecStrategyResp.setAllow(false);
        cloudMobileWechatExecStrategyResp.setRefuseCode("3001");
        cloudMobileWechatExecStrategyResp.setRefuseDesc("策略执行异常");

        try {
            BizflowResp bizflowResp = bizFlowService.runBizFlow(bizKey, uuid, facts);
            if (bizflowResp != null && BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                Map<String,String> outPut=(Map<String,String>)bizflowResp.getFacts().get("OUTPUT");
               boolean isAllow = "True".equals(outPut.get("is_allow"))?true:false;
                cloudMobileWechatExecStrategyResp.setAllow(isAllow);
                if(!isAllow){
                    cloudMobileWechatExecStrategyResp.setRefuseCode(outPut.get("refuse_code"));
                    cloudMobileWechatExecStrategyResp.setRefuseDesc(outPut.get("refuse_msg"));
                }else{
                    cloudMobileWechatExecStrategyResp.setRefuseCode("");
                    cloudMobileWechatExecStrategyResp.setRefuseDesc("");
                }
            }


        } catch (Exception e) {

            log.error("【cloudMobileWechatExecStrategy】执行bizflow异常", e);
        }

        return cloudMobileWechatExecStrategyResp;
    }

    /**
     * Get phone string.
     *
     * @param uid         the uid
     * @param sha256Phone the sha 256 phone
     * @return the string
     */
    public String getPhone(String uid,String sha256Phone){
        String phone = null;
        if(StringUtils.isBlank(uid)||StringUtils.isBlank(sha256Phone)){
            return phone;
        }
        String caseNumber = plcCaseInfoMapper.getCaseNumberByUid(uid);
        if(StringUtils.isBlank(caseNumber)){
            return phone;
        }
        List<String> list = plcPersonalContactMapper.selectPhoneByCaseNumber(caseNumber);
        if(CollectionUtils.isEmpty(list)){
            return phone;
        }
       for(int i=0;i<list.size();i++){
            if(sha256Phone.equals(DigestUtil.sha256Hex(list.get(i)))){
                phone = list.get(i);
                break;
            }
        }
       return phone;


    }

    /**
     * Get staff id string.
     *
     * @param aochuangUserName the aochuang user name
     * @return the string
     */
    public String getStaffId(String  aochuangUserName){
        PlcCloudMobileAccountExample example = new PlcCloudMobileAccountExample();
        example.createCriteria().andMobileAccountEqualTo(aochuangUserName);

        List<PlcCloudMobileAccount> list = plcCloudMobileAccountMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(list)){
            return null;
        }else{
            return list.get(0).getStaffUserName();
        }
    }
}
