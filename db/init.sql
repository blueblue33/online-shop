-- ==========================================
-- 网上商品销售系统 - 数据库初始化脚本
-- ==========================================

CREATE DATABASE IF NOT EXISTS online_shop
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;
USE online_shop;

-- ==========================================
-- 1. 用户表
-- ==========================================
DROP TABLE IF EXISTS comment;
DROP TABLE IF EXISTS order_item;
DROP TABLE IF EXISTS `order`;
DROP TABLE IF EXISTS cart_item;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS user;

CREATE TABLE user (
    id          BIGINT         NOT NULL AUTO_INCREMENT  COMMENT '用户ID',
    username    VARCHAR(50)    NOT NULL                 COMMENT '用户名',
    password    VARCHAR(255)   NOT NULL                 COMMENT '密码 (BCrypt)',
    real_name   VARCHAR(50)    DEFAULT NULL             COMMENT '真实姓名',
    phone       VARCHAR(20)    DEFAULT NULL             COMMENT '电话',
    email       VARCHAR(100)   DEFAULT NULL             COMMENT '邮箱',
    address     VARCHAR(255)   DEFAULT NULL             COMMENT '地址',
    role        TINYINT        DEFAULT 0                COMMENT '0=普通用户 1=管理员',
    create_time DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ==========================================
-- 2. 分类表
-- ==========================================
CREATE TABLE category (
    id          BIGINT         NOT NULL AUTO_INCREMENT  COMMENT '分类ID',
    name        VARCHAR(50)    NOT NULL                 COMMENT '分类名称',
    description VARCHAR(255)   DEFAULT NULL             COMMENT '分类描述',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- ==========================================
-- 3. 商品表
-- ==========================================
CREATE TABLE product (
    id               BIGINT         NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    name             VARCHAR(100)   NOT NULL                COMMENT '商品名称',
    description      TEXT                                    COMMENT '商品描述',
    price            DECIMAL(10,2)  NOT NULL                COMMENT '价格',
    stock            INT            DEFAULT 0               COMMENT '库存',
    category_id      BIGINT         DEFAULT NULL            COMMENT '分类ID',
    production_place VARCHAR(100)   DEFAULT NULL            COMMENT '产地',
    image            VARCHAR(255)   DEFAULT NULL            COMMENT '图片URL',
    is_hot           TINYINT        DEFAULT 0               COMMENT '是否热门推荐',
    create_time      DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '上架时间',
    PRIMARY KEY (id),
    KEY idx_category_id (category_id),
    KEY idx_name (name),
    KEY idx_production_place (production_place),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- ==========================================
-- 4. 购物车表
-- ==========================================
CREATE TABLE cart_item (
    id          BIGINT  NOT NULL AUTO_INCREMENT COMMENT '购物车项ID',
    user_id     BIGINT  NOT NULL                COMMENT '用户ID',
    product_id  BIGINT  NOT NULL                COMMENT '商品ID',
    quantity    INT     DEFAULT 1               COMMENT '数量',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_product (user_id, product_id),
    KEY idx_user_id (user_id),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES user(id),
    CONSTRAINT fk_cart_product FOREIGN KEY (product_id) REFERENCES product(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- ==========================================
-- 5. 订单表
-- ==========================================
CREATE TABLE `order` (
    id               BIGINT         NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    order_no         VARCHAR(32)    NOT NULL                COMMENT '订单编号',
    user_id          BIGINT         NOT NULL                COMMENT '用户ID',
    total_amount     DECIMAL(10,2)  NOT NULL                COMMENT '总金额',
    status           TINYINT        DEFAULT 0               COMMENT '0=待付款 1=已付款 2=已发货 3=已完成 4=已取消',
    receiver_name    VARCHAR(50)    DEFAULT NULL            COMMENT '收货人',
    receiver_phone   VARCHAR(20)    DEFAULT NULL            COMMENT '收货电话',
    receiver_address VARCHAR(255)   DEFAULT NULL            COMMENT '收货地址',
    create_time      DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user_id (user_id),
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ==========================================
-- 6. 订单明细表
-- ==========================================
CREATE TABLE order_item (
    id           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    order_id     BIGINT         NOT NULL                COMMENT '订单ID',
    product_id   BIGINT         NOT NULL                COMMENT '商品ID',
    product_name VARCHAR(100)   NOT NULL                COMMENT '商品名称(冗余)',
    price        DECIMAL(10,2)  NOT NULL                COMMENT '单价(冗余)',
    quantity     INT            NOT NULL                COMMENT '数量',
    PRIMARY KEY (id),
    KEY idx_order_id (order_id),
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES `order`(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- ==========================================
-- 7. 评论表
-- ==========================================
CREATE TABLE comment (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    user_id     BIGINT      NOT NULL                COMMENT '用户ID',
    product_id  BIGINT      NOT NULL                COMMENT '商品ID',
    content     TEXT                                COMMENT '评论内容',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    PRIMARY KEY (id),
    KEY idx_product_id (product_id),
    CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES user(id),
    CONSTRAINT fk_comment_product FOREIGN KEY (product_id) REFERENCES product(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- ==========================================
-- 测试数据
-- ==========================================

-- 管理员 (密码: admin123  BCrypt: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh — let me use a simpler one)
-- 密码明文都是 123456，BCrypt 加密
INSERT INTO user (username, password, real_name, phone, email, address, role) VALUES
('admin',    '$2a$10$JljwpNsCGu8qbfS9djRu0.tJJFSFiTMnL9A5B9YkqaE88kzyQ2zaa', '系统管理员', '13800000000', 'admin@shop.com',  '北京市朝阳区', 1),
('zhangsan', '$2a$10$JljwpNsCGu8qbfS9djRu0.tJJFSFiTMnL9A5B9YkqaE88kzyQ2zaa', '张三',      '13800000001', 'zhangsan@test.com', '上海市浦东新区', 0),
('lisi',     '$2a$10$JljwpNsCGu8qbfS9djRu0.tJJFSFiTMnL9A5B9YkqaE88kzyQ2zaa', '李四',      '13800000002', 'lisi@test.com',     '广州市天河区', 0);

INSERT INTO category (name, description) VALUES
('手机数码', '手机、平板、数码配件等'),
('电脑办公', '笔记本、台式机、办公设备'),
('家用电器', '冰箱、洗衣机、空调等家电'),
('食品饮料', '零食、饮料、粮油调味'),
('服装鞋帽', '男装、女装、鞋靴、配饰');

INSERT INTO product (name, description, price, stock, category_id, production_place, image, is_hot, create_time) VALUES
('苹果 iPhone 15',         'A17 Pro 芯片，4800万像素摄像头，钛金属设计',                            6999.00, 100, 1, '广东深圳',  'https://picsum.photos/400/400?random=1',  1, NOW()),
('华为 Mate 60 Pro',       '麒麟9000S芯片，卫星通话，超强拍照',                                    6499.00, 80,  1, '广东深圳',  'https://picsum.photos/400/400?random=2',  1, NOW()),
('小米14 Ultra',           '徕卡光学，骁龙8Gen3，专业影像旗舰',                                     4999.00, 150, 1, '北京',      'https://picsum.photos/400/400?random=3',  1, NOW()),
('联想 ThinkPad X1',       '第13代酷睿i7，16GB内存，1TB固态硬盘',                                  8999.00, 50,  2, '上海',      'https://picsum.photos/400/400?random=4',  1, NOW()),
('MacBook Air 15寸',       'M2芯片，15.3寸Liquid Retina显示屏',                                  10499.00, 40, 2, '广东深圳',  'https://picsum.photos/400/400?random=5',  1, NOW()),
('海尔冰箱 BCD-500',       '500升对开门，风冷无霜，一级能效',                                       3299.00, 60,  3, '山东青岛',  'https://picsum.photos/400/400?random=6',  1, NOW()),
('格力空调 KFR-35GW',      '1.5匹变频冷暖，一级能效，自清洁',                                       2899.00, 70,  3, '广东珠海',  'https://picsum.photos/400/400?random=7',  0, NOW()),
('三只松鼠坚果礼盒',       '每日坚果750g，混合坚果仁大礼包',                                         89.00,   500, 4, '安徽芜湖',  'https://picsum.photos/400/400?random=8',  1, NOW()),
('安踏运动跑鞋',           '男女同款轻便减震跑步鞋，透气网面',                                       329.00,  200, 5, '福建泉州',  'https://picsum.photos/400/400?random=9',  0, NOW()),
('美的电饭煲 MB-FB40',     '4升容量，IH电磁加热，24小时预约',                                       399.00,  120, 3, '广东佛山',  'https://picsum.photos/400/400?random=10', 1, NOW()),
('华为平板 MatePad Pro',   '11英寸OLED屏，鸿蒙系统，多设备协同',                                   3299.00, 90, 1, '广东深圳', 'https://picsum.photos/400/400?random=11',  0, NOW()),
('戴尔显示器 U2723QE',     '27寸4K分辨率，IPS面板，Type-C 90W充电',                                 3299.00, 45, 2, '福建厦门', 'https://picsum.photos/400/400?random=12',  0, NOW());
