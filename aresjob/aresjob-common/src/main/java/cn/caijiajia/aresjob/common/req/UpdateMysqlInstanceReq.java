package cn.caijiajia.aresjob.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * UpdateMysqlInstanceReq
 *
 * @author liuyafei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateMysqlInstanceReq {

    private String code;

    private String name;

}
