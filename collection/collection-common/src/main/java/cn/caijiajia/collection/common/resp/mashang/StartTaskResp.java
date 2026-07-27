package cn.caijiajia.collection.common.resp.mashang;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class StartTaskResp {
    private String code;

    private String message;

    private boolean data;
}

