package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author admin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryAllMobileResponse {

    private int code;

    private String msg;

    private List<String> deviceIds;
}
