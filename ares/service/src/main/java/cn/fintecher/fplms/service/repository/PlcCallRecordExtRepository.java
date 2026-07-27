package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCallNoAnswerRecordExt;
import cn.fintecher.fplms.service.model.request.CallRecordListRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Author feiyang.duan
 * @Date 2021年09月22日15:26:10
 * 电话未接听记录
 */
@Repository
public interface PlcCallRecordExtRepository extends JpaRepository<PlcCallNoAnswerRecordExt, Long>, QuerydslPredicateExecutor<PlcCallNoAnswerRecordExt> {

    @Query(value = "select ar.id,ar.call_id ,ar.case_number,ci.uid,ar.ani,ar.dnis,ar.conn_id,ar.cont_id as contact_id,ar.cont_name as contact_name," +
            "ar.call_type,ar.created_at,ar.updated_at," +
            "ci.customer_name " +
            "FROM plc_call_record ar  " +
            "LEFT JOIN plc_case_info ci ON ar.case_number = ci.case_number " +
            "WHERE  ar.operator_id=:#{#request.operatorId}  AND not exists (select 1 from plc_call_no_answer_record d where d.call_id = ar.call_id) AND " +
            "ar.created_at>=:#{#request.callTimeStart} and " +
            "ar.created_at<=:#{#request.callTimeEnd} and " +
            "if(:#{#request.caseNumber} = '' or :#{#request.caseNumber} is null ,1=1, ar.case_number=:#{#request.caseNumber}) and " +
            "if(:#{#request.uid} = '' or :#{#request.uid} is null ,1=1, ci.uid=:#{#request.uid}) and " +
            "if(:#{#request.customerName} = '' or :#{#request.customerName} is null ,1=1, ci.customer_name like :#{#request.customerName}% ) and " +
            "if(:#{#request.idNo} = '' or :#{#request.idNo} is null ,1=1, ci.id_card=:#{#request.idNo}) and " +
            "if(:#{#request.ani} = '' or :#{#request.ani} is null ,1=1, ar.ani=:#{#request.ani}) and " +
            "if(:#{#request.dnis} = '' or :#{#request.dnis} is null ,1=1, ar.dnis=:#{#request.dnis}) and " +
            "if(:caseNumberListString = '' or :caseNumberListString is null ,1=1, ar.case_number in :caseNumberList) " +
            "order by ar.created_at desc",
            countQuery = "select count(*) from plc_call_record ar  " +
                    "LEFT JOIN  plc_case_info ci ON ar.case_number = ci.case_number " +
                    "WHERE  ar.operator_id=:#{#request.operatorId} AND not exists (select 1 from plc_call_no_answer_record d where d.call_id = ar.call_id) AND " +
                    " ar.created_at>=:#{#request.callTimeStart} and " +
                    " ar.created_at<=:#{#request.callTimeEnd} and " +
                    "if(:#{#request.caseNumber} = '' or :#{#request.caseNumber} is null ,1=1, ar.case_number=:#{#request.caseNumber}) and " +
                    "if(:#{#request.uid} = '' or :#{#request.uid} is null ,1=1, ci.uid=:#{#request.uid}) and " +
                    "if(:#{#request.customerName} = '' or :#{#request.customerName} is null ,1=1, ci.customer_name=:#{#request.customerName}) and " +
                    "if(:#{#request.idNo} = '' or :#{#request.idNo} is null ,1=1, ci.id_card=:#{#request.idNo}) and " +
                    "if(:#{#request.ani} = '' or :#{#request.ani} is null ,1=1, ar.ani=:#{#request.ani}) and " +
                    "if(:#{#request.dnis} = '' or :#{#request.dnis} is null ,1=1, ar.dnis=:#{#request.dnis}) and " +
                    "if(:caseNumberListString = '' or :caseNumberListString is null ,1=1, ar.case_number in :caseNumberList) " +
                    "order by ar.created_at desc",
            nativeQuery = true)
    Page<PlcCallNoAnswerRecordExt> selectCallRecordListByPage(@Param("request") CallRecordListRequest request, @Param("caseNumberListString") String caseNumberListString, @Param("caseNumberList") List<String> caseNumberList, Pageable pageable);

    @Query(value = "select ar.id,ar.call_id ,ar.case_number,'' as uid,ar.ani,ar.dnis,ar.conn_id,ar.cont_id as contact_id,ar.cont_name as contact_name," +
            "ar.call_type,ar.created_at,ar.updated_at," +
            "''  as customer_name,ae.business_code as business_code,'' as responsible_id " +
            "FROM plc_call_record ar left  join plc_call_record_ext ae on ar.call_id=ae.call_id " +
            "WHERE  ar.operator_id=:#{#request.operatorId} and call_type!='20' AND not exists (select 1 from plc_call_no_answer_record d where d.call_id = ar.call_id) AND " +
            "ar.created_at>=:#{#request.callTimeStart} and " +
            "ar.created_at<=:#{#request.callTimeEnd} and " +
            "if(:#{#request.ani} = '' or :#{#request.ani} is null ,1=1, ar.ani=:#{#request.ani}) and " +
            "if(:#{#request.dnis} = '' or :#{#request.dnis} is null ,1=1, ar.dnis=:#{#request.dnis}) and " +

            "if(:#{#request.sceneCode} = '' or :#{#request.sceneCode} is null ,1=1, ae.business_code=:#{#request.sceneCode}) and " +


            "if(:queryCaseNumber = '' or :queryCaseNumber is null ,1=1, ar.case_number in :caseNumberList) " +
            "order by ar.created_at desc",
            countQuery = "select count(*) from plc_call_record ar left join plc_call_record_ext ae on ar.call_id=ae.call_id " +
                    "WHERE  ar.operator_id=:#{#request.operatorId} and call_type!='20' AND not exists (select 1 from plc_call_no_answer_record d where d.call_id = ar.call_id) AND " +
                    " ar.created_at>=:#{#request.callTimeStart} and " +
                    " ar.created_at<=:#{#request.callTimeEnd} and " +
                    "if(:#{#request.ani} = '' or :#{#request.ani} is null ,1=1, ar.ani=:#{#request.ani}) and " +
                    "if(:#{#request.dnis} = '' or :#{#request.dnis} is null ,1=1, ar.dnis=:#{#request.dnis}) and " +

                    "if(:#{#request.sceneCode} = '' or :#{#request.sceneCode} is null ,1=1, ae.business_code=:#{#request.sceneCode}) and " +


                    "if(:queryCaseNumber = '' or :queryCaseNumber is null ,1=1, ar.case_number in :caseNumberList) " +
                    "order by ar.created_at desc",
            nativeQuery = true)
    Page<PlcCallNoAnswerRecordExt> selectCallRecordListByPageNew(@Param("request") CallRecordListRequest request, @Param("queryCaseNumber") String queryCaseNumber, @Param("caseNumberList") List<String> caseNumberList, Pageable pageable);




    @Query(value = "select ar.*,ci.customer_name,ir.current_collector_real_name,ir.assist_collector_real_name from plc_call_no_answer_record ar " +
            "LEFT JOIN plc_case_info_record ir on ar.case_number = ir.case_number " +
            "LEFT JOIN plc_case_info ci ON ar.case_number = ci.case_number " +
            "WHERE 1=1 AND ar.recall_status=0 AND " +
            "if(:#{#request.caseNumber} = '' or :#{#request.caseNumber} is null ,1=1, ar.case_number=:#{#request.caseNumber}) and " +
            "if(:#{#request.uid} = '' or :#{#request.uid} is null ,1=1, ar.uid=:#{#request.uid}) and " +
            "if(:#{#request.customerName} = '' or :#{#request.customerName} is null ,1=1, ci.customer_name like :#{#request.customerName}% ) and " +
            "if(:#{#request.idNo} = '' or :#{#request.idNo} is null ,1=1, ci.id_card=:#{#request.idNo}) and " +
            "if(:#{#request.ani} = '' or :#{#request.ani} is null ,1=1, ar.ani=:#{#request.ani}) and " +
            "if(:#{#request.callTimeStart} = '' or :#{#request.callTimeStart} is null ,1=1, ar.call_time>=:#{#request.callTimeStart}) and " +
            "if(:#{#request.callTimeEnd} = '' or :#{#request.callTimeEnd} is null ,1=1, ar.call_time<=:#{#request.callTimeEnd}) and " +
            "if(:caseNumberListString = '' or :caseNumberListString is null ,1=1, ar.case_number in :caseNumberList) " +
            "order by ar.call_time desc",
            countQuery = "select count(*) from plc_call_no_answer_record ar LEFT JOIN plc_case_info_record ir on ar.case_number = ir.case_number " +
                    "LEFT JOIN  plc_case_info ci ON ar.case_number = ci.case_number " +
                    "WHERE 1=1 AND ar.recall_status=0 AND " +
                    "if(:#{#request.caseNumber} = '' or :#{#request.caseNumber} is null ,1=1, ar.case_number=:#{#request.caseNumber}) and " +
                    "if(:#{#request.uid} = '' or :#{#request.uid} is null ,1=1, ar.uid=:#{#request.uid}) and " +
                    "if(:#{#request.customerName} = '' or :#{#request.customerName} is null ,1=1, ci.customer_name=:#{#request.customerName}) and " +
                    "if(:#{#request.idNo} = '' or :#{#request.idNo} is null ,1=1, ci.id_card=:#{#request.idNo}) and " +
                    "if(:#{#request.ani} = '' or :#{#request.ani} is null ,1=1, ar.ani=:#{#request.ani}) and " +
                    "if(:#{#request.callTimeStart} = '' or :#{#request.callTimeStart} is null ,1=1, ar.call_time>=:#{#request.callTimeStart}) and " +
                    "if(:#{#request.callTimeEnd} = '' or :#{#request.callTimeEnd} is null ,1=1, ar.call_time<=:#{#request.callTimeEnd}) and " +
                    "if(:caseNumberListString = '' or :caseNumberListString is null ,1=1, ar.case_number in :caseNumberList) " +
                    "order by ar.call_time desc",
            nativeQuery = true)
    Page<PlcCallNoAnswerRecordExt> selectNoAnswerListByPage(@Param("request") CallRecordListRequest request, @Param("caseNumberListString") String caseNumberListString,@Param("caseNumberList") List<String> caseNumberList, Pageable pageable);



    @Query(value = "select ar.*,'' as customer_name,''  as current_collector_real_name,''  as assist_collector_real_name " +
            "from plc_call_no_answer_record ar " +
            "WHERE 1=1 AND ar.recall_status=0 AND " +
            " ar.call_time>=:#{#request.callTimeStart} and " +
            " ar.call_time<=:#{#request.callTimeEnd} and " +
            "if(:#{#request.uid} = '' or :#{#request.uid} is null ,1=1, ar.uid=:#{#request.uid}) and " +
            "if(:#{#request.ani} = '' or :#{#request.ani} is null ,1=1, ar.ani=:#{#request.ani}) and " +

            "if(:#{#request.sceneCode} = '' or :#{#request.sceneCode} is null ,1=1, ar.business_code=:#{#request.sceneCode}) and " +

            "if(:queryCaseNumber = '' or :queryCaseNumber is null ,1=1, ar.case_number in :caseNumberList) AND " +
            "if(:queryUserId = '' or :queryUserId is null ,1=1, ar.responsible_id in :userIdList) " +

            "order by ar.call_time desc",
            countQuery = "select count(*) from plc_call_no_answer_record ar LEFT JOIN plc_case_info_record ir on ar.case_number = ir.case_number " +
                    "WHERE 1=1 AND ar.recall_status=0 AND " +
                    " ar.call_time>=:#{#request.callTimeStart} and " +
                    " ar.call_time<=:#{#request.callTimeEnd} and " +
                    "if(:#{#request.uid} = '' or :#{#request.uid} is null ,1=1, ar.uid=:#{#request.uid}) and " +
                    "if(:#{#request.ani} = '' or :#{#request.ani} is null ,1=1, ar.ani=:#{#request.ani}) and " +
                    "if(:#{#request.sceneCode} = '' or :#{#request.sceneCode} is null ,1=1, ar.business_code=:#{#request.sceneCode}) and " +
                    "if(:queryCaseNumber = '' or :queryCaseNumber is null ,1=1, ar.case_number in :caseNumberList) and " +
                    "if(:queryUserId = '' or :queryUserId is null ,1=1, ar.responsible_id in :userIdList) " +
                    "order by ar.call_time desc",
            nativeQuery = true)
    Page<PlcCallNoAnswerRecordExt> selectNoAnswerListByPageNew(@Param("request") CallRecordListRequest request, @Param("queryCaseNumber") String queryCaseNumber,@Param("caseNumberList") List<String> caseNumberList, Pageable pageable,@Param("queryUserId") String queryUserId,@Param("userIdList") List<Long> userIdList);
}
