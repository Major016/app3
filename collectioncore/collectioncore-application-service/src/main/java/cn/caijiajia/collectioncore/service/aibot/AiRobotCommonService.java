package cn.caijiajia.collectioncore.service.aibot;

import cn.caijiajia.aibotengine.common.resp.deepspeaker.AiTaskAuthCodeResp;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.service.auth.AICallAuthService;
import cn.caijiajia.collectioncore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 文件名：AiRobotCommonService
 * 创建日期：2025/10/16
 * 作者：guorenjie
 */
@Service
@Slf4j
public class AiRobotCommonService {

    @Autowired
    private OssService ossService;

    @Value("${collection.oss.bucketName}")
    private String bucketName;

    @Autowired
    private AICallAuthService authService;


    /**
     * 上传机器人头像
     * @param file 图片file
     * @return ResultDto 返回头像路径
     */
    public ResultDto<String> uploadIcon(MultipartFile file) {
        // 1. 文件对象校验
        if (file == null || file.isEmpty()) {
            return ResultDto.fail(ResultDto.CODE_FAIL, "上传文件为空");
        }

        try {
            // 2. 文件名校验
            String originalFilename = file.getOriginalFilename();
            if (StringUtils.isEmpty(originalFilename)) {
                return ResultDto.fail(ResultDto.CODE_FAIL, "文件名为空");
            }

            // 3. 文件大小校验（限制10MB）
            long fileSize = file.getSize();
            if (fileSize <= 0) {
                return ResultDto.fail(ResultDto.CODE_FAIL, "文件大小为0");
            }
            if (fileSize > 10 * 1024 * 1024) {
                return ResultDto.fail(ResultDto.CODE_FAIL, "图片过大无法上传，请重新选择图片上传");
            }

            // 4. 文件类型校验
            String contentType = file.getContentType();
            if (!isValidImageType(contentType)) {
                return ResultDto.fail(ResultDto.CODE_FAIL, "仅支持JPG、PNG、GIF、WebP格式的图片");
            }

            // 5. 获取文件扩展名并校验
            String fileSuffix = StringUtils.substringAfterLast(originalFilename, ".");
            if (StringUtils.isEmpty(fileSuffix)) {
                fileSuffix = getExtensionFromContentType(contentType);
            }
            if (!isValidImageExtension(fileSuffix)) {
                return ResultDto.fail(ResultDto.CODE_FAIL, "不支持的文件格式");
            }

            // 6. 构建文件夹路径
            String folderName = "airobot/icons/" + DateUtils.convert2Str(new Date(), DateUtils.YMD);

            // 7. 生成唯一文件名
            String fileName = generateUniqueFileName(fileSuffix);

            // 8. 获取ContentType
            if (StringUtils.isEmpty(contentType)) {
                contentType = "application/octet-stream";
            }

            // 9. 上传文件到OSS
            try (InputStream inputStream = file.getInputStream()) {
                boolean uploaded = ossService.uploadFile(
                        bucketName, folderName, fileName, inputStream, contentType);

                // 10. 校验上传结果
                if (!uploaded) {
                    log.error("OSS上传失败，返回的fileUrl为空，bucketName: {}, folderName: {}, fileName: {}",
                            bucketName, folderName, fileName);
                    return ResultDto.fail(ResultDto.CODE_FAIL, "文件上传失败");
                }

                log.info("文件上传成功，原始文件名: {}, OSS路径: {}/{}/{}",
                        originalFilename, bucketName, folderName, fileName);

                return ResultDto.success(folderName + "/" + fileName);
            }

        } catch (IOException e) {
            log.error("文件上传IO异常，文件名: {}, 错误信息: {}",
                    file.getOriginalFilename(), e.getMessage(), e);
            return ResultDto.fail(ResultDto.CODE_FAIL, "上传文件失败");
        } catch (Exception e) {
            log.error("文件上传发生未知异常，文件名: {}, 错误信息: {}",
                    file.getOriginalFilename(), e.getMessage(), e);
            return ResultDto.fail(ResultDto.CODE_FAIL, "系统异常，请稍后重试");
        }
    }

    /**
     * 下载机器人头像
     * @param iconPath 头像路径
     * @param response response
     * @return ResponseEntity 返回头像
     * @throws IOException IOException
     */
    public ResponseEntity downloadIcon(String iconPath, HttpServletResponse response) throws IOException {
        return downloadFile(iconPath,  response, false);
    }

    /**
     * generateIconUrlsByPath： 生成icon列表
     * @param pathList
     * @return
     */
    public Map<String, String> generateIconUrlsByPath(List<String> pathList) {
        Map<String, String> rs = new HashMap<>(pathList.size());
        if (CollectionUtils.isEmpty(pathList)) {
            return rs;
        }
        for (String path : pathList) {
            try {
                String url = ossService.generateUrl(bucketName,
                        path, org.apache.commons.lang.time.DateUtils.addDays(new Date(), 10));
                rs.put(path, url.replace("-internal", ""));
            } catch (Exception e) {
                log.warn("fails to get oss file, path={}", path, e);
            }
        }
        return rs;
    }

    /**
     * 下载音色试听音频（WAV格式）
     */
//    public ResponseEntity downloadTimbrePreview(String timbrePath, HttpServletResponse response) {
//        // 文件格式校验：只支持 wav 格式
//        if (!timbrePath.toLowerCase().endsWith(".wav")) {
//            log.warn("不支持的文件格式，路径: {}", timbrePath);
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("仅支持 WAV 格式的音频文件");
//        }
//
//        try {
//            return downloadFile(timbrePath, "airobot/timbre/", "音频", response, true);
//        } catch (IOException e) {
//            log.error("音频下载异常: {}", e.getMessage(), e);
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("音频下载失败");
//        }
//    }

    // ==================== 通用辅助方法 ====================

    /**
     * 通用文件下载方法
     *
     * @param filePath      文件路径
     * @param response      HTTP响应对象
     * @param forceDownload 是否强制下载（true: attachment, false: inline）
     * @return ResponseEntity
     */
    private ResponseEntity downloadFile(String filePath, HttpServletResponse response, boolean forceDownload) throws IOException {
        // 1. 参数校验
        if (StringUtils.isEmpty(filePath)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("路径不能为空");
        }

        // 2. 安全校验：防止路径遍历攻击
        if (isPathTraversal(filePath)) {
            log.warn("检测到潜在的路径遍历攻击，路径: {}", filePath);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("非法的文件路径");
        }

        // 3. 构建完整的OSS文件key
        String fileKey = filePath;

        // 4. 检查文件是否存在
        if (!ossService.doesObjectExist(bucketName, fileKey)) {
            log.warn("文件不存在，bucketName: {}, fileKey: {}", bucketName, fileKey);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("文件不存在");
        }

        // 5. 下载文件
        try (InputStream inputStream = ossService.downloadFile(bucketName, fileKey)) {
            if (inputStream == null) {
                log.error("OSS返回的输入流为空，bucketName: {}, fileKey: {}", bucketName, fileKey);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("文件下载失败");
            }

            // 6. 设置响应头并写入数据
            String fileName = extractFileName(fileKey);
            setDownloadResponseHeaders(response, fileName, forceDownload);
            writeStreamToResponse(inputStream, response);

            log.info("文件下载成功，fileKey: {}, fileName: {}", fileKey, fileName);
            return ResponseEntity.ok().build();

        } catch (IOException e) {
            log.error("文件下载IO异常，fileKey: {}, 错误: {}", fileKey, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 检查是否为路径遍历攻击
     */
    private boolean isPathTraversal(String path) {
        return path.contains("..") || path.contains("./") || path.contains("\\");
    }

    /**
     * 构建完整的OSS文件key
     *
     * @param filePath     文件路径
     * @param folderPrefix 文件夹前缀
     * @return 完整的文件key
     */
    private String buildOssFileKey(String filePath, String folderPrefix) {
        String trimmedPath = filePath.trim();

        // 移除前后斜杠
        if (trimmedPath.startsWith("/")) {
            trimmedPath = trimmedPath.substring(1);
        }
        if (trimmedPath.endsWith("/")) {
            trimmedPath = trimmedPath.substring(0, trimmedPath.length() - 1);
        }

        // 如果路径已包含前缀，直接返回
        if (trimmedPath.startsWith(folderPrefix)) {
            return trimmedPath;
        }

        // 否则拼接前缀
        return folderPrefix + trimmedPath;
    }

    /**
     * 从文件key中提取文件名
     */
    private String extractFileName(String fileKey) {
        if (StringUtils.isEmpty(fileKey)) {
            return "download";
        }

        int lastSlashIndex = fileKey.lastIndexOf('/');
        if (lastSlashIndex >= 0 && lastSlashIndex < fileKey.length() - 1) {
            return fileKey.substring(lastSlashIndex + 1);
        }

        return fileKey;
    }

    /**
     * 设置下载响应头
     *
     * @param response      HTTP响应对象
     * @param fileName      文件名
     * @param forceDownload 是否强制下载
     */
    private void setDownloadResponseHeaders(HttpServletResponse response, String fileName,
                                            boolean forceDownload) throws IOException {
        response.reset();
        response.setContentType(getContentTypeByFileName(fileName));
        response.setCharacterEncoding("UTF-8");

        // 设置Content-Disposition
        String encodedFileName = URLEncoder.encode(fileName, "UTF-8").replace("+", "%20");
        String disposition = forceDownload ? "attachment" : "inline";
        response.setHeader("Content-Disposition", disposition + "; filename=\"" + encodedFileName + "\"");

        // 设置缓存和跨域
        response.setHeader("Cache-Control", "max-age=3600");
        response.setHeader("Access-Control-Allow-Origin", "*");
    }

    /**
     * 将输入流写入HTTP响应
     */
    private void writeStreamToResponse(InputStream inputStream, HttpServletResponse response)
            throws IOException {
        OutputStream outputStream = response.getOutputStream();
        byte[] buffer = new byte[4096];
        int bytesRead;

        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }

        outputStream.flush();
    }

    /**
     * 根据文件名获取Content-Type
     */
    private String getContentTypeByFileName(String fileName) {
        if (StringUtils.isEmpty(fileName)) {
            return "application/octet-stream";
        }

        String lowerFileName = fileName.toLowerCase();

        // 图片类型
        if (lowerFileName.endsWith(".jpg") || lowerFileName.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (lowerFileName.endsWith(".png")) {
            return "image/png";
        } else if (lowerFileName.endsWith(".gif")) {
            return "image/gif";
        } else if (lowerFileName.endsWith(".webp")) {
            return "image/webp";
        } else if (lowerFileName.endsWith(".bmp")) {
            return "image/bmp";
        } else if (lowerFileName.endsWith(".svg")) {
            return "image/svg+xml";
        }
        // 音频类型
        else if (lowerFileName.endsWith(".wav")) {
            return "audio/wav";
        } else if (lowerFileName.endsWith(".mp3")) {
            return "audio/mpeg";
        }

        return "application/octet-stream";
    }

    /**
     * 生成唯一文件名
     */
    private String generateUniqueFileName(String extension) {
        return UUID.randomUUID().toString().replace("-", "")
                + "_" + System.currentTimeMillis()
                + "." + extension.toLowerCase();
    }

    // ==================== 上传相关辅助方法 ====================

    /**
     * 校验是否为合法的图片类型
     */
    private boolean isValidImageType(String contentType) {
        if (StringUtils.isEmpty(contentType)) {
            return false;
        }
        String lowerContentType = contentType.toLowerCase();
        return lowerContentType.equals("image/jpeg") ||
                lowerContentType.equals("image/jpg") ||
                lowerContentType.equals("image/png") ||
                lowerContentType.equals("image/gif") ||
                lowerContentType.equals("image/webp");
    }

    /**
     * 校验是否为合法的图片扩展名
     */
    private boolean isValidImageExtension(String extension) {
        if (StringUtils.isEmpty(extension)) {
            return false;
        }
        String lowerExtension = extension.toLowerCase();
        return lowerExtension.equals("jpg") ||
                lowerExtension.equals("jpeg") ||
                lowerExtension.equals("png") ||
                lowerExtension.equals("gif") ||
                lowerExtension.equals("webp");
    }

    /**
     * 根据ContentType推断文件扩展名
     */
    private String getExtensionFromContentType(String contentType) {
        if (StringUtils.isEmpty(contentType)) {
            return "jpg";
        }
        String lowerContentType = contentType.toLowerCase();
        if (lowerContentType.contains("jpeg") || lowerContentType.contains("jpg")) {
            return "jpg";
        } else if (lowerContentType.contains("png")) {
            return "png";
        } else if (lowerContentType.contains("gif")) {
            return "gif";
        } else if (lowerContentType.contains("webp")) {
            return "webp";
        }
        return "jpg";
    }

    /**
     * 获取角色code
     * @return 角色code
     */
    public Map<String, List<AiTaskAuthCodeResp>> getAuthCode() {
        return authService.getAuthCode();
    }
}