package cn.caijiajia.aresplus.dto.model;

import lombok.Data;

import java.util.Map;

/**
 * @author liuyafei
 */
@Data
public class NotaryContractInfo {
    String fileId;
    String fileName;
    String contractType;
    Map<String,String> param;
}
