create table if not exists book_category
(
    category_id   int auto_increment comment '分类ID'
        primary key,
    category_name varchar(50)   not null comment '分类名称',
    parent_id     int default 0 null comment '父分类ID(0为顶级)'
)
    comment '图书分类表';

create table if not exists book
(
    book_id     int auto_increment comment '图书ID'
        primary key,
    book_name   varchar(200)                                      not null comment '图书名称',
    category_id int                                               not null comment '所属分类',
    author      varchar(100)                                      not null comment '作者',
    publisher   varchar(100)                                      null comment '出版社',
    price       decimal(10, 2)                                    not null comment '售价',
    stock       int          default 0                            not null comment '库存',
    cover_image varchar(255) default '../images/book_default.png' null comment '封面图片',
    description text                                              null comment '图书描述',
    constraint book_ibfk_1
        foreign key (category_id) references book_category (category_id)
)
    comment '图书信息表';

create index category_id
    on book (category_id);

create table if not exists user
(
    user_id     int auto_increment comment '用户ID'
        primary key,
    username    varchar(50)                                         not null comment '用户名',
    password    varchar(100)                                        not null comment '密码(加密存储)',
    nickname    varchar(50)                                         null comment '昵称',
    avatar      varchar(255) default '../images/avatar_default.png' null comment '头像地址',
    role        tinyint      default 0                              not null comment '角色 0-普通用户 1-管理员',
    create_time datetime     default CURRENT_TIMESTAMP              null comment '创建时间',
    constraint username
        unique (username)
)
    comment '用户表';

create table if not exists address
(
    address_id   int auto_increment comment '地址ID'
        primary key,
    user_id      int               not null comment '用户ID',
    receiver     varchar(50)       not null comment '收货人',
    phone        varchar(20)       not null comment '电话',
    full_address varchar(255)      not null comment '完整地址',
    is_default   tinyint default 0 null comment '是否默认 0-否 1-是',
    constraint address_ibfk_1
        foreign key (user_id) references user (user_id)
)
    comment '收货地址表';

create index user_id
    on address (user_id);

create table if not exists cart
(
    cart_id  int auto_increment comment '购物车ID'
        primary key,
    user_id  int               not null comment '用户ID',
    book_id  int               not null comment '图书ID',
    quantity int     default 1 not null comment '数量',
    checked  tinyint default 1 null comment '是否选中 0-否 1-是',
    constraint uk_user_book
        unique (user_id, book_id),
    constraint cart_ibfk_1
        foreign key (user_id) references user (user_id),
    constraint cart_ibfk_2
        foreign key (book_id) references book (book_id)
)
    comment '购物车表';

create index book_id
    on cart (book_id);

create table if not exists `order`
(
    order_id     int auto_increment comment '订单ID'
        primary key,
    order_no     varchar(50)                              not null comment '订单编号',
    user_id      int                                      not null comment '用户ID',
    address_id   int                                      not null comment '地址ID',
    total_amount decimal(10, 2)                           not null comment '订单总金额(=实付金额)',
    freight      decimal(10, 2) default 0.00              null comment '运费',
    pay_type     tinyint                                  null comment '支付方式 1-微信 2-支付宝',
    order_status tinyint                                  not null comment '状态 0-待付款 1-待发货 2-待收货 3-已完成',
    create_time  datetime       default CURRENT_TIMESTAMP null comment '创建时间',
    constraint order_no
        unique (order_no),
    constraint order_ibfk_1
        foreign key (user_id) references user (user_id),
    constraint order_ibfk_2
        foreign key (address_id) references address (address_id)
)
    comment '订单表';

create index address_id
    on `order` (address_id);

create index user_id
    on `order` (user_id);

create table if not exists order_item
(
    item_id     int auto_increment comment '订单项ID'
        primary key,
    order_id    int            not null comment '订单ID',
    book_id     int            not null comment '图书ID',
    book_name   varchar(200)   not null comment '图书名称',
    cover_image varchar(255)   null comment '封面图片',
    price       decimal(10, 2) not null comment '购买单价',
    quantity    int            not null comment '数量',
    total_price decimal(10, 2) not null comment '小计金额',
    constraint order_item_ibfk_1
        foreign key (order_id) references `order` (order_id),
    constraint order_item_ibfk_2
        foreign key (book_id) references book (book_id)
)
    comment '订单项表';

create index book_id
    on order_item (book_id);

create index order_id
    on order_item (order_id);

