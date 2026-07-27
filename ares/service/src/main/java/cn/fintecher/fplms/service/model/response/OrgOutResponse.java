package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.model.OrgOutEntity;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * @ Author     ：mmzs.
 * @ Date       ：Created in 16:38 2020/12/7
 * @ Description：
 * @ Modified By：
 * @Version: $
 */
public class OrgOutResponse extends OrgOutEntity {
    private static final long serialVersionUID = -1L;
    /**
     * 外包机构名称
     */
    private String outOrgName;
    /**
     * 外包机构类型1：外包催收 2：外包诉讼
     */
    private int outOrgType;
    /**
     * 工商登记码
     */
    private String registrationCode;
    /**
     * 分案代码
     */
    private String divisionCode;
    /**
     * 联系人姓名
     */
    private String contactsName;
    /**
     * 联系人手机号
     */
    private String contactsPhone;
    /**
     * 联系人地址
     */
    private String contactsArea;
    /**
     * 外联系人邮箱
     */
    private String contactsEmail;
    /**
     * 机构管理员
     */
    private String orgAdmin;
    /**
     * 签约日期
     */
    private Date signTime;
    /**
     * 催收区域
     */
    private String collectionArea;
    /**
     * 分案状态 0:开启  1：关闭
     */
    private Integer divisionStatus;
    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;
    /**
     * 状态0：正常 1：归档
     */
    private Integer status;
    /**
     * 更新时间
     */
    private Date updateTime;
    /**
     * 修改人id
     */
    private Long updateUserId;
    /**
     * 修改人姓名
     */
    private String updateRealName;

}
