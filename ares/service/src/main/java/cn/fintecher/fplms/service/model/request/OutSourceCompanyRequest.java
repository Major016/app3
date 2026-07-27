package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.entity.managentment.QOutSourceCompany;
import cn.hutool.core.date.DateUtil;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.StringTemplate;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**  委外公司
 * @Author: chenyuhu
 * @Date: 2021/7/19 15:31
 * @Description:
 */
@Data
public class OutSourceCompanyRequest {

    private Long id;

    @ApiModelProperty("公司名称")
    @NotBlank(message = "请填写公司名称")
    private String companyName;

    @ApiModelProperty("公司code")
    @NotBlank(message = "请填写公司代码")
    private String companyCode;

    @ApiModelProperty("部门ID")
    @NotNull(message = "请选择组织架构")
    private List<Long> deptIdList;

    @ApiModelProperty("部门名称")
    private String deptName;

    @ApiModelProperty("部门代码")
    private String deptCode;

    @ApiModelProperty()
    @NotBlank(message = "联系人姓名不能为空")
    private String contactName;

    @ApiModelProperty("")
    private CommonState companyStatus;

    @ApiModelProperty()
    @NotBlank(message = "联系人电话不能为空")
    private String contactPhone;

    @Email(message = "请填写正确的邮箱")
    @NotNull(message = "邮箱不能为空")
    private String contactEmail;

    @ApiModelProperty()
    @NotNull(message = "请选择开始作业时间")
    private Date startWork;

    @ApiModelProperty("适用手别")
    @NotNull(message = "请选择适用手别")
    private String handLevel;

    private Date contractDate;

    private Date contractDueDate;

    @ApiModelProperty()
    private String remark;

    private Long collectionAreaId;

    @ApiModelProperty("Sftp地址")
    private String sftpHost;

    @ApiModelProperty("Sftp端口")
    private String sftpPort;

    @ApiModelProperty("Sftp路径")
    private String sftpPath;

    @ApiModelProperty("Sftp账号")
    private String sftpAccount;

    @ApiModelProperty("Sftp密码")
    private String sftpPassword;

    @ApiModelProperty("日更开关")
    private CommonState dailySwitch;

    @ApiModelProperty("案件信息")
    @NotNull(message = "请选择")
    private String caseFile;

    @ApiModelProperty("订单信息")
    private String orderFile;

    private Integer archive;

    private String codes;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("创建人ID")
    private Long createdId;

    @ApiModelProperty("创建人姓名")
    private String createdRealName;

    @ApiModelProperty("催记回传")
    @NotBlank(message = "催记回传不能为空")
    private String followupFlag;


    public BooleanBuilder generateQueryBuilder(){
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QOutSourceCompany sourceCompany = QOutSourceCompany.outSourceCompany;
        booleanBuilder.and(sourceCompany.archive.eq(0));
        if (StringUtils.isNotBlank(codes)){
            booleanBuilder.and(sourceCompany.companyCode.notIn(this.codes.split(",")));
        }
        if (StringUtils.isNotBlank(companyName)) {
            booleanBuilder.and(sourceCompany.companyName.like(companyName.concat("%")));
        }
        if (StringUtils.isNotBlank(companyCode)) {
            booleanBuilder.and(sourceCompany.companyCode.like(companyCode.concat("%")));
        }
        if (companyStatus!=null) {
            booleanBuilder.and(sourceCompany.companyStatus.eq(companyStatus));
        }
        if (Objects.nonNull(startWork)) {
            String queryDate  = DateUtil.format(startWork, "yyyy-MM-dd");
            StringTemplate dateExpr = Expressions.
                    stringTemplate("DATE_FORMAT({0},'%Y-%m-%d')",sourceCompany.startWork);
            booleanBuilder.and(dateExpr.eq(queryDate));
        }
        if (StringUtils.isNotBlank(handLevel)) {
            String[] split = handLevel.split(",");
            booleanBuilder.and(sourceCompany.handLevel.contains(split[0]));
            if (split.length > 1) {
                for (int i = 1; i < split.length; i++) {
                    booleanBuilder.or(sourceCompany.handLevel.contains(split[i])).and(sourceCompany.archive.eq(0));
                }
            }

        }
        return booleanBuilder;
    }


}
