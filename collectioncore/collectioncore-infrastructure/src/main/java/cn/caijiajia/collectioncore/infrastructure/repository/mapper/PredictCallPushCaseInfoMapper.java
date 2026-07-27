package cn.caijiajia.collectioncore.infrastructure.repository.mapper;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallPushCaseInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

public interface PredictCallPushCaseInfoMapper extends BaseMapper<PredictCallPushCaseInfo> {


    @Insert({
            "<script>" +
                    "insert ignore predict_call_push_case_info " +
                    "(customer_no,uid,rule_code,contact_type,phone,cont_id,strategy_code,strategy_name,round_number,push_time,status,fail_msg,batch_no,sort_number,biz_serial,created_at,updated_at,city,active_flag) values " +
                    "<foreach collection='list' index='index' item='item' separator=','>" +
                    "(#{item.customerNo},#{item.uid},#{item.ruleCode},#{item.contactType},#{item.phone},#{item.contId},#{item.strategyCode},#{item.strategyName},#{item.roundNumber},#{item.pushTime},#{item.status},#{item.failMsg},#{item.batchNo},#{item.sortNumber},#{item.bizSerial},#{item.createdAt},#{item.updatedAt},#{item.city},#{item.activeFlag})" +
                    " </foreach>" +
                    "</script>"
    })
    int saveAllIgnore(List<PredictCallPushCaseInfo> pushCaseInfos);

    @Select("select count(distinct uid) from predict_call_push_case_info where batch_no=#{batchNo}")
    long countCase(@Param("batchNo") String batchNo);

    @Select("select max(push_time) from predict_call_push_case_info where created_at>=current_date and batch_no=#{batchNo} and `status`=#{status} order by batch_no desc")
    Date selectCurrentDateMaxPushTime(@Param("batchNo") String batchNo,@Param("status") String status);
}
