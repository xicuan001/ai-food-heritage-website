DROP DATABASE IF EXISTS `ai_food_heritage`;
CREATE DATABASE `ai_food_heritage` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ai_food_heritage`;

DROP TABLE IF EXISTS `shop_comment`;
DROP TABLE IF EXISTS `food_shop`;
DROP TABLE IF EXISTS `ai_recognition_record`;
DROP TABLE IF EXISTS `food_favorite`;
DROP TABLE IF EXISTS `food_archive`;
DROP TABLE IF EXISTS `food_category`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `nickname` VARCHAR(100) NOT NULL COMMENT '昵称',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `role` VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT '角色',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE `food_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(100) NOT NULL COMMENT '分类名称',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='美食分类表';

CREATE TABLE `food_archive` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(100) NOT NULL COMMENT '美食名称',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `region` VARCHAR(100) NOT NULL COMMENT '所属地区',
  `is_heritage` TINYINT NOT NULL DEFAULT 0 COMMENT '是否非遗',
  `intro` TEXT NOT NULL COMMENT '简介',
  `history` TEXT COMMENT '历史',
  `ingredients` TEXT COMMENT '主要用料',
  `custom` TEXT COMMENT '民俗文化',
  `process_text` TEXT COMMENT '制作工艺',
  `cover_image` VARCHAR(255) DEFAULT NULL COMMENT '封面图',
  `audio_url` VARCHAR(255) DEFAULT NULL COMMENT '音频地址',
  `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览量',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_archive_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='美食档案表';

CREATE TABLE `food_favorite` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `archive_id` BIGINT NOT NULL COMMENT '档案ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_favorite_user_archive` (`user_id`, `archive_id`),
  KEY `idx_favorite_archive_id` (`archive_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='美食收藏表';

CREATE TABLE `ai_recognition_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `image_url` VARCHAR(255) NOT NULL COMMENT '识别图片地址',
  `ai_name` VARCHAR(100) NOT NULL COMMENT 'AI识别名称',
  `confidence` DECIMAL(5,2) DEFAULT NULL COMMENT '置信度',
  `description` TEXT COMMENT '识别描述',
  `food_category` VARCHAR(100) DEFAULT NULL COMMENT 'AI识别分类',
  `region` VARCHAR(100) DEFAULT NULL COMMENT 'AI识别地区',
  `is_heritage` TINYINT DEFAULT NULL COMMENT '是否非遗',
  `intro` TEXT COMMENT 'AI生成简介',
  `history` TEXT COMMENT 'AI生成传承历史',
  `ingredients` TEXT COMMENT 'AI生成主要用料',
  `custom` TEXT COMMENT 'AI生成民俗文化',
  `process_text` TEXT COMMENT 'AI生成制作工艺',
  `similarity_foods` VARCHAR(500) DEFAULT NULL COMMENT '相似美食',
  `archive_id` BIGINT DEFAULT NULL COMMENT '匹配档案ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_recognition_user_id` (`user_id`),
  KEY `idx_recognition_archive_id` (`archive_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI识别记录表';

CREATE TABLE `food_shop` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(100) NOT NULL COMMENT '店铺名称',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `archive_id` BIGINT DEFAULT NULL COMMENT '关联档案ID',
  `address` VARCHAR(255) NOT NULL COMMENT '店铺地址',
  `longitude` DECIMAL(10,6) NOT NULL COMMENT '经度',
  `latitude` DECIMAL(10,6) NOT NULL COMMENT '纬度',
  `business_hours` VARCHAR(100) NOT NULL COMMENT '营业时间',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `intro` TEXT COMMENT '店铺简介',
  `cover_image` VARCHAR(255) DEFAULT NULL COMMENT '封面图',
  `navigation_url` VARCHAR(500) DEFAULT NULL COMMENT '导航链接',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_shop_category_id` (`category_id`),
  KEY `idx_shop_archive_id` (`archive_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='美食店铺表';

CREATE TABLE `shop_comment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `shop_id` BIGINT NOT NULL COMMENT '店铺ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `score` INT NOT NULL COMMENT '评分',
  `content` VARCHAR(500) NOT NULL COMMENT '评论内容',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_comment_shop_user` (`shop_id`, `user_id`),
  KEY `idx_comment_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺评论表';

INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `avatar`, `phone`, `role`) VALUES
(1, 'admin', '123456', '系统管理员', '/uploads/images/admin-avatar.png', '13800000000', 'admin'),
(2, 'zhangsan', '123456', '张三', '/uploads/images/user-avatar-1.png', '13900000001', 'user'),
(3, 'lisi', '123456', '李四', '/uploads/images/user-avatar-2.png', '13900000002', 'user');

INSERT INTO `food_category` (`id`, `name`, `sort`) VALUES
(1, '传统面点', 1),
(2, '粉面小吃', 2),
(3, '火锅川味', 3),
(4, '节令糕点', 4),
(5, '非遗名吃', 5),
(6, '闽南糕饼', 6),
(7, '闽南海味', 7),
(8, '闽南宴席', 8);

INSERT INTO `food_archive` (`id`, `name`, `category_id`, `region`, `is_heritage`, `intro`, `history`, `ingredients`, `custom`, `process_text`, `cover_image`, `audio_url`, `view_count`) VALUES
(1, '肉夹馍', 5, '陕西西安', 1, '肉夹馍是陕西极具代表性的传统小吃，馍香肉酥，口味浓郁。', '其源流可追溯至战国时期，发展至今已成为西安城市名片之一。', '白吉馍、腊汁肉、青椒、香菜', '逢集会和节庆时常见现烤现夹的售卖形式，体现了街巷饮食文化。', '先炖制腊汁肉，再烘烤白吉馍，最后将肉剁碎夹入。', '/uploads/images/demo-roujiamo.jpg', '/uploads/audio/roujiamo.mp3', 56),
(2, '螺蛳粉', 2, '广西柳州', 1, '螺蛳粉以酸辣鲜香闻名，是柳州地方风味的重要代表。', '柳州螺蛳粉从街边夜市发展到全国传播，展现出地方饮食文化的生命力。', '米粉、螺蛳汤、酸笋、腐竹、花生、木耳', '很多本地人将吃螺蛳粉视作日常社交和夜生活的一部分。', '先熬制螺蛳汤底，再配以米粉和多种配菜煮制。', '/uploads/images/demo-luosifen.jpg', '/uploads/audio/luosifen.mp3', 78),
(3, '过桥米线', 2, '云南蒙自', 1, '过桥米线汤鲜味美，讲究荤素分离、现烫现食。', '相传源自云南书生妻子送餐故事，后逐渐演化为地方名食。', '米线、鸡汤、肉片、蔬菜、鹌鹑蛋', '过桥米线常用于接待亲友，体现云南饮食中的礼仪与分享。', '先熬高汤，再将配菜和米线依次烫熟。', '/uploads/images/demo-mixian.jpg', '/uploads/audio/mixian.mp3', 45),
(4, '狗不理包子', 1, '天津', 1, '狗不理包子是天津老字号名吃，讲究皮薄馅足、褶花匀称。', '创建于清代，经过百余年传承，成为津门饮食文化象征。', '面粉、猪肉、酱油、葱姜、香油', '老天津人常在早餐和节庆时食用，承载着城市记忆。', '和面发酵后包入馅料，蒸制成型。', '/uploads/images/demo-goubuli.jpg', '/uploads/audio/goubuli.mp3', 39),
(5, '重庆火锅', 3, '重庆', 0, '重庆火锅以麻辣鲜香、食材丰富著称。', '从码头饮食发展而来，展现巴渝地区豪爽热烈的饮食气质。', '牛油锅底、辣椒、花椒、毛肚、鸭肠', '围炉共食是重庆火锅最鲜明的社交文化特征。', '先炒制火锅底料，再煮涮各类食材。', '/uploads/images/demo-hotpot.jpg', '/uploads/audio/hotpot.mp3', 88),
(6, '桂花糕', 4, '江苏苏州', 0, '桂花糕口感软糯清甜，带有江南点心的细腻气质。', '江南地区自古盛产桂花，桂花糕也逐渐成为地方节令糕点。', '糯米粉、粳米粉、桂花、糖', '中秋和秋季赏桂时常见食用，带有浓郁的时令文化色彩。', '将粉料蒸熟成糕，再撒桂花糖调味。', '/uploads/images/demo-guihuagao.jpg', '/uploads/audio/guihuagao.mp3', 21),
(7, '南普陀素饼', 6, '福建厦门思明', 1, '南普陀素饼是厦门代表性的寺院素点，以层酥分明、口感清润著称，也是游客认识闽南素食文化的重要窗口。', '南普陀寺始建于唐代，寺内僧众为了供佛与斋食逐渐形成了素饼制作传统，后在香客群体中广泛传播，成为厦门城市记忆的一部分。', '精白面粉、花生油、绿豆、椰蓉、南瓜馅、香芋馅', '素饼强调清净饮食理念，不用动物油脂和辛香刺激食材，承载了闽南佛教饮食中的慈悲与节制观念。', '核心工艺在于植物油起酥，通过反复揉面、擀卷、折叠形成细密层次，再以传统馅料烘烤成型。', '/uploads/images/materials/nanputuo-subing-1.png', '/uploads/audio/nanputuo-subing.m4a', 96),
(8, '澳头蠔干粥', 7, '福建厦门翔安', 1, '澳头蠔干粥以海味鲜香和浓稠粥底闻名，是翔安澳头渔村最具代表性的非遗风味之一。', '澳头村世代讨海，渔民将珠蠔晒制成蠔干保存海味，再以高汤慢熬成粥；随着澳头华侨远赴南洋，这碗蠔干粥也成为慰藉乡愁的味觉记忆。', '珠蠔干、大米、猪骨高汤、鸡汤、香菇、虾米、猪肉丝', '这道粥浓缩了闽南渔村“靠海吃海”的生活智慧，也是澳头侨乡文化中常见的家常待客食品。', '先将蠔干泡发提鲜，再用猪骨和鸡汤熬底，配合香菇虾米等辅料慢火煨煮，让米香与海味完全融合。', '/uploads/images/materials/aotou-haoganzhou-1.jpg', '/uploads/audio/aotou-haoganzhou.m4a', 63),
(9, '鼓浪屿馅饼', 6, '福建厦门鼓浪屿', 1, '鼓浪屿馅饼外皮酥松、豆沙细腻，是鼓浪屿最具辨识度的伴手礼之一，也折射出中西烘焙技艺交流的历史。', '厦门开埠后，鼓浪屿逐步融入西式烤制技法，本地糕点师傅在闽南酥饼基础上改良出鼓浪屿馅饼，使其成为华侨返乡和游客上岛必买的古早味。', '面粉、绿豆沙、白糖、猪油或起酥油', '鼓浪屿馅饼长期与咖啡、红茶等下午茶文化相伴，也是侨乡家庭寄托乡愁和馈赠亲友的经典点心。', '将水油皮与油酥反复擀卷开酥，配合细腻绿豆沙馅，经烤炉烘烤至外酥内润。', '/uploads/images/materials/gulangyu-xianbing-1.jpg', '/uploads/audio/gulangyu-xianbing.m4a', 82),
(10, '土笋冻', 7, '福建厦门思明', 1, '土笋冻是闽南沿海经典冷味小吃，入口爽滑，配以酱油、蒜蓉和黄芥末后层次鲜明。', '民间传说土笋冻与郑成功屯兵闽南时期有关，沿海居民则在长期滩涂采集与海鲜保存实践中形成了成熟制作方法。', '可口革囊星虫、酱油、香醋、蒜蓉、酸萝卜、黄芥末', '土笋冻代表了闽南人对海洋滩涂资源的利用智慧，也是八市、中山路一带极具烟火气的市井风味。', '将土笋反复清洗去沙后熬煮出天然胶质，再连汤带肉倒入小碗冷却凝固，形成晶莹剔透的冻体。', '/uploads/images/materials/tusun-dong-1.jpg', '/uploads/audio/tusun-dong.m4a', 75),
(11, '厦门贡鱿鱼', 7, '福建厦门', 1, '贡鱿鱼是厦门传统海味手工艺代表，经过烘烤与捶打后，鱿鱼纤维松散、越嚼越香。', '厦门作为海港城市，早年渔民为保存鱿鱼而晒制干货，后来逐渐发展出“贡”法加工，使原本坚硬的鱿鱼变得蓬松耐嚼，形成独特的非遗手艺。', '鲜鱿鱼、炭火、木槌', '贡鱿鱼既是厦门海产街常见的小吃，也常作为伴手礼和家庭下酒菜，代表了海港生活的质朴气息。', '古法工序讲究挑、晒、烤、贡，先晾晒再微烤，随后趁热反复捶打和压薄，形成轻盈蓬松的鱿鱼片。', '/uploads/images/materials/gong-youyu-1.jpg', '/uploads/audio/gong-youyu.m4a', 58),
(12, '同安封肉', 8, '福建厦门同安', 1, '同安封肉是闽南宴席上的压轴名菜，肉块方整、酱香浓郁，常见于婚庆、祭祖与节庆大席。', '同安封肉最迟在明代已见流传，因“封”字寓意封官进爵、福气加身，在同安和翔安地区一直保留着隆重的上菜仪式。', '带皮五花肉、板栗、香菇、虾米、干贝、酱油、冰糖', '在闽南礼俗中，“无封肉不成宴”是一种集体记忆，象征丰盛、体面与对宾客的尊重。', '先在整块五花肉上改刀，再与海味山珍一同包入纱布长时间蒸炖，让酱香与肉香在慢火中完全渗透。', '/uploads/images/materials/tongan-fengrou-1.jpg', '/uploads/audio/tongan-fengrou.m4a', 69);

INSERT INTO `food_favorite` (`id`, `user_id`, `archive_id`) VALUES
(1, 2, 1),
(2, 2, 2),
(3, 3, 4),
(4, 2, 7),
(5, 2, 9),
(6, 3, 12);

INSERT INTO `ai_recognition_record` (`id`, `user_id`, `image_url`, `ai_name`, `confidence`, `description`, `archive_id`) VALUES
(1, 2, '/uploads/recognition/demo-record-1.jpg', '肉夹馍', 0.93, '系统识别为陕西地方特色小吃肉夹馍。', 1),
(2, 2, '/uploads/recognition/demo-record-2.jpg', '螺蛳粉', 0.88, '系统识别为广西柳州螺蛳粉。', 2),
(3, 3, '/uploads/recognition/demo-record-3.jpg', '狗不理包子', 0.86, '系统识别为天津老字号面点。', 4);

INSERT INTO `food_shop` (`id`, `name`, `category_id`, `archive_id`, `address`, `longitude`, `latitude`, `business_hours`, `phone`, `intro`, `cover_image`, `navigation_url`) VALUES
(1, '回坊老李肉夹馍', 5, 1, '陕西省西安市莲湖区回民街88号', 108.946120, 34.262560, '09:00-21:30', '029-88886666', '主打腊汁肉夹馍和凉皮，适合游客体验西安回坊小吃。', '/uploads/images/shop-roujiamo.jpg', 'https://uri.amap.com/navigation?to=108.946120,34.262560,回坊老李肉夹馍'),
(2, '柳州老味螺蛳粉馆', 2, 2, '广西柳州市鱼峰区中山东路66号', 109.415520, 24.325430, '10:00-22:00', '0772-6666888', '以酸笋、炸腐竹和螺蛳高汤见长，适合体验地道柳州口味。', '/uploads/images/shop-luosifen.jpg', 'https://uri.amap.com/navigation?to=109.415520,24.325430,柳州老味螺蛳粉馆'),
(3, '蒙自过桥米线老店', 2, 3, '云南省红河州蒙自市南湖路18号', 103.364920, 23.396220, '08:30-20:30', '0873-3333999', '主打传统铜锅高汤和现切配菜，保留过桥米线仪式感。', '/uploads/images/shop-mixian.jpg', 'https://uri.amap.com/navigation?to=103.364920,23.396220,蒙自过桥米线老店'),
(4, '津门狗不理体验店', 1, 4, '天津市和平区山东路90号', 117.208410, 39.118930, '07:00-20:00', '022-22223333', '提供传统猪肉包和津味小吃，适合游客打卡天津老字号。', '/uploads/images/shop-goubuli.jpg', 'https://uri.amap.com/navigation?to=117.208410,39.118930,津门狗不理体验店'),
(5, '山城火锅记忆馆', 3, 5, '重庆市渝中区解放碑步行街19号', 106.577020, 29.556640, '11:00-23:30', '023-55556666', '主打传统牛油锅底和码头火锅文化展示。', '/uploads/images/shop-hotpot.jpg', 'https://uri.amap.com/navigation?to=106.577020,29.556640,山城火锅记忆馆'),
(6, '南普陀素饼文化体验店', 6, 7, '福建省厦门市思明区思明南路515号', 118.099686, 24.438755, '08:00-20:00', '0592-2081818', '位于南普陀片区，主打传统素饼礼盒与现场讲解，适合体验寺院素点文化。', '/uploads/images/materials/nanputuo-subing-2.jpg', 'https://uri.amap.com/navigation?to=118.099686,24.438755,南普陀素饼文化体验店'),
(7, '澳头蠔干粥古厝馆', 7, 8, '福建省厦门市翔安区澳头社区海产街12号', 118.330412, 24.551982, '07:30-21:00', '0592-7061888', '以蠔干粥和渔村海味小菜为主，门店保留澳头古厝风貌。', '/uploads/images/materials/aotou-haoganzhou-1.jpg', 'https://uri.amap.com/navigation?to=118.330412,24.551982,澳头蠔干粥古厝馆'),
(8, '鼓浪屿馅饼手作坊', 6, 9, '福建省厦门市思明区龙头路132号', 118.070869, 24.448657, '09:00-21:30', '0592-2062333', '提供现烤馅饼与伴手礼礼盒，是鼓浪屿热门老味道打卡点。', '/uploads/images/materials/gulangyu-xianbing-2.jpg', 'https://uri.amap.com/navigation?to=118.070869,24.448657,鼓浪屿馅饼手作坊'),
(9, '八市土笋冻老摊', 7, 10, '福建省厦门市思明区开元路143号', 118.082958, 24.455221, '10:00-22:00', '0592-2023666', '主打老厦门风味土笋冻，配料齐全，保留八市街巷吃法。', '/uploads/images/materials/tusun-dong-2.jpg', 'https://uri.amap.com/navigation?to=118.082958,24.455221,八市土笋冻老摊'),
(10, '八市贡鱿鱼老铺', 7, 11, '福建省厦门市思明区营平码头海产街28号', 118.081145, 24.454843, '09:30-21:30', '0592-2118999', '坚持炭火微烤与手工捶打的贡鱿鱼老铺，适合买海味伴手礼。', '/uploads/images/materials/gong-youyu-2.jpg', 'https://uri.amap.com/navigation?to=118.081145,24.454843,八市贡鱿鱼老铺'),
(11, '同安古城封肉馆', 8, 12, '福建省厦门市同安区三秀路178号', 118.151743, 24.723899, '10:30-21:00', '0592-7025666', '以同安封肉和闽南宴席菜见长，适合体验传统红白喜事中的大菜风味。', '/uploads/images/materials/tongan-fengrou-2.jpg', 'https://uri.amap.com/navigation?to=118.151743,24.723899,同安古城封肉馆');

INSERT INTO `shop_comment` (`id`, `shop_id`, `user_id`, `score`, `content`) VALUES
(1, 1, 2, 5, '肉香很足，馍也烤得酥脆，挺有西安本地感觉。'),
(2, 2, 3, 4, '酸笋味道比较正宗，汤底很鲜。'),
(3, 5, 2, 5, '火锅底料很香，店里还有巴渝饮食文化介绍。'),
(4, 6, 2, 5, '素饼层次很酥，现场还能听到讲解，做答辩展示很合适。'),
(5, 7, 3, 5, '蠔干味道特别鲜，粥底也很浓，澳头风味很明显。'),
(6, 8, 2, 4, '绿豆馅很细腻，带回家当伴手礼也很合适。'),
(7, 9, 3, 5, '土笋冻配料给得很全，吃起来很有老厦门夜市的感觉。'),
(8, 10, 2, 4, '贡鱿鱼炭火香气足，越嚼越香。'),
(9, 11, 3, 5, '封肉很入味，肥而不腻，适合带家里人来吃闽南大菜。');
