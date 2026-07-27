package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.common.bo.MsgNoticePushBo;
import cn.fintecher.fplms.entity.domain.MsgNoticePush;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public interface MsgNoticePushRepository extends JpaRepository<MsgNoticePush, Long>, QuerydslPredicateExecutor<MsgNoticePush> {



    @Query(value="select user_id as userId,case_number as caseNumber,msg_name as msgName,max(msg_id) mid from plc_msg_notice_push " +
            "where notice_time>DATE_FORMAT(NOW(), '%Y-%m-%d 08:00:00') and push_status='NOT_PUSHED'" +
            " and notice_time <=?1 group by user_id,case_number,msg_name  order by notice_time desc ",nativeQuery = true)
    List<Object[]> getMaxMsgIdList(Date noticeTime);


    @Query(value="select user_id as userId,case_number as caseNumber,msg_name as msgName,max(msg_id) mid from plc_msg_notice_push " +
            "where notice_time>DATE_FORMAT(NOW(), '%Y-%m-%d 08:00:00') and push_status='NOT_PUSHED'" +
            " and notice_time <=?1 and user_id=?2 group by user_id,case_number,msg_name  order by notice_time desc ",nativeQuery = true)
    List<Object[]> getMaxMsgIdByUserIdList(Date noticeTime,Long userId);



    @Transactional
    @Modifying
    @Query(value = "update plc_msg_notice_push  set push_status='PUSHED' where id in ?1", nativeQuery = true)
    void updatePushInfoById(List<Long> ids);


    @Query(value = "select id from  plc_msg_notice_push   where user_id=?1 and case_number=?2 and msg_name=?3 and push_status='NOT_PUSHED'  and msg_id<=?4 and notice_time<=?5 order by msg_id desc  limit 200", nativeQuery = true)
    List<Long> getPushInfoByuserId(Long userId,String caseNumber,String msgName,Long id,Date noticeTime);
}
