package cn.fintecher.fplms.service.config;

import org.springframework.http.HttpHeaders;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketExtension;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;

import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.io.Serializable;
import java.net.InetSocketAddress;
import java.net.URI;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @ProjectName：plc-server
 * @ClassName：WebSocket
 * @CreateDate：2021/10/21 下午3:26
 * @Author：metoo
 */
public class WebSocket implements WebSocketSession, Serializable {
    private static final long serialVersionUID = -1L;

    @Override
    public String getId() {
        return "";
    }

    @Override
    public URI getUri() {
        return null;
    }

    @Override
    public HttpHeaders getHandshakeHeaders() {
        return new HttpHeaders();
    }

    @Override
    public Map<String, Object> getAttributes() {
        return Collections.emptyMap();
    }

    @Override
    public Principal getPrincipal() {
        return null;
    }

    @Override
    public InetSocketAddress getLocalAddress() {
        return null;
    }

    @Override
    public InetSocketAddress getRemoteAddress() {
        return null;
    }

    @Override
    public String getAcceptedProtocol() {
        return null;
    }

    @Override
    public void setTextMessageSizeLimit(int i) {
        // Do nothing because of X and Y.
    }

    @Override
    public int getTextMessageSizeLimit() {
        return 0;
    }

    @Override
    public void setBinaryMessageSizeLimit(int i) {
        // Do nothing because of X and Y.
    }

    @Override
    public int getBinaryMessageSizeLimit() {
        return 0;
    }

    @Override
    public List<WebSocketExtension> getExtensions() {
        return new ArrayList<>();
    }

    @Override
    public void sendMessage(WebSocketMessage<?> webSocketMessage) throws IOException {
        // Do nothing because of X and Y.
    }

    @Override
    public boolean isOpen() {
        return false;
    }

    @Override
    public void close() throws IOException {
        // Do nothing because of X and Y.
    }

    @Override
    public void close(CloseStatus closeStatus) throws IOException {
        // Do nothing because of X and Y.
    }
}
