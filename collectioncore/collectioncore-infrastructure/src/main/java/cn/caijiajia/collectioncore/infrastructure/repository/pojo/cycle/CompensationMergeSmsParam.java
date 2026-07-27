package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompensationMergeSmsParam {

    private SmsChatRecordMain smsChatRecordMain;

    private List<PcPhoneMsg> pcPhoneMsgs;
}
