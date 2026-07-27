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
 * 数据组合调用表(DataIntegrationInvoker)实体类
 *
 * @author makejava
 * @since 2024-10-21 13:52:21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "data_integration_invoker")
public class DataIntegrationInvoker {
 
    /**
    * 主键
    */         
    @Id     
    @Column(name = "id")
    private Long id;
     
    /**
    * 调用方法key
    */         
         
    @Column(name = "invoker_key")
    private String invokerKey;

    /**
     * 调用方法key
     */
    @Column(name = "invoker_configs")
    private String invokerConfigs;

    /**
    * 领域
    */         
         
    @Column(name = "domain")
    private String domain;
     
    /**
    * 类
    */         
         
    @Column(name = "class_name")
    private String className;
     
    /**
    * 方法名
    */
    @Column(name = "method_name")
    private String methodName;

    /**
     * 方法参数类型
     */
    @Column(name = "method_parameter_types")
    private String methodParameterTypes;

    /**
    * 描述
    */         
         
    @Column(name = "description")
    private String description;
     
    /**
    * 请求参数
    */         
         
    @Column(name = "request")
    private String request;
     
    /**
    * 返回参数
    */         
         
    @Column(name = "response")
    private String response;
     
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
    * 删除标识，0:未删除|1:已删除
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
