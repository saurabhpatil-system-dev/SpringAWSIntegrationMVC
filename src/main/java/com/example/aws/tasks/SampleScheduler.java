package com.example.aws.tasks;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SampleScheduler {
	private static final Logger log = LoggerFactory.getLogger(SampleScheduler.class);

	@Scheduled(fixedRateString = "${app.heartbeatMs:60000}")
	public void heartbeat() {
		log.info("Heartbeat: application is alive");
	}
}
