package cn.caijiajia.collectionchannel.application.service.person.mydc;

import cn.caijiajia.collectionchannel.application.service.person.PersonStrategy;
import cn.caijiajia.collectionchannel.dto.req.person.PersonReq;
import cn.caijiajia.collectionchannel.dto.resp.person.PersonResp;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantCaseExtInfoDAO;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.infrastructure.po.TenantCaseExtInfo;
import cn.caijiajia.collectionchannel.infrastructure.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * 客户信息-蚂蚁贷超
 *
 */
@Slf4j
@Service
public class MydcPersonStrategy extends PersonStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private TenantCaseExtInfoDAO tenantCaseExtInfoDAO;

    @Override
    public PersonResp getPerson(PersonReq personReq) {
        String uid = personReq.getUid();
        TenantCaseExtInfo tenantCaseExtInfo = tenantCaseExtInfoDAO.selectByTenantCodeAndUid(super.getTenantCode(), uid);
        if (tenantCaseExtInfo == null) {
            logger.info("tenantCaseExtInfo is null,uid:{}", uid);
            return null;
        }
        PersonResp personResp = PersonResp.success(new PersonResp());
        Optional.ofNullable(tenantCaseExtInfo.getCustomerAge()).ifPresent(age -> personResp.setAge(String.valueOf(age)));
        personResp.setMarriage(tenantCaseExtInfo.getCustomerMarriage());
        personResp.setIdCardAddress(tenantCaseExtInfo.getIdAddress());
        personResp.setCompanyName(tenantCaseExtInfo.getCompanyName());
        personResp.setVerifyTime(DateUtils.formatDate(tenantCaseExtInfo.getApplyAuditAcceptedTime(),
                DateUtils.YMDHMS2));
        personResp.setDefaultDeductBankName(tenantCaseExtInfo.getDefaultDeductBankName());
        personResp.setDefaultDeductCardNo(tenantCaseExtInfo.getDefaultDeductCardNo());
        personResp.setEmail(tenantCaseExtInfo.getEmail());
        return personResp;
    }

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.MYDC;
    }
}
