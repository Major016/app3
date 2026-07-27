package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.EntityType;
import cn.fintecher.fplms.common.model.BaseEntity;
import cn.fintecher.fplms.common.model.strategy.StrategyDataKey;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

/**
 * @author 实体ID策略配置
 * Created by chengyuanbo on 2020/11/17
 */
@Data
@Entity
@Table(name = "plc_entity_id_strategy_config")
@org.hibernate.annotations.Table(appliesTo = "plc_entity_id_strategy_config", comment = "实体ID策略表")
public class EntityIdStrategyConfig extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("策略名称")
    @Column(columnDefinition = "varchar(50) comment '策略名称'")
    private String strategyName;

    @ApiModelProperty("优先级")
    @Column(columnDefinition = "varchar(20) comment '优先级'")
    private String priorityNo;

    @ApiModelProperty("实体类型：A,表示A；C,表示C,X,表示X")
    @Column(columnDefinition = "varchar(50) comment '实体类型：A,表示A；C,表示C,X,表示X'")
    @Enumerated(EnumType.STRING)
    private EntityType entityType;

    @ApiModelProperty("实体编码")
    @Column(columnDefinition = "varchar(20) comment '实体编码'")
    private String entityCode;

    @ApiModelProperty("实体编码含义")
    @Column(columnDefinition = "varchar(1000) comment '实体编码含义'")
    private String entityCodeMeaning;

    @ApiModelProperty("审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝")
    @Column(columnDefinition = "varchar(50) comment '审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝'")
    @Enumerated(EnumType.STRING)
    private ApplyStatus applyStatus;

    @ApiModelProperty("策略状态：ENABLED,表示启用；DISABLED,表示停用;")
    @Column(columnDefinition = "varchar(20) comment '策略状态：ENABLED,表示启用；DISABLED,表示停用;'")
    @Enumerated(EnumType.STRING)
    private CommonState commonState;

    @ApiModelProperty("策略注记")
    @Column(columnDefinition = "varchar(2000) comment '策略注记'")
    private String strategyNotes;

    @ApiModelProperty("公式JSON")
    @Column(columnDefinition = "varchar(1000) comment '策略公式JSON'")
    private String formulaJson;

    @ApiModelProperty(value = "公式sql(数据库使用)")
    @Column(columnDefinition = "varchar(500) comment '策略公式sql'")
    private String formulaSql;

    @ApiModelProperty("编辑人id")
    @Column(columnDefinition = "bigint(20) comment '编辑人id'")
    private Long modifyOperatorId;

    @ApiModelProperty("编辑人代号")
    @Column(columnDefinition = "varchar(50) comment '编辑人代号'")
    private String modifyOperatorCode;

    @ApiModelProperty("编辑人姓名")
    @Column(columnDefinition = "varchar(20) comment '编辑人姓名'")
    private String modifyOperatorRealName;

    @ApiModelProperty("最近一次运行时间")
    @Column(columnDefinition = "datetime comment '最近一次运行时间'")
    private Date latelyDatetime;

    @ApiModelProperty("审批人id")
    @Column(columnDefinition = "bigint(20) comment '审批人id'")
    private Long approvalId;

    @ApiModelProperty("审批人姓名")
    @Column(columnDefinition = "varchar(20) comment '审批人姓名'")
    private String approvalRealName;

    @ApiModelProperty("审批人代号")
    @Column(columnDefinition = "varchar(50) comment '审批人代号'")
    private String approvalCode;

    @ApiModelProperty("审批时间")
    @Column(columnDefinition = "datetime comment '审批时间'")
    private Date approvalTime;

    /**
     * 将条件转换为sql
     *
     * @param jsonObject
     * @param stringBuilder
     */
    public static void analysisFormulaToSql(String jsonObject, StringBuilder stringBuilder) {
        JsonArray jsonArray = new Gson().fromJson(jsonObject, JsonArray.class);
        if (Objects.nonNull(jsonArray)) {
            int iSize = jsonArray.size();
            stringBuilder.append(" select a.* from plc_case_info a where ");
            for (int i = 0; i < iSize; i++) {
                JsonObject jsonObj = jsonArray.get(i).getAsJsonObject();
                //字段如果是CT或者AT，特殊处理
                if (StrategyDataKey.CT.equals(jsonObj.get("variable").getAsString()) || StrategyDataKey.AT.equals(jsonObj.get("variable").getAsString())) {
                    if (StringUtils.isNotBlank(jsonObj.get("relation").getAsString())) {
                        if ("&&".equals(jsonObj.get("relation").getAsString())) {
                            stringBuilder.append(" and ");
                        } else if ("||".equals(jsonObj.get("relation").getAsString())) {
                            stringBuilder.append(" or ");
                        }
                    }
                    if ((StringUtils.isNotBlank(jsonObj.get("leftBracket").getAsString()))&&("((".equals(jsonObj.get("leftBracket").getAsString()))) {
                        stringBuilder.append(" ( ");
                    }
                    if (StringUtils.isNotBlank(jsonObj.get("symbol").getAsString())) {
                        stringBuilder.append("\'");
                        stringBuilder.append(jsonObj.get("value").getAsString());
                        stringBuilder.append("\'");
                        stringBuilder.append(" ").append("notin".equals(jsonObj.get("symbol").getAsString()) ? "not in" : jsonObj.get("symbol").getAsString()).append(" ");
                        if (jsonObj.get("variable").getAsString().equals(StrategyDataKey.AT)) {
                            stringBuilder.append(" (select c.code from plc_user_tag c where c.is_system='NO' and (c.expiration_date is null or c.expiration_date > NOW()) and c.id in (select b.tag_id from plc_case_tag b where b.case_id = a.id )) ");
                        } else if (jsonObj.get("variable").getAsString().equals(StrategyDataKey.CT)) {
                            stringBuilder.append(" (select c.code from plc_user_tag c where c.is_system='NO' and (c.expiration_date is null or c.expiration_date > NOW()) and c.id in (select d.tag_id from plc_personal_tag d where d.personal_id = a.personal_id)) ");
                        }
                    }
                    if ((StringUtils.isNotBlank(jsonObj.get("rightBracket").getAsString())) && ("))".equals(jsonObj.get("rightBracket").getAsString()))) {
                        stringBuilder.append(" ) ");

                    }
                } else {
                    if (StringUtils.isNotBlank(jsonObj.get("relation").getAsString())) {
                        if ("&&".equals(jsonObj.get("relation").getAsString())) {
                            stringBuilder.append(" and ");
                        } else if ("||".equals(jsonObj.get("relation").getAsString())) {
                            stringBuilder.append(" or ");
                        }
                    }
                    if ((StringUtils.isNotBlank(jsonObj.get("leftBracket").getAsString())) && ("((".equals(jsonObj.get("leftBracket").getAsString()))) {
                        stringBuilder.append(" ( ");
                    }
                    //字段小驼峰转换成下划线隔开的数据库表字段（"".replaceAll("[A-Z]", "_$0").toLowerCase()）
                    stringBuilder.append("a.").append(jsonObj.get("variable").getAsString().replaceAll("[A-Z]", "_$0").toLowerCase());
                    if (StringUtils.isNotBlank(jsonObj.get("symbol").getAsString())) {
                        if ("==".equals(jsonObj.get("symbol").getAsString())) {
                            stringBuilder.append(" = ");
                        } else {
                            if ("notin".equals(jsonObj.get("symbol").getAsString())) {
                                stringBuilder.append("not in");
                            } else {
                                stringBuilder.append(jsonObj.get("symbol").getAsString());
                            }
                        }
                    }
                    stringBuilder.append("\'");
                    stringBuilder.append(jsonObj.get("value").getAsString());
                    stringBuilder.append("\'");
                    if ((StringUtils.isNotBlank(jsonObj.get("rightBracket").getAsString())) && ("))".equals(jsonObj.get("rightBracket").getAsString()))) {
                        stringBuilder.append(" ) ");

                    }
                }
            }
        }
    }
}
