package cn.caijiajia.collection.service;

import cn.caijiajia.collection.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.collection.ares.mapper.PlcCloudMobileAccountLogMapper;
import cn.caijiajia.collection.common.req.CloudMobileQueryPhoneReq;
import cn.hutool.crypto.digest.DigestUtil;
import cn.sunline.common.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

/**
 * 云手机服务
 */
@Service
@Slf4j
public class CloudMobileService {


    @Autowired
    private PlcCloudMobileAccountLogMapper plcCloudMobileAccountLogMapper;

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;

    /**
     * Gets phone by uid sha 256.
     *
     * @param cloudMobileQueryPhoneReq the cloud mobile query phone req
     * @return the phone by uid sha 256
     */
    public String getPhoneByUidSha256(CloudMobileQueryPhoneReq cloudMobileQueryPhoneReq) {
        String phone="";

        String caseNumber = plcCaseInfoMapper.getCaseNumberByUid(cloudMobileQueryPhoneReq.getUid());
        if(StringUtils.isBlank(caseNumber)){
            return phone;
        }
        List<String> list = plcCloudMobileAccountLogMapper.getPhoneByUid(caseNumber);
        if(CollectionUtils.isEmpty(list)){
            return phone;
        }
        for (String s : list) {
            if(DigestUtil.sha256Hex(s).equals(cloudMobileQueryPhoneReq.getSha256Phone())){
                phone = s;
                break;
            }
        }
        return phone;
    }


    /**
     * Gets user name by cloud account.
     *
     * @param cloudAccount the cloud account
     * @param sessionTime  the session time
     * @return the user name by cloud account
     */
    public String getUserNameByCloudAccount(String cloudAccount, Date sessionTime) {

        return plcCloudMobileAccountLogMapper.getUserNameByCloudAccount(cloudAccount,sessionTime);
    }


    /**
     * 根据用户ID和手机号码获取对应的手机验证码
     * 该方法使用SHA-256加密算法对用户ID和手机号码进行加密，以确保数据传输的安全性
     * 主要用于在云计算移动查询服务中，通过用户的唯一标识和联系方式来获取验证信息
     *
     * @param cloudMobileQueryPhoneReq 包含用户ID和手机号码的请求对象，用于查询手机验证码
     * @return 返回加密后的手机验证码字符串如果查询不到结果或者输入参数为空，则返回空字符串
     */
    public String getPhoneCodeByUidSha256(CloudMobileQueryPhoneReq cloudMobileQueryPhoneReq) {
        String phone="D#999";

        String caseNumber = plcCaseInfoMapper.getCaseNumberByUid(cloudMobileQueryPhoneReq.getUid());
        if(StringUtils.isBlank(caseNumber)){
            return phone;
        }
        List<String> list = plcCloudMobileAccountLogMapper.getPhoneByUid(caseNumber);
        if(CollectionUtils.isEmpty(list)){
            return phone;
        }
        for (String s : list) {
            if(DigestUtil.sha256Hex(s).equals(cloudMobileQueryPhoneReq.getSha256Phone())){
                phone = s;
                break;
            }
        }
        if(StringUtils.isNotBlank(phone)&&!"D#999".equals(phone)){
            List<String> phoneCodes  = plcCloudMobileAccountLogMapper.getPhoneCodesByCaseNumberPhone(caseNumber,phone);
            if(!CollectionUtils.isEmpty(phoneCodes)){
                phone = String.join(",",phoneCodes);
            }else{
                phone = "D#999";
            }
        }
        return phone;
    }
}
