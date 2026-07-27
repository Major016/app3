package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import lombok.*;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 测试报告存储表
 * 创建日期：2026/04/01
 * 作者：pf
 */
@Getter
@Setter
@Table(name = "aibot_task_test_report")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AibotTaskTestReport {
    @Id
    private Long id;
    private String createdBy;
    private String updatedBy;
    private Date createdAt;
    private Date updatedAt;
    private String tenant;
    private String taskRecordNo;
    private String testReport;
    private Integer testResult;
    private String aiRobotId;
    private Integer aiRobotVersion;

}