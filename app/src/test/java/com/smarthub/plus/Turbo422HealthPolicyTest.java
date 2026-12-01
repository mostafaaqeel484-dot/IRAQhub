package com.smarthub.plus;
import org.junit.Test;
import static org.junit.Assert.*;
public final class Turbo422HealthPolicyTest {
 @Test public void neverReactToOneSlowSampleOrMissingTransport(){
  assertEquals(0,Turbo422HealthPolicy.poorSamples(0,1200,4800,false));
  assertEquals(0,Turbo422HealthPolicy.poorSamples(0,1200,1000,true));
  assertEquals(0,Turbo422HealthPolicy.poorSamples(2,2500,4800,true));
  assertEquals(1,Turbo422HealthPolicy.poorSamples(0,1000,4800,true));
  assertEquals(2,Turbo422HealthPolicy.poorSamples(1,1000,4800,true));
  assertEquals(3,Turbo422HealthPolicy.poorSamples(2,1000,4800,true));
  assertEquals("fast_450",Turbo422HealthPolicy.nextProfile("fast_450",2));
 }
 @Test public void downshiftOnlyPresentationScaleAndPreserveStrictMode(){
  assertEquals("fast_450",Turbo422HealthPolicy.nextProfile("420_450",3));
  assertEquals("fast_450",Turbo422HealthPolicy.nextProfile("gpu_native",3));
  assertEquals("fast_360",Turbo422HealthPolicy.nextProfile("fast_450",3));
  assertEquals("fast_360",Turbo422HealthPolicy.nextProfile("fast_360",8));
  assertTrue(Turbo422HealthPolicy.change("fast_450","fast_360"));
  assertFalse(Turbo422HealthPolicy.change("fast_360","fast_360"));
 }
}
