package cn.fintecher.fplms.service.model.response;



import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**  试跑 - 分案结果明细
 * @Author: chenyuhu
 * @Date: 2021/7/14 15:58
 * @Description:
 */
@Data
public class TryToRunAllotDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ExcelIgnore
    private Long id;

    @ApiModelProperty("用户ID")
    @ExcelProperty(value = "uid",index = 0)
    private String uid;

    @ApiModelProperty("客户号")
    @ExcelProperty(value = "客户号",index = 1)
    private String caseNumber;

    @ApiModelProperty(value = "规则码code")
    @ExcelProperty(value = "规则码code",index = 2)
    private String ruleCode;

    @ApiModelProperty("所属机构ID")
    @ExcelProperty(value = "所属机构ID",index = 3)
    private Long deptId;

    @ApiModelProperty("所属机构编码")
    @ExcelProperty(value = "所属机构编码",index = 6)
    private String deptCode;

    @ApiModelProperty("所属机构名称")
    @ExcelProperty(value = "所属机构名称",index = 7)
    private String deptName;

    @ApiModelProperty("普通催收员ID")
    @ExcelProperty(value = "催收员ID",index = 8)
    private Long currentCollectorId;

    @ApiModelProperty("催收员代号（经办代号）")
    @ExcelProperty(value = "催收员code",index = 9)
    private String currentCollectorCode;

    @ApiModelProperty("普通催收员")
    @ExcelProperty(value = "催收员姓名",index = 10)
    private String currentCollectorRealName;

    @ApiModelProperty(value = "留案到期日期（指定锁定时间）")
    @ExcelProperty(value = "留案到期日期",index = 11)
    private Date leaveDueDate;

    @ApiModelProperty("创建时间")
    @ExcelProperty(value = "创建时间",index = 12)
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @ExcelProperty(value = "修改时间",index = 13)
    private Date updatedAt;

    @ApiModelProperty("分案金额")
    @ExcelProperty(value = "分案金额",index = 4)
    private BigDecimal totalOverdueAmount;

    @ApiModelProperty("逾期天数")
    @ExcelProperty(value = "逾期天数",index = 5)
    private Integer overdueDays;

}
