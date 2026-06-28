/*
 Navicat Premium Dump SQL

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80012 (8.0.12)
 Source Host           : localhost:3306
 Source Schema         : danmaku_db

 Target Server Type    : MySQL
 Target Server Version : 80012 (8.0.12)
 File Encoding         : 65001

 Date: 28/06/2026 09:34:03
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for announcement
-- ----------------------------
DROP TABLE IF EXISTS `announcement`;
CREATE TABLE `announcement`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `type` tinyint(4) NULL DEFAULT 1 COMMENT '1公告 2通知',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '接收通知的用户ID',
  `related_id` bigint(20) NULL DEFAULT NULL COMMENT '关联ID',
  `is_read` tinyint(4) NULL DEFAULT 0 COMMENT '已读状态：0未读 1已读',
  `status` tinyint(4) NULL DEFAULT 1 COMMENT '0草稿 1已发布 2已下架',
  `publisher_id` bigint(20) NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_is_read`(`is_read` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 67 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '公告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of announcement
-- ----------------------------
INSERT INTO `announcement` VALUES (1, '26.06.06更新', '修复了一些已知问题', 3, NULL, NULL, 0, 1, 1, '2026-06-06 01:04:31', '2026-06-06 01:08:19');
INSERT INTO `announcement` VALUES (2, '26.06.13更新', '修复了一些已知问题', 1, NULL, NULL, 1, 1, 1, '2026-06-13 01:05:10', '2026-06-13 01:08:22');
INSERT INTO `announcement` VALUES (3, '26.06.20更新', '修复了一些已知问题', 1, NULL, NULL, 0, 1, 1, '2026-06-20 01:05:10', '2026-06-20 01:08:26');
INSERT INTO `announcement` VALUES (4, '26.06.28更新', '修复了一些已知问题', 1, NULL, NULL, 0, 1, 1, '2026-06-28 01:05:10', '2026-06-28 01:08:31');

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '排序权重',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_sort_order`(`sort_order` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '视频分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of category
-- ----------------------------
INSERT INTO `category` VALUES (1, '动漫', 1, '2026-04-24 02:04:35');
INSERT INTO `category` VALUES (2, '游戏', 2, '2026-04-24 02:04:35');
INSERT INTO `category` VALUES (3, '音乐', 3, '2026-04-24 02:04:35');
INSERT INTO `category` VALUES (4, '科技', 4, '2026-04-24 02:04:35');
INSERT INTO `category` VALUES (5, '其他', 5, '2026-04-24 02:04:35');

-- ----------------------------
-- Table structure for comment
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `video_id` bigint(20) NOT NULL COMMENT '所属视频ID',
  `user_id` bigint(20) NOT NULL COMMENT '评论用户ID',
  `parent_id` bigint(20) NULL DEFAULT NULL COMMENT '父评论ID（回复时使用）',
  `reply_to_user_id` bigint(20) NULL DEFAULT NULL COMMENT '回复的用户ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `like_count` bigint(20) NOT NULL DEFAULT 0 COMMENT '点赞数',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态: 0-已删除, 1-正常',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_video_id`(`video_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  INDEX `reply_to_user_id`(`reply_to_user_id` ASC) USING BTREE,
  CONSTRAINT `comment_ibfk_1` FOREIGN KEY (`video_id`) REFERENCES `video` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `comment_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `comment_ibfk_3` FOREIGN KEY (`parent_id`) REFERENCES `comment` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `comment_ibfk_4` FOREIGN KEY (`reply_to_user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 28 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of comment
-- ----------------------------
INSERT INTO `comment` VALUES (26, 21, 12, NULL, NULL, '好听', 1, 1, '2026-06-27 08:25:09', '2026-06-27 08:25:09');
INSERT INTO `comment` VALUES (27, 21, 13, 26, 12, '确实好听', 1, 1, '2026-06-27 09:37:20', '2026-06-27 09:37:20');

-- ----------------------------
-- Table structure for comment_like
-- ----------------------------
DROP TABLE IF EXISTS `comment_like`;
CREATE TABLE `comment_like`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `comment_id` bigint(20) NOT NULL COMMENT '评论ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_comment`(`user_id` ASC, `comment_id` ASC) USING BTREE,
  INDEX `idx_comment_id`(`comment_id` ASC) USING BTREE,
  CONSTRAINT `comment_like_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `comment_like_ibfk_2` FOREIGN KEY (`comment_id`) REFERENCES `comment` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评论点赞表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of comment_like
-- ----------------------------

-- ----------------------------
-- Table structure for conversation
-- ----------------------------
DROP TABLE IF EXISTS `conversation`;
CREATE TABLE `conversation`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id1` bigint(20) NOT NULL COMMENT '用户1的ID（较小的ID）',
  `user_id2` bigint(20) NOT NULL COMMENT '用户2的ID（较大的ID）',
  `last_message` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '最后一条消息内容',
  `last_time` datetime NULL DEFAULT NULL COMMENT '最后消息时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_users`(`user_id1` ASC, `user_id2` ASC) USING BTREE,
  INDEX `idx_user1`(`user_id1` ASC) USING BTREE,
  INDEX `idx_user2`(`user_id2` ASC) USING BTREE,
  INDEX `idx_last_time`(`last_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '会话表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of conversation
-- ----------------------------
INSERT INTO `conversation` VALUES (4, 12, 22, '你好', '2026-06-28 09:11:43', '2026-06-28 01:11:37');

-- ----------------------------
-- Table structure for creator_application
-- ----------------------------
DROP TABLE IF EXISTS `creator_application`;
CREATE TABLE `creator_application`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '申请用户ID',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `id_card` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '身份证号',
  `status` tinyint(4) NULL DEFAULT 0 COMMENT '0待审核 1已通过 2已拒绝',
  `reviewer_id` bigint(20) NULL DEFAULT NULL COMMENT '审核人ID',
  `review_comment` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审核意见',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `review_time` datetime NULL DEFAULT NULL COMMENT '审核时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '创作者申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of creator_application
-- ----------------------------
INSERT INTO `creator_application` VALUES (9, 12, '黄鹏钊', '440333200203261623', 1, 1, '通过', '2026-06-26 23:35:12', '2026-06-26 23:38:57');

-- ----------------------------
-- Table structure for danmaku
-- ----------------------------
DROP TABLE IF EXISTS `danmaku`;
CREATE TABLE `danmaku`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '弹幕ID',
  `video_id` bigint(20) NOT NULL COMMENT '所属视频ID',
  `user_id` bigint(20) NOT NULL COMMENT '发送用户ID',
  `content` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '弹幕内容',
  `color` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '#FFFFFF' COMMENT '弹幕颜色',
  `position` tinyint(4) NOT NULL DEFAULT 1 COMMENT '位置: 1-滚动, 2-顶部, 3-底部',
  `time_point` decimal(10, 2) NOT NULL COMMENT '视频时间点(秒)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_video_id`(`video_id` ASC) USING BTREE,
  INDEX `idx_video_time`(`video_id` ASC, `time_point` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `danmaku_ibfk_1` FOREIGN KEY (`video_id`) REFERENCES `video` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `danmaku_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 272 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '弹幕表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of danmaku
-- ----------------------------
INSERT INTO `danmaku` VALUES (117, 21, 12, '好听', '#FFFFFF', 1, 6.03, '2026-06-27 00:56:05');
INSERT INTO `danmaku` VALUES (118, 21, 12, '好好好！', '#FFFFFF', 1, 17.20, '2026-06-27 00:56:16');
INSERT INTO `danmaku` VALUES (119, 21, 45, '太精彩了', '#FFFFFF', 1, 6.32, '2026-06-27 00:57:02');
INSERT INTO `danmaku` VALUES (120, 21, 72, '名场面来了', '#FF0000', 2, 12.78, '2026-06-27 00:57:15');
INSERT INTO `danmaku` VALUES (121, 21, 28, '循环观看无数遍', '#FFFF00', 1, 18.45, '2026-06-27 00:57:22');
INSERT INTO `danmaku` VALUES (122, 21, 91, '演技拉满', '#00FFFF', 3, 22.10, '2026-06-27 00:57:36');
INSERT INTO `danmaku` VALUES (123, 21, 17, '前方高能预警', '#FF69B4', 1, 29.67, '2026-06-27 00:57:41');
INSERT INTO `danmaku` VALUES (124, 21, 66, '这段封神', '#FFFFFF', 2, 33.05, '2026-06-27 00:58:03');
INSERT INTO `danmaku` VALUES (125, 21, 33, '反复回看这里', '#32CD32', 1, 37.91, '2026-06-27 00:58:11');
INSERT INTO `danmaku` VALUES (126, 21, 84, '谁懂啊家人们', '#FF0000', 3, 41.22, '2026-06-27 00:58:25');
INSERT INTO `danmaku` VALUES (127, 21, 52, '配乐绝了', '#FFFF00', 1, 45.76, '2026-06-27 00:58:33');
INSERT INTO `danmaku` VALUES (128, 21, 100, '一口气看完', '#00FFFF', 2, 49.18, '2026-06-27 00:58:46');
INSERT INTO `danmaku` VALUES (129, 21, 39, '氛围感直接拉满', '#FF69B4', 1, 53.40, '2026-06-27 00:59:02');
INSERT INTO `danmaku` VALUES (130, 21, 77, '不愧是经典片段', '#FFFFFF', 3, 58.89, '2026-06-27 00:59:14');
INSERT INTO `danmaku` VALUES (131, 21, 22, '镜头处理太牛了', '#32CD32', 1, 62.15, '2026-06-27 00:59:28');
INSERT INTO `danmaku` VALUES (132, 21, 96, '反复循环这段', '#FF0000', 2, 66.73, '2026-06-27 00:59:37');
INSERT INTO `danmaku` VALUES (133, 21, 58, '台词写得真好', '#FFFF00', 1, 70.44, '2026-06-27 00:59:51');
INSERT INTO `danmaku` VALUES (134, 21, 41, '看完意犹未尽', '#00FFFF', 3, 74.92, '2026-06-27 01:00:05');
INSERT INTO `danmaku` VALUES (135, 21, 88, '每年都来刷一遍', '#FF69B4', 1, 78.37, '2026-06-27 01:00:19');
INSERT INTO `danmaku` VALUES (136, 21, 14, '情绪瞬间到位', '#FFFFFF', 2, 83.66, '2026-06-27 01:00:32');
INSERT INTO `danmaku` VALUES (137, 21, 69, '这个转场绝了', '#32CD32', 1, 87.10, '2026-06-27 01:00:44');
INSERT INTO `danmaku` VALUES (138, 21, 30, '全程无尿点', '#FF0000', 3, 91.55, '2026-06-27 01:00:58');
INSERT INTO `danmaku` VALUES (139, 21, 74, '已经收藏反复看', '#FFFF00', 1, 95.21, '2026-06-27 01:01:12');
INSERT INTO `danmaku` VALUES (140, 21, 93, '氛围感天花板', '#00FFFF', 2, 99.78, '2026-06-27 01:01:26');
INSERT INTO `danmaku` VALUES (141, 21, 49, '看得热泪盈眶', '#FF69B4', 1, 103.46, '2026-06-27 01:01:40');
INSERT INTO `danmaku` VALUES (142, 21, 25, '画面质感满分', '#FFFFFF', 3, 107.90, '2026-06-27 01:01:53');
INSERT INTO `danmaku` VALUES (143, 21, 81, '每次看都很震撼', '#32CD32', 1, 112.33, '2026-06-27 01:02:07');
INSERT INTO `danmaku` VALUES (144, 21, 62, '细节处理超用心', '#FF0000', 2, 116.71, '2026-06-27 01:02:21');
INSERT INTO `danmaku` VALUES (145, 21, 36, '背景音乐适配度拉满', '#FFFF00', 1, 120.19, '2026-06-27 01:02:35');
INSERT INTO `danmaku` VALUES (146, 21, 98, '建议反复观看学习', '#00FFFF', 3, 124.65, '2026-06-27 01:02:49');
INSERT INTO `danmaku` VALUES (147, 21, 55, '剧情节奏恰到好处', '#FF69B4', 1, 128.27, '2026-06-27 01:03:03');
INSERT INTO `danmaku` VALUES (148, 21, 19, '百看不厌系列', '#FFFFFF', 2, 132.88, '2026-06-27 01:03:17');
INSERT INTO `danmaku` VALUES (149, 21, 79, '这里直接破防了', '#32CD32', 1, 136.41, '2026-06-27 01:03:31');
INSERT INTO `danmaku` VALUES (150, 21, 43, '制作团队太用心', '#FF0000', 3, 140.76, '2026-06-27 01:03:45');
INSERT INTO `danmaku` VALUES (151, 21, 86, '每一帧都能截图', '#FFFF00', 1, 144.20, '2026-06-27 01:03:59');
INSERT INTO `danmaku` VALUES (152, 21, 29, '入坑名场面', '#00FFFF', 2, 148.53, '2026-06-27 01:04:13');
INSERT INTO `danmaku` VALUES (153, 21, 70, '情绪铺垫太到位', '#FF69B4', 1, 152.91, '2026-06-27 01:04:27');
INSERT INTO `danmaku` VALUES (154, 21, 51, '看完久久不能平复', '#FFFFFF', 3, 156.37, '2026-06-27 01:04:41');
INSERT INTO `danmaku` VALUES (155, 21, 90, '年度最佳片段预定', '#32CD32', 1, 160.82, '2026-06-27 01:04:55');
INSERT INTO `danmaku` VALUES (156, 21, 34, '台词直击内心', '#FF0000', 2, 164.15, '2026-06-27 01:05:09');
INSERT INTO `danmaku` VALUES (157, 21, 67, '运镜手法教科书', '#FFFF00', 1, 168.69, '2026-06-27 01:05:23');
INSERT INTO `danmaku` VALUES (158, 21, 16, '无限循环中', '#00FFFF', 3, 172.04, '2026-06-27 01:05:37');
INSERT INTO `danmaku` VALUES (159, 21, 82, '光效色调太舒服', '#FF69B4', 1, 176.51, '2026-06-27 01:05:51');
INSERT INTO `danmaku` VALUES (160, 21, 47, '推荐所有人来看', '#FFFFFF', 2, 180.28, '2026-06-27 01:06:05');
INSERT INTO `danmaku` VALUES (161, 21, 75, '后劲太大了', '#32CD32', 1, 184.73, '2026-06-27 01:06:19');
INSERT INTO `danmaku` VALUES (162, 21, 23, '人物刻画细腻', '#FF0000', 3, 188.16, '2026-06-27 01:06:33');
INSERT INTO `danmaku` VALUES (163, 21, 94, '短短几十秒封神', '#FFFF00', 1, 192.50, '2026-06-27 01:06:47');
INSERT INTO `danmaku` VALUES (164, 21, 59, '声音搭配画面绝配', '#00FFFF', 2, 196.88, '2026-06-27 01:07:01');
INSERT INTO `danmaku` VALUES (165, 21, 31, '收藏备用反复刷', '#FF69B4', 1, 200.34, '2026-06-27 01:07:15');
INSERT INTO `danmaku` VALUES (166, 21, 87, '氛围感拿捏了', '#FFFFFF', 3, 204.69, '2026-06-27 01:07:29');
INSERT INTO `danmaku` VALUES (167, 21, 64, '没有一处多余镜头', '#32CD32', 1, 208.17, '2026-06-27 01:07:43');
INSERT INTO `danmaku` VALUES (168, 21, 40, '越看越有味道', '#FF0000', 2, 212.54, '2026-06-27 01:07:57');
INSERT INTO `danmaku` VALUES (169, 21, 97, '细节控狂喜', '#FFFF00', 1, 216.92, '2026-06-27 01:08:11');
INSERT INTO `danmaku` VALUES (170, 21, 26, '治愈所有不开心', '#00FFFF', 3, 220.36, '2026-06-27 01:08:25');
INSERT INTO `danmaku` VALUES (171, 21, 71, '此处必须暂停细看', '#FF69B4', 1, 224.78, '2026-06-27 01:08:39');
INSERT INTO `danmaku` VALUES (172, 21, 53, '演技浑然天成', '#FFFFFF', 2, 228.21, '2026-06-27 01:08:53');
INSERT INTO `danmaku` VALUES (173, 21, 89, '每年重温一次', '#32CD32', 1, 232.65, '2026-06-27 01:09:07');
INSERT INTO `danmaku` VALUES (174, 21, 37, '剧情反转太惊喜', '#FF0000', 3, 236.12, '2026-06-27 01:09:21');
INSERT INTO `danmaku` VALUES (175, 21, 68, '构图美学满分', '#FFFF00', 1, 240.58, '2026-06-27 01:09:35');
INSERT INTO `danmaku` VALUES (176, 21, 18, '已经安利给朋友', '#00FFFF', 2, 244.91, '2026-06-27 01:09:49');
INSERT INTO `danmaku` VALUES (177, 21, 83, '短短片段回味无穷', '#FF69B4', 1, 248.35, '2026-06-27 01:10:03');
INSERT INTO `danmaku` VALUES (178, 21, 44, '终于找到同款片段', '#FFFFFF', 3, 2.16, '2026-06-27 01:10:17');
INSERT INTO `danmaku` VALUES (179, 21, 78, '一进来就看到名场面', '#32CD32', 1, 5.79, '2026-06-27 01:10:31');
INSERT INTO `danmaku` VALUES (180, 21, 24, '画面流畅丝滑', '#FF0000', 2, 9.23, '2026-06-27 01:10:45');
INSERT INTO `danmaku` VALUES (181, 21, 92, '背景音乐单曲循环', '#FFFF00', 1, 13.67, '2026-06-27 01:10:59');
INSERT INTO `danmaku` VALUES (182, 21, 56, '看完循环三遍起步', '#00FFFF', 3, 17.12, '2026-06-27 01:11:13');
INSERT INTO `danmaku` VALUES (183, 21, 32, '情绪渲染力超强', '#FF69B4', 1, 21.56, '2026-06-27 01:11:27');
INSERT INTO `danmaku` VALUES (184, 21, 63, '每句台词都戳人', '#FFFFFF', 2, 25.89, '2026-06-27 01:11:41');
INSERT INTO `danmaku` VALUES (185, 21, 15, '镜头语言太丰富', '#32CD32', 1, 30.24, '2026-06-27 01:11:55');
INSERT INTO `danmaku` VALUES (186, 21, 80, '反复截图保存画面', '#FF0000', 3, 34.70, '2026-06-27 01:12:09');
INSERT INTO `danmaku` VALUES (187, 21, 48, '经典永不过时', '#FFFF00', 1, 38.15, '2026-06-27 01:12:23');
INSERT INTO `danmaku` VALUES (188, 21, 73, '每次观看都有新感受', '#00FFFF', 2, 42.61, '2026-06-27 01:12:37');
INSERT INTO `danmaku` VALUES (189, 21, 27, '入坑之后出不去了', '#FF69B4', 1, 46.07, '2026-06-27 01:12:51');
INSERT INTO `danmaku` VALUES (190, 21, 95, '节奏快慢恰到好处', '#FFFFFF', 3, 50.43, '2026-06-27 01:13:05');
INSERT INTO `danmaku` VALUES (191, 21, 54, '光影效果太绝', '#32CD32', 1, 54.88, '2026-06-27 01:13:19');
INSERT INTO `danmaku` VALUES (192, 21, 38, '此处氛围感拉满', '#FF0000', 2, 59.24, '2026-06-27 01:13:33');
INSERT INTO `danmaku` VALUES (193, 21, 65, '人物情绪刻画到位', '#FFFF00', 1, 63.69, '2026-06-27 01:13:47');
INSERT INTO `danmaku` VALUES (194, 21, 20, '推荐深夜安静观看', '#00FFFF', 3, 67.13, '2026-06-27 01:14:01');
INSERT INTO `danmaku` VALUES (195, 21, 85, '看完心里久久难以平静', '#FF69B4', 1, 71.58, '2026-06-27 01:14:15');
INSERT INTO `danmaku` VALUES (196, 21, 42, '制作水准天花板', '#FFFFFF', 2, 75.92, '2026-06-27 01:14:29');
INSERT INTO `danmaku` VALUES (197, 21, 76, '短短几十秒震撼人心', '#32CD32', 1, 79.37, '2026-06-27 01:14:43');
INSERT INTO `danmaku` VALUES (198, 21, 21, '台词简短后劲十足', '#FF0000', 3, 84.81, '2026-06-27 01:14:57');
INSERT INTO `danmaku` VALUES (199, 21, 99, '镜头切换行云流水', '#FFFF00', 1, 88.26, '2026-06-27 01:15:11');
INSERT INTO `danmaku` VALUES (200, 21, 50, '已经存入收藏夹', '#00FFFF', 2, 92.72, '2026-06-27 01:15:25');
INSERT INTO `danmaku` VALUES (201, 21, 35, '细节满满值得细品', '#FF69B4', 1, 96.18, '2026-06-27 01:15:39');
INSERT INTO `danmaku` VALUES (202, 21, 60, '越品越有深意', '#FFFFFF', 3, 100.53, '2026-06-27 01:15:53');
INSERT INTO `danmaku` VALUES (203, 21, 13, '第一次看直接惊艳', '#32CD32', 1, 104.97, '2026-06-27 01:16:07');
INSERT INTO `danmaku` VALUES (204, 21, 61, '配乐与画面完美融合', '#FF0000', 2, 109.42, '2026-06-27 01:16:21');
INSERT INTO `danmaku` VALUES (205, 21, 57, '每年必刷片段', '#FFFF00', 1, 113.86, '2026-06-27 01:16:35');
INSERT INTO `danmaku` VALUES (206, 21, 46, '全程没有槽点', '#00FFFF', 3, 117.31, '2026-06-27 01:16:49');
INSERT INTO `danmaku` VALUES (207, 21, 28, '这里情绪直接爆发', '#FF69B4', 1, 121.77, '2026-06-27 01:17:03');
INSERT INTO `danmaku` VALUES (208, 21, 81, '构图随便一截都是壁纸', '#FFFFFF', 2, 125.12, '2026-06-27 01:17:17');
INSERT INTO `danmaku` VALUES (209, 21, 70, '台词直击内心深处', '#32CD32', 1, 129.56, '2026-06-27 01:17:31');
INSERT INTO `danmaku` VALUES (210, 21, 30, '治愈向经典片段', '#FF0000', 3, 133.02, '2026-06-27 01:17:45');
INSERT INTO `danmaku` VALUES (211, 21, 91, '镜头叙事能力超强', '#FFFF00', 1, 137.48, '2026-06-27 01:17:59');
INSERT INTO `danmaku` VALUES (212, 21, 52, '看完忍不住重复播放', '#00FFFF', 2, 141.83, '2026-06-27 01:18:13');
INSERT INTO `danmaku` VALUES (213, 21, 77, '色调柔和看着舒服', '#FF69B4', 1, 145.29, '2026-06-27 01:18:27');
INSERT INTO `danmaku` VALUES (214, 21, 14, '名场面刻进DNA', '#FFFFFF', 3, 149.74, '2026-06-27 01:18:41');
INSERT INTO `danmaku` VALUES (215, 21, 88, '演技细腻自然不做作', '#32CD32', 1, 153.10, '2026-06-27 01:18:55');
INSERT INTO `danmaku` VALUES (216, 21, 41, '剧情节奏把控一流', '#FF0000', 2, 157.55, '2026-06-27 01:19:09');
INSERT INTO `danmaku` VALUES (217, 21, 96, '无数次循环打卡', '#FFFF00', 1, 161.01, '2026-06-27 01:19:23');
INSERT INTO `danmaku` VALUES (218, 21, 22, '转场设计巧思十足', '#00FFFF', 3, 165.47, '2026-06-27 01:19:37');
INSERT INTO `danmaku` VALUES (219, 21, 66, '氛围感直接拉满满分', '#FF69B4', 1, 169.82, '2026-06-27 01:19:51');
INSERT INTO `danmaku` VALUES (220, 21, 33, '值得反复品味细节', '#FFFFFF', 2, 173.28, '2026-06-27 01:20:05');
INSERT INTO `danmaku` VALUES (221, 21, 84, '配乐一响直接破防', '#32CD32', 1, 177.73, '2026-06-27 01:20:19');
INSERT INTO `danmaku` VALUES (222, 21, 58, '画面与台词相辅相成', '#FF0000', 3, 181.19, '2026-06-27 01:20:33');
INSERT INTO `danmaku` VALUES (223, 21, 93, '年度最爱的片段没有之一', '#FFFF00', 1, 185.64, '2026-06-27 01:20:47');
INSERT INTO `danmaku` VALUES (224, 21, 49, '光影渲染氛围感绝了', '#00FFFF', 2, 189.00, '2026-06-27 01:21:01');
INSERT INTO `danmaku` VALUES (225, 21, 74, '看完安利身边所有人', '#FF69B4', 1, 193.45, '2026-06-27 01:21:15');
INSERT INTO `danmaku` VALUES (226, 21, 25, '每一帧都经过精心打磨', '#FFFFFF', 3, 197.91, '2026-06-27 01:21:29');
INSERT INTO `danmaku` VALUES (227, 21, 87, '台词简短但力量十足', '#32CD32', 1, 201.26, '2026-06-27 01:21:43');
INSERT INTO `danmaku` VALUES (228, 21, 62, '镜头缓慢推进太有感觉', '#FF0000', 2, 205.72, '2026-06-27 01:21:57');
INSERT INTO `danmaku` VALUES (229, 21, 36, '收藏每次心情不好就来看', '#FFFF00', 1, 209.18, '2026-06-27 01:22:11');
INSERT INTO `danmaku` VALUES (230, 21, 98, '叙事手法教科书级别', '#00FFFF', 3, 213.53, '2026-06-27 01:22:25');
INSERT INTO `danmaku` VALUES (231, 21, 55, '情绪层层递进太丝滑', '#FF69B4', 1, 217.99, '2026-06-27 01:22:39');
INSERT INTO `danmaku` VALUES (232, 21, 19, '经典片段永不过时', '#FFFFFF', 2, 221.34, '2026-06-27 01:22:53');
INSERT INTO `danmaku` VALUES (233, 21, 79, '细节控看一遍爽一遍', '#32CD32', 1, 225.80, '2026-06-27 01:23:07');
INSERT INTO `danmaku` VALUES (234, 21, 43, '画面柔和治愈心灵', '#FF0000', 3, 229.25, '2026-06-27 01:23:21');
INSERT INTO `danmaku` VALUES (235, 21, 86, '短短片段包含万千情绪', '#FFFF00', 1, 233.71, '2026-06-27 01:23:35');
INSERT INTO `danmaku` VALUES (236, 21, 29, '镜头切换流畅无割裂感', '#00FFFF', 2, 237.06, '2026-06-27 01:23:49');
INSERT INTO `danmaku` VALUES (237, 21, 70, '台词朴素却直击人心', '#FF69B4', 1, 241.52, '2026-06-27 01:24:03');
INSERT INTO `danmaku` VALUES (238, 21, 51, '循环播放根本停不下来', '#FFFFFF', 3, 245.98, '2026-06-27 01:24:17');
INSERT INTO `danmaku` VALUES (239, 21, 90, '视听双重极致享受', '#32CD32', 1, 249.33, '2026-06-27 01:24:31');
INSERT INTO `danmaku` VALUES (240, 21, 34, '氛围感直接拉满满分', '#FF0000', 2, 1.87, '2026-06-27 01:24:45');
INSERT INTO `danmaku` VALUES (241, 21, 67, '构图美学值得学习', '#FFFF00', 1, 7.43, '2026-06-27 01:24:59');
INSERT INTO `danmaku` VALUES (242, 21, 16, '配乐搭配画面相得益彰', '#00FFFF', 3, 11.90, '2026-06-27 01:25:13');
INSERT INTO `danmaku` VALUES (243, 21, 82, '每年重温依旧感动', '#FF69B4', 1, 15.36, '2026-06-27 01:25:27');
INSERT INTO `danmaku` VALUES (244, 21, 47, '此处是全片精华所在', '#FFFFFF', 2, 20.82, '2026-06-27 01:25:41');
INSERT INTO `danmaku` VALUES (245, 21, 75, '人物神态刻画逼真', '#32CD32', 1, 24.17, '2026-06-27 01:25:55');
INSERT INTO `danmaku` VALUES (246, 21, 23, '镜头语言丰富有层次', '#FF0000', 3, 28.63, '2026-06-27 01:26:09');
INSERT INTO `danmaku` VALUES (247, 21, 94, '看完内心久久无法平静', '#FFFF00', 1, 32.09, '2026-06-27 01:26:23');
INSERT INTO `danmaku` VALUES (248, 21, 59, '光影变化烘托情绪', '#00FFFF', 2, 36.54, '2026-06-27 01:26:37');
INSERT INTO `danmaku` VALUES (249, 21, 31, '百看不厌的经典镜头', '#FF69B4', 1, 40.90, '2026-06-27 01:26:51');
INSERT INTO `danmaku` VALUES (250, 21, 87, '台词留白充满想象空间', '#FFFFFF', 3, 44.36, '2026-06-27 01:27:05');
INSERT INTO `danmaku` VALUES (251, 21, 64, '节奏舒缓适合静心观看', '#32CD32', 1, 48.81, '2026-06-27 01:27:19');
INSERT INTO `danmaku` VALUES (252, 21, 40, '制作精良无可挑剔', '#FF0000', 2, 52.17, '2026-06-27 01:27:33');
INSERT INTO `danmaku` VALUES (253, 21, 97, '每一帧都充满诚意', '#FFFF00', 1, 56.62, '2026-06-27 01:27:47');
INSERT INTO `danmaku` VALUES (254, 21, 26, '治愈所有生活疲惫', '#00FFFF', 3, 60.08, '2026-06-27 01:28:01');
INSERT INTO `danmaku` VALUES (255, 21, 71, '镜头推进氛围感拉满', '#FF69B4', 1, 64.54, '2026-06-27 01:28:15');
INSERT INTO `danmaku` VALUES (256, 21, 53, '演技自然代入感超强', '#FFFFFF', 2, 68.89, '2026-06-27 01:28:29');
INSERT INTO `danmaku` VALUES (257, 21, 89, '无数次收藏循环观看', '#32CD32', 1, 72.35, '2026-06-27 01:28:43');
INSERT INTO `danmaku` VALUES (258, 21, 37, '剧情铺垫恰到好处', '#FF0000', 3, 76.80, '2026-06-27 01:28:57');
INSERT INTO `danmaku` VALUES (259, 21, 65, '视听体验顶级水准', '#FFFF00', 1, 80.16, '2026-06-27 01:29:11');
INSERT INTO `danmaku` VALUES (260, 21, 20, '简短片段蕴含深意', '#00FFFF', 2, 84.61, '2026-06-27 01:29:25');
INSERT INTO `danmaku` VALUES (261, 21, 85, '色调统一看着极度舒适', '#FF69B4', 1, 88.07, '2026-06-27 01:29:39');
INSERT INTO `danmaku` VALUES (262, 21, 42, '名场面永远看不腻', '#FFFFFF', 3, 92.53, '2026-06-27 01:29:53');
INSERT INTO `danmaku` VALUES (263, 21, 76, '配乐旋律循环单曲', '#32CD32', 1, 95.88, '2026-06-27 01:30:07');
INSERT INTO `danmaku` VALUES (264, 21, 21, '镜头叙事简洁有力', '#FF0000', 2, 99.34, '2026-06-27 01:30:21');
INSERT INTO `danmaku` VALUES (265, 21, 99, '细节刻画无微不至', '#FFFF00', 1, 103.79, '2026-06-27 01:30:35');
INSERT INTO `danmaku` VALUES (266, 21, 50, '入坑之后反复打卡', '#00FFFF', 3, 107.15, '2026-06-27 01:30:49');
INSERT INTO `danmaku` VALUES (267, 21, 35, '情绪爆发点处理完美', '#FF69B4', 1, 111.60, '2026-06-27 01:31:03');
INSERT INTO `danmaku` VALUES (268, 21, 60, '年度最佳镜头没有之一', '#FFFFFF', 2, 115.06, '2026-06-27 01:31:17');
INSERT INTO `danmaku` VALUES (269, 21, 12, '哈哈哈', '#FFFFFF', 1, 0.00, '2026-06-28 00:48:06');
INSERT INTO `danmaku` VALUES (270, 21, 28, '循环观看无数遍', '#FFFF00', 1, 18.45, '2026-06-27 00:57:22');
INSERT INTO `danmaku` VALUES (271, 21, 28, '循环观看无数遍', '#FFFF00', 1, 18.45, '2026-06-27 00:57:22');

-- ----------------------------
-- Table structure for permission
-- ----------------------------
DROP TABLE IF EXISTS `permission`;
CREATE TABLE `permission`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限名称',
  `code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限编码',
  `resource` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '资源',
  `action` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `code`(`code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of permission
-- ----------------------------
INSERT INTO `permission` VALUES (1, '用户管理', 'user:manage', 'user', 'manage', '2026-04-24 04:29:39');
INSERT INTO `permission` VALUES (2, '视频管理', 'video:manage', 'video', 'manage', '2026-04-24 04:29:39');
INSERT INTO `permission` VALUES (3, '弹幕管理', 'danmaku:manage', 'danmaku', 'manage', '2026-04-24 04:29:39');
INSERT INTO `permission` VALUES (4, '举报管理', 'report:manage', 'report', 'manage', '2026-04-24 04:29:39');
INSERT INTO `permission` VALUES (5, '公告管理', 'announcement:manage', 'announcement', 'manage', '2026-04-24 04:29:39');
INSERT INTO `permission` VALUES (6, '推荐管理', 'recommend:manage', 'recommend', 'manage', '2026-04-24 04:29:39');
INSERT INTO `permission` VALUES (7, '角色管理', 'role:manage', 'role', 'manage', '2026-04-24 04:29:39');
INSERT INTO `permission` VALUES (8, '数据统计', 'stats:view', 'stats', 'view', '2026-04-24 04:29:39');

-- ----------------------------
-- Table structure for private_message
-- ----------------------------
DROP TABLE IF EXISTS `private_message`;
CREATE TABLE `private_message`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `sender_id` bigint(20) NOT NULL COMMENT '发送者用户ID',
  `receiver_id` bigint(20) NOT NULL COMMENT '接收者用户ID',
  `content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息内容',
  `is_read` tinyint(4) NULL DEFAULT 0 COMMENT '是否已读: 0未读 1已读',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_sender_receiver`(`sender_id` ASC, `receiver_id` ASC) USING BTREE,
  INDEX `idx_receiver_read`(`receiver_id` ASC, `is_read` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '私信表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of private_message
-- ----------------------------
INSERT INTO `private_message` VALUES (18, 22, 12, '你好', 1, '2026-06-28 01:11:37');
INSERT INTO `private_message` VALUES (19, 12, 22, '你好', 0, '2026-06-28 09:11:43');

-- ----------------------------
-- Table structure for recommend
-- ----------------------------
DROP TABLE IF EXISTS `recommend`;
CREATE TABLE `recommend`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `video_id` bigint(20) NOT NULL COMMENT '推荐视频ID',
  `position` tinyint(4) NULL DEFAULT 1 COMMENT '1首页推荐/2分类推荐',
  `sort` int(11) NULL DEFAULT 0 COMMENT '排序权重',
  `status` tinyint(4) NULL DEFAULT 1 COMMENT '0禁用/1启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_video_id`(`video_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '推荐内容表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of recommend
-- ----------------------------

-- ----------------------------
-- Table structure for report
-- ----------------------------
DROP TABLE IF EXISTS `report`;
CREATE TABLE `report`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `reporter_id` bigint(20) NOT NULL COMMENT '举报人ID',
  `target_type` tinyint(4) NOT NULL COMMENT '举报对象类型: 1弹幕 2评论 3视频',
  `target_id` bigint(20) NOT NULL COMMENT '举报对象ID',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '举报原因',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '违规分类: 色情/暴力/广告/恶意/其他',
  `status` tinyint(4) NULL DEFAULT 0 COMMENT '0待处理 1已处理-成立 2已处理-不成立',
  `handler_id` bigint(20) NULL DEFAULT NULL COMMENT '处理人ID',
  `handle_result` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '处理结果说明',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `handle_time` datetime NULL DEFAULT NULL COMMENT '处理时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_reporter_id`(`reporter_id` ASC) USING BTREE,
  INDEX `idx_target`(`target_type` ASC, `target_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '举报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of report
-- ----------------------------
INSERT INTO `report` VALUES (4, 12, 1, 243, ' 暴力', '暴力', 2, 1, '通过', '2026-06-28 09:10:50', '2026-06-28 09:25:57');
INSERT INTO `report` VALUES (5, 12, 3, 21, '引战', '恶意', 2, 1, '通过', '2026-06-28 09:11:15', '2026-06-28 09:25:47');
INSERT INTO `report` VALUES (6, 12, 2, 27, '低俗', '色情', 2, 1, '通过', '2026-06-28 09:11:31', '2026-06-28 09:25:38');

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色编码',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '角色描述',
  `status` tinyint(4) NULL DEFAULT 1 COMMENT '0禁用/1启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `code`(`code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of role
-- ----------------------------
INSERT INTO `role` VALUES (1, '超级管理员', 'SUPER_ADMIN', '拥有所有权限', 1, '2026-04-24 04:29:39');
INSERT INTO `role` VALUES (2, '管理员', 'ADMIN', '管理后台权限', 1, '2026-04-24 04:29:39');
INSERT INTO `role` VALUES (3, '创作者', 'CREATOR', '创作者权限', 1, '2026-04-24 04:29:39');
INSERT INTO `role` VALUES (4, '普通用户', 'USER', '基本用户权限', 1, '2026-04-24 04:29:39');
INSERT INTO `role` VALUES (5, '审核员', 'Auditor', '审核视频，弹幕、投诉等', 1, '2026-05-08 14:58:59');

-- ----------------------------
-- Table structure for role_permission
-- ----------------------------
DROP TABLE IF EXISTS `role_permission`;
CREATE TABLE `role_permission`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_id` bigint(20) NOT NULL,
  `permission_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_perm`(`role_id` ASC, `permission_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 43 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色权限关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of role_permission
-- ----------------------------
INSERT INTO `role_permission` VALUES (1, 1, 1);
INSERT INTO `role_permission` VALUES (2, 1, 2);
INSERT INTO `role_permission` VALUES (3, 1, 3);
INSERT INTO `role_permission` VALUES (4, 1, 4);
INSERT INTO `role_permission` VALUES (5, 1, 5);
INSERT INTO `role_permission` VALUES (6, 1, 6);
INSERT INTO `role_permission` VALUES (7, 1, 7);
INSERT INTO `role_permission` VALUES (8, 1, 8);
INSERT INTO `role_permission` VALUES (35, 2, 1);
INSERT INTO `role_permission` VALUES (36, 2, 2);
INSERT INTO `role_permission` VALUES (37, 2, 3);
INSERT INTO `role_permission` VALUES (38, 2, 4);
INSERT INTO `role_permission` VALUES (39, 2, 5);
INSERT INTO `role_permission` VALUES (40, 2, 6);
INSERT INTO `role_permission` VALUES (42, 2, 7);
INSERT INTO `role_permission` VALUES (41, 2, 8);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码（BCrypt加密）',
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像URL',
  `role` tinyint(4) NOT NULL DEFAULT 0 COMMENT '角色: 0-普通用户, 1-管理员',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `creator_status` tinyint(4) NULL DEFAULT 0 COMMENT '0非创作者/1申请中/2已认证创作者',
  `bio` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '个人简介',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  INDEX `idx_username`(`username` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 114 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, '', '管理员', '$2a$10$zVXU8tgbSanim9ked6agvudd8qqKd/j5OWFdCr3BiJCFCqs9KIEFC', NULL, NULL, 1, 1, '2026-04-24 02:04:35', '2026-06-26 23:21:36', 0, NULL);
INSERT INTO `user` VALUES (12, NULL, '好奇宝宝', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', '1914137305@qq.com', 'http://localhost:8081/uploads/avatar/20260626/c59360e12aef4307894151664b241713.png', 0, 1, '2026-06-26 23:11:21', '2026-06-26 23:11:21', 2, '喵喵酱');
INSERT INTO `user` VALUES (13, NULL, '晨晨叠叠', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', '136714@163.com', 'http://localhost:8081/uploads/avatar/20260627/43d1925b97674e01a3e1df2e5879151d.png', 0, 1, '2026-06-27 09:17:28', '2026-06-28 00:51:13', 0, '晨晨叠叠');
INSERT INTO `user` VALUES (14, NULL, '晚风叙', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'wanfengxu23@163.com', NULL, 0, 1, '2026-01-05 08:22:10', '2026-06-28 00:52:14', 0, '喜欢傍晚的微风');
INSERT INTO `user` VALUES (15, NULL, '雾里藏星', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'wulicangxing88@qq.com', NULL, 0, 1, '2026-01-08 10:15:33', '2026-06-28 00:52:14', 1, '追星爱好者');
INSERT INTO `user` VALUES (16, NULL, '山野客', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'shanyeke06@foxmail.com', NULL, 0, 0, '2026-01-12 14:09:47', '2026-06-28 00:52:14', 0, '热爱户外爬山');
INSERT INTO `user` VALUES (17, NULL, '枕星河眠', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'zhenxinghemian9@gmail.com', NULL, 0, 1, '2026-01-15 16:30:22', '2026-06-28 00:52:14', 2, '原创短篇写手');
INSERT INTO `user` VALUES (18, NULL, '橘子海', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'juzihai12@163.com', NULL, 1, 1, '2026-01-18 09:44:11', '2026-06-28 00:52:14', 0, '平台管理员');
INSERT INTO `user` VALUES (19, NULL, '云边邮递', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yunbianyoudi77@qq.com', NULL, 0, 1, '2026-01-20 11:27:55', '2026-06-28 00:52:14', 0, '收集治愈系文案');
INSERT INTO `user` VALUES (20, NULL, '半盏清酒', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'banzhanqingjiu@foxmail.com', NULL, 0, 1, '2026-01-23 13:12:08', '2026-06-28 00:52:14', 1, '古风内容创作者');
INSERT INTO `user` VALUES (21, NULL, '偷月光', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'touyueguang5@gmail.com', NULL, 0, 0, '2026-01-26 15:50:36', '2026-06-28 00:52:14', 0, '日常拍照记录');
INSERT INTO `user` VALUES (22, NULL, '桃枝渡', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'taozhidu34@163.com', 'http://localhost:8081/uploads/avatar/20260628/22f631cae710496ebb2417aae533d238.png', 0, 1, '2026-01-28 08:19:24', '2026-06-28 00:52:14', 2, '手绘插画博主');
INSERT INTO `user` VALUES (23, NULL, '风止意平', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'fengzhiping66@qq.com', NULL, 0, 1, '2026-02-02 10:33:17', '2026-06-28 00:52:14', 0, '佛系生活爱好者');
INSERT INTO `user` VALUES (24, NULL, '青衫客', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'qingshanke9@foxmail.com', NULL, 0, 1, '2026-02-04 12:41:59', '2026-06-28 00:52:14', 0, '爱看武侠小说');
INSERT INTO `user` VALUES (25, NULL, '赴山海行', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'fushanhaixing2@gmail.com', NULL, 0, 1, '2026-02-06 14:26:42', '2026-06-28 00:52:14', 1, '旅行vlog博主');
INSERT INTO `user` VALUES (26, NULL, '甜橘汽水', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'tianjushuqi27@163.com', NULL, 0, 0, '2026-02-09 16:04:13', '2026-06-28 00:52:14', 0, '喜欢甜食饮品');
INSERT INTO `user` VALUES (27, NULL, '观云记', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'guanyunji51@qq.com', NULL, 0, 1, '2026-02-11 09:11:28', '2026-06-28 00:52:14', 2, '风光摄影创作者');
INSERT INTO `user` VALUES (28, NULL, '温酒叙旧', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'wenjiuxujiu@foxmail.com', NULL, 0, 1, '2026-02-14 11:39:51', '2026-06-28 00:52:14', 0, '怀念旧时光');
INSERT INTO `user` VALUES (29, NULL, '雾漫江川', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'wumanjiangchuan8@gmail.com', NULL, 1, 1, '2026-02-16 13:55:04', '2026-06-28 00:52:14', 0, '后台运营管理员');
INSERT INTO `user` VALUES (30, NULL, '芋圆不圆', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yuyuanyuan99@163.com', NULL, 0, 1, '2026-02-19 15:17:30', '2026-06-28 00:52:14', 1, '美食分享达人');
INSERT INTO `user` VALUES (31, NULL, '揽清风', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'lanqingfeng43@qq.com', NULL, 0, 1, '2026-02-22 08:44:22', '2026-06-28 00:52:14', 0, '喜欢安静独处');
INSERT INTO `user` VALUES (32, NULL, '月下酌酒', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yuexiazhuojiu@foxmail.com', NULL, 0, 0, '2026-02-24 10:28:16', '2026-06-28 00:52:14', 0, '古风诗词爱好者');
INSERT INTO `user` VALUES (33, NULL, '山野寻鹿', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'shanyexunlu1@gmail.com', NULL, 0, 1, '2026-03-01 12:05:48', '2026-06-28 00:52:14', 2, '野生动物摄影');
INSERT INTO `user` VALUES (34, NULL, '奶盖三分', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'naigaisanfen67@163.com', NULL, 0, 1, '2026-03-03 14:40:33', '2026-06-28 00:52:14', 0, '奶茶重度爱好者');
INSERT INTO `user` VALUES (35, NULL, '云栖舟', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yunqizhou22@qq.com', NULL, 0, 1, '2026-03-05 16:11:07', '2026-06-28 00:52:14', 1, '水彩绘画博主');
INSERT INTO `user` VALUES (36, NULL, '迟来晚风', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'chilaiwanfeng@foxmail.com', NULL, 0, 1, '2026-03-08 09:32:54', '2026-06-28 00:52:14', 0, '日常碎碎念记录');
INSERT INTO `user` VALUES (37, NULL, '枕云而睡', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'zhenyunershui3@gmail.com', NULL, 0, 0, '2026-03-10 11:16:29', '2026-06-28 00:52:14', 0, '喜欢天空云朵');
INSERT INTO `user` VALUES (38, NULL, '青禾序', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'qinghexu55@163.com', NULL, 0, 1, '2026-03-12 13:47:15', '2026-06-28 00:52:14', 2, '校园文学作者');
INSERT INTO `user` VALUES (39, NULL, '渡川客', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'duchuanke71@qq.com', NULL, 0, 1, '2026-03-15 15:22:41', '2026-06-28 00:52:14', 0, '喜欢江河风景');
INSERT INTO `user` VALUES (40, NULL, '桃雾漫漫', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'taowumanman@foxmail.com', NULL, 1, 1, '2026-03-17 08:56:30', '2026-06-28 00:52:14', 0, '内容审核管理员');
INSERT INTO `user` VALUES (41, NULL, '拾星光', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'shixingguang4@gmail.com', NULL, 0, 1, '2026-03-20 10:41:18', '2026-06-28 00:52:15', 1, '星空摄影爱好者');
INSERT INTO `user` VALUES (42, NULL, '海盐冰茶', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'haiyanbingcha82@163.com', NULL, 0, 1, '2026-03-22 12:19:52', '2026-06-28 00:52:15', 0, '冷饮测评博主');
INSERT INTO `user` VALUES (43, NULL, '观山眠', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'guanshanmian39@qq.com', NULL, 0, 0, '2026-03-25 14:33:06', '2026-06-28 00:52:15', 0, '隐居山林爱好者');
INSERT INTO `user` VALUES (44, NULL, '风卷落樱', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'fengjunluoying@foxmail.com', NULL, 0, 1, '2026-03-27 16:08:44', '2026-06-28 00:52:15', 2, '日系风景画师');
INSERT INTO `user` VALUES (45, NULL, '温棠', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'wentang7@gmail.com', NULL, 0, 1, '2026-04-01 09:25:17', '2026-06-28 00:52:15', 0, '温柔治愈系博主');
INSERT INTO `user` VALUES (46, NULL, '舟渡晚风', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'zhoudowanfeng14@163.com', NULL, 0, 1, '2026-04-03 11:42:38', '2026-06-28 00:52:15', 1, '海边旅行记录');
INSERT INTO `user` VALUES (47, NULL, '青雾行', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'qingwuxing68@qq.com', NULL, 0, 1, '2026-04-05 13:10:55', '2026-06-28 00:52:15', 0, '雾景拍摄爱好者');
INSERT INTO `user` VALUES (48, NULL, '橘色落日', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'juse luori@foxmail.com', NULL, 0, 0, '2026-04-08 15:36:21', '2026-06-28 00:52:15', 0, '只拍落日晚霞');
INSERT INTO `user` VALUES (49, NULL, '寻月归', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'xunyuegui2@gmail.com', NULL, 0, 1, '2026-04-10 08:17:49', '2026-06-28 00:52:15', 2, '夜景摄影师');
INSERT INTO `user` VALUES (50, NULL, '椰椰冻', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yeyedong91@163.com', NULL, 0, 1, '2026-04-12 10:53:14', '2026-06-28 00:52:15', 0, '甜品烘焙爱好者');
INSERT INTO `user` VALUES (51, NULL, '寒山客', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'hanshanke47@qq.com', NULL, 0, 1, '2026-04-15 12:20:37', '2026-06-28 00:52:15', 1, '古风山水写手');
INSERT INTO `user` VALUES (52, NULL, '云间寄信', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yunjianjixin@foxmail.com', NULL, 1, 1, '2026-04-17 14:44:51', '2026-06-28 00:52:15', 0, '用户管理管理员');
INSERT INTO `user` VALUES (53, NULL, '浅酌', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'qianzhuo8@gmail.com', NULL, 0, 0, '2026-04-20 16:12:26', '2026-06-28 00:52:15', 0, '小酌微醺日常');
INSERT INTO `user` VALUES (54, NULL, '星落平湖', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'xingluopinghu33@163.com', NULL, 0, 1, '2026-04-22 09:38:04', '2026-06-28 00:52:15', 2, '湖面星空拍摄');
INSERT INTO `user` VALUES (55, NULL, '桃酥甜', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'taosutian76@qq.com', NULL, 0, 1, '2026-04-25 11:07:19', '2026-06-28 00:52:15', 0, '中式点心爱好者');
INSERT INTO `user` VALUES (56, NULL, '赴云舟', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'fuyunzhou@foxmail.com', NULL, 0, 1, '2026-04-27 13:32:40', '2026-06-28 00:52:15', 1, '云端风景创作');
INSERT INTO `user` VALUES (57, NULL, '晚风辞', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'wanfengci1@gmail.com', NULL, 0, 0, '2026-05-01 15:55:12', '2026-06-28 00:52:15', 0, '伤感文案收集');
INSERT INTO `user` VALUES (58, NULL, '青野漫', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'qingyeman59@163.com', NULL, 0, 1, '2026-05-03 08:29:33', '2026-06-28 00:52:15', 0, '郊外草地拍照');
INSERT INTO `user` VALUES (59, NULL, '摘星辰', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'zhaixingchen28@qq.com', NULL, 0, 1, '2026-05-05 10:46:57', '2026-06-28 00:52:15', 2, '星空手绘创作者');
INSERT INTO `user` VALUES (60, NULL, '米酒微甜', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'mijiuweitian@foxmail.com', NULL, 0, 1, '2026-05-08 12:13:22', '2026-06-28 00:52:15', 0, '自制米酒分享');
INSERT INTO `user` VALUES (61, NULL, '江上月', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'jiangshangyue6@gmail.com', NULL, 1, 1, '2026-05-10 14:37:48', '2026-06-28 00:52:15', 0, '全站运营管理员');
INSERT INTO `user` VALUES (62, NULL, '奶芙团子', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'naifutuanzi84@163.com', NULL, 0, 0, '2026-05-12 16:04:11', '2026-06-28 00:52:15', 1, '甜品申请创作者');
INSERT INTO `user` VALUES (63, NULL, '寻山野', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'xunshanye35@qq.com', NULL, 0, 1, '2026-05-15 09:19:35', '2026-06-28 00:52:15', 0, '徒步登山爱好者');
INSERT INTO `user` VALUES (64, NULL, '雾中诗', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'wuzhongshi@foxmail.com', NULL, 0, 1, '2026-05-17 11:40:20', '2026-06-28 00:52:15', 2, '现代诗歌作者');
INSERT INTO `user` VALUES (65, NULL, '揽月归舟', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'lanyueguizhou5@gmail.com', NULL, 0, 1, '2026-05-20 13:06:44', '2026-06-28 00:52:15', 0, '水上风景拍摄');
INSERT INTO `user` VALUES (66, NULL, '冰柠气泡', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'bingningqipao72@163.com', NULL, 0, 0, '2026-05-22 15:28:17', '2026-06-28 00:52:15', 0, '夏日饮品测评');
INSERT INTO `user` VALUES (67, NULL, '松间客', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'songjianke41@qq.com', NULL, 0, 1, '2026-05-25 08:45:39', '2026-06-28 00:52:15', 1, '森林风景博主');
INSERT INTO `user` VALUES (68, NULL, '云落川', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yunluochuan@foxmail.com', NULL, 0, 1, '2026-05-27 10:12:53', '2026-06-28 00:52:15', 0, '山川风光记录');
INSERT INTO `user` VALUES (69, NULL, '晚风寄书', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'wanfengjishu9@gmail.com', NULL, 1, 1, '2026-06-01 12:36:10', '2026-06-28 00:52:15', 0, '消息后台管理员');
INSERT INTO `user` VALUES (70, NULL, '芋泥冰', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yunibing63@163.com', NULL, 0, 1, '2026-06-03 14:51:42', '2026-06-28 00:52:15', 0, '冰品美食分享');
INSERT INTO `user` VALUES (71, NULL, '观星野', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'guanxingye24@qq.com', NULL, 0, 0, '2026-06-05 16:18:35', '2026-06-28 00:52:15', 2, '野外星空创作者');
INSERT INTO `user` VALUES (72, NULL, '青衫渡', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'qingshandu@foxmail.com', NULL, 0, 1, '2026-06-08 09:22:07', '2026-06-28 00:52:15', 0, '古风穿搭爱好者');
INSERT INTO `user` VALUES (73, NULL, '橘雾', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'juwu3@gmail.com', NULL, 0, 1, '2026-06-10 11:47:14', '2026-06-28 00:52:15', 1, '暖色调摄影');
INSERT INTO `user` VALUES (74, NULL, '江风叙', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'jiangfengxu52@163.com', NULL, 0, 1, '2026-06-12 13:15:29', '2026-06-28 00:52:15', 0, '江边散步随拍');
INSERT INTO `user` VALUES (75, NULL, '奶盖雪顶', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'naigaixueding79@qq.com', NULL, 0, 0, '2026-06-15 15:30:41', '2026-06-28 00:52:15', 0, '奶茶新品测评');
INSERT INTO `user` VALUES (76, NULL, '云间月', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yunjianyue@foxmail.com', NULL, 0, 1, '2026-06-17 08:16:55', '2026-06-28 00:52:15', 2, '月亮主题画师');
INSERT INTO `user` VALUES (77, NULL, '浅山行', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'qianshanxing12@gmail.com', NULL, 1, 1, '2026-06-20 10:34:22', '2026-06-28 00:52:15', 0, '活动运营管理员');
INSERT INTO `user` VALUES (78, NULL, '桃云', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'taoyun66@163.com', NULL, 0, 1, '2026-06-22 12:58:16', '2026-06-28 00:52:15', 0, '粉色系风景爱好者');
INSERT INTO `user` VALUES (79, NULL, '星河渡客', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'xingheduke31@qq.com', NULL, 0, 1, '2026-06-24 14:21:33', '2026-06-28 00:52:15', 1, '宇宙星空图文');
INSERT INTO `user` VALUES (80, NULL, '青雾舟', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'qingwuzhou@foxmail.com', NULL, 0, 0, '2026-06-26 16:45:09', '2026-06-28 00:52:15', 0, '雾天湖边拍摄');
INSERT INTO `user` VALUES (81, NULL, '甜桃汽水', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'tiantaoshuqi4@gmail.com', NULL, 0, 1, '2026-01-06 09:11:22', '2026-06-28 00:52:15', 0, '桃子味饮品爱好者');
INSERT INTO `user` VALUES (82, NULL, '松风叙', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'songfengxu77@163.com', NULL, 0, 1, '2026-01-09 11:36:45', '2026-06-28 00:52:15', 2, '松林风光创作者');
INSERT INTO `user` VALUES (83, NULL, '云栖雾', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yunqiwu29@qq.com', NULL, 0, 1, '2026-01-13 13:52:18', '2026-06-28 00:52:15', 0, '云雾山林随拍');
INSERT INTO `user` VALUES (84, NULL, '温橘', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'wenju@foxmail.com', NULL, 0, 0, '2026-01-16 15:10:34', '2026-06-28 00:52:15', 1, '暖色系图文申请');
INSERT INTO `user` VALUES (85, NULL, '江雾行舟', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'jiangwuxingzhou8@gmail.com', NULL, 0, 1, '2026-01-19 08:33:56', '2026-06-28 00:52:15', 0, '江上雾气风景');
INSERT INTO `user` VALUES (86, NULL, '椰冻冰沙', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yedongbingsha54@163.com', NULL, 0, 1, '2026-01-21 10:49:27', '2026-06-28 00:52:15', 0, '夏日冰沙测评');
INSERT INTO `user` VALUES (87, NULL, '揽山野', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'lanshanye36@qq.com', NULL, 1, 1, '2026-01-24 12:15:41', '2026-06-28 00:52:15', 0, '内容后台管理员');
INSERT INTO `user` VALUES (88, NULL, '星雾漫', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'xingwuman@foxmail.com', NULL, 0, 1, '2026-01-27 14:38:05', '2026-06-28 00:52:15', 2, '星空雾景画师');
INSERT INTO `user` VALUES (89, NULL, '浅酒', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'qianjiu7@gmail.com', NULL, 0, 0, '2026-01-29 16:03:22', '2026-06-28 00:52:15', 0, '低度果酒爱好者');
INSERT INTO `user` VALUES (90, NULL, '云川赴月', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yunchuanfuyue49@163.com', NULL, 0, 1, '2026-02-01 09:27:14', '2026-06-28 00:52:15', 1, '山水月色图文');
INSERT INTO `user` VALUES (91, NULL, '奶霜团子', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'naishuantuanzi62@qq.com', NULL, 0, 1, '2026-02-03 11:51:36', '2026-06-28 00:52:15', 1, '奶油甜品日常分享');
INSERT INTO `user` VALUES (92, NULL, '风栖林', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'fengqilin@foxmail.com', NULL, 0, 1, '2026-02-05 13:22:47', '2026-06-28 00:52:15', 0, '森林林间风光拍摄');
INSERT INTO `user` VALUES (93, NULL, '橘野晚风', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'juyewanfeng10@gmail.com', NULL, 0, 0, '2026-02-07 15:44:12', '2026-06-28 00:52:15', 0, '郊外橘色黄昏记录');
INSERT INTO `user` VALUES (94, NULL, '观星河', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'guanxinghe92@163.com', NULL, 0, 1, '2026-02-08 08:36:51', '2026-06-28 00:52:15', 2, '天文星空实拍博主');
INSERT INTO `user` VALUES (95, NULL, '桃雾汀', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'taowuting37@qq.com', NULL, 0, 1, '2026-02-10 10:18:24', '2026-06-28 00:52:15', 0, '湖边粉色雾景爱好者');
INSERT INTO `user` VALUES (96, NULL, '浅云酌', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'qianyunzhuo@foxmail.com', NULL, 1, 1, '2026-02-12 12:50:37', '2026-06-28 00:52:15', 0, '平台数据管理员');
INSERT INTO `user` VALUES (97, NULL, '松月行', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'songyuexing11@gmail.com', NULL, 0, 1, '2026-02-13 14:27:06', '2026-06-28 00:52:15', 1, '古风松林月亮手绘');
INSERT INTO `user` VALUES (98, NULL, '椰香冰', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yexiangbing75@163.com', NULL, 0, 0, '2026-02-15 16:11:43', '2026-06-28 00:52:15', 0, '椰子类冷饮测评');
INSERT INTO `user` VALUES (99, NULL, '江风揽月', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'jiangfenglanyue44@qq.com', NULL, 0, 1, '2026-02-17 09:04:28', '2026-06-28 00:52:15', 2, '江边夜景摄影创作者');
INSERT INTO `user` VALUES (100, NULL, '云桃叙', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yuntaoxu@foxmail.com', NULL, 0, 1, '2026-02-18 11:33:52', '2026-06-28 00:52:15', 0, '温柔治愈风景文案');
INSERT INTO `user` VALUES (101, NULL, '寻松雾', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'xunsongwu15@gmail.com', NULL, 0, 1, '2026-02-20 13:49:17', '2026-06-28 00:52:15', 1, '山林雾景内容申请');
INSERT INTO `user` VALUES (102, NULL, '甜橘冰', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'tianjubing88@163.com', NULL, 0, 0, '2026-02-21 15:20:09', '2026-06-28 00:52:15', 0, '橘子冰饮爱好者');
INSERT INTO `user` VALUES (103, NULL, '舟行雾', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'zhouxingwu50@qq.com', NULL, 0, 1, '2026-02-23 08:47:33', '2026-06-28 00:52:15', 0, '水上雾中行舟随拍');
INSERT INTO `user` VALUES (104, NULL, '星橘漫', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'xingjumann@foxmail.com', NULL, 1, 1, '2026-02-25 10:55:16', '2026-06-28 00:52:15', 0, '前端页面管理员');
INSERT INTO `user` VALUES (105, NULL, '浅山野', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'qianshanye16@gmail.com', NULL, 0, 1, '2026-02-26 12:38:44', '2026-06-28 00:52:16', 2, '郊外山野图文作者');
INSERT INTO `user` VALUES (106, NULL, '温星茶', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'wenxingcha66@163.com', NULL, 0, 1, '2026-03-02 14:11:29', '2026-06-28 00:52:16', 0, '星空搭配茶饮日常');
INSERT INTO `user` VALUES (107, NULL, '江桃雾', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'jiangtaowu32@qq.com', NULL, 0, 0, '2026-03-04 16:25:57', '2026-06-28 00:52:16', 0, '江边桃花雾景记录');
INSERT INTO `user` VALUES (108, NULL, '云松客', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yunsongke@foxmail.com', NULL, 0, 1, '2026-03-06 09:16:42', '2026-06-28 00:52:16', 1, '云海松林旅行博主');
INSERT INTO `user` VALUES (109, NULL, '风桃行', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'fengtaoxing18@gmail.com', NULL, 0, 1, '2026-03-07 11:44:05', '2026-06-28 00:52:16', 0, '春日桃花随拍爱好者');
INSERT INTO `user` VALUES (110, NULL, '橘星河', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'juxinghe71@163.com', NULL, 1, 1, '2026-03-09 13:17:31', '2026-06-28 00:52:16', 0, '内容审核管理员');
INSERT INTO `user` VALUES (111, NULL, '浅星酌', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'qianxingzhuo40@qq.com', NULL, 0, 1, '2026-03-11 15:32:18', '2026-06-28 00:52:16', 2, '星空氛围感画师');
INSERT INTO `user` VALUES (112, NULL, '椰雾行', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'yewuxing@foxmail.com', NULL, 0, 0, '2026-03-13 08:29:44', '2026-06-28 00:52:16', 0, '海边椰林雾景拍摄');
INSERT INTO `user` VALUES (113, NULL, '揽橘风', '$2a$10$6OlJk2tffejOnkd/kfC3nOmEDxqmdlQ.j/jFQsLNovvvOkjrJ1U0a', 'lanjufeng21@gmail.com', NULL, 0, 1, '2026-03-14 10:46:59', '2026-06-28 00:52:16', 1, '橘色晚风图文创作者');

-- ----------------------------
-- Table structure for user_follow
-- ----------------------------
DROP TABLE IF EXISTS `user_follow`;
CREATE TABLE `user_follow`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `follower_id` bigint(20) NOT NULL COMMENT '关注者用户ID',
  `following_id` bigint(20) NOT NULL COMMENT '被关注者用户ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_follow`(`follower_id` ASC, `following_id` ASC) USING BTREE,
  INDEX `idx_follower`(`follower_id` ASC) USING BTREE,
  INDEX `idx_following`(`following_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户关注表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_follow
-- ----------------------------
INSERT INTO `user_follow` VALUES (1, 6, 5, '2026-04-25 18:02:13');
INSERT INTO `user_follow` VALUES (5, 7, 5, '2026-04-26 22:41:49');
INSERT INTO `user_follow` VALUES (6, 5, 7, '2026-05-08 03:44:44');
INSERT INTO `user_follow` VALUES (7, 9, 7, '2026-05-16 00:42:33');
INSERT INTO `user_follow` VALUES (8, 11, 7, '2026-05-16 10:05:56');
INSERT INTO `user_follow` VALUES (9, 22, 12, '2026-06-28 01:11:31');

-- ----------------------------
-- Table structure for user_video_favorite
-- ----------------------------
DROP TABLE IF EXISTS `user_video_favorite`;
CREATE TABLE `user_video_favorite`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `video_id` bigint(20) NOT NULL COMMENT '视频ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_video`(`user_id` ASC, `video_id` ASC) USING BTREE,
  INDEX `idx_video_id`(`video_id` ASC) USING BTREE,
  CONSTRAINT `user_video_favorite_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `user_video_favorite_ibfk_2` FOREIGN KEY (`video_id`) REFERENCES `video` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 31 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_video_favorite
-- ----------------------------
INSERT INTO `user_video_favorite` VALUES (30, 12, 21, '2026-06-27 19:59:00');

-- ----------------------------
-- Table structure for user_video_like
-- ----------------------------
DROP TABLE IF EXISTS `user_video_like`;
CREATE TABLE `user_video_like`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `video_id` bigint(20) NOT NULL COMMENT '视频ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_video`(`user_id` ASC, `video_id` ASC) USING BTREE,
  INDEX `idx_video_id`(`video_id` ASC) USING BTREE,
  CONSTRAINT `user_video_like_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `user_video_like_ibfk_2` FOREIGN KEY (`video_id`) REFERENCES `video` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户点赞表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_video_like
-- ----------------------------
INSERT INTO `user_video_like` VALUES (18, 12, 21, '2026-06-27 19:58:58');

-- ----------------------------
-- Table structure for user_watch_history
-- ----------------------------
DROP TABLE IF EXISTS `user_watch_history`;
CREATE TABLE `user_watch_history`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `video_id` bigint(20) NOT NULL COMMENT '视频ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '首次观看时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最近观看时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_video`(`user_id` ASC, `video_id` ASC) USING BTREE,
  INDEX `idx_video_id`(`video_id` ASC) USING BTREE,
  INDEX `idx_update_time`(`user_id` ASC, `update_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户观看历史表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_watch_history
-- ----------------------------
INSERT INTO `user_watch_history` VALUES (1, 13, 24, '2026-06-27 09:35:47', '2026-06-27 09:36:33');
INSERT INTO `user_watch_history` VALUES (2, 13, 23, '2026-06-27 09:37:03', '2026-06-27 09:38:49');
INSERT INTO `user_watch_history` VALUES (3, 13, 21, '2026-06-27 09:37:05', '2026-06-27 15:05:09');
INSERT INTO `user_watch_history` VALUES (4, 12, 21, '2026-06-27 09:38:25', '2026-06-28 09:26:07');
INSERT INTO `user_watch_history` VALUES (5, 12, 23, '2026-06-27 09:43:55', '2026-06-27 23:18:13');
INSERT INTO `user_watch_history` VALUES (6, 12, 24, '2026-06-27 09:44:04', '2026-06-28 00:40:50');
INSERT INTO `user_watch_history` VALUES (7, 22, 23, '2026-06-28 01:11:31', '2026-06-28 01:11:31');
INSERT INTO `user_watch_history` VALUES (8, 12, 26, '2026-06-28 09:26:26', '2026-06-28 09:26:26');

-- ----------------------------
-- Table structure for video
-- ----------------------------
DROP TABLE IF EXISTS `video`;
CREATE TABLE `video`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '视频ID',
  `user_id` bigint(20) NOT NULL COMMENT '上传用户ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '视频标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '视频描述',
  `cover_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面URL',
  `video_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '视频文件URL',
  `category_id` bigint(20) NULL DEFAULT NULL COMMENT '分类ID',
  `tags` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '标签，逗号分隔',
  `view_count` bigint(20) NOT NULL DEFAULT 0 COMMENT '播放量',
  `like_count` bigint(20) NOT NULL DEFAULT 0 COMMENT '点赞数',
  `favorite_count` bigint(20) NOT NULL DEFAULT 0 COMMENT '收藏数',
  `danmaku_count` bigint(20) NOT NULL DEFAULT 0 COMMENT '弹幕数',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '状态: 0-待审核, 1-已发布, 2-已下架',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `pending_title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '待审核标题',
  `pending_description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '待审核简介',
  `pending_cover_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '待审核封面',
  `pending_category_id` bigint(20) NULL DEFAULT NULL COMMENT '待审核分类',
  `pending_tags` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '待审核标签',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_category_id`(`category_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  CONSTRAINT `video_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `video_ibfk_2` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 31 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '视频表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of video
-- ----------------------------
INSERT INTO `video` VALUES (21, 12, '[无损]You _ Lane 8 & Kasablanca', '[无损]You _ Lane 8 & Kasablanca', 'http://localhost:8081/uploads/cover/20260626/c435ad904fee4faa873068cd5ecce8a1', 'http://localhost:8081/uploads/video/20260626/78e28399740a4067ab78188c8a1241a0.mp4', 3, '音乐，高音质', 30, 1, 1, 3, 1, '2026-06-26 23:57:47', '2026-06-26 23:57:47', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `video` VALUES (22, 12, '【4K·HiRes】Departures〜あなたにおくるアイの歌〜(原版. 罪恶王冠ED)', '【4K·HiRes】Departures〜あなたにおくるアイの歌〜(原版. 罪恶王冠ED)', 'http://localhost:8081/uploads/cover/20260627/c2a3740c9d144681962c034c27b9e45f.png', 'http://localhost:8081/uploads/video/20260627/9670d2ab20bc408f9b566cc6bde60e4b.mp4', 3, 'HiRes', 0, 0, 0, 0, 2, '2026-06-27 08:52:20', '2026-06-27 08:52:20', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `video` VALUES (23, 12, '【地平线4】百万级录音棚听《Intro+A Moment Apart》—ODESZA《极限竞速：地平线4》BGM【Hi-Res】', '【地平线4】百万级录音棚听《Intro+A Moment Apart》—ODESZA《极限竞速：地平线4》BGM【Hi-Res】', 'http://localhost:8081/uploads/cover/20260627/c7403752632c4e2ebc2d5c5d3f728eec', 'http://localhost:8081/uploads/video/20260627/dc8e43a2deef4e3f8340b100beac62b9.mp4', 3, '音乐', 20, 0, 0, 0, 1, '2026-06-27 08:53:15', '2026-06-27 08:53:15', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `video` VALUES (24, 12, '【4K·HiRes】云宫迅音 (原版. 黑神话·悟空)', '【4K·HiRes】云宫迅音 (原版. 黑神话·悟空)', 'http://localhost:8081/uploads/cover/20260627/5385cb9b918b42f88e70792f50b250e7.png', 'http://localhost:8081/uploads/video/20260627/551d36d1ce754a4584da8dc808cfb5e7.mp4', 3, '', 20, 0, 0, 0, 1, '2026-06-27 08:54:20', '2026-06-27 08:54:20', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `video` VALUES (25, 12, '【4K·HiRes】エウテルペ  Euterpe(原版. 罪恶王冠OST) - V49_mkv封装', '【4K·HiRes】エウテルペ  Euterpe(原版. 罪恶王冠OST) - V49_mkv封装', 'http://localhost:8081/uploads/cover/20260627/9beef950d9ca48668117b80e49ba35f4.png', 'http://localhost:8081/uploads/video/20260627/6bedca237af64f47988841aa76c67bbc.mp4', NULL, '', 0, 0, 0, 0, 0, '2026-06-27 08:57:55', '2026-06-27 21:05:34', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `video` VALUES (26, 22, 'DDR2内存颗粒价格暴涨｜显卡日报6月23日', '', 'http://localhost:8081/uploads/cover/20260628/96a1ca2d030a43be82c7ed5e13810a2e', 'http://localhost:8081/uploads/video/20260628/5d99d6eb6091409297eb8ef60b9b1bcd.mp4', 4, '显卡', 0, 0, 0, 0, 1, '2026-06-23 00:54:56', '2026-06-23 00:54:56', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `video` VALUES (27, 22, 'AMD核显有救了：FSR4.1即将支持｜显卡日报6月24日', '', 'http://localhost:8081/uploads/cover/20260628/c5e5d83972284838a82d46981b891f6a', 'http://localhost:8081/uploads/video/20260628/902242768ee840d19b975cdd68f2c7e5.mp4', 4, '显卡', 0, 0, 0, 0, 1, '2026-06-24 00:57:24', '2026-06-24 01:10:36', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `video` VALUES (28, 22, '联想：内存价格“永远”不会回到去年的水平｜显卡日报6月25日', '', 'http://localhost:8081/uploads/cover/20260628/f69ebba1c6dc46a78fa1a5c9cb2ca697', 'http://localhost:8081/uploads/video/20260628/abaaf4dcd444445096ffd71631bf7fdd.mp4', 4, '显卡', 0, 0, 0, 0, 1, '2026-06-25 00:57:40', '2026-06-25 01:10:28', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `video` VALUES (29, 22, '长鑫存储产能暴涨：比三星海力士加起来都多｜显卡日报6月26日', '', 'http://localhost:8081/uploads/cover/20260628/f41f7163e242437ab9198b1f02de4d55', 'http://localhost:8081/uploads/video/20260628/b222d98f359a4005982299e28e31c43a.mp4', 4, '显卡', 0, 0, 0, 0, 1, '2026-06-26 00:57:54', '2026-06-26 01:10:25', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `video` VALUES (30, 22, '锐龙5800X3D震撼上市：国行价2599元｜显卡日报6月27日', '', 'http://localhost:8081/uploads/cover/20260628/aae614d3832240d9b74c84a2cc0d27a7', 'http://localhost:8081/uploads/video/20260628/554125ef5d0c4e72b09aab22d034d995.mp4', 4, '显卡', 0, 0, 0, 0, 1, '2026-06-27 00:58:13', '2026-06-27 01:10:21', NULL, NULL, NULL, NULL, NULL);

-- ----------------------------
-- Table structure for violation_category
-- ----------------------------
DROP TABLE IF EXISTS `violation_category`;
CREATE TABLE `violation_category`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `penalty_level` tinyint(4) NULL DEFAULT 1,
  `sort_order` int(11) NULL DEFAULT 0,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of violation_category
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;
