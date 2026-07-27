package cn.caijiajia.collection.common.resp.mashang;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class OpenBatchCallListResp {
    /**
     * 10000	请求成功
     * 20001	请求失败
     * 21002	认证失败,请重新登录
     */
    private String code;

    private String message;

    private List<OpenBatchCallListRespDetail> data;


    public class OpenBatchCallListRespDetail {
        private String name;

        private String phoneNumber;

        private String audioRecordCode;
    }

}
