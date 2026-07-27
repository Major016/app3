package cn.caijiajia.aresplus.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResourceAuthVo {

    private Long id;

    private String name;

    private String restUrl;

    private String restMethod;

    private String isAuthentication;

}
