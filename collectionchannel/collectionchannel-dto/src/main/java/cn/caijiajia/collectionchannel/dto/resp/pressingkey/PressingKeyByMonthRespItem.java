package cn.caijiajia.collectionchannel.dto.resp.pressingkey;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * The type Pressing key by month resp item.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /3/29
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PressingKeyByMonthRespItem {
    private String month;
    private List<PressingKeyCount> month_summary;
    private List<PressingToolCount> tool_summary;
}
