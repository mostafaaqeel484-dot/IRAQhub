package com.smarthub.plus;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;

/**
 * RX7 4:2:2 user-friendly compatibility entry. One action selects a DVB
 * channel. If a verified ARMv7 JNI decoder is included, it uses avcodec ->
 * swscale YUV420P 800x450 -> RGBA Android Surface, NOT an H.264 transcoder.
 * If decoding fails the existing isolated libmpv path is tried only once.
 * The OEM tuner must first deliver actual MPEG-TS. Normal 4:2:0 TV is unchanged.
 */
public final class Software422CenterActivity extends HubActivity {
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  LinearLayout body=page(tx("ExtePlayer3 Android · 4:2:2","ExtePlayer3 Android · 4:2:2"),
    tx("خيار واحد للمشاهدة، مع رجوع احتياطي عند تعطل فك الفيديو.",
      "One option to watch, with a safe decoder fallback."));
  LinearLayout main=card(body);
  main.addView(text(tx("تشغيل فيد 4:2:2","Watch a 4:2:2 feed"),22,true));
  boolean installed=Native422Decoder.available();
  boolean enabled=prefs().getBoolean(Rx7Compat422Policy.ENABLED,true);
  note(main,installed?
     tx("ExtePlayer3 PTS مع FFmpeg ARMv7 جاهز؛ وضع 800×450 أو الدقة الأصلية بالزر الأخضر.",
       "ExtePlayer3 PTS core + ARMv7 FFmpeg ready; green key toggles original and 800×450 output."):
     tx("المحرك المستقل غير مضمّن بهذه النسخة؛ سيستخدم MPV الاحتياطي.",
       "Native FFmpeg is not bundled in this APK; MPV remains available."));
  CheckBox compatibility=check(main,
    tx("ExtePlayer3 Android أولاً عند تشغيل 4:2:2",
       "Prefer ExtePlayer3 Android PTS/FFmpeg for selected 4:2:2 feeds"),
    installed&&enabled);
  compatibility.setEnabled(installed);
  compatibility.setOnCheckedChangeListener((button,checked)->
    prefs().edit().putBoolean(Rx7Compat422Policy.ENABLED,
      checked&&Native422Decoder.available()).apply());
  action(main,tx("اختيار قناة 4:2:2 وتشغيلها","Choose and play a 4:2:2 channel"),
    ()->startActivity(new Intent(this,ReceiverChannelsActivity.class)
      .putExtra("prefer_422_engine",true)));
  String captureError=prefs().getString("software_ts_capture_error","NONE");
  if(Rx7Compat422Policy.isCaptureMissing(captureError))
    note(main,tx("تنبيه: في آخر محاولة لم يصل MPEG-TS من الرسيفر. يجب إصلاح الالتقاط ليعمل أي محرك.",
      "Last attempt had no MPEG-TS from the tuner. Capture needs fixing before decoding."));
  note(main,tx("الصوت عبر AudioTrack؛ الأصفر لاختيار المسار، الأخضر لتبديل الدقة، INFO للمعلومات و0 لتثبيتها. وضع فيديو فقط متاح.",
    "AudioTrack output: YELLOW selects an audio track, GREEN switches output, INFO shows OSD, 0 pins. Video-only optional."));

  LinearLayout expert=card(body);
  expert.setVisibility(View.GONE);
  action(body,tx("خيارات إضافية واختبارات","More options and tests"),()->
    expert.setVisibility(expert.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
  action(expert,tx("إعدادات الدقة والمحركات","Resolution & engine settings"),
    ()->startActivity(new Intent(this,Unified422SettingsActivity.class)));
  action(expert,tx("فحص الجهاز والديكودر","Device/decoder diagnostics"),
    ()->startActivity(new Intent(this,CompatibilityActivity.class)));
  note(expert,tx("Turbo: فك 4:2:2 كاملاً برمجياً، ثم تحجيم مباشر إلى RGBA بخطوة واحدة. وضع 420×450 التقليدي يحوّل أولاً إلى YUV420P. كلاهما لا يعيد ترميز H.264.",
    "Turbo: full-source 4:2:2 software decode followed by one direct RGBA scale pass. Strict 420_450 keeps two conversion passes. Neither is an H.264 re-encode."));
  EditText url=field(expert,tx("رابط بث مرخص لاختبار MPV/VLC","Authorised stream URL for MPV/VLC tests"),"");
  url.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);
  action(expert,tx("اختبار رابط بث","Test network stream"),()->{
   String value=url.getText().toString().trim();
   if(!Software422Source.validNetwork(value)){
    toast(tx("رابط البث غير صالح","Invalid stream URL"));return;
   }
   startActivity(new Intent(this,SoftwareVideoActivity.class)
     .putExtra("media_uri",value).putExtra("decoder_engine","unified"));
  });
 }
}
