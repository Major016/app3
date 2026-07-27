package cn.caijiajia.collection.common.req.woyang;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AudioFinishedNotifyReq {
    private String source;

    private String audioDate;

    private int audioCnt;
}
