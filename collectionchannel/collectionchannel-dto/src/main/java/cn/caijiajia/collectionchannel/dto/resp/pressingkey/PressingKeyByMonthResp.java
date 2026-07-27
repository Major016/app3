package cn.caijiajia.collectionchannel.dto.resp.pressingkey;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * The type Pressing key by month resp.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /3/29
 */
@ApiModel("施压点月度汇总数据")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PressingKeyByMonthResp {
    private List<PressingKeyByMonthRespItem> data;
}
