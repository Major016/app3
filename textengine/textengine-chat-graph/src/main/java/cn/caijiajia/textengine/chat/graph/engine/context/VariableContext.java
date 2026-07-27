package cn.caijiajia.textengine.chat.graph.engine.context;

import java.util.Collections;
import java.util.Deque;
import java.util.Map;

/**
 * 变量上下文 Facade。
 * <p>
 * 包装 ExecutionFrame 栈，让表达式、模板和变量路径解析逻辑不感知栈帧结构。
 *
 * @author AI
 * @date 2026-05-08
 */
public class VariableContext {

    private final Deque<ExecutionFrame> frameStack;

    /**
     * 构造变量上下文。
     *
     * @param frameStack 执行帧栈
     */
    public VariableContext(Deque<ExecutionFrame> frameStack) {
        this.frameStack = frameStack;
    }

    /**
     * 获取当前栈帧中的厂商参数。
     *
     * @param key 参数键
     * @return 参数值，不存在时返回 null
     */
    public Object getVendorParam(String key) {
        ExecutionFrame frame = currentFrame();
        return frame == null ? null : frame.getVendorParams().get(key);
    }

    /**
     * 获取当前栈帧中所有厂商参数。
     *
     * @return 厂商参数 Map，栈为空时返回空 Map
     */
    public Map<String, Object> getVendorParams() {
        ExecutionFrame frame = currentFrame();
        return frame == null ? Collections.emptyMap() : frame.getVendorParams();
    }

    /**
     * 获取当前栈帧中的槽位变量。
     *
     * @param key 变量名
     * @return 变量值，不存在时返回 null
     */
    public Object getSlotVariable(String key) {
        ExecutionFrame frame = currentFrame();
        return frame == null ? null : frame.getSlotVariables().get(key);
    }

    /**
     * 设置当前栈帧中的槽位变量。
     *
     * @param key   变量名
     * @param value 变量值
     */
    public void setSlotVariable(String key, Object value) {
        ExecutionFrame frame = currentFrame();
        if (frame != null) {
            frame.getSlotVariables().put(key, value);
        }
    }

    /**
     * 获取当前栈帧中所有槽位变量。
     *
     * @return 槽位变量 Map，栈为空时返回空 Map
     */
    public Map<String, Object> getSlotVariables() {
        ExecutionFrame frame = currentFrame();
        return frame == null ? Collections.emptyMap() : frame.getSlotVariables();
    }

    /**
     * 获取当前栈帧中的服务调用结果变量。
     *
     * @param key 变量名
     * @return 变量值，不存在时返回 null
     */
    public Object getSvcVariable(String key) {
        ExecutionFrame frame = currentFrame();
        return frame == null ? null : frame.getSvcVariables().get(key);
    }

    /**
     * 设置当前栈帧中的服务调用结果变量。
     *
     * @param key   变量名
     * @param value 变量值
     */
    public void setSvcVariable(String key, Object value) {
        ExecutionFrame frame = currentFrame();
        if (frame != null) {
            frame.getSvcVariables().put(key, value);
        }
    }

    /**
     * 获取当前栈帧中所有服务调用结果变量。
     *
     * @return 服务调用结果变量 Map，栈为空时返回空 Map
     */
    public Map<String, Object> getSvcVariables() {
        ExecutionFrame frame = currentFrame();
        return frame == null ? Collections.emptyMap() : frame.getSvcVariables();
    }

    /**
     * 获取当前栈顶的执行帧。
     *
     * @return 栈顶的 ExecutionFrame，栈为空时返回 null
     */
    private ExecutionFrame currentFrame() {
        return frameStack.peekLast();
    }
}
