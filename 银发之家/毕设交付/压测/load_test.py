#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
银发之家 RAG 对话接口压测脚本（仅使用 Python 标准库）

特点：
- 针对 /ai/chat 流式接口，能够测量首 token 延迟（TTFT）与总响应时间；
- 多线程并发，每个请求使用独立 chatId，避免会话记忆互相污染；
- 输出 JSON 报告（QPS、成功率、TTFT / 总耗时 P50/P95/P99）。

用法示例：
  python load_test.py --base-url http://localhost:8080 --token <你的登录token> \
      --concurrency 5 --total 50

  # 指定问题文件（默认读取评测集里的制度问答）
  python load_test.py --token xxx --questions ../news/yfzj/.../rag_eval_questions.json

  # 不带 token（若接口未开启鉴权）
  python load_test.py --base-url http://localhost:8080 --concurrency 2 --total 10
"""
import argparse
import json
import os
import queue
import sys
import threading
import time
import urllib.error
import urllib.parse
import urllib.request
from concurrent.futures import ThreadPoolExecutor

DEFAULT_QUESTIONS = [
    "入住老人需要签订哪些协议？",
    "护理等级是如何评定的？",
    "老人发生噎食时应该怎么急救？",
    "机构对家属探视时间有什么规定？",
    "发现老人跌倒应该如何处理？",
]


def load_questions(path):
    if not path or not os.path.exists(path):
        return DEFAULT_QUESTIONS
    with open(path, "r", encoding="utf-8") as f:
        data = json.load(f)
    items = data.get("items", data if isinstance(data, list) else [])
    questions = [x["question"] for x in items
                 if isinstance(x, dict) and not x.get("shouldRefuse", False)]
    return questions or DEFAULT_QUESTIONS


def percentile(values, p):
    if not values:
        return 0.0
    ordered = sorted(values)
    k = max(1, min(len(ordered), int(round(p / 100.0 * len(ordered) + 0.5)) - 1))
    return ordered[k]


def one_request(base_url, token, prompt, chat_id, timeout):
    url = base_url.rstrip("/") + "/ai/chat?" + urllib.parse.urlencode(
        {"prompt": prompt, "chatId": chat_id})
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = token if token.lower().startswith("bearer ") else "Bearer " + token
    req = urllib.request.Request(url, data=b"", headers=headers, method="POST")

    start = time.perf_counter()
    first_token_ms = None
    total_bytes = 0
    error = None
    try:
        with urllib.request.urlopen(req, timeout=timeout) as resp:
            while True:
                chunk = resp.read(64)
                if not chunk:
                    break
                if first_token_ms is None and chunk.strip():
                    first_token_ms = (time.perf_counter() - start) * 1000.0
                total_bytes += len(chunk)
    except Exception as e:  # noqa: BLE001
        error = "%s: %s" % (type(e).__name__, e)

    total_ms = (time.perf_counter() - start) * 1000.0
    return {
        "prompt": prompt,
        "chatId": chat_id,
        "success": error is None,
        "ttftMs": round(first_token_ms, 2) if first_token_ms is not None else None,
        "totalMs": round(total_ms, 2),
        "bytes": total_bytes,
        "error": error,
    }


def main():
    parser = argparse.ArgumentParser(description="银发之家 /ai/chat 流式接口压测")
    parser.add_argument("--base-url", default="http://localhost:8080")
    parser.add_argument("--token", default="", help="登录后的 Authorization token（可带或不带 Bearer 前缀）")
    parser.add_argument("--concurrency", type=int, default=5)
    parser.add_argument("--total", type=int, default=50)
    parser.add_argument("--timeout", type=float, default=120.0)
    parser.add_argument("--questions", default="")
    parser.add_argument("--output", default="load-test-report.json")
    args = parser.parse_args()

    questions = load_questions(args.questions)
    q = queue.Queue()
    for i in range(args.total):
        q.put(questions[i % len(questions)])

    results = []
    lock = threading.Lock()
    run_tag = int(time.time())

    def worker(worker_id):
        while True:
            try:
                prompt = q.get_nowait()
            except queue.Empty:
                return
            idx = len(results)
            chat_id = "load-%d-%d-%d" % (run_tag, worker_id, idx)
            row = one_request(args.base_url, args.token, prompt, chat_id, args.timeout)
            with lock:
                results.append(row)
            q.task_done()

    wall_start = time.perf_counter()
    with ThreadPoolExecutor(max_workers=args.concurrency) as pool:
        futures = [pool.submit(worker, i) for i in range(args.concurrency)]
        for f in futures:
            f.result()
    wall_sec = time.perf_counter() - wall_start

    success_rows = [r for r in results if r["success"]]
    ttfts = [r["ttftMs"] for r in success_rows if r["ttftMs"] is not None]
    totals = [r["totalMs"] for r in success_rows]

    summary = {
        "total": len(results),
        "success": len(success_rows),
        "failed": len(results) - len(success_rows),
        "successRate": round(len(success_rows) / len(results), 4) if results else 0,
        "concurrency": args.concurrency,
        "wallTimeSec": round(wall_sec, 3),
        "qps": round(len(success_rows) / wall_sec, 3) if wall_sec > 0 else 0,
        "ttftMs": {
            "avg": round(sum(ttfts) / len(ttfts), 2) if ttfts else 0,
            "p50": round(percentile(ttfts, 50), 2),
            "p95": round(percentile(ttfts, 95), 2),
            "p99": round(percentile(ttfts, 99), 2),
        },
        "totalMs": {
            "avg": round(sum(totals) / len(totals), 2) if totals else 0,
            "p50": round(percentile(totals, 50), 2),
            "p95": round(percentile(totals, 95), 2),
            "p99": round(percentile(totals, 99), 2),
        },
    }

    report = {
        "timestamp": time.strftime("%Y-%m-%d %H:%M:%S"),
        "baseUrl": args.base_url,
        "questions": len(questions),
        "summary": summary,
        "details": results,
    }
    with open(args.output, "w", encoding="utf-8") as f:
        json.dump(report, f, ensure_ascii=False, indent=2)

    print("===== 压测汇总 =====")
    print(json.dumps(summary, ensure_ascii=False, indent=2))
    print("报告文件: %s" % os.path.abspath(args.output))


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        sys.exit(130)
