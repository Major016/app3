package cn.caijiajia.aresjob.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReductionResultDTO {

    String type;

    List<String> statusList;

    Integer time;
}
