-- =====================================================================
-- 旅游攻略系统 数据库建表脚本
-- 数据库：MySQL 8.0+  字符集：utf8mb4
-- 说明：共 11 张表，覆盖 用户(N)、攻略(1)、路线节点(N)、标签(N)、
--       收藏(M:N)、浏览记录(N)、评论(N)、景区(N)、分类(1:N) 等关系
-- =====================================================================
CREATE DATABASE IF NOT EXISTS travel_guide
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE travel_guide;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS comment;
DROP TABLE IF EXISTS browse_record;
DROP TABLE IF EXISTS favorite;
DROP TABLE IF EXISTS route_node;
DROP TABLE IF EXISTS guide_tag;
DROP TABLE IF EXISTS guide;
DROP TABLE IF EXISTS scenic_spot_tag;
DROP TABLE IF EXISTS scenic_spot;
DROP TABLE IF EXISTS tag;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS sys_user;

-- ---------------------------------------------------------------------
-- 1. 用户表
-- ---------------------------------------------------------------------
CREATE TABLE sys_user (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  username    VARCHAR(50)  NOT NULL COMMENT '登录用户名',
  password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
  nickname    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
  avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  email       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  role        VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色：USER普通用户 / ADMIN管理员',
  status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0禁用',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ---------------------------------------------------------------------
-- 2. 景区分类表（地域 / 景区类型 / 适合人群 / 游玩季节）
-- ---------------------------------------------------------------------
CREATE TABLE category (
  id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  name        VARCHAR(50) NOT NULL COMMENT '分类名称',
  type        VARCHAR(20) NOT NULL COMMENT '分类维度：REGION地域/SCENIC_TYPE景区类型/AUDIENCE适合人群/SEASON游玩季节',
  sort        INT         NOT NULL DEFAULT 0 COMMENT '排序值',
  status      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
  created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_category_type_name (type, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景区分类表';

-- ---------------------------------------------------------------------
-- 3. 特点标签表（自然风光 / 人文历史 / 亲子游玩 ...）
-- ---------------------------------------------------------------------
CREATE TABLE tag (
  id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '标签ID',
  name        VARCHAR(50) NOT NULL COMMENT '标签名称',
  sort        INT         NOT NULL DEFAULT 0 COMMENT '排序值',
  status      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
  created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_tag_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='特点标签表';

-- ---------------------------------------------------------------------
-- 4. 景区表（一对多：分类 1 -> N 景区）
-- ---------------------------------------------------------------------
CREATE TABLE scenic_spot (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '景区ID',
  name        VARCHAR(100) NOT NULL COMMENT '景区名称',
  category_id BIGINT       DEFAULT NULL COMMENT '所属分类ID',
  region      VARCHAR(100) DEFAULT NULL COMMENT '所在地区',
  summary     VARCHAR(500) DEFAULT NULL COMMENT '景区概况',
  open_time   VARCHAR(200) DEFAULT NULL COMMENT '开放时间',
  ticket_info VARCHAR(200) DEFAULT NULL COMMENT '门票信息',
  traffic     VARCHAR(500) DEFAULT NULL COMMENT '交通方式',
  tips        VARCHAR(500) DEFAULT NULL COMMENT '游玩注意事项',
  cover_image VARCHAR(255) DEFAULT NULL COMMENT '封面图URL',
  images      TEXT         DEFAULT NULL COMMENT '景区相册：图片URL列表（逗号分隔）',
  views       INT          NOT NULL DEFAULT 0 COMMENT '浏览量',
  status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1上架 0下架',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_scenic_category (category_id),
  KEY idx_scenic_region (region),
  CONSTRAINT fk_scenic_category FOREIGN KEY (category_id) REFERENCES category (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景区表';

-- ---------------------------------------------------------------------
-- 5. 景区-标签 关联表（多对多）
-- ---------------------------------------------------------------------
CREATE TABLE scenic_spot_tag (
  id              BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  scenic_spot_id  BIGINT NOT NULL COMMENT '景区ID',
  tag_id          BIGINT NOT NULL COMMENT '标签ID',
  PRIMARY KEY (id),
  UNIQUE KEY uk_spot_tag (scenic_spot_id, tag_id),
  KEY idx_spt_tag (tag_id),
  CONSTRAINT fk_spt_spot FOREIGN KEY (scenic_spot_id) REFERENCES scenic_spot (id) ON DELETE CASCADE,
  CONSTRAINT fk_spt_tag FOREIGN KEY (tag_id) REFERENCES tag (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景区-标签关联表';

-- ---------------------------------------------------------------------
-- 6. 攻略表（一对多：用户 1 -> N 攻略）
-- ---------------------------------------------------------------------
CREATE TABLE guide (
  id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '攻略ID',
  user_id         BIGINT       NOT NULL COMMENT '作者用户ID',
  title           VARCHAR(150) NOT NULL COMMENT '标题',
  cover_image     VARCHAR(255) DEFAULT NULL COMMENT '封面图URL',
  images          TEXT         DEFAULT NULL COMMENT '攻略相册：图片URL列表（逗号分隔）',
  destination     VARCHAR(100) DEFAULT NULL COMMENT '目的地',
  scenic_spot_id  BIGINT       DEFAULT NULL COMMENT '关联景区ID',
  days            INT          DEFAULT NULL COMMENT '行程天数',
  season          VARCHAR(20)  DEFAULT NULL COMMENT '季节：春/夏/秋/冬/四季皆宜',
  budget_level    VARCHAR(20)  DEFAULT NULL COMMENT '价位：ECONOMY经济型/COMFORT舒适型/LUXURY高端型',
  budget_min      INT          DEFAULT NULL COMMENT '人均预算下限(元)',
  budget_max      INT          DEFAULT NULL COMMENT '人均预算上限(元)',
  travel_type     VARCHAR(50)  DEFAULT NULL COMMENT '出行类型：独自/情侣/亲子/朋友',
  time_type       VARCHAR(30)  DEFAULT NULL COMMENT '时间段：一日游/周末游/长假游',
  summary         VARCHAR(500) DEFAULT NULL COMMENT '摘要',
  content         LONGTEXT     DEFAULT NULL COMMENT '富文本正文',
  views           INT          NOT NULL DEFAULT 0 COMMENT '浏览量',
  favorite_count  INT          NOT NULL DEFAULT 0 COMMENT '收藏数',
  comment_count   INT          NOT NULL DEFAULT 0 COMMENT '评论数',
  status          VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING待审核/PUBLISHED已发布/REJECTED已驳回',
  created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_guide_user (user_id),
  KEY idx_guide_status (status),
  KEY idx_guide_destination (destination),
  KEY idx_guide_scenic (scenic_spot_id),
  KEY idx_guide_budget (budget_level),
  KEY idx_guide_time (time_type),
  KEY idx_guide_season (season),
  CONSTRAINT fk_guide_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
  CONSTRAINT fk_guide_scenic FOREIGN KEY (scenic_spot_id) REFERENCES scenic_spot (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='攻略表';

-- ---------------------------------------------------------------------
-- 7. 攻略-标签 关联表（多对多）
-- ---------------------------------------------------------------------
CREATE TABLE guide_tag (
  id        BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  guide_id  BIGINT NOT NULL COMMENT '攻略ID',
  tag_id    BIGINT NOT NULL COMMENT '标签ID',
  PRIMARY KEY (id),
  UNIQUE KEY uk_guide_tag (guide_id, tag_id),
  KEY idx_gt_tag (tag_id),
  CONSTRAINT fk_gt_guide FOREIGN KEY (guide_id) REFERENCES guide (id) ON DELETE CASCADE,
  CONSTRAINT fk_gt_tag FOREIGN KEY (tag_id) REFERENCES tag (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='攻略-标签关联表';

-- ---------------------------------------------------------------------
-- 8. 路线节点表（一对多：攻略 1 -> N 路线节点）
-- ---------------------------------------------------------------------
CREATE TABLE route_node (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '节点ID',
  guide_id    BIGINT       NOT NULL COMMENT '所属攻略ID',
  seq         INT          NOT NULL DEFAULT 0 COMMENT '节点顺序',
  name        VARCHAR(100) NOT NULL COMMENT '节点名称',
  description VARCHAR(500) DEFAULT NULL COMMENT '节点描述',
  duration    VARCHAR(50)  DEFAULT NULL COMMENT '建议耗时',
  cost        INT          DEFAULT NULL COMMENT '花费(元)',
  tips        VARCHAR(255) DEFAULT NULL COMMENT '小贴士',
  image_url   VARCHAR(255) DEFAULT NULL COMMENT '节点配图URL',
  day         INT          DEFAULT NULL COMMENT '第几天（行程第几天）',
  start_time  VARCHAR(10)  DEFAULT NULL COMMENT '开始时间（HH:mm）',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_node_guide (guide_id),
  CONSTRAINT fk_node_guide FOREIGN KEY (guide_id) REFERENCES guide (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='路线节点表';

-- ---------------------------------------------------------------------
-- 9. 收藏表（多对多：用户 <-> 攻略）
-- ---------------------------------------------------------------------
CREATE TABLE favorite (
  id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  user_id     BIGINT   NOT NULL COMMENT '用户ID',
  guide_id    BIGINT   NOT NULL COMMENT '攻略ID',
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_fav_user_guide (user_id, guide_id),
  KEY idx_fav_guide (guide_id),
  CONSTRAINT fk_fav_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
  CONSTRAINT fk_fav_guide FOREIGN KEY (guide_id) REFERENCES guide (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- ---------------------------------------------------------------------
-- 10. 浏览行为表（隐式反馈：浏览时长、是否完整阅读）
-- ---------------------------------------------------------------------
CREATE TABLE browse_record (
  id            BIGINT   NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  user_id       BIGINT   NOT NULL COMMENT '用户ID',
  guide_id      BIGINT   NOT NULL COMMENT '攻略ID',
  duration      INT      NOT NULL DEFAULT 0 COMMENT '浏览时长(秒)',
  is_full_read  TINYINT  NOT NULL DEFAULT 0 COMMENT '是否完整阅读：1是 0否',
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
  PRIMARY KEY (id),
  KEY idx_browse_user (user_id),
  KEY idx_browse_guide (guide_id),
  CONSTRAINT fk_browse_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
  CONSTRAINT fk_browse_guide FOREIGN KEY (guide_id) REFERENCES guide (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='浏览行为表';

-- ---------------------------------------------------------------------
-- 11. 评论表（一对多：攻略 1 -> N 评论；支持一级回复）
-- ---------------------------------------------------------------------
CREATE TABLE comment (
  id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  user_id     BIGINT        NOT NULL COMMENT '评论用户ID',
  guide_id    BIGINT        NOT NULL COMMENT '攻略ID',
  parent_id   BIGINT        DEFAULT NULL COMMENT '父评论ID（NULL为一级评论）',
  content     VARCHAR(1000) NOT NULL COMMENT '评论内容',
  status      TINYINT       NOT NULL DEFAULT 1 COMMENT '状态：1正常 0隐藏',
  created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (id),
  KEY idx_comment_guide (guide_id),
  KEY idx_comment_user (user_id),
  KEY idx_comment_parent (parent_id),
  CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
  CONSTRAINT fk_comment_guide FOREIGN KEY (guide_id) REFERENCES guide (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

SET FOREIGN_KEY_CHECKS = 1;
