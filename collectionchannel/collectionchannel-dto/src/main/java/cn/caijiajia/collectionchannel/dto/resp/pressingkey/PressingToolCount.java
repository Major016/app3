package cn.caijiajia.collectionchannel.dto.resp.pressingkey;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * The type Pressing tool count.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /3/29
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PressingToolCount {
    private String pressing_tool;

    private Integer pressing_tool_count;

    private List<PressingKeyCount> pressing_key_detail;
}
