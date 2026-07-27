package cn.caijiajia.collection.bo.colcrm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReviewInfoVo {
    private String productName; // 产品名称
    private String model; // 手机机型
    private String city; // 定位城市
    private Long stepPhoto; // 人脸识别
    private Long stepId; // 身份验证
    private Long stepCard; // 银行卡验证
    private Long stepPerson; // 个人信息
    private Long stepMobile; // 手机号验证
    private String auditStatus; // 审核状态
    private String lawStatus; // 征审状态
    private String rejectedReason; // 被拒原因
    private Long endTime; // 征审结束时间
}
