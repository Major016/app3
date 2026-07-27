package cn.caijiajia.collectionchannel.application.service.person.shuhe;

import cn.caijiajia.collectionchannel.application.service.person.PersonStrategy;
import cn.caijiajia.collectionchannel.application.service.person.shuhe.feginclient.CollectionFeignClient;
import cn.caijiajia.collectionchannel.application.service.person.shuhe.feginclient.resp.UserExtendInfoResp;
import cn.caijiajia.collectionchannel.dto.req.person.PersonReq;
import cn.caijiajia.collectionchannel.dto.resp.person.PersonResp;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * 客户信息-数禾
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ShuHePersonStrategy extends PersonStrategy {
    @Resource
    private CollectionFeignClient collectionFeignClient;
    @Resource
    private CustomerFeignClientProxy customerFeignClientProxy;

    @Override
    public PersonResp getPerson(PersonReq personReq) {
        PersonResp personResp = PersonResp.success(new PersonResp());
        // 校验
        String uid = personReq.getUid();
        if (StringUtils.isBlank(uid)) {
            log.info("uid is blank,req:{}", personReq);
            return null;
        }
        List<UserApplyInfoResp> userApplyInfoRespList = customerFeignClientProxy.getUserApplyInfo(UserApplyInfoReq.builder().uid(uid).build());
        if (!CollectionUtils.isEmpty(userApplyInfoRespList)) {
            UserApplyInfoResp userApplyInfoResp = userApplyInfoRespList.get(0);
            personResp.setCustomerNation(userApplyInfoResp.getNation());
            personResp.setEducationDegree(userApplyInfoResp.getAcademic());
            personResp.setMarriage(userApplyInfoResp.getMarriage());
            personResp.setIdCard(userApplyInfoResp.getIdentificationNo());
            personResp.setIdCardAddress(userApplyInfoResp.getIdentAddress());
            personResp.setCompanyName(userApplyInfoResp.getCompanyName());
            personResp.setEmail(userApplyInfoResp.getEmail());
            personResp.setName(userApplyInfoResp.getName());
            personResp.setMobile(userApplyInfoResp.getMobile());
        }
        // 类型是BALANCE_TRANSFER，用在默认卡号
        UserExtendInfoResp userExtendInfoResp = collectionFeignClient.getUserExtendInfo(uid, "HB",
                "BALANCE_TRANSFER");
        if (userExtendInfoResp != null) {
            personResp.setAge(userExtendInfoResp.getAge());
            personResp.setVerifyTime(userExtendInfoResp.getHeavyAuditPassTime());
            personResp.setDefaultDeductBankName(userExtendInfoResp.getDefaultDeductCardBank());
            personResp.setDefaultDeductCardNo(userExtendInfoResp.getDefaultDeductCardNo());
        }
        return personResp;
    }

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.SHU_HE;
    }
}
