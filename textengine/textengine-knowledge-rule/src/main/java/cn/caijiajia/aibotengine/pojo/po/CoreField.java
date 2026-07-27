package cn.caijiajia.aibotengine.pojo.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * core_field
 *
 * @author liuxiang
 * @date 2026/04/20
 */
@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class CoreField {

     private String id; // 主键id
     private String name; // 字段名
     private String nameZh; // 字段描述
     private String defaultName; // 字段默认值
     private String fieldType; // 字段类型
     private String apiId; // api的id
     private String parentId; // 上级字段id
     private String type; // 1是参数，2是返回
     private String tenantId; // 租户
     private Integer isDel; // 删除标识 0-未删除 1-已删除
     private Date createTime; // 创建时间
     private Date updateTime; // 更新时间
     private String createUser; // 创建人
     private String updateUser; // 更新人



}
