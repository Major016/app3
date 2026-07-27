package cn.caijiajia.collection.domain;

import java.util.Date;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
 
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
 
/**
 * sftp自动清理批次表(SftpCleanBatch)实体类
 *
 * @author makejava
 * @since 2020-06-17 16:53:55
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "sftp_clean_batch")
public class SftpCleanBatch implements Serializable {
 
    /**
    * 自动编号
    */
    @Id     
    @Column(name = "id")
    private Long id;
     
    /**
    * 地址
    */
    @Column(name = "host")
    private String host;
     
    /**
    * 用户名
    */
    @Column(name = "username")
    private String username;
     
    /**
    * 端口
    */
    @Column(name = "port")
    private Integer port;
     
    /**
    * 路径
    */
    @Column(name = "path")
    private String path;

    /**
     * 逾期时间间隔
     */
    @Column(name = "days")
    private Integer days;

    /**
    * 状态
    */
    @Column(name = "status")
    private String status;
     
    /**
    * 创建者
    */
    @Column(name = "created_by")
    private String createdBy;
     
    /**
    * 修改者
    */
    @Column(name = "updated_by")
    private String updatedBy;
     
    /**
    * 创建时间
    */
    @Column(name = "created_at")
    private Date createdAt;
     
    /**
    * 修改时间
    */
    @Column(name = "updated_at")
    private Date updatedAt;
     
 
}