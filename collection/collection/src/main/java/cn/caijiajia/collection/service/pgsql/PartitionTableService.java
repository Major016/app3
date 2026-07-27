package cn.caijiajia.collection.service.pgsql;


import cn.caijiajia.collection.pgsql.mapper.PartitionTableRecord;
import cn.caijiajia.collection.pgsql.mapper.PartitionTableRecordMapper;
import cn.caijiajia.collection.pgsql.mapper.PartitionTableServiceMapper;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * The type Partition table service.
 */
@Slf4j
@Service
public class PartitionTableService {



    @Autowired
    private PartitionTableRecordMapper partitionTableRecordMapper;

    @Autowired
    private PartitionTableServiceMapper partitionTableServiceMapper;


    /**
     * Gets partition param.
     *
     * @param currentTime    currentTime
     * @param isInit         如果是初始化,就使用当前时间的上一周/月使用的分区表进行初始化
     * @param partitionLevel 类型
     * @return partition param
     */
    public static Map<String, Object> getPartitionParam(long currentTime, boolean isInit, PartitionLevelEnum partitionLevel) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat dayFormat = new SimpleDateFormat("yyyy-MM-dd");

        Date currentDate = new Date(currentTime);
        Map<String, Object> initParam = new HashMap<>();
        long from;
        long to;
        switch (partitionLevel) {
            case WEEK:
                if (isInit) {
                    from = Integer.MIN_VALUE;
                    to = PgDateUtil.getWeekBegin(currentDate);
                } else {
                    from = PgDateUtil.getWeekBegin(currentDate);
                    to = PgDateUtil.getWeekBegin(currentDate, 1);
                }
                break;
            case MONTH:
                if (isInit) {
                    from = Integer.MIN_VALUE;
                    to = PgDateUtil.getMonthBegin(currentDate);
                } else {
                    from = PgDateUtil.getMonthBegin(currentDate);
                    to = PgDateUtil.getMonthBegin(currentDate, 1);
                }
                break;
            default:
                throw new CjjServerException(1111,"请指定分区级别");
        }
        initParam.put("from", from);
        initParam.put("to", to);
        initParam.put("toName", isInit ? 0 : to);
        initParam.put("fromTime", format.format(new Date(from)));
        initParam.put("toTime", format.format(new Date(to)));
        initParam.put("fromTimeDay", dayFormat.format(new Date(from)));
        initParam.put("toTimeDay", dayFormat.format(new Date(to)));
        return initParam;
    }

    /**
     * Init partition tables range for week.
     *
     * @param currDate the curr date
     */
    public void initPartitionTablesRangeForWeek(Date currDate) {
        //这里同步接下来三周的表数据信息
        for (int i = 0; i <= 2; i++) { //0为当前周正在使用的分区表
            Long time = PgDateUtil.getWeekBegin(currDate, i);
            createRangePartitionTablesForWeek(time, false);
        }

    }

    private void createRangePartitionTablesForWeek(long time, boolean isInit) {
        //t_pc_chatroom_message_
        createRangePartitionTablesForWeekByChatRoomMessage(time, isInit);
        //t_pc_friend_message_
        createRangePartitionTablesForWeekByFriendMessage(time, isInit);
    }



    private void createRangePartitionTablesForWeekByChatRoomMessage(long time, boolean isInit) {
        Map<String, Object> param = getPartitionParam(time, isInit, PartitionLevelEnum.WEEK);
        String tableNamePre = "t_pc_chatroom_message_"+param.get("toName");
        log.info("tableNamePre="+tableNamePre);
        if (tableHasCreated(tableNamePre)) {//
            log.info("尝试按周进行分表,发现分表已存在 toName:{} time:{} isInit:{}", param.get("toName"), time, isInit);
            return;
        }
        log.info("开始按周进行分表 toName:{} time:{} isInit:{}", param.get("toName"), time, isInit);
        PartitionTableRecord record = getPartitionTableRecord("", tableNamePre, PartitionTableRecord.TypeEnum.BY_RANGE);

        record.setExtra(JSONObject.toJSONString(param));
        try {
            partitionTableServiceMapper.createRangePartitionTablesForWeekByChatRoomMessage(param);
            createPartitionTableRecord(record);
        } catch (Exception e) {
            log.error("按周创建分区表,分区表创建失败" + e.getMessage(), e);
            record.setSuccess(false);
            record.setRemark("按周创建分区表,分区表创建失败" + e.getMessage());
            createPartitionTableRecord(record);
            if (isInit) {
                log.error("按周初始化分区表失败,强行退出");
            }
        }
    }


    private void createRangePartitionTablesForWeekByFriendMessage(long time, boolean isInit) {
        Map<String, Object> param = getPartitionParam(time, isInit, PartitionLevelEnum.WEEK);
        String tableNamePre = "t_pc_friend_message_"+param.get("toName");
        log.info("tableNamePre="+tableNamePre);
        if (tableHasCreated(tableNamePre)) {//
            log.info("尝试按周进行分表,发现分表已存在 toName:{} time:{} isInit:{}", param.get("toName"), time, isInit);
            return;
        }
        log.info("开始按周进行分表 toName:{} time:{} isInit:{}", param.get("toName"), time, isInit);
        PartitionTableRecord record = getPartitionTableRecord("", tableNamePre, PartitionTableRecord.TypeEnum.BY_RANGE);

        record.setExtra(JSONObject.toJSONString(param));
        try {
            partitionTableServiceMapper.createRangePartitionTablesForWeekByFriendMessage(param);
            createPartitionTableRecord(record);
        } catch (Exception e) {
            log.error("按周创建分区表,分区表创建失败" + e.getMessage(), e);
            record.setSuccess(false);
            record.setRemark("按周创建分区表,分区表创建失败" + e.getMessage());
            createPartitionTableRecord(record);
            if (isInit) {
                log.error("按周初始化分区表失败,强行退出");
            }
        }
    }


    /**
     * Init partition tables range for month.
     *
     * @param currDate the curr date
     */
    public void initPartitionTablesRangeForMonth(Date currDate) {
        //这里同步接下来四周的表数据信息
        for (int i = 0; i <= 2; i++) { //0为当前月
            //这里同步接下来2个月
            Long time = PgDateUtil.getMonthBegin(currDate, i);
            createRangePartitionTablesForMonth(time, false);
        }

    }

    private void createRangePartitionTablesForMonth(long time, boolean isInit) {
        //t_pc_allot_record_
        createRangePartitionTablesForMonthByAllotRecord(time, isInit);
        //t_pc_sensitive_operate_
        createRangePartitionTablesForMonthBySensitiveOperate(time, isInit);
        //t_pc_call_recording_
        createRangePartitionTablesForMonthByCallRecording(time, isInit);
        //t_pc_phone_msg_
        createRangePartitionTablesForMonthByPhoneMsg(time, isInit);
        //t_pc_account_dialogue_statistic_
        createRangePartitionTablesForMonthByAccountDiaStat(time, isInit);
        //t_pc_wechat_dialogue_statistic_
        createRangePartitionTablesForMonthByWechatDiaStat(time, isInit);
        //t_pc_sms_send_log_
        createRangePartitionTablesForMonthBySmsSendLog(time, isInit);


    }

    private void createRangePartitionTablesForMonthBySmsSendLog(long time, boolean isInit){
        Map<String, Object> params = getPartitionParam(time, isInit, PartitionLevelEnum.MONTH);
        String tabNamePre = "t_pc_sms_send_log_"+ params.get("toName");
        log.info("tabNamePre="+tabNamePre);
        if (tableHasCreated(tabNamePre )) {
            log.info("尝试按月进行分表,发现分表已存在 toName:{} time:{} isInit:{}", tabNamePre, time, isInit);
            return;
        }
        log.info("开始按月进行分表 toName:{} time:{} isInit:{}", tabNamePre, time, isInit);
        PartitionTableRecord record = getPartitionTableRecord("", tabNamePre, PartitionTableRecord.TypeEnum.BY_RANGE);
        record.setExtra(JSONObject.toJSONString(params));
        try {
            partitionTableServiceMapper.createRangePartitionTablesForMonthBySmsSendLog(params);
            createPartitionTableRecord(record);
        } catch (Exception e) {
            log.error("按月创建分区表,分区表创建失败" + e.getMessage(), e);
            record.setSuccess(false);
            record.setRemark("按月创建分区表,分区表创建失败");
            createPartitionTableRecord(record);
            if (isInit) {
                log.error("按月初始化分区表失败,强行退出");
            }
        }
    }


    private void createRangePartitionTablesForMonthByWechatDiaStat(long time, boolean isInit){
        Map<String, Object> params = getPartitionParam(time, isInit, PartitionLevelEnum.MONTH);
        String tabNamePre = "t_pc_wechat_dialogue_statistic_"+ params.get("toName");
        log.info("tabNamePre="+tabNamePre);
        if (tableHasCreated(tabNamePre )) {
            log.info("尝试按月进行分表,发现分表已存在 toName:{} time:{} isInit:{}", tabNamePre, time, isInit);
            return;
        }
        log.info("开始按月进行分表 toName:{} time:{} isInit:{}", tabNamePre, time, isInit);
        PartitionTableRecord record = getPartitionTableRecord("", tabNamePre, PartitionTableRecord.TypeEnum.BY_RANGE);
        record.setExtra(JSONObject.toJSONString(params));
        try {
            partitionTableServiceMapper.createRangePartitionTablesForMonthByWechatDiaStat(params);
            createPartitionTableRecord(record);
        } catch (Exception e) {
            log.error("按月创建分区表,分区表创建失败" + e.getMessage(), e);
            record.setSuccess(false);
            record.setRemark("按月创建分区表,分区表创建失败");
            createPartitionTableRecord(record);
            if (isInit) {
                log.error("按月初始化分区表失败,强行退出");
            }
        }
    }

    private void createRangePartitionTablesForMonthByAccountDiaStat(long time, boolean isInit){
        Map<String, Object> params = getPartitionParam(time, isInit, PartitionLevelEnum.MONTH);
        String tabNamePre = "t_pc_account_dialogue_statistic_"+ params.get("toName");
        log.info("tabNamePre="+tabNamePre);
        if (tableHasCreated(tabNamePre )) {
            log.info("尝试按月进行分表,发现分表已存在 toName:{} time:{} isInit:{}", tabNamePre, time, isInit);
            return;
        }
        log.info("开始按月进行分表 toName:{} time:{} isInit:{}", tabNamePre, time, isInit);
        PartitionTableRecord record = getPartitionTableRecord("", tabNamePre, PartitionTableRecord.TypeEnum.BY_RANGE);
        record.setExtra(JSONObject.toJSONString(params));
        try {
            partitionTableServiceMapper.createRangePartitionTablesForMonthByAccountDiaStat(params);
            createPartitionTableRecord(record);
        } catch (Exception e) {
            log.error("按月创建分区表,分区表创建失败" + e.getMessage(), e);
            record.setSuccess(false);
            record.setRemark("按月创建分区表,分区表创建失败");
            createPartitionTableRecord(record);
            if (isInit) {
                log.error("按月初始化分区表失败,强行退出");
            }
        }
    }


    private void createRangePartitionTablesForMonthByPhoneMsg(long time, boolean isInit){
        Map<String, Object> params = getPartitionParam(time, isInit, PartitionLevelEnum.MONTH);
        String tabNamePre = "t_pc_phone_msg_"+ params.get("toName");
        log.info("tabNamePre="+tabNamePre);
        if (tableHasCreated(tabNamePre )) {
            log.info("尝试按月进行分表,发现分表已存在 toName:{} time:{} isInit:{}", tabNamePre, time, isInit);
            return;
        }
        log.info("开始按月进行分表 toName:{} time:{} isInit:{}", tabNamePre, time, isInit);
        PartitionTableRecord record = getPartitionTableRecord("", tabNamePre, PartitionTableRecord.TypeEnum.BY_RANGE);
        record.setExtra(JSONObject.toJSONString(params));
        try {
            partitionTableServiceMapper.createRangePartitionTablesForMonthByPhoneMsg(params);
            createPartitionTableRecord(record);
        } catch (Exception e) {
            log.error("按月创建分区表,分区表创建失败" + e.getMessage(), e);
            record.setSuccess(false);
            record.setRemark("按月创建分区表,分区表创建失败");
            createPartitionTableRecord(record);
            if (isInit) {
                log.error("按月初始化分区表失败,强行退出");
            }
        }
    }

    private void createRangePartitionTablesForMonthByCallRecording(long time, boolean isInit){
        Map<String, Object> params = getPartitionParam(time, isInit, PartitionLevelEnum.MONTH);
        String tabNamePre = "t_pc_call_recording_"+ params.get("toName");
        log.info("tabNamePre="+tabNamePre);
        if (tableHasCreated(tabNamePre )) {
            log.info("尝试按月进行分表,发现分表已存在 toName:{} time:{} isInit:{}", tabNamePre, time, isInit);
            return;
        }
        log.info("开始按月进行分表 toName:{} time:{} isInit:{}", tabNamePre, time, isInit);
        PartitionTableRecord record = getPartitionTableRecord("", tabNamePre, PartitionTableRecord.TypeEnum.BY_RANGE);
        record.setExtra(JSONObject.toJSONString(params));
        try {
            partitionTableServiceMapper.createRangePartitionTablesForMonthByCallRecording(params);
            createPartitionTableRecord(record);
        } catch (Exception e) {
            log.error("按月创建分区表,分区表创建失败" + e.getMessage(), e);
            record.setSuccess(false);
            record.setRemark("按月创建分区表,分区表创建失败");
            createPartitionTableRecord(record);
            if (isInit) {
                log.error("按月初始化分区表失败,强行退出");
            }
        }
    }


    private void createRangePartitionTablesForMonthBySensitiveOperate(long time, boolean isInit){
        Map<String, Object> params = getPartitionParam(time, isInit, PartitionLevelEnum.MONTH);
        String tabNamePre = "t_pc_sensitive_operate_"+ params.get("toName");
        log.info("tabNamePre="+tabNamePre);
        if (tableHasCreated(tabNamePre )) {
            log.info("尝试按月进行分表,发现分表已存在 toName:{} time:{} isInit:{}", tabNamePre, time, isInit);
            return;
        }
        log.info("开始按月进行分表 toName:{} time:{} isInit:{}", tabNamePre, time, isInit);
        PartitionTableRecord record = getPartitionTableRecord("", tabNamePre, PartitionTableRecord.TypeEnum.BY_RANGE);
        record.setExtra(JSONObject.toJSONString(params));
        try {
            partitionTableServiceMapper.createRangePartitionTablesForMonthBySensitiveOperate(params);
            createPartitionTableRecord(record);
        } catch (Exception e) {
            log.error("按月创建分区表,分区表创建失败" + e.getMessage(), e);
            record.setSuccess(false);
            record.setRemark("按月创建分区表,分区表创建失败");
            createPartitionTableRecord(record);
            if (isInit) {
                log.error("按月初始化分区表失败,强行退出");
            }
        }
    }


    private void createRangePartitionTablesForMonthByAllotRecord(long time, boolean isInit){
        Map<String, Object> params = getPartitionParam(time, isInit, PartitionLevelEnum.MONTH);
        String tabNamePre = "t_pc_allot_record_"+ params.get("toName");
        log.info("tabNamePre="+tabNamePre);
        if (tableHasCreated(tabNamePre )) {
            log.info("尝试按月进行分表,发现分表已存在 toName:{} time:{} isInit:{}", tabNamePre, time, isInit);
            return;
        }
        log.info("开始按月进行分表 toName:{} time:{} isInit:{}", tabNamePre, time, isInit);
        PartitionTableRecord record = getPartitionTableRecord("", tabNamePre, PartitionTableRecord.TypeEnum.BY_RANGE);
        record.setExtra(JSONObject.toJSONString(params));
        try {
            partitionTableServiceMapper.createRangePartitionTablesForMonthByAllotRecord(params);
            createPartitionTableRecord(record);
        } catch (Exception e) {
            log.error("按月创建分区表,分区表创建失败" + e.getMessage(), e);
            record.setSuccess(false);
            record.setRemark("按月创建分区表,分区表创建失败");
            createPartitionTableRecord(record);
            if (isInit) {
                log.error("按月初始化分区表失败,强行退出");
            }
        }
    }

//=================================================================================================== 下面的创建租户的时候就需要同步创建表结构

    //好友和群聊,群成员表按租户分表，1个租户1张表

    /**
     * 微信好友表 按照租户分表
     * <p>
     * 微信群表 按照租户分表
     * <p>
     * 微信群成员分表 按照租户分表
     * <p>
     * 手机短信 按照租户分表?
     * <p>
     * 通话录音 按照租户分表
     * <p>
     * 敏感通知(邮件短信)日志记录表 按租户分
     * <p>
     * t_pc_stat_account_answer_daily 按照租户分表
     * <p>
     * t_pc_stat_kefu_reception 按照租户分表
     * <p>
     * t_pc_stat_wechat_answer_daily 按照租户分表
     *
     * @param tenantId   the tenant id
     * @param forAgentId the for agent id
     */
    public void initPartitionTablesByTenantId(String tenantId, Long forAgentId) { //根据租户分表

        try {
            String tableName = "t_pc_wechat_friend_" + forAgentId;
            boolean hasCreated = tableHasCreated(tableName);
            if (!hasCreated) {
                createTenantPartitionTables(tenantId, forAgentId);
            }
        } catch (Exception e) {
            //记录分表日志
            log.error("租户分区表创建失败,失败原因" + e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    private void createTenantPartitionTables(String tenantId, Long forAgentId) {
        PartitionTableRecord record = getPartitionTableRecord(tenantId, "创建租户分区表", PartitionTableRecord.TypeEnum.BY_TENANT);

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("forAgentId", forAgentId);
            params.put("tenantId", tenantId);
//            primarySqlSession.update("partitionTableByTenantId", params);
            partitionTableServiceMapper.partitionTableByTenantId(params);
        } catch (Exception e) {
            record.setSuccess(false);
            record.setRemark("创建租户分区表失败,失败原因:" + e.getMessage());
            createPartitionTableRecord(record);
            throw new RuntimeException(e);
        }
        createPartitionTableRecord(record);
    }

    private boolean tableHasCreated(String tableName) {
//        boolean hasCreated = primarySqlSession.selectOne("partitionTableHasCreated", tableName); //判断其中一个表是否已创建,已创建则默认所有的都已经创建了
        Map<String, Object> params = new HashMap<>();
        params.put("tableName", tableName);
        int num = partitionTableServiceMapper.partitionTableHasCreated(params);
        log.info("tableHasCreated:{},status:{}",tableName,num);
        return num>0;
    }


    private PartitionTableRecord getPartitionTableRecord(String tenantId, String remark, PartitionTableRecord.TypeEnum typeEnum) {
        PartitionTableRecord record = new PartitionTableRecord();
        record.setId(IdUtil.fastSimpleUUID());
        record.setCreateBy("System");
        record.setCreateDate(new Date());
        record.setTenantId(tenantId);
        record.setType(1);
        record.setSuccess(true);
        record.setRemark(remark);
        return record;
    }

    private void createPartitionTableRecord(PartitionTableRecord partitionTableRecord) {
        try {
            if (partitionTableRecord.getRemark() != null && partitionTableRecord.getRemark().length() > 2000) {
                partitionTableRecord.setRemark(partitionTableRecord.getRemark().substring(0, 2000));
            }
            partitionTableRecord.setId(IdUtil.fastSimpleUUID());
            partitionTableRecordMapper.insertPartitionTableRecord(partitionTableRecord);
        } catch (Exception e) {
            log.error("插入分区表日志信息失败,失败原因:" + e.getMessage() + "       日志内容" + JSONObject.toJSONString(partitionTableRecord));
        }
    }

    /**
     * The entry point of application.
     *
     * @param args the input arguments
     */
    public static void main(String[] args) {
        System.out.println(getPartitionParam(System.currentTimeMillis(),true,PartitionLevelEnum.MONTH));
        System.out.println(getPartitionParam(System.currentTimeMillis(),true,PartitionLevelEnum.WEEK));

    }

    /**
     * The enum Partition level enum.
     */
    public enum PartitionLevelEnum {
        /**
         * Week partition level enum.
         */
        WEEK,
        /**
         * Month partition level enum.
         */
        MONTH
    }
}