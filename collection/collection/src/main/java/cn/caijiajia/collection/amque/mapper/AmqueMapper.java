package cn.caijiajia.collection.amque.mapper;

import cn.caijiajia.collection.bo.alert.daily.report.ColReportTask;
import cn.caijiajia.collection.bo.alert.daily.report.ColReportUser;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 *
 * @author changyong
 * @date 2020/3/30 | 3:30 PM
 *
 * @Description: 
 */
public interface AmqueMapper {

    List<ColReportTask> selectTask(@Param("date") int date);

    List<ColReportUser> selectUser(@Param("date") int date);

    /**
     * 获取 amq委外案件收回日期
     * amq委外案件批次手别
     * amq委外案件归属机构名称
     * @param uid
     * @return
     */
    @Select({"select\n" +
            "DATE_FORMAT(case when a.out_assign_end_date is null then c.end_date else out_assign_end_date end, '%Y-%m-%d') as out_end_dte_amq\n" +
            ",c.batch_count as out_hnd_cnt_amq -- 批次手别\n" +
            ",d.unit_name as out_unt_nam_amq -- 委外机构名称\n" +
            "from t_customer a\n" +
            "inner join\n" +
            "t_customer_info_ext b\n" +
            "on a.id = b.cust_id\n" +
            "left join t_out_source_batch c\n" +
            "on a.out_assign_code = c.batch_code\n" +
            "left join t_collection_unit d\n" +
            "on c.unit_id = d.id\n" +
            "where b.uid= #{uid}\n" +
            "limit 1 "})
    Map<String,Object> getAmqOutCaseInfo(@Param("uid") String uid);
}
