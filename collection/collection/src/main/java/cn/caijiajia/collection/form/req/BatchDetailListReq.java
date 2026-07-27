package cn.caijiajia.collection.form.req;

import com.google.common.base.Splitter;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * @author xun.wang
 * @description RepaitBatchListReq
 * @date 2021/3/10 上午11:02
 */
@Data
@NoArgsConstructor
public class BatchDetailListReq extends PageReq {
    static final Splitter splitter=Splitter.on(",");

    private String batchNo;//批次id	否
    private String customNo;//客户号	否
    private String caseNo;//	案件号	否

    private String uid;//

    private String repairStatus;//修复状态	否

    private String batchStatus;//批次状态	否

    private List<String>  uids= Lists.newArrayList();

    private List<String>  customNos= Lists.newArrayList();

    public void splitter(){
        String uid=getUid();
        if(StringUtils.isNotBlank(uid)){
            setUids(splitter.splitToList(uid));
        }
        String customNo=getCustomNo();
        if(StringUtils.isNotBlank(customNo)){
            setCustomNos(splitter.splitToList(customNo));
        }
    }
}
