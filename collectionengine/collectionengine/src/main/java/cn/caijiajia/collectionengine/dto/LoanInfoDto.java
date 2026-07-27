package cn.caijiajia.collectionengine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanInfoDto {

    String uid;

    String channel;

    String range;

    List<String> statuses;

}
