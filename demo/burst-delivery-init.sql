-- 爆裂送活动相关表初始化

-- 爆裂送活动表
CREATE TABLE IF NOT EXISTS `burst_delivery` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `setmeal_id` bigint(20) DEFAULT NULL COMMENT '套餐id',
  `name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '活动名称',
  `description` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '活动描述',
  `image` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '图片',
  `original_price` decimal(10,2) DEFAULT NULL COMMENT '原价',
  `activity_price` decimal(10,2) DEFAULT NULL COMMENT '活动价',
  `status` int(11) DEFAULT '1' COMMENT '状态 0:停用 1:启用',
  `stock` int(11) DEFAULT '0' COMMENT '库存',
  `sold_count` int(11) DEFAULT '0' COMMENT '已售数量',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='爆裂送活动表';

-- 盲盒活动表
CREATE TABLE IF NOT EXISTS `blind_box` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '活动名称',
  `description` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '活动描述',
  `image` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '图片',
  `price` decimal(10,2) DEFAULT NULL COMMENT '价格',
  `status` int(11) DEFAULT '1' COMMENT '状态 0:停用 1:启用',
  `stock` int(11) DEFAULT '0' COMMENT '库存',
  `sold_count` int(11) DEFAULT '0' COMMENT '已售数量',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='盲盒活动表';

-- 盲盒奖品表
CREATE TABLE IF NOT EXISTS `blind_box_prize` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `blind_box_id` bigint(20) NOT NULL COMMENT '盲盒活动id',
  `setmeal_id` bigint(20) DEFAULT NULL COMMENT '套餐id',
  `name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '奖品名称',
  `image` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '图片',
  `price` decimal(10,2) DEFAULT NULL COMMENT '原价',
  `probability` int(11) DEFAULT '0' COMMENT '中奖概率(权重)',
  `stock` int(11) DEFAULT '0' COMMENT '库存',
  `status` int(11) DEFAULT '1' COMMENT '状态 0:停用 1:启用',
  PRIMARY KEY (`id`),
  KEY `idx_blind_box_id` (`blind_box_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='盲盒奖品表';

-- 插入演示数据 - 爆裂送活动
INSERT INTO `burst_delivery` (`setmeal_id`, `name`, `description`, `original_price`, `activity_price`, `status`, `stock`, `sold_count`) VALUES
(1, '华莱士双人套餐', '香辣鸡腿堡*2 + 薯条*2 + 可乐*2，超值组合！', 68.00, 39.90, 1, 50, 123),
(2, '肥婆婆招牌牛肉面套餐', '招牌牛肉面 + 卤蛋 + 小菜，地道美味！', 45.00, 28.80, 1, 30, 89),
(3, '肯德基全家桶', '5块炸鸡 + 3对鸡翅 + 2份薯条 + 4杯可乐，全家共享！', 128.00, 89.90, 1, 20, 45),
(4, '必胜客双人披萨套餐', '9寸超级至尊披萨 + 鸡翅 + 2杯饮料，浪漫约会首选！', 158.00, 99.90, 1, 15, 32),
(5, '星巴克下午茶套餐', '拿铁咖啡 + 提拉米苏蛋糕，悠闲下午茶时光！', 68.00, 45.00, 1, 100, 200);

-- 插入演示数据 - 盲盒活动
INSERT INTO `blind_box` (`name`, `description`, `price`, `status`, `stock`, `sold_count`) VALUES
('惊喜盲盒', '仅需9.9元，抽取超值外卖套餐！', 9.90, 1, 100, 56);

-- 插入演示数据 - 盲盒奖品
INSERT INTO `blind_box_prize` (`blind_box_id`, `setmeal_id`, `name`, `price`, `probability`, `stock`, `status`) VALUES
(1, 1, '华莱士豪华套餐', 35.00, 30, 100, 1),
(1, 2, '肥婆婆招牌套餐', 30.00, 25, 100, 1),
(1, 3, '肯德基全家桶', 88.00, 20, 50, 1),
(1, 4, '必胜客披萨套餐', 99.00, 15, 30, 1),
(1, 5, '星巴克咖啡两杯', 68.00, 10, 80, 1);
