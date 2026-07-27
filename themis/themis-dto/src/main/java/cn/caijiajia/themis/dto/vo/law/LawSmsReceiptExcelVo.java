package cn.caijiajia.themis.dto.vo.law;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * The type Law sms receipt excel vo.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /10/8
 */
@Data
public class LawSmsReceiptExcelVo {
    @ApiModelProperty("订单号")
    @ExcelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty("债权主体")
    @ExcelProperty(value = "债权主体")
    private String transferSubject;

    @ApiModelProperty("受让方")
    @ExcelProperty(value = "受让方")
    private String assignedSubject;

    @ApiModelProperty("客户姓名")
    @ExcelProperty(value = "客户姓名")
    private String cusNam;

    @ApiModelProperty("客户手机号")
    @ExcelProperty(value = "客户手机号")
    private String phone;

    @ApiModelProperty("发送时间")
    @ExcelProperty(value = "发送时间")
    @DateTimeFormat(value = "yyyy-MM-dd HH:mm:ss")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date sendAt;

    @ApiModelProperty("短信内容")
    @ExcelProperty(value = "短信内容")
    private String smsContent;
}
