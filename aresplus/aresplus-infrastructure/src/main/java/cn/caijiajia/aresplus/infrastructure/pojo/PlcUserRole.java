package cn.caijiajia.aresplus.infrastructure.pojo;

import java.io.Serializable;
import lombok.Data;

import javax.persistence.Id;
import javax.persistence.Table;

/**
 * 用户角色中间表
 * @TableName plc_user_role
 */
@Table(name ="plc_user_role")
@Data
public class PlcUserRole implements Serializable {
    /**
     * 用户ID
     */
    @Id
    private Long userId;


    private Long roleId;

    private static final long serialVersionUID = 1L;
}