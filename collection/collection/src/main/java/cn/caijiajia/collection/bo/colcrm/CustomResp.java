package cn.caijiajia.collection.bo.colcrm;

import cn.caijiajia.collection.common.serialzer.MobileLastSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomResp {

    private List<String> accounts;

    private CustomKeyInfo customKeyInfo;

    private CustomBasicInfo customBasicInfo;
    /**
     * key cartType+index
     * value cardNo
     */
    private Map<String,Object> customCardInfo;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CustomKeyInfo {
        private String uid;
        /**
         * format yyyy-MM-dd
         */
        private String createdAt;

        private Integer creditLimit;

        private String blockCode;

        private String historyStatus;

        private String defaultDebitCard;

        private String debitCardBank;
        /**
         * format yyyy-MM-dd HH:mm:ss
         */
        private String debitCardUpdatedAt;

        private Integer creditLimitSum;

        private Integer availableLimit;

        private String currentStatus;
        /**
         * format yyyy-MM-dd HH:mm:ss
         */
        private String lastLogin;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CustomBasicInfo {
        private String name;

        private String customerNo;
        @JSONField(serializeUsing = MobileLastSerializer.class)
        private String mobile;

        private String identificationNo;
        //男，女
        private String sex;

        private String marriage;
        private String identAddress;
        private String cardValidDate;
        private String issueGroup;
        private String academic;
        private String email;
        private String city;
        private String rsv;
        private String closeName;
        @JSONField(serializeUsing = MobileLastSerializer.class)
        private String closeMobile;
        private String commonName;
        @JSONField(serializeUsing = MobileLastSerializer.class)
        private String commonMobile;


    }

}


