package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QNameListEliminateStrategy;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Objects;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/18 9:58
 */
@Data
public class NameListEliminateStrategySearchRequest extends BaseCommonSearchRequest {

    @ApiModelProperty("修改人姓名")
    private String operatorRealName;

    @ApiModelProperty("复核人姓名")
    private String approvalRealName;

    @ApiModelProperty("策略状态")
    private CommonState strategyState;

    @ApiModelProperty("剔除渠道")
    private List<String> channelTypeList;

    @ApiModelProperty("账户号")
    private String caseNumber;

    @ApiModelProperty("客户号")
    private String customerNo;


    @Override
    public BooleanBuilder generateQueryBuilder() {

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QNameListEliminateStrategy qNameListEliminateStrategy = QNameListEliminateStrategy.nameListEliminateStrategy;
        if (Objects.nonNull(operatorRealName)) {
            booleanBuilder.and(qNameListEliminateStrategy.operatorRealName.contains(operatorRealName));
        }
        if (Objects.nonNull(approvalRealName)) {
            booleanBuilder.and(qNameListEliminateStrategy.approvalRealName.contains(approvalRealName));
        }
        if (Objects.nonNull(strategyState)) {
            booleanBuilder.and(qNameListEliminateStrategy.strategyState.eq(strategyState));
        }
        if (Objects.nonNull(customerNo)) {
            booleanBuilder.and(qNameListEliminateStrategy.customerNo.eq(customerNo));
        }
        if (Objects.nonNull(caseNumber)) {
            if(caseNumber.trim().contains(",") && !caseNumber.trim().startsWith(",")){
                String[] split = caseNumber.split(",");
                booleanBuilder.and(qNameListEliminateStrategy.caseNumber.in(split));
                for (String str : split){
                    booleanBuilder.or(qNameListEliminateStrategy.caseNumber.contains(str));
                }
            }else{
                booleanBuilder.and(qNameListEliminateStrategy.caseNumber.eq(caseNumber).or(qNameListEliminateStrategy.channelJson.contains(caseNumber)));
            }
        }
        if (Objects.nonNull(channelTypeList) && !channelTypeList.isEmpty()) {
            BooleanBuilder channelBooleanBuilder = new BooleanBuilder();
            channelTypeList.forEach(e -> {
                channelBooleanBuilder.or(qNameListEliminateStrategy.channelJson.contains(e));
            });
            booleanBuilder.and(channelBooleanBuilder);
        }
        return booleanBuilder;

    }
}
