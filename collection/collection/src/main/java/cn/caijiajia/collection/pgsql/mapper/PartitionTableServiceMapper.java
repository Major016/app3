package cn.caijiajia.collection.pgsql.mapper;

import java.util.Map;

/**
 * The interface Partition table service mapper.
 */
public interface PartitionTableServiceMapper {

    /**
     * Create range partition tables for week.
     *
     * @param map the map
     */
    public void createRangePartitionTablesForWeekByChatRoomMessage(Map<String,Object> map);

    /**
     * Create range partition tables for week.
     *
     * @param map the map
     */
    public void createRangePartitionTablesForWeekByFriendMessage(Map<String,Object> map);


    /**
     * Create range partition tables for month.
     *
     * @param map the map
     */
    public void createRangePartitionTablesForMonth(Map<String,Object> map);

    /**
     * Create range partition tables for month.
     *
     * @param map the map
     */
    public void createRangePartitionTablesForMonthByAllotRecord(Map<String,Object> map);

    /**
     * Create range partition tables for month.
     *
     * @param map the map
     */
    public void createRangePartitionTablesForMonthBySensitiveOperate(Map<String,Object> map);

    /**
     * Create range partition tables for month.
     *
     * @param map the map
     */
    public void createRangePartitionTablesForMonthByCallRecording(Map<String,Object> map);



    /**
     * Create range partition tables for month.
     *
     * @param map the map
     */
    public void createRangePartitionTablesForMonthByPhoneMsg(Map<String,Object> map);

    /**
     * Create range partition tables for month.
     *
     * @param map the map
     */
    public void createRangePartitionTablesForMonthByAccountDiaStat(Map<String,Object> map);


    /**
     * Create range partition tables for month.
     *
     * @param map the map
     */
    public void createRangePartitionTablesForMonthByWechatDiaStat(Map<String,Object> map);



    /**
     * Create range partition tables for month.
     *
     * @param map the map
     */
    public void createRangePartitionTablesForMonthBySmsSendLog(Map<String,Object> map);

    /**
     * Partition table has created boolean.
     *
     * @param map the map
     * @return the boolean
     */
    public int partitionTableHasCreated(Map<String,Object> map);


    /**
     * Partition table by tenant id int.
     *
     * @param map the map
     * @return the int
     */
    public int partitionTableByTenantId(Map<String,Object> map);
}
