package com.smarthub.plus;
import org.junit.Test;
import static org.junit.Assert.*;
public final class TsLiveCursorTest {
 @Test public void newClientReadsOnlyNewestTransportChunk(){
  assertEquals(0,TsLiveCursor.newestOffset(0));
  assertEquals(0,TsLiveCursor.newestOffset(188*384));
  assertEquals(0,TsLiveCursor.newestOffset(-999));
  long length=48L*1024*1024;
  long offset=TsLiveCursor.newestOffset(length);
  assertEquals(0,offset%188);
  assertTrue(offset>44L*1024*1024);
  assertTrue(length-offset<=TsLiveCursor.PREROLL+188);
  assertTrue(offset<length);
 }
 @Test public void neverSkipsEntireShortTsCapture(){
  assertEquals(0,TsLiveCursor.newestOffset(188*1000));
  assertTrue(TsLiveCursor.newestOffset(2L*1024*1024+188*200)>0);
 }
}
