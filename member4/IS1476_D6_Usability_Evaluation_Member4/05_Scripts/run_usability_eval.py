"""
IS 1476 - D6 Usability evaluation: instrumented task execution against the real running system.
Starts the system (fresh state per task), drives it through Chromium exactly as a student would
(sign in link -> click Add/Drop), and records clicks, page loads, elapsed time, notice text,
and screenshots. Output: ../data/*.json|csv, ../evidence/*.png

Run:  python3 run_usability_eval.py <path-to-StudentRegistration_student_build>
"""
import sys, os, json, time, subprocess, socket, re, statistics, csv
from playwright.sync_api import sync_playwright

ROOT = os.path.abspath(sys.argv[1])
HERE = os.path.dirname(os.path.abspath(__file__))
EVID = os.path.join(HERE, "..", "evidence"); DATA = os.path.join(HERE, "..", "data")
os.makedirs(EVID, exist_ok=True); os.makedirs(DATA, exist_ok=True)

def free_port():
    s = socket.socket(); s.bind(("127.0.0.1", 0)); p = s.getsockname()[1]; s.close(); return p

class Server:
    def __init__(self, data=None): self.data = data or os.path.join(ROOT, "data")
    def __enter__(self):
        subprocess.run(["javac", "-d", "/tmp/d6out", *[os.path.join(ROOT, "src/registration", f) for f in os.listdir(os.path.join(ROOT, "src/registration")) if f.endswith(".java")]],
                       check=True, capture_output=True) if not os.path.exists("/tmp/d6out/registration") else None
        self.port = free_port()
        self.p = subprocess.Popen(["java", "-cp", "/tmp/d6out", "registration.Main", self.data, str(self.port)],
                                  stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, text=True)
        for _ in range(100):
            try: socket.create_connection(("127.0.0.1", self.port), 0.1).close(); break
            except OSError: time.sleep(0.1)
        self.url = f"http://localhost:{self.port}"
        return self
    def __exit__(self, *a):
        self.p.terminate(); self.p.wait()

def notice(page):
    el = page.query_selector(".notice")
    return (el.inner_text().strip(), "error" if "error" in (el.get_attribute("class") or "") else "ok") if el else (None, None)

class Task:
    """Counts what a student has to do: page loads, clicks, elapsed time."""
    def __init__(self, page, name):
        self.page, self.name = page, name
        self.clicks = 0; self.loads = 0; self.t0 = time.perf_counter(); self.log = []
        page.on("load", lambda: setattr(self, "loads", self.loads + 1))
    def click(self, locator, label):
        t = time.perf_counter(); self.clicks += 1
        with self.page.expect_navigation():
            locator.click()
        self.page.wait_for_selector("h1")
        self.log.append({"step": label, "ms": round((time.perf_counter() - t) * 1000, 1), "notice": notice(self.page)[0]})
    def elapsed(self): return round(time.perf_counter() - self.t0, 3)

def sign_in(task, base, name):
    task.page.goto(base); task.page.wait_for_selector("h1")
    task.click(task.page.locator("a", has_text=name), f"sign in as {name}")

def row(page, section_id):
    return page.locator("tr", has=page.locator("button", has_text="Add")).filter(has_text=section_id)

def add(task, section_id):
    task.click(row(task.page, section_id).locator("button"), f"Add {section_id}")
    return notice(task.page)

def drop(task, section_id):
    task.click(task.page.locator("tr", has=task.page.locator("button", has_text="Drop")).filter(has_text=section_id).locator("button"), f"Drop {section_id}")
    return notice(task.page)

def seats(page, section_id):
    return row(page, section_id).locator("td").nth(5).inner_text().strip()

results = {}
with sync_playwright() as pw:
    browser = pw.chromium.launch()
    def new_page(srv, w=1280, h=720, **kw):
        ctx = browser.new_context(viewport={"width": w, "height": h}, device_scale_factor=1, **kw)
        return ctx, ctx.new_page()

    # ---------------------------------------------------------------- T1 eligible add
    with Server() as s:
        ctx, pg = new_page(s); t = Task(pg, "T1"); sign_in(t, s.url, "Sara Al-Dosari")
        pg.screenshot(path=f"{EVID}/S2_student_page_desktop.png", full_page=True)
        before = seats(pg, "IS1476-01"); n = add(t, "IS1476-01"); after = seats(pg, "IS1476-01")
        pg.screenshot(path=f"{EVID}/S3_T1_success.png")
        results["T1"] = dict(task="Sara adds IS1476-01 (eligible)", clicks=t.clicks, loads=t.loads, seconds=t.elapsed(), notice=n, seats_before=before, seats_after=after,
                             schedule_rows=pg.locator("tr", has=pg.locator("button", has_text="Drop")).count(), log=t.log)
        ctx.close()

    # ---------------------------------------------------------------- T2 refusal - prerequisite (Abdullah)
    with Server() as s:
        ctx, pg = new_page(s); t = Task(pg, "T2"); sign_in(t, s.url, "Abdullah Al-Ghamdi")
        page_text_before = pg.inner_text("body")
        n = add(t, "IS1474-01")
        pg.screenshot(path=f"{EVID}/S4_T2_generic_refusal.png")
        body = pg.inner_text("body")
        # can the student find their completed courses / the missing prerequisite anywhere on the page?
        results["T2"] = dict(task="Abdullah adds IS1474-01 (prerequisite IS1220 missing) and must say why it failed", clicks=t.clicks, loads=t.loads, seconds=t.elapsed(), notice=n,
                             prerequisite_shown_in_notice=("IS1220" in n[0]), completed_courses_listed_on_page=("IS1130" in body.split("Offered sections")[0] or "CS1140" in body.split("Offered sections")[0]),
                             prereq_column_value=row(pg, "IS1474-01").locator("td").nth(3).inner_text().strip(), log=t.log)
        ctx.close()

    # ---------------------------------------------------------------- T3 back-to-back sessions (Sara)
    with Server() as s:
        ctx, pg = new_page(s); t = Task(pg, "T3"); sign_in(t, s.url, "Sara Al-Dosari")
        a = add(t, "IS1382-01"); b = add(t, "IS1341-01")
        pg.screenshot(path=f"{EVID}/S5_T3_back_to_back.png")
        results["T3"] = dict(task="Sara adds IS1382-01 (10:00-10:50) then IS1341-01 (10:50-11:40)", clicks=t.clicks, loads=t.loads, seconds=t.elapsed(), first=a, second=b, log=t.log)
        ctx.close()

    # ---------------------------------------------------------------- T4 build an 18-credit schedule (Sara)
    with Server() as s:
        ctx, pg = new_page(s); t = Task(pg, "T4"); sign_in(t, s.url, "Sara Al-Dosari")
        outs = []
        for sec in ["IS1476-01", "IS1474-01", "IS1372-01", "IS1478-01", "IS1489-01", "IS1337-01"]:
            outs.append((sec, add(t, sec)))
        limit_line = pg.locator("p", has_text="Registered credit hours").inner_text()
        pg.screenshot(path=f"{EVID}/S6_T4_credit_limit.png", full_page=True)
        results["T4"] = dict(task="Sara builds a legal 18-credit schedule (limit shown: 18)", clicks=t.clicks, loads=t.loads, seconds=t.elapsed(), outcomes=outs, credit_line=limit_line, log=t.log)
        ctx.close()

    # ---------------------------------------------------------------- T5 drop (Sara)
    with Server() as s:
        ctx, pg = new_page(s); t = Task(pg, "T5"); sign_in(t, s.url, "Sara Al-Dosari")
        add(t, "IS1476-01"); seat_in = seats(pg, "IS1476-01")
        confirm_seen = {"dialog": False}
        pg.on("dialog", lambda d: (confirm_seen.__setitem__("dialog", True), d.dismiss()))
        c0 = t.clicks; n = drop(t, "IS1476-01"); seat_out = seats(pg, "IS1476-01")
        pg.screenshot(path=f"{EVID}/S7_T5_drop.png")
        results["T5"] = dict(task="Sara drops IS1476-01", clicks_for_drop=t.clicks - c0, notice=n, confirmation_dialog_shown=confirm_seen["dialog"], seats_when_registered=seat_in, seats_after_drop=seat_out, log=t.log)
        ctx.close()

    # ---------------------------------------------------------------- T6 full section (Reem takes last seat, Turki tries)
    with Server() as s:
        ctx, pg = new_page(s); t = Task(pg, "T6"); sign_in(t, s.url, "Reem Al-Qahtani")
        r = add(t, "IS1476-02")
        ctx.close()
        ctx, pg = new_page(s); t = Task(pg, "T6b"); sign_in(t, s.url, "Turki Al-Otaibi")
        label = seats(pg, "IS1476-02"); btn_enabled = row(pg, "IS1476-02").locator("button").is_enabled()
        n = add(t, "IS1476-02")
        pg.screenshot(path=f"{EVID}/S8_T6_full_section.png")
        results["T6"] = dict(task="Turki adds IS1476-02 after Reem took the last seat", reem=r, seats_label_shown=label, add_button_enabled=btn_enabled, notice=n, clicks=t.clicks, seconds=t.elapsed(), log=t.log)
        # stale notice: reload the page, is the old notice still shown?
        pg.reload(); results["T6"]["notice_after_reload"] = notice(pg)[0]
        ctx.close()

    # ---------------------------------------------------------------- T7 feedback visibility / scroll position (Sara, bottom row)
    with Server() as s:
        ctx, pg = new_page(s, 1280, 720); t = Task(pg, "T7"); sign_in(t, s.url, "Sara Al-Dosari")
        target = row(pg, "IS1478-02"); target.scroll_into_view_if_needed()
        y_before = pg.evaluate("window.scrollY"); height = pg.evaluate("document.documentElement.scrollHeight")
        notice_pos_before = pg.query_selector(".notice")
        n = add(t, "IS1478-02")
        y_after = pg.evaluate("window.scrollY")
        # where is the row the student just pressed, relative to the viewport after the reload?
        box = row(pg, "IS1478-02").bounding_box()
        results["T7"] = dict(task="Sara adds the last row (IS1478-02) of the 15-row list", page_height_px=height, viewport_h=720, scrollY_before=y_before, scrollY_after=y_after,
                             pressed_row_top_after=round(box["y"]), pressed_row_visible_after=(box["y"] + box["height"]) <= 720, notice=n)
        ctx.close()

    # ---------------------------------------------------------------- T8 responsiveness (N2 as perceived by the student)
    with Server() as s:
        ctx, pg = new_page(s)
        ms = []; rows = []
        for sid in ["440101", "440102", "440103", "440104", "440105", "440106"]:
            pg.goto(f"{s.url}/student?id={sid}"); pg.wait_for_selector("h1")
            for sec in [r.inner_text().split("\t")[0] for r in pg.locator("tr", has=pg.locator("button", has_text="Add")).all()]:
                btn = row(pg, sec).locator("button")
                seat_b = seats(pg, sec)
                t0 = time.perf_counter()
                with pg.expect_navigation(): btn.click()
                pg.wait_for_selector(".notice, h1")
                pg.wait_for_function("document.readyState==='complete'")
                dt = (time.perf_counter() - t0) * 1000
                n = notice(pg); ms.append(dt); seat_a = seats(pg, sec)
                rows.append((sid, sec, n[1], n[0], seat_b, seat_a, round(dt, 1)))
        ok = [r[6] for r in rows if r[2] == "ok"]; err = [r[6] for r in rows if r[2] == "error"]
        msgs = {}
        for r in rows: msgs[(r[2], r[3])] = msgs.get((r[2], r[3]), 0) + 1
        taken = lambda lab: int(lab.split(" of ")[0])
        leak = [r for r in rows if r[2] == "error" and taken(r[5]) != taken(r[4])]
        srt = sorted(ms)
        results["T8"] = dict(attempts=len(ms), accepted=len(ok), rejected=len(err), max_ms=round(max(ms), 1), mean_ms=round(statistics.mean(ms), 1), median_ms=round(statistics.median(ms), 1),
                             p95_ms=round(srt[int(0.95 * len(srt)) - 1], 1), over_2000=sum(1 for m in ms if m > 2000), distinct_messages={f"{k[0]}: {k[1]}": v for k, v in msgs.items()}, refusals_that_changed_displayed_seats=len(leak), max_accepted_ms=round(max(ok), 1) if ok else None, max_rejected_ms=round(max(err), 1) if err else None)
        with open(f"{DATA}/response_times.csv", "w", newline="") as f:
            w = csv.writer(f); w.writerow(["student", "section", "outcome", "notice_text", "seats_free_before", "seats_free_after", "ms_click_to_result"]); w.writerows(rows)
        ctx.close()

    # ---------------------------------------------------------------- T9 static interface checks (desktop + phone + offline)
    with Server() as s:
        ctx, pg = new_page(s); reqs = []
        pg.on("request", lambda r: reqs.append(r.url))
        pg.goto(s.url + "/student?id=440102"); pg.wait_for_selector("h1")
        checks = pg.evaluate("""() => {
          const q = s => [...document.querySelectorAll(s)];
          const btns = q('button');
          const sectionBtns = q('h2 ~ table button');
          const labelled = btns.filter(b => b.getAttribute('aria-label') || b.getAttribute('title')).length;
          return {
            lang: document.documentElement.getAttribute('lang'),
            viewport_meta: !!document.querySelector('meta[name=viewport]'),
            title: document.title,
            h1: q('h1').length, h2: q('h2').length,
            buttons: btns.length, buttons_with_accessible_context: labelled,
            distinct_button_labels: [...new Set(btns.map(b => b.innerText.trim()))],
            th_scope: q('th').filter(t => t.getAttribute('scope')).length, th_total: q('th').length,
            table_captions: q('caption').length,
            notice_has_alert_role: false,
            sections_rows: q('h2:nth-of-type(2) ~ table tr').length,
          }}""")
        external = [u for u in reqs if not u.startswith(s.url)]
        # phone emulation: no viewport meta => layout viewport 980px, shrunk to fit
        mctx = browser.new_context(**pw.devices["iPhone 13"]); mp = mctx.new_page(); mp.goto(s.url + "/student?id=440102"); mp.wait_for_selector("h1")
        phone = mp.evaluate("() => ({innerWidth: window.innerWidth, docWidth: document.documentElement.scrollWidth, textPx: parseFloat(getComputedStyle(document.querySelector('td')).fontSize), buttonH: document.querySelector('button').getBoundingClientRect().height, buttonW: document.querySelector('button').getBoundingClientRect().width})")
        scale = 390 / max(phone["docWidth"], phone["innerWidth"]); phone["scale"] = round(scale, 3); phone["effective_text_px"] = round(phone["textPx"] * scale, 1); phone["effective_button_px"] = [round(phone["buttonW"] * scale, 1), round(phone["buttonH"] * scale, 1)]
        mp.screenshot(path=f"{EVID}/S9_phone_view.png")
        results["T9"] = dict(static=checks, external_requests=external, phone=phone)
        # button hit-target size on desktop
        bb = pg.locator("button").first.bounding_box(); results["T9"]["button_px"] = [round(bb["width"], 1), round(bb["height"], 1)]
        pg.goto(s.url); pg.screenshot(path=f"{EVID}/S1_home.png", full_page=True)
        results["T9"]["home_title"] = pg.title()
        # keyboard: tab order from top, count tabs to reach the Add button of the 15th section
        pg.goto(s.url + "/student?id=440102"); n_tabs = 0
        while n_tabs < 80:
            pg.keyboard.press("Tab"); n_tabs += 1
            focus = pg.evaluate("(()=>{const e=document.activeElement;return e&&e.closest('tr')?e.closest('tr').innerText.split('\\t')[0]:''})()")
            if focus.startswith("IS1478-02"): break
        results["T9"]["tabs_to_last_add_button"] = n_tabs
        ctx.close(); mctx.close()
    # ---------------------------------------------------------------- T10 a refused DROP also says "Registration failed."
    import shutil, tempfile
    tmp = tempfile.mkdtemp(); shutil.copytree(os.path.join(ROOT, "data"), tmp, dirs_exist_ok=True)
    open(os.path.join(tmp, "term.txt"), "w").write("# NAME|START_DATE|ADD_DEADLINE|DROP_DEADLINE|TODAY\nUsability test term (drop closed)|2026-08-23|2026-12-30|2026-09-03|2026-09-05\n")
    with Server(tmp) as s:
        ctx, pg = new_page(s); t = Task(pg, "T10"); sign_in(t, s.url, "Sara Al-Dosari"); add(t, "IS1476-01"); n = drop(t, "IS1476-01")
        pg.screenshot(path=f"{EVID}/S10_T10_drop_refused.png")
        results["T10"] = dict(task="Sara drops IS1476-01 after the drop deadline (test data copy; data/ untouched)", notice=n, log=t.log)
        ctx.close()
    browser.close()

# ---------------------------------------------------------------- how many Add buttons are statically doomed (by the SPECIFICATION, not the code)
courses = {}; 
for l in open(os.path.join(ROOT, "data/courses.txt")):
    if l.startswith("#") or not l.strip(): continue
    c, _, _, p = l.strip().split("|"); courses[c] = [] if p == "-" else p.split(",")
secs = [l.split("|")[1] for l in open(os.path.join(ROOT, "data/sections.txt")) if l.strip() and not l.startswith("#")]
passC = {"A+", "A", "A-", "B+", "B", "B-", "C+", "C"}
static = {}
for l in open(os.path.join(ROOT, "data/students.txt")):
    if l.startswith("#") or not l.strip(): continue
    sid, name, gpa, cr, done = l.strip().split("|"); g = dict(x.split(":") for x in done.split(","))
    repeat = [c for c in secs if c in g and g[c] in passC]                       # R6.1
    prereq = [c for c in secs if c not in repeat and any(p not in g for p in courses[c])]  # R2.1 (any grade on file is D or better)
    static[sid] = dict(name=name, offered=len(secs), blocked_by_R6=len(repeat), blocked_by_R2=len(prereq), doomed=len(repeat) + len(prereq))
results["static_eligibility"] = static
results["static_eligibility_total"] = dict(buttons=sum(v["offered"] for v in static.values()), doomed=sum(v["doomed"] for v in static.values()))

# ---------------------------------------------------------------- contrast (WCAG 2.x relative luminance), colours taken from WebApp.page()
def lum(h):
    h = h.lstrip('#'); h = ''.join(c*2 for c in h) if len(h) == 3 else h
    r, g, b = [int(h[i:i+2], 16)/255 for i in (0, 2, 4)]
    f = lambda c: c/12.92 if c <= 0.03928 else ((c+0.055)/1.055)**2.4
    return 0.2126*f(r)+0.7152*f(g)+0.0722*f(b)
def cr(a, b):
    la, lb = sorted([lum(a), lum(b)], reverse=True); return round((la+0.05)/(lb+0.05), 2)
results["contrast"] = {
  "muted text #666677 on white (class .muted, 14.4px)": cr("#666677", "#ffffff"),
  "body text #1b2430 on white": cr("#1b2430", "#ffffff"),
  "white on primary button #35506e": cr("#ffffff", "#35506e"),
  "body text on table header #eef1f6": cr("#1b2430", "#eef1f6"),
  "error notice border #e0a9a3 vs its fill #fdecea (non-text)": cr("#e0a9a3", "#fdecea"),
  "ok notice fill #e6f4ea vs error fill #fdecea (colour-only difference)": cr("#e6f4ea", "#fdecea"),
}

json.dump(results, open(f"{DATA}/task_results.json", "w"), indent=2, ensure_ascii=False)
print(json.dumps(results, indent=1, ensure_ascii=False)[:9000])
