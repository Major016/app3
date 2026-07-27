package cn.caijiajia.collection.form.resp;

import cn.caijiajia.collection.domain.RepairVirtualNumber;
import cn.caijiajia.collection.form.req.PageReq;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xun.wang
 * @description RepaitBatchListReq
 * @date 2021/3/10 上午11:02
 */
@Data
@NoArgsConstructor
public class RepairVirtualListResp extends RepairVirtualNumber {

    private String repairNo;


}
