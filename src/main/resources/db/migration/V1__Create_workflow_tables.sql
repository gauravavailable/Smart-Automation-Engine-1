-- Create workflow_model_master table
CREATE TABLE IF NOT EXISTS workflow_model_master (
    alt_key BIGINT PRIMARY KEY,
    entity_Code VARCHAR(255) NOT NULL,
    work_Flow_Name VARCHAR(255) NOT NULL,
    work_Flow_Code VARCHAR(255) NOT NULL,
    work_Flow_Id VARCHAR(255) NOT NULL UNIQUE,
    tenant_Id VARCHAR(255) NOT NULL,
    work_Flow_Version INT DEFAULT 0,
    status_Flag VARCHAR(50) DEFAULT 'DRAFT',
    source_Data LONGTEXT,
    unique_field VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_workflow_code (work_Flow_Code),
    INDEX idx_tenant_id (tenant_Id),
    INDEX idx_status_flag (status_flag),
    INDEX idx_workflow_id (work_Flow_Id)
);

-- Create node_model table
CREATE TABLE IF NOT EXISTS node_model (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    node_id VARCHAR(255) NOT NULL,
    node_name VARCHAR(255) NOT NULL,
    node_type VARCHAR(100) NOT NULL,
    workflow_id VARCHAR(255) NOT NULL,
    tenant_id VARCHAR(255) NOT NULL,
    node_properties TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_workflow_id (workflow_id),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_node_type (node_type),
    FOREIGN KEY (workflow_id) REFERENCES workflow_model_master(work_Flow_Id) ON DELETE CASCADE
);

-- Create node_config table
CREATE TABLE IF NOT EXISTS node_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    node_id VARCHAR(255) NOT NULL,
    node_type VARCHAR(100) NOT NULL,
    workflow_id VARCHAR(255) NOT NULL,
    tenant_id VARCHAR(255) NOT NULL,
    config_data TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_workflow_id (workflow_id),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_node_type (node_type),
    FOREIGN KEY (workflow_id) REFERENCES workflow_model_master(work_Flow_Id) ON DELETE CASCADE
);

-- Create workflow_transaction_context table
CREATE TABLE IF NOT EXISTS workflow_transaction_context (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_id VARCHAR(255) NOT NULL UNIQUE,
    workflow_id VARCHAR(255) NOT NULL,
    tenant_id VARCHAR(255) NOT NULL,
    context_data TEXT,
    status VARCHAR(50) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_transaction_id (transaction_id),
    INDEX idx_workflow_id (workflow_id),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_status (status),
    FOREIGN KEY (workflow_id) REFERENCES workflow_model_master(work_Flow_Id) ON DELETE CASCADE
);

-- Create workflow_transaction_log table
CREATE TABLE IF NOT EXISTS workflow_transaction_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_id VARCHAR(255) NOT NULL,
    workflow_id VARCHAR(255) NOT NULL,
    tenant_id VARCHAR(255) NOT NULL,
    log_level VARCHAR(20) NOT NULL,
    message TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_transaction_id (transaction_id),
    INDEX idx_workflow_id (workflow_id),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (transaction_id) REFERENCES workflow_transaction_context(transaction_id) ON DELETE CASCADE,
    FOREIGN KEY (workflow_id) REFERENCES workflow_model_master(work_Flow_Id) ON DELETE CASCADE
);

-- Create node_execution_context table
CREATE TABLE IF NOT EXISTS node_execution_context (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    node_id VARCHAR(255) NOT NULL,
    workflow_id VARCHAR(255) NOT NULL,
    tenant_id VARCHAR(255) NOT NULL,
    execution_id VARCHAR(255) NOT NULL,
    context_data TEXT,
    status VARCHAR(50) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_node_id (node_id),
    INDEX idx_workflow_id (workflow_id),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_execution_id (execution_id),
    INDEX idx_status (status),
    FOREIGN KEY (workflow_id) REFERENCES workflow_model_master(work_Flow_Id) ON DELETE CASCADE
);

-- Create node_execution_result table
CREATE TABLE IF NOT EXISTS node_execution_result (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    node_id VARCHAR(255) NOT NULL,
    workflow_id VARCHAR(255) NOT NULL,
    tenant_id VARCHAR(255) NOT NULL,
    execution_id VARCHAR(255) NOT NULL,
    result_data TEXT,
    status VARCHAR(50) DEFAULT 'SUCCESS',
    error_message TEXT,
    execution_time BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_node_id (node_id),
    INDEX idx_workflow_id (workflow_id),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_execution_id (execution_id),
    INDEX idx_status (status),
    FOREIGN KEY (workflow_id) REFERENCES workflow_model_master(work_Flow_Id) ON DELETE CASCADE
);
