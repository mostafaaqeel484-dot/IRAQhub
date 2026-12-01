package com.smarthub.plus;

/**
 * Only adaptive PRESENTATION scaling, never pretend to change the broadcast
 * decode resolution or repair missing encrypted/zero-byte MPEG-TS.
 * 25fps 1080i50 is the reference sample; a sustained <14fps at 450p means
 * scaling may be too costly on a 32-bit X5M. Do not react to one sample.
 */
final class Turbo422HealthPolicy {
 static final int MIN_SAMPLE_MS=3200;
 static final int LOW_FPS_X100=1400;
 private Turbo422HealthPolicy(){}
 static int poorSamples(int previous,int fpsX100,long sampleMs,boolean tsFresh){
  if(!tsFresh||sampleMs<MIN_SAMPLE_MS||fpsX100<=0)return 0;
  if(fpsX100>=LOW_FPS_X100)return 0;
  return Math.min(8,previous+1);
 }
 static String nextProfile(String current,int samples){
  if(samples<3)return current;
  if("420_450".equals(current))return Native422OutputProfile.FAST_450;
  if(Native422OutputProfile.GPU_FAST.equals(current))
   return Native422OutputProfile.FAST_450;
  if(Native422OutputProfile.FAST_450.equals(current))
   return Native422OutputProfile.FAST_360;
  return current;
 }
 static boolean change(String current,String next){
  return current!=null&&next!=null&&!current.equals(next);
 }
}
