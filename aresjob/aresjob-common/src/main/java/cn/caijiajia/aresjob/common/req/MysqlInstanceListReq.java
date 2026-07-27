package cn.caijiajia.aresjob.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * MysqlInstanceListReq
 *
 * @author liuyafei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MysqlInstanceListReq {

    private String condition1;

    private String condition2;

    private int pageNum;

    private int pageSize;
}
