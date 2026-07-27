package cn.caijiajia.textengine.acl.resp.kbcore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * kbcore基础响应类
 * @param <T> T
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class KbCoreListBaseResp<T> {


    /**
     * SUCCESS_MESSAGE
     */
    public static final String SUCCESS_MESSAGE = "处理成功";

    /**
     * 响应码
     */
    private String respCode;
    /**
     * 响应描述
     */
    private String respMsg;


    /**
     * 返回数据
     */
    private List<T> dataList;


}
