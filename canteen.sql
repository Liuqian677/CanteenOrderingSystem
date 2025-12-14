/*
 Navicat Premium Dump SQL

 Source Server         : mysql5_3308
 Source Server Type    : MySQL
 Source Server Version : 50726 (5.7.26)
 Source Host           : localhost:3308
 Source Schema         : canteen

 Target Server Type    : MySQL
 Target Server Version : 50726 (5.7.26)
 File Encoding         : 65001

 Date: 02/12/2025 17:06:18
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for admins
-- ----------------------------
DROP TABLE IF EXISTS `admins`;
CREATE TABLE `admins`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `username` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `password` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `name` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `role` enum('超级','普通') CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '普通',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 2 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of admins
-- ----------------------------
INSERT INTO `admins` VALUES (1, 'root', '1234', '系统管理员', '超级', '2025-11-19 17:18:01');

-- ----------------------------
-- Table structure for dishes
-- ----------------------------
DROP TABLE IF EXISTS `dishes`;
CREATE TABLE `dishes`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `price` decimal(8, 2) NOT NULL,
  `description` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `calories` int(11) NULL DEFAULT NULL,
  `image_url` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `is_available` tinyint(1) NULL DEFAULT 1,
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `rating` decimal(2, 1) NULL DEFAULT 5.0 COMMENT '平均评分',
  `review_count` int(11) NULL DEFAULT 0 COMMENT '评价数',
  `ingredients` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '食材成分',
  `source_info` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '食材溯源',
  `is_hot` tinyint(1) NULL DEFAULT 0,
  `stock` int(11) NULL DEFAULT 100,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 16 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dishes
-- ----------------------------
INSERT INTO `dishes` VALUES (1, '麻辣香锅', 16.80, '荤素搭配，麻辣鲜香', 850, '/canteen/img/麻辣香锅.jpg', 1, '2025-11-19 11:02:50', 2.8, 3, '鸡翅中、莲藕、荷兰豆、金针菇、西兰花、腐竹、麻辣香锅料、姜片、大蒜、八角、桂皮、香叶、青花椒、干辣椒、生抽、蚝油、食用油', NULL, 0, 90);
INSERT INTO `dishes` VALUES (2, '番茄炒蛋', 12.50, '番茄与鸡蛋的经典搭配，酸甜可口', 420, '/canteen/img/番茄炒蛋.jpg', 1, '2025-11-19 12:00:00', 5.0, 0, '土鸡蛋、番茄、葱花、大蒜、生姜、盐、白砂糖、食用油、少许水淀粉（可选）', NULL, 0, 93);
INSERT INTO `dishes` VALUES (3, '番茄炒蛋拌面', 15.00, '番茄炒蛋拌入劲道面条，风味独特', 550, '/canteen/img/番茄炒蛋拌面.jpg', 1, '2025-11-19 12:01:00', 4.7, 3, '土鸡蛋、番茄、小麦面条、葱花、大蒜、盐、白砂糖、生抽、食用油、少许水淀粉', NULL, 0, 97);
INSERT INTO `dishes` VALUES (4, '宫保鸡丁', 18.80, '鸡丁搭配花生，麻辣鲜香', 600, '/canteen/img/宫保鸡丁.jpg', 1, '2025-11-19 12:02:00', 5.0, 0, '鸡胸肉、炸花生米、黄瓜、胡萝卜、干辣椒、花椒、生姜、大蒜、葱花、料酒、生抽、醋、白砂糖、盐、鸡精、淀粉、食用油', NULL, 0, 66);
INSERT INTO `dishes` VALUES (5, '果仁菠菜', 8.50, '菠菜搭配果仁，清爽解腻', 280, '/canteen/img/果仁菠菜.jpg', 1, '2025-11-19 12:03:00', 5.0, 2, '菠菜、熟花生仁（或核桃碎）、白芝麻、香醋、生抽、盐、白砂糖、香油、蒜末', NULL, 0, 100);
INSERT INTO `dishes` VALUES (6, '红烧牛肉面', 22.00, '牛肉软烂，面条入味，汤汁浓郁', 750, '/canteen/img/红烧牛肉面.jpg', 1, '2025-11-19 12:04:00', 3.0, 1, '牛肋条肉、小麦面条、生姜、大葱、八角、桂皮、香叶、干辣椒、生抽、老抽、冰糖、料酒、盐、葱花、香菜', NULL, 0, 100);
INSERT INTO `dishes` VALUES (7, '辣子鸡丁', 19.50, '鸡丁麻辣酥脆，下饭神器', 620, '/canteen/img/辣子鸡丁.jpg', 1, '2025-11-19 12:05:00', 5.0, 0, '鸡腿肉（或鸡胸肉）、干辣椒、花椒、生姜、大蒜、葱花、料酒、生抽、盐、淀粉、食用油、熟芝麻', NULL, 0, 99);
INSERT INTO `dishes` VALUES (8, '兰州牛肉面', 20.00, '拉面劲道，牛肉汤醇厚', 680, '/canteen/img/兰州牛肉面.jpg', 1, '2025-11-19 12:06:00', 2.0, 5, '兰州拉面（小麦面条）、牛腱子肉、牛骨汤、白萝卜片、香菜、蒜苗、辣椒油、盐、花椒、生姜、大葱', NULL, 0, 98);
INSERT INTO `dishes` VALUES (9, '扬州炒饭', 15.00, '颗粒分明，蛋香浓郁', 600, '/canteen/img/扬州炒饭.jpg', 1, '2025-11-20 10:00:00', 4.5, 0, '隔夜米饭、土鸡蛋、火腿肠、青豆、玉米粒、胡萝卜丁、虾仁（可选）、葱花、盐、生抽、食用油、少许鸡精', NULL, 1, 98);
INSERT INTO `dishes` VALUES (10, '砂锅方便面', 12.00, '砂锅烹制，面条入味', 550, '/canteen/img/砂锅方便面.jpg', 1, '2025-11-20 10:05:00', 5.0, 2, '方便面饼、火腿肠、青菜（上海青）、香菇、鸡蛋、姜片、大蒜、生抽、盐、胡椒粉、食用油、少许香油', NULL, 0, 100);
INSERT INTO `dishes` VALUES (11, '辣椒炒肉', 18.00, '辣椒鲜香，肉质滑嫩', 580, '/canteen/img/辣椒炒肉.jpg', 1, '2025-11-20 10:10:00', 4.7, 0, '猪里脊肉（或五花肉）、线椒（或螺丝椒）、生姜、大蒜、葱花、料酒、生抽、盐、淀粉、食用油、少许蚝油', NULL, 0, 100);
INSERT INTO `dishes` VALUES (12, '螺狮粉', 16.00, '酸辣爽口，螺香浓郁', 700, '/canteen/img/螺狮粉.jpg', 1, '2025-11-20 10:15:00', 4.8, 0, '干米粉、螺蛳汤料、酸豆角、酸笋、炸花生、炸腐竹、木耳丝、黄花菜、青菜、辣椒油、盐、生抽、香醋、葱花', NULL, 0, 100);
INSERT INTO `dishes` VALUES (13, '毛血旺', 28.00, '麻辣鲜香，食材丰富', 900, '/canteen/img/毛血旺.jpg', 1, '2025-11-20 10:20:00', 4.6, 0, '鸭血、毛肚、黄喉、午餐肉、火腿肠、黄豆芽、莴笋片、金针菇、干辣椒、花椒、生姜、大蒜、郫县豆瓣酱、火锅底料、生抽、盐、食用油', NULL, 0, 98);
INSERT INTO `dishes` VALUES (14, '鱼香肉丝', 20.00, '鱼香浓郁，肉丝嫩滑', 620, '/canteen/img/鱼香肉丝.jpg', 1, '2025-11-20 10:25:00', 5.0, 1, '猪里脊肉、胡萝卜丝、青椒丝、木耳丝、泡发香菇丝、生姜、大蒜、葱花、料酒、生抽、醋、白砂糖、盐、淀粉、食用油、豆瓣酱（少许）', NULL, 0, 100);
INSERT INTO `dishes` VALUES (15, '红烧肉', 20.00, '肥而不腻，喷香诱人', 1200, '/canteen/img/红烧肉.jpg', 1, '2025-11-26 17:24:24', 5.0, 0, '猪五花肉、生姜、大葱、八角、桂皮、香叶、干辣椒、生抽、老抽、冰糖、料酒、盐、葱花（可选）', NULL, 0, 100);

-- ----------------------------
-- Table structure for messages
-- ----------------------------
DROP TABLE IF EXISTS `messages`;
CREATE TABLE `messages`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `content` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `reply` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `message_type` enum('建议','投诉','咨询','其他') CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '其他',
  `admin_id` int(11) NULL DEFAULT NULL,
  `reply_time` datetime NULL DEFAULT NULL,
  `status` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '待处理',
  `likes` int(11) NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 9 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of messages
-- ----------------------------
INSERT INTO `messages` VALUES (1, 1, '我建议食堂可以出没有芹菜的麻辣香锅', '芹菜可以长身体', '2025-11-25 20:30:10', '建议', NULL, '2025-11-26 11:36:06', '已拒绝', 0);
INSERT INTO `messages` VALUES (2, 1, '建议食堂的饭能更好吃', '会按照你的需求进项添加菜品', '2025-11-26 11:03:30', '建议', NULL, '2025-11-26 11:31:55', '已回复', 2);
INSERT INTO `messages` VALUES (3, 4, '我觉得饭可以口味重一些', '同学可以选择毛血旺类似的麻辣食品呦', '2025-11-26 17:34:21', '建议', NULL, '2025-11-26 17:34:56', '已回复', 0);
INSERT INTO `messages` VALUES (4, 1, '食堂什么时候才有糖醋里脊呀？', NULL, '2025-11-29 14:48:13', '咨询', NULL, NULL, '待处理', 0);
INSERT INTO `messages` VALUES (5, 1, '我觉得食堂不能没有雪王', NULL, '2025-11-29 14:48:33', '建议', NULL, NULL, '待处理', 0);
INSERT INTO `messages` VALUES (6, 3, '我舍友不爱吃芹菜 可以出没有芹菜版本的饭吗？', NULL, '2025-11-29 14:49:23', '建议', NULL, NULL, '待处理', 0);
INSERT INTO `messages` VALUES (7, 3, '蜜雪什么时候入驻食堂哇？', NULL, '2025-11-29 14:49:49', '咨询', NULL, NULL, '待处理', 0);
INSERT INTO `messages` VALUES (8, 3, '砂锅方便面的量太少了 我觉得可以多一些 根本吃不饱', '大馋丫头，我们这就推出大胃王版本砂锅方便面', '2025-11-29 14:50:24', '建议', NULL, '2025-12-02 16:52:09', '已回复', 0);

-- ----------------------------
-- Table structure for order_items
-- ----------------------------
DROP TABLE IF EXISTS `order_items`;
CREATE TABLE `order_items`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `order_id` int(11) NOT NULL,
  `dish_id` int(11) NOT NULL,
  `quantity` int(11) NOT NULL,
  `unit_price` decimal(8, 2) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `order_id`(`order_id`) USING BTREE,
  INDEX `dish_id`(`dish_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 46 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Fixed;

-- ----------------------------
-- Records of order_items
-- ----------------------------
INSERT INTO `order_items` VALUES (1, 1, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (2, 2, 1, 2, 16.80);
INSERT INTO `order_items` VALUES (3, 2, 2, 1, 12.50);
INSERT INTO `order_items` VALUES (4, 3, 3, 1, 15.00);
INSERT INTO `order_items` VALUES (5, 4, 6, 1, 22.00);
INSERT INTO `order_items` VALUES (6, 5, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (7, 5, 2, 1, 12.50);
INSERT INTO `order_items` VALUES (8, 6, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (9, 6, 2, 1, 12.50);
INSERT INTO `order_items` VALUES (10, 7, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (11, 8, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (12, 9, 7, 1, 19.50);
INSERT INTO `order_items` VALUES (13, 9, 6, 1, 22.00);
INSERT INTO `order_items` VALUES (14, 10, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (15, 11, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (16, 12, 2, 1, 12.50);
INSERT INTO `order_items` VALUES (17, 13, 1, 4, 16.80);
INSERT INTO `order_items` VALUES (18, 14, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (19, 14, 2, 1, 12.50);
INSERT INTO `order_items` VALUES (20, 15, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (21, 16, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (22, 17, 8, 1, 20.00);
INSERT INTO `order_items` VALUES (23, 18, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (24, 18, 8, 1, 20.00);
INSERT INTO `order_items` VALUES (25, 19, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (26, 20, 2, 1, 12.50);
INSERT INTO `order_items` VALUES (27, 20, 3, 1, 15.00);
INSERT INTO `order_items` VALUES (28, 21, 9, 32, 15.00);
INSERT INTO `order_items` VALUES (29, 26, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (30, 27, 3, 1, 15.00);
INSERT INTO `order_items` VALUES (31, 27, 8, 1, 20.00);
INSERT INTO `order_items` VALUES (32, 28, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (33, 29, 7, 1, 19.50);
INSERT INTO `order_items` VALUES (34, 30, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (35, 31, 2, 1, 12.50);
INSERT INTO `order_items` VALUES (36, 32, 13, 2, 28.00);
INSERT INTO `order_items` VALUES (37, 33, 4, 1, 18.80);
INSERT INTO `order_items` VALUES (38, 34, 8, 1, 20.00);
INSERT INTO `order_items` VALUES (39, 35, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (40, 36, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (41, 37, 2, 1, 12.50);
INSERT INTO `order_items` VALUES (42, 44, 1, 1, 16.80);
INSERT INTO `order_items` VALUES (43, 45, 4, 32, 18.80);
INSERT INTO `order_items` VALUES (44, 46, 4, 1, 18.80);
INSERT INTO `order_items` VALUES (45, 47, 2, 1, 12.50);

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `total_amount` decimal(10, 2) NOT NULL,
  `order_status` enum('待支付','已支付','已完成','已退款') CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '待支付',
  `payment_method` enum('微信','支付宝','校园卡') CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `pickup_code` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `remark` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '订单备注',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 48 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of orders
-- ----------------------------
INSERT INTO `orders` VALUES (1, 1, 16.80, '已完成', '校园卡', '1C5048', '2025-11-19 03:03:11', NULL);
INSERT INTO `orders` VALUES (2, 1, 46.10, '已完成', '校园卡', '53482B', '2025-11-20 01:55:44', NULL);
INSERT INTO `orders` VALUES (3, 1, 15.00, '已完成', '校园卡', '95994D', '2025-11-20 01:56:16', NULL);
INSERT INTO `orders` VALUES (4, 1, 22.00, '已完成', '校园卡', 'AD9595', '2025-11-20 01:56:28', NULL);
INSERT INTO `orders` VALUES (5, 1, 29.30, '已完成', '校园卡', '0F56ED', '2025-11-20 01:58:49', NULL);
INSERT INTO `orders` VALUES (6, 1, 29.30, '已完成', '校园卡', 'D50273', '2025-11-20 02:03:22', NULL);
INSERT INTO `orders` VALUES (7, 1, 16.80, '已完成', '校园卡', '9F3DFC', '2025-11-20 02:07:38', NULL);
INSERT INTO `orders` VALUES (8, 1, 16.80, '已完成', '校园卡', '93594C', '2025-11-20 02:07:55', NULL);
INSERT INTO `orders` VALUES (9, 1, 41.50, '已完成', '校园卡', 'E40762', '2025-11-21 01:08:43', NULL);
INSERT INTO `orders` VALUES (10, 1, 16.80, '已完成', '校园卡', '9891B8', '2025-11-25 01:10:21', NULL);
INSERT INTO `orders` VALUES (11, 1, 16.80, '已完成', '校园卡', '743C5B', '2025-11-25 01:13:55', NULL);
INSERT INTO `orders` VALUES (12, 1, 12.50, '已完成', '校园卡', '5ABD39', '2025-11-25 01:29:35', NULL);
INSERT INTO `orders` VALUES (13, 3, 67.20, '已支付', '校园卡', '33CF0F', '2025-11-25 03:04:04', NULL);
INSERT INTO `orders` VALUES (14, 4, 29.30, '已完成', '校园卡', '343D3A', '2025-11-25 09:02:41', NULL);
INSERT INTO `orders` VALUES (15, 4, 16.80, '已完成', '校园卡', 'B39A2C', '2025-11-25 09:06:17', NULL);
INSERT INTO `orders` VALUES (16, 1, 16.80, '已完成', '校园卡', '10DF9C', '2025-11-25 11:36:54', NULL);
INSERT INTO `orders` VALUES (17, 1, 20.00, '已完成', '校园卡', '53436A', '2025-11-25 11:38:29', NULL);
INSERT INTO `orders` VALUES (18, 1, 36.80, '已完成', '校园卡', 'DD1A06', '2025-11-25 11:39:02', NULL);
INSERT INTO `orders` VALUES (19, 1, 16.80, '已完成', '校园卡', '564909', '2025-11-25 11:43:26', NULL);
INSERT INTO `orders` VALUES (20, 1, 27.50, '已退款', '校园卡', 'D4347D', '2025-11-25 11:49:55', NULL);
INSERT INTO `orders` VALUES (21, 1, 480.00, '已完成', '校园卡', '82D421', '2025-11-26 08:31:35', NULL);
INSERT INTO `orders` VALUES (22, 4, 12.50, '已完成', '校园卡', '47C4D9', '2025-11-26 17:49:25', NULL);
INSERT INTO `orders` VALUES (23, 4, 12.50, '已完成', '校园卡', '5C3B8D', '2025-11-26 17:51:04', NULL);
INSERT INTO `orders` VALUES (24, 4, 15.00, '已完成', '校园卡', 'BE00F6', '2025-11-26 17:52:06', NULL);
INSERT INTO `orders` VALUES (25, 4, 27.50, '已完成', '校园卡', '964D1C', '2025-11-26 17:56:18', NULL);
INSERT INTO `orders` VALUES (26, 4, 16.80, '已完成', '校园卡', 'AEBE63', '2025-11-26 17:56:49', NULL);
INSERT INTO `orders` VALUES (27, 4, 35.00, '已完成', '校园卡', 'CD49BB', '2025-11-26 19:14:11', NULL);
INSERT INTO `orders` VALUES (28, 4, 16.80, '已完成', '校园卡', 'D98104', '2025-11-26 19:14:32', NULL);
INSERT INTO `orders` VALUES (29, 4, 19.50, '已完成', '校园卡', '9CBF48', '2025-11-26 19:15:29', NULL);
INSERT INTO `orders` VALUES (30, 4, 16.80, '已完成', '校园卡', '8D7DA9', '2025-11-26 19:23:10', NULL);
INSERT INTO `orders` VALUES (31, 4, 12.50, '已完成', '校园卡', 'B5D404', '2025-11-26 19:24:15', NULL);
INSERT INTO `orders` VALUES (32, 4, 56.00, '已完成', '校园卡', '0BB803', '2025-11-26 19:29:30', NULL);
INSERT INTO `orders` VALUES (33, 4, 18.80, '已完成', '校园卡', 'FCD293', '2025-11-26 19:44:56', NULL);
INSERT INTO `orders` VALUES (34, 4, 20.00, '已完成', '校园卡', 'F4C8D7', '2025-11-26 19:45:28', '');
INSERT INTO `orders` VALUES (35, 4, 16.80, '已完成', '校园卡', '541D13', '2025-11-26 19:49:25', NULL);
INSERT INTO `orders` VALUES (36, 4, 16.80, '已完成', '校园卡', '7160D1', '2025-11-26 19:54:57', NULL);
INSERT INTO `orders` VALUES (37, 4, 12.50, '已完成', '校园卡', '09CF79', '2025-11-26 20:00:40', NULL);
INSERT INTO `orders` VALUES (38, 4, 10.00, '已完成', '微信', '383ADC', '2025-11-26 20:32:58', '多来点菜');
INSERT INTO `orders` VALUES (39, 4, 20.00, '已完成', '微信', '2941C3', '2025-11-26 20:38:56', '多来点鸡蛋');
INSERT INTO `orders` VALUES (40, 4, 15.00, '已完成', '微信', '61C0EC', '2025-11-26 20:49:46', '多来点鸡蛋');
INSERT INTO `orders` VALUES (41, 4, 15.00, '已完成', '微信', '82F362', '2025-11-26 20:50:09', '多来点鸡蛋');
INSERT INTO `orders` VALUES (42, 4, 16.80, '已完成', '微信', '23CE79', '2025-11-26 20:53:50', '不要芹菜');
INSERT INTO `orders` VALUES (43, 4, 16.80, '已完成', '微信', '608A1E', '2025-11-26 20:54:40', '不要芹菜');
INSERT INTO `orders` VALUES (44, 4, 16.80, '已完成', '微信', '50B15D', '2025-11-26 20:57:53', '不要芹菜');
INSERT INTO `orders` VALUES (45, 1, 601.60, '已支付', '微信', '1EDC46', '2025-11-28 23:24:44', '');
INSERT INTO `orders` VALUES (46, 1, 18.80, '已完成', '微信', '53BAD8', '2025-12-02 16:50:37', '');
INSERT INTO `orders` VALUES (47, 1, 12.50, '已退款', '微信', 'ADED0E', '2025-12-02 17:04:38', '');

-- ----------------------------
-- Table structure for refund_applications
-- ----------------------------
DROP TABLE IF EXISTS `refund_applications`;
CREATE TABLE `refund_applications`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `order_id` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `user_id` int(11) NULL DEFAULT NULL,
  `reason` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `status` enum('待审核','已通过','已拒绝') CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '待审核',
  `apply_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `audit_time` datetime NULL DEFAULT NULL,
  `audit_remark` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `order_id`(`order_id`) USING BTREE,
  INDEX `user_id`(`user_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 11 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of refund_applications
-- ----------------------------
INSERT INTO `refund_applications` VALUES (1, '11', 1, '不小心点错了', '已通过', '2025-11-25 09:14:16', '2025-11-25 09:14:58', '');
INSERT INTO `refund_applications` VALUES (2, '13', 3, '点多了', '已拒绝', '2025-11-25 11:04:18', '2025-11-25 11:05:24', '');
INSERT INTO `refund_applications` VALUES (3, '15', 4, '买错了', '已通过', '2025-11-25 17:06:25', '2025-11-25 17:06:30', '');
INSERT INTO `refund_applications` VALUES (4, '16', 1, '买错了', '已通过', '2025-11-25 19:37:06', '2025-11-25 19:37:35', '');
INSERT INTO `refund_applications` VALUES (5, '18', 1, '买错了', '已通过', '2025-11-25 19:50:10', '2025-11-25 19:50:19', '');
INSERT INTO `refund_applications` VALUES (6, '18', 1, '买错了', '已通过', '2025-11-25 19:50:32', '2025-11-25 19:50:39', '');
INSERT INTO `refund_applications` VALUES (7, '19', 1, '买错了', '已通过', '2025-11-25 19:51:02', '2025-11-25 19:51:08', '');
INSERT INTO `refund_applications` VALUES (8, '20', 1, '买错了', '已通过', '2025-11-25 19:59:44', '2025-11-25 19:59:52', '');
INSERT INTO `refund_applications` VALUES (9, '20', 1, '买错了', '已通过', '2025-11-25 20:08:55', '2025-11-25 20:09:09', '');
INSERT INTO `refund_applications` VALUES (10, '47', 1, '买错了', '已通过', '2025-12-02 17:04:48', '2025-12-02 17:05:00', '');

-- ----------------------------
-- Table structure for reviews
-- ----------------------------
DROP TABLE IF EXISTS `reviews`;
CREATE TABLE `reviews`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `dish_id` int(11) NOT NULL,
  `rating` tinyint(4) NULL DEFAULT NULL,
  `comment` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `status` int(11) NULL DEFAULT 0 COMMENT '审核状态',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id`) USING BTREE,
  INDEX `dish_id`(`dish_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 21 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of reviews
-- ----------------------------
INSERT INTO `reviews` VALUES (1, 1, 1, 5, '麻辣香锅很香，辣度刚好！', '2025-11-19 15:40:26', 2);
INSERT INTO `reviews` VALUES (2, 1, 2, 4, '番茄炒蛋不错，就是有点甜', '2025-11-19 15:40:26', 2);
INSERT INTO `reviews` VALUES (3, 1, 6, 5, '牛肉面汤很浓，牛肉大块，推荐！', '2025-11-19 15:40:26', 2);
INSERT INTO `reviews` VALUES (4, 1, 1, 3, '有点儿辣', '2025-11-19 15:56:48', 1);
INSERT INTO `reviews` VALUES (5, 1, 5, 5, '好吃好吃！！！！！！', '2025-11-19 15:59:15', 2);
INSERT INTO `reviews` VALUES (6, 3, 1, 2, '有芹菜', '2025-11-25 11:03:36', 1);
INSERT INTO `reviews` VALUES (7, 4, 1, 1, '吃出头发了', '2025-11-25 17:04:00', 1);
INSERT INTO `reviews` VALUES (8, 1, 10, 5, '好吃！！！！', '2025-11-28 16:41:26', 1);
INSERT INTO `reviews` VALUES (9, 1, 8, 2, '肉太少', '2025-11-28 16:54:30', 1);
INSERT INTO `reviews` VALUES (12, 1, 8, 1, '难吃', '2025-11-28 16:55:43', 1);
INSERT INTO `reviews` VALUES (13, 1, 8, 5, '好吃好吃', '2025-11-28 17:00:15', 1);
INSERT INTO `reviews` VALUES (14, 1, 5, 5, '好吃 爱吃', '2025-11-28 23:25:43', 1);
INSERT INTO `reviews` VALUES (15, 3, 3, 5, '好吃好吃', '2025-11-29 14:50:35', 1);
INSERT INTO `reviews` VALUES (16, 3, 3, 4, '鸡蛋可以在再来一些', '2025-11-29 14:50:59', 1);
INSERT INTO `reviews` VALUES (17, 3, 6, 1, '谁说的牛肉大块？骗子', '2025-11-29 14:51:28', 1);
INSERT INTO `reviews` VALUES (18, 3, 10, 5, '方便面 我永远的神！！！', '2025-11-29 14:51:48', 1);
INSERT INTO `reviews` VALUES (19, 1, 14, 5, '太好吃了', '2025-12-02 17:03:41', 1);
INSERT INTO `reviews` VALUES (20, 1, 3, 5, '好吃！！！', '2025-12-02 17:04:10', 1);

-- ----------------------------
-- Table structure for suppliers
-- ----------------------------
DROP TABLE IF EXISTS `suppliers`;
CREATE TABLE `suppliers`  (
  `supplier_id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `certificate_no` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `contact` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `phone` varchar(11) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`supplier_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 10 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of suppliers
-- ----------------------------
INSERT INTO `suppliers` VALUES (1, '鲜优肉类供应链', 'SC1101052025001', '张磊', '13811112222');
INSERT INTO `suppliers` VALUES (2, '益康禽蛋批发', 'SC1101082025002', '李娜', '13922223333');
INSERT INTO `suppliers` VALUES (3, '绿田蔬菜配送', 'SC3101092025003', '王浩', '13733334444');
INSERT INTO `suppliers` VALUES (4, '金穗粮油商行', 'SC3201072025004', '赵阳', '13644445555');
INSERT INTO `suppliers` VALUES (5, '福源干货行', 'SC4401062025005', '陈佳', '13555556666');
INSERT INTO `suppliers` VALUES (6, '川味调味品商行', 'SC5101062025006', '刘敏', '13466667777');
INSERT INTO `suppliers` VALUES (7, '鲜海水产配送', 'SC3301052025007', '周凯', '13377778888');
INSERT INTO `suppliers` VALUES (8, '桂味特色食材', 'SC4501052025010', '黄丽', '13000001111');
INSERT INTO `suppliers` VALUES (9, '鲜味禽肉供应', '	SC210110202500', '陈明', '13644445555');

-- ----------------------------
-- Table structure for traceability
-- ----------------------------
DROP TABLE IF EXISTS `traceability`;
CREATE TABLE `traceability`  (
  `trace_id` int(11) NOT NULL AUTO_INCREMENT,
  `dish_id` int(11) NULL DEFAULT NULL,
  `supplier_id` int(11) NULL DEFAULT NULL,
  `purchase_time` date NULL DEFAULT NULL,
  `inspection_report` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`trace_id`) USING BTREE,
  INDEX `dish_id`(`dish_id`) USING BTREE,
  INDEX `supplier_id`(`supplier_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 18 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of traceability
-- ----------------------------
INSERT INTO `traceability` VALUES (1, 1, 1, '2026-11-18', '鸡翅中检疫合格，无注水');
INSERT INTO `traceability` VALUES (2, 1, 3, '2026-11-10', '莲藕/荷兰豆农残未超标');
INSERT INTO `traceability` VALUES (3, 1, 5, '2026-11-19', '腐竹无霉变，香料合格');
INSERT INTO `traceability` VALUES (4, 2, 2, '2026-11-20', '土鸡蛋无沙门氏菌');
INSERT INTO `traceability` VALUES (5, 2, 3, '2026-11-17', '番茄新鲜，无农残');
INSERT INTO `traceability` VALUES (6, 3, 2, '2026-11-10', '土鸡蛋新鲜无破损');
INSERT INTO `traceability` VALUES (7, 3, 4, '2026-11-16', '小麦面条无霉变');
INSERT INTO `traceability` VALUES (8, 4, 1, '2026-11-22', '鸡胸肉检疫合格');
INSERT INTO `traceability` VALUES (9, 4, 5, '2026-11-18', '花生米无霉变');
INSERT INTO `traceability` VALUES (10, 5, 3, '2026-11-23', '菠菜新鲜无黄叶');
INSERT INTO `traceability` VALUES (11, 5, 5, '2026-11-21', '花生仁无杂质');
INSERT INTO `traceability` VALUES (12, 6, 1, '2026-11-19', '牛肋条肉检疫合格');
INSERT INTO `traceability` VALUES (13, 6, 4, '2026-11-22', '小麦面条符合国标');
INSERT INTO `traceability` VALUES (14, 12, 7, '2026-11-25', '螺蛳鲜活，鸭血合格');
INSERT INTO `traceability` VALUES (15, 12, 8, '2026-11-15', '酸笋/酸豆角无防腐剂超标');
INSERT INTO `traceability` VALUES (16, 7, 9, '2025-11-26', '鸡腿肉检疫合格，无兽药残留');
INSERT INTO `traceability` VALUES (17, 14, 9, '2025-11-06', '猪里脊肉检疫合格，无兽药残留');

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `phone` varchar(11) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 5 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES (1, '唐嘉怡', '1234', '15540975753', '2025-11-18 21:53:52');
INSERT INTO `users` VALUES (2, 'tjy', '111', '13644809233', '2025-11-25 09:24:52');
INSERT INTO `users` VALUES (3, '刘倩', '123456', '15184742756', '2025-11-25 11:03:02');
INSERT INTO `users` VALUES (4, '刘畅', '1234', '13224566431', '2025-11-25 17:01:38');

SET FOREIGN_KEY_CHECKS = 1;
