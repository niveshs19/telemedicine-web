#!/usr/bin/env python3
"""
╔══════════════════════════════════════════════════════════════════════════════╗
║          TELEMEDICINE API — BASELINE / LOAD TEST SUITE                      ║
║                                                                              ║
║  100 Virtual Users  •  1 Minute Duration  •  Multiple Endpoints              ║
║                                                                              ║
║  Measures: RPS, Response Times (Avg/Min/Max/P50/P95/P99),                    ║
║            Error Rate, Per-Endpoint Breakdown                                ║
╚══════════════════════════════════════════════════════════════════════════════╝
"""

import json
import time
import threading
import statistics
import sys
import os
import urllib.request
import urllib.error
from concurrent.futures import ThreadPoolExecutor, as_completed
from collections import defaultdict
from datetime import datetime, timedelta

# Fix Windows console encoding for Unicode box-drawing characters
if sys.platform == "win32":
    os.system("")  # Enable ANSI/VT100 escape sequences
    sys.stdout.reconfigure(encoding='utf-8', errors='replace')

# ─────────────────────────── CONFIGURATION ───────────────────────────────────

BASE_URL = "http://localhost/telemedicine_api/api"

# Test parameters
VIRTUAL_USERS = 100          # Concurrent threads
TEST_DURATION_SECONDS = 60   # Run for 1 minute
RAMP_UP_SECONDS = 5          # Gradually ramp up users over 5 seconds

# Thresholds for PASS/FAIL
THRESHOLD_AVG_RESPONSE_MS = 500    # Average response time must be < 500ms
THRESHOLD_P95_RESPONSE_MS = 2000   # P95 must be < 2000ms
THRESHOLD_ERROR_RATE_PCT = 5.0     # Error rate must be < 5%
THRESHOLD_MIN_RPS = 10             # Must handle at least 10 req/sec

# ─────────────────────────── ENDPOINT DEFINITIONS ────────────────────────────

ENDPOINTS = [
    # ── GET endpoints (read-heavy, typical baseline traffic) ──
    {
        "name": "GET /doctor/get_dashboard_stats",
        "method": "GET",
        "url": f"{BASE_URL}/doctor/get_dashboard_stats.php?doctor_id=DOC1001",
        "weight": 20,  # Relative frequency weight
    },
    {
        "name": "GET /pharmacy/get_orders",
        "method": "GET",
        "url": f"{BASE_URL}/pharmacy/get_orders.php",
        "weight": 15,
    },
    {
        "name": "GET /pharmacy/get_inventory",
        "method": "GET",
        "url": f"{BASE_URL}/pharmacy/get_inventory.php",
        "weight": 15,
    },
    {
        "name": "GET /admin/users",
        "method": "GET",
        "url": f"{BASE_URL}/admin/users.php",
        "weight": 10,
    },
    {
        "name": "GET /doctor/get_pending_requests",
        "method": "GET",
        "url": f"{BASE_URL}/doctor/get_pending_requests.php?doctor_id=DOC1001",
        "weight": 15,
    },
    {
        "name": "GET /admin/get_pending_approvals",
        "method": "GET",
        "url": f"{BASE_URL}/admin/get_pending_approvals.php",
        "weight": 10,
    },
    # ── POST endpoints (write traffic) ──
    {
        "name": "POST /auth/login (valid)",
        "method": "POST",
        "url": f"{BASE_URL}/auth/login.php",
        "body": json.dumps({"id": "DOC1001", "password": "password123", "role": "DOCTOR"}),
        "weight": 10,
    },
    {
        "name": "POST /auth/login (invalid)",
        "method": "POST",
        "url": f"{BASE_URL}/auth/login.php",
        "body": json.dumps({"id": "FAKE_USER", "password": "wrong", "role": "PATIENT"}),
        "weight": 5,
    },
]

# ─────────────────────────── GLOBAL STATE ────────────────────────────────────

results_lock = threading.Lock()
all_results = []          # List of dicts: {endpoint, status, latency_ms, error, timestamp}
request_counter = 0
counter_lock = threading.Lock()
stop_event = threading.Event()

# ─────────────────────────── WEIGHTED SELECTION ──────────────────────────────

import random

def build_weighted_pool():
    """Build a list of endpoint indices weighted by their frequency."""
    pool = []
    for i, ep in enumerate(ENDPOINTS):
        pool.extend([i] * ep.get("weight", 1))
    return pool

WEIGHTED_POOL = build_weighted_pool()

def pick_endpoint():
    """Randomly pick an endpoint based on weights."""
    idx = random.choice(WEIGHTED_POOL)
    return ENDPOINTS[idx]

# ─────────────────────────── REQUEST SENDER ──────────────────────────────────

def send_request(endpoint):
    """Send a single HTTP request and return timing data."""
    global request_counter

    method = endpoint["method"]
    url = endpoint["url"]
    body = endpoint.get("body", None)

    start = time.perf_counter()
    status_code = 0
    error_msg = None

    try:
        if method == "GET":
            req = urllib.request.Request(url, method="GET")
        else:
            data = body.encode("utf-8") if body else None
            req = urllib.request.Request(url, data=data, method="POST")
            req.add_header("Content-Type", "application/json")

        req.add_header("User-Agent", "TelemedicineLoadTest/1.0")

        with urllib.request.urlopen(req, timeout=10) as response:
            status_code = response.status
            response.read()  # Consume body

    except urllib.error.HTTPError as e:
        status_code = e.code
        error_msg = f"HTTP {e.code}"
    except urllib.error.URLError as e:
        error_msg = str(e.reason)
    except Exception as e:
        error_msg = str(e)

    elapsed_ms = (time.perf_counter() - start) * 1000

    result = {
        "endpoint": endpoint["name"],
        "status": status_code,
        "latency_ms": elapsed_ms,
        "error": error_msg,
        "timestamp": time.time(),
    }

    with results_lock:
        all_results.append(result)

    with counter_lock:
        request_counter += 1

    return result

# ─────────────────────────── VIRTUAL USER WORKER ─────────────────────────────

def virtual_user(user_id):
    """Simulates a single virtual user sending requests continuously."""
    while not stop_event.is_set():
        endpoint = pick_endpoint()
        try:
            send_request(endpoint)
        except Exception:
            pass
        # Small random think time to simulate real user behavior (0-50ms)
        time.sleep(random.uniform(0, 0.05))

# ─────────────────────────── PROGRESS REPORTER ───────────────────────────────

def progress_reporter(start_time):
    """Prints live progress every 5 seconds."""
    while not stop_event.is_set():
        time.sleep(5)
        if stop_event.is_set():
            break
        elapsed = time.time() - start_time
        with counter_lock:
            count = request_counter
        rps = count / elapsed if elapsed > 0 else 0

        with results_lock:
            recent = [r for r in all_results if r["timestamp"] > time.time() - 5]
            errors = sum(1 for r in recent if r["error"] is not None)

        bar_width = 40
        progress = min(elapsed / TEST_DURATION_SECONDS, 1.0)
        filled = int(bar_width * progress)
        bar = "█" * filled + "░" * (bar_width - filled)

        print(f"\r  ┃ [{bar}] {progress*100:5.1f}% │ {count:,} reqs │ {rps:.0f} req/s │ last 5s errors: {errors}", end="", flush=True)

# ─────────────────────────── PERCENTILE HELPER ───────────────────────────────

def percentile(data, p):
    """Calculate the p-th percentile of a sorted list."""
    if not data:
        return 0
    k = (len(data) - 1) * (p / 100)
    f = int(k)
    c = f + 1
    if c >= len(data):
        return data[f]
    return data[f] + (k - f) * (data[c] - data[f])

# ─────────────────────────── REPORT GENERATOR ────────────────────────────────

def generate_report(start_time, end_time):
    """Generate and print a detailed load test report."""
    duration = end_time - start_time
    total_requests = len(all_results)
    successful = [r for r in all_results if r["error"] is None]
    failed = [r for r in all_results if r["error"] is not None]
    all_latencies = sorted([r["latency_ms"] for r in all_results])
    success_latencies = sorted([r["latency_ms"] for r in successful])

    rps = total_requests / duration if duration > 0 else 0
    error_rate = (len(failed) / total_requests * 100) if total_requests > 0 else 0

    # Overall stats
    avg_ms = statistics.mean(all_latencies) if all_latencies else 0
    min_ms = min(all_latencies) if all_latencies else 0
    max_ms = max(all_latencies) if all_latencies else 0
    median_ms = percentile(all_latencies, 50)
    p90_ms = percentile(all_latencies, 90)
    p95_ms = percentile(all_latencies, 95)
    p99_ms = percentile(all_latencies, 99)
    std_dev = statistics.stdev(all_latencies) if len(all_latencies) > 1 else 0

    # Per-endpoint breakdown
    endpoint_stats = defaultdict(lambda: {"count": 0, "errors": 0, "latencies": []})
    for r in all_results:
        ep = endpoint_stats[r["endpoint"]]
        ep["count"] += 1
        ep["latencies"].append(r["latency_ms"])
        if r["error"] is not None:
            ep["errors"] += 1

    # ── Print Report ──
    print("\n")
    print("=" * 90)
    print("║" + " " * 20 + "TELEMEDICINE API — LOAD TEST REPORT" + " " * 33 + "║")
    print("=" * 90)

    print(f"""
  ┌─────────────────────────────────────────────────────────────────────────────────────┐
  │  TEST CONFIGURATION                                                                 │
  ├─────────────────────────────────────────────────────────────────────────────────────┤
  │  Virtual Users:       {VIRTUAL_USERS:<10}                                                    │
  │  Duration:            {TEST_DURATION_SECONDS}s{' ' * 10}                                                   │
  │  Ramp-Up:             {RAMP_UP_SECONDS}s{' ' * 10}                                                    │
  │  Target Base URL:     {BASE_URL:<55} │
  │  Endpoints Tested:    {len(ENDPOINTS):<10}                                                    │
  │  Start Time:          {datetime.fromtimestamp(start_time).strftime('%Y-%m-%d %H:%M:%S'):<44} │
  │  End Time:            {datetime.fromtimestamp(end_time).strftime('%Y-%m-%d %H:%M:%S'):<44} │
  │  Actual Duration:     {duration:.2f}s{' ' * 53}│
  └─────────────────────────────────────────────────────────────────────────────────────┘
""")

    print("  ┌─────────────────────────────────────────────────────────────────────────────────────┐")
    print("  │  THROUGHPUT                                                                         │")
    print("  ├─────────────────────────────────────────────────────────────────────────────────────┤")
    print(f"  │  Total Requests:      {total_requests:>10,}                                                   │")
    print(f"  │  Successful:          {len(successful):>10,}                                                   │")
    print(f"  │  Failed:              {len(failed):>10,}                                                   │")
    print(f"  │  Requests/sec (RPS):  {rps:>10.1f}                                                   │")
    print(f"  │  Error Rate:          {error_rate:>9.2f}%                                                   │")
    print("  └─────────────────────────────────────────────────────────────────────────────────────┘")

    print()
    print("  ┌─────────────────────────────────────────────────────────────────────────────────────┐")
    print("  │  RESPONSE TIMES (ms)                                                                │")
    print("  ├─────────────────────────────────────────────────────────────────────────────────────┤")
    print(f"  │  Minimum:             {min_ms:>10.1f} ms                                                │")
    print(f"  │  Average:             {avg_ms:>10.1f} ms                                                │")
    print(f"  │  Median (P50):        {median_ms:>10.1f} ms                                                │")
    print(f"  │  P90:                 {p90_ms:>10.1f} ms                                                │")
    print(f"  │  P95:                 {p95_ms:>10.1f} ms                                                │")
    print(f"  │  P99:                 {p99_ms:>10.1f} ms                                                │")
    print(f"  │  Maximum:             {max_ms:>10.1f} ms                                                │")
    print(f"  │  Std Deviation:       {std_dev:>10.1f} ms                                                │")
    print("  └─────────────────────────────────────────────────────────────────────────────────────┘")

    # Response time distribution histogram
    print()
    print("  ┌─────────────────────────────────────────────────────────────────────────────────────┐")
    print("  │  RESPONSE TIME DISTRIBUTION                                                         │")
    print("  ├─────────────────────────────────────────────────────────────────────────────────────┤")

    buckets = [
        ("< 100ms", 0, 100),
        ("100-250ms", 100, 250),
        ("250-500ms", 250, 500),
        ("500ms-1s", 500, 1000),
        ("1s-2s", 1000, 2000),
        ("2s-5s", 2000, 5000),
        ("> 5s", 5000, float("inf")),
    ]

    for label, lo, hi in buckets:
        count = sum(1 for l in all_latencies if lo <= l < hi)
        pct = (count / total_requests * 100) if total_requests > 0 else 0
        bar_len = int(pct / 2)
        bar = "▓" * bar_len
        print(f"  │  {label:>10}  │ {bar:<40} {count:>6} ({pct:5.1f}%) │")

    print("  └─────────────────────────────────────────────────────────────────────────────────────┘")

    # Per-endpoint breakdown
    print()
    print("  ┌─────────────────────────────────────────────────────────────────────────────────────┐")
    print("  │  PER-ENDPOINT BREAKDOWN                                                             │")
    print("  ├──────────────────────────────────────┬────────┬────────┬────────┬────────┬──────────┤")
    print("  │  Endpoint                             │  Count │ Errors │ Avg ms │ P95 ms │  RPS     │")
    print("  ├──────────────────────────────────────┼────────┼────────┼────────┼────────┼──────────┤")

    for name, stats in sorted(endpoint_stats.items()):
        ep_avg = statistics.mean(stats["latencies"]) if stats["latencies"] else 0
        ep_sorted = sorted(stats["latencies"])
        ep_p95 = percentile(ep_sorted, 95)
        ep_rps = stats["count"] / duration if duration > 0 else 0
        ep_name = name[:36].ljust(36)
        print(f"  │  {ep_name} │ {stats['count']:>6} │ {stats['errors']:>6} │ {ep_avg:>6.0f} │ {ep_p95:>6.0f} │ {ep_rps:>7.1f}  │")

    print("  └──────────────────────────────────────┴────────┴────────┴────────┴────────┴──────────┘")

    # Error details
    if failed:
        print()
        print("  ┌─────────────────────────────────────────────────────────────────────────────────────┐")
        print("  │  ERROR SUMMARY                                                                      │")
        print("  ├─────────────────────────────────────────────────────────────────────────────────────┤")

        error_types = defaultdict(int)
        for r in failed:
            error_types[r["error"]] += 1

        for err, count in sorted(error_types.items(), key=lambda x: -x[1]):
            err_display = str(err)[:60]
            print(f"  │  {err_display:<62} x {count:>5} │")

        print("  └─────────────────────────────────────────────────────────────────────────────────────┘")

    # Throughput over time (10-second buckets)
    print()
    print("  ┌─────────────────────────────────────────────────────────────────────────────────────┐")
    print("  │  THROUGHPUT OVER TIME (10s intervals)                                                │")
    print("  ├──────────────┬───────────┬───────────┬───────────┬──────────────────────────────────┤")
    print("  │  Interval    │  Requests │    RPS    │  Avg (ms) │  Chart                           │")
    print("  ├──────────────┼───────────┼───────────┼───────────┼──────────────────────────────────┤")

    interval_size = 10
    num_intervals = int(duration / interval_size) + 1

    for i in range(min(num_intervals, 7)):  # cap at 7 intervals (70s)
        t_start = start_time + i * interval_size
        t_end = t_start + interval_size
        interval_results = [r for r in all_results if t_start <= r["timestamp"] < t_end]
        i_count = len(interval_results)
        i_rps = i_count / interval_size if interval_size > 0 else 0
        i_avg = statistics.mean([r["latency_ms"] for r in interval_results]) if interval_results else 0
        bar_len = int(i_rps / 5)  # scale bar
        bar = "█" * min(bar_len, 30)
        label = f"{i*interval_size:>3}s-{(i+1)*interval_size:>3}s"
        print(f"  │  {label}   │ {i_count:>9} │ {i_rps:>9.1f} │ {i_avg:>9.1f} │  {bar:<30} │")

    print("  └──────────────┴───────────┴───────────┴───────────┴──────────────────────────────────┘")

    # ── PASS/FAIL Criteria ──
    print()
    print("  ┌─────────────────────────────────────────────────────────────────────────────────────┐")
    print("  │  PASS / FAIL CRITERIA                                                               │")
    print("  ├──────────────────────────────────────────────────────────────────────┬──────────────┤")

    checks = [
        (f"Avg Response Time < {THRESHOLD_AVG_RESPONSE_MS}ms", avg_ms < THRESHOLD_AVG_RESPONSE_MS, f"{avg_ms:.0f}ms"),
        (f"P95 Response Time < {THRESHOLD_P95_RESPONSE_MS}ms", p95_ms < THRESHOLD_P95_RESPONSE_MS, f"{p95_ms:.0f}ms"),
        (f"Error Rate < {THRESHOLD_ERROR_RATE_PCT}%", error_rate < THRESHOLD_ERROR_RATE_PCT, f"{error_rate:.2f}%"),
        (f"RPS > {THRESHOLD_MIN_RPS}", rps > THRESHOLD_MIN_RPS, f"{rps:.1f}"),
    ]

    all_passed = True
    for desc, passed, actual in checks:
        icon = "✅ PASS" if passed else "❌ FAIL"
        if not passed:
            all_passed = False
        desc_padded = f"{desc} (actual: {actual})"
        print(f"  │  {icon}  {desc_padded:<60} │")

    print("  ├──────────────────────────────────────────────────────────────────────┴──────────────┤")
    if all_passed:
        print("  │                        🏆  OVERALL RESULT:  PASS  🏆                                │")
    else:
        print("  │                        🚨  OVERALL RESULT:  FAIL  🚨                                │")
    print("  └─────────────────────────────────────────────────────────────────────────────────────┘")

    # Save detailed JSON results
    report_data = {
        "test_config": {
            "virtual_users": VIRTUAL_USERS,
            "duration_seconds": TEST_DURATION_SECONDS,
            "base_url": BASE_URL,
            "endpoints_tested": len(ENDPOINTS),
            "start_time": datetime.fromtimestamp(start_time).isoformat(),
            "end_time": datetime.fromtimestamp(end_time).isoformat(),
        },
        "throughput": {
            "total_requests": total_requests,
            "successful": len(successful),
            "failed": len(failed),
            "rps": round(rps, 2),
            "error_rate_pct": round(error_rate, 2),
        },
        "response_times_ms": {
            "min": round(min_ms, 2),
            "avg": round(avg_ms, 2),
            "median": round(median_ms, 2),
            "p90": round(p90_ms, 2),
            "p95": round(p95_ms, 2),
            "p99": round(p99_ms, 2),
            "max": round(max_ms, 2),
            "std_dev": round(std_dev, 2),
        },
        "per_endpoint": {},
        "overall_result": "PASS" if all_passed else "FAIL",
    }

    for name, stats in endpoint_stats.items():
        ep_sorted = sorted(stats["latencies"])
        report_data["per_endpoint"][name] = {
            "count": stats["count"],
            "errors": stats["errors"],
            "avg_ms": round(statistics.mean(stats["latencies"]), 2) if stats["latencies"] else 0,
            "p95_ms": round(percentile(ep_sorted, 95), 2),
            "rps": round(stats["count"] / duration, 2) if duration > 0 else 0,
        }

    report_path = "load_test_results.json"
    with open(report_path, "w") as f:
        json.dump(report_data, f, indent=2)

    print(f"\n  📄 Detailed JSON report saved to: {report_path}")
    print()

    return all_passed

# ─────────────────────────── MAIN ENTRY POINT ────────────────────────────────

def main():
    print()
    print("╔══════════════════════════════════════════════════════════════════════════════════════╗")
    print("║          TELEMEDICINE API — BASELINE / LOAD TEST                                    ║")
    print("║                                                                                     ║")
    print(f"║  Virtual Users: {VIRTUAL_USERS:>4}  │  Duration: {TEST_DURATION_SECONDS:>3}s  │  Endpoints: {len(ENDPOINTS):>2}                          ║")
    print("╚══════════════════════════════════════════════════════════════════════════════════════╝")
    print()

    # ── Pre-flight check: verify API is reachable ──
    print("  ▶ Pre-flight check: testing API connectivity...")
    try:
        req = urllib.request.Request(f"{BASE_URL}/pharmacy/get_inventory.php", method="GET")
        req.add_header("User-Agent", "TelemedicineLoadTest/1.0")
        with urllib.request.urlopen(req, timeout=5) as resp:
            print(f"  ✓ API is reachable (HTTP {resp.status})")
    except Exception as e:
        print(f"  ✗ Cannot reach API at {BASE_URL}")
        print(f"    Error: {e}")
        print()
        print("  Make sure XAMPP is running and the telemedicine_api is deployed at:")
        print(f"    {BASE_URL}")
        print()
        sys.exit(1)

    print()
    print(f"  ▶ Ramping up {VIRTUAL_USERS} virtual users over {RAMP_UP_SECONDS}s...")
    print()

    start_time = time.time()

    # Start progress reporter
    progress_thread = threading.Thread(target=progress_reporter, args=(start_time,), daemon=True)
    progress_thread.start()

    # Launch virtual users with ramp-up
    threads = []
    ramp_delay = RAMP_UP_SECONDS / VIRTUAL_USERS

    for i in range(VIRTUAL_USERS):
        t = threading.Thread(target=virtual_user, args=(i,), daemon=True)
        t.start()
        threads.append(t)
        if ramp_delay > 0 and i < VIRTUAL_USERS - 1:
            time.sleep(ramp_delay)

    print(f"  ✓ All {VIRTUAL_USERS} virtual users active. Test running for {TEST_DURATION_SECONDS}s...")
    print()

    # Wait for test duration
    remaining = TEST_DURATION_SECONDS - (time.time() - start_time)
    if remaining > 0:
        time.sleep(remaining)

    # Signal all users to stop
    stop_event.set()
    end_time = time.time()

    print("\n")
    print("  ▶ Test complete. Generating report...")

    # Give threads a moment to finish
    time.sleep(1)

    # Generate report
    passed = generate_report(start_time, end_time)

    sys.exit(0 if passed else 1)


if __name__ == "__main__":
    main()
