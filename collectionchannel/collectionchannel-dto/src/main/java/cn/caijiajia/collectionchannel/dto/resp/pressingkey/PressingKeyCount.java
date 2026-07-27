package cn.caijiajia.collectionchannel.dto.resp.pressingkey;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * The type Pressing key count.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /3/29
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PressingKeyCount {
    private String pressing_key;

    private Integer pressing_count;

    private List<PressingToolCount> pressing_key_detail;
}
