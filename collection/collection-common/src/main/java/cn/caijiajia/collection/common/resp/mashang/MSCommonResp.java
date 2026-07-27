package cn.caijiajia.collection.common.resp.mashang;

import com.alibaba.fastjson.JSONArray;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class MSCommonResp {

    private String code;

    private String message;

    private JSONArray data;

}
