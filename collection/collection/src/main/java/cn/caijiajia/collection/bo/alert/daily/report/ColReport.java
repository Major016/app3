package cn.caijiajia.collection.bo.alert.daily.report;

import lombok.Data;

import java.util.List;

/**
 *
 * @author changyong
 * @date 2020/3/30 | 2:23 PM
 *
 * @Description: 
 */
@Data
public class ColReport {
    private List<String> alertMsgList;
    private List<ColReportTime> collectionReportTimeList;
    private List<ColReportSum> collectionReportSumList;
    private List<ColReportUser> collectionReportUserList;
    private List<ColReportTask> collectionReportTaskList;

}
