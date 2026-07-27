package cn.caijiajia.collection.form.req;

import cn.caijiajia.collection.common.resp.Page;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xun.wang
 * @description RepaitBatchListReq
 * @date 2021/3/10 上午11:02
 */
@Data
@NoArgsConstructor
public class RepairBatchListReq extends PageReq {

    private String batchNo;//批次号	否

    private String repairStatus;//状态	否


    private String uploadType;//上传方式	否

    private String startTime;//创建时间开始时间	否

    private String endTime;//创建时间结束时间	否


}
