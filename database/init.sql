-- =============================================
-- 个人健康管理平台数据库脚本
-- 数据库: health_platform
-- =============================================

CREATE DATABASE IF NOT EXISTS health_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE health_platform;

-- =============================================
-- 1. 用户与权限相关表
-- =============================================

-- 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
    name VARCHAR(50) NOT NULL COMMENT '角色名称',
    code VARCHAR(50) NOT NULL COMMENT '角色编码',
    description VARCHAR(255) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 初始化角色数据
INSERT INTO sys_role (name, code, description, status) VALUES
('超级管理员', 'ADMIN', '系统超级管理员', 1),
('医生', 'DOCTOR', '医生角色，可以咨询和查看患者信息', 1),
('普通用户', 'USER', '普通注册用户', 1);

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(500) COMMENT '头像URL',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    gender TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    birthday DATETIME COMMENT '出生日期',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    role_id BIGINT DEFAULT 3 COMMENT '角色ID',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    KEY idx_phone (phone),
    KEY idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 初始化管理员用户 (密码: admin123)
-- BCrypt加密后的密码: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EHs
INSERT INTO sys_user (username, password, nickname, role_id, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EHs', '超级管理员', 1, 1);

-- 医生信息表
DROP TABLE IF EXISTS doctor;
CREATE TABLE doctor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '医生ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    name VARCHAR(50) NOT NULL COMMENT '医生姓名',
    gender TINYINT DEFAULT 1 COMMENT '性别：1-男，2-女',
    title VARCHAR(50) COMMENT '职称',
    department VARCHAR(50) COMMENT '科室',
    hospital VARCHAR(100) COMMENT '医院',
    license_number VARCHAR(100) COMMENT '执业证书编号',
    specialty VARCHAR(500) COMMENT '专长领域',
    introduction TEXT COMMENT '简介',
    avatar VARCHAR(500) COMMENT '头像URL',
    rating DECIMAL(3,2) DEFAULT 5.00 COMMENT '评分(1-5星)',
    consultation_count INT DEFAULT 0 COMMENT '接诊次数',
    status TINYINT DEFAULT 0 COMMENT '状态：0-离线，1-在线，2-忙碌',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_department (department)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生信息表';

-- =============================================
-- 2. 健康数据相关表
-- =============================================

-- 健康档案表
DROP TABLE IF EXISTS health_archive;
CREATE TABLE health_archive (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '档案ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    blood_type VARCHAR(10) COMMENT '血型',
    height DECIMAL(5,2) COMMENT '身高(cm)',
    weight DECIMAL(5,2) COMMENT '体重(kg)',
    allergy_history TEXT COMMENT '过敏史',
    medical_history TEXT COMMENT '既往病史',
    family_history TEXT COMMENT '家族病史',
    lifestyle TEXT COMMENT '生活习惯',
    health_goals TEXT COMMENT '健康目标',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康档案表';

-- 体征数据表
DROP TABLE IF EXISTS vital_signs;
CREATE TABLE vital_signs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    record_time DATETIME NOT NULL COMMENT '记录时间',
    systolic_pressure INT COMMENT '收缩压(mmHg)',
    diastolic_pressure INT COMMENT '舒张压(mmHg)',
    heart_rate INT COMMENT '心率(次/分)',
    temperature DECIMAL(4,2) COMMENT '体温(°C)',
    oxygen_saturation INT COMMENT '血氧饱和度(%)',
    blood_glucose DECIMAL(5,2) COMMENT '血糖值(mmol/L)',
    weight DECIMAL(5,2) COMMENT '体重(kg)',
    remarks VARCHAR(500) COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_record_time (record_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='体征数据表';

-- =============================================
-- 3. 饮食与运动相关表
-- =============================================

-- 饮食记录表
DROP TABLE IF EXISTS diet_record;
CREATE TABLE diet_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    record_date DATETIME NOT NULL COMMENT '记录日期',
    meal_type TINYINT DEFAULT 1 COMMENT '餐次类型：1-早餐，2-午餐，3-晚餐，4-加餐',
    food_name VARCHAR(200) NOT NULL COMMENT '食物名称',
    quantity INT COMMENT '食物分量(g)',
    calories DECIMAL(10,2) COMMENT '热量(kcal)',
    protein DECIMAL(10,2) COMMENT '蛋白质(g)',
    fat DECIMAL(10,2) COMMENT '脂肪(g)',
    carbohydrates DECIMAL(10,2) COMMENT '碳水化合物(g)',
    dietary_fiber DECIMAL(10,2) COMMENT '膳食纤维(g)',
    remarks VARCHAR(500) COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_record_date (record_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饮食记录表';

-- 运动记录表
DROP TABLE IF EXISTS exercise_record;
CREATE TABLE exercise_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    record_date DATETIME NOT NULL COMMENT '记录日期',
    exercise_type VARCHAR(50) NOT NULL COMMENT '运动类型',
    duration INT COMMENT '运动时长(分钟)',
    calories_burned DECIMAL(10,2) COMMENT '消耗热量(kcal)',
    intensity TINYINT DEFAULT 2 COMMENT '运动强度：1-低，2-中，3-高',
    avg_heart_rate INT COMMENT '平均心率(次/分)',
    max_heart_rate INT COMMENT '最高心率(次/分)',
    distance DECIMAL(10,2) COMMENT '距离(公里)',
    steps INT COMMENT '步数',
    remarks VARCHAR(500) COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_record_date (record_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运动记录表';

-- =============================================
-- 4. 用药提醒相关表
-- =============================================

-- 用药记录表
DROP TABLE IF EXISTS medication;
CREATE TABLE medication (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    drug_name VARCHAR(100) NOT NULL COMMENT '药品名称',
    specification VARCHAR(100) COMMENT '药品规格',
    dosage VARCHAR(100) COMMENT '服用剂量',
    frequency TINYINT DEFAULT 1 COMMENT '服用频率：1-每日一次，2-每日两次，3-每日三次，4-隔日一次，5-每周一次',
    take_times VARCHAR(100) COMMENT '服用时间(多个用逗号分隔)',
    start_date DATETIME COMMENT '开始日期',
    end_date DATETIME COMMENT '结束日期',
    instructions TEXT COMMENT '服用说明',
    enable_reminder TINYINT DEFAULT 1 COMMENT '是否启用提醒：0-否，1-是',
    status TINYINT DEFAULT 1 COMMENT '状态：0-停用，1-使用中',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用药记录表';

-- 用药提醒表
DROP TABLE IF EXISTS medication_reminder;
CREATE TABLE medication_reminder (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '提醒ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    medication_id BIGINT NOT NULL COMMENT '用药记录ID',
    reminder_time DATETIME NOT NULL COMMENT '提醒时间',
    drug_name VARCHAR(100) NOT NULL COMMENT '药品名称',
    dosage VARCHAR(100) COMMENT '服用剂量',
    status TINYINT DEFAULT 0 COMMENT '提醒状态：0-待提醒，1-已提醒，2-已确认，3-已忽略',
    confirm_time DATETIME COMMENT '确认时间',
    remarks VARCHAR(500) COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_reminder_time (reminder_time),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用药提醒表';

-- =============================================
-- 5. 体检报告相关表
-- =============================================

-- 体检报告表
DROP TABLE IF EXISTS medical_report;
CREATE TABLE medical_report (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '报告ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(200) NOT NULL COMMENT '报告标题',
    institution VARCHAR(200) COMMENT '体检机构',
    examination_date DATETIME COMMENT '体检日期',
    report_type TINYINT DEFAULT 1 COMMENT '报告类型：1-常规体检，2-专项检查，3-复查报告',
    file_path VARCHAR(500) COMMENT '原始文件存储路径',
    file_name VARCHAR(200) COMMENT '文件名称',
    file_size BIGINT COMMENT '文件大小(字节)',
    ocr_text TEXT COMMENT 'OCR识别后的文本内容',
    structured_data TEXT COMMENT '结构化数据(JSON格式)',
    conclusion TEXT COMMENT '整体结论',
    doctor_advice TEXT COMMENT '医生建议',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待处理，1-已识别，2-已归档',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_examination_date (examination_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='体检报告表';

-- =============================================
-- 6. 健康评估与预警相关表
-- =============================================

-- 预警规则表
DROP TABLE IF EXISTS alert_rule;
CREATE TABLE alert_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '规则ID',
    rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
    rule_code VARCHAR(50) NOT NULL COMMENT '规则编码',
    alert_type TINYINT NOT NULL COMMENT '预警类型：1-血压异常，2-血糖异常，3-心率异常，4-体温异常，5-血氧异常，6-体重异常',
    data_field VARCHAR(50) NOT NULL COMMENT '数据字段：systolicPressure, diastolicPressure, heartRate, temperature, oxygenSaturation, bloodGlucose, weight',
    operator VARCHAR(20) NOT NULL COMMENT '比较运算符：gt, lt, gte, lte, eq, ne, between',
    threshold_value VARCHAR(100) COMMENT '阈值（多个用逗号分隔）',
    threshold_max VARCHAR(100) COMMENT '最大阈值（用于between）',
    alert_level TINYINT DEFAULT 2 COMMENT '预警级别：1-轻度，2-中度，3-重度',
    alert_title VARCHAR(200) COMMENT '预警标题模板',
    alert_content VARCHAR(500) COMMENT '预警内容模板',
    reference_range VARCHAR(100) COMMENT '参考范围',
    enabled TINYINT DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
    sort_order INT DEFAULT 0 COMMENT '排序顺序',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_rule_code (rule_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预警规则表';

-- 初始化预警规则数据
INSERT INTO alert_rule (rule_name, rule_code, alert_type, data_field, operator, threshold_value, threshold_max, alert_level, alert_title, alert_content, reference_range, enabled, sort_order) VALUES
('收缩压过高', 'SYSTOLIC_PRESSURE_HIGH', 1, 'systolicPressure', 'gt', '140', NULL, 3, '血压异常警告', '您的最近血压测量值为{value} mmHg，收缩压超出正常范围(≤140 mmHg)，建议及时就医检查。', '≤140 mmHg', 1, 1),
('舒张压过高', 'DIASTOLIC_PRESSURE_HIGH', 1, 'diastolicPressure', 'gt', '90', NULL, 3, '血压异常警告', '您的最近血压测量值为{value} mmHg，舒张压超出正常范围(≤90 mmHg)，建议及时就医检查。', '≤90 mmHg', 1, 2),
('收缩压偏低', 'SYSTOLIC_PRESSURE_LOW', 1, 'systolicPressure', 'lt', '90', NULL, 2, '血压偏低提醒', '您的最近血压测量值为{value} mmHg，收缩压偏低(≥90 mmHg)，请注意休息。', '≥90 mmHg', 1, 3),
('舒张压偏低', 'DIASTOLIC_PRESSURE_LOW', 1, 'diastolicPressure', 'lt', '60', NULL, 2, '血压偏低提醒', '您的最近血压测量值为{value} mmHg，舒张压偏低(≥60 mmHg)，请注意休息。', '≥60 mmHg', 1, 4),
('心率过快', 'HEART_RATE_HIGH', 3, 'heartRate', 'gt', '100', NULL, 2, '心率过快警告', '您的最近心率测量值为{value} 次/分，超出正常范围(60-100 次/分)，请注意休息。', '60-100 次/分', 1, 5),
('心率过缓', 'HEART_RATE_LOW', 3, 'heartRate', 'lt', '60', NULL, 2, '心率过缓提醒', '您的最近心率测量值为{value} 次/分，低于正常范围(60-100 次/分)。', '60-100 次/分', 1, 6),
('血糖偏高', 'BLOOD_GLUCOSE_HIGH', 2, 'bloodGlucose', 'gt', '7.0', NULL, 3, '血糖异常警告', '您的最近血糖测量值为{value} mmol/L，超出正常范围(3.9-6.1 mmol/L)，请注意控制饮食。', '3.9-6.1 mmol/L', 1, 7),
('血糖偏低', 'BLOOD_GLUCOSE_LOW', 2, 'bloodGlucose', 'lt', '3.9', NULL, 2, '血糖偏低提醒', '您的最近血糖测量值为{value} mmol/L，低于正常范围(3.9-6.1 mmol/L)，请及时补充能量。', '3.9-6.1 mmol/L', 1, 8),
('体温过高', 'TEMPERATURE_HIGH', 4, 'temperature', 'gt', '37.3', NULL, 2, '体温异常警告', '您的最近体温测量值为{value} °C，超出正常范围(36.1-37.2 °C)，可能有发热症状。', '36.1-37.2 °C', 1, 9),
('体温过低', 'TEMPERATURE_LOW', 4, 'temperature', 'lt', '36.1', NULL, 2, '体温偏低提醒', '您的最近体温测量值为{value} °C，低于正常范围(36.1-37.2 °C)，请注意保暖。', '36.1-37.2 °C', 1, 10),
('血氧偏低', 'OXYGEN_SATURATION_LOW', 3, 'oxygenSaturation', 'lt', '95', NULL, 3, '血氧饱和度异常', '您的最近血氧饱和度为{value}%，低于正常范围(≥95%)，请注意呼吸状态。', '≥95%', 1, 11),
('体重偏胖', 'WEIGHT_OVER', 6, 'weight', 'gt', '100', NULL, 2, '体重提醒', '您的体重为{value} kg，请注意控制体重。', '参考标准', 1, 12);

-- 健康评估表
DROP TABLE IF EXISTS health_assessment;
CREATE TABLE health_assessment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '评估ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    assessment_date DATETIME NOT NULL COMMENT '评估日期',
    assessment_type TINYINT DEFAULT 1 COMMENT '评估类型：1-日常评估，2-月度评估，3-年度评估，4-专项评估',
    overall_score INT COMMENT '整体健康评分(0-100)',
    blood_pressure_status TINYINT DEFAULT 1 COMMENT '血压状态：1-正常，2-偏高，3-偏低',
    blood_glucose_status TINYINT DEFAULT 1 COMMENT '血糖状态：1-正常，2-偏高，3-偏低',
    weight_status TINYINT DEFAULT 1 COMMENT '体重状态：1-正常，2-偏胖，3-偏瘦',
    exercise_status TINYINT DEFAULT 1 COMMENT '运动状态：1-达标，2-不足',
    diet_status TINYINT DEFAULT 1 COMMENT '饮食状态：1-合理，2-不合理',
    sleep_status TINYINT DEFAULT 1 COMMENT '睡眠状态：1-良好，2-一般，3-较差',
    main_issues TEXT COMMENT '主要健康问题',
    suggestions TEXT COMMENT '健康建议',
    risk_level TINYINT DEFAULT 1 COMMENT '风险等级：1-低风险，2-中风险，3-高风险',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_assessment_date (assessment_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康评估表';

-- 健康预警表
DROP TABLE IF EXISTS health_alert;
CREATE TABLE health_alert (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '预警ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    alert_type TINYINT NOT NULL COMMENT '预警类型：1-血压异常，2-血糖异常，3-心率异常，4-体温异常，5-用药提醒，6-运动不足',
    alert_level TINYINT DEFAULT 2 COMMENT '预警级别：1-轻度，2-中度，3-重度',
    title VARCHAR(200) NOT NULL COMMENT '预警标题',
    content TEXT COMMENT '预警内容',
    related_id BIGINT COMMENT '关联数据ID',
    related_type VARCHAR(50) COMMENT '关联数据类型',
    alert_value VARCHAR(100) COMMENT '预警值',
    reference_range VARCHAR(100) COMMENT '参考范围',
    status TINYINT DEFAULT 0 COMMENT '状态：0-未读，1-已读，2-已处理，3-已忽略',
    process_time DATETIME COMMENT '处理时间',
    process_remark TEXT COMMENT '处理备注',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_status (status),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康预警表';

-- =============================================
-- 7. 医生咨询相关表
-- =============================================

-- 咨询会话表
DROP TABLE IF EXISTS consultation;
CREATE TABLE consultation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '咨询ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    doctor_id BIGINT NOT NULL COMMENT '医生ID',
    title VARCHAR(200) NOT NULL COMMENT '咨询标题',
    consultation_type TINYINT DEFAULT 1 COMMENT '咨询类型：1-健康咨询，2-用药咨询，3-报告解读，4-随访咨询',
    question TEXT COMMENT '问题描述',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待接诊，1-咨询中，2-已完成，3-已取消',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    doctor_reply TEXT COMMENT '医生回复',
    rating TINYINT COMMENT '评分(1-5星)',
    review TEXT COMMENT '评价内容',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_doctor_id (doctor_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='咨询会话表';

-- 咨询消息表
DROP TABLE IF EXISTS consultation_message;
CREATE TABLE consultation_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '消息ID',
    consultation_id BIGINT NOT NULL COMMENT '咨询会话ID',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    sender_type TINYINT NOT NULL COMMENT '发送者类型：1-用户，2-医生',
    message_type TINYINT DEFAULT 1 COMMENT '消息类型：1-文本，2-图片，3-文件，4-系统消息',
    content TEXT COMMENT '消息内容',
    attachment_url VARCHAR(500) COMMENT '附件URL',
    attachment_name VARCHAR(200) COMMENT '附件名称',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
    read_time DATETIME COMMENT '读取时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_consultation_id (consultation_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='咨询消息表';

-- =============================================
-- 创建索引优化查询
-- =============================================

-- 体征数据索引
CREATE INDEX idx_vitals_user_record ON vital_signs(user_id, record_time);

-- 预警索引
CREATE INDEX idx_alert_user_status ON health_alert(user_id, status);

-- 用药提醒索引
CREATE INDEX idx_reminder_time_status ON medication_reminder(reminder_time, status);

-- 咨询消息索引
CREATE INDEX idx_message_consultation_time ON consultation_message(consultation_id, create_time);
