package cn.caijiajia.aresjob.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * MysqlInstance
 *
 * @author liuyafei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MysqlInstance {

    private Integer id;

    private String code;

    private String name;

    private Boolean isSlave;

    private String address;

    private String createdBy;
}
