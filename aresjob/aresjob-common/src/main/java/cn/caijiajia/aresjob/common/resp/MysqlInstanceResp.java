package cn.caijiajia.aresjob.common.resp;

import cn.caijiajia.aresjob.common.vo.MysqlInstance;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * MysqlInstanceResp
 *
 * @author liuyafei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MysqlInstanceResp {

    private MysqlInstance instance;

}
