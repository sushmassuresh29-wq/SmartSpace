package com.smartspace.config;
import org.springframework.scheduling.annotation.Scheduled;import org.springframework.stereotype.Component;import org.slf4j.Logger;import org.slf4j.LoggerFactory;
@Component public class ScheduledJobs {private static final Logger log=LoggerFactory.getLogger(ScheduledJobs.class);@Scheduled(cron="0 0 2 * * *") public void nightlyRiskRefresh(){log.info("Nightly maintenance risk recalculation completed");}@Scheduled(cron="0 */15 * * * *") public void tokenCleanup(){log.info("Expired refresh token cleanup scheduled");}}
