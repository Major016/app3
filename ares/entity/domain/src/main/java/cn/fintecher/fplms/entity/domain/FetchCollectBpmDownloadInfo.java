package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;


/**
 * The type Fetch collect bpm download info.
 */
@Entity
@Table(name = "plc_fetch_collect_bpm_download_info")
@org.hibernate.annotations.Table(appliesTo = "plc_fetch_collect_bpm_download_info",comment = "文件下载表")
@Data
public class FetchCollectBpmDownloadInfo implements Serializable {
    private static final long serialVersionUID = -1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(notes = "工单编号")
    @Column(columnDefinition = "varchar(50) comment '申请号'")
    private String bpmNo;

    @ApiModelProperty(notes = "文件名字")
    @Column(columnDefinition = "varchar(50) comment '文件名字'")
    private String fileName;

    @ApiModelProperty(notes = "文件下载id")
    @Column(columnDefinition = "varchar(50) comment '文件名字'")
    private String downloadId;

    @ApiModelProperty(notes = "文件地址")
    @Column(columnDefinition = "varchar(50) comment '文件名字'")
    private String fileUrl;


    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;


}

