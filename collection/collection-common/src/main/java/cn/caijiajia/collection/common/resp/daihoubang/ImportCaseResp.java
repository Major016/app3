package cn.caijiajia.collection.common.resp.daihoubang;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImportCaseResp extends DhbBaseResp{

    /**
     * 案件导入结果
     */
    private String result;

}
