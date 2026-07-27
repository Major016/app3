package cn.caijiajia.collectioncore.service.systemparam;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerContactDto;
import cn.caijiajia.customercenter.feignclient.CustomerContactFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 客户社会关系系统参数。
 *
 * @author codex
 */
@Service
@Slf4j
public class CustomerRelationParamValueHandler implements SystemTypeParamValueHandler {

    public static final String PARAM_KEY = "customer_relation";

    private static final String INTERNAL_STAFF_CUSTOMER_RELATION_KEY = "customerRelation";

    @Autowired
    private CustomerContactFeignClient customerContactFeignClient;

    @Autowired
    private Configs configs;

    @Override
    public String getParamKey() {
        return PARAM_KEY;
    }

    @Override
    public String getValue(SystemTypeParamValueContext context) {
        if (Objects.isNull(context) || StringUtils.isBlank(context.getUid()) || StringUtils.isBlank(context.getMobile())) {
            log.warn("[CustomerRelationParamValueHandler] customer_relation param missing uid or mobile,context:{}", context);
            return ErrorResponseConstant.D_999;
        }

        try {

            Map<String, String> internalStaffVariate = Optional.ofNullable(configs.getAiInternalStaffVariate())
                    .map(aiInternalStaffVariate -> aiInternalStaffVariate.get(context.getUid()))
                    .orElse(null);
            if (Objects.nonNull(internalStaffVariate)) {
                return StringUtils.defaultIfBlank(internalStaffVariate.get(INTERNAL_STAFF_CUSTOMER_RELATION_KEY),
                        ErrorResponseConstant.D_999);
            }

            ResponseData<List<CustomerContactDto>> response = customerContactFeignClient.queryContactInfo(context.getUid(), null, false);
            List<CustomerContactDto> contactList = Optional.ofNullable(response)
                    .map(ResponseData::getData)
                    .orElse(null);
            if (CollectionUtils.isEmpty(contactList)) {
                log.warn("[CustomerRelationParamValueHandler] customer_relation contact list is empty,uid:{},mobile:{}",
                        context.getUid(), context.getMobile());
                return ErrorResponseConstant.D_999;
            }
            List<CustomerContactDto> matchedContacts = contactList.stream()
                    .filter(contact -> Objects.nonNull(contact)
                            && StringUtils.equals(context.getMobile(), contact.getContactMobile())
                            && Objects.nonNull(contact.getContactRelation()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(matchedContacts)) {
                return ErrorResponseConstant.D_999;
            }
            CustomerContactDto customerContactDto = matchedContacts.size() == 1
                    ? matchedContacts.get(0)
                    : matchedContacts.get(ThreadLocalRandom.current().nextInt(matchedContacts.size()));
            return Optional.ofNullable(customerContactDto.getContactRelation())
                    .map(ContactRelationEnum::getDesc)
                    .filter(StringUtils::isNotBlank)
                    .orElse(ErrorResponseConstant.D_999);
        } catch (Exception e) {
            log.error("[CustomerRelationParamValueHandler] customer_relation query contact info error,uid:{},mobile:{}",
                    context.getUid(), context.getMobile(), e);
            return ErrorResponseConstant.D_999;
        }
    }
}
