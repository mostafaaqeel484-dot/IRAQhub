package com.smarthub.plus;

/**
 * A new live playback client should not decode 48 MiB of PVR history.
 * Start at the aligned tail of the newest TS capture segment, retaining
 * a bounded 2 MiB (~1 s at 16 Mbps) pre-roll for PAT/PMT and codec headers.
 * Existing clients still consume continuously from their current position.
 */
final class TsLiveCursor {
 static final int PACKET=188;
 static final long PREROLL=2L*1024*1024;
 private TsLiveCursor(){}
 static long newestOffset(long segmentBytes){
  long length=Math.max(0L,segmentBytes);
  long first=Math.max(0L,length-PREROLL);
  return (first/PACKET)*PACKET;
 }
}
