package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author gonghebin
 * @date 2018/9/26 0026下午 4:12
 */
public interface CaseApplyRecordRepository extends JpaRepository<CaseApplyRecord, Long>, QuerydslPredicateExecutor<CaseApplyRecord> {

    @Query(value = "SELECT " +
            "\tc.id AS id,\n" +
            "\tc.apply_category AS applyCategory,\n" +
            "\tc.apply_description AS applyDescription,\n" +
            "\tc.apply_no AS applyNo,\n" +
            "\tc.apply_real_name AS applyRealName,\n" +
            "\tc.apply_status AS applyStatus,\n" +
            "\tc.apply_time AS applyTime,\n" +
            "\tc.apply_user_id AS applyUserId,\n" +
            "\tc.case_number AS caseNumber,\n" +
            "\tc.check_time AS checkTime,\n" +
            "\tc.remark AS remark,\n" +
            "\tc.bpm_no AS bpmNo,\n" +
            " o.batch_no batchNumber " +
            "FROM " +
            " (SELECT * FROM plc_case_apply_record \n" +
            "where role_id in (:#{#roleId}) and apply_user_dept_id in (:#{#parentIdById}) and apply_status = 'PENDING'\n" +
            "UNION\n" +
            "SELECT r.* FROM plc_case_apply_record r \n" +
            "INNER JOIN plc_case_apply_record_history hi ON hi.apply_no = r.apply_no\n" +
            "where hi.approval_user_id=:#{#userId}) c\n" +
            "left join plc_out_source_batch_record_temp o on o.apply_no=c.apply_no and case when c.apply_status='PENDING' then 1=2 else 1=1 end " +
            "where 1=1 and " +
            "if(:applyCategory = '' or :applyCategory is null ,1=1, c.apply_category=:applyCategory) and " +
            "if(:caseNumber = '' or :caseNumber is null ,1=1, c.case_number=:caseNumber) and " +
            "if(:batchNumber = '' or :batchNumber is null ,1=1, o.batch_no=:batchNumber) and " +
            "if(:applyStatus = '' or :applyStatus is null ,1=1, c.apply_status=:applyStatus) and " +
            "if(:applyRealName = '' or :applyRealName is null ,1=1, c.apply_real_name=:applyRealName) and " +
            "if(:applyTimeStart = '' or :applyTimeStart is null ,1=1, c.apply_time>=:applyTimeStart) and " +
            "if(:applyTimeEnd = '' or :applyTimeEnd is null ,1=1, c.apply_time<=:applyTimeEnd) " +
            " order by c.apply_time desc ",
            countQuery = "SELECT " +
                    "count(0) " +
                    "FROM " +
                    " (SELECT * FROM plc_case_apply_record \n" +
                    "where role_id in (:#{#roleId}) and apply_user_dept_id in (:#{#parentIdById}) and apply_status = 'PENDING'\n" +
                    "UNION\n" +
                    "SELECT r.* FROM plc_case_apply_record r \n" +
                    "INNER JOIN plc_case_apply_record_history hi ON hi.apply_no = r.apply_no\n" +
                    "where hi.approval_user_id=:#{#userId}) c\n" +
                    "left join plc_out_source_batch_record_temp o on o.apply_no=c.apply_no and case when c.apply_status='PENDING' then 1=2 else 1=1 end " +
                    "where 1=1 and " +
                    "if(:applyCategory = '' or :applyCategory is null ,1=1, c.apply_category=:applyCategory) and " +
                    "if(:caseNumber = '' or :caseNumber is null ,1=1, c.case_number=:caseNumber) and " +
                    "if(:batchNumber = '' or :batchNumber is null ,1=1, o.batch_no=:batchNumber) and " +
                    "if(:applyStatus = '' or :applyStatus is null ,1=1, c.apply_status=:applyStatus) and " +
                    "if(:applyRealName = '' or :applyRealName is null ,1=1, c.apply_real_name=:applyRealName) and " +
                    "if(:applyTimeStart = '' or :applyTimeStart is null ,1=1, c.apply_time>=:applyTimeStart) and " +
                    "if(:applyTimeEnd = '' or :applyTimeEnd is null ,1=1, c.apply_time<=:applyTimeEnd) " +
                    " order by c.apply_time desc ",
            nativeQuery = true)
    Page<Map<String,Object>> findCaseApplyRecordByThree(@Param("roleId") List<String> roleId,
                                                        @Param("parentIdById") List<Long> parentIdById,
                                                        @Param("userId") Long userId,
                                                        @Param("applyCategory") String applyCategory,
                                                        @Param("caseNumber") String caseNumber,
                                                        @Param("batchNumber") String batchNumber,
                                                        @Param("applyStatus") String applyStatus,
                                                        @Param("applyRealName") String applyRealName,
                                                        @Param("applyTimeStart") Date applyTimeStart,
                                                        @Param("applyTimeEnd") Date applyTimeEnd,
                                                        Pageable pageable);

    @Query(value = "SELECT " +
            "\tc.id AS id,\n" +
            "\tc.apply_category AS applyCategory,\n" +
            "\tc.apply_description AS applyDescription,\n" +
            "\tc.apply_no AS applyNo,\n" +
            "\tc.apply_real_name AS applyRealName,\n" +
            "\tc.apply_status AS applyStatus,\n" +
            "\tc.apply_time AS applyTime,\n" +
            "\tc.apply_user_id AS applyUserId,\n" +
            "\tc.case_number AS caseNumber,\n" +
            "\tc.check_time AS checkTime,\n" +
            "\tc.bpm_no AS bpmNo,\n" +
            "\tc.remark AS remark,\n" +
            " o.batch_no batchNumber " +
            "FROM " +
            " (SELECT * FROM plc_case_apply_record \n" +
            "where 1=1 and " +
            "if(:type = '' or :type is null or :type = '1' ,1=1, apply_user_id=:#{#userId}) " +
            ") c\n" +
            "left join plc_out_source_batch_record_temp o on o.apply_no=c.apply_no and case when c.apply_status='PENDING' then 1=2 else 1=1 end " +
            "where 1=1 and " +
            "if(:applyCategory = '' or :applyCategory is null ,1=1, c.apply_category=:applyCategory) and " +
            "if(:caseNumber = '' or :caseNumber is null ,1=1, c.case_number=:caseNumber) and " +
            "if(:batchNumber = '' or :batchNumber is null ,1=1, o.batch_no=:batchNumber) and " +
            "if(:applyStatus = '' or :applyStatus is null ,1=1, c.apply_status=:applyStatus) and " +
            "if(:applyRealName = '' or :applyRealName is null ,1=1, c.apply_real_name=:applyRealName) and " +
            "if(:applyTimeStart = '' or :applyTimeStart is null ,1=1, c.apply_time>=:applyTimeStart) and " +
            "if(:applyTimeEnd = '' or :applyTimeEnd is null ,1=1, c.apply_time<=:applyTimeEnd) " +
            " order by c.apply_time desc ",
            countQuery = "SELECT " +
                    "count(0) " +
                    "FROM " +
                    " (SELECT * FROM plc_case_apply_record \n" +
                    "where 1=1 and " +
                    "if(:type = '' or :type is null or :type = '1' ,1=1, apply_user_id=:#{#userId}) " +
                    ") c\n" +
                    "left join plc_out_source_batch_record_temp o on o.apply_no=c.apply_no and case when c.apply_status='PENDING' then 1=2 else 1=1 end " +
                    "where 1=1 and " +
                    "if(:applyCategory = '' or :applyCategory is null ,1=1, c.apply_category=:applyCategory) and " +
                    "if(:caseNumber = '' or :caseNumber is null ,1=1, c.case_number=:caseNumber) and " +
                    "if(:batchNumber = '' or :batchNumber is null ,1=1, o.batch_no=:batchNumber) and " +
                    "if(:applyStatus = '' or :applyStatus is null ,1=1, c.apply_status=:applyStatus) and " +
                    "if(:applyRealName = '' or :applyRealName is null ,1=1, c.apply_real_name=:applyRealName) and " +
                    "if(:applyTimeStart = '' or :applyTimeStart is null ,1=1, c.apply_time>=:applyTimeStart) and " +
                    "if(:applyTimeEnd = '' or :applyTimeEnd is null ,1=1, c.apply_time<=:applyTimeEnd) " +
                    " order by c.apply_time desc ",
            nativeQuery = true)
    Page<Map<String,Object>> findCaseApplyRecordByOneAndTwo( @Param("userId") Long userId,
                                                             @Param("type") String type,
                                                             @Param("applyCategory") String applyCategory,
                                                             @Param("caseNumber") String caseNumber,
                                                             @Param("batchNumber") String batchNumber,
                                                             @Param("applyStatus") String applyStatus,
                                                             @Param("applyRealName") String applyRealName,
                                                             @Param("applyTimeStart") Date applyTimeStart,
                                                             @Param("applyTimeEnd") Date applyTimeEnd, Pageable pageable);

    @Query(value = "select " +
            "c.id as id, " +
            "c.apply_no as applyNo, " +
            "o.batch_no batchNumber, " +
            "c.case_number as caseNumber, " +
            "c.apply_category as applyCategory, " +
            "c.apply_user_id as applyUserId, " +
            "c.apply_real_name as applyRealName, " +
            "c.apply_user_dynamic_dept_name as applyUserDynamicDeptName, " +
            "c.apply_time as applyTime, " +
            "c.apply_status as applyStatus, " +
            "c.check_time as checkTime, " +
            "c.bpm_no as bpmNo, " +
            "c.remark as remark, " +
            "c.step as step, " +
            "c.task_code as taskCode " +
            "from plc_case_apply_record c\n" +
            "left join plc_out_source_batch_record_temp o on o.apply_no=c.apply_no and case when c.apply_status='PENDING' then 1=2 else 1=1 end " +
            "where 1=1 and " +
            "if(:applyNo = '' or :applyNo is null , 1=1, c.apply_no=:applyNo) and " +
            "if(:applyCategory = '' or :applyCategory is null ,1=1, c.apply_category=:applyCategory) and " +
            "if(:caseNumber = '' or :caseNumber is null ,1=1, c.case_number=:caseNumber) and " +
            "if(:batchNumber = '' or :batchNumber is null ,1=1, o.batch_no=:batchNumber) and " +
            "if(:applyStatus = '' or :applyStatus is null ,1=1, c.apply_status=:applyStatus) and " +
            "if(:applyRealName = '' or :applyRealName is null ,1=1, c.apply_real_name=:applyRealName) and " +
            "if(:applyTimeStart = '' or :applyTimeStart is null ,1=1, c.apply_time>=:applyTimeStart) and " +
            "if(:applyTimeEnd = '' or :applyTimeEnd is null ,1=1, c.apply_time<=:applyTimeEnd) " +
            "order by c.apply_time desc",
            countQuery = "select count(*) " +
                    "from plc_case_apply_record c\n" +
                    "left join plc_out_source_batch_record_temp o on o.apply_no=c.apply_no and case when c.apply_status='PENDING' then 1=2 else 1=1 end " +
                    "where 1=1 and " +
                    "if(:applyNo = '' or :applyNo is null , 1=1, c.apply_no=:applyNo) and " +
                    "if(:applyCategory = '' or :applyCategory is null ,1=1, c.apply_category=:applyCategory) and " +
                    "if(:caseNumber = '' or :caseNumber is null ,1=1, c.case_number=:caseNumber) and " +
                    "if(:batchNumber = '' or :batchNumber is null ,1=1, o.batch_no=:batchNumber) and " +
                    "if(:applyStatus = '' or :applyStatus is null ,1=1, c.apply_status=:applyStatus) and " +
                    "if(:applyRealName = '' or :applyRealName is null ,1=1, c.apply_real_name=:applyRealName) and " +
                    "if(:applyTimeStart = '' or :applyTimeStart is null ,1=1, c.apply_time>=:applyTimeStart) and " +
                    "if(:applyTimeEnd = '' or :applyTimeEnd is null ,1=1, c.apply_time<=:applyTimeEnd) ",
            nativeQuery = true)
    Page<Map<String, Object>> queryAllApplyRecord(@Param("applyNo") String applyNo,
                                                 @Param("applyCategory") String applyCategory,
                                                 @Param("caseNumber") String caseNumber,
                                                 @Param("batchNumber") String batchNumber,
                                                 @Param("applyStatus") String applyStatus,
                                                 @Param("applyRealName") String applyRealName,
                                                 @Param("applyTimeStart") Date applyTimeStart,
                                                 @Param("applyTimeEnd") Date applyTimeEnd, Pageable pageable);

    @Query(value = "select " +
            "c.id as id, " +
            "c.apply_no as applyNo, " +
            "o.batch_no batchNumber, " +
            "c.case_number as caseNumber, " +
            "c.apply_category as applyCategory, " +
            "c.apply_user_id as applyUserId, " +
            "c.apply_real_name as applyRealName, " +
            "c.apply_user_dynamic_dept_name as applyUserDynamicDeptName, " +
            "c.apply_time as applyTime, " +
            "c.apply_status as applyStatus, " +
            "c.apply_description as applyDescription, " +
            "c.check_time as checkTime, " +
            "c.bpm_no as bpmNo, " +
            "c.step as step, " +
            "c.task_code as taskCode " +
            "from (" +
            " select common.*" +
            " from (" +
            "       select pcar.*," +
            "              (select pu.dept_id from plc_user pu where pu.id = pcar.apply_user_id) dept_id," +
            "              (select distinct pcard.apply_auth from plc_case_apply_record_distribute pcard" +
            "               where pcard.apply_no = pcar.apply_no and pcard.step = pcar.step and pcard.is_current = 'YES' limit 0,1" +
            "              ) apply_auth" +
            "       from plc_case_apply_record pcar" +
            "       where pcar.apply_status = 'PENDING'" +
            "             and pcar.apply_no in (select distinct pcard.apply_no " +
            "                                   from plc_case_apply_record_distribute pcard " +
            "                                   where pcard.role_id in (:#{#roleIdList})" +
            "                                         and pcard.is_current = 'YES')" +
            "              and if(:applyNo = '' or :applyNo is null , 1=1, pcar.apply_no=:applyNo)" +
            "              and if(:applyCategory = '' or :applyCategory is null ,1=1, pcar.apply_category=:applyCategory)" +
            "              and if(:caseNumber = '' or :caseNumber is null ,1=1, pcar.case_number=:caseNumber)" +
            "              and if(:applyStatus = '' or :applyStatus is null ,1=1, pcar.apply_status=:applyStatus)" +
            "              and if(:applyRealName = '' or :applyRealName is null ,1=1, pcar.apply_real_name=:applyRealName)" +
            "              and if(:applyTimeStart = '' or :applyTimeStart is null ,1=1, pcar.apply_time>=:applyTimeStart)" +
            "              and if(:applyTimeEnd = '' or :applyTimeEnd is null ,1=1, pcar.apply_time<=:applyTimeEnd) " +
            " ) common " +
            " where common.apply_auth = 'ROLE' or (common.apply_auth = 'DEPARTMENT' and common.dept_id in (:#{#deptIdList})) " +
            "union " +
            " select special.*" +
            " from (" +
            "       select pcar.*," +
            "              (select pu.dept_id from plc_user pu where pu.id = pcar.apply_user_id) dept_id," +
            "              (select distinct pcard.apply_auth from plc_case_apply_record_distribute pcard" +
            "               where pcard.apply_no = pcar.apply_no and pcard.step = pcar.step and pcard.is_current = 'YES' limit 0,1" +
            "              ) apply_auth" +
            "        from plc_case_apply_record pcar" +
            "        where pcar.apply_status = 'PENDING' and pcar.apply_category = 'WORK_ORDER'" +
            "              and pcar.apply_no in (select distinct pcard.apply_no " +
            "                                    from plc_case_apply_record_distribute pcard " +
            "                                    where pcard.role_id in (:#{#roleIdList})" +
            "                                          and pcard.is_current = 'YES')" +
            "              and if(:applyNo = '' or :applyNo is null , 1=1, pcar.apply_no=:applyNo)" +
            "              and if(:applyCategory = '' or :applyCategory is null ,1=1, pcar.apply_category=:applyCategory)" +
            "              and if(:caseNumber = '' or :caseNumber is null ,1=1, pcar.case_number=:caseNumber)" +
            "              and if(:applyStatus = '' or :applyStatus is null ,1=1, pcar.apply_status=:applyStatus)" +
            "              and if(:applyRealName = '' or :applyRealName is null ,1=1, pcar.apply_real_name=:applyRealName)" +
            "              and if(:applyTimeStart = '' or :applyTimeStart is null ,1=1, pcar.apply_time>=:applyTimeStart)" +
            "              and if(:applyTimeEnd = '' or :applyTimeEnd is null ,1=1, pcar.apply_time<=:applyTimeEnd) " +
            " ) special " +
            " where special.apply_auth = 'ROLE' or (special.apply_auth = 'DEPARTMENT' and special.apply_user_id in (:#{#deptAllUserId}))" +
            ") c " +
            "left join plc_out_source_batch_record_temp o on o.apply_no = c.apply_no and case when c.apply_status='PENDING' then 1 = 2 else 1 = 1 end " +
            "where if(:batchNumber = '' or :batchNumber is null ,1=1, o.batch_no=:batchNumber) " +
            "order by c.apply_time desc",
            countQuery = "select count(*)" +
                    "from (" +
                    " select common.*" +
                    " from (" +
                    "       select pcar.*," +
                    "              (select pu.dept_id from plc_user pu where pu.id = pcar.apply_user_id) dept_id," +
                    "              (select distinct pcard.apply_auth from plc_case_apply_record_distribute pcard" +
                    "               where pcard.apply_no = pcar.apply_no and pcard.step = pcar.step and pcard.is_current = 'YES' limit 0,1" +
                    "              ) apply_auth" +
                    "       from plc_case_apply_record pcar" +
                    "       where pcar.apply_status = 'PENDING'" +
                    "             and pcar.apply_no in (select distinct pcard.apply_no " +
                    "                                   from plc_case_apply_record_distribute pcard " +
                    "                                   where pcard.role_id in (:#{#roleIdList})" +
                    "                                         and pcard.is_current = 'YES')" +
                    "              and if(:applyNo = '' or :applyNo is null , 1=1, pcar.apply_no=:applyNo)" +
                    "              and if(:applyCategory = '' or :applyCategory is null ,1=1, pcar.apply_category=:applyCategory)" +
                    "              and if(:caseNumber = '' or :caseNumber is null ,1=1, pcar.case_number=:caseNumber)" +
                    "              and if(:applyStatus = '' or :applyStatus is null ,1=1, pcar.apply_status=:applyStatus)" +
                    "              and if(:applyRealName = '' or :applyRealName is null ,1=1, pcar.apply_real_name=:applyRealName)" +
                    "              and if(:applyTimeStart = '' or :applyTimeStart is null ,1=1, pcar.apply_time>=:applyTimeStart)" +
                    "              and if(:applyTimeEnd = '' or :applyTimeEnd is null ,1=1, pcar.apply_time<=:applyTimeEnd) " +
                    " ) common " +
                    " where common.apply_auth = 'ROLE' or (common.apply_auth = 'DEPARTMENT' and common.dept_id in (:#{#deptIdList})) " +
                    "union " +
                    " select special.*" +
                    " from (" +
                    "       select pcar.*," +
                    "              (select pu.dept_id from plc_user pu where pu.id = pcar.apply_user_id) dept_id," +
                    "              (select distinct pcard.apply_auth from plc_case_apply_record_distribute pcard" +
                    "               where pcard.apply_no = pcar.apply_no and pcard.step = pcar.step and pcard.is_current = 'YES' limit 0,1" +
                    "              ) apply_auth" +
                    "        from plc_case_apply_record pcar" +
                    "        where pcar.apply_status = 'PENDING' and pcar.apply_category = 'WORK_ORDER'" +
                    "              and pcar.apply_no in (select distinct pcard.apply_no " +
                    "                                    from plc_case_apply_record_distribute pcard " +
                    "                                    where pcard.role_id in (:#{#roleIdList})" +
                    "                                          and pcard.is_current = 'YES')" +
                    "              and if(:applyNo = '' or :applyNo is null , 1=1, pcar.apply_no=:applyNo)" +
                    "              and if(:applyCategory = '' or :applyCategory is null ,1=1, pcar.apply_category=:applyCategory)" +
                    "              and if(:caseNumber = '' or :caseNumber is null ,1=1, pcar.case_number=:caseNumber)" +
                    "              and if(:applyStatus = '' or :applyStatus is null ,1=1, pcar.apply_status=:applyStatus)" +
                    "              and if(:applyRealName = '' or :applyRealName is null ,1=1, pcar.apply_real_name=:applyRealName)" +
                    "              and if(:applyTimeStart = '' or :applyTimeStart is null ,1=1, pcar.apply_time>=:applyTimeStart)" +
                    "              and if(:applyTimeEnd = '' or :applyTimeEnd is null ,1=1, pcar.apply_time<=:applyTimeEnd) " +
                    " ) special " +
                    " where special.apply_auth = 'ROLE' or (special.apply_auth = 'DEPARTMENT' and special.apply_user_id in (:#{#deptAllUserId}))" +
                    ") c " +
                    "left join plc_out_source_batch_record_temp o on o.apply_no = c.apply_no and case when c.apply_status='PENDING' then 1 = 2 else 1 = 1 end " +
                    "where if(:batchNumber = '' or :batchNumber is null ,1=1, o.batch_no=:batchNumber)",
            nativeQuery = true)
    Page<Map<String, Object>> queryApprovalPendingRecord(@Param("applyNo") String applyNo,
                                                        @Param("roleIdList") List<Long> roleIdList,
                                                        @Param("deptIdList") List<Long> deptIdList,
                                                        @Param("deptAllUserId") List<Long> deptAllUserId,
                                                        @Param("applyCategory") String applyCategory,
                                                        @Param("caseNumber") String caseNumber,
                                                        @Param("batchNumber") String batchNumber,
                                                        @Param("applyStatus") String applyStatus,
                                                        @Param("applyRealName") String applyRealName,
                                                        @Param("applyTimeStart") Date applyTimeStart,
                                                        @Param("applyTimeEnd") Date applyTimeEnd,
                                                        Pageable pageable);

    @Query(value = "select " +
            "c.id as id, " +
            "c.apply_no as applyNo, " +
            "o.batch_no batchNumber, " +
            "c.case_number as caseNumber, " +
            "c.apply_category as applyCategory, " +
            "c.apply_user_id as applyUserId, " +
            "c.apply_real_name as applyRealName, " +
            "c.apply_user_dynamic_dept_name as applyUserDynamicDeptName, " +
            "c.apply_time as applyTime, " +
            "c.apply_status as applyStatus, " +
            "c.check_time as checkTime, " +
            "c.bpm_no as bpmNo, " +
            "c.remark as remark, " +
            "c.step as step, " +
            "c.task_code as taskCode " +
            "from " +
            "(select distinct r.* from plc_case_apply_record r \n" +
            "inner join plc_case_apply_record_history hi on hi.apply_no = r.apply_no\n" +
            "where hi.approval_user_id=:#{#userId}" +
            "      and if(:applyNo = '' or :applyNo is null , 1=1, r.apply_no=:applyNo)" +
            "      and if(:applyCategory = '' or :applyCategory is null ,1=1, r.apply_category=:applyCategory)" +
            "      and if(:caseNumber = '' or :caseNumber is null ,1=1, r.case_number=:caseNumber)" +
            "      and if(:applyStatus = '' or :applyStatus is null ,1=1, r.apply_status=:applyStatus)" +
            "      and if(:applyRealName = '' or :applyRealName is null ,1=1, r.apply_real_name=:applyRealName)" +
            "      and if(:applyTimeStart = '' or :applyTimeStart is null ,1=1, r.apply_time>=:applyTimeStart)" +
            "      and if(:applyTimeEnd = '' or :applyTimeEnd is null ,1=1, r.apply_time<=:applyTimeEnd) "+
            ") c\n" +
            "left join plc_out_source_batch_record_temp o on o.apply_no=c.apply_no and case when c.apply_status='PENDING' then 1=2 else 1=1 end " +
            "where 1=1" +
            "      and if(:batchNumber = '' or :batchNumber is null ,1=1, o.batch_no=:batchNumber) " +
            "order by c.apply_time desc ",
            countQuery = "select count(*) from " +
                    "(select distinct r.* from plc_case_apply_record r \n" +
                    "inner join plc_case_apply_record_history hi on hi.apply_no = r.apply_no\n" +
                    "where hi.approval_user_id=:#{#userId}" +
                    "      and if(:applyNo = '' or :applyNo is null , 1=1, r.apply_no=:applyNo)" +
                    "      and if(:applyCategory = '' or :applyCategory is null ,1=1, r.apply_category=:applyCategory)" +
                    "      and if(:caseNumber = '' or :caseNumber is null ,1=1, r.case_number=:caseNumber)" +
                    "      and if(:applyStatus = '' or :applyStatus is null ,1=1, r.apply_status=:applyStatus)" +
                    "      and if(:applyRealName = '' or :applyRealName is null ,1=1, r.apply_real_name=:applyRealName)" +
                    "      and if(:applyTimeStart = '' or :applyTimeStart is null ,1=1, r.apply_time>=:applyTimeStart)" +
                    "      and if(:applyTimeEnd = '' or :applyTimeEnd is null ,1=1, r.apply_time<=:applyTimeEnd) "+
                    ") c\n" +
                    "left join plc_out_source_batch_record_temp o on o.apply_no=c.apply_no and case when c.apply_status='PENDING' then 1=2 else 1=1 end " +
                    "where 1=1" +
                    "      and if(:batchNumber = '' or :batchNumber is null ,1=1, o.batch_no=:batchNumber)",
            nativeQuery = true)
    Page<Map<String, Object>> queryApprovalHistory(@Param("applyNo") String applyNo,
                                                  @Param("userId") Long userId,
                                                  @Param("applyCategory") String applyCategory,
                                                  @Param("caseNumber") String caseNumber,
                                                  @Param("batchNumber") String batchNumber,
                                                  @Param("applyStatus") String applyStatus,
                                                  @Param("applyRealName") String applyRealName,
                                                  @Param("applyTimeStart") Date applyTimeStart,
                                                  @Param("applyTimeEnd") Date applyTimeEnd,
                                                  Pageable pageable);

    /**
     * 根据审批号查询
     *
     * @param applyNo 审批号
     * @return CaseApplyRecord
     */
    @Query(value = "select * from plc_case_apply_record where apply_no = ?1 limit 0,1", nativeQuery = true)
    CaseApplyRecord queryByApplyNo(String applyNo);

    /**
     * 根据审批号、审批状态查询
     *
     * @param applyNo applyNo
     * @param applyStatus applyStatus
     * @return CaseApplyRecord
     */
    @Query(value = "select * from plc_case_apply_record where apply_no = ?1 and apply_status = ?2 limit 0,1",
            nativeQuery = true)
    CaseApplyRecord queryByApplyNoAndApplyStatus(String applyNo, String applyStatus);

    /**
     * 根据审批号查询审批类型
     *
     * @param applyNo 审批号
     * @return ApplyCategory
     */
    @Query(value = "select apply_category from plc_case_apply_record where apply_no = ?1 limit 0,1", nativeQuery = true)
    ApplyCategory queryApplyCategoryByApplyNo(String applyNo);

    /**
     * 查询过期的审批号
     *
     * @return List<String> 审批号
     */
    @Query(value = "select apply_no " +
            "from plc_case_apply_record " +
            "where apply_status = 'PENDING' and overdue_time < now()", nativeQuery = true)
    List<String> queryOverdueApplyNo();
}
