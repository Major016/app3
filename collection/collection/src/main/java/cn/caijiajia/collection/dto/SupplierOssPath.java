package cn.caijiajia.collection.dto;

import lombok.Data;

import java.util.List;

@Data
public class SupplierOssPath {
    private List<String> childFilePath;
    private String password;
    private String zipPath;
    private String companyName;
}
