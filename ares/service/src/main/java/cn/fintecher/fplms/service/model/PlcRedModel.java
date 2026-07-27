package cn.fintecher.fplms.service.model;
import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.handler.inter.IExcelDataModel;
import cn.afterturn.easypoi.handler.inter.IExcelModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.util.Date;


/**
 * @Author tzl
 * @Date 2021/6/27 16:42
 * @Desc
 */
@Data
public class PlcRedModel  implements IExcelDataModel, IExcelModel {

    /**
     * 行号
     */
    private Integer rowNum;

    /**
     * 错误消息
     */
    private String errorMsg;

    @ApiModelProperty(notes = "id")
    private Long id;

    @ApiModelProperty("联系信息值(电话号码)")
    @Excel(name = "电话号码")
    private String  contValue;

    @ApiModelProperty("单位名称")
    @Excel(name = "单位名称")
    private String  unitName;

    @ApiModelProperty("敏感类型")
    @Excel(name = "敏感类型")
    private String  agilityType;

    @ApiModelProperty("数据来源")
    @Excel(name = "数据来源")
    private String  fromSource;

    @ApiModelProperty("创建人id")
    private Long cperatorId;

    @ApiModelProperty("创建人姓名")
    private String  createdRealName;


    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("删除状态  0：未删除；1：已删除")
    private String deleteStatus;


}
