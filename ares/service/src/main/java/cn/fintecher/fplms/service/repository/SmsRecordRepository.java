package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.entity.domain.SmsRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

/**
 * @Author: SunHao
 * @Date: 2018-09-20
 * @Description:
 */
public interface SmsRecordRepository extends JpaRepository<SmsRecord, Long>, QuerydslPredicateExecutor<SmsRecord> {

    /**
     * select
     * psr.id,
     * psr.case_number,
     * pp.id,
     * psr.customer_relationship,
     * psr.customer_name,
     * psr.id_card,
     * pp.mobile_no,
     * psr.queue_code,
     * psr.queue_name,
     * psr.template_name,
     * psr.sms_content,
     * psr.operator_code,
     * psr.hand_code,
     * psr.operator_id,
     * psr.operator_real_name,
     * psr.create_time,
     * psr.sms_status
     * from plc_sms_record psr
     * inner join plc_case_info pci on pci.case_number = psr.case_number
     * inner join plc_personal pp on pci.personal_id = pp.id;
     *
     * @param caseNumber       账户号
     * @param personalId       客户号
     * @param personalName     客户姓名
     * @param idCard           证件号
     * @param mobileNo         手机号
     * @param operatorId       发送人号
     * @param operatorRealName 发送人姓名
     * @param createTime       发送时间
     * @param smsStatus        发送状态
     * @param queueName        账户队列名
     * @param applyCategory    轻渠道队列
     * @param departmentCode   机构号
     * @return 短信发送记录数组对象
     */
    @Query(value = "select " +
            "psr.case_number," +
            "pp.id," +
            "psr.customer_relationship," +
            "psr.customer_name," +
            "psr.id_card," +
            "pp.mobile_no," +
            "psr.queue_name," +
            "psr.template_name," +
            "psr.sms_content," +
            "psr.operator_code," +
            "psr.hand_code," +
            "psr.operator_id," +
            "psr.operator_real_name," +
            "psr.create_time," +
            "psr.sms_status " +
            "from plc_sms_record psr " +
            "inner join plc_case_info pci on pci.case_number = psr.case_number " +
            "inner join plc_personal pp on pci.personal_id = pp.id " +
            "where if(:caseNumber != '',psr.case_number = :caseNumber , 1=1) " +
            "and if(:personalId != '', pp.id = :personalId, 1=1)" +
            "and if(:personalName != '', psr.customer_name = :personalName, 1=1)" +
            "and if(:idCard != '', psr.id_card = :idCard, 1=1)" +
            "and if(:mobileNo != '', pp.mobile_no = :mobileNo, 1=1)" +
            "and if(:operatorId != '', psr.operator_id = :operatorId, 1=1)" +
            "and if(:operatorRealName != '', psr.operator_real_name = :operatorRealName, 1=1)" +
            "and if(:createTime != '', psr.create_time = :createTime, 1=1)" +
            "and if(:smsStatus != '', psr.sms_status = :smsStatus, 1=1)" +
            "and if(:queueName != '', psr.queue_name = :queueName, 1=1)" +
            "and if(:applyCategory != '', pp.id = :applyCategory, 1=1)" +
            "and if(:departmentCode != '', pp.id = :departmentCode, 1=1)"
            , nativeQuery = true)
    List<Object[]> smsSendQueryLog(
            @Param("caseNumber") String caseNumber,
            @Param("personalId") Long personalId,
            @Param("personalName") String personalName,
            @Param("idCard") String idCard,
            @Param("mobileNo") String mobileNo,
            @Param("operatorId") String operatorId,
            @Param("operatorRealName") String operatorRealName,
            @Param("createTime") Date createTime,
            @Param("smsStatus") Integer smsStatus,
            @Param("queueName") String queueName,
            @Param("applyCategory") ApplyCategory applyCategory,
            @Param("departmentCode") String departmentCode
    );
    @Query(value = "select " +
            "count(*) " +
            "from plc_sms_record " +
            "where case_number = :caseNumber " +
            "and template_code = :templateCode " +
            "and TO_DAYS(created_at) = TO_DAYS(NOW()) "
            , nativeQuery = true)
    int countByCaseNumberAndTemplate(@Param("caseNumber") String caseNumber, @Param("templateCode") String templateCode);

    @Query(value = "SELECT * FROM `plc_sms_record` where phone= ?1 and created_at >= ?2 and case_number is not null and sms_type='SEND' ORDER BY id DESC LIMIT 1", nativeQuery = true)
    SmsRecord findByPhoneAndCreatedAt(String phone, String endTime);

    @Query(value = "SELECT " +
            "count(1)" +
            "FROM plc_sms_record r,plc_sms_template s " +
            "WHERE r.case_number = :caseNumber " +
            "AND TO_DAYS(r.created_at) = TO_DAYS(NOW()) " +
            "AND r.template_code= s.template_code AND s.channel= :channel and r.sms_type='SEND'"
            , nativeQuery = true)
    /**
     * 注意这是模板渠道，并不是完全sms_record里的渠道
     */
    int countByCaseNumberAndChannel(@Param("caseNumber") String caseNumber, @Param("channel") String channel);

    @Query(value = "SELECT count(1) FROM `plc_sms_record` where case_number= ?1 and created_at >= current_date and  sms_type='SEND'", nativeQuery = true)
    int countTodaySms(String caseNumer);

    @Query(value = "SELECT count(1) FROM `plc_sms_record` where case_number= ?1 and created_at >= current_date  and phone = ?2 and  sms_type='SEND' ", nativeQuery = true)
    int countTodaySmsByPhone(String caseNumer,String phone);

    @Query(value = "SELECT * FROM `plc_sms_record` where phone= ?1 and created_at >= ?2 and sms_type='SEND' and channel=?3  ORDER BY id DESC LIMIT 1", nativeQuery = true)
    SmsRecord findByPhoneCreatedAtSendCloud(String phone, Date endTime, String channel);
}
