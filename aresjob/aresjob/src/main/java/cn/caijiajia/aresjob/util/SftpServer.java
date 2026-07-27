package cn.caijiajia.aresjob.util;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class SftpServer {

    private String username;

    private String password;

    private String host;

    private Integer port;

    private String path;

    private String privateKey;



}
