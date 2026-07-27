package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.managentment.QMobileAccount;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * @author ydeng
 * @version 1.0
 * @date 2021/9/18 17:16
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryMobileAccountRequest {
    @ApiModelProperty("员工用户名（单个查询）")
    private String staffUserName;

    @ApiModelProperty("员工用户名（批量查询）")
    private List<String> staffUserNames;

    @ApiModelProperty("员工姓名")
    private String staffRealName;

    @ApiModelProperty("员工工号")
    private String staffNumber;

    @ApiModelProperty("手机供应商")
    private String mobileSupplier;

    @ApiModelProperty("手机账号（单个查询）")
    private String mobileAccount;

    @ApiModelProperty("手机账号（批量查询）")
    private List<String> mobileAccounts;

    @ApiModelProperty("手机号码（单个查询）")
    private String mobileNumber;

    @ApiModelProperty("手机号码（批量查询，包含卡槽1、卡槽2）")
    private List<String> mobileNumbers;

    @ApiModelProperty("设备号（单个查询）")
    private String deviceId;

    @ApiModelProperty("设备号（批量查询）")
    private List<String> deviceIds;

    public BooleanBuilder generateQueryBuilder(List<String> userNames) {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QMobileAccount qMobileAccount = QMobileAccount.mobileAccount1;

        // 员工用户名：单个查询优先，否则使用批量查询
        if (StringUtils.isNotBlank(staffUserName)) {
            booleanBuilder.and(qMobileAccount.staffUserName.like("%" + staffUserName + "%"));
        } else if (CollectionUtils.isNotEmpty(staffUserNames)) {
            booleanBuilder.and(qMobileAccount.staffUserName.in(staffUserNames));
        } else if (CollectionUtils.isNotEmpty(userNames)) {
            booleanBuilder.and(qMobileAccount.staffUserName.in(userNames));
        }

        if (StringUtils.isNotBlank(mobileSupplier)) {
            booleanBuilder.and(qMobileAccount.mobileSupplier.eq(mobileSupplier));
        }

        // 手机账号：单个查询优先，否则使用批量查询
        if (StringUtils.isNotBlank(mobileAccount)) {
            String escapedAccount = StringUtils.replaceAll(mobileAccount, "%", "\\\\%");
            booleanBuilder.and(qMobileAccount.mobileAccount.like("%" + escapedAccount + "%"));
        } else if (CollectionUtils.isNotEmpty(mobileAccounts)) {
            booleanBuilder.and(qMobileAccount.mobileAccount.in(mobileAccounts));
        }

        // 手机号码：单个查询优先，否则使用批量查询
        if (StringUtils.isNotBlank(mobileNumber)) {
            BooleanBuilder phoneBuilder = new BooleanBuilder();
            phoneBuilder.or(qMobileAccount.mobileNumber.like("%" + mobileNumber + "%"));
            phoneBuilder.or(qMobileAccount.mobileNumber2.like("%" + mobileNumber + "%"));
            booleanBuilder.and(phoneBuilder);
        } else if (CollectionUtils.isNotEmpty(mobileNumbers)) {
            BooleanBuilder phoneBuilder = new BooleanBuilder();
            phoneBuilder.or(qMobileAccount.mobileNumber.in(mobileNumbers));
            phoneBuilder.or(qMobileAccount.mobileNumber2.in(mobileNumbers));
            booleanBuilder.and(phoneBuilder);
        }

        // 设备号：单个查询优先，否则使用批量查询
        if (StringUtils.isNotBlank(deviceId)) {
            String escapedDeviceId = StringUtils.replaceAll(deviceId, "%", "\\\\%");
            booleanBuilder.and(qMobileAccount.deviceId.like("%" + escapedDeviceId + "%"));
        } else if (CollectionUtils.isNotEmpty(deviceIds)) {
            booleanBuilder.and(qMobileAccount.deviceId.in(deviceIds));
        }

        booleanBuilder.and(qMobileAccount.isDeleted.isFalse());
        return booleanBuilder;
    }
}
