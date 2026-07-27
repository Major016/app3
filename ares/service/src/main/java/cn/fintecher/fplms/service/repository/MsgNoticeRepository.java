package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.MsgNotice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MsgNoticeRepository extends JpaRepository<MsgNotice, Long>, QuerydslPredicateExecutor<MsgNotice> {

    /**
     * 消息列表
     *
     * @param userId     userId
     * @param noticeType noticeType
     * @param msgType    msgType
     * @param msgStatus  msgStatus
     * @param pageable   pageable
     * @return Page<MsgNotice>
     */
    @Query(value = "select * \n" +
            "from plc_msg_notice force index(idx_userid_noticetype_msgstatus_isdelete)\n" +
            "where user_id = :userId\n" +
            "  and notice_type = :noticeType\n" +
            "  and if(:msgType = 'ALL' or :msgType = '' or :msgType is null, 1 = 1, msg_type = :msgType)\n" +
            "  and if(:msgStatus = 'ALL' or:msgStatus = '' or :msgStatus is null, 1 = 1, msg_status = :msgStatus)\n" +
            "  and is_delete = 0\n" +
            "order by created_at desc",
            countQuery = "select count(*) " +
                    "from plc_msg_notice force index(idx_userid_noticetype_msgstatus_isdelete)\n" +
                    "where user_id = :userId\n" +
                    "  and notice_type = :noticeType\n" +
                    "  and if(:msgType = 'ALL' or :msgType = '' or :msgType is null, 1 = 1, msg_type = :msgType)\n" +
                    "  and if(:msgStatus = 'ALL' or:msgStatus = '' or :msgStatus is null, 1 = 1, msg_status = :msgStatus)\n" +
                    "  and is_delete = 0\n", nativeQuery = true)
    Page<MsgNotice> queryAllNotice(@Param("userId") Long userId,
                                   @Param("noticeType") String noticeType,
                                   @Param("msgType") String msgType,
                                   @Param("msgStatus") String msgStatus,
                                   Pageable pageable);

}
