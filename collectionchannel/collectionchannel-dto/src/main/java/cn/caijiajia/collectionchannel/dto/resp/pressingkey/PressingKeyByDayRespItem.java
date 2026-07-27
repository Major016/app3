package cn.caijiajia.collectionchannel.dto.resp.pressingkey;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * The type Pressing key by day resp item.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /3/29
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PressingKeyByDayRespItem {
    private String day;
    private List<PressingKeyCount> day_summary;
}
