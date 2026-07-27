package cn.caijiajia.aresjob.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * SaveMysqlInstanceReq
 *
 * @author liuyafei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SaveMysqlInstanceReq {

    private String code;

    private String name;

    private String address;

    private String createdBy;
}
