package cn.caijiajia.aresplus.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FQZCodeConfig {

    private String configCode;

    private Boolean isMd5;

    private Boolean isOpen;

}
