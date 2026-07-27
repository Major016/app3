DROP TABLE IF EXISTS flow_node_instance_log;
DROP TABLE IF EXISTS flow_node_instance;
DROP TABLE IF EXISTS flow_execution_frame;
DROP TABLE IF EXISTS flow_message;
DROP TABLE IF EXISTS flow_instance;
DROP TABLE IF EXISTS flow_sampling_config;
DROP TABLE IF EXISTS flow_version;
DROP TABLE IF EXISTS flow;
DROP TABLE IF EXISTS api_service;

CREATE TABLE flow_instance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_code VARCHAR(64) NOT NULL,
    instance_id VARCHAR(64) NOT NULL,
    session_id VARCHAR(64),
    related_instance_id VARCHAR(64),
    flow_code VARCHAR(64) NOT NULL,
    flow_name VARCHAR(128),
    flow_version INT,
    flow_level VARCHAR(32),
    uid VARCHAR(64),
    instance_status VARCHAR(32) NOT NULL,
    current_node_instance_id VARCHAR(64),
    log_seq_no INT,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    end_reason VARCHAR(64),
    error_type VARCHAR(64),
    finish_extra CLOB,
    transfer_reason VARCHAR(512),
    escalate_target VARCHAR(128),
    escalate_reason VARCHAR(512),
    instance_type VARCHAR(32) NOT NULL,
    created_by VARCHAR(150) NOT NULL,
    updated_by VARCHAR(150) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    UNIQUE KEY uk_flow_instance_instance_id (instance_id)
);

CREATE TABLE flow_execution_frame (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_code VARCHAR(64) NOT NULL,
    instance_id VARCHAR(64) NOT NULL,
    scope_path VARCHAR(256) NOT NULL,
    stack_order INT NOT NULL,
    flow_code VARCHAR(64) NOT NULL,
    node_instance_id VARCHAR(64),
    node_code VARCHAR(64),
    parent_node_instance_id VARCHAR(64),
    vendor_params CLOB,
    slot_variables CLOB,
    svc_variables CLOB,
    frame_status VARCHAR(16) NOT NULL,
    created_by VARCHAR(150) NOT NULL,
    updated_by VARCHAR(150) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    UNIQUE KEY uk_flow_execution_frame_scope (instance_id, scope_path)
);

CREATE TABLE flow_node_instance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_code VARCHAR(64) NOT NULL,
    node_instance_id VARCHAR(64) NOT NULL,
    instance_id VARCHAR(64) NOT NULL,
    seq_no INT,
    flow_code VARCHAR(64) NOT NULL,
    node_code VARCHAR(64) NOT NULL,
    node_name VARCHAR(128),
    node_type VARCHAR(32) NOT NULL,
    node_status VARCHAR(32) NOT NULL,
    enter_time TIMESTAMP,
    exit_time TIMESTAMP,
    time_cost_ms INT,
    turn_time_costs CLOB,
    stay_count INT,
    max_stay_count INT,
    reply_mode VARCHAR(32),
    collected_params CLOB,
    edge_taken_to VARCHAR(64),
    error_type VARCHAR(64),
    error_detail CLOB,
    created_by VARCHAR(150) NOT NULL,
    updated_by VARCHAR(150) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    UNIQUE KEY uk_flow_node_instance_node_instance_id (node_instance_id),
    UNIQUE KEY uk_flow_node_instance_snapshot (instance_id, flow_code, node_code)
);

CREATE TABLE flow_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_code VARCHAR(64) NOT NULL,
    session_id VARCHAR(128) NOT NULL,
    message_id VARCHAR(128) NOT NULL,
    ref_message_id VARCHAR(128),
    source VARCHAR(32) NOT NULL,
    robot VARCHAR(128),
    uid VARCHAR(128),
    content VARCHAR(4096),
    message_type VARCHAR(32),
    intention_type VARCHAR(64),
    intention_id VARCHAR(128),
    flow_key VARCHAR(128),
    flow_serial VARCHAR(128),
    input_facts CLOB,
    created_by VARCHAR(150) NOT NULL,
    updated_by VARCHAR(150) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE flow_node_instance_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_code VARCHAR(64) NOT NULL,
    instance_id VARCHAR(64) NOT NULL,
    node_instance_id VARCHAR(64) NOT NULL,
    seq_no INT,
    log_type VARCHAR(32) NOT NULL,
    event_time TIMESTAMP,
    title VARCHAR(256),
    duration_ms INT,
    log_detail CLOB,
    created_by VARCHAR(150) NOT NULL,
    updated_by VARCHAR(150) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE flow (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_code VARCHAR(64) NOT NULL,
    flow_code VARCHAR(64) NOT NULL,
    flow_name VARCHAR(128) NOT NULL,
    description VARCHAR(512),
    flow_type VARCHAR(32) NOT NULL,
    flow_level VARCHAR(32),
    biz_domain VARCHAR(64),
    enable_status VARCHAR(32) NOT NULL,
    effective_version INT,
    created_by VARCHAR(150) NOT NULL,
    updated_by VARCHAR(150) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    UNIQUE KEY uk_flow_flow_code (flow_code)
);

CREATE TABLE flow_version (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_code VARCHAR(64) NOT NULL,
    flow_code VARCHAR(64) NOT NULL,
    version INT NOT NULL,
    status VARCHAR(32) NOT NULL,
    config_content CLOB NOT NULL,
    definition_content CLOB,
    canvas_layout CLOB,
    remark VARCHAR(512),
    published_at TIMESTAMP,
    deprecated_at TIMESTAMP,
    created_by VARCHAR(150) NOT NULL,
    updated_by VARCHAR(150) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE flow_sampling_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_code VARCHAR(64) NOT NULL,
    flow_code VARCHAR(64) NOT NULL,
    version INT NOT NULL,
    config_type VARCHAR(16) NOT NULL,
    sampling_type VARCHAR(16) NOT NULL,
    sampling_value INT NOT NULL,
    duration_days INT,
    start_at TIMESTAMP,
    end_at TIMESTAMP,
    created_by VARCHAR(150) NOT NULL,
    updated_by VARCHAR(150) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE api_service (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_code VARCHAR(64) NOT NULL,
    service_code VARCHAR(64) NOT NULL,
    service_name VARCHAR(128) NOT NULL,
    service_desc VARCHAR(256),
    biz_domain VARCHAR(32),
    app_name VARCHAR(64),
    method VARCHAR(8) NOT NULL,
    url VARCHAR(512) NOT NULL,
    timeout_ms INT NOT NULL,
    retry INT NOT NULL,
    config_content CLOB,
    created_by VARCHAR(150) NOT NULL,
    updated_by VARCHAR(150) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    UNIQUE KEY uk_api_service_service_code (service_code)
);
