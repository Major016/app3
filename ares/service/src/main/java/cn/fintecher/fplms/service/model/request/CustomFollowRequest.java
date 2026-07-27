package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CaseType;
import cn.fintecher.fplms.common.enums.CustomFollowMode;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import cn.fintecher.fplms.entity.domain.QPersonalTagAdjustApply;
import cn.fintecher.fplms.entity.domain.QPlcCollectionAccount;
import cn.fintecher.fplms.service.model.CustomFollowDetail;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.Column;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author: chenxiang.xuan
 * @Date: 2021/3/19
 * @Version: 1.0
 * @Description:
 */
@Data
public class CustomFollowRequest extends BaseCommonCaseBaseSearchRequest{

    @ApiModelProperty("导入时间")
    private Date createdTime;

    @ApiModelProperty("最大导入时间")
    private Date createdTimeDateMax;

    @ApiModelProperty("最小导入时间")
    private Date createdTimeDateMin;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("请求类型")
    private String caseType;

    @ApiModelProperty("请求方式")
    private String caseMode;

    @ApiModelProperty("请求状态")
    private String caseState;

    @ApiModelProperty(value = "账户号/客户号")
    private String caseNumber;

    @ApiModelProperty("操作人姓名")
    private String operatorRealName;

    @ApiModelProperty(value = "删除标识，字段值为”Y“或”N“")
    private String isDelete;

    @ApiModelProperty(value = "导入excel数据客户姓名集合")
    private String personalNameKey;

    @ApiModelProperty(value = "导入excel数据客户号集合")
    private String personalNoKey;

    @ApiModelProperty(value = "客户号")
    private String personalNo;

    @ApiModelProperty(value = "更新时间")
    private Date modifiedTime;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "账户号")
    private String accountNumber;

    @ApiModelProperty(value = "自定义催收集合")
    List<CustomFollowDetail> customFollowDetailList;

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {
        QPlcCollectionAccount collectionAccount = QPlcCollectionAccount.plcCollectionAccount;
        BooleanBuilder builder = new BooleanBuilder();

        if (Objects.nonNull(this.createdTime)) {
            builder.and(collectionAccount.createdTime.eq(this.createdTime));
        }

        if (Objects.nonNull(this.createdTimeDateMin)) {
            builder.and(collectionAccount.createdTime.goe(this.createdTimeDateMin));
        }

        if (Objects.nonNull(this.createdTimeDateMax)) {
            builder.and(collectionAccount.createdTime.loe(this.createdTimeDateMax));
        }

        if (Objects.nonNull(this.caseState)) {
            builder.and(collectionAccount.caseState.eq(this.caseState));
        }
        if (Objects.nonNull(this.caseType)) {
            builder.and(collectionAccount.caseType.eq(this.caseType));
        }
        if (Objects.nonNull(this.caseMode)) {
            builder.and(collectionAccount.caseMode.eq(this.caseMode));
            if (CustomFollowMode.ACCOUNT_NUMBER.name().equals(this.caseMode)){
                builder.and(collectionAccount.accountNumber.eq(this.caseNumber));
            }else if (CustomFollowMode.PERSONAL_NUMBER.name().equals(this.caseMode)){
                builder.and(collectionAccount.personalNo.eq(this.caseNumber));
            }
        }

        return builder;
    }
}
