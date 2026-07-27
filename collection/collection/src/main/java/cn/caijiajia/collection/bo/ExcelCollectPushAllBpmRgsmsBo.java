package cn.caijiajia.collection.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class ExcelCollectPushAllBpmRgsmsBo {

    @ExcelProperty("uid")
    private String uid;

    @ExcelProperty("客户号")
    private String customerNo;

    @ExcelProperty("发送时间")
    private String crtTime;

    @ExcelProperty("手机号")
    private String phone;


    @ExcelProperty("关系")
    private String socialRelations;

    @ExcelProperty("发送渠道")
    private String channelName;

    @ExcelProperty("短信内容")
    private String smsContent;
}
