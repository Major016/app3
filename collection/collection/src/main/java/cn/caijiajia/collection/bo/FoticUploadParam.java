package cn.caijiajia.collection.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoticUploadParam {
    private Date startDate;
    private Date endDate;
    private Integer rateNum;
    private Integer batchNo;
    private Integer exceedCount;
}
