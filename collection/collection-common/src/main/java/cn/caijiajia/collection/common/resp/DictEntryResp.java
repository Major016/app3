package cn.caijiajia.collection.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DictEntryResp {
    private String value; // 后端处理值
    private String label; // 前端显示文案
}
