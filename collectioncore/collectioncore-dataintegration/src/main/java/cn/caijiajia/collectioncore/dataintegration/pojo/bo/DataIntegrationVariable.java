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
 * 数据组合变量表(DataIntegrationVariable)实体类
 *
 * @author makejava
 * @since 2024-10-21 13:52:24
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "data_integration_variable")
public class DataIntegrationVariable {
 
    /**
    * 主键
    */         
    @Id     
    @Column(name = "id")
    private Long id;
     
    /**
    * 关联调用方法id
    */         
         
    @Column(name = "invoker_id")
    private Long invokerId;
     
    /**
    * 变量名
    */         
         
    @Column(name = "name")
    private String name;
     
    /**
    * 变量描述
    */         
         
    @Column(name = "description")
    private String description;
     
    /**
    * 领域
    */         
         
    @Column(name = "domain")
    private String domain;
     
    /**
    * 变量类型，map:map|string:string|array:array|long:long|date:date|boolean:boolean|int:int|float:float|double:double
    */         
         
    @Column(name = "type")
    private String type;
     
    /**
    * 成分，req:请求|resp:返回
    */         
         
    @Column(name = "part")
    private String part;
     
    /**
    * 属性，atom:原子|derivative:衍生
    */         
         
    @Column(name = "attribute")
    private String attribute;
     
    /**
    * 关联原子变量id
    */         
         
    @Column(name = "original_variable_id")
    private String originalVariableId;
     
    /**
    * 计算方法
    */         
         
    @Column(name = "compute_function")
    private String computeFunction;
     
    /**
    * 是否原始标签(原始变量不做展示，可用作计算)，0:否|1:是
    */         
         
    @Column(name = "is_original")
    private Integer isOriginal;
     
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
