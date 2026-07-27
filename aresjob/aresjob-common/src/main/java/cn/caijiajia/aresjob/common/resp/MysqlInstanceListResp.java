package cn.caijiajia.aresjob.common.resp;

import cn.caijiajia.aresjob.common.vo.MysqlInstance;
import lombok.Data;

import java.util.List;

/**
 * The type Mysql instance list resp.
 */
@Data
public class MysqlInstanceListResp {

    private List<MysqlInstance> instance;
}
