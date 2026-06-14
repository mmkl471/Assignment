-- PostgreSQL 18 初始化脚本
-- 将 MySQL 版本的 uav_db 数据库结构迁移至 PostgreSQL 语法

-- 创建数据库（条件判断方式，需在 psql 命令行或超级用户下执行）
-- 如果数据库已存在则跳过，否则创建
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'uav_db') THEN
        PERFORM dblink_exec('dbname=postgres', 'CREATE DATABASE uav_db');
    END IF;
END
$$;

-- 切换到 uav_db 后执行以下语句（psql: \c uav_db）

-- 创建无人机信息表
CREATE TABLE IF NOT EXISTS t_uav (
    id              BIGINT          GENERATED ALWAYS AS IDENTITY,
    uav_code        VARCHAR(64)     NOT NULL,
    model           VARCHAR(100)    NOT NULL,
    manufacturer    VARCHAR(100),
    max_payload     DOUBLE PRECISION,
    max_altitude    INT,
    max_flight_time INT,
    max_speed       DOUBLE PRECISION,
    wingspan        DOUBLE PRECISION,
    weight          DOUBLE PRECISION,
    status          SMALLINT        NOT NULL DEFAULT 1,
    remark          VARCHAR(500),
    ai_generated    SMALLINT        NOT NULL DEFAULT 0,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         SMALLINT        NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

-- 创建 updated_at 自动更新函数
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 创建触发器，在每次更新行时自动刷新 updated_at
CREATE TRIGGER trg_t_uav_updated_at
    BEFORE UPDATE ON t_uav
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- 创建索引
CREATE UNIQUE INDEX uk_uav_code ON t_uav (uav_code);
CREATE INDEX idx_model ON t_uav (model);
CREATE INDEX idx_status ON t_uav (status);

-- 初始演示数据
INSERT INTO t_uav (uav_code, model, manufacturer, max_payload, max_altitude,
                   max_flight_time, max_speed, wingspan, weight, status, remark, ai_generated)
VALUES
    ('UAV-2026-001', 'DJI Mini 3 Pro',    'DJI',    0.5, 4000, 34, 16.0,  25.0,  0.249, 1, '消费级迷你无人机',         0),
    ('UAV-2026-002', 'Matrice 300 RTK',   'DJI',    2.7, 5000, 55, 23.0, 895.0,  6.3,   1, '工业级巡检无人机',         0),
    ('UAV-2026-003', '消费级四旋翼-AI',   'AI生成', 1.2, 2000, 28, 14.5,  35.0,  0.8,   1, '由AI规则引擎自动生成',     1);
