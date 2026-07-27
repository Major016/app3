package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.enums.CommonState;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * OutSourceCompanyModel
 *
 * @author shijianpeng
 */
@ApiModel(description = "OutSourceCompanyModel")
@Data
public class OutSourceCompanyModel implements Serializable {
    private static final long serialVersionUID = -8586586185417961810L;
    private Long id;
    @ApiModelProperty("公司名称")
    private String companyName;
    @ApiModelProperty("公司代码")
    private String companyCode;
    @ApiModelProperty("联系人姓名")
    private String contactName;
    @ApiModelProperty("公司状态")
    private CommonState companyStatus;
    @ApiModelProperty("联系人电话")
    private String contactPhone;
    @ApiModelProperty("联系邮箱")
    private String contactEmail;
    @ApiModelProperty("开始作业时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date startWork;
    @ApiModelProperty("适用手别")
    private String handLevel;
    @ApiModelProperty("签约日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date contractDate;
    @ApiModelProperty("合同到期日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date contractDueDate;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("催收区域")
    private Long collectionAreaId;
    @ApiModelProperty("Sftp地址")
    private String sftpHost;
    @ApiModelProperty("Sftp端口")
    private String sftpPort;
    @ApiModelProperty("Sftp路径")
    private String sftpPath;
    @ApiModelProperty("Sftp账户")
    private String sftpAccount;
    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    @ApiModelProperty("创建人ID")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Long createdId;
    @ApiModelProperty("创建人姓名")
    private String createdRealName;
    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
    @ApiModelProperty("修改人id")
    private Long updatedId;
    @ApiModelProperty("修改人姓名")
    private String updatedRealName;
    @ApiModelProperty("删除标记 0 未删除  1已删除")
    private Integer archive;
    @ApiModelProperty("日更开关：ENABLED启用  DISABLED 禁用")
    private CommonState dailySwitch;
    @ApiModelProperty("案件字段")
    private String caseFile;
    @ApiModelProperty("订单字段")
    private String orderFile;
    @ApiModelProperty("催记回传")
    private String followupFlag;
}
