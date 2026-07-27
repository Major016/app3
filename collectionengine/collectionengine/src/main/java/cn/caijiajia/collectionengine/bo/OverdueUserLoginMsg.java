package cn.caijiajia.collectionengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OverdueUserLoginMsg {

    private ResultBo result;

    private String serialId;

    private Date notifyTime;

    private String groupBy;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResultBo{

        private Date currentTime;

        private String uid;

        private String remark;
    }
}