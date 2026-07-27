package cn.caijiajia.collectionchannel.infrastructure.dao;

import cn.caijiajia.collectionchannel.infrastructure.mapper.AdsAppCollectPushSessionPressingKeyDaySummaryDfMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultType;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * The interface Ads app collect push session pressing key day summary df dao.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /3/28
 */
@Repository
public interface AdsAppCollectPushSessionPressingKeyDaySummaryDfDAO extends AdsAppCollectPushSessionPressingKeyDaySummaryDfMapper {

    /**
     * Query month list.
     *
     * @param uid the uid
     * @return the list
     */
    @Select({
            "select concat(session_year,'-',session_month) as month\n" +
                    "from collectionchannel.ads_app_collect_push_session_pressing_key_day_summary_df\n" +
                    "where uid = #{uid,jdbcType=VARCHAR} \n" +
                    "group by session_year,session_month\n" +
                    "order by session_year desc,session_month desc"
    }
    )
    List<String> queryMonth(@Param("uid") String uid);

    /**
     * Query pressing key month summary list.
     *
     * @param uid the uid
     * @return the list
     */
    @Select({
            "select concat(session_year,'-',session_month) as month,pressing_key,sum(pressing_count) as pressing_count\n" +
                    "from collectionchannel.ads_app_collect_push_session_pressing_key_day_summary_df\n" +
                    "where uid = #{uid,jdbcType=VARCHAR} \n" +
                    "group by session_year,session_month,pressing_key\n" +
                    "order by session_year desc,session_month desc,pressing_count desc,pressing_key"
    })
    List<Map<String,Object>> queryPressingKeyMonthSummary(@Param("uid") String uid);

    /**
     * Query pressing tool month summary list.
     *
     * @param uid the uid
     * @return the list
     */
    @Select({
            "select concat(session_year,'-',session_month,'-',pressing_tool) as pressing_tool_key,pressing_tool,pressing_key,sum(pressing_count) as pressing_count\n" +
                    "from collectionchannel.ads_app_collect_push_session_pressing_key_day_summary_df\n" +
                    "where uid = #{uid,jdbcType=VARCHAR} \n" +
                    "group by session_year,session_month,pressing_tool,pressing_key\n" +
                    "order by session_year desc,session_month desc,pressing_tool,pressing_count desc,pressing_key"
    })
    List<Map<String,Object>> queryPressingToolMonthSummary(@Param("uid") String uid);


    /**
     * Query pressing tool day summary list.
     *
     * @param uid           the uid
     * @param session_year  the session year
     * @param session_month the session month
     * @param pressing_tool the pressing tool
     * @return the list
     */
    @Select({
            "select session_day,pressing_key,sum(pressing_count) as pressing_count\n" +
                    "from collectionchannel.ads_app_collect_push_session_pressing_key_day_summary_df\n" +
                    "where uid= #{uid,jdbcType=VARCHAR} \n" +
                    "and session_year= #{session_year,jdbcType=VARCHAR}  \n" +
                    "and session_month= #{session_month,jdbcType=VARCHAR} \n" +
                    "and pressing_tool= #{pressing_tool,jdbcType=VARCHAR} \n" +
                    "group by session_day, pressing_key\n" +
                    "order by session_day desc,pressing_count desc,pressing_key"
    })
    List<Map<String,Object>> queryPressingToolDaySummary(@Param("uid") String uid,
                                                         @Param("session_year") String session_year,
                                                         @Param("session_month") String session_month,
                                                         @Param("pressing_tool") String pressing_tool);


    /**
     * Query pressing time day summary order list list.
     *
     * @param uid           the uid
     * @param session_year  the session year
     * @param session_month the session month
     * @return the list
     */
    @Select({
            "select session_day,pressing_key,sum(pressing_count) as pressing_count\n " +
                    "from collectionchannel.ads_app_collect_push_session_pressing_key_day_summary_df\n " +
                    "where uid= #{uid,jdbcType=VARCHAR} \n" +
                    "and session_year= #{session_year,jdbcType=VARCHAR} \n" +
                    "and session_month= #{session_month,jdbcType=VARCHAR} \n" +
                    "group by session_day,pressing_key\n" +
                    "order by session_day desc,pressing_count desc,pressing_key"
    })
    List<Map<String,Object>> queryPressingTimeDaySummaryOrderList(@Param("uid") String uid,
                                                         @Param("session_year") String session_year,
                                                         @Param("session_month") String session_month);

    /**
     * Query pressing time day summary list.
     *
     * @param uid           the uid
     * @param session_year  the session year
     * @param session_month the session month
     * @return the list
     */
    @Select({
            "select concat(session_day,'-',pressing_key) as pressing_day_key ,session_day,pressing_key,pressing_tool,sum(pressing_count) as pressing_count\n" +
                    "from collectionchannel.ads_app_collect_push_session_pressing_key_day_summary_df\n" +
                    "where uid= #{uid,jdbcType=VARCHAR} \n" +
                    "and session_year= #{session_year,jdbcType=VARCHAR} \n" +
                    "and session_month= #{session_month,jdbcType=VARCHAR} \n" +
                    "group by session_day,pressing_key,pressing_tool"
    })
    List<Map<String,Object>> queryPressingTimeDaySummary(@Param("uid") String uid,
                                                         @Param("session_year") String session_year,
                                                         @Param("session_month") String session_month);
}
