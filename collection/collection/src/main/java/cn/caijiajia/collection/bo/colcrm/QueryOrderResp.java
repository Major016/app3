package cn.caijiajia.collection.bo.colcrm;

import cn.caijiajia.collection.common.serialzer.MobileLastSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryOrderResp {
    private String orderId;
    private String createdAt;
    private String orderStatus;
    private Integer packageNum;
    private String principal;
    private String deliveryFee;
    private String payType;
    private String orderNo;
    private String payAt;
    private String userName;  // 收件人
    @JSONField(serializeUsing = MobileLastSerializer.class)
    private String phone;     // 收件手机号
    private String address;   // 配送地址
    private String billTitle; // 发票抬头
    private String billFee;   // 发票金额
    private List<Package> packages;
    private String cusOrderId;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Package {
        private String waybillId;
        private String logisticsCompany;
        private String deliveryTime;
        private String logisticsStatus;
        private String freight; //运费拿掉
        private String suppliers;
        private List<PackageGood> packageGoods;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PackageGood {
        private String skuNo;
        private String skuName;
        private String price;
        private Integer num;
        private String couponPrice;
        private String activePrice;
        private String totalPrice;
        private String skuStatus;
    }
}

