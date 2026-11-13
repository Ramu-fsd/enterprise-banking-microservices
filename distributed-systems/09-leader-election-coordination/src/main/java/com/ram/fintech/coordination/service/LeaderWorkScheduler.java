package com.ram.fintech.coordination.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Demonstrates leader-only scheduled work. In this starter the node ID is configured
 * per process; each replica can run the same app with a different NODE_ID.
 */
@Component
public class LeaderWorkScheduler {
 private static final Logger log=LoggerFactory.getLogger(LeaderWorkScheduler.class);
 private final LeaderElectionService election;
 private final String nodeId;
 private final String cluster;
 public LeaderWorkScheduler(LeaderElectionService election,
    @org.springframework.beans.factory.annotation.Value("${app.node-id:node-local}") String nodeId,
    @org.springframework.beans.factory.annotation.Value("${app.cluster:payment-reconciliation}") String cluster) {
  this.election=election; this.nodeId=nodeId; this.cluster=cluster;
 }
 @Scheduled(fixedDelayString="${app.leader-check-ms:5000}")
 public void runLeaderTask() {
  var status=election.campaign(cluster,nodeId,15);
  if(status.leader()) {
   log.info("Node {} is leader for {}; running reconciliation tick",nodeId,cluster);
   // Replace with a short, idempotent coordination task. Do not run money movement here.
   election.renew(cluster,nodeId,15);
  }
 }
}
