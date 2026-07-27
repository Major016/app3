package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.OutCustomerStatus;
import cn.fintecher.fplms.entity.domain.QOutSourceCustomer;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/16 11:59
 * @Description:
 */
@Data
public class OutSourceCustomerRequest {

    @ApiModelProperty(value = "账户号")
    private String caseNumbers;

    @ApiModelProperty(value = "账户号")
    private String uid;

    @ApiModelProperty("委外批次号")
    private String batchNo;

    @ApiModelProperty("公司code")
    private String companyCode;

    @ApiModelProperty("批次号集合")
    private List<String> batchNoList;

    @ApiModelProperty("公司code集合")
    private List<String> companyCodeList;

    @ApiModelProperty("caseNumber集合")
    private List<String> caseNumberList;

    @ApiModelProperty("uid集合")
    private List<String> uidList;

    @ApiModelProperty("委外开始日期Min")
    private Date entrustStartDateMin;

    @ApiModelProperty("委外开始日期Max")
    private Date entrustStartDateMax;

    @ApiModelProperty("委外到期日期Min")
    private Date entrustEndDateMin;

    @ApiModelProperty("委外到期日期Max")
    private Date entrustEndDateMax;

    @ApiModelProperty(value = "逾期天数Max")
    private Integer overdueDaysMax;

    @ApiModelProperty(value = "逾期天数Min")
    private Integer overdueDaysMin;

    @ApiModelProperty(value = "逾期阶段")
    private String overdueStatus;

    @ApiModelProperty(value = "规则码")
    private String ruleName;

    @ApiModelProperty("客户状态")
    private OutCustomerStatus customerStatus;

    @ApiModelProperty("委外到期日期")
    private Date leaveDueDate;

    @ApiModelProperty("批次手别")
    private String handLevel;

    @ApiModelProperty("人工标识")
    private String manualFlag;

    @ApiModelProperty("收回/留案")
    private List<CustomerOptRequest> customerOptRequests;

    @ApiModelProperty("全量操作类型，全量留案：totalKeep;全量回收：totalRecovery")
    private String batchType;

    @ApiModelProperty("实际回收时间Min")
    private Date realityRecycleDateMin;

    @ApiModelProperty("实际回收时间Max")
    private Date realityRecycleDateMax;

    @ApiModelProperty("机构渠道")
    private String tenantCode;

    public BooleanBuilder generateQueryBuilder(){
        BooleanBuilder queryBuilder = new BooleanBuilder();
        QOutSourceCustomer sourceCustomer = QOutSourceCustomer.outSourceCustomer;

        if (CollectionUtils.isNotEmpty(companyCodeList)) {
            queryBuilder.and(sourceCustomer.companyName.in(this.companyCodeList));
        }

        if (CollectionUtils.isNotEmpty(batchNoList)) {
            queryBuilder.and(sourceCustomer.batchNo.in(this.batchNoList));
        }
        if (CollectionUtils.isNotEmpty(caseNumberList)) {
            queryBuilder.and(sourceCustomer.caseNumber.in(this.caseNumberList));
        }
        if (CollectionUtils.isNotEmpty(uidList)) {
            queryBuilder.and(sourceCustomer.uid.in(this.uidList));
        }

        if (StringUtils.isNotBlank(this.caseNumbers)) {
            queryBuilder.and(sourceCustomer.caseNumber.in(this.caseNumbers.split(",")));
        }
        if (StringUtils.isNotBlank(this.uid)) {
            queryBuilder.and(sourceCustomer.uid.in(this.uid.split(",")));
        }
        if (StringUtils.isNotBlank(this.batchNo)) {
            queryBuilder.and(sourceCustomer.batchNo.in(this.batchNo.split(",")));
        }
        if (StringUtils.isNotBlank(this.handLevel)) {
            queryBuilder.and(sourceCustomer.handLevel.in(this.handLevel.split(",")));
        }
        if (Objects.nonNull(this.customerStatus)){
            queryBuilder.and(sourceCustomer.customerStatus.eq(this.customerStatus));
        }

        if (StringUtils.isNotBlank(this.overdueStatus)) {
            queryBuilder.and(sourceCustomer.overdueStatus.in(this.overdueStatus.split(",")));
        }
        if (StringUtils.isNotBlank(this.ruleName)) {
            queryBuilder.and(sourceCustomer.ruleName.contains(this.ruleName));
        }
        if (Objects.nonNull(this.overdueDaysMin)) {
            queryBuilder.and(sourceCustomer.overdueDays.goe(this.overdueDaysMin));
        }
        if (Objects.nonNull(this.overdueDaysMax)) {
            queryBuilder.and(sourceCustomer.overdueDays.loe(this.overdueDaysMax));
        }
        if (Objects.nonNull(this.realityRecycleDateMin)) {
            queryBuilder.and(sourceCustomer.realityRecycleDate.goe(this.realityRecycleDateMin));
            queryBuilder.and(sourceCustomer.realityRecycleDate.loe(this.realityRecycleDateMax));
        }
        if (entrustStartDateMin!=null){
            queryBuilder.and(sourceCustomer.entrustStartDate.goe(entrustStartDateMin));
            queryBuilder.and(sourceCustomer.entrustStartDate.loe(entrustStartDateMax));
        }
        if (entrustEndDateMin!=null){
            queryBuilder.and( sourceCustomer.entrustEndDate.goe(entrustEndDateMin));
            queryBuilder.and( sourceCustomer.entrustEndDate.loe(entrustEndDateMax));
        }
        if (StringUtils.isNotBlank(companyCode)){
            // queryBuilder.and(sourceCustomer.companyCode.in(this.companyCode.split(",")));
            String[] split = companyCode.split(",");
            queryBuilder.and(sourceCustomer.companyName.contains(split[0]));
            if (split.length > 1) {
                for (int i = 1; i < split.length; i++) {
                    queryBuilder.or(sourceCustomer.companyName.contains(split[i]));
                }
            }
        }
        if (StringUtils.isNotBlank(manualFlag)){
            queryBuilder.and(sourceCustomer.manualFlag.like(manualFlag+"%"));
        }
        if (StringUtils.isNotBlank(tenantCode)){
            queryBuilder.and(sourceCustomer.tenantCode.eq(tenantCode));
        }
        return queryBuilder;
    }
}
