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
 * @date 2025-04-24 17:56:37
 */
@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class CoreApi {

     private String id; // 主键id
     private String method; // 接口请求方式GET|POST
     private String errorMessage; // 错误提示信息
     private String name; // 接口名称
     private String tenantId; // 所属租户id
     private Integer isDel; // 删除标识 0-未删除 1-已删除
     private String url; // 接口地址
     private Date createTime; // 创建时间
     private Date updateTime; // 更新时间
     private String createUser; // 创建人
     private String updateUser; // 更新人

}
