/*
SQLyog Ultimate v12.09 (64 bit)
MySQL - 8.0.19 : Database - fbdb
*********************************************************************
*/

/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
CREATE DATABASE /*!32312 IF NOT EXISTS*/`fbdb` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `fbdb`;

/*Table structure for table `all_companys` */

DROP TABLE IF EXISTS `all_companys`;

CREATE TABLE `all_companys` (
  `id` int NOT NULL AUTO_INCREMENT,
  `company_name` varchar(100) DEFAULT NULL,
  `cid` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=161 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `applay_shuangsq` */

DROP TABLE IF EXISTS `applay_shuangsq`;

CREATE TABLE `applay_shuangsq` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `blue` varchar(255) DEFAULT NULL,
  `code` varchar(255) DEFAULT NULL,
  `date` varchar(255) DEFAULT NULL,
  `red` varchar(255) DEFAULT NULL,
  `week` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `index_apply_red` (`red`),
  KEY `index_apply_blue` (`blue`)
) ENGINE=InnoDB AUTO_INCREMENT=23568 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `avg_tjresult` */

DROP TABLE IF EXISTS `avg_tjresult`;

CREATE TABLE `avg_tjresult` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `match_code` varchar(20) DEFAULT NULL,
  `match_team` varchar(100) DEFAULT NULL,
  `match_idx` varchar(100) DEFAULT NULL,
  `score_desc` varchar(20) DEFAULT NULL,
  `avg_zztjzb_win` decimal(8,2) DEFAULT NULL,
  `avg_zztjzb_draw` decimal(8,2) DEFAULT NULL,
  `avg_zztjzb_lose` decimal(8,2) DEFAULT NULL,
  `avg_zztjrqzb_win` decimal(8,2) DEFAULT NULL,
  `avg_zztjrqzb_draw` decimal(8,2) DEFAULT NULL,
  `avg_zztjrqzb_lose` decimal(8,2) DEFAULT NULL,
  `rangqiu_num` int DEFAULT NULL,
  `plwin` decimal(8,2) DEFAULT NULL,
  `pldraw` decimal(8,2) DEFAULT NULL,
  `pllose` decimal(8,2) DEFAULT NULL,
  `rqplwin` decimal(8,2) DEFAULT NULL,
  `rqpldraw` decimal(8,2) DEFAULT NULL,
  `rqpllose` decimal(8,2) DEFAULT NULL,
  `lszwin` decimal(8,2) DEFAULT NULL,
  `lszdraw` decimal(8,2) DEFAULT NULL,
  `lszlose` decimal(8,2) DEFAULT NULL,
  `lstjswin` decimal(8,2) DEFAULT NULL,
  `lstjsdraw` decimal(8,2) DEFAULT NULL,
  `lstjslose` decimal(8,2) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5320 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `bodan_peilv` */

DROP TABLE IF EXISTS `bodan_peilv`;

CREATE TABLE `bodan_peilv` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `match_code` int NOT NULL,
  `match_date` datetime DEFAULT NULL,
  `match_idx` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `match_team` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `match_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `match_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `bd01` double NOT NULL,
  `bd02` double NOT NULL,
  `bd03` double NOT NULL,
  `bd04` double NOT NULL,
  `bd12` double NOT NULL,
  `bd13` double NOT NULL,
  `bd14` double NOT NULL,
  `bd23` double NOT NULL,
  `bd24` double NOT NULL,
  `bd00` double NOT NULL,
  `bd11` double NOT NULL,
  `bd22` double NOT NULL,
  `bd33` double NOT NULL,
  `bd44` double NOT NULL,
  `bd10` double NOT NULL,
  `bd20` double NOT NULL,
  `bd30` double NOT NULL,
  `bd40` double NOT NULL,
  `bd21` double NOT NULL,
  `bd31` double NOT NULL,
  `bd32` double NOT NULL,
  `bd41` double NOT NULL,
  `bd42` double NOT NULL,
  `rate_seq` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `bd_match_code` (`match_code`)
) ENGINE=InnoDB AUTO_INCREMENT=21139652 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `company_paichu_gailv` */

DROP TABLE IF EXISTS `company_paichu_gailv`;

CREATE TABLE `company_paichu_gailv` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company` varchar(255) DEFAULT NULL,
  `paichu_gailv` double NOT NULL,
  `pc_failed` int NOT NULL,
  `pc_sucess` int NOT NULL,
  `rq_paichu_gailv` double NOT NULL,
  `rq_pc_failed` int NOT NULL,
  `rq_pc_sucess` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `paichu_gailv_company` (`company`)
) ENGINE=InnoDB AUTO_INCREMENT=2627 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `company_tj_result` */

DROP TABLE IF EXISTS `company_tj_result`;

CREATE TABLE `company_tj_result` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company_name` varchar(255) DEFAULT NULL,
  `kaipan_count` int NOT NULL,
  `max_kl_paichu_result_count` int NOT NULL,
  `max_kl_paichu_result_gailv` decimal(4,2) DEFAULT NULL,
  `zuidi_kl_mingzhong` int NOT NULL,
  `zuidi_kl_mingzhong_gailv` decimal(4,2) DEFAULT NULL,
  `near_fhl_count` int NOT NULL,
  `near_fhl_count_gailv` decimal(4,2) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8436525 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `companys` */

DROP TABLE IF EXISTS `companys`;

CREATE TABLE `companys` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company` varchar(255) DEFAULT NULL,
  `companyid` varchar(255) DEFAULT NULL,
  `isshow` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '1',
  `kltjshow` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique_companys_id` (`company`,`companyid`)
) ENGINE=InnoDB AUTO_INCREMENT=129 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `kl_companys` */

DROP TABLE IF EXISTS `kl_companys`;

CREATE TABLE `kl_companys` (
  `company` varchar(32) DEFAULT NULL,
  `com_type` varchar(16) DEFAULT NULL COMMENT '1 低凯莉命中 2低凯莉让球命中 3 高凯莉排除 4 高凯莉让球排除  5 精品  6 反向预测  7  反向让球预测',
  `is_rang` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `lengmen_company_tj_result` */

DROP TABLE IF EXISTS `lengmen_company_tj_result`;

CREATE TABLE `lengmen_company_tj_result` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company_name` varchar(255) DEFAULT NULL,
  `kaipan_count` int NOT NULL,
  `max_kl_paichu_result_count` int NOT NULL,
  `max_kl_paichu_result_gailv` decimal(19,2) DEFAULT NULL,
  `near_fhl_count` int NOT NULL,
  `near_fhl_count_gailv` decimal(19,2) DEFAULT NULL,
  `zuidi_kl_mingzhong` int NOT NULL,
  `zuidi_kl_mingzhong_gailv` decimal(19,2) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=15573 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `lisan_result` */

DROP TABLE IF EXISTS `lisan_result`;

CREATE TABLE `lisan_result` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `create_date` datetime DEFAULT NULL,
  `lsz_draw` double NOT NULL,
  `lsz_lose` double NOT NULL,
  `lsz_win` double NOT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `rate_seq` int NOT NULL,
  `tj_draw` int NOT NULL,
  `tj_lose` int NOT NULL,
  `tj_win` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `lisan_match_code` (`match_code`)
) ENGINE=InnoDB AUTO_INCREMENT=586654 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `lq_fenxi_result` */

DROP TABLE IF EXISTS `lq_fenxi_result`;

CREATE TABLE `lq_fenxi_result` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `all_score` varchar(255) DEFAULT NULL,
  `all_score_pankou` varchar(255) DEFAULT NULL,
  `away15avg_score` varchar(255) DEFAULT NULL,
  `awaya10avg_score` varchar(255) DEFAULT NULL,
  `away_score` varchar(255) DEFAULT NULL,
  `away_team_id` varchar(255) DEFAULT NULL,
  `away_team_name` varchar(255) DEFAULT NULL,
  `fencha` double DEFAULT NULL,
  `home15avg_score` varchar(255) DEFAULT NULL,
  `home_home10avg_score` varchar(255) DEFAULT NULL,
  `home_score` varchar(255) DEFAULT NULL,
  `home_team_id` varchar(255) DEFAULT NULL,
  `home_team_name` varchar(255) DEFAULT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `match_date` varchar(255) DEFAULT NULL,
  `match_teams` varchar(255) DEFAULT NULL,
  `simpleleague` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `lq_result` */

DROP TABLE IF EXISTS `lq_result`;

CREATE TABLE `lq_result` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `all_score` varchar(255) DEFAULT NULL,
  `all_score_cp` varchar(255) DEFAULT NULL,
  `all_score_zp` varchar(255) DEFAULT NULL,
  `away_score` varchar(255) DEFAULT NULL,
  `away_team_id` varchar(255) DEFAULT NULL,
  `away_team_name` varchar(255) DEFAULT NULL,
  `fencha` double DEFAULT NULL,
  `home_score` varchar(255) DEFAULT NULL,
  `home_team_id` varchar(255) DEFAULT NULL,
  `home_team_name` varchar(255) DEFAULT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `match_date` varchar(255) DEFAULT NULL,
  `match_idx` varchar(255) DEFAULT NULL,
  `match_teams` varchar(255) DEFAULT NULL,
  `simpleleague` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `marks` */

DROP TABLE IF EXISTS `marks`;

CREATE TABLE `marks` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `conservative` varchar(255) DEFAULT NULL,
  `create_date` datetime DEFAULT NULL,
  `dashen` varchar(255) DEFAULT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `reason` varchar(255) DEFAULT NULL,
  `recommend` varchar(255) DEFAULT NULL,
  `seq` int NOT NULL,
  `tag` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=61 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `match_list` */

DROP TABLE IF EXISTS `match_list`;

CREATE TABLE `match_list` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cid` varchar(255) DEFAULT NULL,
  `create_date` datetime DEFAULT NULL,
  `match_code` int DEFAULT NULL,
  `match_date` datetime DEFAULT NULL,
  `match_idx` varchar(255) DEFAULT NULL,
  `match_team` varchar(255) DEFAULT NULL,
  `match_time` varchar(255) DEFAULT NULL,
  `match_type` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=20891 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `match_result` */

DROP TABLE IF EXISTS `match_result`;

CREATE TABLE `match_result` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `create_date` datetime DEFAULT NULL,
  `desc_result` varchar(255) DEFAULT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `match_idx` varchar(255) DEFAULT NULL,
  `match_team` varchar(255) DEFAULT NULL,
  `match_time` varchar(255) DEFAULT NULL,
  `match_type` varchar(255) DEFAULT NULL,
  `score_zhu` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `score_ke` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `score_desc` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `pl_win` double NOT NULL,
  `pl_draw` double NOT NULL,
  `pl_lose` double NOT NULL,
  `rangqiu_num` double NOT NULL,
  `rq_pl_win` double NOT NULL,
  `rq_pl_draw` double NOT NULL,
  `rq_pl_lose` double NOT NULL,
  `yapan` double NOT NULL,
  `yp_left` double NOT NULL,
  `yp_right` double NOT NULL,
  PRIMARY KEY (`id`),
  KEY `UNIQUE_MATCH_CODE` (`match_code`)
) ENGINE=InnoDB AUTO_INCREMENT=8518 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `odds_companys` */

DROP TABLE IF EXISTS `odds_companys`;

CREATE TABLE `odds_companys` (
  `company` varchar(256) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `ouzhi` */

DROP TABLE IF EXISTS `ouzhi`;

CREATE TABLE `ouzhi` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cid` varchar(255) DEFAULT NULL,
  `company` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `create_date` datetime DEFAULT NULL,
  `kl_draw` decimal(11,4) NOT NULL,
  `kl_lose` decimal(11,4) NOT NULL,
  `kl_win` decimal(11,4) NOT NULL,
  `match_code` int NOT NULL,
  `match_date` datetime DEFAULT NULL,
  `match_idx` varchar(255) DEFAULT NULL,
  `match_team` varchar(255) DEFAULT NULL,
  `match_time` varchar(255) DEFAULT NULL,
  `match_type` varchar(255) DEFAULT NULL,
  `odds_draw` decimal(11,4) NOT NULL,
  `odds_lose` decimal(11,4) NOT NULL,
  `odds_win` decimal(11,4) NOT NULL,
  `prob_draw` varchar(255) DEFAULT NULL,
  `prob_lose` varchar(255) DEFAULT NULL,
  `prob_win` varchar(255) DEFAULT NULL,
  `rate_seq` int NOT NULL,
  `return_rates` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`,`match_code`),
  KEY `index_ouzhi_odds_draw` (`odds_draw`),
  KEY `index_ouzhi_odds_win` (`odds_win`),
  KEY `index_ouzhi_odds_lose` (`odds_lose`),
  KEY `index_ouzhi_kl_draw` (`kl_draw`),
  KEY `index_ouzhi_kl_win` (`kl_win`),
  KEY `index_ouzhi_kl_lose` (`kl_lose`),
  KEY `index_ouzhi_cid` (`cid`),
  KEY `index_ouzhi_company` (`company`),
  KEY `index_ouzhi_match_code` (`match_code`),
  KEY `index_ouzhi_match_code_SEQ` (`match_code`,`rate_seq`),
  KEY `index_ouzhi_match_code_SEQ_com` (`company`,`match_code`,`rate_seq`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
/*!50100 PARTITION BY HASH (`match_code`)
PARTITIONS 1000 */;

/*Table structure for table `rang_qiu_zhi` */

DROP TABLE IF EXISTS `rang_qiu_zhi`;

CREATE TABLE `rang_qiu_zhi` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company` varchar(255) DEFAULT NULL,
  `create_date` datetime DEFAULT NULL,
  `kl_draw` decimal(11,4) NOT NULL,
  `kl_lose` decimal(11,4) NOT NULL,
  `kl_win` decimal(11,4) NOT NULL,
  `match_code` int NOT NULL,
  `match_date` datetime DEFAULT NULL,
  `match_idx` varchar(255) DEFAULT NULL,
  `match_team` varchar(255) DEFAULT NULL,
  `match_time` varchar(255) DEFAULT NULL,
  `match_type` varchar(255) DEFAULT NULL,
  `odds_draw` decimal(11,4) NOT NULL,
  `odds_lose` decimal(11,4) NOT NULL,
  `odds_win` decimal(11,4) NOT NULL,
  `prob_draw` varchar(255) DEFAULT NULL,
  `prob_lose` varchar(255) DEFAULT NULL,
  `prob_win` varchar(255) DEFAULT NULL,
  `rang_num` double NOT NULL,
  `rate_seq` int NOT NULL,
  `return_rates` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `index_rqouzhi_odds_draw` (`odds_draw`),
  KEY `index_rqouzhi_odds_win` (`odds_win`),
  KEY `index_rqouzhi_odds_lose` (`odds_lose`),
  KEY `index_rqouzhi_kl_draw` (`kl_draw`),
  KEY `index_rqouzhi_kl_win` (`kl_win`),
  KEY `index_rqouzhi_kl_lose` (`kl_lose`),
  KEY `index_rqouzhi_company` (`company`),
  KEY `index_rqouzhi_match_code` (`match_code`),
  KEY `index_rqouzhi_rate_seq` (`rate_seq`),
  KEY `index_rqouzhi_match_idx` (`match_idx`),
  KEY `index_rqouzhi_match_code_SEQ` (`match_code`,`rate_seq`),
  KEY `index_rqouzhi_match_code_SEQ_com` (`company`,`match_code`,`rate_seq`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `rang_qiu_zhi_new` */

DROP TABLE IF EXISTS `rang_qiu_zhi_new`;

CREATE TABLE `rang_qiu_zhi_new` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company` varchar(255) DEFAULT NULL,
  `create_date` datetime DEFAULT NULL,
  `kl_draw` decimal(11,4) NOT NULL,
  `kl_lose` decimal(11,4) NOT NULL,
  `kl_win` decimal(11,4) NOT NULL,
  `match_code` int NOT NULL,
  `match_date` datetime DEFAULT NULL,
  `match_idx` varchar(255) DEFAULT NULL,
  `match_team` varchar(255) DEFAULT NULL,
  `match_time` varchar(255) DEFAULT NULL,
  `match_type` varchar(255) DEFAULT NULL,
  `odds_draw` decimal(11,4) NOT NULL,
  `odds_lose` decimal(11,4) NOT NULL,
  `odds_win` decimal(11,4) NOT NULL,
  `prob_draw` varchar(255) DEFAULT NULL,
  `prob_lose` varchar(255) DEFAULT NULL,
  `prob_win` varchar(255) DEFAULT NULL,
  `rang_num` double NOT NULL,
  `rate_seq` int NOT NULL,
  `return_rates` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `index_rqouzhi_odds_draw` (`odds_draw`),
  KEY `index_rqouzhi_odds_win` (`odds_win`),
  KEY `index_rqouzhi_odds_lose` (`odds_lose`),
  KEY `index_rqouzhi_kl_draw` (`kl_draw`),
  KEY `index_rqouzhi_kl_win` (`kl_win`),
  KEY `index_rqouzhi_kl_lose` (`kl_lose`),
  KEY `index_rqouzhi_company` (`company`),
  KEY `index_rqouzhi_match_code` (`match_code`),
  KEY `index_rqouzhi_rate_seq` (`rate_seq`),
  KEY `index_rqouzhi_match_idx` (`match_idx`),
  KEY `index_rqouzhi_match_code_SEQ` (`match_code`,`rate_seq`),
  KEY `index_rqouzhi_match_code_SEQ_com` (`company`,`match_code`,`rate_seq`)
) ENGINE=InnoDB AUTO_INCREMENT=3877848 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `result` */

DROP TABLE IF EXISTS `result`;

CREATE TABLE `result` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `create_date` datetime DEFAULT NULL,
  `frq_num` int NOT NULL,
  `frqkl_alarm` varchar(255) DEFAULT NULL,
  `frqklyj` varchar(255) DEFAULT NULL,
  `frqzztj` varchar(255) DEFAULT NULL,
  `frqzztj_draw` int NOT NULL,
  `frqzztj_lose` int NOT NULL,
  `frqzztj_win` int NOT NULL,
  `frqzztjzb_draw` double NOT NULL,
  `frqzztjzb_lose` double NOT NULL,
  `frqzztjzb_win` double NOT NULL,
  `jcpl_draw` double NOT NULL,
  `jcpl_lose` double NOT NULL,
  `jcpl_win` double NOT NULL,
  `kl_alarm40desc` varchar(255) DEFAULT NULL,
  `kl_alarm40draw` int NOT NULL,
  `kl_alarm40lose` int NOT NULL,
  `kl_alarm40win` int NOT NULL,
  `kl_alarm_desc` varchar(255) DEFAULT NULL,
  `kl_alarm_draw` int NOT NULL,
  `kl_alarm_initial` varchar(255) DEFAULT NULL,
  `kl_alarm_lose` int NOT NULL,
  `kl_alarm_rqgs_desc` varchar(255) DEFAULT NULL,
  `kl_alarm_rqgs_draw` int NOT NULL,
  `kl_alarm_rqgs_lose` int NOT NULL,
  `kl_alarm_rqgs_win` int NOT NULL,
  `kl_alarm_ssp_desc` varchar(255) DEFAULT NULL,
  `kl_alarm_ssp_draw` int NOT NULL,
  `kl_alarm_ssp_lose` int NOT NULL,
  `kl_alarm_ssp_win` int NOT NULL,
  `kl_alarm_win` int NOT NULL,
  `klfc40` varchar(255) DEFAULT NULL,
  `klfc_initial` varchar(255) DEFAULT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `match_date` datetime DEFAULT NULL,
  `match_idx` varchar(255) DEFAULT NULL,
  `match_teams` varchar(255) DEFAULT NULL,
  `result_no` varchar(255) DEFAULT NULL,
  `rq_num` int NOT NULL,
  `rqklyj` varchar(255) DEFAULT NULL,
  `rqpl_draw` double NOT NULL,
  `rqpl_lose` double NOT NULL,
  `rqpl_win` double NOT NULL,
  `rqzztj_draw` int NOT NULL,
  `rqzztj_lose` int NOT NULL,
  `rqzztj_win` int NOT NULL,
  `rqzztjzb_draw` double NOT NULL,
  `rqzztjzb_lose` double NOT NULL,
  `rqzztjzb_win` double NOT NULL,
  `total40draw` double NOT NULL,
  `total40lose` double NOT NULL,
  `total40win` double NOT NULL,
  `zztj40draw` int NOT NULL,
  `zztj40lose` int NOT NULL,
  `zztj40win` int NOT NULL,
  `zztj_draw` int NOT NULL,
  `zztj_initial` varchar(255) DEFAULT NULL,
  `zztj_lose` int NOT NULL,
  `zztj_rqgs_draw` int NOT NULL,
  `zztj_rqgs_lose` int NOT NULL,
  `zztj_rqgs_win` int NOT NULL,
  `zztj_ssp_draw` int NOT NULL,
  `zztj_ssp_lose` int NOT NULL,
  `zztj_ssp_win` int NOT NULL,
  `zztj_win` int NOT NULL,
  `zztjzb40draw` double NOT NULL,
  `zztjzb40lose` double NOT NULL,
  `zztjzb40win` double NOT NULL,
  `zztjzb_draw` double NOT NULL,
  `zztjzb_initial` varchar(255) DEFAULT NULL,
  `zztjzb_lose` double NOT NULL,
  `zztjzb_rqgs_draw` double NOT NULL,
  `zztjzb_rqgs_lose` double NOT NULL,
  `zztjzb_rqgs_win` double NOT NULL,
  `zztjzb_ssp_draw` double NOT NULL,
  `zztjzb_ssp_lose` double NOT NULL,
  `zztjzb_ssp_win` double NOT NULL,
  `zztjzb_win` double NOT NULL,
  PRIMARY KEY (`id`),
  KEY `index_result_match_code` (`match_code`),
  KEY `index_result_match_idx` (`match_idx`),
  KEY `index_result_ctd` (`create_date`)
) ENGINE=InnoDB AUTO_INCREMENT=604514 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `result_biaozhun_cha` */

DROP TABLE IF EXISTS `result_biaozhun_cha`;

CREATE TABLE `result_biaozhun_cha` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `match_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `bzc_win` double NOT NULL,
  `bzc_draw` double NOT NULL,
  `bzc_lose` double NOT NULL,
  `bzc_rq_win` double NOT NULL,
  `bzc_rq_draw` double NOT NULL,
  `bzc_rq_lose` double NOT NULL,
  `match_idx` varchar(255) DEFAULT NULL,
  `rangqiu_num` double NOT NULL,
  `score_desc` varchar(255) DEFAULT NULL,
  `winintercept` double NOT NULL,
  `drawintercept` double NOT NULL,
  `loseintercept` double NOT NULL,
  `winslope` double NOT NULL,
  `drawslope` double NOT NULL,
  `loseslope` double NOT NULL,
  `rqwinintercept` double NOT NULL,
  `rqdrawintercept` double NOT NULL,
  `rqloseintercept` double NOT NULL,
  `rqwinslope` double NOT NULL,
  `rqdrawslope` double NOT NULL,
  `rqloseslope` double NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10704 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `rq_company_tj_result` */

DROP TABLE IF EXISTS `rq_company_tj_result`;

CREATE TABLE `rq_company_tj_result` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company_name` varchar(255) DEFAULT NULL,
  `kaipan_count` int NOT NULL,
  `max_kl_paichu_result_count` int NOT NULL,
  `max_kl_paichu_result_gailv` varchar(255) DEFAULT NULL,
  `near_fhl_count` int NOT NULL,
  `near_fhl_count_gailv` varchar(255) DEFAULT NULL,
  `zuidi_kl_mingzhong` int NOT NULL,
  `zuidi_kl_mingzhong_gailv` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5763692 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `rq_lisan_result` */

DROP TABLE IF EXISTS `rq_lisan_result`;

CREATE TABLE `rq_lisan_result` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `create_date` datetime DEFAULT NULL,
  `lsz_draw` double NOT NULL,
  `lsz_lose` double NOT NULL,
  `lsz_win` double NOT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `rate_seq` int NOT NULL,
  `rq_num` double NOT NULL,
  `tj_draw` int NOT NULL,
  `tj_lose` int NOT NULL,
  `tj_win` int NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `sfc_ouzhi` */

DROP TABLE IF EXISTS `sfc_ouzhi`;

CREATE TABLE `sfc_ouzhi` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company` varchar(255) DEFAULT NULL,
  `create_date` datetime DEFAULT NULL,
  `kl_draw` double NOT NULL,
  `kl_lose` double NOT NULL,
  `kl_win` double NOT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `match_date` datetime DEFAULT NULL,
  `match_idx` varchar(255) DEFAULT NULL,
  `match_team` varchar(255) DEFAULT NULL,
  `match_time` varchar(255) DEFAULT NULL,
  `match_type` varchar(255) DEFAULT NULL,
  `odds_draw` double NOT NULL,
  `odds_lose` double NOT NULL,
  `odds_win` double NOT NULL,
  `prob_draw` varchar(255) DEFAULT NULL,
  `prob_lose` varchar(255) DEFAULT NULL,
  `prob_win` varchar(255) DEFAULT NULL,
  `rate_seq` int NOT NULL,
  `return_rates` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `INDEX_SFCOUZHI_ODDS_WIN` (`odds_win`),
  KEY `index_ouzhi_odds_win` (`odds_win`),
  KEY `index_ouzhi_odds_lose` (`odds_lose`),
  KEY `index_ouzhi_kl_lose` (`kl_lose`),
  KEY `index_ouzhi_kl_draw` (`kl_draw`),
  KEY `index_ouzhi_company` (`company`),
  KEY `index_ouzhi_kl_win` (`kl_win`),
  KEY `index_ouzhi_match_code` (`match_code`),
  KEY `index_ouzhi_match_code_SEQ` (`match_code`,`rate_seq`),
  KEY `index_ouzhi_match_code_SEQ_com` (`company`,`match_code`,`rate_seq`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `sfc_rang_qiu_zhi` */

DROP TABLE IF EXISTS `sfc_rang_qiu_zhi`;

CREATE TABLE `sfc_rang_qiu_zhi` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company` varchar(255) DEFAULT NULL,
  `create_date` datetime DEFAULT NULL,
  `kl_draw` double NOT NULL,
  `kl_lose` double NOT NULL,
  `kl_win` double NOT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `match_date` datetime DEFAULT NULL,
  `match_idx` varchar(255) DEFAULT NULL,
  `match_team` varchar(255) DEFAULT NULL,
  `match_time` varchar(255) DEFAULT NULL,
  `match_type` varchar(255) DEFAULT NULL,
  `odds_draw` double NOT NULL,
  `odds_lose` double NOT NULL,
  `odds_win` double NOT NULL,
  `prob_draw` varchar(255) DEFAULT NULL,
  `prob_lose` varchar(255) DEFAULT NULL,
  `prob_win` varchar(255) DEFAULT NULL,
  `rang_num` double NOT NULL,
  `rate_seq` int NOT NULL,
  `return_rates` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `index_ouzhi_match_code` (`match_code`),
  KEY `index_ouzhi_match_code_SEQ` (`match_code`,`rate_seq`),
  KEY `index_ouzhi_match_code_SEQ_com` (`company`,`match_code`,`rate_seq`),
  KEY `index_ouzhi_kl_draw` (`kl_draw`),
  KEY `index_ouzhi_kl_win` (`kl_win`),
  KEY `index_ouzhi_kl_lose` (`kl_lose`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `shuangseqiu` */

DROP TABLE IF EXISTS `shuangseqiu`;

CREATE TABLE `shuangseqiu` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(255) DEFAULT NULL,
  `blue` varchar(255) DEFAULT NULL,
  `date` varchar(255) DEFAULT NULL,
  `red` varchar(255) DEFAULT NULL,
  `week` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique_no` (`code`),
  KEY `index_ssq_red` (`red`),
  KEY `index_ssq_blue` (`blue`)
) ENGINE=InnoDB AUTO_INCREMENT=1686 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `temp_delete` */

DROP TABLE IF EXISTS `temp_delete`;

CREATE TABLE `temp_delete` (
  `id` bigint NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `temp_match_paichulist` */

DROP TABLE IF EXISTS `temp_match_paichulist`;

CREATE TABLE `temp_match_paichulist` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `match_code` varchar(20) DEFAULT NULL,
  `size` int NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2083 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `temp_removeid` */

DROP TABLE IF EXISTS `temp_removeid`;

CREATE TABLE `temp_removeid` (
  `id` bigint NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `tj_result` */

DROP TABLE IF EXISTS `tj_result`;

CREATE TABLE `tj_result` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `create_date` datetime DEFAULT NULL,
  `frq_num` int NOT NULL,
  `frqkl_alarm` varchar(255) DEFAULT NULL,
  `frqklyj` varchar(255) DEFAULT NULL,
  `frqzztj` varchar(255) DEFAULT NULL,
  `frqzztj_draw` int NOT NULL,
  `frqzztj_lose` int NOT NULL,
  `frqzztj_win` int NOT NULL,
  `frqzztjzb_draw` double NOT NULL,
  `frqzztjzb_lose` double NOT NULL,
  `frqzztjzb_win` double NOT NULL,
  `jcpl_draw` double NOT NULL,
  `jcpl_lose` double NOT NULL,
  `jcpl_win` double NOT NULL,
  `kl_alarm40desc` varchar(255) DEFAULT NULL,
  `kl_alarm40draw` int NOT NULL,
  `kl_alarm40lose` int NOT NULL,
  `kl_alarm40win` int NOT NULL,
  `kl_alarm_desc` varchar(255) DEFAULT NULL,
  `kl_alarm_draw` int NOT NULL,
  `kl_alarm_initial` varchar(255) DEFAULT NULL,
  `kl_alarm_lose` int NOT NULL,
  `kl_alarm_ssp_desc` varchar(255) DEFAULT NULL,
  `kl_alarm_ssp_draw` int NOT NULL,
  `kl_alarm_ssp_lose` int NOT NULL,
  `kl_alarm_ssp_win` int NOT NULL,
  `kl_alarm_win` int NOT NULL,
  `klfc40` varchar(255) DEFAULT NULL,
  `klfc_initial` varchar(255) DEFAULT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `match_date` datetime DEFAULT NULL,
  `match_idx` varchar(255) DEFAULT NULL,
  `match_teams` varchar(255) DEFAULT NULL,
  `result_no` varchar(255) DEFAULT NULL,
  `rq_num` int NOT NULL,
  `rqklyj` varchar(255) DEFAULT NULL,
  `rqpl_draw` double NOT NULL,
  `rqpl_lose` double NOT NULL,
  `rqpl_win` double NOT NULL,
  `rqzztj_draw` int NOT NULL,
  `rqzztj_lose` int NOT NULL,
  `rqzztj_win` int NOT NULL,
  `rqzztjzb_draw` double NOT NULL,
  `rqzztjzb_lose` double NOT NULL,
  `rqzztjzb_win` double NOT NULL,
  `total40draw` double NOT NULL,
  `total40lose` double NOT NULL,
  `total40win` double NOT NULL,
  `zztj40draw` int NOT NULL,
  `zztj40lose` int NOT NULL,
  `zztj40win` int NOT NULL,
  `zztj_draw` int NOT NULL,
  `zztj_initial` varchar(255) DEFAULT NULL,
  `zztj_lose` int NOT NULL,
  `zztj_ssp_draw` int NOT NULL,
  `zztj_ssp_lose` int NOT NULL,
  `zztj_ssp_win` int NOT NULL,
  `zztj_win` int NOT NULL,
  `zztjzb40draw` double NOT NULL,
  `zztjzb40lose` double NOT NULL,
  `zztjzb40win` double NOT NULL,
  `zztjzb_draw` double NOT NULL,
  `zztjzb_initial` varchar(255) DEFAULT NULL,
  `zztjzb_lose` double NOT NULL,
  `zztjzb_ssp_draw` double NOT NULL,
  `zztjzb_ssp_lose` double NOT NULL,
  `zztjzb_ssp_win` double NOT NULL,
  `zztjzb_win` double NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `user` */

DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `create_date` datetime DEFAULT NULL,
  `end_date` datetime DEFAULT NULL,
  `mobile` varchar(255) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `real_name` varchar(255) DEFAULT NULL,
  `start_date` datetime DEFAULT NULL,
  `user_name` varchar(255) DEFAULT NULL,
  `yqr` varchar(255) DEFAULT NULL,
  `zhekou` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `vb_cal_result` */

DROP TABLE IF EXISTS `vb_cal_result`;

CREATE TABLE `vb_cal_result` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `match_code` varchar(32) DEFAULT NULL,
  `match_desc` varchar(128) DEFAULT NULL,
  `pc_win` int DEFAULT NULL,
  `pc_draw` int DEFAULT NULL,
  `pc_lose` int DEFAULT NULL,
  `pc_win_r` int DEFAULT NULL,
  `pc_draw_r` int DEFAULT NULL,
  `pc_lose_r` int DEFAULT NULL,
  `zx_win` int DEFAULT NULL,
  `zx_draw` int DEFAULT NULL,
  `zx_lose` int DEFAULT NULL,
  `zx_win_r` int DEFAULT NULL,
  `zx_draw_r` int DEFAULT NULL,
  `zx_lose_r` int DEFAULT NULL,
  `cal_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=128722 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `xunlian_result` */

DROP TABLE IF EXISTS `xunlian_result`;

CREATE TABLE `xunlian_result` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company_zuhe` varchar(255) DEFAULT NULL,
  `lisanzhi` double NOT NULL,
  `match_code` bigint NOT NULL,
  `mingzhong_lunshu` int NOT NULL,
  `match_bfcode` bigint NOT NULL,
  PRIMARY KEY (`id`,`match_code`),
  KEY `xunlian_company` (`company_zuhe`,`match_code`),
  KEY `xunlian_matchcode` (`match_code`),
  KEY `xunlian_zuhe` (`company_zuhe`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `xunlian_result_1` */

DROP TABLE IF EXISTS `xunlian_result_1`;

CREATE TABLE `xunlian_result_1` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company_zuhe` varchar(255) DEFAULT NULL,
  `lisanzhi` double NOT NULL,
  `match_code` bigint NOT NULL,
  `mingzhong_lunshu` int NOT NULL,
  `match_bfcode` bigint NOT NULL,
  PRIMARY KEY (`id`,`match_code`),
  KEY `xunlian_company` (`company_zuhe`,`match_code`),
  KEY `xunlian_matchcode` (`match_code`),
  KEY `xunlian_zuhe` (`company_zuhe`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
/*!50100 PARTITION BY HASH (`match_code`)
PARTITIONS 1000 */;

/*Table structure for table `xunlian_result_2` */

DROP TABLE IF EXISTS `xunlian_result_2`;

CREATE TABLE `xunlian_result_2` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company_zuhe` varchar(255) DEFAULT NULL,
  `lisanzhi` double NOT NULL,
  `match_code` bigint NOT NULL,
  `mingzhong_lunshu` int NOT NULL,
  `match_bfcode` bigint NOT NULL,
  PRIMARY KEY (`id`,`match_code`),
  KEY `xunlian_company` (`company_zuhe`,`match_code`),
  KEY `xunlian_matchcode` (`match_code`),
  KEY `xunlian_zuhe` (`company_zuhe`)
) ENGINE=InnoDB AUTO_INCREMENT=16705629 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `zuizhong_zuhe_company` */

DROP TABLE IF EXISTS `zuizhong_zuhe_company`;

CREATE TABLE `zuizhong_zuhe_company` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company` varchar(500) DEFAULT NULL,
  `mingzhong` int DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=301824 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
