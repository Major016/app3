package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.service.feign.CustomerSystemFeignClient;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * @author xiongzixuan
 */
@RestController
public class CustomerSystemInfoController {

    @Resource
    private CustomerSystemFeignClient customerSystemFeignClient;


    @PostMapping("/api/csr/businessService/{uid}/{connectionId}")
    public String getCustomerServiceSummary(@PathVariable("uid") String uid, @PathVariable("connectionId") String connectionId) {
        String result = customerSystemFeignClient.getCustomerServiceSummaryV2(uid);
        if (StringUtils.isBlank(result)) {
            return result;
        }
        JSONObject jsonObject = JSON.parseObject(result, JSONObject.class);
        List<ServiceSummaryVO> list = JSON.parseArray(jsonObject.getString("list"), ServiceSummaryVO.class);
        if (CollectionUtils.isEmpty(list)) {
            return result;
        }
        list.forEach(obj -> {
//            obj.setCallerNum(PrivacyUtil.encryptPhoneNo(obj.getCallerNum()));
            Date date = DateUtils.parseDateTime(obj.getCreatedAt(), DateUtils.YMDHMS2);
            obj.setCreatedAtByDate(date);
        });
        list.sort(Comparator.comparing(ServiceSummaryVO::getCreatedAtByDate).reversed());
        jsonObject.put("list", list);
        return jsonObject.toJSONString();
    }

    @Data
    static class ServiceSummaryVO {
        private String contentCode;
        private String content;
        private String remark;
        private String ccType;
        private String serviceType;
        private String tags;
        private String createdAt;
        private String uid;
        private String callerNum;
        private String interactionType;
        private String caseNumber;
        private String connId;
        private String source;
        private String customerNo;
        private Date createdAtByDate;
    }

}
