package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.OutCustomerStatus;
import cn.fintecher.fplms.entity.domain.QOutSourceAllCasePool;
import cn.hutool.core.util.ObjectUtil;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;


@Data
public class OutSourceAllCasePoolRequest {
    private final Logger logger = LoggerFactory.getLogger(OutSourceAllCasePoolRequest.class);

    @ApiModelProperty("批次手别")
    private String handLevel;

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("客户号集合")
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

    @ApiModelProperty("客户标签")
    private String custTag;

    @ApiModelProperty("案件状态")
    private String collectionStatus;

    @ApiModelProperty("停催状态")
    private String stopCollectionStatus;

    @ApiModelProperty("委外状态")
    private OutCustomerStatus customerStatus;//OutCustomerStatus

    @ApiModelProperty("机构渠道")
    private String tenantCode;

    public BooleanBuilder generateQueryBuilder(){

        BooleanBuilder queryBuilder = new BooleanBuilder();
        QOutSourceAllCasePool sourceCustomer = QOutSourceAllCasePool.outSourceAllCasePool;
//        QOutSourceCustomer sourceCustomer = QOutSourceCustomer.outSourceCustomer;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date entrustEndDate = sdf.parse(sdf.format(new Date()));
            queryBuilder.and(sourceCustomer.entrustEndDate.goe(entrustEndDate));
        }catch (Exception e){
            logger.info("日期转换异常"+e);
        }
        if (CollectionUtils.isNotEmpty(caseNumberList)) {
            queryBuilder.and(sourceCustomer.caseInfo.caseNumber.in(this.caseNumberList));
        }
        if (CollectionUtils.isNotEmpty(uidList)) {
            queryBuilder.and(sourceCustomer.uid.in(this.uidList));
        }
        if (StringUtils.isNotBlank(customerName)) {
            queryBuilder.and(sourceCustomer.customerName.like("%"+customerName + "%"));
        }
        if (Objects.nonNull(this.overdueDaysMin)) {
            queryBuilder.and(sourceCustomer.overdueDays.goe(this.overdueDaysMin));
            queryBuilder.and(sourceCustomer.overdueDays.loe(this.overdueDaysMax));
        }
        if (entrustStartDateMin!=null){
            queryBuilder.and(sourceCustomer.entrustStartDate.goe(entrustStartDateMin));
            queryBuilder.and(sourceCustomer.entrustStartDate.loe(entrustStartDateMax));
        }
        if (entrustEndDateMin!=null){
            queryBuilder.and( sourceCustomer.entrustEndDate.goe(entrustEndDateMin));
            queryBuilder.and( sourceCustomer.entrustEndDate.loe(entrustEndDateMax));
        }
        if (StringUtils.isNotBlank(this.handLevel)) {
            queryBuilder.and(sourceCustomer.handLevel.in(this.handLevel.split(",")));
        }
        if (Objects.nonNull(this.collectionStatus)){
            queryBuilder.and(sourceCustomer.caseInfo.collectionStatus.eq(this.collectionStatus));
        }
        if (Objects.nonNull(this.stopCollectionStatus)){
            queryBuilder.and(sourceCustomer.caseInfo.stopCollectionStatus.eq(this.stopCollectionStatus));
        }
        if (Objects.nonNull(custTag)){
            queryBuilder.and(sourceCustomer.caseInfo.userTags.any().description.contains(this.custTag));
        }
        if(ObjectUtil.isNotEmpty(customerStatus)){
            queryBuilder.and(sourceCustomer.customerStatus.eq(this.customerStatus));
        }
        if (StringUtils.isNotBlank(tenantCode)){
            queryBuilder.and(sourceCustomer.tenantCode.eq(tenantCode));
        }
        return queryBuilder;
    }
}
