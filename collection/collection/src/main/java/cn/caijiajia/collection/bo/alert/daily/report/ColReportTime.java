package cn.caijiajia.collection.bo.alert.daily.report;

import lombok.Data;

import java.util.Date;

/**
 *
 * @author changyong
 * @date 2020/3/30 | 2:23 PM
 *
 * @Description: 
 */
@Data
public class ColReportTime {

    private String type;
    private Date beginDate;
    private Date endDate;
}
