# 竞彩 张军来也

#### 初始化SQL
INSERT INTO `companys`(company,companyid)

SELECT company,cid FROM `ouzhi` WHERE company IN (
"竞彩官方",
"威廉希尔",
"澳门",
"Bet365",
"Interwetten",
"Interwetten.es",
"Oddset",
"Winner",
"Pinnacle平博",
"必发",
"利记"
) GROUP BY company


#### 添加索引
ALTER TABLE `fbdb`.`ouzhi`   
ADD   INDEX `index_ouzhi_odds_draw` (`odds_draw`),
ADD   INDEX `index_ouzhi_odds_win` (`odds_win`),
ADD   INDEX `index_ouzhi_odds_lose` (`odds_lose`),
ADD   INDEX `index_ouzhi_kl_draw` (`kl_draw`),
ADD   INDEX `index_ouzhi_kl_win` (`kl_win`),
ADD   INDEX `index_ouzhi_kl_lose` (`kl_lose`),
ADD   INDEX `index_ouzhi_cid` (`cid`),
ADD   INDEX `index_ouzhi_company` (`company`),
ADD   INDEX `index_ouzhi_match_code` (`match_code`),
ADD   INDEX `index_ouzhi_rate_seq` (`rate_seq`),
ADD   INDEX `index_ouzhi_match_idx` (`match_idx`),
ADD   INDEX `index_ouzhi_match_code_SEQ` (`match_code`,`rate_seq`),
ADD   INDEX `index_ouzhi_match_code_SEQ_com` (`company`,`match_code`,`rate_seq`)
;


ALTER TABLE `fbdb`.`rang_qiu_zhi`
ADD   INDEX `index_rqouzhi_odds_draw` (`odds_draw`),
ADD   INDEX `index_rqouzhi_odds_win` (`odds_win`),
ADD   INDEX `index_rqouzhi_odds_lose` (`odds_lose`),
ADD   INDEX `index_rqouzhi_kl_draw` (`kl_draw`),
ADD   INDEX `index_rqouzhi_kl_win` (`kl_win`),
ADD   INDEX `index_rqouzhi_kl_lose` (`kl_lose`),
ADD   INDEX `index_rqouzhi_company` (`company`),
ADD   INDEX `index_rqouzhi_match_code` (`match_code`),
ADD   INDEX `index_rqouzhi_rate_seq` (`rate_seq`),
ADD   INDEX `index_rqouzhi_match_idx` (`match_idx`),
ADD   INDEX `index_rqouzhi_match_code_SEQ` (`match_code`,`rate_seq`),
ADD   INDEX `index_rqouzhi_match_code_SEQ_com` (`company`,`match_code`,`rate_seq`)
;



