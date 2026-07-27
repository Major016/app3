package cn.caijiajia.collection.common.resp.yundianmao;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午4:51
 * @Description: 云电猫上传案件结果结构体
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ImportCaseBaseInfoResp {

    private boolean success;

    private String msg;

    private String code;//可以不做处理

    private String tokenBatch;//批次号

    /**
     *
     */
    private DataResp data;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class DataResp {

        //成功的条数
        private Integer successCount;

        //错误提示信息:key,案件进件号；value,对应的错误信
        private Map<String,String> errorMsg;

        private String batchNo; //批次号
    }
}
