package cn.caijiajia.aresjob.model;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * SendSmsCaseDTO
 *
 * @author shijianpeng
 */
@Data
public class SendSmsCaseDTO implements Serializable {
    private static final long serialVersionUID = 2066698734772946055L;
    @ExcelProperty("客户号")
    private String caseNumber;
    @ExcelProperty("客户姓名")
    private String customerName;
    @ExcelProperty("客户注册手机号")
    private String phone;
    @ExcelProperty("经办姓名")
    private String collectorName;
    @ExcelProperty("经办所属组织机构名称")
    private String collectorDeptName;
    @ExcelProperty("组织机构回电号码")
    private String collectorDeptPhone;
}
