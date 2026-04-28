USE `ai_food_heritage`;

ALTER TABLE `ai_recognition_record`
  ADD COLUMN `food_category` VARCHAR(100) DEFAULT NULL COMMENT 'AI识别分类' AFTER `description`,
  ADD COLUMN `region` VARCHAR(100) DEFAULT NULL COMMENT 'AI识别地区' AFTER `food_category`,
  ADD COLUMN `is_heritage` TINYINT DEFAULT NULL COMMENT '是否非遗' AFTER `region`,
  ADD COLUMN `intro` TEXT COMMENT 'AI生成简介' AFTER `is_heritage`,
  ADD COLUMN `history` TEXT COMMENT 'AI生成传承历史' AFTER `intro`,
  ADD COLUMN `ingredients` TEXT COMMENT 'AI生成主要用料' AFTER `history`,
  ADD COLUMN `custom` TEXT COMMENT 'AI生成民俗文化' AFTER `ingredients`,
  ADD COLUMN `process_text` TEXT COMMENT 'AI生成制作工艺' AFTER `custom`,
  ADD COLUMN `similarity_foods` VARCHAR(500) DEFAULT NULL COMMENT '相似美食' AFTER `process_text`;
