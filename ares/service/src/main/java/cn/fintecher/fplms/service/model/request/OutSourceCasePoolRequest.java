package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/16 14:01
 * @Description:
 */
@Data
public class OutSourceCasePoolRequest {

    @ApiModelProperty(value = "账户号")
    private String uid;

    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(notes = "分配状态")
    private AllocatedStatus allocatedStatus;

    @ApiModelProperty("委外批次号")
    private String batchNo;

    @ApiModelProperty("批次手别")
    private String handLevel;

    @ApiModelProperty("人工标识")
    private String manualFlag;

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

    @ApiModelProperty(value = "欠款总本金Min")
    private BigDecimal casePrincipalMin;

    @ApiModelProperty(value = "欠款总本金Max")
    private BigDecimal casePrincipalMax;

    @ApiModelProperty(value = "客户逾期总金额Min")
    private BigDecimal totalOverdueAmountMin;

    @ApiModelProperty(value = "客户逾期总金额Max")
    private BigDecimal totalOverdueAmountMax;

    @ApiModelProperty(value = "当天还款金额Min")
    private BigDecimal todayMoneyMin;

    @ApiModelProperty(value = "当天还款金额Max")
    private BigDecimal todayMoneyMax;

    @ApiModelProperty(value = "电话码")
    private String phoneCode;

    @ApiModelProperty(value = "电话码时间Max")
    private Date latelyFollowupTimeMax;

    @ApiModelProperty(value = "电话码时间Min")
    private Date latelyFollowupTimeMin;

    @ApiModelProperty(value = "经办")
    private String currentCollectorRealName;


    @ApiModelProperty(value = "逾期阶段")
    private String overdueStatus;

    @ApiModelProperty(value = "规则码")
    private String ruleName;

    @ApiModelProperty(value = "分案时间Min")
    private Date distributeTimeStart;

    @ApiModelProperty(value = "分案时间Max")
    private Date distributeTimeEnd;

    @ApiModelProperty("个人案件池选择的第几条")
    private int page;
    @ApiModelProperty("当前页")
    private int index;
    @ApiModelProperty("一页显示几条")
    private int size;
    @ApiModelProperty("案件池：1个人 2团队")
    private int type;
    @ApiModelProperty("当前客户号")
    private String currentCaseNumber;

    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCus;

    @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
    private String apiCnlLst;

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("客户标签 包含")
    private String custTagInduce;

    @ApiModelProperty("客户标签 不包含")
    private String custTagNotInduce;

    @ApiModelProperty("客户标签")
    private String custTag;

    @ApiModelProperty(value = "手工标识")
    private String handworkCode;

    @ApiModelProperty(value = "客户号数组")
    private List<String> caseNumberList;

    @ApiModelProperty(value = "uid数组")
    private List<String> uidList;

    @ApiModelProperty("进线标志")
    private Byte inboundTag;

    @ApiModelProperty("查询方式：0当天 1非当天")
    private String searchType;

    @ApiModelProperty("ptp电话码")
    private String ptpCode;

    @ApiModelProperty("属性：NORMAL-普通 HELP-协催")
    private String attribute;

    @ApiModelProperty(value = "协催")
    private String assistCollectorRealName;

    @ApiModelProperty(value = "催收达成 N-未完成 Y-已完成")
    private String collectionAchieve;

    @ApiModelProperty(value = "有无协催:YES-有,NO-无")
    private String assistCollectorFlag;

    @ApiModelProperty(value = "停催状态，YES-停催 NO-正常")
    private String stopCollectionStatus;

    public int getPageNumber(){
        return this.page*this.size+index;
    }

    public BooleanBuilder generateQueryBuilder(){
        BooleanBuilder queryBuilder = new BooleanBuilder();
        QCaseInfoRecord caseInfoRecord = QCaseInfoRecord.caseInfoRecord;
        queryBuilder.and(caseInfoRecord.ruleCategory.eq(RuleCategory.OUTER));
        //停催状为NO
        queryBuilder.and(caseInfoRecord.caseInfo.stopCollectionStatus.eq("NO").or(caseInfoRecord.caseInfo.stopCollectionStatus.isNull()));

        if (CollectionUtils.isNotEmpty(this.uidList)) {
            queryBuilder.and(caseInfoRecord.caseInfo.uid.in(this.uidList));
        }
        if (CollectionUtils.isNotEmpty(this.caseNumberList)) {
            queryBuilder.and(caseInfoRecord.caseInfo.caseNumber.in(this.caseNumberList));
        }

        if (StringUtils.isNotBlank(this.caseNumber)) {
            queryBuilder.and(caseInfoRecord.caseInfo.caseNumber.in(this.caseNumber.split(",")));
        }
        if (Objects.nonNull(this.allocatedStatus)) {
            queryBuilder.and(caseInfoRecord.caseInfo.allocatedStatus.eq(this.allocatedStatus));
        }
        if (StringUtils.isNotBlank(this.uid)) {
            queryBuilder.and(caseInfoRecord.caseInfo.uid.in(this.uid.split(",")));
        }
        if (Objects.nonNull(this.overdueDaysMin)) {
            queryBuilder.and(caseInfoRecord.caseInfo.overdueDays.goe(this.overdueDaysMin));
        }
        if (Objects.nonNull(this.overdueDaysMax)) {
            queryBuilder.and(caseInfoRecord.caseInfo.overdueDays.loe(this.overdueDaysMax));
        }
        if (Objects.nonNull(this.overdueStatus)) {
            queryBuilder.and(caseInfoRecord.caseInfo.overdueStatus.in(this.overdueStatus.split(",")));
        }
        if (Objects.nonNull(this.ruleName)) {
            queryBuilder.and(caseInfoRecord.caseInfo.ruleName.eq(this.ruleName));
        }
        if (Objects.nonNull(this.overdueDaysMin)) {
            queryBuilder.and(caseInfoRecord.caseInfo.overdueDays.goe(this.overdueDaysMin));
        }
        if (Objects.nonNull(this.overdueDaysMax)) {
            queryBuilder.and(caseInfoRecord.caseInfo.overdueDays.loe(this.overdueDaysMax));
        }
        if(Objects.nonNull(this.casePrincipalMax)){
            queryBuilder.and(caseInfoRecord.caseInfo.totalUnpaidPrincipal.loe(this.casePrincipalMax));
        }
        if(Objects.nonNull(this.casePrincipalMin)){
            queryBuilder.and(caseInfoRecord.caseInfo.totalUnpaidPrincipal.goe(this.casePrincipalMin));
        }
        if(Objects.nonNull(this.totalOverdueAmountMax)){
            queryBuilder.and(caseInfoRecord.caseInfo.totalOverdueAmount.loe(this.totalOverdueAmountMax));
        }
        if(Objects.nonNull(this.totalOverdueAmountMin)){
            queryBuilder.and(caseInfoRecord.caseInfo.totalOverdueAmount.goe(this.totalOverdueAmountMin));
        }

        if(Objects.nonNull(this.todayMoneyMax)){
            queryBuilder.and(caseInfoRecord.caseInfo.todayMoney.loe(this.todayMoneyMax));
        }
        if(Objects.nonNull(this.todayMoneyMin)){
            queryBuilder.and(caseInfoRecord.caseInfo.todayMoney.goe(this.todayMoneyMin));
        }

        if (Objects.nonNull(this.latelyFollowupTimeMin)){
            queryBuilder.and( caseInfoRecord.caseInfo.latelyFollowupTime.goe(latelyFollowupTimeMin));
        }
        if (Objects.nonNull(this.latelyFollowupTimeMax)){
            queryBuilder.and(caseInfoRecord.caseInfo.latelyFollowupTime.loe(latelyFollowupTimeMax));
        }
        if (StringUtils.isNotBlank(this.phoneCode)){
            queryBuilder.and(caseInfoRecord.caseInfo.phoneCode.eq(phoneCode));
        }
        if (Objects.nonNull(this.currentCollectorRealName)) {
            queryBuilder.and(caseInfoRecord.currentCollectorRealName.like(StringUtils.trim(this.currentCollectorRealName).concat("%")));
        }

        if (Objects.nonNull(this.assistCollectorRealName)) {
            queryBuilder.and(caseInfoRecord.assistCollectorRealName.like(StringUtils.trim(this.assistCollectorRealName).concat("%")));
        }

        if (entrustStartDateMin!=null){
            queryBuilder.and( caseInfoRecord.caseInfo.entrustDate.goe(entrustStartDateMin));
            queryBuilder.and( caseInfoRecord.caseInfo.entrustDate.loe(entrustStartDateMax));
        }
        if (entrustEndDateMin!=null){
            queryBuilder.and(caseInfoRecord.caseInfo.entrustEndDate.goe(entrustEndDateMin));
            queryBuilder.and(caseInfoRecord.caseInfo.entrustEndDate.loe(entrustEndDateMax));
        }
        if (Objects.nonNull(this.batchNo)) {
            queryBuilder.and(caseInfoRecord.batchNo.in(this.batchNo.split(",")));
        }
        if (StringUtils.isNotBlank(this.handLevel)){
            queryBuilder.and(caseInfoRecord.handLevel.eq(handLevel));
        }
        if (distributeTimeStart!=null){
            queryBuilder.and(caseInfoRecord.caseInfo.entrustEndDate.goe(distributeTimeStart));
            queryBuilder.and(caseInfoRecord.caseInfo.entrustEndDate.loe(distributeTimeEnd));
        }
        if (StringUtils.isNotBlank(manualFlag)){
            queryBuilder.and(caseInfoRecord.handworkCode.like(manualFlag.concat("%")));
        }
        if(Objects.nonNull(this.apiCus)){
            queryBuilder.and(caseInfoRecord.caseInfo.apiCustomer.contains(this.apiCus));
        }
        if(Objects.nonNull(this.apiCnlLst)){
            queryBuilder.and(caseInfoRecord.caseInfo.apiChannelList.contains(this.apiCnlLst));
        }
        if (StringUtils.isNotBlank(customerName)) {
            queryBuilder.and(caseInfoRecord.caseInfo.customerName.like("%"+customerName + "%"));
        }
        if (StringUtils.isNotBlank(handworkCode)){
            queryBuilder.and(caseInfoRecord.handworkCode.contains(this.handworkCode));
        }
        if (Objects.nonNull(custTag)){
            queryBuilder.and(caseInfoRecord.caseInfo.userTags.any().description.contains(this.custTag));
        }


        if(Objects.nonNull(this.searchType)&&"0".equals(this.searchType)){
            queryBuilder.and(caseInfoRecord.distributeTime.goe(DateUtils.getTimeAtStartOfDay(new Date())));
        }
        if (Objects.nonNull(this.ptpCode)) {
            queryBuilder.and(caseInfoRecord.ptpCode.eq(this.ptpCode));
            queryBuilder.and(caseInfoRecord.ptpUpdatedAt.goe(ZwDateUtil.getNowDate()));
        }
        if(Objects.nonNull(this.searchType)&&"1".equals(this.searchType)){
            queryBuilder.and(caseInfoRecord.distributeTime.lt(DateUtils.getTimeAtStartOfDay(new Date())));
        }

        return queryBuilder;
    }

}
