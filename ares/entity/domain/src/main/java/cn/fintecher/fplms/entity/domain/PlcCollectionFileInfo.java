package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
* 文件表
* @TableName plc_collection_file_info
*/
@Data
@Entity
@Table( name ="plc_collection_file_info")
@org.hibernate.annotations.Table(appliesTo = "plc_collection_file_info",comment = "文件表")
public class PlcCollectionFileInfo implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
    * 主键
    */
    @ApiModelProperty("主键")
    @Id
    private Long id;
    /**
    * 关联id
    */
    @ApiModelProperty("关联id")
    private Long unionId;
    /**
    * 场景类型
    */
    @ApiModelProperty("场景类型")
    private String category;
    /**
    * 文件名
    */
    @ApiModelProperty("文件名")
    private String fileName;
    /**
    * 文件路径
    */
    @ApiModelProperty("文件路径")
    private String filePath;
    /**
    * OSS桶
    */
    @ApiModelProperty("OSS桶")
    private String bucketName;
    /**
    * 状态 EFFECTIVE : 有效 INVALID：失效
    */
    @ApiModelProperty("状态 1:有效 0:失效")
    private Boolean status;
    /**
    * 文件来源
    */
    @ApiModelProperty("文件来源")
    private String fileSource;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    /**
     * 修改时间
     */
    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
