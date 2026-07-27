package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/10/25 16:32
 */
@Data
public class UserMonitorRequest {

    /*
     * 职场
     */
    private List<String> jobMarket;

    /*
     * 组织机构
     */
    private List<Long> departmentId;

    /*
     * 姓名
     */
    private String realName;

    /*
     * 用户ID
     */
    private Long userId;
    /*
     * 页码
     */
    private int pageNo;
    /*
     * 每页条数
     */
    private int pageSize;
}
