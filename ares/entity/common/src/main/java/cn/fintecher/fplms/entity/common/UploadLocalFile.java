package cn.fintecher.fplms.entity.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @author
 * Created by ChenChang on 2017/12/22.
 */
@Entity
@Data
@Table(name = "plc_upload_local_file")
@org.hibernate.annotations.Table(appliesTo = "plc_upload_local_file",comment = "上传文件表")
public class UploadLocalFile {
    @ApiModelProperty
    @Id
    private Long id;

    @ApiModelProperty("文件名称")
    @Column(columnDefinition = "varchar(100) COMMENT '文件名称'")
    private String fileName;

    @ApiModelProperty("原始文件名")
    @Column(columnDefinition = "varchar(200) COMMENT '原始文件名'")
    private String originalName;

    @ApiModelProperty("扩展名")
    @Column(columnDefinition = "varchar(50) COMMENT '扩展名'")
    private String extensionName;

    @ApiModelProperty("访问地址 相对地址")
    @Column(columnDefinition = "varchar(100) COMMENT '访问地址 相对地址'")
    private String url;

    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime COMMENT '创建时间'")
    private Date timeCreated;

    @ApiModelProperty(value = "修改时间")
    @Column(columnDefinition = "datetime COMMENT '修改时间'")
    private Date timeModified;
}
