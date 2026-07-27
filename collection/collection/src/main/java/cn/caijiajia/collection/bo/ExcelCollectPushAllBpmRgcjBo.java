package cn.caijiajia.collection.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class ExcelCollectPushAllBpmRgcjBo {


    @ExcelProperty("uid")
    private String uid;


    @ExcelProperty("客户号")
    private String customerNo;


    @ExcelProperty("关系")
    private String socialRelations;


    @ExcelProperty("催记时间")
    private Date callTime;


    @ExcelProperty("接通时间")
    private Date answerTime;


    @ExcelProperty("结束时间")
    private Date endTime;


    @ExcelProperty("通话时长/秒")
    private Long talkDuration;


    @ExcelProperty("经办姓名")
    private String operatorName;


    @ExcelProperty("手机号")
    private String phone;


    @ExcelProperty("催记内容")
    private String followupPhoneCodeName;


    @ExcelProperty("催收方式")
    private String isAi;


    @ExcelProperty("桶名")
    private String bucketName;


    @ExcelProperty("录音地址")
    private String recordFileUrl;


    @ExcelProperty("催记编号")
    private String callId;


}
