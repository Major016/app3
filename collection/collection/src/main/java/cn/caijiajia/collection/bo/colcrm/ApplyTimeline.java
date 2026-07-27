package cn.caijiajia.collection.bo.colcrm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApplyTimeline {
    private String source; // 数据来源
    private Long stepPhoto; // 人脸识别
    private Long stepId; // 身份验证
    private Long stepCard; // 银行卡验证
    private Long stepPerson; // 个人信息
    private Long stepMobile; // 手机号验证
}