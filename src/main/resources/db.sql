CREATE TABLE `Counters` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `count` int(11) NOT NULL DEFAULT '1',
  `createdAt` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updatedAt` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `StallRecords` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `owner_openid` varchar(128) NOT NULL,
  `type` varchar(32) NOT NULL,
  `title` varchar(120) NOT NULL,
  `biz_date` varchar(10) NOT NULL,
  `input_json` mediumtext NOT NULL,
  `result_json` mediumtext NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_owner_created` (`owner_openid`, `created_at`),
  KEY `idx_owner_type_created` (`owner_openid`, `type`, `created_at`),
  KEY `idx_owner_date` (`owner_openid`, `biz_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `UserSettings` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `owner_openid` varchar(128) NOT NULL,
  `settings_json` mediumtext NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_owner_openid` (`owner_openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
