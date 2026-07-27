package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PersonalContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.*;

/**
 * @Author: qijigui
 * @Date: 2018-09-13 20:19
 * @Description:
 */
public interface PersonalContactRepository extends JpaRepository<PersonalContact, Long>, QuerydslPredicateExecutor<PersonalContact> {
    /**
     * 批量保存
     * @param iterable
     * @param <S>
     * @return
     */
    @Override
    <S extends PersonalContact> List<S> saveAll(Iterable<S> iterable);

    /**
     * 批量保存刷新
     * @param s
     * @param <S>
     * @return
     */
    @Override
    <S extends PersonalContact> S saveAndFlush(S s);

    /**
     * 保存1
     * @param s
     * @param <S>
     * @return
     */
    @Override
    <S extends PersonalContact> S save(S s);

    /**
     * 获取所有联系人电话等级去重
     * @return
     */
    @Query(value = "SELECT DISTINCT(pc.phone_rank) from plc_personal_contact pc WHERE pc.phone_rank IS NOT NULL",nativeQuery = true)
    List<String> getPhoneRankList();

    List<PersonalContact> findByCaseNumber(String caseNumber);

    @Query(value = "SELECT c.id id,c.contact_relation contactRelation,c.social_relation socialRelation,c.cont_name contName," +
            " c.phone_type phoneType,c.cont_value contValue,c.phone_code phoneCode," +
            " c.lately_answer_time followTime,c.lately_contact_time followAcceptedTime," +
            " d.today_accepted todayAccepted,d.today_dial todayDial,c.pause_sms,c.pause_phone, c.created_at createdAt,c.operator_real_name operatorRealName from plc_personal_contact c" +
            " LEFT JOIN plc_case_daycall d on c.case_number=d.case_number and c.cont_value=d.phone and d.today_date=date_format(now(),'%Y%m%d')" +
            " where c.case_number=?1 and (c.`source` not in ('phn_sys') or c.source is null ) ORDER BY case when  c.contact_relation like '本人%' then 1 when c.contact_relation='紧急联系人' then 2 when c.contact_relation='一般联系人' then 3 else 4 end asc " +
            ",c.lately_answer_time desc,c.created_at desc ", nativeQuery = true)
    List<Object[]> findPerson(String caseNumber);

    @Query(value = "SELECT s.case_number caseNumber, s.cont_value contValue ,s.type type ,s.updated_at updatedAt" +
            ",s.cont_name cont_name,s.social_relation socialRelation FROM plc_personal_contact s WHERE s.case_number in (?1)" +
            "    and s.social_relation ='本人' and s.phone_type='MOBILE'", nativeQuery = true)
    List<Object[]> findMobileAndType(List<String> caseNumber);

    @Query(value = "SELECT s.id, s.case_number caseNumber, s.cont_value contValue, s.customer_name customerName, s.updated_at updatedAt" +
            " ,s.cont_name cont_name,s.social_relation socialRelation,s.contact_relation contactRelation, s.show_strategy_flag showStrategyFlag, s.created_at createdAt" +
            " FROM plc_personal_contact s join (select param_code,param_value,param_name from plc_constant_config where parent_param_code='Contact_Relation_Order' and param_status = 1) b on s.contact_relation=b.param_name WHERE s.case_number in (?1) AND (s.`source` not in ('phn_sys') or s.source is null ) " +
            " AND (s.pause_phone = 'NO' OR s.pause_phone IS NULL OR s.pause_phone = '') " +
            " ORDER BY  s.case_number desc, b.param_value asc, b.param_code asc,s.created_at DESC ", nativeQuery = true)
    List<Object[]> findMobiles(List<String> caseNumber);

    List<PersonalContact> findByCaseNumberAndContValue(String caseNumber,String contValue);

    List<PersonalContact> findByCaseNumberAndContValueAndContactRelationOrderByCreatedAtDesc(String caseNumber,String contValue, String contactRelation);

    List<PersonalContact> findByContValue(String mobileNo);

    @Query(value = "select id FROM plc_personal_contact WHERE created_at IS NULL limit 500 ", nativeQuery = true)
    List<Integer> findIdListByCreatedAtIsNull();

    @Query(value = "select id FROM plc_personal_contact WHERE updated_at IS NULL limit 500 ", nativeQuery = true)
    List<Integer> findIdListByUpdatedAtIsNull();

    @Modifying
    @Query(value = "update plc_personal_contact set created_at =now() where id in (?1)", nativeQuery = true)
    @Transactional
    void updateCreatedAt(List<Integer> idList);

    @Modifying
    @Query(value = "update plc_personal_contact set updated_at =now() where id in (?1)", nativeQuery = true)
    @Transactional
    void updateUpdatedAt(List<Integer> idList);

    @Query(value = "select case_number from plc_personal_contact where cont_value = ?1", nativeQuery = true)
    List<String> getCaseNumberBycontValue(String mobileNo);

    Optional<PersonalContact> findByContactServiceId(String contactServiceId);
    @Query(value = "select * FROM plc_personal_contact ppc  left join plc_case_info pci on  ppc.case_number = pci.case_number " +
            "where pci.uid = ?1 and ppc.pause_phone ='YES' and ppc.cont_value = ?2 order by ppc.pause_phone_due_date desc limit 1 ", nativeQuery = true)
    PersonalContact findPhoneStopCaseByInfo(String uid, String mobile);

    @Query(value = "select * FROM plc_personal_contact ppc  left join plc_case_info pci on  ppc.case_number = pci.case_number " +
            "where pci.uid = ?1 and ppc.pause_sms ='YES' and ppc.cont_value = ?2 order by ppc.pause_sms_due_date desc limit 1 ", nativeQuery = true)
    PersonalContact findSMSStopCaseByInfo(String uid, String mobile);
    List<PersonalContact> findByCaseNumberInAndContValueIn(List<String> caseNumberList,List<String> contValueList);

    @Query(value = "select id,cont_value,contact_relation from plc_personal_contact where case_number= ?1 " +
            " and (`source` not in ('phn_sys') or `source` is null ) order by created_at desc", nativeQuery = true)
    List<Map<String,Object>> listContactInfo(String caseNumber);

    PersonalContact findFirstByCaseNumberAndContValueOrderByCreatedAtDesc(String caseNumber,String contValue);

    @Query(value = "select * from plc_personal_contact where cont_value= ?1 and social_relation='本人' limit 1 ", nativeQuery = true)
    PersonalContact findFirstOwnerByContValue(String cont_value);


    @Query(value = "select * from plc_personal_contact where cont_value= ?1 and social_relation<>'本人' order by id desc  limit 100 ", nativeQuery = true)
    List<PersonalContact> findOtherByContValue(String contValue);

    /**
     * 根据手机号和案件编号查询其他联系人
     *
     * @param contValue    contValue
     * @param caseNumber   caseNumber
     * @return PersonalContact
     */
    @Query(value = "select * from plc_personal_contact where cont_value= ?1 and case_number= ?2  order by id desc  limit 1 ", nativeQuery = true)
    PersonalContact findOtherByContValueCaseNumber(String contValue,String caseNumber);

    /**
     * 根据手机号和案件编号查询其他联系人
     *
     * @param contValueList  contValueList
     * @param caseNumber caseNumber
     * @return PersonalContact
     */
    @Query(value = "select * from plc_personal_contact where cont_value in ?1 and case_number = ?2", nativeQuery = true)
    List<PersonalContact> selectByContValueCaseNumber(Collection<String> contValueList, String caseNumber);
    /**
     * 根据id查询手机号
     *
     * @param ids ids
     * @return List<PersonalContact>
     */
    @Query(value = "select * from plc_personal_contact where id in (?1) ", nativeQuery = true)
    List<PersonalContact> findPersonalByIds(List<Long> ids);

    /**
     * 根据id查询手机号
     *
     * @param ids          ids
     * @param caseNumber   caseNumber
     * @return List<String>
     */
    @Query(value = "select distinct cont_value from plc_personal_contact where id in (?1) and case_number = ?2 order by id desc limit 0,50 ", nativeQuery = true)
    List<String> findPersonalByIdsAndCaseNumber(@NotNull List<Long> ids, @NotNull String caseNumber);

    /**
     * 停催电话
     *
     * @param id                id
     * @param pausePhone        pausePhone
     * @param pausePhoneDate    pausePhoneDate
     * @param pausePhoneDueDate pausePhoneDueDate
     */
    @Modifying
    @Query(value = "update plc_personal_contact set pause_phone = ?2, pause_phone_date = ?3, pause_phone_due_date = ?4 " +
            "where id = ?1", nativeQuery = true)
    @Transactional
    void updateWhenPausePhone(Long id, String pausePhone, Date pausePhoneDate, Date pausePhoneDueDate);

    /**
     * 停催短信
     *
     * @param id              id
     * @param pauseSms        pauseSms
     * @param pauseSmsDate    pauseSmsDate
     * @param pauseSmsDueDate pauseSmsDueDate
     */
    @Modifying
    @Query(value = "update plc_personal_contact set pause_sms = ?2, pause_sms_date = ?3, pause_sms_due_date = ?4 " +
            "where id = ?1", nativeQuery = true)
    @Transactional
    void updateWhenPauseSms(Long id, String pauseSms, Date pauseSmsDate, Date pauseSmsDueDate);

    /**
     * 更新phoneCode
     *
     * @param id        id
     * @param phoneCode phoneCode
     */
    @Modifying
    @Query(value = "update plc_personal_contact set phone_code = ?2 where id = ?1", nativeQuery = true)
    @Transactional
    void updatePhoneCode(Long id, String phoneCode);

    /**
     * 更新phoneCode&LatelyContactTime
     *
     * @param id                id
     * @param phoneCode         phoneCode
     * @param latelyContactTime latelyContactTime
     */
    @Modifying
    @Query(value = "update plc_personal_contact set phone_code = ?2, lately_contact_time = ?3 where id = ?1", nativeQuery = true)
    @Transactional
    void updatePhoneCodeAndLatelyContactTime(Long id, String phoneCode, Date latelyContactTime);

    /**
     * 更新latelyAnswerTime
     *
     * @param id               id
     * @param latelyAnswerTime latelyAnswerTime
     */
    @Modifying
    @Query(value = "update plc_personal_contact set lately_answer_time = ?2 where id = ?1", nativeQuery = true)
    @Transactional
    void updateLatelyAnswerTime(Long id, Date latelyAnswerTime);

    /**
     * 更新latelyContactTime、latelyAnswerTime
     *
     * @param id                id
     * @param latelyContactTime latelyContactTime
     * @param latelyAnswerTime  latelyAnswerTime
     */
    @Modifying
    @Query(value = "update plc_personal_contact set lately_contact_time = ?2, lately_answer_time = ?3 where id = ?1", nativeQuery = true)
    @Transactional
    void updateLatelyContactTimeAndAnswerTime(Long id, Date latelyContactTime, Date latelyAnswerTime);

    /**
     * 更新latelyContactTime、latelyAnswerTime
     *
     * @param id                id
     * @param latelyContactTime latelyContactTime
     */
    @Modifying
    @Query(value = "update plc_personal_contact set lately_contact_time = ?2 where id = ?1", nativeQuery = true)
    @Transactional
    void updateLatelyContactTime(Long id, Date latelyContactTime);

    /**
     * 根据Id查询号码
     *
     * @param id id
     * @return String
     */
    @Query(value = "select cont_value from plc_personal_contact where id = ?1", nativeQuery = true)
    String selectContValueById(Long id);

    /**
     * 根据Id查询号码
     *
     * @param ids ids
     * @return String
     */
    @Query(value = "select cont_value from plc_personal_contact where id in ?1", nativeQuery = true)
    Set<String> selectContValuesById(List<Long> ids);
    /**
     * 根据id查询当前案件下页面可见的联系人Id、号码类型为（本人(注册号码)、银行卡预留手机号）、未停催号码的联系人id、客户号、号码
     *
     * @param ids allContIds
     * @return List<PersonalContact>
     */
    @Query(value = "select * from plc_personal_contact where id in (?1) and contact_relation in (?2) and (pause_phone = 'NO' or pause_phone is null)", nativeQuery = true)
    List<PersonalContact> findPersonalByIdsAndContactRelationsAndNoPause(List<Long> ids, List<String> contactRelations);

    /**
     * 根据案件编号查询当前案件下页面可见的联系人Id、号码类型为（本人(注册号码)、银行卡预留手机号）、未停催号码的联系人id、客户号、号码
     *
     * @param caseNumber caseNumber
     * @return List<PersonalContact>
     */
    @Query(value = "select * from plc_personal_contact where case_number = ?1 and contact_relation in (?2) and (pause_phone = 'NO' or pause_phone is null)", nativeQuery = true)
    List<PersonalContact> findPersonalByCaseNumberAndContactRelationsAndNoPause(String caseNumber, List<String> contactRelations);

    @Query(value = "select distinct contact_relation from plc_personal_contact where cont_value in (?1) and case_number= ?2  order by id desc", nativeQuery = true)
    List<String> findContactRelationsByPhoneAndCaseNumber(List<String> contValues,String caseNumber);


    /**
     * 查询案件下所有不重复的号码
     * @param caseNumber caseNumber
     * @return List<String>
     */
    @Query(value = "select distinct cont_value from plc_personal_contact where case_number = ?1 order by id desc limit 0,50 ", nativeQuery = true)
    List<String> findPhoneByCaseNumber(@NotNull String caseNumber);

    /**
     * 更新号码关系
     * @param id id
     * @param relationScore relationScore
     */
    @Modifying
    @Query(value = "update plc_personal_contact set relation_score = ?2 where id = ?1", nativeQuery = true)
    @Transactional
    void updateRelationScore(Long id, BigDecimal relationScore);

    /**
     * 根据客户号查询
     *
     * @param caseNumber caseNumber
     * @return String
     */
    @Query(value = "select cont_value from plc_personal_contact " +
            "where case_number = ?1 and contact_relation = '本人(注册号码)' and type = 'n' " +
            "limit 0,1", nativeQuery = true)
    String selectSelfMobile(String caseNumber);

    /**
     * 根据客户号、号码常量查询可停催号码的联系人
     *
     * @param caseNumber              客户号
     * @param selfContactRelationList 本人号码常量
     * @return List<PersonalContact>
     */
    @Query(value = "select * from plc_personal_contact " +
            "where case_number = ?1 and contact_relation not in (?2) and (pause_phone is null or pause_phone != 'YES')", nativeQuery = true)
    List<PersonalContact> selectStopPhoneIdByCaseNumberAndContactRelation(String caseNumber, List<String> selfContactRelationList);

    /**
     * 根据客户号、号码常量查询可停催短信的联系人
     *
     * @param caseNumber              客户号
     * @param selfContactRelationList 本人号码常量
     * @return List<PersonalContact>
     */
    @Query(value = "select * from plc_personal_contact " +
            "where case_number = ?1 and contact_relation not in (?2) and (pause_sms is null or pause_sms != 'YES')", nativeQuery = true)
    List<PersonalContact> selectStopSmsIdByCaseNumberAndContactRelation(String caseNumber, List<String> selfContactRelationList);

    @Query(value = "select * from plc_personal_contact where id= ?1  limit 1 ", nativeQuery = true)
    PersonalContact findFirstOwnerById(Long id);
}
