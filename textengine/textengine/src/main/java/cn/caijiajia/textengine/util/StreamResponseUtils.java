package cn.caijiajia.textengine.util;

import org.springframework.http.MediaType;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 流式响应判断工具类
 */
public class StreamResponseUtils {

    /**
     * 判断是否为流式响应场景（SSE/Chunked/文件流等）
     *
     * @param request  请求对象（用于判断URL/请求头）
     * @param response 响应对象（用于判断响应头/ContentType）
     * @return true=流式响应，false=普通阻塞响应
     */
    public static boolean isStreamResponse(HttpServletRequest request, HttpServletResponse response) {
        // 维度4：自定义 URL/路径规则（如 /api/stream/*、/sse/*）
        String requestURI = request.getRequestURI();
        if (requestURI.contains("/openai/v1/chat/completions")) {
            return true;
        }


        // 维度1：判断是否为 SSE（最核心的流式场景）
        if (isSseRequest(request) || isSseResponse(response)) {
            return true;
        }

        // 维度2：判断是否为 HTTP Chunked 传输（分块编码）
        String transferEncoding = response.getHeader("Transfer-Encoding");
        if (transferEncoding != null && transferEncoding.equalsIgnoreCase("chunked")) {
            return true;
        }

        // 维度3：判断是否为文件下载/大文件流式输出
        if (isFileDownloadResponse(response) || isFileDownloadRequest(request)) {
            return true;
        }

        // 维度5：判断响应是否为流式输出（如 OutputStream 已被标记为流式）
        // 可选：若自定义了流式响应标识，可在此补充
        return false;
    }

    // 子方法1：判断是否为 SSE 请求（客户端请求 SSE）
    private static boolean isSseRequest(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains(MediaType.TEXT_EVENT_STREAM_VALUE);
    }

    // 子方法2：判断是否为 SSE 响应（服务端返回 SSE）
    private static boolean isSseResponse(HttpServletResponse response) {
        String contentType = response.getContentType();
        return contentType != null && contentType.contains(MediaType.TEXT_EVENT_STREAM_VALUE);
    }

    // 子方法3：判断是否为文件下载响应
    private static boolean isFileDownloadResponse(HttpServletResponse response) {
        // 1. Content-Disposition 包含 attachment（附件下载）
        String disposition = response.getHeader("Content-Disposition");
        if (disposition != null && disposition.contains("attachment")) {
            return true;
        }
        // 2. 常见的文件类型 Content-Type（如二进制流、视频、音频）
        String contentType = response.getContentType();
        if (contentType == null) {
            return false;
        }
        return contentType.equals(MediaType.APPLICATION_OCTET_STREAM_VALUE) // 二进制流
                || contentType.startsWith("video/") // 视频流
                || contentType.startsWith("audio/") // 音频流
                || contentType.startsWith("image/"); // 图片流（大图片流式输出）
    }

    // 子方法4：判断是否为文件下载请求（客户端请求下载文件）
    private static boolean isFileDownloadRequest(HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        // 匹配常见的文件后缀
        String[] fileExtensions = {".zip", ".rar", ".pdf", ".mp4", ".mp3", ".jpg", ".png", ".csv", ".xlsx"};
        for (String ext : fileExtensions) {
            if (requestURI.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }
}