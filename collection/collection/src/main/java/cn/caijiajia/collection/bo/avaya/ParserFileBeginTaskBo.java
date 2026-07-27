package cn.caijiajia.collection.bo.avaya;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParserFileBeginTaskBo {

    private String day;

    private String type;

}
