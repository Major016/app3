package cn.caijiajia.collectioncore.util;


import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import okio.ByteString;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * ws请求
 * @author wangtianqi
 * @description
 * @date 2025/02/07 15:09
 */
@Slf4j
public class OkHttpWebSocketWrapper {

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();

    private static CompletableFuture<byte[]> sendWebSocketRequest(String url, List<String> requestMessage) {
        CompletableFuture<byte[]> future = new CompletableFuture<>();
        Request request = new Request.Builder().url(url).build();
        List<byte[]> receivedChunks = new java.util.ArrayList<>();
        WebSocketListener listener = new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                for (String message : requestMessage) {
                    webSocket.send(message);
                }
            }

            @Override
            public void onMessage(WebSocket webSocket, ByteString bytes) {
                // 将接收到的数据块添加到列表中
                receivedChunks.add(bytes.toByteArray());
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                webSocket.close(1000, null);
            }

            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                try {
                    // 当连接关闭时，将所有数据块拼接成完整的字节数组
                    byte[] fullData = concatenateByteArrays(receivedChunks);
                    future.complete(fullData);
                } catch (Exception e) {
                    future.completeExceptionally(e);
                }
                if (!future.isDone()) {
                    future.completeExceptionally(new IOException("WebSocket connection closed: " + code + " - " + reason));
                }
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                future.completeExceptionally(t);
            }
        };
        client.newWebSocket(request, listener);
        return future;
    }

    /**
     * 发送WebSocket请求
     * 该方法使用异步方式发送WebSocket请求，并等待请求结果
     * 使用CompletableFuture来处理异步操作，确保线程不会阻塞，并在需要时获取结果
     *
     * @param url 请求的WebSocket URL地址
     * @param requestMessage 发送的请求消息内容
     * @return 返回服务器响应的数据，以字节数组形式返回如果发生错误，则返回null
     */
    public static byte[] sendWSRequest(String url, List<String> requestMessage) {
        log.info("sendWSRequest url:{} req:{}", url, JSON.toJSONString(requestMessage));
        // 发送WebSocket请求，使用CompletableFuture处理异步操作
        CompletableFuture<byte[]> future = sendWebSocketRequest(url, requestMessage);
        try {
            // 等待并获取异步操作的结果
            return future.get();
        } catch (Exception e) {
            // 异常处理：记录发送WebSocket请求时发生的错误
            log.error("Error sending WebSocket request: " + e.getMessage(), e);
            // 发生异常时，返回null
            return null;
        }
    }

    // 拼接字节数组的辅助方法
    private static byte[] concatenateByteArrays(List<byte[]> arrays) {
        int totalLength = 0;
        for (byte[] array : arrays) {
            totalLength += array.length;
        }
        byte[] result = new byte[totalLength];
        int offset = 0;
        for (byte[] array : arrays) {
            System.arraycopy(array, 0, result, offset, array.length);
            offset += array.length;
        }
        return result;
    }



}