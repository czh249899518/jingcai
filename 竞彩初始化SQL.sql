/*
SQLyog Ultimate v12.09 (64 bit)
MySQL - 8.0.16 : Database - fbdb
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

/*Table structure for table `companys` */

DROP TABLE IF EXISTS `companys`;

CREATE TABLE `companys` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `company` varchar(255) DEFAULT NULL,
  `companyid` varchar(255) DEFAULT NULL,
  `isshow` varchar(255) DEFAULT NULL,
  `kltjshow` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `lisan_result` */

DROP TABLE IF EXISTS `lisan_result`;

CREATE TABLE `lisan_result` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `create_date` datetime DEFAULT NULL,
  `lsz_draw` double NOT NULL,
  `lsz_lose` double NOT NULL,
  `lsz_win` double NOT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `rate_seq` int(11) NOT NULL,
  `tj_draw` int(11) NOT NULL,
  `tj_lose` int(11) NOT NULL,
  `tj_win` int(11) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2031 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `lq_fenxi_result` */

DROP TABLE IF EXISTS `lq_fenxi_result`;

CREATE TABLE `lq_fenxi_result` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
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
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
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
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `conservative` varchar(255) DEFAULT NULL,
  `create_date` datetime DEFAULT NULL,
  `dashen` varchar(255) DEFAULT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `reason` varchar(255) DEFAULT NULL,
  `recommend` varchar(255) DEFAULT NULL,
  `seq` int(11) NOT NULL,
  `tag` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `match_list` */

DROP TABLE IF EXISTS `match_list`;

CREATE TABLE `match_list` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `cid` varchar(255) DEFAULT NULL,
  `create_date` datetime DEFAULT NULL,
  `match_code` int(11) DEFAULT NULL,
  `match_date` datetime DEFAULT NULL,
  `match_idx` varchar(255) DEFAULT NULL,
  `match_team` varchar(255) DEFAULT NULL,
  `match_time` varchar(255) DEFAULT NULL,
  `match_type` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=93 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `match_result` */

DROP TABLE IF EXISTS `match_result`;

CREATE TABLE `match_result` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `create_date` datetime DEFAULT NULL,
  `desc_result` varchar(255) DEFAULT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `match_idx` varchar(255) DEFAULT NULL,
  `match_team` varchar(255) DEFAULT NULL,
  `match_time` varchar(255) DEFAULT NULL,
  `match_type` varchar(255) DEFAULT NULL,
  `pl_draw` double NOT NULL,
  `pl_lose` double NOT NULL,
  `pl_win` double NOT NULL,
  `rangqiu_num` double NOT NULL,
  `rq_pl_draw` double NOT NULL,
  `rq_pl_lose` double NOT NULL,
  `rq_pl_win` double NOT NULL,
  `score_desc` varchar(255) DEFAULT NULL,
  `score_ke` varchar(255) DEFAULT NULL,
  `score_zhu` varchar(255) DEFAULT NULL,
  `yapan` double NOT NULL,
  `yp_left` double NOT NULL,
  `yp_right` double NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=45 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `ouzhi` */

DROP TABLE IF EXISTS `ouzhi`;

CREATE TABLE `ouzhi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `cid` varchar(255) DEFAULT NULL,
  `company` varchar(255) DEFAULT NULL,
  `create_date` datetime DEFAULT NULL,
  `kl_draw` decimal(11,4) NOT NULL,
  `kl_lose` decimal(11,4) NOT NULL,
  `kl_win` decimal(11,4) NOT NULL,
  `match_code` int(11) NOT NULL,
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
  `rate_seq` int(11) NOT NULL,
  `return_rates` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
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
) ENGINE=InnoDB AUTO_INCREMENT=60901 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `rang_qiu_zhi` */

DROP TABLE IF EXISTS `rang_qiu_zhi`;

CREATE TABLE `rang_qiu_zhi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `company` varchar(255) DEFAULT NULL,
  `create_date` datetime DEFAULT NULL,
  `kl_draw` decimal(11,4) NOT NULL,
  `kl_lose` decimal(11,4) NOT NULL,
  `kl_win` decimal(11,4) NOT NULL,
  `match_code` int(11) NOT NULL,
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
  `rate_seq` int(11) NOT NULL,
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
/*Table structure for table `result` */

DROP TABLE IF EXISTS `result`;

CREATE TABLE `result` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `create_date` datetime DEFAULT NULL,
  `frq_num` int(11) NOT NULL,
  `frqkl_alarm` varchar(255) DEFAULT NULL,
  `frqklyj` varchar(255) DEFAULT NULL,
  `frqzztj` varchar(255) DEFAULT NULL,
  `frqzztj_draw` int(11) NOT NULL,
  `frqzztj_lose` int(11) NOT NULL,
  `frqzztj_win` int(11) NOT NULL,
  `frqzztjzb_draw` double NOT NULL,
  `frqzztjzb_lose` double NOT NULL,
  `frqzztjzb_win` double NOT NULL,
  `jcpl_draw` double NOT NULL,
  `jcpl_lose` double NOT NULL,
  `jcpl_win` double NOT NULL,
  `kl_alarm40desc` varchar(255) DEFAULT NULL,
  `kl_alarm40draw` int(11) NOT NULL,
  `kl_alarm40lose` int(11) NOT NULL,
  `kl_alarm40win` int(11) NOT NULL,
  `kl_alarm_desc` varchar(255) DEFAULT NULL,
  `kl_alarm_draw` int(11) NOT NULL,
  `kl_alarm_initial` varchar(255) DEFAULT NULL,
  `kl_alarm_lose` int(11) NOT NULL,
  `kl_alarm_rqgs_desc` varchar(255) DEFAULT NULL,
  `kl_alarm_rqgs_draw` int(11) NOT NULL,
  `kl_alarm_rqgs_lose` int(11) NOT NULL,
  `kl_alarm_rqgs_win` int(11) NOT NULL,
  `kl_alarm_ssp_desc` varchar(255) DEFAULT NULL,
  `kl_alarm_ssp_draw` int(11) NOT NULL,
  `kl_alarm_ssp_lose` int(11) NOT NULL,
  `kl_alarm_ssp_win` int(11) NOT NULL,
  `kl_alarm_win` int(11) NOT NULL,
  `klfc40` varchar(255) DEFAULT NULL,
  `klfc_initial` varchar(255) DEFAULT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `match_date` datetime DEFAULT NULL,
  `match_idx` varchar(255) DEFAULT NULL,
  `match_teams` varchar(255) DEFAULT NULL,
  `result_no` varchar(255) DEFAULT NULL,
  `rq_num` int(11) NOT NULL,
  `rqklyj` varchar(255) DEFAULT NULL,
  `rqpl_draw` double NOT NULL,
  `rqpl_lose` double NOT NULL,
  `rqpl_win` double NOT NULL,
  `rqzztj_draw` int(11) NOT NULL,
  `rqzztj_lose` int(11) NOT NULL,
  `rqzztj_win` int(11) NOT NULL,
  `rqzztjzb_draw` double NOT NULL,
  `rqzztjzb_lose` double NOT NULL,
  `rqzztjzb_win` double NOT NULL,
  `total40draw` double NOT NULL,
  `total40lose` double NOT NULL,
  `total40win` double NOT NULL,
  `zztj40draw` int(11) NOT NULL,
  `zztj40lose` int(11) NOT NULL,
  `zztj40win` int(11) NOT NULL,
  `zztj_draw` int(11) NOT NULL,
  `zztj_initial` varchar(255) DEFAULT NULL,
  `zztj_lose` int(11) NOT NULL,
  `zztj_rqgs_draw` int(11) NOT NULL,
  `zztj_rqgs_lose` int(11) NOT NULL,
  `zztj_rqgs_win` int(11) NOT NULL,
  `zztj_ssp_draw` int(11) NOT NULL,
  `zztj_ssp_lose` int(11) NOT NULL,
  `zztj_ssp_win` int(11) NOT NULL,
  `zztj_win` int(11) NOT NULL,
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
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2050 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `rq_lisan_result` */

DROP TABLE IF EXISTS `rq_lisan_result`;

CREATE TABLE `rq_lisan_result` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `create_date` datetime DEFAULT NULL,
  `lsz_draw` double NOT NULL,
  `lsz_lose` double NOT NULL,
  `lsz_win` double NOT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `rate_seq` int(11) NOT NULL,
  `rq_num` double NOT NULL,
  `tj_draw` int(11) NOT NULL,
  `tj_lose` int(11) NOT NULL,
  `tj_win` int(11) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `sfc_ouzhi` */

DROP TABLE IF EXISTS `sfc_ouzhi`;

CREATE TABLE `sfc_ouzhi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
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
  `rate_seq` int(11) NOT NULL,
  `return_rates` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `sfc_rang_qiu_zhi` */

DROP TABLE IF EXISTS `sfc_rang_qiu_zhi`;

CREATE TABLE `sfc_rang_qiu_zhi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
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
  `rate_seq` int(11) NOT NULL,
  `return_rates` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Table structure for table `tj_result` */

DROP TABLE IF EXISTS `tj_result`;

CREATE TABLE `tj_result` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `create_date` datetime DEFAULT NULL,
  `frq_num` int(11) NOT NULL,
  `frqkl_alarm` varchar(255) DEFAULT NULL,
  `frqklyj` varchar(255) DEFAULT NULL,
  `frqzztj` varchar(255) DEFAULT NULL,
  `frqzztj_draw` int(11) NOT NULL,
  `frqzztj_lose` int(11) NOT NULL,
  `frqzztj_win` int(11) NOT NULL,
  `frqzztjzb_draw` double NOT NULL,
  `frqzztjzb_lose` double NOT NULL,
  `frqzztjzb_win` double NOT NULL,
  `jcpl_draw` double NOT NULL,
  `jcpl_lose` double NOT NULL,
  `jcpl_win` double NOT NULL,
  `kl_alarm40desc` varchar(255) DEFAULT NULL,
  `kl_alarm40draw` int(11) NOT NULL,
  `kl_alarm40lose` int(11) NOT NULL,
  `kl_alarm40win` int(11) NOT NULL,
  `kl_alarm_desc` varchar(255) DEFAULT NULL,
  `kl_alarm_draw` int(11) NOT NULL,
  `kl_alarm_initial` varchar(255) DEFAULT NULL,
  `kl_alarm_lose` int(11) NOT NULL,
  `kl_alarm_ssp_desc` varchar(255) DEFAULT NULL,
  `kl_alarm_ssp_draw` int(11) NOT NULL,
  `kl_alarm_ssp_lose` int(11) NOT NULL,
  `kl_alarm_ssp_win` int(11) NOT NULL,
  `kl_alarm_win` int(11) NOT NULL,
  `klfc40` varchar(255) DEFAULT NULL,
  `klfc_initial` varchar(255) DEFAULT NULL,
  `match_code` varchar(255) DEFAULT NULL,
  `match_date` datetime DEFAULT NULL,
  `match_idx` varchar(255) DEFAULT NULL,
  `match_teams` varchar(255) DEFAULT NULL,
  `result_no` varchar(255) DEFAULT NULL,
  `rq_num` int(11) NOT NULL,
  `rqklyj` varchar(255) DEFAULT NULL,
  `rqpl_draw` double NOT NULL,
  `rqpl_lose` double NOT NULL,
  `rqpl_win` double NOT NULL,
  `rqzztj_draw` int(11) NOT NULL,
  `rqzztj_lose` int(11) NOT NULL,
  `rqzztj_win` int(11) NOT NULL,
  `rqzztjzb_draw` double NOT NULL,
  `rqzztjzb_lose` double NOT NULL,
  `rqzztjzb_win` double NOT NULL,
  `total40draw` double NOT NULL,
  `total40lose` double NOT NULL,
  `total40win` double NOT NULL,
  `zztj40draw` int(11) NOT NULL,
  `zztj40lose` int(11) NOT NULL,
  `zztj40win` int(11) NOT NULL,
  `zztj_draw` int(11) NOT NULL,
  `zztj_initial` varchar(255) DEFAULT NULL,
  `zztj_lose` int(11) NOT NULL,
  `zztj_ssp_draw` int(11) NOT NULL,
  `zztj_ssp_lose` int(11) NOT NULL,
  `zztj_ssp_win` int(11) NOT NULL,
  `zztj_win` int(11) NOT NULL,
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
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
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

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
