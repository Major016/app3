-- ============================================================
-- 版本: V2026.03.16
-- 描述: cs_agent_llm_trace 新增缓存Token统计字段
-- 需求: REQ-33909 显式上下文缓存，降低LLM Token成本
-- 作者: zhangshixi
-- 日期: 2026-03-16
-- ============================================================

-- 新增 cached_tokens: 命中缓存的Token数（LLM响应中的 prompt_tokens_details.cached_tokens）
-- 新增 cache_creation_tokens: 创建缓存的Token数（阿里Qwen特有，prompt_tokens_details.cache_creation_tokens）
ALTER TABLE `cs_agent_llm_trace`
    ADD COLUMN `cached_tokens` int(11) DEFAULT NULL COMMENT '命中缓存的Token数' AFTER `total_tokens`,
    ADD COLUMN `cache_creation_tokens` int(11) DEFAULT NULL COMMENT '创建缓存的Token数' AFTER `cached_tokens`;
