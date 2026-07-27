package cn.caijiajia.collectioncore.dataintegration.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;
 
/**
 * 数据组合模版表(DataIntegrationTemplate)实体类
 *
 * @author makejava
 * @since 2024-10-21 13:52:24
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "data_integration_template")
public class DataIntegrationTemplate {
 
    /**
    * 主键
    */         
    @Id     
    @Column(name = "id")
    private Long id;
     
    /**
    * 应用名称
    */         
         
    @Column(name = "context")
    private String context;
     
    /**
    * 模版key
    */         
         
    @Column(name = "template_key")
    private String templateKey;
     
    /**
    * 模版名称
    */         
         
    @Column(name = "template_name")
    private String templateName;
     
    /**
    * 模版描述
    */         
         
    @Column(name = "template_description")
    private String templateDescription;
     
    /**
    * 模版规则
    */         
         
    @Column(name = "template_rule")
    private String templateRule;
     
    /**
    * 版本
    */         
         
    @Column(name = "version")
    private Integer version;
     
    /**
    * 是否生效，0:下线|1:上线
    */         
         
    @Column(name = "status")
    private Integer status;
     
    /**
    * 删除标识
    */         
         
    @Column(name = "deleted_flag")
    private Integer deletedFlag;
     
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
     
    /**
    * 删除时间
    */         
         
    @Column(name = "deleted_at")
    private Date deletedAt;
     
    /**
    * 创建人
    */         
         
    @Column(name = "created_by")
    private String createdBy;
     
    /**
    * 更新人
    */         
         
    @Column(name = "updated_by")
    private String updatedBy;
     
    /**
    * 删除者
    */         
         
    @Column(name = "deleted_by")
    private String deletedBy;
     
 
}
