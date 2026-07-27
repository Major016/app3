package cn.caijiajia.collection.bo;

import cn.caijiajia.collection.amque.domain.TOutSourceBatch;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutSourceSubTaskBo {

    private Date uploadDate;

    private TOutSourceBatch tOutSourceBatch;

}
