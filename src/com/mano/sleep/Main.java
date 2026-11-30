package com.mano.sleep;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#080A1E"), CARD = Color.parseColor("#14173F"), SK = Color.parseColor("#7DD3FC"), TXT = Color.parseColor("#ECF0FF"), SUB = Color.parseColor("#98A1D0"), GRN = Color.parseColor("#4ADE80"), AMB = Color.parseColor("#FBBF24");
    int mode = 0, fall = 15; TimePicker tp; LinearLayout res, modeRow; TextView hint;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String fmt(int mins) { mins = ((mins % 1440) + 1440) % 1440; int h = mins / 60, m = mins % 60; int x = h % 12 == 0 ? 12 : h % 12; return x + ":" + (m < 10 ? "0" : "") + m + (h < 12 ? " ص" : " م"); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🌙 دورات النوم", 28, SK, true)); c.addView(tv("نام وقوم على نهاية دورة نوم، تصحى نشيط بدل ما تصحى مرهق", 14, SUB, false));
        modeRow = new LinearLayout(this); c.addView(modeRow, lp(14)); draw();
        hint = tv("", 14, TXT, true); c.addView(hint, lp(12));
        tp = new TimePicker(this); tp.setIs24HourView(false); LinearLayout tc = new LinearLayout(this); tc.setBackground(bg(CARD, 18)); tc.setGravity(Gravity.CENTER); tc.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); tc.addView(tp); c.addView(tc, lp(8));
        tp.setOnTimeChangedListener((v, h, m) -> calc());
        LinearLayout fr = new LinearLayout(this); fr.setGravity(Gravity.CENTER_VERTICAL); fr.addView(tv("وقت النوم حتى تنام فعلاً:", 13, SUB, false)); c.addView(fr, lp(10));
        SeekBar sb = new SeekBar(this); sb.setMax(40); sb.setProgress(15); final TextView ft = tv("١٥ دقيقة", 14, SK, true); fr.addView(ft, lp(0));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { public void onProgressChanged(SeekBar s, int p, boolean u) { fall = p; ft.setText(p + " دقيقة"); calc(); } public void onStartTrackingTouch(SeekBar s) {} public void onStopTrackingTouch(SeekBar s) {} });
        c.addView(sb);
        res = new LinearLayout(this); res.setOrientation(LinearLayout.VERTICAL); c.addView(res, lp(10));
        TextView n = tv("الدورة ≈ ٩٠ دقيقة (متوسط، تختلف من شخص لآخر). النصيحة عامة وليست طبية.", 12, SUB, false); c.addView(n, lp(14));
        setContentView(sv); calc();
    }

    void draw() {
        modeRow.removeAllViews(); String[] n = {"⏰ هصحى الساعة…", "🛏️ هنام الساعة…", "😴 هنام دلوقتي"};
        for (int i = 0; i < 3; i++) { final int k = i; TextView t = tv(n[i], 13, mode == i ? Color.BLACK : TXT, true); t.setSingleLine(true); t.setPadding(dp(12), dp(9), dp(12), dp(9)); t.setBackground(bg(mode == i ? SK : CARD, 14));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMarginEnd(dp(6)); t.setOnClickListener(v -> { mode = k; draw(); calc(); }); modeRow.addView(t, p); }
    }

    void calc() {
        if (res == null) return; res.removeAllViews(); int sel = tp.getHour() * 60 + tp.getMinute(); Calendar now = Calendar.getInstance(); int nowM = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        tp.setEnabled(mode != 2); tp.setAlpha(mode == 2 ? 0.35f : 1f);
        if (mode == 0) { hint.setText("عشان تصحى " + fmt(sel) + " نام في واحد من الأوقات دي:");
            for (int cy = 6; cy >= 3; cy--) row(fmt(sel - cy * 90 - fall), cy); }
        else { int start = mode == 1 ? sel : nowM; hint.setText("لو نمت " + fmt(start) + " (هتنام فعلاً " + fmt(start + fall) + ") اصحى في واحد من دي:");
            for (int cy = 3; cy <= 6; cy++) row(fmt(start + fall + cy * 90), cy); }
    }

    void row(String time, int cy) {
        double h = cy * 1.5; int col = cy >= 5 ? GRN : cy == 4 ? AMB : Color.parseColor("#F87171");
        LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL); r.setPadding(dp(16), dp(14), dp(16), dp(14)); r.setBackground(bg(CARD, 14));
        TextView t = tv(time, 22, TXT, true); r.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(tv(cy + " دورات • " + (h == (int) h ? String.valueOf((int) h) : String.valueOf(h)) + " ساعة" + (cy >= 5 ? "  ⭐" : cy == 3 ? "  (قليل)" : ""), 13, col, true)); res.addView(r, lp(8));
    }
}
