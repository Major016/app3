package cn.caijiajia.collection.bo.spiegel;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SpiInternalRecord {

    private Long id;

    private String targetId;

    private String internalRecord, operateUsername, targetType;

    private Date createTime;

    private Date updateTime;
}
