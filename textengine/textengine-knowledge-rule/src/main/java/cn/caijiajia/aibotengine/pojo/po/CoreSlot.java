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
public class CoreSlot {

     private String id;

     private String keyName;

     private String name;

     private String firstDictId;

     private String tenantId;

     private String inquire;

     private Integer isDel;

     private String inquireFailed;

     private String choice;

     private Date createTime;

     private Date updateTime;

     private String createUser;

     private String updateUser;

     private String type;

}
