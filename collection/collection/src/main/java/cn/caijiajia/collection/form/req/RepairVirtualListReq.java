package cn.caijiajia.collection.form.req;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xun.wang
 * @description RepaitBatchListReq
 * @date 2021/3/10 上午11:02
 */
@Data
@NoArgsConstructor
public class RepairVirtualListReq extends PageReq {

    private String userName;//用户名	否

    private String customName;//用户姓名	否

    private String virtualNo;//虚拟号码	否

    private String showNo;//外显号码	否


}
