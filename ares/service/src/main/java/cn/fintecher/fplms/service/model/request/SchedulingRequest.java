package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.managentment.QUser;
import cn.fintecher.fplms.entity.managentment.UserScheduling;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Set;

/**
 * @Author hankins
 * @Date 2021/6/16 14:22
 * @Desc
 */
@Data
public class SchedulingRequest  extends BaseCommonSearchRequest {

    @ApiModelProperty("用户id")
    private List<Long> userIds;

    @ApiModelProperty("姓名")
    private String realName;

    @ApiModelProperty("姓名list")
    private List<String> realNameList;

    @ApiModelProperty("用户名")
    private String userName;

    @ApiModelProperty("用户名list")
    private List<String> userNameList;

    @ApiModelProperty("机构Id")
    private List<Long> deptId;

    @ApiModelProperty(value = "当前月份")
    private String currentMonth;

    @ApiModelProperty("分案开关")
    private String caseSwitch;

    @ApiModelProperty("排班")
    private Set<UserScheduling> userSchedulingSet;

    @ApiModelProperty("当前页")
    private Integer page;

    @ApiModelProperty("页大小")
    private Integer size;
    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QUser qUser = QUser.user;
        if (StringUtils.isNotEmpty(userName)) {
            booleanBuilder.and(qUser.userName.like(this.userName));
        }
        if (!CollectionUtils.isEmpty(userNameList)) {
            booleanBuilder.and(qUser.userName.in(this.userNameList));
        }
        if (StringUtils.isNotEmpty(realName)) {
            booleanBuilder.and(qUser.realName.like(this.realName));
        }
        if (!CollectionUtils.isEmpty(realNameList)) {
            booleanBuilder.and(qUser.realName.in(this.realNameList));
        }
        if (!CollectionUtils.isEmpty(deptId)) {
            booleanBuilder.and(qUser.department.id.in(deptId));
        }
        if (StringUtils.isNotEmpty(caseSwitch)) {
            SwitchState enumFromString = getEnumFromString(SwitchState.class, caseSwitch);
            booleanBuilder.and(qUser.caseSwitch.eq(enumFromString));
        }
        booleanBuilder.and(qUser.userStatus.eq(ProfessionalStatus.ONTHEJOB));
        return booleanBuilder;
    }
    /**
     * A common method for all enums since they can't have another base class
     * @param <T> Enum type
     * @param c enum type. All enums must be all caps.
     * @param string case insensitive
     * @return corresponding enum, or null
     */
    public  <T extends Enum<T>> T getEnumFromString(Class<T> c, String string) {
        if( c != null && string != null ) {
            try {
                return Enum.valueOf(c, string.trim().toUpperCase());
            } catch(IllegalArgumentException ex) {
            }
        }
        return null;
    }
}
