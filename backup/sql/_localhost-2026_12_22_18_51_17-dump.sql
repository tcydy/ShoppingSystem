-- MySQL dump 10.13  Distrib 9.7.0, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: e_commerce
-- ------------------------------------------------------
-- Server version	9.7.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
SET @MYSQLDUMP_TEMP_LOG_BIN = @@SESSION.SQL_LOG_BIN;
SET @@SESSION.SQL_LOG_BIN= 0;

--
-- GTID state at the beginning of the backup 
--

SET @@GLOBAL.GTID_PURGED=/*!80000 '+'*/ '2ad9a8b4-58e6-11f1-8258-d880836c35f6:1-1163';

--
-- Table structure for table `address`
--

DROP TABLE IF EXISTS `address`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `address` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '收货人姓名',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '地址',
  `info` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '具体地址',
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系电话',
  `user_id` int DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `address`
--

/*!40000 ALTER TABLE `address` DISABLE KEYS */;
INSERT INTO `address` (`id`, `name`, `address`, `info`, `phone`, `user_id`) VALUES (1,'张三','广东省/广州市/海珠区','新港西路152号 1栋201','13800138000',1),(2,'张三','广东省/广州市/海珠区','新港西路152号 1栋201','13800138000',1),(3,'张三','广东省/广州市/海珠区','新港西路152号 1栋201','13800138000',1);
/*!40000 ALTER TABLE `address` ENABLE KEYS */;

--
-- Table structure for table `banner`
--

DROP TABLE IF EXISTS `banner`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `banner` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '说明',
  `img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '图片',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `banner`
--

/*!40000 ALTER TABLE `banner` DISABLE KEYS */;
INSERT INTO `banner` (`id`, `name`, `img`) VALUES (1,'我们为您的每一笔交易保驾护航','9a6267fabd9468b88c2bfe11879b226.jpg'),(2,'好物上新直降，省心好价即刻入手','liwu.jpg'),(3,'品质优选好货，限时福利别错过','gift.jpg');
/*!40000 ALTER TABLE `banner` ENABLE KEYS */;

--
-- Table structure for table `cart`
--

DROP TABLE IF EXISTS `cart`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` int NOT NULL COMMENT '所属用户ID',
  `goods_id` int NOT NULL COMMENT '商品ID',
  `number` int NOT NULL DEFAULT '1' COMMENT '购买数量',
  `checked` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否选中：t-已选中(默认),f-未选中',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '加入购物车时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart`
--

/*!40000 ALTER TABLE `cart` DISABLE KEYS */;
INSERT INTO `cart` (`id`, `user_id`, `goods_id`, `number`, `checked`, `create_time`, `update_time`) VALUES (1,1,22,3,1,'2026-12-18 21:56:04','2026-12-22 11:26:34'),(2,1,21,2,1,'2026-12-18 21:56:47','2026-12-18 21:56:46');
/*!40000 ALTER TABLE `cart` ENABLE KEYS */;

--
-- Table structure for table `chat`
--

DROP TABLE IF EXISTS `chat`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'id',
  `text` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '文本内容',
  `type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '文本类型',
  `time` datetime DEFAULT NULL COMMENT '创建时间',
  `from_user_id` int DEFAULT NULL COMMENT '来自用户id',
  `from_user_role` int NOT NULL DEFAULT '0' COMMENT '发送方身份 0-买家 1-商家 2-管理员',
  `to_user_id` int DEFAULT NULL COMMENT '发往用户id',
  `to_user_role` int NOT NULL DEFAULT '0' COMMENT '接收方身份 0-买家 1-商家 2-管理员',
  `is_read` tinyint DEFAULT NULL COMMENT '是否已读',
  PRIMARY KEY (`id`),
  KEY `chat_sys_user_id_fk` (`from_user_id`),
  KEY `chat_sys_user_id_fk_2` (`to_user_id`),
  CONSTRAINT `chat_sys_user_id_fk` FOREIGN KEY (`from_user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chat_sys_user_id_fk_2` FOREIGN KEY (`to_user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天管理';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chat`
--

/*!40000 ALTER TABLE `chat` DISABLE KEYS */;
INSERT INTO `chat` (`id`, `text`, `type`, `time`, `from_user_id`, `from_user_role`, `to_user_id`, `to_user_role`, `is_read`) VALUES (1,'老板，这个还包邮吗？','text','2026-12-22 14:35:02',1,0,1,1,1),(2,'包邮的，今天就能发。','text','2026-12-22 14:35:02',1,1,1,0,1),(3,'伪造测试','text','2026-12-22 14:35:02',1,0,1,1,1);
/*!40000 ALTER TABLE `chat` ENABLE KEYS */;

--
-- Table structure for table `coupon`
--

DROP TABLE IF EXISTS `coupon`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `coupon` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) NOT NULL COMMENT '券名称（如：新人满减券）',
  `type` tinyint NOT NULL COMMENT '券类型：1-满减券，2-折扣券，3-无门槛代金券',
  `amount` decimal(10,2) NOT NULL COMMENT '面额（满减填具体金额如10；折扣填0.85代表85折）',
  `remain_count` int NOT NULL COMMENT '剩余库存（领一张减1，防止超发）',
  `threshold` decimal(10,2) DEFAULT '0.00' COMMENT '使用门槛（如满100可用，无门槛填0）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='优惠券模板表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `coupon`
--

/*!40000 ALTER TABLE `coupon` DISABLE KEYS */;
INSERT INTO `coupon` (`id`, `name`, `type`, `amount`, `remain_count`, `threshold`, `create_time`) VALUES (1,'满100减10',1,10.00,99,100.00,'2026-12-18 22:04:26'),(2,'8折优惠卷',2,0.80,10,200.00,'2026-12-18 22:05:37'),(3,'9折优惠卷',2,0.90,10,200.00,'2026-12-18 22:05:47'),(4,'100代金券',3,100.00,8,0.00,'2026-12-18 22:06:26');
/*!40000 ALTER TABLE `coupon` ENABLE KEYS */;

--
-- Table structure for table `goods`
--

DROP TABLE IF EXISTS `goods`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `goods` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品名称',
  `content` longtext COLLATE utf8mb4_unicode_ci COMMENT '商品详情信息',
  `img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品图',
  `img_list` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品多图',
  `type_id` int DEFAULT NULL COMMENT '分类id',
  `price` decimal(10,2) DEFAULT NULL COMMENT '价格',
  `re_price` decimal(10,2) DEFAULT NULL COMMENT '原来价格',
  `place` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '地点',
  `shipment` int DEFAULT NULL COMMENT '发货设置（0-包邮，1-邮费）',
  `ship_price` decimal(10,2) DEFAULT NULL COMMENT '邮费价格',
  `seller_id` int DEFAULT NULL COMMENT '发布用户id',
  `page_view` int DEFAULT NULL COMMENT '浏览量',
  `status` int DEFAULT NULL COMMENT '商品状态',
  `number` int NOT NULL COMMENT '商品数量',
  `create_time` datetime DEFAULT NULL COMMENT '发布日期',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `goods`
--

/*!40000 ALTER TABLE `goods` DISABLE KEYS */;
INSERT INTO `goods` (`id`, `name`, `content`, `img`, `img_list`, `type_id`, `price`, `re_price`, `place`, `shipment`, `ship_price`, `seller_id`, `page_view`, `status`, `number`, `create_time`) VALUES (1,'户外便携大容量露营双肩包防水耐磨登山背包','<p>这款户外背包采用优质耐磨防水面料，细密面料可以抵御日常泼溅与小雨侵袭，户外遇到突发天气也能更好保护包内物品，不易受潮。包内科学规划多隔层分区收纳空间，主仓、副袋、小插袋各司其职，衣物、水壶、充电宝、证件、随身小物件可以分开摆放，不用翻找，取用方便，告别包里杂乱的困扰。</p><p>背负系统经过优化设计，背部大面积透气网垫搭配弹性支撑结构，空气可以流通，长时间背负不容易闷汗闷热；肩带做了加厚缓冲处理，受力均匀，有效分散重量，背负轻盈舒适，久背也不压肩。无论是徒步登山、露营野餐，还是短途出游、日常通勤都很合适，结实耐用、实用性强，轻松适配各类户外场景，是你户外出行省心靠谱的好搭档。</p>','bag3.jpg','1.jpg,2.jpg',7,189.00,329.00,'广州天河',1,12.00,2,10,0,250,'2026-12-18 21:36:19'),(2,'大容量户外露营双肩背包','防水面料，分区收纳，背负透气不压肩，户外出行好搭档','bag1.jpg','1.jpg,2.jpg',7,189.00,329.00,'广州天河',1,12.00,1,1,0,250,'2026-12-18 21:36:59'),(3,'防水耐磨登山包大容量设计可户外露营使用便携双肩款','防水面料，分区收纳，背负透气不压肩，户外出行好搭档','bag2.jpg','1.jpg,2.jpg',7,189.00,329.00,'广州天河',1,12.00,1,5,0,248,'2026-12-18 21:37:00'),(4,'高清无线蓝牙耳机长续航降噪入耳式耳机','主动降噪，高清音质，超长续航，通勤追剧游戏都合适','erji.jpg','',1,120.00,249.00,'佛山顺德',0,0.00,1,5,0,399,'2026-12-18 21:39:09'),(5,'机械键盘RGB背光有线电竞游戏键盘','清脆轴体，RGB炫彩灯光，全键无冲，游戏办公手感在线','jixiejianpan.jpg','',2,230.00,399.00,'深圳宝安',1,8.00,1,0,0,106,'2026-12-18 21:39:36'),(6,'平板手绘板数位板电脑绘画手写板','压感灵敏，线条流畅，绘图设计、手写批注轻松搞定','shouhuiban.jpg','',1,350.00,599.00,'广州越秀',1,10.00,1,1,0,799,'2026-12-18 21:40:59'),(7,'运动相机4K高清防抖水下摄像机','4K超清拍摄，强力防抖，防水机身，骑行潜水记录精彩瞬间','yundongxiangji.jpg','',7,680.00,999.00,'东莞虎门',0,0.00,1,0,0,12,'2026-12-18 21:41:37'),(8,'桌面显示器增高架收纳台式电脑支架','抬高视线保护颈椎，自带收纳空间，整洁你的桌面','jixiebi.jpg','',2,45.00,89.00,'广州番禺',1,6.00,2,0,0,35,'2026-12-18 21:42:30'),(9,'快充充电宝20000毫安大容量移动电源','大容量多口快充，小巧便携，出门在外告别电量焦虑','chongdianbao.jpg','',1,75.00,159.00,'佛山禅城',0,0.00,1,0,0,50,'2026-12-18 21:42:48'),(10,'单反相机三脚架便携折叠摄影支架','稳固承重，快速开合，轻便易携带，拍照录像稳定出片','sanjiaojia.jpg','',7,160.00,268.00,'中山小榄',1,15.00,1,0,0,18,'2026-12-18 21:43:13'),(11,'家用多功能空气炸锅','无油低脂烘烤，多模式调节，操作简单，美食轻松制作','kongqizhaguo.jpg','',3,249.00,399.00,'广州番禺',1,8.00,1,0,0,22,'2026-12-18 21:48:01'),(12,'落地循环电风扇','多档风速调节，送风柔和，静音运行，四季可用','dianfengshan.jpg','',3,159.00,229.00,'东莞虎门',0,0.00,2,0,0,18,'2026-12-18 21:48:11'),(13,'休闲纯棉T恤','柔软透气面料，简约百搭，日常通勤休闲都合适','yifu.jpg','',4,59.00,99.00,'中山小榄',1,6.00,1,1,0,50,'2026-12-18 21:48:18'),(14,'透气高回弹运动鞋','轻便缓震鞋底，透气鞋面，久走不累，潮流好搭配','yundongxie.jpg','',4,139.00,219.00,'广州越秀',1,9.00,1,0,0,27,'2026-12-18 21:48:24'),(15,'新鲜当季草莓礼盒','产地直采，果香浓郁，果肉饱满，现摘现发','caomei.jpg','',5,45.00,79.00,'广州从化',1,15.00,2,0,0,20,'2026-12-18 21:49:47'),(16,'网红混合坚果零食大礼包','多种坚果组合，香脆可口，独立小包装，追剧解馋优选','jianguo.jpg','',5,68.00,108.00,'北京朝阳',0,0.00,1,0,0,44,'2026-12-18 21:50:24'),(17,'简约实木书桌','稳固承重，原木质感，布局合理，居家办公学习通用','muzhuo.jpg','',6,399.00,599.00,'广州花都',1,30.00,1,0,0,8,'2026-12-18 21:52:37'),(18,'加厚水洗棉四件套','柔软亲肤，不易起球，花色清新，四季舒适睡眠','chuangdan.jpg','',6,199.00,329.00,'东莞南城',1,12.00,1,0,0,14,'2026-12-18 21:52:37'),(19,'可折叠瑜伽垫','防滑耐磨，回弹好，隔音减震，居家健身必备','yujiadian.jpg','',7,49.00,89.00,'深圳龙华',0,0.00,1,0,0,33,'2026-12-18 21:52:37'),(20,'轻量化露营天幕','防水防晒，搭建简单，便携收纳，户外露营遮阳防雨','tianmu.jpg','',7,279.00,429.00,'广州增城',1,18.00,1,0,0,11,'2026-12-18 21:52:37'),(21,'文学经典精装书籍','纸质厚实，排版清晰，收藏阅读两相宜','shu.jpg','',8,36.00,58.00,'广州海珠',1,5.00,1,1,0,36,'2026-12-18 21:52:37'),(22,'学生按动中性笔套装','书写顺滑不断墨，握感舒适，大容量，学生日常书写','pen.jpg','',8,19.00,35.00,'佛山南海',0,0.00,1,1,0,53,'2026-12-18 21:52:37'),(23,'旗舰智能手机','高清大屏，性能强劲，续航持久，日常游戏通讯都流畅','iphone.jpg','',1,2499.00,2999.00,'深圳福田',1,15.00,1,0,0,20,'2026-12-22 11:35:21'),(24,'高刷平板电脑','轻薄机身，触控灵敏，追剧学习绘画多场景适用','ipad.jpg','',1,1299.00,1699.00,'深圳南山',1,15.00,1,0,0,15,'2026-12-22 11:35:21'),(25,'无线降噪耳机','主动降噪，高清音质，长续航，佩戴舒适','wuxianerji.jpg','',1,299.00,459.00,'东莞松山湖',0,0.00,1,0,0,50,'2026-12-22 11:35:21'),(26,'氮化镓快充套装','小巧便携，多口输出，安全稳定，手机平板通用','chongdianqi.jpg','',1,69.00,99.00,'惠州仲恺',0,0.00,1,0,0,80,'2026-12-22 11:35:21');
/*!40000 ALTER TABLE `goods` ENABLE KEYS */;

--
-- Table structure for table `notice`
--

DROP TABLE IF EXISTS `notice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notice` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '标题',
  `info` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '内容',
  `time` datetime DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notice`
--

/*!40000 ALTER TABLE `notice` DISABLE KEYS */;
INSERT INTO `notice` (`id`, `name`, `info`, `time`) VALUES (1,'电商平台升级公告','为了用户体验我们将升级该平台！','2026-12-22 10:44:21'),(2,'平台规则公示','入驻商家需遵守平台商品发布规范，禁止售卖违禁商品；平台将不定期抽检商品，违规商品将下架并按规则处罚。','2026-12-22 11:25:38');
/*!40000 ALTER TABLE `notice` ENABLE KEYS */;

--
-- Table structure for table `order_log`
--

DROP TABLE IF EXISTS `order_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_log` (
  `id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `order_no` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `action` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'CREATE/PAY/SHIP/RECEIPT/CANCEL/UNDO_xxx',
  `action_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `before_status` int DEFAULT NULL,
  `after_status` int DEFAULT NULL,
  `operator_id` int DEFAULT NULL,
  `operator_role` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `remark` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `undone` tinyint(1) NOT NULL DEFAULT '0',
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order_undone` (`order_id`,`undone`),
  KEY `idx_order_time` (`order_id`,`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_log`
--

/*!40000 ALTER TABLE `order_log` DISABLE KEYS */;
INSERT INTO `order_log` (`id`, `order_id`, `order_no`, `action`, `action_name`, `before_status`, `after_status`, `operator_id`, `operator_role`, `remark`, `undone`, `create_time`) VALUES (1,1,'20261218225050844785','CREATE','创建订单',0,0,1,'ROLE_USER','下单',0,'2026-12-18 22:50:50'),(2,1,'20261218225050844785','PAY','付款',0,1,1,'ROLE_USER',NULL,0,'2026-12-18 22:51:59'),(3,1,'20261218225050844785','SHIP','发货',1,2,1,'ROLE_USER','发货',0,'2026-12-18 22:52:44'),(4,1,'20261218225050844785','RECEIPT','确认收货',2,3,1,'ROLE_USER','确认收货',0,'2026-12-18 22:52:57'),(5,2,'20261222112124588825','CREATE','创建订单',0,0,1,'ROLE_USER','下单',0,'2026-12-22 11:21:25'),(6,2,'20261222112124588825','PAY','付款',0,1,1,'ROLE_USER',NULL,0,'2026-12-22 11:23:42'),(7,3,'20261222112407612942','CREATE','创建订单',0,0,1,'ROLE_USER','下单',0,'2026-12-22 11:24:08'),(8,4,'20261222112407183395','CREATE','创建订单',0,0,1,'ROLE_USER','下单',0,'2026-12-22 11:24:08'),(9,3,'20261222112407612942','PAY','付款',0,1,1,'ROLE_USER',NULL,0,'2026-12-22 11:24:17'),(10,4,'20261222112407183395','PAY','付款',0,1,1,'ROLE_USER',NULL,0,'2026-12-22 11:24:23'),(11,5,'20261222133323749193','CREATE','创建订单',0,0,1,'ROLE_USER','下单',0,'2026-12-22 13:33:24'),(12,5,'20261222133323749193','PAY','付款',0,1,1,'ROLE_USER',NULL,0,'2026-12-22 13:33:28'),(13,2,'20261222112124588825','SHIP','发货',1,2,1,'ROLE_SELLER','发货',0,'2026-12-22 15:20:25'),(14,6,'20261222154702074735','CREATE','创建订单',0,0,1,'ROLE_USER','下单',0,'2026-12-22 15:47:03');
/*!40000 ALTER TABLE `order_log` ENABLE KEYS */;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `no` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '订单编号(唯一流水号，如时间戳+随机数)',
  `goods_id` int NOT NULL COMMENT '商品ID',
  `goods_name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品名称快照',
  `goods_img` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品图片快照',
  `goods_price` decimal(10,2) NOT NULL COMMENT '购买时的单价',
  `seller_id` int NOT NULL COMMENT '卖家用户ID(冗余自goods表，方便卖家查单)',
  `user_id` int NOT NULL COMMENT '买家用户ID',
  `number` int NOT NULL DEFAULT '1' COMMENT '购买数量',
  `total_amount` decimal(10,2) NOT NULL COMMENT '商品总价(单价*数量)',
  `ship_price` decimal(10,2) DEFAULT '0.00' COMMENT '运费',
  `user_coupon_id` int DEFAULT NULL COMMENT '使用的用户优惠券ID(关联user_coupon表)',
  `pay_amount` decimal(10,2) NOT NULL COMMENT '实付金额(总价+运费-优惠)',
  `address_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '收货人姓名',
  `address_phone` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '收货人电话',
  `address_address` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '收货地址',
  `address_info` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '订单状态：0-待付款, 1-待发货, 2-待收货, 3-已完成, 4-已取消, 5-已退款',
  `pay_type` int DEFAULT NULL COMMENT '支付方式(如：0=WECHAT, 1=ALIPAY，2=银行卡)',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `express_no` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '快递单号',
  `user_rate` int DEFAULT NULL COMMENT '买家评分',
  `user_review` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '买家评论',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `orders_no_uindex` (`no`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` (`id`, `no`, `goods_id`, `goods_name`, `goods_img`, `goods_price`, `seller_id`, `user_id`, `number`, `total_amount`, `ship_price`, `user_coupon_id`, `pay_amount`, `address_name`, `address_phone`, `address_address`, `address_info`, `status`, `pay_type`, `pay_time`, `express_no`, `user_rate`, `user_review`, `create_time`, `update_time`) VALUES (1,'20261218225050844785',22,'学生按动中性笔套装','http://localhost:8080/files/goods20.jpg',19.00,1,1,2,38.00,0.00,2,38.00,'张三','13800138000','广东省/广州市/海珠区','新港西路152号 1栋201',3,0,'2026-12-18 22:51:59','SF1234567890',5,'东西很好，卖家发货快','2026-12-18 22:50:50','2026-12-18 22:52:57'),(2,'20261222112124588825',4,'高清无线蓝牙耳机长续航降噪入耳式耳机','erji.jpg',120.00,1,1,1,120.00,0.00,3,20.00,'张三','13800138000','广东省/广州市/海珠区','新港西路152号 1栋201',2,0,'2026-12-22 11:23:42','JT2087461935740',NULL,NULL,'2026-12-22 11:21:25','2026-12-22 15:20:25'),(3,'20261222112407612942',22,'学生按动中性笔套装','http://localhost:8080/files/goods20.jpg',19.00,1,1,5,95.00,0.00,NULL,95.00,'张三','13800138000','广东省/广州市/海珠区','新港西路152号 1栋201',1,2,'2026-12-22 11:24:17',NULL,NULL,NULL,'2026-12-22 11:24:08','2026-12-22 11:24:17'),(4,'20261222112407183395',21,'文学经典精装书籍','http://localhost:8080/files/goods19.jpg',36.00,1,1,2,72.00,5.00,NULL,77.00,'张三','13800138000','广东省/广州市/海珠区','新港西路152号 1栋201',1,1,'2026-12-22 11:24:23',NULL,NULL,NULL,'2026-12-22 11:24:08','2026-12-22 11:24:23'),(5,'20261222133323749193',3,'户外便携大容量露营双肩包防水耐磨登山背包','O1CN01JrMta51Wh9darPF7K_!!4611686018427379731-0-item_pic.jpg_q50.jpg_.webp',189.00,1,1,2,378.00,12.00,NULL,390.00,'张三','13800138000','广东省/广州市/海珠区','新港西路152号 1栋201',1,1,'2026-12-22 13:33:28',NULL,NULL,NULL,'2026-12-22 13:33:24','2026-12-22 13:33:28'),(6,'20261222154702074735',6,'平板手绘板数位板电脑绘画手写板','shouhuiban.jpg',350.00,1,1,1,350.00,10.00,NULL,360.00,'张三','13800138000','广东省/广州市/海珠区','新港西路152号 1栋201',0,NULL,NULL,NULL,NULL,NULL,'2026-12-22 15:47:03','2026-12-22 15:47:03');
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;

--
-- Table structure for table `sys_admin`
--

DROP TABLE IF EXISTS `sys_admin`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_admin` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `nickname` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `avatar_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_admin`
--

/*!40000 ALTER TABLE `sys_admin` DISABLE KEYS */;
INSERT INTO `sys_admin` (`id`, `username`, `nickname`, `password`, `avatar_url`) VALUES (1,'test003','测试管理员','$2a$10$tmylRe/I6iIuFn7270hv4OqZyBpDUrbhZdSy1sq5qseh4vBST2Ht2','36937a33459c48b78da5ce82eed03459.png'),(2,'admin1','管理员1','$2a$10$XjIE8Dc9P8KTmyJ/iwuTmexkziUyST0Je5Vboa6yL527U2536XFzO','5c275114873c4c478db61ed568fd5353.jpg'),(3,'admin2','管理员2','$2a$10$xUqsdRmBtNl8ZiGAi4Q9CeOXBpWXWfAfInpUWHpIQvr.anrbUA/Aq','742af0ea29004bb5a950881f4d323fbc.jpg');
/*!40000 ALTER TABLE `sys_admin` ENABLE KEYS */;

--
-- Table structure for table `sys_seller`
--

DROP TABLE IF EXISTS `sys_seller`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_seller` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(255) NOT NULL COMMENT '用户名',
  `nickname` varchar(255) DEFAULT NULL COMMENT '昵称',
  `password` varchar(255) NOT NULL COMMENT '密码',
  `avatar_url` varchar(255) DEFAULT NULL COMMENT '头像',
  PRIMARY KEY (`id`),
  UNIQUE KEY `sys_seller_username_uindex` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商家';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_seller`
--

/*!40000 ALTER TABLE `sys_seller` DISABLE KEYS */;
INSERT INTO `sys_seller` (`id`, `username`, `nickname`, `password`, `avatar_url`) VALUES (1,'test002','户外运动商品旗舰店','$2a$10$NsqXitIR2hzSgpZcu7oiaeqGkqcvMoWyg9Xj7lySggritMpZc7QLa','b850cd05550647ddb87b5b9df0bcce52.jpg'),(2,'seller1','商家1','$2a$10$IAofcZKAZqkFEQ.EiCqN4Okx.2Ehq3n7KpgUO8ozGxbxAlTPGoV0q','042a16ba57f4437b9d142f03a6b2e074.png'),(3,'seller2','商家2','$2a$10$cb6v8pJJgnWYqEUlTFiFdeyn9Vqlmdga.xVglT6n/WKbEa0OFMLKK','5163f12d9d314593bc69f4d90acb0134.png'),(4,'seller3','商家3','$2a$10$xQzxj4aiMvaD6qqNAyXoee6kTV4Pnm/l9oEVDDK8.G69nSQ.TioFW','8513602d035946cbad24d22a28674b85.png');
/*!40000 ALTER TABLE `sys_seller` ENABLE KEYS */;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `nickname` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `avatar_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` (`id`, `username`, `nickname`, `password`, `avatar_url`) VALUES (1,'test001','测试用户','$2a$10$XajKBZl8.3UBnxItZspUB.7TSnPoKFiQ9AB/4NOSErQZB6j8NX.Ka','cf74cef4268d4469a20d3c8c8b6d361e.png'),(2,'buyer001','用户一号','$2a$10$YNElXWi0jJdZpfK9JW3svOdDPk2B1dx./iIpm1Y/GOtyKEEzcJTM6','9792ca0e987b40039a89db23e769c2bc.png');
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;

--
-- Table structure for table `type`
--

DROP TABLE IF EXISTS `type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `type` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '名称',
  `info` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '简介',
  `icon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '图标',
  `img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '图片',
  `status` tinyint DEFAULT NULL COMMENT '状态',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `type`
--

/*!40000 ALTER TABLE `type` DISABLE KEYS */;
INSERT INTO `type` (`id`, `name`, `info`, `icon`, `img`, `status`) VALUES (1,'手机数码','手机/平板/耳机音响/数据线','d2bfae82fc4940b08e852a1092ec9fc2.png','phone.jpg',1),(2,'电脑办公','笔记本/台式机/键盘鼠标','53f92c984ff34c85898090f31c462f4b.png','computer.jpg',1),(3,'家用电器','厨房家电/电视/空调风扇','fa37c1e78d0b4ef6b0b844bd388c18e7.png','kitchen.jpg',1),(4,'服饰穿搭','服装/鞋靴/帽子','ae33c8efcf8348d086011e397c709c7b.png','cloth.jpg',1),(5,'食品生鲜','生鲜/果蔬/零食','0a07806ffe80434db339917d1490c051.png','shuiguo.jpg',1),(6,'家居家装','家具/收纳/灯具','3ee81841d552434985bcb071ac0cc216.png','jiaju.jpg',1),(7,'运动户外','健身器材/露营装备/骑行用品','56d3a1d494e94ae5ba3865552c65b122.png','luying.jpg',1),(8,'图书游玩','书籍/文具/乐器','4b292f8c58694c1e81c854481ee263f8.png','book.jpg',1),(9,'虚拟商品','充值/积分/会员','3c8280de63a746a48e5e6fdd58b42441.png','jifenka.jpg',1);
/*!40000 ALTER TABLE `type` ENABLE KEYS */;

--
-- Table structure for table `user_coupon`
--

DROP TABLE IF EXISTS `user_coupon`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_coupon` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` int NOT NULL COMMENT '领取该券的用户ID',
  `coupon_id` int NOT NULL COMMENT '关联的优惠券模板ID',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：0-未到使用时间, 1-已领取未使用, 2-已使用, 3-已过期',
  `start_time` datetime NOT NULL COMMENT '有效期开始时间',
  `end_time` datetime NOT NULL COMMENT '有效期结束时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`) COMMENT '按用户查自己的券',
  KEY `idx_coupon_id` (`coupon_id`) COMMENT '按模板查发券记录',
  KEY `idx_status_end_time` (`status`,`end_time`) COMMENT '定时任务扫过期券用'
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户优惠券实例表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_coupon`
--

/*!40000 ALTER TABLE `user_coupon` DISABLE KEYS */;
INSERT INTO `user_coupon` (`id`, `user_id`, `coupon_id`, `status`, `start_time`, `end_time`, `create_time`) VALUES (2,1,1,2,'2026-12-01 00:00:00','2026-12-31 23:59:59','2026-12-18 22:36:26'),(3,1,4,2,'2026-12-01 00:00:00','2026-12-31 23:59:59','2026-12-18 22:37:00'),(4,2,4,1,'2026-12-01 00:00:00','2026-12-31 23:59:59','2026-12-18 22:42:57');
/*!40000 ALTER TABLE `user_coupon` ENABLE KEYS */;

--
-- Table structure for table `user_notice`
--

DROP TABLE IF EXISTS `user_notice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_notice` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL COMMENT '接收人 sys_user.id',
  `role` int NOT NULL COMMENT '0-买家 1-商家 2-管理员',
  `type` int NOT NULL DEFAULT '1' COMMENT '0=ORDER / 1=SYSTEM',
  `title` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `content` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `order_id` int DEFAULT NULL,
  `order_no` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `is_read` tinyint(1) NOT NULL DEFAULT '0',
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_read` (`user_id`,`is_read`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_notice`
--

/*!40000 ALTER TABLE `user_notice` DISABLE KEYS */;
INSERT INTO `user_notice` (`id`, `user_id`, `role`, `type`, `title`, `content`, `order_id`, `order_no`, `is_read`, `create_time`) VALUES (1,1,0,0,'订单已创建','订单 20261218225050844785 已创建，当前状态：待付款',1,'20261218225050844785',1,'2026-12-18 22:50:50'),(2,1,1,0,'订单已创建','订单 20261218225050844785 已创建，当前状态：待付款',1,'20261218225050844785',0,'2026-12-18 22:50:50'),(3,1,0,0,'订单已支付','订单 20261218225050844785 已支付，当前状态：待发货',1,'20261218225050844785',1,'2026-12-18 22:51:59'),(4,1,1,0,'订单已支付','订单 20261218225050844785 已支付，当前状态：待发货',1,'20261218225050844785',0,'2026-12-18 22:51:59'),(5,1,0,0,'订单已发货','订单 20261218225050844785 已发货，当前状态：待收货',1,'20261218225050844785',1,'2026-12-18 22:52:44'),(6,1,1,0,'订单已发货','订单 20261218225050844785 已发货，当前状态：待收货',1,'20261218225050844785',0,'2026-12-18 22:52:44'),(7,1,0,0,'订单已收货','订单 20261218225050844785 已收货，当前状态：已完成',1,'20261218225050844785',1,'2026-12-18 22:52:57'),(8,1,1,0,'订单已收货','订单 20261218225050844785 已收货，当前状态：已完成',1,'20261218225050844785',1,'2026-12-18 22:52:57'),(9,1,0,0,'订单已创建','订单 20261222112124588825 已创建，当前状态：待付款',2,'20261222112124588825',1,'2026-12-22 11:21:25'),(10,1,1,0,'订单已创建','订单 20261222112124588825 已创建，当前状态：待付款',2,'20261222112124588825',0,'2026-12-22 11:21:25'),(11,1,0,0,'订单已支付','订单 20261222112124588825 已支付，当前状态：待发货',2,'20261222112124588825',1,'2026-12-22 11:23:42'),(12,1,1,0,'订单已支付','订单 20261222112124588825 已支付，当前状态：待发货',2,'20261222112124588825',0,'2026-12-22 11:23:42'),(13,1,0,0,'订单已创建','订单 20261222112407612942 已创建，当前状态：待付款',3,'20261222112407612942',1,'2026-12-22 11:24:08'),(14,1,1,0,'订单已创建','订单 20261222112407612942 已创建，当前状态：待付款',3,'20261222112407612942',0,'2026-12-22 11:24:08'),(15,1,0,0,'订单已创建','订单 20261222112407183395 已创建，当前状态：待付款',4,'20261222112407183395',1,'2026-12-22 11:24:08'),(16,1,1,0,'订单已创建','订单 20261222112407183395 已创建，当前状态：待付款',4,'20261222112407183395',0,'2026-12-22 11:24:08'),(17,1,0,0,'订单已支付','订单 20261222112407612942 已支付，当前状态：待发货',3,'20261222112407612942',1,'2026-12-22 11:24:17'),(18,1,1,0,'订单已支付','订单 20261222112407612942 已支付，当前状态：待发货',3,'20261222112407612942',0,'2026-12-22 11:24:17'),(19,1,0,0,'订单已支付','订单 20261222112407183395 已支付，当前状态：待发货',4,'20261222112407183395',1,'2026-12-22 11:24:23'),(20,1,1,0,'订单已支付','订单 20261222112407183395 已支付，当前状态：待发货',4,'20261222112407183395',0,'2026-12-22 11:24:23'),(21,1,0,0,'订单已创建','订单 20261222133323749193 已创建，当前状态：待付款',5,'20261222133323749193',1,'2026-12-22 13:33:24'),(22,1,1,0,'订单已创建','订单 20261222133323749193 已创建，当前状态：待付款',5,'20261222133323749193',0,'2026-12-22 13:33:24'),(23,1,0,0,'订单已支付','订单 20261222133323749193 已支付，当前状态：待发货',5,'20261222133323749193',1,'2026-12-22 13:33:28'),(24,1,1,0,'订单已支付','订单 20261222133323749193 已支付，当前状态：待发货',5,'20261222133323749193',0,'2026-12-22 13:33:28'),(25,1,0,0,'订单已发货','订单 20261222112124588825 已发货，当前状态：待收货',2,'20261222112124588825',1,'2026-12-22 15:20:25'),(26,1,1,0,'订单已发货','订单 20261222112124588825 已发货，当前状态：待收货',2,'20261222112124588825',0,'2026-12-22 15:20:25'),(27,1,0,0,'订单已创建','订单 20261222154702074735 已创建，当前状态：待付款',6,'20261222154702074735',0,'2026-12-22 15:47:03'),(28,1,1,0,'订单已创建','订单 20261222154702074735 已创建，当前状态：待付款',6,'20261222154702074735',0,'2026-12-22 15:47:03');
/*!40000 ALTER TABLE `user_notice` ENABLE KEYS */;
SET @@SESSION.SQL_LOG_BIN = @MYSQLDUMP_TEMP_LOG_BIN;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-22 18:51:17
