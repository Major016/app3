package cn.caijiajia.collection.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CollectionTaskDto {
    private String batchNoAndCaseId;

    private String cusNo;
}
