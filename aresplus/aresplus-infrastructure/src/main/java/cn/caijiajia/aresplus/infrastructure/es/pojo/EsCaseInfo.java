package cn.caijiajia.aresplus.infrastructure.es.pojo;

import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import javax.persistence.Id;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;

/**
 * EsCaseInfo
 *
 * @author shijianpeng
 */
@Data
@Document(indexName = "dsares_ares_case_info")
public class EsCaseInfo {
    @Id
    private String id;

    // plc_case_info
    /**
     * plc_case_info.id
     */
    @Field(type = FieldType.Long)
    private Long plcCaseInfoId;
    /**
     * plc_case_info.uid
     */
    @Field(type = FieldType.Keyword)
    private String uid;
    /**
     * plc_case_info.allocated_status
     */
    @Field(type = FieldType.Keyword)
    private String allocatedStatus;
    /**
     * plc_case_info.batch_number
     */
    @Field(type = FieldType.Keyword)
    private String batchNumber;
    /**
     * plc_case_info.case_number
     */
    @Field(type = FieldType.Keyword)
    private String caseNumber;
    /**
     * plc_case_info.total_limit
     */
    @Field(type = FieldType.Scaled_Float)
    private BigDecimal totalLimit;
    /**
     * plc_case_info.total_unpaid_amount
     */
    @Field(type = FieldType.Scaled_Float)
    private BigDecimal totalUnpaidAmount;
    /**
     * plc_case_info.total_overdue_amount
     */
    @Field(type = FieldType.Scaled_Float)
    private BigDecimal totalOverdueAmount;
    /**
     * plc_case_info.total_unpaid_principal
     */
    @Field(type = FieldType.Scaled_Float)
    private BigDecimal totalUnpaidPrincipal;
    /**
     * plc_case_info.total_overdue_principal
     */
    @Field(type = FieldType.Scaled_Float)
    private BigDecimal totalOverduePrincipal;
    /**
     * plc_case_info.limit_rate
     */
    @Field(type = FieldType.Scaled_Float)
    private BigDecimal limitRate;
    /**
     * plc_case_info.history_max_overdue_amount
     */
    @Field(type = FieldType.Scaled_Float)
    private BigDecimal historyMaxOverdueAmount;
    /**
     * plc_case_info.history_max_overdue_period_days
     */
    @Field(type = FieldType.Long)
    private Long historyMaxOverduePeriodDays;
    /**
     * plc_case_info.due_date
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd||epoch_millis")
    private LocalDate dueDate;
    /**
     * plc_case_info.last_repayment_time
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis")
    private Date lastRepaymentTime;
    /**
     * plc_case_info.overdue_status
     */
    @Field(type = FieldType.Keyword)
    private String overdueStatus;
    /**
     * plc_case_info.collection_all_count
     */
    @Field(type = FieldType.Long)
    private Long collectionAllCount;
    /**
     * plc_case_info.collection_m2_count
     */
    @Field(type = FieldType.Long)
    private Long collectionM2Count;
    /**
     * plc_case_info.current_schedule_total_amount
     */
    @Field(type = FieldType.Scaled_Float)
    private BigDecimal currentScheduleTotalAmount;
    /**
     * plc_case_info.overdue_days
     */
    @Field(type = FieldType.Long)
    private Long overdueDays;
    /**
     * plc_case_info.customer_name
     */
    @Field(type = FieldType.Keyword)
    private String customerName;
    /**
     * plc_case_info.customer_nation
     */
    @Field(type = FieldType.Keyword)
    private String customerNation;
    /**
     * plc_case_info.education_degree
     */
    @Field(type = FieldType.Keyword)
    private String educationDegree;
    /**
     * plc_case_info.customer_city
     */
    @Field(type = FieldType.Keyword)
    private String customerCity;
    /**
     * plc_case_info.id_card
     */
    @Field(type = FieldType.Keyword)
    private String idCard;
    /**
     * plc_case_info.outsource_id
     */
    @Field(type = FieldType.Long)
    private Long outsourceId;
    /**
     * plc_case_info.outsource_name
     */
    @Field(type = FieldType.Keyword)
    private String outsourceName;
    /**
     * plc_case_info.entrust_date
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd||epoch_millis")
    private LocalDate entrustDate;
    /**
     * plc_case_info.over_date
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd||epoch_millis")
    private LocalDate overDate;
    /**
     * plc_case_info.today_money
     */
    @Field(type = FieldType.Scaled_Float)
    private BigDecimal todayMoney;
    /**
     * plc_case_info.rule_code
     */
    @Field(type = FieldType.Keyword)
    private String ruleCode;
    /**
     * plc_case_info.rule_name
     */
    @Field(type = FieldType.Keyword)
    private String ruleName;
    /**
     * plc_case_info.rule_category
     */
    @Field(type = FieldType.Keyword)
    private String ruleCategory;
    /**
     * plc_case_info.collection_status
     */
    @Field(type = FieldType.Keyword)
    private String collectionStatus;
    /**
     * plc_case_info.stop_over_date
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd||epoch_millis")
    private LocalDate stopOverDate;
    /**
     * plc_case_info.created_at
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis")
    private Date createdAt;
    /**
     * plc_case_info.updated_at
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis")
    private Date updatedAt;
    /**
     * plc_case_info.lately_followup_time
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis")
    private Instant latelyFollowupTime;
    /**
     * plc_case_info.phone_code
     */
    @Field(type = FieldType.Keyword)
    private String phoneCode;
    /**
     * plc_case_info.followup_status
     */
    @Field(type = FieldType.Keyword)
    private String followupStatus;
    /**
     * plc_case_info.outer_sign
     */
    @Field(type = FieldType.Integer)
    private Integer outerSign;
    /**
     * plc_case_info.entrust_end_date
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd||epoch_millis")
    private LocalDate entrustEndDate;
    /**
     * plc_case_info.pre_out_source_id
     */
    @Field(type = FieldType.Long)
    private Long preOutSourceId;
    /**
     * plc_case_info.out_source_code
     */
    @Field(type = FieldType.Keyword)
    private String outSourceCode;
    /**
     * plc_case_info.stop_expiration_date
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd||epoch_millis")
    private LocalDate stopExpirationDate;
    /**
     * plc_case_info.strategy_code
     */
    @Field(type = FieldType.Keyword)
    private String strategyCode;
    /**
     * plc_case_info.stop_collection_status
     */
    @Field(type = FieldType.Keyword)
    private String stopCollectionStatus;
    /**
     * plc_case_info.stop_expire_date
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd||epoch_millis")
    private LocalDate stopExpireDate;
    /**
     * plc_case_info.pre_out_source_name
     */
    @Field(type = FieldType.Keyword)
    private String preOutSourceName;
    /**
     * plc_case_info.api_customer
     */
    @Field(type = FieldType.Keyword)
    private String apiCustomer;
    /**
     * plc_case_info.api_channel_list
     */
    @Field(type = FieldType.Keyword)
    private String apiChannelList;
    /**
     * plc_case_info.new_flag
     */
    @Field(type = FieldType.Keyword)
    private String newFlag;
    /**
     * plc_case_info.order_type
     */
    @Field(type = FieldType.Keyword)
    private String orderType;
    /**
     * plc_case_info.lately_login_time
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd||epoch_millis")
    private LocalDate latelyLoginTime;
    /**
     * plc_case_info.recommend_score
     */
    @Field(type = FieldType.Integer)
    private Integer recommendScore;
    /**
     * plc_case_info.tenant_code
     */
    @Field(type = FieldType.Keyword)
    private String tenantCode;


    // plc_case_info_record
    /**
     * plc_case_info_record.id
     */
    @Field(type = FieldType.Long)
    private Long plcCaseInfoRecordId;
//    /**
//     * plc_case_info_record.case_number
//     */
//    @Field(type = FieldType.Keyword)
//    private String caseNumber;
    /**
     * plc_case_info_record.current_collector_id
     */
    @Field(type = FieldType.Long)
    private Long currentCollectorId;
    /**
     * plc_case_info_record.current_collector_real_name
     */
    @Field(type = FieldType.Keyword)
    private String currentCollectorRealName;
    /**
     * plc_case_info_record.current_collector_code
     */
    @Field(type = FieldType.Keyword)
    private String currentCollectorCode;
    /**
     * plc_case_info_record.current_dept_id
     */
    @Field(type = FieldType.Long)
    private Long currentDeptId;
    /**
     * plc_case_info_record.dept_code
     */
    @Field(type = FieldType.Keyword)
    private String deptCode;
    /**
     * plc_case_info_record.case_expire_date
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd||epoch_millis")
    private LocalDate caseExpireDate;
    /**
     * plc_case_info_record.assist_collector_id
     */
    @Field(type = FieldType.Long)
    private Long assistCollectorId;
    /**
     * plc_case_info_record.assist_collector_real_name
     */
    @Field(type = FieldType.Keyword)
    private String assistCollectorRealName;
    /**
     * plc_case_info_record.assist_dept_id
     */
    @Field(type = FieldType.Long)
    private Long assistDeptId;
    /**
     * plc_case_info_record.assist_dept_code
     */
    @Field(type = FieldType.Keyword)
    private String assistDeptCode;
    /**
     * plc_case_info_record.assist_case_expire_date
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis")
    private Date assistCaseExpireDate;
    /**
     * plc_case_info_record.distribute_time
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis")
    private Date distributeTime;
//    /**
//     * plc_case_info_record.rule_code
//     */
//    @Field(type = FieldType.Keyword)
//    private String ruleCode;
//    /**
//     * plc_case_info_record.rule_category
//     */
//    @Field(type = FieldType.Keyword)
//    private String ruleCategory;
    /**
     * plc_case_info_record.operator_id
     */
    @Field(type = FieldType.Long)
    private Long operatorId;
    /**
     * plc_case_info_record.operator_real_name
     */
    @Field(type = FieldType.Keyword)
    private String operatorRealName;
//    /**
//     * plc_case_info_record.created_at
//     */
//    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis")
//    private Date createdAt;
//    /**
//     * plc_case_info_record.updated_at
//     */
//    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis")
//    private Date updatedAt;
    /**
     * plc_case_info_record.dept_name
     */
    @Field(type = FieldType.Keyword)
    private String deptName;
    /**
     * plc_case_info_record.assist_dept_name
     */
    @Field(type = FieldType.Keyword)
    private String assistDeptName;
    /**
     * plc_case_info_record.batch_no
     */
    @Field(type = FieldType.Keyword)
    private String batchNo;
    /**
     * plc_case_info_record.hand_level
     */
    @Field(type = FieldType.Keyword)
    private String handLevel;
    /**
     * plc_case_info_record.order_count
     */
    @Field(type = FieldType.Integer)
    private Integer orderCount;
    /**
     * plc_case_info_record.ptp_code
     */
    @Field(type = FieldType.Keyword)
    private String ptpCode;
    /**
     * plc_case_info_record.ptp_updated_at
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis")
    private Date ptpUpdatedAt;
    /**
     * plc_case_info_record.handwork_code
     */
    @Field(type = FieldType.Keyword)
    private String handworkCode;
    /**
     * plc_case_info_record.last_inbound_time
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis")
    private Date lastInboundTime;
    /**
     * plc_case_info_record.source
     */
    @Field(type = FieldType.Keyword)
    private String source;
//    /**
//     * plc_case_info_record.tenantCode
//     */
//    @Field(type = FieldType.Keyword)
//    private String tenantCode;


    // plc_case_info_ext
    /**
     * plc_case_info_ext.id
     */
    @Field(type = FieldType.Long)
    private Long plcCaseInfoExtId;
//    /**
//     * plc_case_info_ext.case_number
//     */
//    // @Field(type = FieldType.Keyword)
//    private String caseNumber;
    /**
     * plc_case_info_ext.real_time_total_overdue_amount
     */
    @Field(type = FieldType.Scaled_Float)
    private BigDecimal realTimeTotalOverdueAmount;
//    /**
//     * plc_case_info_ext.created_at
//     */
//    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis")
//    private Date createdAt;
//    /**
//     * plc_case_info_ext.updated_at
//     */
//    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis")
//    private Date updatedAt;
    /**
     * plc_case_info_ext.channel_cust_no
     */
    @Field(type = FieldType.Keyword)
    private String channelCustNo;


    // plc_case_info_record_ext
    /**
     * plc_case_info_record_ext.id
     */
    @Field(type = FieldType.Long)
    private Long plcCaseInfoRecordExtId;
//    /**
//     * plc_case_info_record_ext.case_number
//     */
//    // @Field(type = FieldType.Keyword)
//    private String caseNumber;
    /**
     * plc_case_info_record_ext.ptp_code
     */
    @Field(type = FieldType.Keyword)
    private String plcCaseInfoExtPtpCode;
    /**
     * plc_case_info_record_ext.ptp_update_at
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis")
    private Date ptpUpdateAt;
//    /**
//     * plc_case_info_record_ext.case_info_record_id
//     */
//    @Field(type = FieldType.Long)
//    private Long caseInfoRecordId;
//    /**
//     * plc_case_info_record_ext.created_at
//     */
//    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis")
//    private Date createdAt;
//    /**
//     * plc_case_info_record_ext.updated_at
//     */
//    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis")
//    private Date updatedAt;
    /**
     * plc_case_info_record_ext.case_remark
     */
    @Field(type = FieldType.Keyword)
    private String caseRemark;
}