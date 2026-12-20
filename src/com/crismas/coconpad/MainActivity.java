package com.crismas.coconpad;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.InputType;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.ReplacementSpan;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.PopupWindow;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Date;
import java.util.Locale;
import java.util.Set;
import java.text.SimpleDateFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.function.Consumer;

public class MainActivity extends Activity {
    static final int REQ_OPEN = 1, REQ_SAVEAS = 2;
    static final int HL_CAP = 200000;

    static class Doc {
        String name = "Baru 1.txt"; String uri = null; String text = "";
        int selS = 0, selE = 0, scrollY = 0; boolean dirty = false;
        String lang = "Plain Text";
        ArrayList<String> undo = new ArrayList<String>();
        ArrayList<String> redo = new ArrayList<String>();
        ArrayList<Integer> undoSel = new ArrayList<Integer>();
        ArrayList<Integer> redoSel = new ArrayList<Integer>();
    }
    static class Theme {
        String name; int bg, fg, gutterBg, gutterFg, chrome, chrome2, border, menuBg, menuHl,
            tabOff, tabOn, accent, curLine, kw, str, com, num, type, tag, dim, seg, keyBg;
        Theme(String n,int...c){name=n;bg=c[0];fg=c[1];gutterBg=c[2];gutterFg=c[3];chrome=c[4];
            chrome2=c[5];border=c[6];menuBg=c[7];menuHl=c[8];tabOff=c[9];tabOn=c[10];accent=c[11];
            curLine=c[12];kw=c[13];str=c[14];com=c[15];num=c[16];type=c[17];tag=c[18];dim=c[19];
            seg=c[20];keyBg=c[21];}
    }
    // Warna tema Notepad++: Dark Mode (default) / Light default styler / Monokai
    static final Theme[] THEMES = {
        new Theme("Dark Mode",0xFF1E1E1E,0xFFD4D4D4,0xFF252526,0xFF858585,0xFF2D2D30,0xFF252526,
            0xFF3F3F46,0xFF2D2D30,0xFF3E3E42,0xFF2D2D30,0xFF1E1E1E,0xFFF28C28,0xFF2A2D2E,
            0xFF569CD6,0xFFCE9178,0xFF6A9955,0xFFB5CEA8,0xFF4EC9B0,0xFF9CDCFE,0xFFA8A8A8,0xFF252526,0xFF333337),
        new Theme("Light",0xFFFFFFFF,0xFF000000,0xFFF0F0F0,0xFF6E6E6E,0xFFF0F0F0,0xFFE4E4E4,
            0xFFB4B4B4,0xFFFFFFFF,0xFFCCE8FF,0xFFDCDCDC,0xFFFFFFFF,0xFFF28C28,0xFFE9E9F5,
            0xFF0000FF,0xFF808080,0xFF008000,0xFFFF8000,0xFF000000,0xFF800000,0xFF555555,0xFFFFFFFF,0xFFF7F7F7),
        new Theme("Monokai",0xFF272822,0xFFF8F8F2,0xFF2E2F28,0xFF90908A,0xFF34352E,0xFF2E2F28,
            0xFF4A4B42,0xFF34352E,0xFF49483E,0xFF34352E,0xFF272822,0xFFF28C28,0xFF34352E,
            0xFFF92672,0xFFE6DB74,0xFF75715E,0xFFAE81FF,0xFF66D9EF,0xFFF92672,0xFFB8B8AE,0xFF2E2F28,0xFF3A3B32)
    };
    static final String[] LANGS = {"Plain Text","Java","Kotlin","Python","JavaScript","TypeScript","HTML/XML","CSS","JSON","C/C++","PHP","SQL","Markdown","Shell"};
    static final Map<String,String> KW = new HashMap<String,String>();
    static {
        KW.put("Java","abstract assert boolean break byte case catch char class const continue default do double else enum extends final finally float for goto if implements import instanceof int interface long native new package private protected public return short static strictfp super switch synchronized this throw throws transient try void volatile while var record sealed permits true false null");
        KW.put("Kotlin","as break class continue do else false for fun if in interface is null object package return super this throw true try typealias typeof val var when while data sealed inner open private protected public internal abstract final enum override lateinit companion init constructor delegate by lazy suspend inline reified out");
        KW.put("Python","False None True and as assert async await break class continue def del elif else except finally for from global if import in is lambda nonlocal not or pass raise return try while with yield print len range str int float list dict set tuple bool self");
        KW.put("JavaScript","break case catch class const continue debugger default delete do else export extends false finally for function if import in instanceof new null return super switch this throw true try typeof var void while with yield let async await of static get set undefined NaN console");
        KW.put("TypeScript",KW.get("JavaScript")+" interface type enum namespace declare readonly private protected public abstract implements keyof infer string number boolean any unknown never");
        KW.put("C/C++","alignas alignof asm auto bool break case catch char char16_t char32_t class concept const consteval constexpr constinit continue co_await co_return co_yield decltype default delete do double dynamic_cast else enum explicit export extern false float for friend goto if inline int long mutable namespace new noexcept nullptr operator private protected public register reinterpret_cast requires return short signed sizeof static static_assert static_cast struct switch template this throw true try typedef typeid typename union unsigned using virtual void volatile wchar_t while include define ifdef endif pragma std");
        KW.put("PHP","abstract and array as break callable case catch class clone const continue declare default do echo else elseif empty enddeclare endfor endforeach endif endswitch endwhile extends final finally fn for foreach function global goto if implements include include_once instanceof insteadof interface isset list match namespace new or print private protected public require require_once return static switch throw trait try unset use var while xor yield true false null");
        KW.put("SQL","SELECT FROM WHERE INSERT INTO VALUES UPDATE SET DELETE CREATE TABLE DROP ALTER INDEX JOIN LEFT RIGHT INNER OUTER ON GROUP BY ORDER HAVING LIMIT OFFSET AS AND OR NOT NULL PRIMARY KEY FOREIGN REFERENCES DISTINCT UNION ALL CASE WHEN THEN ELSE END BETWEEN LIKE IN IS EXISTS COUNT SUM AVG MAX MIN");
        KW.put("CSS","important media import font-face keyframes root hover focus active before after first-child last-child nth-child");
        KW.put("Shell","if then else elif fi for while do done case esac function return echo exit local export source in set shift read printf test true false");
        KW.put("HTML/XML",""); KW.put("JSON","true false null"); KW.put("Markdown",""); KW.put("Plain Text","");
    }

    // ---- Settings (Preferences ala Notepad++ PC) ----
    int uiLang = 0;
    boolean rememberSession = true, openLastFile = false, confirmClose = true;
    int fontFamily = 0;
    boolean showLineNumbers = true, highlightCurLineOn = true, showIndentGuide = true;
    int tabWidth = 4; boolean tabAsSpaces = true, autoIndent = true, autoClose = true;
    boolean showWhitespace = false;
    boolean tabCloseBtn = true, tabMini = true, tabFloppy = true, confirmCloseAll = true;
    boolean autosaveSession = true; int autosaveIntervalMs = 500; boolean backupBak = false;
    String defaultLang = "Plain Text"; String encoding = "UTF-8"; boolean autoDetectLang = true;
    boolean showToolbar = true, showMenuBar = true, showStatusBar = true, showQuickKeys = true;
    boolean fontBold = false;
    static final String[] FONT_NAMES = {"Monospace (Sistem)","Sans-serif (Sistem)","Serif (Sistem)",
        "JetBrains Mono","Fira Code","Source Code Pro","IBM Plex Mono","Roboto Mono",
        "Space Mono","Ubuntu Mono"};
    static final String[] FONT_FILES = {null,null,null,"jetbrainsmono","firacode",
        "sourcecodepro","ibmplexmono","robotomono","spacemono","ubuntumono"};
    final HashMap<String,Typeface> fontCache = new HashMap<String,Typeface>();

    SharedPreferences prefs;
    ArrayList<Doc> docs = new ArrayList<Doc>();
    int cur = 0, untitled = 1;
    EditText editor; TextView gutter, foldGutter, titleText;
    FrameLayout rootFrame; LinearLayout mainCol, titleBar, menuBar, toolbar, quickKeys, statusBar, gutterBox;
    TextView[] statusSegs = new TextView[6];
    View prefsOverlay; boolean prefsOpen = false; String prefsCat = "Umum";
    ArrayList<Object> wsSpans = new ArrayList<Object>();
    int insStart = -1; String insText = "";
    LinearLayout tabBar, findBar;
    EditText findInput, replaceInput; TextView findCount; Button caseBtn;
    boolean caseSensitive = false, wrap = false, suppress = false;
    float fontSize = 15f; int themeIdx = 0;
    Handler handler = new Handler();
    ArrayList<Object> hlSpans = new ArrayList<Object>();
    Object curLineSpan = null;
    long lastSnap = 0; String snapText = "";
    HorizontalScrollView tabScroll;
    boolean scrollTabPending = false, sessionReady = false;
    String lastAutosave = "";
    final Object sessionLock = new Object();
    // Mindmap teks
    View mmOverlay; LinearLayout mmList; ScrollView mmScroll; TextView mmTitle;
    boolean mmOpen = false; int mmSel = 0; long mmLastTap = 0; int mmLastTapIdx = -1;
    ArrayList<MNode> mmRoots = new ArrayList<MNode>();
    ArrayList<MNode> mmVisible = new ArrayList<MNode>();
    java.util.HashSet<String> mmCollapsed = new java.util.HashSet<String>();
    String mmSearch = "";

    Theme th(){ return THEMES[themeIdx]; }
    Doc doc(){ return docs.get(cur); }
    int dp(int v){ return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        prefs = getSharedPreferences("coconpad", MODE_PRIVATE);
        loadSettings();
        buildUi();
        boolean restored = rememberSession && restoreSession();
        if(!restored) docs.add(newDoc());
        sessionReady = true;
        handleIntent(getIntent());
        if(!restored && openLastFile && docs.size()==1 && docs.get(0).text.isEmpty()){
            String rec = prefs.getString("recents", "");
            if(!rec.isEmpty()) openUri(Uri.parse(rec.split("\n")[0].split("\t",2)[0]), false);
        }
        showDoc(Math.min(cur, docs.size()-1));
        applyTheme();
        if(restored && docs.size() > 1) toast("Sesi dipulihkan: " + docs.size() + " tab");
    }
    @Override protected void onNewIntent(Intent i){ super.onNewIntent(i); handleIntent(i); }
    @Override protected void onPause(){ super.onPause(); saveSessionNow(); }
    @Override protected void onStop(){ super.onStop(); saveSessionNow(); }

    // ---------- Session autosave (ala Notepad++) ----------
    Runnable sessionRun = () -> writeSession();
    void scheduleSessionSave(){
        if(!sessionReady || !autosaveSession || !rememberSession) return;
        handler.removeCallbacks(sessionRun);
        handler.postDelayed(sessionRun, autosaveIntervalMs);
    }
    void saveSessionNow(){
        if(!sessionReady) return;
        handler.removeCallbacks(sessionRun);
        writeSession();
    }
    void writeSession(){
        if(docs.isEmpty()) return;
        if(!rememberSession){
            try{ new File(getFilesDir(), "session.json").delete(); }catch(Exception e){}
            return;
        }
        saveCurrent();
        final String payload;
        try{
            JSONObject rootJ = new JSONObject();
            rootJ.put("version", 2);
            rootJ.put("active", cur);
            rootJ.put("untitled", untitled);
            JSONArray arr = new JSONArray();
            for(Doc d : docs){
                JSONObject o = new JSONObject();
                o.put("name", d.name);
                if(d.uri != null) o.put("uri", d.uri);
                o.put("text", d.text == null ? "" : d.text);
                o.put("selS", d.selS); o.put("selE", d.selE);
                o.put("scrollY", d.scrollY);
                o.put("dirty", d.dirty);
                o.put("lang", d.lang);
                arr.put(o);
            }
            rootJ.put("docs", arr);
            payload = rootJ.toString();
        }catch(Exception e){ return; }
        final String stamp = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
        new Thread(() -> {
            synchronized(sessionLock){
                try{
                    File tmp = new File(getFilesDir(), "session.json.tmp");
                    File dst = new File(getFilesDir(), "session.json");
                    FileOutputStream out = new FileOutputStream(tmp);
                    out.write(payload.getBytes("UTF-8")); out.flush(); out.close();
                    if(!tmp.renameTo(dst)){
                        FileOutputStream out2 = new FileOutputStream(dst);
                        out2.write(payload.getBytes("UTF-8")); out2.flush(); out2.close();
                        tmp.delete();
                    }
                    runOnUiThread(() -> { lastAutosave = stamp; updateStatus(); });
                }catch(Exception e){}
            }
        }).start();
    }
    boolean restoreSession(){
        try{
            File f = new File(getFilesDir(), "session.json");
            if(!f.exists() || f.length() == 0) return false;
            FileInputStream in = new FileInputStream(f);
            byte[] buf = new byte[(int)f.length()];
            int off = 0, n;
            while(off < buf.length && (n = in.read(buf, off, buf.length-off)) > 0) off += n;
            in.close();
            JSONObject rootJ = new JSONObject(new String(buf, 0, off, "UTF-8"));
            JSONArray arr = rootJ.getJSONArray("docs");
            if(arr.length() == 0) return false;
            docs.clear();
            for(int i=0;i<arr.length();i++){
                JSONObject o = arr.getJSONObject(i);
                Doc d = new Doc();
                d.name = o.optString("name", "Baru " + (i+1) + ".txt");
                d.uri = o.has("uri") && !o.isNull("uri") ? o.optString("uri") : null;
                d.text = o.optString("text", "");
                d.selS = o.optInt("selS", 0); d.selE = o.optInt("selE", d.selS);
                d.scrollY = o.optInt("scrollY", 0);
                d.dirty = o.optBoolean("dirty", false);
                d.lang = o.optString("lang", "Plain Text");
                docs.add(d);
            }
            cur = Math.max(0, Math.min(rootJ.optInt("active", 0), docs.size()-1));
            untitled = Math.max(1, rootJ.optInt("untitled", docs.size()));
            return true;
        }catch(Exception e){
            docs.clear();
            return false;
        }
    }

    void handleIntent(Intent i){
        if(i == null) return;
        String a = i.getAction();
        if((Intent.ACTION_VIEW.equals(a) || Intent.ACTION_EDIT.equals(a)) && i.getData() != null){
            openUri(i.getData(), true);
        } else if(Intent.ACTION_SEND.equals(a) && i.getStringExtra(Intent.EXTRA_TEXT) != null){
            Doc d = newDoc(); d.name = L("Baru ","New ") + (++untitled) + ".txt";
            d.text = i.getStringExtra(Intent.EXTRA_TEXT); d.dirty = true;
            docs.add(d); showDoc(docs.size()-1); scheduleSessionSave();
        }
    }

    // ---------- Settings ----------
    String L(String id, String en){ return uiLang == 0 ? id : en; }
    Doc newDoc(){ Doc d = new Doc(); d.lang = defaultLang; return d; }
    String indentUnit(){
        if(!tabAsSpaces) return "\t";
        StringBuilder sb = new StringBuilder();
        for(int i=0;i<tabWidth;i++) sb.append(' ');
        return sb.toString();
    }
    void loadSettings(){
        fontSize = prefs.getFloat("fontSize", 15f);
        themeIdx = prefs.getInt("theme", 0);
        wrap = prefs.getBoolean("wrap", false);
        uiLang = prefs.getInt("uiLang", 0);
        rememberSession = prefs.getBoolean("rememberSession", true);
        openLastFile = prefs.getBoolean("openLastFile", false);
        confirmClose = prefs.getBoolean("confirmClose", true);
        fontFamily = prefs.getInt("fontFamily", 0);
        showLineNumbers = prefs.getBoolean("showLineNumbers", true);
        highlightCurLineOn = prefs.getBoolean("highlightCurLine", true);
        showIndentGuide = prefs.getBoolean("showIndentGuide", true);
        tabWidth = prefs.getInt("tabWidth", 4);
        tabAsSpaces = prefs.getBoolean("tabAsSpaces", true);
        autoIndent = prefs.getBoolean("autoIndent", true);
        autoClose = prefs.getBoolean("autoClose", true);
        showWhitespace = prefs.getBoolean("showWhitespace", false);
        tabCloseBtn = prefs.getBoolean("tabCloseBtn", true);
        tabMini = prefs.getBoolean("tabMini", true);
        tabFloppy = prefs.getBoolean("tabFloppy", true);
        confirmCloseAll = prefs.getBoolean("confirmCloseAll", true);
        autosaveSession = prefs.getBoolean("autosaveSession", true);
        autosaveIntervalMs = prefs.getInt("autosaveIntervalMs", 500);
        backupBak = prefs.getBoolean("backupBak", false);
        defaultLang = prefs.getString("defaultLang", "Plain Text");
        encoding = prefs.getString("encoding", "UTF-8");
        autoDetectLang = prefs.getBoolean("autoDetectLang", true);
        showToolbar = prefs.getBoolean("showToolbar", true);
        showMenuBar = prefs.getBoolean("showMenuBar", true);
        showStatusBar = prefs.getBoolean("showStatusBar", true);
        showQuickKeys = prefs.getBoolean("showQuickKeys", true);
        fontBold = prefs.getBoolean("fontBold", false);
    }
    void saveSettings(){
        prefs.edit()
            .putFloat("fontSize", fontSize).putInt("theme", themeIdx).putBoolean("wrap", wrap)
            .putInt("uiLang", uiLang).putBoolean("rememberSession", rememberSession)
            .putBoolean("openLastFile", openLastFile).putBoolean("confirmClose", confirmClose)
            .putInt("fontFamily", fontFamily).putBoolean("showLineNumbers", showLineNumbers)
            .putBoolean("highlightCurLine", highlightCurLineOn)
            .putBoolean("showIndentGuide", showIndentGuide).putInt("tabWidth", tabWidth)
            .putBoolean("tabAsSpaces", tabAsSpaces).putBoolean("autoIndent", autoIndent)
            .putBoolean("autoClose", autoClose).putBoolean("showWhitespace", showWhitespace)
            .putBoolean("tabCloseBtn", tabCloseBtn).putBoolean("tabMini", tabMini)
            .putBoolean("tabFloppy", tabFloppy).putBoolean("confirmCloseAll", confirmCloseAll)
            .putBoolean("autosaveSession", autosaveSession)
            .putInt("autosaveIntervalMs", autosaveIntervalMs).putBoolean("backupBak", backupBak)
            .putString("defaultLang", defaultLang).putString("encoding", encoding)
            .putBoolean("autoDetectLang", autoDetectLang).putBoolean("showToolbar", showToolbar)
            .putBoolean("showMenuBar", showMenuBar).putBoolean("showStatusBar", showStatusBar)
            .putBoolean("showQuickKeys", showQuickKeys).putBoolean("fontBold", fontBold).apply();
    }
    Typeface typefaceFor(int idx, boolean bold){
        if(idx < 0 || idx >= FONT_FILES.length) idx = 0;
        String file = FONT_FILES[idx];
        if(file == null){
            Typeface base = idx == 1 ? Typeface.SANS_SERIF
                : idx == 2 ? Typeface.SERIF : Typeface.MONOSPACE;
            return bold ? Typeface.create(base, Typeface.BOLD) : base;
        }
        String key = file + (bold ? "-bold" : "-regular");
        Typeface tf = fontCache.get(key);
        if(tf == null){
            try{ tf = Typeface.createFromAsset(getAssets(), "fonts/" + key + ".ttf"); }
            catch(Exception e){ tf = Typeface.MONOSPACE; }
            fontCache.put(key, tf);
        }
        return tf;
    }
    Typeface editorTypeface(){ return typefaceFor(fontFamily, fontBold); }
    void applySettings(){
        saveSettings();
        if(menuBar != null) menuBar.setVisibility(showMenuBar ? View.VISIBLE : View.GONE);
        if(toolbar != null) toolbar.setVisibility(showToolbar ? View.VISIBLE : View.GONE);
        if(statusBar != null) statusBar.setVisibility(showStatusBar ? View.VISIBLE : View.GONE);
        if(quickKeys != null) quickKeys.setVisibility(showQuickKeys ? View.VISIBLE : View.GONE);
        if(gutterBox != null) gutterBox.setVisibility(showLineNumbers ? View.VISIBLE : View.GONE);
        if(editor != null){
            editor.setTypeface(editorTypeface());
            editor.setHorizontallyScrolling(!wrap);
        }
        if(gutter != null){ gutter.setTypeface(editorTypeface()); foldGutter.setTypeface(editorTypeface()); }
        if(quickKeys != null) applyFontRecursive(quickKeys);
        if(mmOpen) renderMindmap();
        applyTheme();
        updateGutter(); updateStatus(); scheduleHighlight();
        if(!rememberSession) writeSession();
        else scheduleSessionSave();
    }
    void applyFontRecursive(View v){
        if(v instanceof Button) ((Button)v).setTypeface(editorTypeface());
        if(v instanceof ViewGroup){
            ViewGroup g = (ViewGroup)v;
            for(int i=0;i<g.getChildCount();i++) applyFontRecursive(g.getChildAt(i));
        }
    }
    void rebuildUiPreserving(){
        saveCurrent();
        boolean wasPrefs = prefsOpen; String cat = prefsCat;
        buildUi();
        showDoc(cur);
        applyTheme();
        if(wasPrefs) showPreferences(cat);
    }

    GradientDrawable bgd(int fill, int border){
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill); g.setCornerRadius(0);
        if(border != 0) g.setStroke(Math.max(1, dp(1)), border);
        return g;
    }
    TextView mkLabel(String s, float size, int color, boolean bold){
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(color); if(bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }
    Button mkBtn(String label, View.OnClickListener l){
        Button btn = new Button(this); btn.setText(label); btn.setAllCaps(false);
        btn.setTextSize(13); btn.setMinHeight(dp(34)); btn.setMinWidth(dp(34));
        btn.setPadding(dp(8),0,dp(8),0); btn.setOnClickListener(l);
        btn.setBackground(bgd(th().keyBg, th().border));
        btn.setTextColor(th().fg);
        return btn;
    }

    // Ikon toolbar kecil digambar Canvas (flat, ala toolbar Notepad++)
    class IconView extends View {
        String kind; int color;
        IconView(String k, int c){ super(MainActivity.this); kind = k; color = c; }
        @Override protected void onDraw(Canvas cv){
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(color); p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1.4f, getWidth()/16f));
            float w = getWidth(), h = getHeight(), cx = w/2f, cy = h/2f, u = w/34f;
            RectF r;
            switch(kind){
                case "new": case "close":
                    cv.drawRect(cx-10*u, cy-14*u, cx+10*u, cy+14*u, p);
                    if(kind.equals("new")){
                        cv.drawLine(cx, cy-6*u, cx, cy+6*u, p);
                        cv.drawLine(cx-6*u, cy, cx+6*u, cy, p);
                    } else {
                        cv.drawLine(cx-5*u, cy-5*u, cx+5*u, cy+5*u, p);
                        cv.drawLine(cx+5*u, cy-5*u, cx-5*u, cy+5*u, p);
                    } break;
                case "open":
                    android.graphics.Path path = new android.graphics.Path();
                    path.moveTo(cx-15*u, cy+11*u); path.lineTo(cx-15*u, cy-8*u);
                    path.lineTo(cx-6*u, cy-8*u); path.lineTo(cx-2*u, cy-3*u);
                    path.lineTo(cx+15*u, cy-3*u); path.lineTo(cx+15*u, cy+11*u);
                    path.close(); cv.drawPath(path, p); break;
                case "save": case "floppy":
                    p.setStyle(Paint.Style.FILL);
                    cv.drawRect(cx-12*u, cy-14*u, cx+12*u, cy+14*u, p);
                    p.setColor(th().chrome);
                    cv.drawRect(cx-6*u, cy-14*u, cx+6*u, cy-5*u, p);
                    cv.drawRect(cx-7*u, cy+3*u, cx+7*u, cy+14*u, p);
                    break;
                case "saveall":
                    cv.drawRect(cx-15*u, cy-10*u, cx+5*u, cy+14*u, p);
                    p.setColor(th().chrome); p.setStyle(Paint.Style.FILL);
                    cv.drawRect(cx-5*u, cy-14*u, cx+15*u, cy+10*u, p);
                    p.setColor(color); p.setStyle(Paint.Style.STROKE);
                    cv.drawRect(cx-5*u, cy-14*u, cx+15*u, cy+10*u, p);
                    cv.drawRect(cx, cy-14*u, cx+10*u, cy-6*u, p); break;
                case "cut":
                    cv.drawCircle(cx-9*u, cy+8*u, 5*u, p);
                    cv.drawCircle(cx+9*u, cy+8*u, 5*u, p);
                    cv.drawLine(cx-8*u, cy+4*u, cx+11*u, cy-14*u, p);
                    cv.drawLine(cx+8*u, cy+4*u, cx-11*u, cy-14*u, p); break;
                case "copy":
                    cv.drawRect(cx-13*u, cy-7*u, cx+3*u, cy+14*u, p);
                    p.setColor(th().chrome); p.setStyle(Paint.Style.FILL);
                    cv.drawRect(cx-3*u, cy-14*u, cx+13*u, cy+7*u, p);
                    p.setColor(color); p.setStyle(Paint.Style.STROKE);
                    cv.drawRect(cx-3*u, cy-14*u, cx+13*u, cy+7*u, p); break;
                case "paste":
                    cv.drawRect(cx-11*u, cy-11*u, cx+11*u, cy+15*u, p);
                    cv.drawRect(cx-5*u, cy-15*u, cx+5*u, cy-8*u, p);
                    for(int i=0;i<3;i++)
                        cv.drawLine(cx-6*u, cy-2*u+i*6*u, cx+6*u, cy-2*u+i*6*u, p);
                    break;
                case "undo": case "redo": {
                    r = new RectF(cx-12*u, cy-12*u, cx+12*u, cy+12*u);
                    if(kind.equals("undo")){
                        cv.drawArc(r, 90, 230, false, p);
                        android.graphics.Path a = new android.graphics.Path();
                        a.moveTo(cx-16*u, cy-3*u); a.lineTo(cx-5*u, cy-3*u);
                        a.lineTo(cx-11*u, cy+6*u); a.close();
                        p.setStyle(Paint.Style.FILL); cv.drawPath(a, p);
                    } else {
                        cv.drawArc(r, 220, 230, false, p);
                        android.graphics.Path a = new android.graphics.Path();
                        a.moveTo(cx+16*u, cy-3*u); a.lineTo(cx+5*u, cy-3*u);
                        a.lineTo(cx+11*u, cy+6*u); a.close();
                        p.setStyle(Paint.Style.FILL); cv.drawPath(a, p);
                    } break; }
                case "find": case "replace": case "zoomin":
                    cv.drawCircle(cx-4*u, cy-4*u, 10*u, p);
                    cv.drawLine(cx+3*u, cy+3*u, cx+14*u, cy+14*u, p);
                    if(kind.equals("zoomin")){
                        cv.drawLine(cx-4*u, cy-9*u, cx-4*u, cy+1*u, p);
                        cv.drawLine(cx-9*u, cy-4*u, cx+1*u, cy-4*u, p);
                    }
                    if(kind.equals("replace")){
                        cv.drawLine(cx-2*u, cy+13*u, cx+12*u, cy+13*u, p);
                        cv.drawLine(cx+12*u, cy+13*u, cx+7*u, cy+9*u, p);
                        cv.drawLine(cx+12*u, cy+13*u, cx+7*u, cy+17*u, p);
                    } break;
                case "wrap":
                    cv.drawLine(cx-14*u, cy-10*u, cx+12*u, cy-10*u, p);
                    cv.drawLine(cx-14*u, cy-1*u, cx+12*u, cy-1*u, p);
                    cv.drawLine(cx+12*u, cy-1*u, cx+12*u, cy+8*u, p);
                    cv.drawLine(cx+12*u, cy+8*u, cx+2*u, cy+8*u, p);
                    cv.drawLine(cx+2*u, cy+8*u, cx+6*u, cy+4*u, p);
                    cv.drawLine(cx+2*u, cy+8*u, cx+6*u, cy+12*u, p);
                    cv.drawLine(cx-14*u, cy+13*u, cx+2*u, cy+13*u, p); break;
                default:
                    cv.drawRect(cx-10*u, cy-10*u, cx+10*u, cy+10*u, p);
            }
        }
    }
    class EditorView extends EditText {
        EditorView(){ super(MainActivity.this); }
        @Override protected void onDraw(Canvas cv){
            if(showIndentGuide && getLayout() != null){
                Paint p = new Paint();
                p.setColor(th().border); p.setStrokeWidth(1f);
                p.setPathEffect(new DashPathEffect(new float[]{3f,4f}, 0));
                float cw = getPaint().measureText(" ");
                float unit = cw * tabWidth;
                int first = getLayout().getLineForVertical(getScrollY());
                int last = getLayout().getLineForVertical(getScrollY() + getHeight());
                int maxLevel = 0;
                CharSequence t = getText();
                for(int ln = first; ln <= last && ln < getLayout().getLineCount(); ln++){
                    int st = getLayout().getLineStart(ln);
                    int ind = 0;
                    while(st + ind < t.length() && t.charAt(st+ind) == ' ') ind++;
                    maxLevel = Math.max(maxLevel, ind / Math.max(1, tabWidth));
                }
                for(int lv = 1; lv <= Math.min(maxLevel, 12); lv++){
                    float x = getPaddingLeft() + lv * unit - getScrollX();
                    cv.drawLine(x, getScrollY(), x, getScrollY() + getHeight(), p);
                }
            }
            super.onDraw(cv);
        }
    }
    static class WhitespaceSpan extends ReplacementSpan {
        int color; boolean tab;
        WhitespaceSpan(int c, boolean t){ color = c; tab = t; }
        @Override public int getSize(Paint p, CharSequence t, int s, int e, Paint.FontMetricsInt fm){
            return (int)Math.ceil(p.measureText(t, s, e));
        }
        @Override public void draw(Canvas cv, CharSequence t, int s, int e, float x, int top,
                int y, int bottom, Paint p){
            float w = p.measureText(t, s, e);
            Paint q = new Paint(p); q.setColor(color); q.setStrokeWidth(1.6f);
            float mid = (top + bottom) / 2f;
            if(tab){
                cv.drawLine(x+2, mid, x+w-2, mid, q);
                cv.drawLine(x+w-2, mid, x+w-6, mid-3, q);
                cv.drawLine(x+w-2, mid, x+w-6, mid+3, q);
            } else {
                q.setStyle(Paint.Style.FILL);
                cv.drawCircle(x + w/2f, mid, 1.8f, q);
            }
        }
    }

    void buildUi(){
        Theme t = th();
        rootFrame = new FrameLayout(this);
        mainCol = new LinearLayout(this); mainCol.setOrientation(LinearLayout.VERTICAL);
        mainCol.setBackgroundColor(t.chrome);
        // Title bar: namafile - Notepad--
        titleBar = new LinearLayout(this); titleBar.setOrientation(LinearLayout.HORIZONTAL);
        titleBar.setGravity(Gravity.CENTER_VERTICAL);
        titleBar.setBackgroundColor(t.chrome);
        titleBar.setPadding(dp(6),0,dp(2),0);
        IconView logo = new IconView("floppy", 0xFF6A9955);
        titleBar.addView(logo, new LinearLayout.LayoutParams(dp(20), dp(20)));
        titleText = mkLabel("Notepad--", 13, t.fg, false);
        titleText.setPadding(dp(6),0,0,0); titleText.setSingleLine(true);
        titleText.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titleBar.addView(titleText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView burger = mkLabel("☰", 16, t.fg, false);
        burger.setGravity(Gravity.CENTER); burger.setMinWidth(dp(38)); burger.setMinHeight(dp(32));
        burger.setOnClickListener(v -> showDropdown(v, settingsMenuItems()));
        titleBar.addView(burger);
        mainCol.addView(titleBar, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(32)));
        // Menu bar klasik
        menuBar = new LinearLayout(this); menuBar.setOrientation(LinearLayout.HORIZONTAL);
        menuBar.setBackgroundColor(t.chrome); menuBar.setPadding(dp(2),0,dp(2),0);
        String[] menus = {"File","Edit",L("Cari","Search"),L("Lihat","View"),L("Bahasa","Language"),
            L("Pengaturan","Settings"),"?"};
        for(int i=0;i<menus.length;i++){
            final int mi = i;
            TextView m = mkLabel(menus[i], 13, t.fg, false);
            m.setPadding(dp(9),dp(5),dp(9),dp(5)); m.setSingleLine(true);
            m.setOnClickListener(v -> showDropdown(v, menuItemsFor(mi)));
            menuBar.addView(m);
        }
        menuBar.setVisibility(showMenuBar ? View.VISIBLE : View.GONE);
        mainCol.addView(menuBar);
        // Toolbar ikon kecil + separator grup
        toolbar = new LinearLayout(this); toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setBackgroundColor(t.chrome);
        HorizontalScrollView tsv = new HorizontalScrollView(this);
        tsv.setHorizontalScrollBarEnabled(false);
        LinearLayout trow = new LinearLayout(this); trow.setOrientation(LinearLayout.HORIZONTAL);
        trow.setGravity(Gravity.CENTER_VERTICAL); trow.setPadding(dp(2),dp(2),dp(2),dp(2));
        Object[][] tools = {
            {"new",(Runnable)() -> newTab()},{"open",(Runnable)() -> openPicker()},
            {"save",(Runnable)() -> save(false)},{"saveall",(Runnable)() -> saveAll()},
            {"close",(Runnable)() -> closeTab(cur)}, null,
            {"cut",(Runnable)() -> clipCut()},{"copy",(Runnable)() -> clipCopy()},
            {"paste",(Runnable)() -> clipPaste()}, null,
            {"undo",(Runnable)() -> undo()},{"redo",(Runnable)() -> redo()}, null,
            {"find",(Runnable)() -> toggleFind()},{"replace",(Runnable)() -> toggleFind()}, null,
            {"zoomin",(Runnable)() -> { fontSize = Math.min(32f, fontSize+1f); applySettings(); }},
            {"wrap",(Runnable)() -> { wrap = !wrap; applySettings();
                toast("Word Wrap " + (wrap?"ON":"OFF")); }},
        };
        for(Object[] tool : tools){
            if(tool == null){
                View sep = new View(this); sep.setBackgroundColor(t.border);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(1), dp(24));
                lp.setMargins(dp(4),0,dp(4),0); trow.addView(sep, lp);
            } else {
                IconView iv = new IconView((String)tool[0], t.fg);
                final Runnable act = (Runnable)tool[1];
                iv.setOnClickListener(v -> act.run());
                iv.setPadding(dp(3),dp(3),dp(3),dp(3));
                trow.addView(iv, new LinearLayout.LayoutParams(dp(34), dp(34)));
            }
        }
        tsv.addView(trow);
        toolbar.addView(tsv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        toolbar.setVisibility(showToolbar ? View.VISIBLE : View.GONE);
        mainCol.addView(toolbar);
        // Tab strip kotak, bisa digeser
        tabScroll = new HorizontalScrollView(this);
        tabScroll.setHorizontalScrollBarEnabled(false);
        tabScroll.setHorizontalFadingEdgeEnabled(true);
        tabScroll.setFadingEdgeLength(dp(28));
        tabScroll.setBackgroundColor(t.chrome2);
        tabBar = new LinearLayout(this); tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setGravity(Gravity.BOTTOM);
        tabScroll.addView(tabBar);
        mainCol.addView(tabScroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(tabMini ? 34 : 44)));
        // Find bar strip klasik
        findBar = new LinearLayout(this); findBar.setOrientation(LinearLayout.VERTICAL);
        findBar.setVisibility(View.GONE); findBar.setPadding(dp(6),dp(4),dp(6),dp(4));
        findBar.setBackgroundColor(t.chrome);
        LinearLayout r1 = new LinearLayout(this); r1.setOrientation(LinearLayout.HORIZONTAL);
        r1.setGravity(Gravity.CENTER_VERTICAL);
        r1.addView(mkLabel("Find:", 13, t.fg, false));
        findInput = new EditText(this); findInput.setHint(L("Cari…","Search…"));
        findInput.setSingleLine(true); findInput.setTextSize(14);
        findInput.setBackground(bgd(t.bg, t.border)); findInput.setTextColor(t.fg);
        LinearLayout.LayoutParams fi = new LinearLayout.LayoutParams(0, dp(36), 1f);
        fi.setMargins(dp(6),0,dp(6),0); r1.addView(findInput, fi);
        r1.addView(mkBtn("Find Next", v -> findStep(1)));
        Button cnt = mkBtn("Count", v -> { updateFindCount(); toast(findCount.getText().toString()); });
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cl.setMargins(dp(4),0,0,0); r1.addView(cnt, cl);
        findBar.addView(r1);
        LinearLayout r2 = new LinearLayout(this); r2.setOrientation(LinearLayout.HORIZONTAL);
        r2.setGravity(Gravity.CENTER_VERTICAL); r2.setPadding(0,dp(4),0,0);
        r2.addView(mkLabel("Replace:", 13, t.fg, false));
        replaceInput = new EditText(this); replaceInput.setHint(L("Ganti dengan…","Replace with…"));
        replaceInput.setSingleLine(true); replaceInput.setTextSize(14);
        replaceInput.setBackground(bgd(t.bg, t.border)); replaceInput.setTextColor(t.fg);
        LinearLayout.LayoutParams ri = new LinearLayout.LayoutParams(0, dp(36), 1f);
        ri.setMargins(dp(6),0,dp(6),0); r2.addView(replaceInput, ri);
        r2.addView(mkBtn(L("Ganti","Replace"), v -> replaceOne()));
        Button all = mkBtn(L("Ganti Semua","Replace All"), v -> replaceAll());
        LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        al.setMargins(dp(4),0,0,0); r2.addView(all, al);
        findBar.addView(r2);
        LinearLayout r3 = new LinearLayout(this); r3.setOrientation(LinearLayout.HORIZONTAL);
        r3.setGravity(Gravity.CENTER_VERTICAL); r3.setPadding(0,dp(2),0,0);
        caseBtn = mkBtn("Aa", v -> { caseSensitive = !caseSensitive; updateFindCount();
            toast(caseSensitive ? "Case sensitive: ON" : "Case sensitive: OFF"); });
        r3.addView(caseBtn);
        Button prev = mkBtn("▲", v -> findStep(-1));
        LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pl.setMargins(dp(4),0,dp(4),0); r3.addView(prev, pl);
        r3.addView(mkBtn("▼", v -> findStep(1)));
        findCount = mkLabel("", 12, t.dim, false); findCount.setPadding(dp(8),0,dp(8),0);
        r3.addView(findCount);
        View sp = new View(this);
        r3.addView(sp, new LinearLayout.LayoutParams(0, 1, 1f));
        r3.addView(mkBtn("✕", v -> findBar.setVisibility(View.GONE)));
        findBar.addView(r3);
        findInput.addTextChangedListener(new SimpleWatcher(){
            public void afterTextChanged(Editable e){ updateFindCount(); }});
        mainCol.addView(findBar);
        // Editor + gutter + fold margin
        LinearLayout edRow = new LinearLayout(this); edRow.setOrientation(LinearLayout.HORIZONTAL);
        edRow.setBackgroundColor(t.bg);
        gutterBox = new LinearLayout(this); gutterBox.setOrientation(LinearLayout.HORIZONTAL);
        gutterBox.setBackgroundColor(t.gutterBg);
        gutter = new TextView(this);
        gutter.setTypeface(editorTypeface()); gutter.setGravity(Gravity.RIGHT | Gravity.TOP);
        gutter.setPadding(dp(6),dp(8),dp(4),dp(8)); gutter.setText("1");
        gutterBox.addView(gutter, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        foldGutter = new TextView(this);
        foldGutter.setTypeface(editorTypeface()); foldGutter.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.TOP);
        foldGutter.setPadding(dp(1),dp(8),dp(3),dp(8)); foldGutter.setText("");
        gutterBox.addView(foldGutter, new LinearLayout.LayoutParams(dp(18), ViewGroup.LayoutParams.MATCH_PARENT));
        gutterBox.setVisibility(showLineNumbers ? View.VISIBLE : View.GONE);
        edRow.addView(gutterBox, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        editor = new EditorView();
        editor.setTypeface(editorTypeface());
        editor.setGravity(Gravity.TOP | Gravity.LEFT);
        editor.setPadding(dp(8),dp(8),dp(8),dp(8));
        editor.setBackgroundColor(Color.TRANSPARENT);
        editor.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
            | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        editor.setHorizontallyScrolling(!wrap);
        edRow.addView(editor, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        mainCol.addView(edRow, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        // Quick-keys key caps kotak flat
        quickKeys = new LinearLayout(this); quickKeys.setOrientation(LinearLayout.HORIZONTAL);
        quickKeys.setBackgroundColor(t.chrome); quickKeys.setPadding(dp(2),dp(3),dp(2),dp(3));
        HorizontalScrollView qsv = new HorizontalScrollView(this);
        qsv.setHorizontalScrollBarEnabled(false);
        LinearLayout qrow = new LinearLayout(this); qrow.setOrientation(LinearLayout.HORIZONTAL);
        String[] keys = {"Tab","{","}","(",")","[","]",";","=","\"","'","<-","->","Del"};
        for(final String k : keys){
            Button b = mkBtn(k, v -> quickKey(k));
            b.setTextSize(13); b.setMinWidth(dp(42));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(38));
            lp.setMargins(dp(2),0,dp(2),0); qrow.addView(b, lp);
        }
        qsv.addView(qrow);
        quickKeys.addView(qsv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        quickKeys.setVisibility(showQuickKeys ? View.VISIBLE : View.GONE);
        mainCol.addView(quickKeys);
        // Status bar tersegmentasi
        statusBar = new LinearLayout(this); statusBar.setOrientation(LinearLayout.HORIZONTAL);
        statusBar.setBackgroundColor(t.chrome); statusBar.setPadding(dp(3),dp(3),dp(3),dp(3));
        float[] weights = {1.15f, 1.35f, 0.8f, 0.7f, 1.05f, 0.42f};
        for(int i=0;i<6;i++){
            statusSegs[i] = mkLabel("", 11, t.fg, false);
            statusSegs[i].setSingleLine(true);
            statusSegs[i].setEllipsize(android.text.TextUtils.TruncateAt.END);
            statusSegs[i].setPadding(dp(6),dp(3),dp(6),dp(3));
            statusSegs[i].setBackground(bgd(t.seg, t.border));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, weights[i]);
            if(i > 0) lp.setMargins(dp(3),0,0,0);
            statusBar.addView(statusSegs[i], lp);
        }
        statusBar.setVisibility(showStatusBar ? View.VISIBLE : View.GONE);
        mainCol.addView(statusBar);
        rootFrame.addView(mainCol, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        prefsOverlay = null; prefsOpen = false;
        setContentView(rootFrame);

        editor.addTextChangedListener(new TextWatcher(){
            String before = "";
            public void beforeTextChanged(CharSequence s,int st,int c,int a){ before = s.toString(); }
            public void onTextChanged(CharSequence s,int st,int b,int c){
                insStart = st; insText = c > 0 ? s.subSequence(st, st+c).toString() : "";
            }
            public void afterTextChanged(Editable e){
                if(suppress) return;
                Doc d = doc(); d.dirty = true;
                long now = System.currentTimeMillis();
                String nowText = e.toString();
                if(now - lastSnap > 900 && !before.equals(nowText)){
                    pushUndo(d, before, editor.getSelectionStart());
                    lastSnap = now;
                }
                int sel = editor.getSelectionStart();
                // auto-tutup kurung/kutip
                if(autoClose && insText.length() == 1 && sel == insStart + 1
                        && nowText.length() == before.length() + 1){
                    char c = insText.charAt(0);
                    String close = c=='(' ? ")" : c=='{' ? "}" : c=='[' ? "]"
                        : (c=='"' || c=='\'') ? String.valueOf(c) : null;
                    boolean quoteOk = close == null || (c!='\"' && c!='\'')
                        || insStart == 0 || !Character.isLetterOrDigit(nowText.charAt(insStart-1));
                    if(close != null && quoteOk
                            && (sel >= nowText.length() || nowText.charAt(sel) != close.charAt(0))){
                        suppress = true; e.insert(sel, close); suppress = false;
                        editor.setSelection(sel);
                    }
                }
                nowText = e.toString(); sel = editor.getSelectionStart();
                // auto-indent setelah Enter
                if(autoIndent && sel > 0 && sel <= nowText.length()
                        && nowText.charAt(sel-1) == '\n'
                        && nowText.length() == before.length() + 1){
                    int lineStart = nowText.lastIndexOf('\n', sel-2) + 1;
                    String prev = nowText.substring(lineStart, sel-1);
                    StringBuilder ind = new StringBuilder();
                    for(int k=0;k<prev.length() && (prev.charAt(k)==' '||prev.charAt(k)=='\t');k++)
                        ind.append(prev.charAt(k));
                    String tr = prev.trim();
                    if(tr.endsWith("{") || tr.endsWith(":") || tr.endsWith("("))
                        ind.append(indentUnit());
                    if(ind.length() > 0){
                        suppress = true; e.insert(sel, ind.toString()); suppress = false;
                    }
                }
                updateGutter(); updateStatus(); rebuildTabs();
                scheduleHighlight(); scheduleSessionSave();
            }
        });
        editor.setOnScrollChangeListener((v, x, y, ox, oy) -> {
            gutter.scrollTo(0, y); foldGutter.scrollTo(0, y);
        });
        editor.setOnClickListener(v -> { updateStatus(); highlightCurLine(); });
        editor.setOnKeyListener((v, code, ev) -> {
            if(code == KeyEvent.KEYCODE_TAB && ev.getAction() == KeyEvent.ACTION_DOWN){
                indentSelection(); return true;
            }
            handler.postDelayed(() -> { updateStatus(); highlightCurLine(); }, 30);
            return false;
        });
    }
    void quickKey(String k){
        editor.requestFocus();
        int s = editor.getSelectionStart(), e = editor.getSelectionEnd();
        if(k.equals("Tab")){ indentSelection(); return; }
        if(k.equals("Del")){
            if(s != e) editor.getText().delete(s, e);
            else if(s > 0) editor.getText().delete(s-1, s);
            return;
        }
        if(k.equals("<-")){ editor.setSelection(Math.max(0, s-1)); updateStatus(); return; }
        if(k.equals("->")){
            editor.setSelection(Math.min(editor.getText().length(), e+1));
            updateStatus(); return;
        }
        editor.getText().replace(s, e, k);
    }
    void clipCopy(){
        int s = editor.getSelectionStart(), e = editor.getSelectionEnd();
        if(s == e){ toast(L("Tidak ada teks terpilih","Nothing selected")); return; }
        ClipboardManager cm = (ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("Notepad--",
            editor.getText().toString().substring(s, e)));
    }
    void clipCut(){
        int s = editor.getSelectionStart(), e = editor.getSelectionEnd();
        if(s == e) return;
        clipCopy();
        pushUndo(doc(), editor.getText().toString(), s);
        editor.getText().delete(s, e);
    }
    void clipPaste(){
        ClipboardManager cm = (ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);
        if(cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0){
            CharSequence txt = cm.getPrimaryClip().getItemAt(0).coerceToText(this);
            if(txt != null){
                int s = editor.getSelectionStart(), e = editor.getSelectionEnd();
                editor.getText().replace(s, e, txt);
            }
        }
    }
    abstract static class SimpleWatcher implements TextWatcher{
        public void beforeTextChanged(CharSequence s,int a,int b,int c){}
        public void onTextChanged(CharSequence s,int a,int b,int c){}
    }

    void toast(String s){ Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    void applyTheme(){
        Theme t = th();
        mainCol.setBackgroundColor(t.chrome);
        titleBar.setBackgroundColor(t.chrome); titleText.setTextColor(t.fg);
        menuBar.setBackgroundColor(t.chrome);
        for(int i=0;i<menuBar.getChildCount();i++)
            ((TextView)menuBar.getChildAt(i)).setTextColor(t.fg);
        toolbar.setBackgroundColor(t.chrome);
        tabScroll.setBackgroundColor(t.chrome2);
        editor.setTextColor(t.fg); editor.setTextSize(fontSize);
        editor.setHighlightColor((t.kw & 0x00FFFFFF) | 0x55000000);
        gutterBox.setBackgroundColor(t.gutterBg);
        gutter.setBackgroundColor(t.gutterBg); gutter.setTextColor(t.gutterFg);
        gutter.setTextSize(fontSize);
        foldGutter.setBackgroundColor(t.gutterBg); foldGutter.setTextColor(t.gutterFg);
        foldGutter.setTextSize(fontSize);
        findBar.setBackgroundColor(t.chrome);
        findInput.setTextColor(t.fg); replaceInput.setTextColor(t.fg);
        findInput.setHintTextColor(t.dim); replaceInput.setHintTextColor(t.dim);
        findInput.setBackground(bgd(t.bg, t.border));
        replaceInput.setBackground(bgd(t.bg, t.border));
        findCount.setTextColor(t.dim);
        quickKeys.setBackgroundColor(t.chrome);
        statusBar.setBackgroundColor(t.chrome);
        for(TextView seg : statusSegs){
            seg.setTextColor(t.fg); seg.setBackground(bgd(t.seg, t.border));
        }
        colorChrome(mainCol, t);
        rebuildTabs(); scheduleHighlight(); updateStatus();
        saveSettings();
    }
    void colorChrome(View v, Theme t){
        if(v instanceof Button){
            ((Button)v).setTextColor(t.fg);
            ((Button)v).setBackground(bgd(t.keyBg, t.border));
        } else if(v instanceof IconView){
            if(!((IconView)v).kind.equals("floppy")) ((IconView)v).color = t.fg;
            v.invalidate();
        }
        if(v instanceof ViewGroup){
            ViewGroup g = (ViewGroup)v;
            for(int i=0;i<g.getChildCount();i++) colorChrome(g.getChildAt(i), t);
        }
    }

    // ---------- Tabs / docs ----------
    void saveCurrent(){
        if(docs.isEmpty()) return;
        Doc d = doc();
        d.text = editor.getText().toString();
        d.selS = editor.getSelectionStart(); d.selE = editor.getSelectionEnd();
        d.scrollY = editor.getScrollY();
    }
    void showDoc(int idx){
        if(idx < 0 || idx >= docs.size()) return;
        if(!docs.isEmpty() && editor.getText() != null && cur != idx) saveCurrent();
        cur = idx; scrollTabPending = true; Doc d = doc();
        suppress = true;
        editor.setText(d.text);
        suppress = false;
        int s = Math.min(d.selS, d.text.length()), e = Math.min(d.selE, d.text.length());
        try{ editor.setSelection(s, e); }catch(Exception ex){}
        editor.post(() -> editor.scrollTo(editor.getScrollX(), d.scrollY));
        rebuildTabs(); updateGutter(); updateStatus(); scheduleHighlight(); highlightCurLine();
        scheduleSessionSave();
    }
    void rebuildTabs(){
        tabBar.removeAllViews(); Theme t = th();
        int tabH = tabMini ? 34 : 44;
        LinearLayout.LayoutParams stripLp = (LinearLayout.LayoutParams)tabScroll.getLayoutParams();
        if(stripLp != null){ stripLp.height = dp(tabH); tabScroll.setLayoutParams(stripLp); }
        for(int i=0;i<docs.size();i++){
            final int idx = i; Doc d = docs.get(i);
            LinearLayout tab = new LinearLayout(this); tab.setOrientation(LinearLayout.VERTICAL);
            tab.setBackground(bgd(i==cur ? t.tabOn : t.tabOff, t.border));
            View topLine = new View(this);
            topLine.setBackgroundColor(i==cur ? t.accent : Color.TRANSPARENT);
            tab.addView(topLine, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(3)));
            LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(7),0,dp(1),0);
            if(tabFloppy){
                IconView fl = new IconView("floppy", d.dirty ? 0xFFF44747 : 0xFF6A9955);
                LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(dp(15), dp(15));
                flp.setMargins(0,0,dp(5),0); row.addView(fl, flp);
            }
            TextView label = new TextView(this);
            label.setText((!tabFloppy && d.dirty ? "● " : "") + d.name);
            label.setTextColor(i==cur ? t.fg : t.dim); label.setTextSize(tabMini ? 12 : 13);
            label.setSingleLine(true);
            label.setEllipsize(android.text.TextUtils.TruncateAt.END);
            label.setMaxWidth(dp(120));
            row.addView(label);
            if(tabCloseBtn){
                TextView x = new TextView(this); x.setText("✕"); x.setTextSize(11);
                x.setGravity(Gravity.CENTER);
                x.setMinWidth(dp(26)); x.setMinHeight(dp(tabH-4));
                x.setTextColor(t.dim);
                x.setOnClickListener(v -> closeTab(idx));
                row.addView(x);
            } else {
                View pad = new View(this);
                row.addView(pad, new LinearLayout.LayoutParams(dp(7), 1));
            }
            tab.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, 0, 1f));
            tab.setOnClickListener(v -> { if(idx != cur) showDoc(idx); });
            tab.setOnLongClickListener(v -> { closeTab(idx); return true; });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(tabH));
            lp.setMargins(0,0,dp(1),0); tabBar.addView(tab, lp);
            if(i == cur && scrollTabPending){
                final View activeTab = tab;
                tabScroll.post(() -> tabScroll.smoothScrollTo(
                    Math.max(0, activeTab.getLeft() - dp(24)), 0));
            }
        }
        TextView plus = new TextView(this); plus.setText("+"); plus.setTextSize(16);
        plus.setGravity(Gravity.CENTER); plus.setMinWidth(dp(34)); plus.setMinHeight(dp(tabH));
        plus.setTextColor(t.fg);
        plus.setBackground(bgd(t.tabOff, t.border));
        plus.setOnClickListener(v -> newTab());
        tabBar.addView(plus, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(tabH)));
        scrollTabPending = false;
        if(titleText != null && !docs.isEmpty())
            titleText.setText(doc().name + " - Notepad--");
    }
    void newTab(){
        saveCurrent();
        Doc d = newDoc(); d.name = L("Baru ","New ") + (++untitled) + ".txt";
        docs.add(d); showDoc(docs.size()-1);
    }
    void closeTab(int idx){
        Doc d = docs.get(idx);
        if(d.dirty && confirmClose){
            new AlertDialog.Builder(this).setTitle(L("Tutup ","Close ") + d.name + "?")
                .setMessage(L("Ada perubahan belum disimpan.","Unsaved changes."))
                .setPositiveButton(L("Simpan & Tutup","Save & Close"), (di,w) -> {
                    showDoc(idx);
                    if(doc().uri == null){ saveAsPicker();
                        toast(L("Simpan dulu, lalu tutup tabnya","Save first, then close the tab")); }
                    else { save(false); removeTab(idx); }
                })
                .setNeutralButton(L("Tutup Tanpa Simpan","Close Without Saving"),
                    (di,w) -> removeTab(idx))
                .setNegativeButton(L("Batal","Cancel"), null).show();
        } else removeTab(idx);
    }
    void closeAllTabs(){
        boolean anyDirty = false;
        for(Doc d : docs) if(d.dirty) anyDirty = true;
        Runnable doIt = () -> {
            docs.clear(); docs.add(newDoc()); cur = 0;
            suppress = true; editor.setText(""); suppress = false;
            scrollTabPending = true;
            rebuildTabs(); updateGutter(); updateStatus(); scheduleHighlight();
            scheduleSessionSave();
        };
        if(anyDirty && confirmCloseAll){
            new AlertDialog.Builder(this)
                .setTitle(L("Tutup semua tab?","Close all tabs?"))
                .setMessage(L("Ada tab belum disimpan.","Some tabs are unsaved."))
                .setPositiveButton(L("Tutup Semua","Close All"), (di,w) -> doIt.run())
                .setNegativeButton(L("Batal","Cancel"), null).show();
        } else doIt.run();
    }
    void removeTab(int idx){
        docs.remove(idx);
        if(docs.isEmpty()){ docs.add(newDoc()); }
        cur = Math.min(cur, docs.size()-1);
        // force reload
        Doc d = doc(); suppress = true; editor.setText(d.text); suppress = false;
        scrollTabPending = true;
        rebuildTabs(); updateGutter(); updateStatus(); scheduleHighlight();
        scheduleSessionSave();
    }

    // ---------- File IO ----------
    void openPicker(){
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("*/*");
        i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"text/*","application/json","application/xml","application/javascript"});
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(i, REQ_OPEN);
    }
    void saveAsPicker(){
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TITLE, doc().name);
        i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(i, REQ_SAVEAS);
    }
    @Override protected void onActivityResult(int req, int res, Intent data){
        super.onActivityResult(req, res, data);
        if(res != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try{ getContentResolver().takePersistableUriPermission(uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        }catch(Exception e){}
        if(req == REQ_OPEN) openUri(uri, false);
        else if(req == REQ_SAVEAS){ doc().uri = uri.toString(); doc().name = queryName(uri); writeDoc(); }
    }
    String queryName(Uri uri){
        String name = null;
        try{ Cursor c = getContentResolver().query(uri, null, null, null, null);
            if(c != null){ if(c.moveToFirst()){
                int i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if(i >= 0) name = c.getString(i); } c.close(); }
        }catch(Exception e){}
        if(name == null){ name = uri.getLastPathSegment(); if(name == null) name = "file.txt"; }
        return name;
    }
    void openUri(Uri uri, boolean fromIntent){
        new Thread(() -> {
            try{
                InputStream in = getContentResolver().openInputStream(uri);
                java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[8192]; int n;
                while((n = in.read(buf)) > 0) bos.write(buf, 0, n);
                in.close();
                byte[] raw = bos.toByteArray();
                String cs = "UTF-8"; int off = 0;
                if(raw.length >= 2 && (raw[0]&0xFF)==0xFF && (raw[1]&0xFF)==0xFE){ cs="UTF-16LE"; off=2; }
                else if(raw.length >= 2 && (raw[0]&0xFF)==0xFE && (raw[1]&0xFF)==0xFF){ cs="UTF-16BE"; off=2; }
                else if(raw.length >= 3 && (raw[0]&0xFF)==0xEF && (raw[1]&0xFF)==0xBB && (raw[2]&0xFF)==0xBF){ off=3; }
                String name = queryName(uri);
                String text = new String(raw, off, raw.length-off, cs);
                runOnUiThread(() -> {
                    saveCurrent();
                    // reuse pristine first tab
                    Doc d;
                    if(docs.size()==1 && !docs.get(0).dirty && docs.get(0).text.isEmpty() && docs.get(0).uri==null)
                        d = docs.get(0);
                    else { d = newDoc(); docs.add(d); }
                    d.name = name; d.uri = uri.toString(); d.text = text; d.dirty = false;
                    d.lang = autoDetectLang ? langForName(name) : defaultLang;
                    d.undo.clear(); d.redo.clear();
                    addRecent(uri.toString(), name);
                    showDoc(docs.indexOf(d));
                    scheduleSessionSave();
                    toast("Dibuka: " + name);
                });
            }catch(Exception e){
                runOnUiThread(() -> toast("Gagal membuka file: " + e.getMessage()));
            }
        }).start();
    }
    void save(boolean forceAs){
        saveCurrent();
        if(forceAs || doc().uri == null){ saveAsPicker(); return; }
        writeDoc();
    }
    void writeDoc(){ writeDoc(doc(), editor.getText().toString(), true); }
    void writeDoc(final Doc d, final String text, final boolean toastIt){
        new Thread(() -> {
            try{
                if(backupBak){
                    try{
                        File dir = new File(getFilesDir(), "backups");
                        if(!dir.exists()) dir.mkdirs();
                        InputStream bin = getContentResolver().openInputStream(Uri.parse(d.uri));
                        if(bin != null){
                            FileOutputStream bout = new FileOutputStream(
                                new File(dir, d.name + ".bak"));
                            byte[] bb = new byte[8192]; int bn;
                            while((bn = bin.read(bb)) > 0) bout.write(bb, 0, bn);
                            bout.flush(); bout.close(); bin.close();
                        }
                    }catch(Exception ignored){}
                }
                OutputStream out = getContentResolver().openOutputStream(Uri.parse(d.uri), "wt");
                if(encoding.equals("UTF-16")){
                    out.write(new byte[]{(byte)0xFF,(byte)0xFE});
                    out.write(text.getBytes("UTF-16LE"));
                } else {
                    out.write(text.getBytes("UTF-8"));
                }
                out.flush(); out.close();
                runOnUiThread(() -> { d.dirty = false; rebuildTabs(); updateStatus();
                    addRecent(d.uri, d.name); scheduleSessionSave();
                    if(toastIt) toast(L("Disimpan: ","Saved: ") + d.name); });
            }catch(Exception e){
                runOnUiThread(() -> toast(L("Gagal menyimpan: ","Save failed: ") + e.getMessage()));
            }
        }).start();
    }
    void saveAll(){
        saveCurrent();
        int saved = 0, skipped = 0;
        for(Doc d : docs){
            if(d.uri != null){ writeDoc(d, d.text, false); saved++; }
            else if(d.dirty) skipped++;
        }
        toast(L("Simpan Semua: ","Save All: ") + saved + L(" file"," files")
            + (skipped > 0 ? ", " + skipped + L(" tab tanpa file dilewati"," untitled skipped") : ""));
    }
    void addRecent(String uri, String name){
        String old = prefs.getString("recents", "");
        ArrayList<String> lines = new ArrayList<String>();
        lines.add(uri + "\t" + name);
        for(String l : old.split("\n")){
            if(!l.isEmpty() && !l.startsWith(uri + "\t") && lines.size() < 15) lines.add(l);
        }
        StringBuilder sb = new StringBuilder();
        for(String l : lines){ if(sb.length()>0) sb.append("\n"); sb.append(l); }
        prefs.edit().putString("recents", sb.toString()).apply();
    }
    void showRecents(){
        String old = prefs.getString("recents", "");
        if(old.isEmpty()){ toast("Belum ada file terakhir"); return; }
        final String[] lines = old.split("\n");
        String[] names = new String[lines.length];
        for(int i=0;i<lines.length;i++){ String[] p = lines[i].split("\t",2); names[i] = p.length>1?p[1]:p[0]; }
        new AlertDialog.Builder(this).setTitle("File Terakhir")
            .setItems(names, (di,w) -> openUri(Uri.parse(lines[w].split("\t",2)[0]), false)).show();
    }

    // ---------- Language / highlight ----------
    String langForName(String name){
        String n = name.toLowerCase();
        if(n.endsWith(".java")) return "Java";
        if(n.endsWith(".kt")||n.endsWith(".kts")) return "Kotlin";
        if(n.endsWith(".py")) return "Python";
        if(n.endsWith(".js")||n.endsWith(".mjs")) return "JavaScript";
        if(n.endsWith(".ts")||n.endsWith(".tsx")) return "TypeScript";
        if(n.endsWith(".html")||n.endsWith(".htm")||n.endsWith(".xml")||n.endsWith(".svg")) return "HTML/XML";
        if(n.endsWith(".css")) return "CSS";
        if(n.endsWith(".json")) return "JSON";
        if(n.endsWith(".c")||n.endsWith(".h")||n.endsWith(".cpp")||n.endsWith(".cc")||n.endsWith(".hpp")||n.endsWith(".cs")) return "C/C++";
        if(n.endsWith(".php")) return "PHP";
        if(n.endsWith(".sql")) return "SQL";
        if(n.endsWith(".md")||n.endsWith(".markdown")) return "Markdown";
        if(n.endsWith(".sh")||n.endsWith(".bash")||n.endsWith(".zsh")) return "Shell";
        return "Plain Text";
    }
    Runnable hlRun = () -> doHighlight();
    void scheduleHighlight(){ handler.removeCallbacks(hlRun); handler.postDelayed(hlRun, 300); }
    void doHighlight(){
        Editable e = editor.getText(); if(e == null) return;
        for(Object s : hlSpans) e.removeSpan(s);
        hlSpans.clear();
        for(Object s : wsSpans) e.removeSpan(s);
        wsSpans.clear();
        if(showWhitespace){
            String txt = e.toString();
            int added = 0;
            for(int i=0;i<txt.length() && added<8000;i++){
                char ch = txt.charAt(i);
                if(ch == ' ' || ch == '\t'){
                    WhitespaceSpan ws = new WhitespaceSpan(th().dim, ch == '\t');
                    e.setSpan(ws, i, i+1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    wsSpans.add(ws); added++;
                }
            }
        }
        String lang = doc().lang;
        if(lang.equals("Plain Text") || e.length() > HL_CAP){ highlightCurLine(); return; }
        String text = e.toString(); Theme t = th();
        try{
            StringBuilder pat = new StringBuilder();
            // comments
            if(lang.equals("HTML/XML")||lang.equals("Markdown")) pat.append("(?s)(<!--.*?-->)");
            else if(lang.equals("Python")||lang.equals("Shell")) pat.append("(?m)(#.*$)");
            else if(lang.equals("SQL")) pat.append("(?m)(--.*$)|(?s)(/\\*.*?\\*/)");
            else if(lang.equals("CSS")) pat.append("(?s)(/\\*.*?\\*/)");
            else if(lang.equals("JSON")) pat.append("(?!x)x");
            else pat.append("(?m)(//.*$)|(?s)(/\\*.*?\\*/)");
            pat.append("|(\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'|`(?:\\\\.|[^`\\\\])*`)");
            if(lang.equals("HTML/XML")) pat.append("|(<\\/?[A-Za-z][^>\\s]*|\\/?>)");
            if(lang.equals("Markdown")) pat.append("(?m)|(^#{1,6}.*$)");
            if(lang.equals("CSS")) pat.append("|([.#][A-Za-z][\\w-]*)|([A-Za-z-]+(?=\\s*:))");
            if(lang.equals("JSON")) pat.append("|(\"[^\"]+\"(?=\\s*:))");
            pat.append("|\\b(0[xX][0-9a-fA-F]+|\\d[\\d_]*(\\.\\d+)?([eE][+-]?\\d+)?)\\b");
            pat.append("|(@\\w+|#\\w+)");
            String kw = KW.get(lang);
            if(kw != null && !kw.isEmpty()){
                pat.append("|\\b(").append(kw.replace(" ","|")).append(")\\b");
            }
            pat.append("|\\b([A-Z][A-Za-z0-9_]*)\\b");
            int flags = lang.equals("SQL") ? Pattern.CASE_INSENSITIVE : 0;
            Matcher m = Pattern.compile(pat.toString(), flags).matcher(text);
            while(m.find()){
                int color;
                if(m.group(1) != null || (m.groupCount()>=2 && m.group(2)!=null && text.startsWith("/*", m.start()))) color = t.com;
                else {
                    String g = m.group();
                    char c0 = g.charAt(0);
                    if(c0=='"'||c0=='\''||c0=='`') color = t.str;
                    else if(Character.isDigit(c0)) color = t.num;
                    else if(c0=='<'||c0=='>'||c0=='/') color = t.tag;
                    else if(c0=='@'||c0=='#'||c0=='.') color = t.type;
                    else if(Character.isUpperCase(c0) && (kw==null || !(" "+kw+" ").contains(" "+g+" "))) color = t.type;
                    else color = t.kw;
                }
                ForegroundColorSpan span = new ForegroundColorSpan(color);
                e.setSpan(span, m.start(), m.end(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                hlSpans.add(span);
                if(hlSpans.size() > 20000) break;
            }
        }catch(Exception ex){}
        highlightCurLine();
    }
    void highlightCurLine(){
        Editable e = editor.getText(); if(e == null) return;
        if(curLineSpan != null){ e.removeSpan(curLineSpan); curLineSpan = null; }
        if(!highlightCurLineOn) return;
        String text = e.toString();
        int sel = Math.min(editor.getSelectionStart(), text.length());
        if(sel < 0) sel = 0;
        int start = text.lastIndexOf('\n', Math.max(0, sel-1)) + 1;
        int end = text.indexOf('\n', sel); if(end < 0) end = text.length();
        if(end > start){
            curLineSpan = new BackgroundColorSpan(th().curLine);
            e.setSpan(curLineSpan, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    // ---------- Gutter / status ----------
    void updateGutter(){
        String text = editor.getText().toString();
        String[] linesArr = text.split("\n", -1);
        StringBuilder sb = new StringBuilder();
        StringBuilder fb = new StringBuilder();
        for(int i=0;i<linesArr.length;i++){
            if(i>0){ sb.append("\n"); fb.append("\n"); }
            sb.append(i+1);
            String ln = linesArr[i];
            boolean foldable = ln.trim().endsWith("{")
                || (i+1 < linesArr.length && indentOf(linesArr[i+1]) > indentOf(ln)
                    && !ln.trim().isEmpty());
            fb.append(foldable ? "−" : "");
        }
        gutter.setText(sb.toString());
        foldGutter.setText(fb.toString());
        gutter.setLineSpacing(editor.getLineSpacingExtra(), editor.getLineSpacingMultiplier());
        foldGutter.setLineSpacing(editor.getLineSpacingExtra(), editor.getLineSpacingMultiplier());
    }
    int indentOf(String ln){
        int n = 0;
        while(n < ln.length() && (ln.charAt(n)==' ' || ln.charAt(n)=='\t')) n++;
        return n;
    }
    void updateStatus(){
        if(docs.isEmpty() || editor == null) return;
        String text = editor.getText().toString();
        int sel = Math.max(0, Math.min(editor.getSelectionStart(), text.length()));
        int line = 1, col = 1;
        for(int i=0;i<sel;i++){ if(text.charAt(i)=='\n'){ line++; col=1; } else col++; }
        int lines = 1; for(int i=0;i<text.length();i++) if(text.charAt(i)=='\n') lines++;
        statusSegs[0].setText("Ln : " + line + "  Col : " + col);
        statusSegs[1].setText("Length : " + text.length() + "  Lines : " + lines);
        statusSegs[2].setText(doc().lang);
        statusSegs[3].setText(encoding);
        statusSegs[4].setText(lastAutosave.isEmpty() ? "Autosave -"
            : "Autosave " + lastAutosave);
        statusSegs[5].setText("INS");
        if(titleText != null) titleText.setText(doc().name + " - Notepad--");
    }

    // ---------- Undo/redo / indent ----------
    void pushUndo(Doc d, String text, int sel){
        if(!d.undo.isEmpty() && d.undo.get(d.undo.size()-1).equals(text)) return;
        d.undo.add(text); d.undoSel.add(sel);
        if(d.undo.size() > 100){ d.undo.remove(0); d.undoSel.remove(0); }
        d.redo.clear(); d.redoSel.clear();
    }
    void setTextKeep(String text, int sel){
        suppress = true; editor.setText(text); suppress = false;
        try{ editor.setSelection(Math.min(sel, text.length())); }catch(Exception e){}
        doc().dirty = true; updateGutter(); updateStatus(); rebuildTabs(); scheduleHighlight();
    }
    void undo(){
        Doc d = doc(); if(d.undo.isEmpty()){ toast("Tidak ada yang di-undo"); return; }
        d.redo.add(editor.getText().toString()); d.redoSel.add(editor.getSelectionStart());
        String t = d.undo.remove(d.undo.size()-1);
        int s = d.undoSel.remove(d.undoSel.size()-1);
        setTextKeep(t, s);
    }
    void redo(){
        Doc d = doc(); if(d.redo.isEmpty()){ toast("Tidak ada yang di-redo"); return; }
        d.undo.add(editor.getText().toString()); d.undoSel.add(editor.getSelectionStart());
        String t = d.redo.remove(d.redo.size()-1);
        int s = d.redoSel.remove(d.redoSel.size()-1);
        setTextKeep(t, s);
    }
    void indentSelection(){
        int s = editor.getSelectionStart(), e = editor.getSelectionEnd();
        Editable ed = editor.getText();
        if(s == e){ ed.insert(s, indentUnit()); return; }
        String text = ed.toString();
        int lineStart = text.lastIndexOf('\n', Math.max(0,s-1)) + 1;
        String seg = text.substring(lineStart, e);
        String indented = indentUnit() + seg.replace("\n", "\n" + indentUnit());
        suppress = true; ed.replace(lineStart, e, indented); suppress = false;
        editor.setSelection(lineStart, lineStart + indented.length());
        doc().dirty = true; updateGutter(); updateStatus(); scheduleHighlight();
    }

    // ---------- Find & replace ----------
    void toggleFind(){
        boolean show = findBar.getVisibility() != View.VISIBLE;
        findBar.setVisibility(show ? View.VISIBLE : View.GONE);
        if(show){ findInput.requestFocus(); updateFindCount(); }
    }
    List<Integer> findAll(String q){
        ArrayList<Integer> out = new ArrayList<Integer>();
        if(q.isEmpty()) return out;
        String text = editor.getText().toString();
        String hay = caseSensitive ? text : text.toLowerCase();
        String needle = caseSensitive ? q : q.toLowerCase();
        int i = 0;
        while((i = hay.indexOf(needle, i)) >= 0){ out.add(i); i += Math.max(1, needle.length()); }
        return out;
    }
    void updateFindCount(){
        List<Integer> all = findAll(findInput.getText().toString());
        findCount.setText(all.isEmpty() ? "0" : all.size() + " ditemukan");
    }
    void findStep(int dir){
        String q = findInput.getText().toString();
        List<Integer> all = findAll(q);
        if(all.isEmpty()){ toast("Tidak ditemukan"); return; }
        int sel = editor.getSelectionStart();
        int target = dir > 0 ? all.get(0) : all.get(all.size()-1);
        if(dir > 0){ for(int p : all){ if(p > sel){ target = p; break; } } }
        else { for(int i=all.size()-1;i>=0;i--){ if(all.get(i) < sel){ target = all.get(i); break; } } }
        editor.requestFocus();
        editor.setSelection(target, target + q.length());
        scrollToPos(target); updateStatus(); highlightCurLine();
    }
    void scrollToPos(int pos){
        editor.post(() -> {
            if(editor.getLayout() != null){
                int line = editor.getLayout().getLineForOffset(pos);
                int y = editor.getLayout().getLineTop(line) - dp(60);
                editor.scrollTo(editor.getScrollX(), Math.max(0, y));
            }
        });
    }
    void replaceOne(){
        String q = findInput.getText().toString();
        int s = editor.getSelectionStart(), e = editor.getSelectionEnd();
        String selText = editor.getText().toString().substring(s, e);
        boolean match = caseSensitive ? selText.equals(q) : selText.equalsIgnoreCase(q);
        if(match && !q.isEmpty()){
            pushUndo(doc(), editor.getText().toString(), s);
            editor.getText().replace(s, e, replaceInput.getText().toString());
        }
        findStep(1); updateFindCount();
    }
    void replaceAll(){
        String q = findInput.getText().toString();
        if(q.isEmpty()) return;
        List<Integer> all = findAll(q);
        if(all.isEmpty()){ toast("Tidak ditemukan"); return; }
        pushUndo(doc(), editor.getText().toString(), editor.getSelectionStart());
        String text = editor.getText().toString();
        String rep = replaceInput.getText().toString();
        StringBuilder sb = new StringBuilder(); int last = 0;
        for(int p : all){ sb.append(text.substring(last, p)).append(rep); last = p + q.length(); }
        sb.append(text.substring(last));
        setTextKeep(sb.toString(), editor.getSelectionStart());
        updateFindCount();
        toast(all.size() + " diganti");
    }

    // ---------- Menus ----------
    // ---------- Menu dropdown klasik ----------
    static class MItem {
        String label, shortcut; boolean checked, sep; Runnable action;
        MItem(String l, String sc, boolean ck, Runnable a){
            label = l; shortcut = sc; checked = ck; action = a;
        }
        static MItem sep(){ MItem m = new MItem(null,null,false,null); m.sep = true; return m; }
    }
    void showDropdown(View anchor, ArrayList<MItem> items){
        Theme t = th();
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(bgd(t.menuBg, t.border));
        box.setPadding(dp(2),dp(2),dp(2),dp(2));
        final PopupWindow pop = new PopupWindow(box, dp(292),
            ViewGroup.LayoutParams.WRAP_CONTENT, true);
        pop.setElevation(dp(6));
        for(final MItem it : items){
            if(it.sep){
                View line = new View(this); line.setBackgroundColor(t.border);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
                lp.setMargins(dp(8),dp(4),dp(8),dp(4)); box.addView(line, lp);
                continue;
            }
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(4),dp(7),dp(10),dp(7));
            TextView ck = mkLabel(it.checked ? "✓" : "", 13, t.fg, false);
            ck.setGravity(Gravity.CENTER); ck.setMinWidth(dp(26));
            row.addView(ck);
            TextView lb = mkLabel(it.label, 14, t.fg, false); lb.setSingleLine(true);
            row.addView(lb, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if(it.shortcut != null){
                TextView sc = mkLabel(it.shortcut, 12, t.dim, false);
                row.addView(sc);
            }
            row.setOnClickListener(v -> { pop.dismiss(); if(it.action != null) it.action.run(); });
            box.addView(row);
        }
        pop.showAsDropDown(anchor, 0, 0);
    }
    ArrayList<MItem> menuItemsFor(int mi){
        switch(mi){
            case 0: return fileMenuItems();
            case 1: return editMenuItems();
            case 2: return searchMenuItems();
            case 3: return viewMenuItems();
            case 4: return languageMenuItems();
            case 5: return settingsMenuItems();
            default: {
                ArrayList<MItem> a = new ArrayList<MItem>();
                a.add(new MItem(L("Tentang Notepad--","About Notepad--"), null, false, () -> about()));
                return a;
            }
        }
    }
    ArrayList<MItem> fileMenuItems(){
        ArrayList<MItem> a = new ArrayList<MItem>();
        a.add(new MItem(L("Baru","New"), "Ctrl+N", false, () -> newTab()));
        a.add(new MItem(L("Baru Mindmap","New Mindmap"), null, false, () -> newMindmapTab()));
        a.add(new MItem(L("Buka...","Open..."), "Ctrl+O", false, () -> openPicker()));
        a.add(new MItem(L("File Terakhir","Recent Files"), ">", false, () -> showRecents()));
        a.add(MItem.sep());
        a.add(new MItem(L("Simpan","Save"), "Ctrl+S", false, () -> save(false)));
        a.add(new MItem(L("Simpan Sebagai...","Save As..."), "Ctrl+Alt+S", false, () -> save(true)));
        a.add(new MItem(L("Simpan Semua","Save All"), "Ctrl+Shift+S", false, () -> saveAll()));
        a.add(MItem.sep());
        a.add(new MItem(L("Tutup Tab","Close Tab"), "Ctrl+W", false, () -> closeTab(cur)));
        a.add(new MItem(L("Tutup Semua Tab","Close All Tabs"), null, false, () -> closeAllTabs()));
        a.add(MItem.sep());
        a.add(new MItem(L("Autosave Sesi","Session Autosave"), null, autosaveSession,
            () -> { autosaveSession = !autosaveSession; applySettings(); }));
        a.add(new MItem(L("Keluar","Exit"), "Alt+F4", false,
            () -> { saveSessionNow(); finish(); }));
        return a;
    }
    ArrayList<MItem> editMenuItems(){
        ArrayList<MItem> a = new ArrayList<MItem>();
        a.add(new MItem("Undo", "Ctrl+Z", false, () -> undo()));
        a.add(new MItem("Redo", "Ctrl+Y", false, () -> redo()));
        a.add(MItem.sep());
        a.add(new MItem(L("Potong","Cut"), "Ctrl+X", false, () -> clipCut()));
        a.add(new MItem(L("Salin","Copy"), "Ctrl+C", false, () -> clipCopy()));
        a.add(new MItem(L("Tempel","Paste"), "Ctrl+V", false, () -> clipPaste()));
        a.add(MItem.sep());
        a.add(new MItem(L("Pilih Semua","Select All"), "Ctrl+A", false,
            () -> { editor.requestFocus(); editor.selectAll(); }));
        a.add(new MItem(L("Ke Baris...","Go to Line..."), "Ctrl+G", false, () -> gotoLine()));
        a.add(new MItem(L("Bagikan Teks","Share Text"), null, false, () -> shareText()));
        return a;
    }
    ArrayList<MItem> searchMenuItems(){
        ArrayList<MItem> a = new ArrayList<MItem>();
        a.add(new MItem(L("Cari...","Find..."), "Ctrl+F", false, () -> toggleFind()));
        a.add(new MItem(L("Ganti...","Replace..."), "Ctrl+H", false, () -> toggleFind()));
        a.add(new MItem(L("Cari Berikutnya","Find Next"), "F3", false,
            () -> { if(findBar.getVisibility()!=View.VISIBLE) toggleFind(); else findStep(1); }));
        return a;
    }
    ArrayList<MItem> viewMenuItems(){
        ArrayList<MItem> a = new ArrayList<MItem>();
        a.add(new MItem("Zoom In", "Ctrl++", false,
            () -> { fontSize = Math.min(32f, fontSize+1f); applySettings(); }));
        a.add(new MItem("Zoom Out", "Ctrl+-", false,
            () -> { fontSize = Math.max(9f, fontSize-1f); applySettings(); }));
        a.add(MItem.sep());
        a.add(new MItem("Word Wrap", null, wrap,
            () -> { wrap = !wrap; applySettings(); }));
        a.add(new MItem(L("Nomor Baris","Line Numbers"), null, showLineNumbers,
            () -> { showLineNumbers = !showLineNumbers; applySettings(); }));
        a.add(new MItem(L("Tampilkan Spasi/Tab","Show Whitespace"), null, showWhitespace,
            () -> { showWhitespace = !showWhitespace; applySettings(); }));
        a.add(MItem.sep());
        a.add(new MItem(L("Mindmap Teks","Text Mindmap"), null, mmOpen, () -> toggleMindmap()));
        a.add(new MItem(L("Font: ","Font: ") + FONT_NAMES[Math.min(fontFamily, FONT_NAMES.length-1)],
            ">", false, () -> pickFont()));
        a.add(new MItem(L("Tema: ","Theme: ") + th().name, ">", false, () -> pickTheme()));
        return a;
    }
    ArrayList<MItem> languageMenuItems(){
        ArrayList<MItem> a = new ArrayList<MItem>();
        for(final String lang : LANGS){
            a.add(new MItem(lang, null, doc().lang.equals(lang),
                () -> { doc().lang = lang; updateStatus(); scheduleHighlight();
                        scheduleSessionSave(); }));
        }
        return a;
    }
    ArrayList<MItem> settingsMenuItems(){
        ArrayList<MItem> a = new ArrayList<MItem>();
        a.add(new MItem("Preferences...", null, false, () -> showPreferences("Umum")));
        a.add(MItem.sep());
        a.add(new MItem(L("Tema: ","Theme: ") + th().name, ">", false, () -> pickTheme()));
        a.add(new MItem(L("Tentang Notepad--","About Notepad--"), null, false, () -> about()));
        return a;
    }

    // ---------- Preferences ala Notepad++ PC ----------
    void showPreferences(String cat){
        prefsCat = cat; prefsOpen = true;
        if(prefsOverlay != null) rootFrame.removeView(prefsOverlay);
        Theme t = th();
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(t.chrome);
        // header
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setBackgroundColor(t.chrome2);
        head.setPadding(dp(12),dp(8),dp(6),dp(8));
        TextView ht = mkLabel("Preferences", 16, t.fg, true);
        head.addView(ht, new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView x = mkLabel("✕", 16, t.fg, false);
        x.setGravity(Gravity.CENTER); x.setMinWidth(dp(40)); x.setMinHeight(dp(36));
        x.setOnClickListener(v -> closePreferences());
        head.addView(x);
        panel.addView(head);
        View hline = new View(this); hline.setBackgroundColor(t.border);
        panel.addView(hline, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));

        final String[] cats = {"Umum","Editor","Tab","Backup",
            L("Bahasa & Encoding","Language & Encoding"),L("Tampilan","Appearance")};
        final String[] catKeys = {"Umum","Editor","Tab","Backup","Bahasa","Tampilan"};
        boolean landscape = getResources().getConfiguration().orientation
            == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(landscape ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        // kategori
        LinearLayout catBox = new LinearLayout(this);
        catBox.setOrientation(landscape ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        catBox.setBackgroundColor(t.chrome2);
        for(int i=0;i<cats.length;i++){
            final String key = catKeys[i];
            TextView c = mkLabel(cats[i], 13, key.equals(prefsCat) ? t.fg : t.dim,
                key.equals(prefsCat));
            c.setPadding(dp(12),dp(10),dp(12),dp(10)); c.setSingleLine(true);
            c.setBackgroundColor(key.equals(prefsCat) ? t.chrome : Color.TRANSPARENT);
            c.setOnClickListener(v -> showPreferences(key));
            catBox.addView(c);
        }
        if(landscape){
            body.addView(catBox, new LinearLayout.LayoutParams(dp(170),
                ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            HorizontalScrollView csv = new HorizontalScrollView(this);
            csv.setHorizontalScrollBarEnabled(false);
            csv.addView(catBox);
            body.addView(csv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        // isi
        ScrollView sv = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(12),dp(10),dp(12),dp(16));
        buildPrefsContent(content, prefsCat);
        sv.addView(content);
        body.addView(sv, new LinearLayout.LayoutParams(
            landscape ? 0 : ViewGroup.LayoutParams.MATCH_PARENT,
            landscape ? ViewGroup.LayoutParams.MATCH_PARENT : 0, 1f));
        panel.addView(body, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        // footer
        LinearLayout foot = new LinearLayout(this);
        foot.setOrientation(LinearLayout.HORIZONTAL);
        foot.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        foot.setBackgroundColor(t.chrome2);
        foot.setPadding(dp(10),dp(8),dp(10),dp(8));
        foot.addView(mkBtn(L("Tutup","Close"), v -> closePreferences()));
        panel.addView(foot);
        prefsOverlay = panel;
        rootFrame.addView(panel, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }
    void closePreferences(){
        prefsOpen = false;
        if(prefsOverlay != null){ rootFrame.removeView(prefsOverlay); prefsOverlay = null; }
        applySettings();
    }
    LinearLayout groupBox(LinearLayout parent, String title){
        Theme t = th();
        TextView gt = mkLabel(title, 13, t.fg, true);
        gt.setPadding(0,dp(10),0,dp(4));
        parent.addView(gt);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(bgd(t.chrome, t.border));
        box.setPadding(dp(10),dp(6),dp(10),dp(6));
        parent.addView(box, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return box;
    }
    void prefCheck(LinearLayout parent, String label, boolean val,
            final Consumer<Boolean> setter){
        Theme t = th();
        CheckBox cb = new CheckBox(this);
        cb.setText(label); cb.setTextSize(14); cb.setTextColor(t.fg);
        cb.setChecked(val);
        cb.setButtonTintList(ColorStateList.valueOf(
            themeIdx == 1 ? 0xFF2E7D32 : 0xFF6A9955));
        cb.setPadding(0,dp(4),0,dp(4));
        cb.setOnCheckedChangeListener((b, checked) -> {
            setter.accept(checked); applySettings();
        });
        parent.addView(cb);
    }
    void prefRadio(LinearLayout parent, String label, String[] options, int selected,
            final Consumer<Integer> setter){
        Theme t = th();
        if(label != null){
            TextView lb = mkLabel(label, 14, t.fg, false);
            lb.setPadding(0,dp(6),0,dp(2)); parent.addView(lb);
        }
        RadioGroup rg = new RadioGroup(this);
        rg.setOrientation(LinearLayout.VERTICAL);
        for(int i=0;i<options.length;i++){
            RadioButton rb = new RadioButton(this);
            rb.setText(options[i]); rb.setTextSize(14); rb.setTextColor(t.fg);
            rb.setId(i + 1); rb.setChecked(i == selected);
            rb.setButtonTintList(ColorStateList.valueOf(
                themeIdx == 1 ? 0xFF2E7D32 : 0xFF6A9955));
            rg.addView(rb);
        }
        rg.setOnCheckedChangeListener((g, id) -> {
            if(id > 0){ setter.accept(id - 1); applySettings(); }
        });
        parent.addView(rg);
    }
    void prefStepper(LinearLayout parent, String label, String value,
            final Runnable minus, final Runnable plus){
        Theme t = th();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0,dp(4),0,dp(4));
        TextView lb = mkLabel(label, 14, t.fg, false);
        row.addView(lb, new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(mkBtn("−", v -> { minus.run(); applySettings();
            showPreferences(prefsCat); }));
        TextView val = mkLabel(value, 14, t.fg, true);
        val.setGravity(Gravity.CENTER); val.setMinWidth(dp(56));
        row.addView(val);
        row.addView(mkBtn("+", v -> { plus.run(); applySettings();
            showPreferences(prefsCat); }));
        parent.addView(row);
    }
    void buildPrefsContent(LinearLayout content, String cat){
        Theme t = th();
        TextView title = mkLabel(cat.equals("Bahasa")
            ? L("Bahasa & Encoding","Language & Encoding")
            : cat.equals("Tampilan") ? L("Tampilan","Appearance") : cat,
            17, t.fg, true);
        content.addView(title);
        if(cat.equals("Umum")){
            LinearLayout g1 = groupBox(content, L("Bahasa Antarmuka","Interface Language"));
            prefRadio(g1, null, new String[]{"Bahasa Indonesia","English"}, uiLang,
                v -> { uiLang = v; saveSettings(); rebuildUiPreserving(); });
            LinearLayout g2 = groupBox(content, L("Saat Dibuka","On Startup"));
            prefCheck(g2, L("Ingat sesi terakhir (semua tab dipulihkan)",
                "Remember last session (restore all tabs)"), rememberSession,
                v -> rememberSession = v);
            prefCheck(g2, L("Buka file terakhir jika tidak ada sesi",
                "Open most recent file if no session"), openLastFile,
                v -> openLastFile = v);
            LinearLayout g3 = groupBox(content, L("Konfirmasi","Confirmation"));
            prefCheck(g3, L("Konfirmasi saat menutup tab belum disimpan",
                "Confirm closing unsaved tab"), confirmClose, v -> confirmClose = v);
        } else if(cat.equals("Editor")){
            LinearLayout g1 = groupBox(content, "Font");
            prefStepper(g1, L("Ukuran font","Font size"), String.valueOf((int)fontSize),
                () -> fontSize = Math.max(9f, fontSize - 1f),
                () -> fontSize = Math.min(32f, fontSize + 1f));
            TextView flb = mkLabel(L("Jenis font (ketuk untuk memilih)",
                "Font family (tap to choose)"), 14, t.fg, false);
            flb.setPadding(0,dp(8),0,dp(4)); g1.addView(flb);
            for(int fi=0; fi<FONT_NAMES.length; fi++){
                final int fidx = fi;
                LinearLayout frow = new LinearLayout(this);
                frow.setOrientation(LinearLayout.VERTICAL);
                frow.setPadding(dp(8),dp(6),dp(8),dp(6));
                frow.setBackground(bgd(fi == fontFamily ? t.menuHl : Color.TRANSPARENT,
                    fi == fontFamily ? t.border : 0));
                TextView fname = mkLabel((fi == fontFamily ? "● " : "○ ") + FONT_NAMES[fi],
                    14, t.fg, fi == fontFamily);
                frow.addView(fname);
                TextView fsample = new TextView(this);
                fsample.setText("AaBbCc 0123 {}[](); -> =>");
                fsample.setTextSize(14); fsample.setTextColor(t.dim);
                fsample.setTypeface(typefaceFor(fi, fontBold));
                fsample.setPadding(dp(22),dp(2),0,0);
                frow.addView(fsample);
                frow.setOnClickListener(v -> { fontFamily = fidx; applySettings();
                    showPreferences(prefsCat); });
                g1.addView(frow);
            }
            prefCheck(g1, L("Font tebal","Bold font"), fontBold, v -> fontBold = v);
            LinearLayout g2 = groupBox(content, L("Tampilan Editor","Editor View"));
            prefCheck(g2, "Word wrap", wrap, v -> wrap = v);
            prefCheck(g2, L("Tampilkan nomor baris","Show line numbers"),
                showLineNumbers, v -> showLineNumbers = v);
            prefCheck(g2, L("Highlight baris aktif","Highlight current line"),
                highlightCurLineOn, v -> highlightCurLineOn = v);
            prefCheck(g2, L("Tampilkan garis indentasi","Show indent guides"),
                showIndentGuide, v -> showIndentGuide = v);
            prefCheck(g2, L("Tampilkan spasi & tab","Show whitespace"),
                showWhitespace, v -> showWhitespace = v);
            LinearLayout g3 = groupBox(content, L("Indentasi","Indentation"));
            prefRadio(g3, L("Lebar tab","Tab width"),
                new String[]{"2","4","8"},
                tabWidth == 2 ? 0 : tabWidth == 8 ? 2 : 1,
                v -> tabWidth = v == 0 ? 2 : v == 2 ? 8 : 4);
            prefCheck(g3, L("Tab = spasi","Tab as spaces"), tabAsSpaces,
                v -> tabAsSpaces = v);
            prefCheck(g3, L("Auto-indent setelah Enter","Auto-indent after Enter"),
                autoIndent, v -> autoIndent = v);
            prefCheck(g3, L("Auto-tutup kurung & kutip","Auto-close brackets & quotes"),
                autoClose, v -> autoClose = v);
        } else if(cat.equals("Tab")){
            LinearLayout g1 = groupBox(content, L("Tampilan Tab","Tab Appearance"));
            prefCheck(g1, L("Tampilkan tombol tutup (✕) di tab",
                "Show close button on tabs"), tabCloseBtn, v -> tabCloseBtn = v);
            prefCheck(g1, L("Tab mungil","Mini tabs"), tabMini, v -> tabMini = v);
            prefCheck(g1, L("Ikon floppy status (merah=belum disimpan)",
                "Floppy status icon (red=unsaved)"), tabFloppy, v -> tabFloppy = v);
            LinearLayout g2 = groupBox(content, L("Konfirmasi","Confirmation"));
            prefCheck(g2, L("Konfirmasi saat menutup semua tab",
                "Confirm closing all tabs"), confirmCloseAll,
                v -> confirmCloseAll = v);
        } else if(cat.equals("Backup")){
            LinearLayout g1 = groupBox(content, L("Autosave Sesi","Session Autosave"));
            prefCheck(g1, L("Autosave isi ketikan (ala Notepad++)",
                "Autosave typed content (Notepad++ style)"), autosaveSession,
                v -> autosaveSession = v);
            prefRadio(g1, L("Interval autosave setelah berhenti mengetik",
                "Autosave delay after typing stops"),
                new String[]{"0,5 " + L("detik","sec"), "1 " + L("detik","sec"),
                    "2 " + L("detik","sec"), "5 " + L("detik","sec")},
                autosaveIntervalMs <= 500 ? 0 : autosaveIntervalMs <= 1000 ? 1
                    : autosaveIntervalMs <= 2000 ? 2 : 3,
                v -> autosaveIntervalMs = v == 0 ? 500 : v == 1 ? 1000
                    : v == 2 ? 2000 : 5000);
            TextView note = mkLabel(L(
                "Autosave hanya cadangan sesi di dalam aplikasi. File asli berubah "
                + "setelah Simpan manual.",
                "Autosave is an in-app session backup only. The real file changes "
                + "after manual Save."), 12, t.dim, false);
            note.setPadding(0,dp(6),0,dp(4)); g1.addView(note);
            LinearLayout g2 = groupBox(content, L("Backup Saat Simpan","Backup on Save"));
            prefCheck(g2, L("Buat salinan .bak sebelum menimpa file "
                + "(folder internal aplikasi)",
                "Create .bak copy before overwriting (app internal folder)"),
                backupBak, v -> backupBak = v);
        } else if(cat.equals("Bahasa")){
            LinearLayout g1 = groupBox(content, L("Bahasa File","File Language"));
            prefCheck(g1, L("Deteksi bahasa otomatis dari ekstensi",
                "Auto-detect language from extension"), autoDetectLang,
                v -> autoDetectLang = v);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0,dp(6),0,dp(6));
            TextView lb = mkLabel(L("Bahasa default file baru","Default language for new files"),
                14, t.fg, false);
            row.addView(lb, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(mkBtn(defaultLang + "  ▾", v ->
                new AlertDialog.Builder(this)
                    .setTitle(L("Bahasa Default","Default Language"))
                    .setItems(LANGS, (di,w) -> {
                        defaultLang = LANGS[w]; applySettings();
                        showPreferences(prefsCat);
                    }).show()));
            g1.addView(row);
            LinearLayout g2 = groupBox(content, "Encoding");
            prefRadio(g2, L("Encoding saat menyimpan","Encoding when saving"),
                new String[]{"UTF-8","UTF-16 (LE + BOM)"},
                encoding.equals("UTF-16") ? 1 : 0,
                v -> encoding = v == 1 ? "UTF-16" : "UTF-8");
            TextView note = mkLabel(L(
                "File UTF-16 dengan BOM terdeteksi otomatis saat dibuka.",
                "UTF-16 files with BOM are auto-detected on open."), 12, t.dim, false);
            note.setPadding(0,dp(6),0,dp(4)); g2.addView(note);
        } else { // Tampilan
            LinearLayout g1 = groupBox(content, L("Tema","Theme"));
            prefRadio(g1, null, new String[]{"Dark Mode (Notepad++)","Light (Notepad++)","Monokai"},
                themeIdx, v -> { themeIdx = v; saveSettings(); rebuildUiPreserving(); });
            LinearLayout g2 = groupBox(content, L("Elemen Antarmuka","Interface Elements"));
            prefCheck(g2, "Menu bar", showMenuBar, v -> showMenuBar = v);
            prefCheck(g2, "Toolbar", showToolbar, v -> showToolbar = v);
            prefCheck(g2, L("Baris tombol cepat (Tab, kurung, dll)",
                "Quick-keys row (Tab, brackets, etc)"), showQuickKeys,
                v -> showQuickKeys = v);
            prefCheck(g2, "Status bar", showStatusBar, v -> showStatusBar = v);
            LinearLayout g3 = groupBox(content, "Zoom");
            prefStepper(g3, L("Ukuran font editor","Editor font size"),
                String.valueOf((int)fontSize),
                () -> fontSize = Math.max(9f, fontSize - 1f),
                () -> fontSize = Math.min(32f, fontSize + 1f));
        }
    }

    // ---------- Mindmap Teks (pohon ├── └──) ----------
    static class MNode {
        String text; int level; MNode parent;
        ArrayList<MNode> children = new ArrayList<MNode>();
        MNode(String t, int lv){ text = t; level = lv; }
    }
    int[] mmColors(){
        return themeIdx == 1
            ? new int[]{0xFFE65100,0xFF1565C0,0xFF2E7D32,0xFFAD1457,0xFF00695C,0xFF6A1B9A,0xFF827717}
            : new int[]{0xFFF28C28,0xFF569CD6,0xFF6A9955,0xFFCE9178,0xFF4EC9B0,0xFFC586C0,0xFFDCDCAA};
    }
    void toggleMindmap(){ if(mmOpen) closeMindmap(); else openMindmap(); }
    void newMindmapTab(){
        saveCurrent();
        Doc d = newDoc();
        d.name = "mindmap-" + (++untitled) + ".md"; d.lang = "Markdown"; d.dirty = true;
        d.text = "# Ide Utama\n- Cabang Satu\n  - Detail A\n  - Detail B\n"
            + "- Cabang Dua\n  - Detail C\n- Cabang Tiga\n";
        docs.add(d); showDoc(docs.size()-1);
        openMindmap();
    }
    ArrayList<MNode> parseMindmap(String text){
        ArrayList<MNode> roots = new ArrayList<MNode>();
        ArrayList<MNode> stack = new ArrayList<MNode>();
        for(String raw : text.split("\n", -1)){
            if(raw.trim().isEmpty()) continue;
            int level; String body;
            String trimmed = raw.trim();
            java.util.regex.Matcher hm = Pattern.compile("^(#{1,6})\\s+(.*)$").matcher(trimmed);
            if(hm.matches()){
                level = hm.group(1).length() - 1; body = hm.group(2).trim();
            } else {
                int indent = 0;
                while(indent < raw.length() && (raw.charAt(indent)==' ' || raw.charAt(indent)=='\t'))
                    indent += raw.charAt(indent)=='\t' ? 2 : 1;
                body = trimmed.replaceFirst("^[-*+]\\s+", "");
                level = indent / 2;
                // baris polos tanpa indent setelah ada root = anak root
                if(level == 0 && !roots.isEmpty() && stack.size() > 0
                        && roots.get(0).level == 0 && roots.size() == 1
                        && !trimmed.startsWith("#"))
                    level = 1;
            }
            if(body.isEmpty()) continue;
            MNode node = new MNode(body, level);
            while(stack.size() > level) stack.remove(stack.size()-1);
            if(stack.isEmpty() || level == 0){
                node.level = 0; roots.add(node);
                stack.clear(); stack.add(node);
            } else {
                MNode par = stack.get(stack.size()-1);
                node.parent = par; node.level = par.level + 1;
                par.children.add(node);
                if(stack.size() == level) stack.add(node);
                else { while(stack.size() > level) stack.remove(stack.size()-1); stack.add(node); }
            }
        }
        if(roots.isEmpty()) roots.add(new MNode(doc().name, 0));
        return roots;
    }
    String serializeMindmap(){
        StringBuilder sb = new StringBuilder();
        for(MNode r : mmRoots) serializeNode(sb, r);
        return sb.toString();
    }
    void serializeNode(StringBuilder sb, MNode n){
        if(n.level == 0) sb.append("# ").append(n.text).append("\n");
        else {
            for(int i=1;i<n.level;i++) sb.append("  ");
            sb.append("- ").append(n.text).append("\n");
        }
        for(MNode c : n.children) serializeNode(sb, c);
    }
    String mmPath(MNode n){
        ArrayList<Integer> parts = new ArrayList<Integer>();
        MNode curN = n;
        while(curN != null){
            ArrayList<MNode> sibs = curN.parent == null ? mmRoots : curN.parent.children;
            parts.add(0, sibs.indexOf(curN));
            curN = curN.parent;
        }
        StringBuilder sb = new StringBuilder();
        for(int i=0;i<parts.size();i++){ if(i>0) sb.append("/"); sb.append(parts.get(i)); }
        return sb.toString();
    }
    MNode mmByPath(String path){
        try{
            String[] parts = path.split("/");
            MNode n = mmRoots.get(Integer.parseInt(parts[0]));
            for(int i=1;i<parts.length;i++) n = n.children.get(Integer.parseInt(parts[i]));
            return n;
        }catch(Exception e){ return null; }
    }
    int mmCountDesc(MNode n){
        int c = 0;
        for(MNode ch : n.children) c += 1 + mmCountDesc(ch);
        return c;
    }
    void mmFlatten(MNode n){
        mmVisible.add(n);
        if(mmCollapsed.contains(mmPath(n))) return;
        for(MNode c : n.children) mmFlatten(c);
    }
    String mmPrefix(MNode n){
        if(n.level == 0) return "● ";
        StringBuilder sb = new StringBuilder();
        ArrayList<MNode> chain = new ArrayList<MNode>();
        MNode p = n.parent;
        while(p != null && p.level > 0){ chain.add(0, p); p = p.parent; }
        for(MNode anc : chain){
            ArrayList<MNode> sibs = anc.parent == null ? mmRoots : anc.parent.children;
            sb.append(sibs.indexOf(anc) == sibs.size()-1 ? "    " : "│   ");
        }
        ArrayList<MNode> sibs = n.parent == null ? mmRoots : n.parent.children;
        sb.append(sibs.indexOf(n) == sibs.size()-1 ? "└── " : "├── ");
        return sb.toString();
    }
    String mmTreeText(){
        StringBuilder sb = new StringBuilder();
        for(MNode n : mmVisible){
            sb.append(mmPrefix(n)).append(n.text);
            if(mmCollapsed.contains(mmPath(n)) && !n.children.isEmpty())
                sb.append("  [+").append(mmCountDesc(n)).append("]");
            sb.append("\n");
        }
        return sb.toString();
    }
    void openMindmap(){
        saveCurrent();
        mmRoots = parseMindmap(editor.getText().toString());
        mmSel = 0; mmOpen = true;
        Theme t = th();
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(t.bg);
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setBackgroundColor(t.chrome);
        head.setPadding(dp(10),dp(6),dp(6),dp(6));
        mmTitle = mkLabel("Mindmap Teks — " + doc().name, 14, t.fg, true);
        mmTitle.setSingleLine(true);
        mmTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        head.addView(mmTitle, new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        head.addView(mkBtn(L("Teks","Text"), v -> closeMindmap()));
        panel.addView(head);
        HorizontalScrollView tsv = new HorizontalScrollView(this);
        tsv.setHorizontalScrollBarEnabled(false);
        tsv.setBackgroundColor(t.chrome2);
        LinearLayout trow = new LinearLayout(this);
        trow.setOrientation(LinearLayout.HORIZONTAL);
        trow.setPadding(dp(4),dp(4),dp(4),dp(4));
        Object[][] acts = {
            {L("+ Anak","+ Child"),(Runnable)() -> mmAdd(true)},
            {L("+ Saudara","+ Sibling"),(Runnable)() -> mmAdd(false)},
            {"Edit",(Runnable)() -> mmEdit()},
            {L("Hapus","Delete"),(Runnable)() -> mmDelete()},
            {L("Lipat/Buka","Fold"),(Runnable)() -> mmFold()},
            {"↑",(Runnable)() -> mmMove(-1)},
            {"↓",(Runnable)() -> mmMove(1)},
            {"→|",(Runnable)() -> mmIndent(1)},
            {"|←",(Runnable)() -> mmIndent(-1)},
            {L("Cari","Search"),(Runnable)() -> mmSearch()},
            {L("Salin","Copy"),(Runnable)() -> mmCopy()},
            {L("Bagikan","Share"),(Runnable)() -> mmShare()},
            {L("Baru","New"),(Runnable)() -> { closeMindmap(); newMindmapTab(); }},
        };
        for(Object[] a : acts){
            final Runnable r = (Runnable)a[1];
            Button b = mkBtn((String)a[0], v -> r.run());
            b.setTypeface(editorTypeface());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(38));
            lp.setMargins(dp(2),0,dp(2),0); trow.addView(b, lp);
        }
        tsv.addView(trow);
        panel.addView(tsv);
        mmScroll = new ScrollView(this);
        mmScroll.setBackgroundColor(t.bg);
        mmList = new LinearLayout(this);
        mmList.setOrientation(LinearLayout.VERTICAL);
        mmList.setPadding(dp(8),dp(10),dp(8),dp(24));
        mmScroll.addView(mmList);
        panel.addView(mmScroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        TextView foot = mkLabel(L(
            "Ketuk node = pilih • ketuk 2x = edit • perubahan langsung masuk teks tab",
            "Tap node = select • double-tap = edit • edits sync to the text tab"),
            11, t.dim, false);
        foot.setBackgroundColor(t.chrome);
        foot.setPadding(dp(10),dp(6),dp(10),dp(6));
        panel.addView(foot);
        mmOverlay = panel;
        rootFrame.addView(panel, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        renderMindmap();
    }
    void closeMindmap(){
        mmOpen = false;
        if(mmOverlay != null){ rootFrame.removeView(mmOverlay); mmOverlay = null; }
        updateGutter(); updateStatus(); rebuildTabs(); scheduleHighlight();
    }
    void renderMindmap(){
        if(!mmOpen || mmList == null) return;
        Theme t = th();
        if(mmTitle != null) mmTitle.setText("Mindmap Teks — " + doc().name);
        mmVisible.clear();
        for(MNode r : mmRoots) mmFlatten(r);
        if(mmSel >= mmVisible.size()) mmSel = Math.max(0, mmVisible.size()-1);
        mmList.removeAllViews();
        int[] colors = mmColors();
        for(int i=0;i<mmVisible.size();i++){
            final int idx = i; MNode n = mmVisible.get(i);
            String prefix = mmPrefix(n);
            String suffix = (mmCollapsed.contains(mmPath(n)) && !n.children.isEmpty())
                ? "  [+" + mmCountDesc(n) + "]" : "";
            String full = prefix + n.text + suffix;
            SpannableString ss = new SpannableString(full);
            int branchColor = colors[Math.min(n.level, colors.length-1)];
            ss.setSpan(new ForegroundColorSpan(branchColor), 0, prefix.length(),
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            if(n.level == 0){
                ss.setSpan(new ForegroundColorSpan(branchColor), prefix.length(),
                    prefix.length() + n.text.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                ss.setSpan(new android.text.style.StyleSpan(Typeface.BOLD),
                    0, full.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            if(!suffix.isEmpty())
                ss.setSpan(new ForegroundColorSpan(t.dim),
                    prefix.length() + n.text.length(), full.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            TextView row = new TextView(this);
            row.setText(ss);
            row.setTypeface(editorTypeface());
            row.setTextSize(fontSize);
            row.setTextColor(t.fg);
            row.setSingleLine(false);
            row.setPadding(dp(6),dp(5),dp(6),dp(5));
            row.setBackgroundColor(i == mmSel ? t.menuHl : Color.TRANSPARENT);
            row.setOnClickListener(v -> {
                long now = System.currentTimeMillis();
                if(idx == mmLastTapIdx && now - mmLastTap < 350){ mmSel = idx; mmEdit(); }
                else { mmSel = idx; renderMindmap(); }
                mmLastTap = now; mmLastTapIdx = idx;
            });
            row.setOnLongClickListener(v -> { mmSel = idx; mmFold(); return true; });
            mmList.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            if(i == mmSel){
                final View selRow = row;
                mmScroll.post(() -> mmScroll.smoothScrollTo(0,
                    Math.max(0, selRow.getTop() - dp(80))));
            }
        }
    }
    MNode mmSelected(){
        if(mmVisible.isEmpty()) return null;
        return mmVisible.get(Math.max(0, Math.min(mmSel, mmVisible.size()-1)));
    }
    void mmSync(String selectPath){
        String text = serializeMindmap();
        suppress = true; editor.setText(text); suppress = false;
        doc().dirty = true;
        if(doc().lang.equals("Plain Text")) doc().lang = "Markdown";
        mmRoots = parseMindmap(text);
        mmVisible.clear();
        for(MNode r : mmRoots) mmFlatten(r);
        if(selectPath != null){
            MNode target = mmByPath(selectPath);
            if(target != null){
                // buka leluhur yang terlipat
                MNode p = target.parent;
                while(p != null){ mmCollapsed.remove(mmPath(p)); p = p.parent; }
                mmVisible.clear();
                for(MNode r : mmRoots) mmFlatten(r);
                int idx = mmVisible.indexOf(target);
                if(idx >= 0) mmSel = idx;
            }
        }
        rebuildTabs(); updateGutter(); updateStatus();
        scheduleHighlight(); scheduleSessionSave();
        renderMindmap();
    }
    void mmPrompt(String title, String initial, final Consumer<String> ok){
        final EditText in = new EditText(this);
        in.setText(initial); in.setSelection(initial.length());
        in.setSingleLine(true);
        new AlertDialog.Builder(this).setTitle(title).setView(in)
            .setPositiveButton("OK", (di,w) -> {
                String v = in.getText().toString().trim();
                if(!v.isEmpty()) ok.accept(v);
            }).setNegativeButton(L("Batal","Cancel"), null).show();
    }
    void mmAdd(boolean child){
        final MNode sel = mmSelected(); if(sel == null) return;
        mmPrompt(child ? L("Node anak baru","New child node")
                       : L("Node saudara baru","New sibling node"),
            L("Node baru","New node"), v -> {
                MNode node = new MNode(v, 0);
                String path;
                if(child){
                    node.parent = sel; node.level = sel.level + 1;
                    sel.children.add(node);
                    mmCollapsed.remove(mmPath(sel));
                    path = mmPath(node);
                } else if(sel.parent == null){
                    node.level = 0;
                    mmRoots.add(mmRoots.indexOf(sel) + 1, node);
                    path = mmPath(node);
                } else {
                    node.parent = sel.parent; node.level = sel.level;
                    sel.parent.children.add(sel.parent.children.indexOf(sel) + 1, node);
                    path = mmPath(node);
                }
                mmSync(path);
            });
    }
    void mmEdit(){
        final MNode sel = mmSelected(); if(sel == null) return;
        mmPrompt(L("Edit node","Edit node"), sel.text, v -> {
            String path = mmPath(sel); sel.text = v; mmSync(path);
        });
    }
    void mmDelete(){
        final MNode sel = mmSelected(); if(sel == null) return;
        if(sel.level == 0 && mmRoots.size() == 1){
            toast(L("Root terakhir tidak bisa dihapus","Cannot delete the last root"));
            return;
        }
        Runnable del = () -> {
            ArrayList<MNode> sibs = sel.parent == null ? mmRoots : sel.parent.children;
            int idx = sibs.indexOf(sel);
            sibs.remove(sel);
            String path = sel.parent != null ? mmPath(sel.parent)
                : String.valueOf(Math.max(0, idx - 1));
            mmSync(path);
        };
        if(!sel.children.isEmpty()){
            new AlertDialog.Builder(this)
                .setTitle(L("Hapus node + cabangnya?","Delete node + branch?"))
                .setMessage(sel.text + " (+" + mmCountDesc(sel) + ")")
                .setPositiveButton(L("Hapus","Delete"), (di,w) -> del.run())
                .setNegativeButton(L("Batal","Cancel"), null).show();
        } else del.run();
    }
    void mmFold(){
        MNode sel = mmSelected(); if(sel == null || sel.children.isEmpty()) return;
        String path = mmPath(sel);
        if(mmCollapsed.contains(path)) mmCollapsed.remove(path);
        else mmCollapsed.add(path);
        renderMindmap();
    }
    void mmMove(int dir){
        MNode sel = mmSelected(); if(sel == null) return;
        ArrayList<MNode> sibs = sel.parent == null ? mmRoots : sel.parent.children;
        int idx = sibs.indexOf(sel), to = idx + dir;
        if(to < 0 || to >= sibs.size()) return;
        sibs.remove(idx); sibs.add(to, sel);
        mmSync(mmPath(sel));
    }
    void mmIndent(int dir){
        MNode sel = mmSelected(); if(sel == null) return;
        if(dir > 0){
            ArrayList<MNode> sibs = sel.parent == null ? mmRoots : sel.parent.children;
            int idx = sibs.indexOf(sel);
            if(idx == 0){ toast(L("Tidak ada node di atasnya","No node above")); return; }
            MNode newParent = sibs.get(idx - 1);
            sibs.remove(sel);
            sel.parent = newParent;
            newParent.children.add(sel);
            mmCollapsed.remove(mmPath(newParent));
            mmSync(mmPath(sel));
        } else {
            if(sel.parent == null) return;
            MNode par = sel.parent;
            par.children.remove(sel);
            ArrayList<MNode> dest = par.parent == null ? mmRoots : par.parent.children;
            sel.parent = par.parent;
            dest.add(dest.indexOf(par) + 1, sel);
            mmSync(mmPath(sel));
        }
    }
    void mmSearch(){
        mmPrompt(L("Cari node","Search node"), mmSearch, v -> {
            mmSearch = v;
            // cari di semua node (termasuk terlipat), mulai setelah pilihan sekarang
            ArrayList<MNode> all = new ArrayList<MNode>();
            for(MNode r : mmRoots) mmCollect(r, all);
            int start = 0;
            MNode sel = mmSelected();
            if(sel != null) start = all.indexOf(sel) + 1;
            for(int k=0;k<all.size();k++){
                MNode n = all.get((start + k) % all.size());
                if(n.text.toLowerCase().contains(v.toLowerCase())){
                    MNode p = n.parent;
                    while(p != null){ mmCollapsed.remove(mmPath(p)); p = p.parent; }
                    mmVisible.clear();
                    for(MNode r : mmRoots) mmFlatten(r);
                    int idx = mmVisible.indexOf(n);
                    if(idx >= 0) mmSel = idx;
                    renderMindmap();
                    return;
                }
            }
            toast(L("Tidak ditemukan","Not found"));
        });
    }
    void mmCollect(MNode n, ArrayList<MNode> out){
        out.add(n);
        for(MNode c : n.children) mmCollect(c, out);
    }
    void mmCopy(){
        ClipboardManager cm = (ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("Mindmap", mmTreeText()));
        toast(L("Mindmap teks disalin","Text mindmap copied"));
    }
    void mmShare(){
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT, doc().name + " — Mindmap");
        i.putExtra(Intent.EXTRA_TEXT, mmTreeText());
        startActivity(Intent.createChooser(i, L("Bagikan Mindmap","Share Mindmap")));
    }
    void pickFont(){
        String[] names = new String[FONT_NAMES.length];
        for(int i=0;i<FONT_NAMES.length;i++)
            names[i] = (i == fontFamily ? "✓ " : "   ") + FONT_NAMES[i];
        new AlertDialog.Builder(this).setTitle(L("Font Editor","Editor Font"))
            .setItems(names, (di,w) -> { fontFamily = w; applySettings();
                toast(FONT_NAMES[w]); }).show();
    }

    void gotoLine(){
        final EditText in = new EditText(this);
        in.setInputType(InputType.TYPE_CLASS_NUMBER); in.setHint("Nomor baris");
        new AlertDialog.Builder(this).setTitle("Ke Baris").setView(in)
            .setPositiveButton("Pergi", (di,w) -> {
                try{
                    int target = Integer.parseInt(in.getText().toString());
                    String text = editor.getText().toString();
                    int line = 1, pos = 0;
                    while(line < target && pos < text.length()){
                        int nl = text.indexOf('\n', pos);
                        if(nl < 0){ pos = text.length(); break; }
                        pos = nl + 1; line++;
                    }
                    editor.requestFocus(); editor.setSelection(pos);
                    scrollToPos(pos); updateStatus(); highlightCurLine();
                }catch(Exception e){ toast("Nomor baris tidak valid"); }
            }).setNegativeButton("Batal", null).show();
    }
    void pickLanguage(){
        new AlertDialog.Builder(this).setTitle("Bahasa / Syntax")
            .setItems(LANGS, (di,w) -> { doc().lang = LANGS[w]; updateStatus(); scheduleHighlight(); scheduleSessionSave(); }).show();
    }
    void pickTheme(){
        String[] names = new String[THEMES.length];
        for(int i=0;i<THEMES.length;i++) names[i] = THEMES[i].name;
        new AlertDialog.Builder(this).setTitle("Tema")
            .setItems(names, (di,w) -> { themeIdx = w; saveSettings(); rebuildUiPreserving(); }).show();
    }
    void shareText(){
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT, doc().name);
        i.putExtra(Intent.EXTRA_TEXT, editor.getText().toString());
        startActivity(Intent.createChooser(i, "Bagikan"));
    }
    void about(){
        new AlertDialog.Builder(this).setTitle("Notepad-- v5")
            .setMessage("Kebalikan Notepad++ 😄 Editor teks & kode gaya Notepad++ untuk Android.\n\n"
                + "UI klasik Notepad++: menu bar, toolbar, tab kotak, status bar, "
                + "Preferences lengkap. Multi-tab, syntax highlighting 13 bahasa, "
                + "cari & ganti, tema Dark Mode/Light/Monokai.\n\n"
                + "Sesi autosave ala Notepad++: semua tab dan ketikan tersimpan otomatis, "
                + "buka lagi langsung nongol. File asli baru berubah setelah Simpan manual.\n\n"
                + "Dibuat untuk crismas. Bukan Notepad++ asli — tanpa plugin, makro, "
                + "code folding dan plugin. Mindmap teks + pilihan font editor ada di menu Lihat.")
            .setPositiveButton("OK", null).show();
    }
    @Override public void onBackPressed(){
        if(mmOpen){ closeMindmap(); return; }
        if(prefsOpen){ closePreferences(); return; }
        if(findBar.getVisibility() == View.VISIBLE){ findBar.setVisibility(View.GONE); return; }
        // Ala Notepad++: keluar tanpa dialog, sesi autosave dipulihkan saat dibuka lagi.
        saveSessionNow();
        finish();
    }
}
