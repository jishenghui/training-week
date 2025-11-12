-- 创建数据库
CREATE DATABASE IF NOT EXISTS simple_book_mall;
USE simple_book_mall;

-- 设置字符集
SET NAMES utf8mb4;

-- 1. 用户表（含管理员和普通用户分组）
CREATE TABLE user
(
    user_id     INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码(加密存储)',
    nickname    VARCHAR(50) COMMENT '昵称',
    avatar      VARCHAR(255)          DEFAULT '../images/avatar_default.png' COMMENT '头像地址',
    role        TINYINT      NOT NULL DEFAULT 0 COMMENT '角色 0-普通用户 1-管理员',
    -- 简化：去除等级、状态、邮箱等非必要字段
    create_time DATETIME              DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

-- 2. 图书分类表（与图书信息合并核心字段）
CREATE TABLE book_category
(
    category_id   INT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    category_name VARCHAR(50) NOT NULL COMMENT '分类名称',
    parent_id     INT DEFAULT 0 COMMENT '父分类ID(0为顶级)'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='图书分类表';

-- 3. 图书信息表
CREATE TABLE book
(
    book_id     INT PRIMARY KEY AUTO_INCREMENT COMMENT '图书ID',
    book_name   VARCHAR(200)   NOT NULL COMMENT '图书名称',
    category_id INT            NOT NULL COMMENT '所属分类',
    author      VARCHAR(100)   NOT NULL COMMENT '作者',
    publisher   VARCHAR(100) COMMENT '出版社',
    price       DECIMAL(10, 2) NOT NULL COMMENT '售价',
    stock       INT            NOT NULL DEFAULT 0 COMMENT '库存',
    cover_image VARCHAR(255)            DEFAULT '../images/book_default.png' COMMENT '封面图片',
    description TEXT COMMENT '图书描述',
    -- 简化：去除ISBN、出版日期等非核心字段
    FOREIGN KEY (category_id) REFERENCES book_category (category_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='图书信息表';

-- 4. 收货地址表
CREATE TABLE address
(
    address_id   INT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
    user_id      INT          NOT NULL COMMENT '用户ID',
    receiver     VARCHAR(50)  NOT NULL COMMENT '收货人',
    phone        VARCHAR(20)  NOT NULL COMMENT '电话',
    full_address VARCHAR(255) NOT NULL COMMENT '完整地址',
    is_default   TINYINT DEFAULT 0 COMMENT '是否默认 0-否 1-是',
    -- 简化：去除时间和逻辑删除
    FOREIGN KEY (user_id) REFERENCES user (user_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='收货地址表';

-- 5. 购物车表
CREATE TABLE cart
(
    cart_id  INT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车ID',
    user_id  INT NOT NULL COMMENT '用户ID',
    book_id  INT NOT NULL COMMENT '图书ID',
    quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
    checked  TINYINT      DEFAULT 1 COMMENT '是否选中 0-否 1-是',
    -- 简化：去除时间字段
    UNIQUE KEY uk_user_book (user_id, book_id),
    FOREIGN KEY (user_id) REFERENCES user (user_id),
    FOREIGN KEY (book_id) REFERENCES book (book_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='购物车表';

-- 6. 订单表
CREATE TABLE `order`
(
    order_id     INT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no     VARCHAR(50)    NOT NULL UNIQUE COMMENT '订单编号',
    user_id      INT            NOT NULL COMMENT '用户ID',
    address_id   INT            NOT NULL COMMENT '地址ID',
    total_amount DECIMAL(10, 2) NOT NULL COMMENT '订单总金额(=实付金额)',
    freight      DECIMAL(10, 2) DEFAULT 0 COMMENT '运费',
    pay_type     TINYINT COMMENT '支付方式 1-微信 2-支付宝',
    order_status TINYINT        NOT NULL COMMENT '状态 0-待付款 1-待发货 2-待收货 3-已完成',
    create_time  DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    -- 简化：去除折扣相关字段
    FOREIGN KEY (user_id) REFERENCES user (user_id),
    FOREIGN KEY (address_id) REFERENCES address (address_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='订单表';

-- 7. 订单项表
CREATE TABLE order_item
(
    item_id     INT PRIMARY KEY AUTO_INCREMENT COMMENT '订单项ID',
    order_id    INT            NOT NULL COMMENT '订单ID',
    book_id     INT            NOT NULL COMMENT '图书ID',
    book_name   VARCHAR(200)   NOT NULL COMMENT '图书名称',
    cover_image VARCHAR(255) COMMENT '封面图片',
    price       DECIMAL(10, 2) NOT NULL COMMENT '购买单价',
    quantity    INT            NOT NULL COMMENT '数量',
    total_price DECIMAL(10, 2) NOT NULL COMMENT '小计金额',
    FOREIGN KEY (order_id) REFERENCES `order` (order_id),
    FOREIGN KEY (book_id) REFERENCES book (book_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='订单项表';


-- 插入测试数据
-- 1. 用户数据（管理员：admin/123456；普通用户：user1/123456）
INSERT INTO user (username, password, nickname, avatar, role)
VALUES ('admin', '123456', '管理员', '../images/admin_avatar.png', 1),
       ('user1', '123456', '普通用户', '../images/user1_avatar.png', 0);

-- 2. 图书分类数据
INSERT INTO book_category (category_name, parent_id)
VALUES ('文学', 0),
       ('科幻', 0),
       ('编程', 0),
       ('中国文学', 0),
       ('外国文学', 0),
       ('玄幻',0);

-- 3. 图书数据
INSERT INTO book (book_name, category_id, author, publisher, price, stock, cover_image, description)
VALUES ('三体', 2, '刘慈欣', '重庆出版社', 58.00, 100, '../images/santi.png', '著名科幻小说'),
       ('Python编程', 3, '张三', '机械工业出版社', 79.00, 50, '../images/python.png', '入门级编程教材'),
       ('红楼梦', 4, '曹雪芹', '人民文学出版社', 49.80, 80, '../images/hongloumeng.png', '中国古典名著');

-- 4. 收货地址数据
INSERT INTO address (user_id, receiver, phone, full_address, is_default)
VALUES (2, '张三', '13800138000', '北京市海淀区XX街道XX号', 1),
       (2, '张三', '13900139000', '上海市浦东新区XX路XX号', 0);

-- 5. 购物车数据
INSERT INTO cart (user_id, book_id, quantity, checked)
VALUES (2, 1, 2, 1),
       (2, 3, 1, 1);

-- 6. 订单数据
INSERT INTO `order` (order_no, user_id, address_id, total_amount, freight, pay_type, order_status)
VALUES ('20231110001', 2, 1, 166.80, 10.00, 1, 3);

-- 7. 订单项数据
INSERT INTO order_item (order_id, book_id, book_name, cover_image, price, quantity, total_price)
VALUES (1, 1, '三体', '../images/santi.png', 58.00, 2, 116.00),
       (1, 3, '红楼梦', '../images/hongloumeng.png', 49.80, 1, 49.80);


