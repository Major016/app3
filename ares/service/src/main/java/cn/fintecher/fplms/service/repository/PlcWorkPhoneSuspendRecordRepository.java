package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcWorkPhoneSuspendRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import java.util.List;


/**
 * 工作手机暂停记录仓库接口。
 * 该接口继承自JpaRepository和QuerydslPredicateExecutor，提供了对PLcWorkPhoneSuspendRecord实体的CRUD操作以及基于Querydsl的条件查询能力。
 * 它是数据访问层的一部分，用于与数据库交互，执行对PLC工作手机暂停记录的查询和存储操作。
 *
 * @param <T> 表示仓库操作的实体类型，这里是PlcWorkPhoneSuspendRecord。
 * @param <ID> 表示实体主键的类型，这里是Long。
 */
public interface PlcWorkPhoneSuspendRecordRepository extends JpaRepository<PlcWorkPhoneSuspendRecord, Long>, QuerydslPredicateExecutor<PlcWorkPhoneSuspendRecord> {

    @Query(value = "select count(1) from    plc_work_phone_suspend_record  where operator_id=?1 and send_time>current_date and test_scene=?2 and    test_type =?3 ", nativeQuery = true)
    int countWpByOperatorIdAndSceneType(Long operatorId,String testScene,String testType);

    @Query(value = "select * from    plc_work_phone_suspend_record  where operator_id=?1 and send_time>current_date and test_scene='TMPLT' and supplier=?2 order by send_time desc ", nativeQuery = true)
    List<PlcWorkPhoneSuspendRecord> getWpByOperatorIdAndTmplt(Long operatorId,String supplier);
}

