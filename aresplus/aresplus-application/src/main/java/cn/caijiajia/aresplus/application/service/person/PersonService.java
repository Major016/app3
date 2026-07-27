package cn.caijiajia.aresplus.application.service.person;

import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.person.PhoneType;
import cn.caijiajia.customercenter.sdk.CustomerContactFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.req.QueryLatestForm;
import cn.caijiajia.personas.common.resp.ConstactResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author shijianpeng
 */
@Service
public class PersonService {
    @Resource
    private CustomerContactFeignClientProxy customerContactFeignClientProxy;

    /**
     * 获取本人号码
     *
     * @param uid uid
     * @return String
     */
    public String getRegisterPhone(String uid) {
        // 获取手机号码
        String phone = this.getPhoneByPhoneType(uid, PhoneType.PHONE_TYPE_REGISTER_PHONE.getCode());
        if (StringUtils.isBlank(phone)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "无法从号码平台获取本人号码！");
        }
        return phone;
    }

    /**
     * 根据类型，获取号码
     *
     * @param uid       uid
     * @param phoneType phoneType
     * @return String
     */
    public String getPhoneByPhoneType(String uid, String phoneType) {
        QueryLatestForm queryLatestForm = new QueryLatestForm();
        queryLatestForm.setQuerySystem(Constants.ARESPLUS);
        // 固定：AI_CALL : AI催收
        queryLatestForm.setUseScene("AI_CALL");
        queryLatestForm.setUids(Collections.singletonList(uid));
        Map<String, List<ConstactResponse>> listMap;
        // new sdk
        listMap = customerContactFeignClientProxy.queryLatest(queryLatestForm);
        if (listMap == null) {
            return null;
        }
        for (List<ConstactResponse> respList : listMap.values()) {
            for (ConstactResponse constactResponse : respList) {
                if (phoneType.equals(constactResponse.getPhoneType())) {
                    return constactResponse.getPhone();
                }
            }
        }
        return null;
    }

}
